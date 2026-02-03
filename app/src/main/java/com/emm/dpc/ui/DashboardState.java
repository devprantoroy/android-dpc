package com.emm.dpc.ui;

import com.emm.dpc.policy.PolicyRestriction;

import java.util.ArrayList;
import java.util.List;

/**
 * UI state for the EMM dashboard.
 */
public class DashboardState {
    private final boolean isDeviceOwner;
    private final boolean isAdminActive;
    private final List<PolicyRestriction> activeRestrictions;
    private final boolean isLoading;
    private final String message;

    public DashboardState(boolean isDeviceOwner, boolean isAdminActive,
                          List<PolicyRestriction> activeRestrictions,
                          boolean isLoading, String message) {
        this.isDeviceOwner = isDeviceOwner;
        this.isAdminActive = isAdminActive;
        this.activeRestrictions = activeRestrictions != null ? activeRestrictions : new ArrayList<>();
        this.isLoading = isLoading;
        this.message = message;
    }

    public static DashboardState initial() {
        return new DashboardState(false, false, new ArrayList<>(), false, null);
    }

    public boolean isDeviceOwner() { return isDeviceOwner; }
    public boolean isAdminActive() { return isAdminActive; }
    public List<PolicyRestriction> getActiveRestrictions() { return activeRestrictions; }
    public boolean isLoading() { return isLoading; }
    public String getMessage() { return message; }
}
