package com.emm.dpc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emm.dpc.policy.DevicePolicyController
import com.emm.dpc.policy.PolicyRestriction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardState(
    val isDeviceOwner: Boolean = false,
    val isAdminActive: Boolean = false,
    val activeRestrictions: List<PolicyRestriction> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class EmDashboardViewModel @Inject constructor(
    private val policyController: DevicePolicyController
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        refreshState()
    }

    fun refreshState() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = null) }
            _state.update {
                it.copy(
                    isDeviceOwner = policyController.isDeviceOwner(),
                    isAdminActive = policyController.isAdminActive(),
                    activeRestrictions = policyController.getActiveRestrictions(),
                    isLoading = false
                )
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
