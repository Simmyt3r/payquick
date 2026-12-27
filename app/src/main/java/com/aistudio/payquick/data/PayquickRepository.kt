package com.aistudio.payquick.data

import android.database.sqlite.SQLiteConstraintException
import com.aistudio.payquick.BuildConfig
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.ActivityType
import com.aistudio.payquick.domain.ElectricityQuote
import com.aistudio.payquick.domain.MeterProfile
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.domain.UserProfile
import com.aistudio.payquick.domain.Validators
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.domain.VtuPlan
import com.aistudio.payquick.domain.VtuQuote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>
    data class Error(val message: String) : RepoResult<Nothing>
}

/**
 * Local preview repository implementing Payquick v2 rules (whole-naira kobo math,
 * salted PBKDF2 password hashing, quote expiration, manual token fallback, and
 * explicit preview statuses).
 *
 * When live Payquick backend (`PAYQUICK_API_URL`) is deployed and certified,
 * TODO: route auth, wallet, meter verification, VTpass catalog, and orders
 * over HTTPS to the endpoints documented in Payquick v2 `app.py`.
 */
class PayquickRepository(
    private val database: PayquickDatabase,
    private val sessionStore: SessionStore,
) {
    private val userDao = database.userDao()
    private val meterDao = database.meterDao()
    private val activityDao = database.activityDao()

    val isRemoteApiConfigured: Boolean = BuildConfig.PAYQUICK_API_URL.startsWith("https://")
    val activeUserIdFlow: Flow<String?> = sessionStore.activeUserId
    val balanceHiddenFlow: Flow<Boolean> = sessionStore.balanceHidden

    fun observeUser(userId: String): Flow<Pair<UserProfile, Long>?> =
        userDao.observeById(userId).map { entity ->
            entity?.let { UserProfile(it.id, it.name, it.email) to it.balanceKobo }
        }

    fun observeMeters(userId: String): Flow<List<MeterProfile>> =
        meterDao.observeForUser(userId).map { rows -> rows.map { it.toDomain() } }

    fun observeActivities(userId: String): Flow<List<ActivityRecord>> =
        activityDao.observeForUser(userId).map { rows -> rows.map { it.toDomain() } }

    suspend fun toggleBalanceHidden(current: Boolean) {
        sessionStore.setBalanceHidden(!current)
    }

    suspend fun register(name: String, email: String, password: String): RepoResult<UserProfile> =
        withContext(Dispatchers.IO) {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            if (!Validators.isValidName(cleanName)) return@withContext RepoResult.Error("Full name must be 2 to 100 characters.")
            if (!Validators.isValidEmail(cleanEmail)) return@withContext RepoResult.Error("Enter a valid email address.")
            if (!Validators.isValidPassword(password)) return@withContext RepoResult.Error("Password must be at least 12 characters.")
            if (userDao.findByEmail(cleanEmail) != null) {
                return@withContext RepoResult.Error("An account with this email already exists.")
            }
            val user = UserEntity(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                email = cleanEmail,
                passwordHash = PasswordHasher.hash(password),
                balanceKobo = 0L,
                createdAtMillis = System.currentTimeMillis(),
            )
            try {
                userDao.insert(user)
                sessionStore.setActiveUserId(user.id)
                RepoResult.Success(UserProfile(user.id, user.name, user.email))
            } catch (_: SQLiteConstraintException) {
                RepoResult.Error("An account with this email already exists.")
            }
        }

    suspend fun login(email: String, password: String): RepoResult<UserProfile> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            val user = userDao.findByEmail(cleanEmail)
                ?: return@withContext RepoResult.Error("Invalid email or password.")
            if (!PasswordHasher.verify(password, user.passwordHash)) {
                return@withContext RepoResult.Error("Invalid email or password.")
            }
            sessionStore.setActiveUserId(user.id)
            RepoResult.Success(UserProfile(user.id, user.name, user.email))
        }

    suspend fun logout() {
        sessionStore.setActiveUserId(null)
    }

    suspend fun addMeter(
        userId: String,
        nickname: String,
        discoId: String,
        meterNumber: String,
        meterType: String,
    ): RepoResult<Unit> = withContext(Dispatchers.IO) {
        val cleanNick = nickname.trim()
        val cleanNumber = meterNumber.trim()
        if (!Validators.isValidNickname(cleanNick)) {
            return@withContext RepoResult.Error("Enter a nickname for this meter (1–40 characters).")
        }
        if (PayquickCatalog.discos.none { it.id == discoId }) {
            return@withContext RepoResult.Error("Choose a supported distribution company.")
        }
        if (!Validators.isValidMeterNumber(cleanNumber)) {
            return@withContext RepoResult.Error("Meter number must contain 8–18 digits.")
        }
        if (meterType != "prepaid" && meterType != "postpaid") {
            return@withContext RepoResult.Error("Choose prepaid or postpaid meter type.")
        }
        val entity = MeterEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            nickname = cleanNick,
            discoId = discoId,
            meterNumber = cleanNumber,
            meterType = meterType,
            remoteLoadingVerified = false,
            createdAtMillis = System.currentTimeMillis(),
        )
        try {
            meterDao.insert(entity)
            RepoResult.Success(Unit)
        } catch (_: SQLiteConstraintException) {
            RepoResult.Error("This meter is already saved for that DISCO.")
        }
    }

    suspend fun deleteMeter(userId: String, meterId: String) = withContext(Dispatchers.IO) {
        meterDao.delete(userId, meterId)
    }

    suspend fun verifyMeterPreview(userId: String, meterId: String): RepoResult<MeterProfile> =
        withContext(Dispatchers.IO) {
            val existing = meterDao.findById(userId, meterId)
                ?: return@withContext RepoResult.Error("Saved meter not found.")
            // TODO: Call POST /api/meters/{meterId}/verify when remote API is enabled.
            val customerLabel = "Preview — Unverified (${existing.meterNumber.takeLast(4)})"
            val minKobo = 50_000L
            val now = System.currentTimeMillis()
            meterDao.markVerified(userId, meterId, customerLabel, minKobo, now)
            val updated = meterDao.findById(userId, meterId) ?: existing
            RepoResult.Success(updated.toDomain())
        }

    suspend fun createElectricityQuote(
        userId: String,
        meterId: String,
        amountInput: String,
    ): RepoResult<ElectricityQuote> = withContext(Dispatchers.IO) {
        val meter = meterDao.findById(userId, meterId)
            ?: return@withContext RepoResult.Error("Saved meter not found.")
        val amountKobo = Validators.parseWholeNairaToKobo(amountInput, minNaira = 500L, maxNaira = 200_000L)
            ?: return@withContext RepoResult.Error("Amount must be a whole naira value between ₦500 and ₦200,000.")
        val disco = PayquickCatalog.discoById(meter.discoId)
        val now = System.currentTimeMillis()
        RepoResult.Success(
            ElectricityQuote(
                quoteId = UUID.randomUUID().toString(),
                meterId = meter.id,
                meterNickname = meter.nickname,
                discoId = meter.discoId,
                discoName = disco.name,
                meterNumber = meter.meterNumber,
                meterType = meter.meterType,
                amountKobo = amountKobo,
                feeKobo = 0L,
                totalKobo = amountKobo,
                verifiedCustomerName = meter.verifiedCustomerName ?: "Requires live provider verification",
                remoteLoadingSupported = false,
                executionEnabled = false, // Matches Payquick v2 default fail-closed gate
                expiresAtMillis = now + 15L * 60L * 1000L,
                message = "Preview quote only. Live electricity vending and automatic token delivery are disabled until provider certification completes.",
            ),
        )
    }

    suspend fun recordElectricityPreviewOrder(
        userId: String,
        quote: ElectricityQuote,
        phone: String,
        confirmationPassword: String,
    ): RepoResult<ActivityRecord> = withContext(Dispatchers.IO) {
        if (!Validators.isValidPhone(phone)) {
            return@withContext RepoResult.Error("Enter a valid 11-digit Nigerian phone number.")
        }
        val user = userDao.findById(userId)
            ?: return@withContext RepoResult.Error("Account not found.")
        if (!PasswordHasher.verify(confirmationPassword, user.passwordHash)) {
            return@withContext RepoResult.Error("Password confirmation did not match your account.")
        }
        // TODO: Integrate live POST /api/electricity/orders once VTpass certification is complete.
        val ref = "PQE_PREVIEW_${UUID.randomUUID().toString().take(8).uppercase()}"
        val entity = ActivityEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = ActivityType.ELECTRICITY.name,
            title = "${quote.meterNickname} · ${quote.discoName}",
            subtitle = "${quote.meterNumber} · ${quote.meterType.replaceFirstChar { it.uppercase() }}",
            reference = ref,
            status = "PREVIEW",
            amountKobo = quote.totalKobo,
            isCredit = false,
            tokenValue = null,
            providerNote = "Preview order logged locally. No funds were debited and no live token was issued.",
            createdAtMillis = System.currentTimeMillis(),
        )
        activityDao.insert(entity)
        RepoResult.Success(entity.toDomain())
    }

    fun getVtuPlans(serviceId: String): List<VtuPlan> = PayquickCatalog.fallbackPlans(serviceId)

    fun createVtuQuote(
        category: VtuCategory,
        serviceId: String,
        beneficiary: String,
        contactPhone: String,
        amountInput: String,
        selectedPlan: VtuPlan?,
    ): RepoResult<VtuQuote> {
        val service = PayquickCatalog.serviceById(serviceId)
            ?: return RepoResult.Error("Choose a supported VTU service.")
        val cleanBeneficiary = beneficiary.trim()
        val cleanContact = if (category == VtuCategory.TV) contactPhone.trim() else cleanBeneficiary

        if (category == VtuCategory.TV) {
            if (!Validators.isValidSmartcard(cleanBeneficiary)) {
                return RepoResult.Error("Smartcard or IUC number must contain 8–16 digits.")
            }
            if (!Validators.isValidPhone(cleanContact)) {
                return RepoResult.Error("Enter a valid 11-digit Nigerian mobile number for receipts.")
            }
        } else if (!Validators.isValidPhone(cleanBeneficiary)) {
            return RepoResult.Error("Enter a valid 11-digit Nigerian phone number.")
        }

        val amountKobo = if (category == VtuCategory.AIRTIME) {
            Validators.parseWholeNairaToKobo(amountInput, minNaira = 100L, maxNaira = 200_000L)
                ?: return RepoResult.Error("Amount must be a whole naira value between ₦100 and ₦200,000.")
        } else {
            selectedPlan?.amountKobo ?: return RepoResult.Error("Select a plan to continue.")
        }

        return RepoResult.Success(
            VtuQuote(
                quoteId = UUID.randomUUID().toString(),
                category = category,
                serviceId = service.id,
                serviceName = service.name,
                beneficiary = cleanBeneficiary,
                contactPhone = cleanContact,
                variationCode = selectedPlan?.code,
                planName = selectedPlan?.name,
                amountKobo = amountKobo,
                feeKobo = 0L,
                totalKobo = amountKobo,
                verifiedCustomerName = if (category == VtuCategory.TV) "Requires live subscriber verification" else null,
                executionEnabled = false,
                expiresAtMillis = System.currentTimeMillis() + 15L * 60L * 1000L,
                message = "Purchases are disabled pending provider certification. Quote preview only.",
            ),
        )
    }

    suspend fun recordVtuPreviewOrder(
        userId: String,
        quote: VtuQuote,
        confirmationPassword: String,
    ): RepoResult<ActivityRecord> = withContext(Dispatchers.IO) {
        val user = userDao.findById(userId)
            ?: return@withContext RepoResult.Error("Account not found.")
        if (!PasswordHasher.verify(confirmationPassword, user.passwordHash)) {
            return@withContext RepoResult.Error("Password confirmation did not match your account.")
        }
        // TODO: Integrate live POST /api/vtu/orders once VTpass certification is complete.
        val type = when (quote.category) {
            VtuCategory.AIRTIME -> ActivityType.AIRTIME
            VtuCategory.DATA -> ActivityType.DATA
            VtuCategory.TV -> ActivityType.TV
        }
        val ref = "PQV_PREVIEW_${UUID.randomUUID().toString().take(8).uppercase()}"
        val title = when (quote.category) {
            VtuCategory.AIRTIME -> "${quote.serviceName} airtime"
            VtuCategory.DATA -> "${quote.serviceName} · ${quote.planName ?: "Data"}"
            VtuCategory.TV -> quote.planName ?: "${quote.serviceName} TV"
        }
        val entity = ActivityEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = type.name,
            title = title,
            subtitle = quote.beneficiary,
            reference = ref,
            status = "PREVIEW",
            amountKobo = quote.totalKobo,
            isCredit = false,
            tokenValue = null,
            providerNote = "Preview order logged locally. No funds were debited and no provider purchase was executed.",
            createdAtMillis = System.currentTimeMillis(),
        )
        activityDao.insert(entity)
        RepoResult.Success(entity.toDomain())
    }

    suspend fun recordFundingIntentPreview(
        userId: String,
        amountInput: String,
    ): RepoResult<ActivityRecord> = withContext(Dispatchers.IO) {
        val amountKobo = Validators.parseWholeNairaToKobo(amountInput, minNaira = 100L, maxNaira = 200_000L)
            ?: return@withContext RepoResult.Error("Amount must be a whole naira value between ₦100 and ₦200,000.")
        // TODO: Call POST /api/wallet/funding-intents and launch verified Paystack HTTPS checkout.
        val ref = "PQF_PREVIEW_${UUID.randomUUID().toString().take(8).uppercase()}"
        val entity = ActivityEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = ActivityType.FUNDING.name,
            title = "Wallet funding intent",
            subtitle = "Checkout pending operator activation",
            reference = ref,
            status = "PREVIEW",
            amountKobo = amountKobo,
            isCredit = true,
            tokenValue = null,
            providerNote = "Payment processing is disabled until sandbox verification completes. Wallet balance was not credited.",
            createdAtMillis = System.currentTimeMillis(),
        )
        activityDao.insert(entity)
        RepoResult.Success(entity.toDomain())
    }

    private fun MeterEntity.toDomain(): MeterProfile = MeterProfile(
        id = id,
        userId = userId,
        nickname = nickname,
        discoId = discoId,
        discoName = PayquickCatalog.discoById(discoId).name,
        meterNumber = meterNumber,
        meterType = meterType,
        remoteLoadingVerified = remoteLoadingVerified,
        verifiedCustomerName = verifiedCustomerName,
        minimumPurchaseKobo = minimumPurchaseKobo,
        verifiedAtMillis = verifiedAtMillis,
        createdAtMillis = createdAtMillis,
    )

    private fun ActivityEntity.toDomain(): ActivityRecord = ActivityRecord(
        id = id,
        type = runCatching { ActivityType.valueOf(type) }.getOrDefault(ActivityType.ELECTRICITY),
        title = title,
        subtitle = subtitle,
        reference = reference,
        status = status,
        amountKobo = amountKobo,
        isCredit = isCredit,
        tokenValue = tokenValue,
        providerNote = providerNote,
        createdAtMillis = createdAtMillis,
    )
}
