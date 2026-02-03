package com.emm.dpc.policy;

/**
 * Policy restriction types displayed on the dashboard.
 */
public enum PolicyRestriction {
    DISALLOW_FACTORY_RESET("Block factory reset"),
    DISALLOW_MOUNT_PHYSICAL_MEDIA("Block physical media (USB storage)"),
    FACTORY_RESET_PROTECTION("Factory Reset Protection (FRP) enabled");

    private final String displayName;

    PolicyRestriction(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
