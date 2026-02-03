package com.emm.dpc.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.emm.dpc.policy.DevicePolicyController;
import com.emm.dpc.policy.PolicyRestriction;

import java.util.List;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class EmDashboardViewModel extends ViewModel {

    private final DevicePolicyController policyController;
    private final MutableLiveData<DashboardState> state = new MutableLiveData<>(DashboardState.initial());

    @Inject
    public EmDashboardViewModel(DevicePolicyController policyController) {
        this.policyController = policyController;
        refreshState();
    }

    public LiveData<DashboardState> getState() {
        return state;
    }

    public void refreshState() {
        state.setValue(new DashboardState(
                policyController.isDeviceOwner(),
                policyController.isAdminActive(),
                policyController.getActiveRestrictions(),
                false,
                null
        ));
    }

    public void clearMessage() {
        DashboardState current = state.getValue();
        if (current != null) {
            state.setValue(new DashboardState(
                    current.isDeviceOwner(),
                    current.isAdminActive(),
                    current.getActiveRestrictions(),
                    current.isLoading(),
                    null
            ));
        }
    }
}
