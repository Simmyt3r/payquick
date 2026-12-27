package com.aistudio.payquick.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DiscoInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val coverage: String,
)

enum class VtuCategory(val id: String, val label: String) {
    AIRTIME("airtime", "Buy airtime"),
    DATA("data", "Buy data"),
    TV("tv", "Pay for TV"),
}

data class VtuService(
    val id: String,
    val name: String,
    val category: VtuCategory,
    val inputLabel: String = "Recipient phone",
)

data class VtuPlan(
    val code: String,
    val name: String,
    val amountKobo: Long,
    val validityNote: String = "",
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
)

data class MeterProfile(
    val id: String,
    val userId: String,
    val nickname: String,
    val discoId: String,
    val discoName: String,
    val meterNumber: String,
    val meterType: String,
    val remoteLoadingVerified: Boolean,
    val verifiedCustomerName: String?,
    val minimumPurchaseKobo: Long?,
    val verifiedAtMillis: Long?,
    val createdAtMillis: Long,
)

data class ElectricityQuote(
    val quoteId: String,
    val meterId: String,
    val meterNickname: String,
    val discoId: String,
    val discoName: String,
    val meterNumber: String,
    val meterType: String,
    val amountKobo: Long,
    val feeKobo: Long,
    val totalKobo: Long,
    val verifiedCustomerName: String,
    val remoteLoadingSupported: Boolean,
    val executionEnabled: Boolean,
    val expiresAtMillis: Long,
    val message: String,
)

data class VtuQuote(
    val quoteId: String,
    val category: VtuCategory,
    val serviceId: String,
    val serviceName: String,
    val beneficiary: String,
    val contactPhone: String,
    val variationCode: String?,
    val planName: String?,
    val amountKobo: Long,
    val feeKobo: Long,
    val totalKobo: Long,
    val verifiedCustomerName: String?,
    val executionEnabled: Boolean,
    val expiresAtMillis: Long,
    val message: String,
)

enum class ActivityType(val label: String) {
    FUNDING("Funding"),
    ELECTRICITY("Electricity"),
    AIRTIME("Airtime"),
    DATA("Data"),
    TV("Cable TV"),
}

data class ActivityRecord(
    val id: String,
    val type: ActivityType,
    val title: String,
    val subtitle: String,
    val reference: String,
    val status: String,
    val amountKobo: Long,
    val isCredit: Boolean,
    val tokenValue: String? = null,
    val providerNote: String,
    val createdAtMillis: Long,
)

object MoneyFormatter {
    private val nigeriaLocale = Locale.forLanguageTag("en-NG")

    fun formatKobo(kobo: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(nigeriaLocale)
        formatter.currency = java.util.Currency.getInstance("NGN")
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
        return formatter.format(kobo / 100.0).replace("NGN", "₦").trim()
    }

    fun formatWholeNaira(naira: Long): String {
        val formatter = NumberFormat.getIntegerInstance(nigeriaLocale)
        return "₦${formatter.format(naira)}"
    }
}

object DateFormatter {
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("en-NG"))
    private val timeOnlyFormat = SimpleDateFormat("HH:mm", Locale.forLanguageTag("en-NG"))

    fun formatDateTime(epochMillis: Long): String = dateTimeFormat.format(Date(epochMillis))
    fun formatTime(epochMillis: Long): String = timeOnlyFormat.format(Date(epochMillis))
}

object Validators {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    private val nigerianPhoneRegex = Regex("^0[789][01]\\d{8}$")
    private val meterRegex = Regex("^\\d{8,18}$")
    private val smartcardRegex = Regex("^\\d{8,16}$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim().lowercase())
    fun isValidName(name: String): Boolean = name.trim().length in 2..100
    fun isValidPassword(password: String): Boolean = password.length >= 12
    fun isValidPhone(phone: String): Boolean = nigerianPhoneRegex.matches(phone.trim())
    fun isValidMeterNumber(number: String): Boolean = meterRegex.matches(number.trim())
    fun isValidSmartcard(number: String): Boolean = smartcardRegex.matches(number.trim())
    fun isValidNickname(nickname: String): Boolean = nickname.trim().length in 1..40

    fun parseWholeNairaToKobo(input: String, minNaira: Long, maxNaira: Long = 200_000L): Long? {
        val cleaned = input.trim()
        if (cleaned.isEmpty() || !cleaned.all { it.isDigit() }) return null
        val naira = cleaned.toLongOrNull() ?: return null
        return if (naira in minNaira..maxNaira) naira * 100L else null
    }
}
