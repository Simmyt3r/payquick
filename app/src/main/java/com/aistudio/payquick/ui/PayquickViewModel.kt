package com.aistudio.payquick.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aistudio.payquick.data.PayquickRepository
import com.aistudio.payquick.data.RepoResult
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.ElectricityQuote
import com.aistudio.payquick.domain.MeterProfile
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.domain.UserProfile
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.domain.VtuPlan
import com.aistudio.payquick.domain.VtuQuote
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkspaceSection {
    OVERVIEW, METERS, VTU, WALLET, ACTIVITY,
}

enum class UnauthDestination {
    WELCOME, LOGIN, REGISTER,
}

data class PayquickUiState(
    val initialized: Boolean = false,
    val unauthDestination: UnauthDestination = UnauthDestination.WELCOME,
    val user: UserProfile? = null,
    val balanceKobo: Long = 0L,
    val balanceHidden: Boolean = false,
    val section: WorkspaceSection = WorkspaceSection.OVERVIEW,
    val meters: List<MeterProfile> = emptyList(),
    val activities: List<ActivityRecord> = emptyList(),
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    // Meters & electricity quote state
    val selectedMeterForQuote: MeterProfile? = null,
    val activeElectricityQuote: ElectricityQuote? = null,
    // VTU state
    val vtuCategory: VtuCategory = VtuCategory.AIRTIME,
    val vtuServiceId: String = "mtn",
    val vtuPlans: List<VtuPlan> = emptyList(),
    val activeVtuQuote: VtuQuote? = null,
    // Selected receipt sheet
    val selectedReceipt: ActivityRecord? = null,
    val isRemoteApiConfigured: Boolean = false,
)

class PayquickViewModel(private val repository: PayquickRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(
        PayquickUiState(isRemoteApiConfigured = repository.isRemoteApiConfigured),
    )
    val uiState: StateFlow<PayquickUiState> = _uiState.asStateFlow()

    private var userDataJob: Job? = null

    init {
        viewModelScope.launch {
            repository.balanceHiddenFlow.collect { hidden ->
                _uiState.update { it.copy(balanceHidden = hidden) }
            }
        }
        viewModelScope.launch {
            repository.activeUserIdFlow.collect { userId ->
                userDataJob?.cancel()
                if (userId == null) {
                    _uiState.update {
                        it.copy(
                            initialized = true,
                            user = null,
                            balanceKobo = 0L,
                            meters = emptyList(),
                            activities = emptyList(),
                            selectedMeterForQuote = null,
                            activeElectricityQuote = null,
                            activeVtuQuote = null,
                            selectedReceipt = null,
                        )
                    }
                } else {
                    userDataJob = viewModelScope.launch {
                        launch {
                            repository.observeUser(userId).collect { pair ->
                                if (pair == null) {
                                    repository.logout()
                                } else {
                                    _uiState.update {
                                        it.copy(
                                            initialized = true,
                                            user = pair.first,
                                            balanceKobo = pair.second,
                                        )
                                    }
                                }
                            }
                        }
                        launch {
                            repository.observeMeters(userId).collect { meters ->
                                _uiState.update { state ->
                                    val updatedSelected = state.selectedMeterForQuote?.let { sel ->
                                        meters.firstOrNull { it.id == sel.id }
                                    }
                                    state.copy(meters = meters, selectedMeterForQuote = updatedSelected)
                                }
                            }
                        }
                        launch {
                            repository.observeActivities(userId).collect { list ->
                                _uiState.update { it.copy(activities = list) }
                            }
                        }
                    }
                }
            }
        }
    }

    fun navigateUnauth(destination: UnauthDestination) {
        _uiState.update { it.copy(unauthDestination = destination, error = null, notice = null) }
    }

    fun navigateSection(section: WorkspaceSection) {
        _uiState.update { it.copy(section = section, error = null, notice = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, notice = null) }
    }

    fun toggleBalanceHidden() {
        viewModelScope.launch {
            repository.toggleBalanceHidden(_uiState.value.balanceHidden)
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.register(name, email, password)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(busy = false, section = WorkspaceSection.OVERVIEW)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(busy = false, error = result.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.login(email, password)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(busy = false, section = WorkspaceSection.OVERVIEW)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(busy = false, error = result.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    unauthDestination = UnauthDestination.LOGIN,
                    section = WorkspaceSection.OVERVIEW,
                    error = null,
                    notice = null,
                )
            }
        }
    }

    fun addMeter(nickname: String, discoId: String, meterNumber: String, meterType: String, onSaved: () -> Unit) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.addMeter(userId, nickname, discoId, meterNumber, meterType)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busy = false,
                            notice = "Meter saved. Remote eligibility is pending provider verification.",
                        )
                    }
                    onSaved()
                }
                is RepoResult.Error -> _uiState.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun deleteMeter(meterId: String) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            repository.deleteMeter(userId, meterId)
            _uiState.update { state ->
                state.copy(
                    notice = "Meter removed.",
                    selectedMeterForQuote = if (state.selectedMeterForQuote?.id == meterId) null else state.selectedMeterForQuote,
                    activeElectricityQuote = if (state.activeElectricityQuote?.meterId == meterId) null else state.activeElectricityQuote,
                )
            }
        }
    }

    fun verifyMeter(meter: MeterProfile) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.verifyMeterPreview(userId, meter.id)) {
                is RepoResult.Success -> {
                    val min = MoneyFormatter.formatKobo(result.data.minimumPurchaseKobo ?: 50_000L)
                    _uiState.update {
                        it.copy(
                            busy = false,
                            selectedMeterForQuote = result.data,
                            activeElectricityQuote = null,
                            notice = "Preview verification recorded for ${result.data.verifiedCustomerName}. Minimum purchase: $min",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun selectMeterForQuote(meter: MeterProfile?) {
        _uiState.update {
            it.copy(selectedMeterForQuote = meter, activeElectricityQuote = null, error = null)
        }
    }

    fun requestElectricityQuote(meter: MeterProfile, amountInput: String) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, activeElectricityQuote = null) }
            when (val result = repository.createElectricityQuote(userId, meter.id, amountInput)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(busy = false, activeElectricityQuote = result.data)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(busy = false, error = result.message)
                }
            }
        }
    }

    fun saveElectricityPreviewOrder(quote: ElectricityQuote, phone: String, password: String, onDone: () -> Unit) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.recordElectricityPreviewOrder(userId, quote, phone, password)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busy = false,
                            activeElectricityQuote = null,
                            selectedMeterForQuote = null,
                            selectedReceipt = result.data,
                            notice = "Preview electricity order saved. No live funds were debited.",
                        )
                    }
                    onDone()
                }
                is RepoResult.Error -> _uiState.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun selectVtuCategory(category: VtuCategory) {
        val firstService = PayquickCatalog.servicesFor(category).first().id
        val plans = if (category == VtuCategory.AIRTIME) emptyList() else repository.getVtuPlans(firstService)
        _uiState.update {
            it.copy(
                vtuCategory = category,
                vtuServiceId = firstService,
                vtuPlans = plans,
                activeVtuQuote = null,
                error = null,
                notice = null,
            )
        }
    }

    fun selectVtuService(serviceId: String) {
        val category = _uiState.value.vtuCategory
        val plans = if (category == VtuCategory.AIRTIME) emptyList() else repository.getVtuPlans(serviceId)
        _uiState.update {
            it.copy(vtuServiceId = serviceId, vtuPlans = plans, activeVtuQuote = null, error = null)
        }
    }

    fun prepareVtuQuote(
        beneficiary: String,
        contactPhone: String,
        amountInput: String,
        selectedPlan: VtuPlan?,
    ) {
        val state = _uiState.value
        when (val result = repository.createVtuQuote(
            category = state.vtuCategory,
            serviceId = state.vtuServiceId,
            beneficiary = beneficiary,
            contactPhone = contactPhone,
            amountInput = amountInput,
            selectedPlan = selectedPlan,
        )) {
            is RepoResult.Success -> _uiState.update {
                it.copy(activeVtuQuote = result.data, error = null)
            }
            is RepoResult.Error -> _uiState.update {
                it.copy(activeVtuQuote = null, error = result.message)
            }
        }
    }

    fun saveVtuPreviewOrder(quote: VtuQuote, password: String, onDone: () -> Unit) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.recordVtuPreviewOrder(userId, quote, password)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busy = false,
                            activeVtuQuote = null,
                            selectedReceipt = result.data,
                            notice = "Preview VTU order saved. No live funds were debited.",
                        )
                    }
                    onDone()
                }
                is RepoResult.Error -> _uiState.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun clearVtuQuote() {
        _uiState.update { it.copy(activeVtuQuote = null) }
    }

    fun submitFundingIntent(amountInput: String, onDone: () -> Unit) {
        val userId = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, error = null, notice = null) }
            when (val result = repository.recordFundingIntentPreview(userId, amountInput)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busy = false,
                            selectedReceipt = result.data,
                            notice = "Funding intent logged in preview mode. Live Paystack checkout is disabled until operator activation.",
                        )
                    }
                    onDone()
                }
                is RepoResult.Error -> _uiState.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun openReceipt(record: ActivityRecord) {
        _uiState.update { it.copy(selectedReceipt = record) }
    }

    fun closeReceipt() {
        _uiState.update { it.copy(selectedReceipt = null) }
    }

    class Factory(private val repository: PayquickRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PayquickViewModel(repository) as T
        }
    }
}
