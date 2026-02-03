package com.emm.dpc.policy;

import android.app.admin.DevicePolicyManager;
import android.app.admin.FactoryResetProtectionPolicy;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.UserManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Central controller for applying and querying device policies.
 * Only effective when this app is the Device Owner.
 */
@Singleton
public class DevicePolicyController {

    private final Context context;
    private final DevicePolicyManager dpm;
    private final ComponentName adminComponent;

    @Inject
    public DevicePolicyController(
            @ApplicationContext Context context,
            DevicePolicyManager dpm,
            ComponentName adminComponent) {
        this.context = context;
        this.dpm = dpm;
        this.adminComponent = adminComponent;
    }

    public boolean isDeviceOwner() {
        return dpm.isDeviceOwnerApp(context.getPackageName());
    }

    public boolean isAdminActive() {
        return dpm.isAdminActive(adminComponent);
    }

    /**
     * Apply or clear user restrictions. Only takes effect when app is Device Owner.
     */
    public void setFactoryResetDisallowed(boolean disallow) {
        if (!isDeviceOwner()) {
            throw new IllegalStateException("App is not Device Owner. Policy changes require Device Owner.");
        }
        if (disallow) {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET);
        } else {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET);
        }
    }

    public void setMountPhysicalMediaDisallowed(boolean disallow) {
        if (!isDeviceOwner()) {
            throw new IllegalStateException("App is not Device Owner. Policy changes require Device Owner.");
        }
        if (disallow) {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA);
        } else {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA);
        }
    }

    /**
     * Set Factory Reset Protection policy (API 30+).
     */
    public void setFactoryResetProtectionPolicy(boolean enabled, List<String> accountNames) {
        if (!isDeviceOwner()) {
            throw new IllegalStateException("App is not Device Owner. Policy changes require Device Owner.");
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        FactoryResetProtectionPolicy.Builder builder = new FactoryResetProtectionPolicy.Builder()
                .setFactoryResetProtectionEnabled(enabled);
        if (accountNames != null && !accountNames.isEmpty()) {
            builder.setFactoryResetProtectionAccounts(accountNames);
        }
        dpm.setFactoryResetProtectionPolicy(adminComponent, builder.build());
    }

    public List<PolicyRestriction> getActiveRestrictions() {
        if (!isDeviceOwner()) {
            return Collections.emptyList();
        }
        UserManager userManager = (UserManager) context.getSystemService(Context.USER_SERVICE);
        if (userManager == null) {
            return Collections.emptyList();
        }
        List<PolicyRestriction> restrictions = new ArrayList<>();
        android.os.Bundle applied = userManager.getUserRestrictions();
        if (applied.getBoolean(UserManager.DISALLOW_FACTORY_RESET, false)) {
            restrictions.add(PolicyRestriction.DISALLOW_FACTORY_RESET);
        }
        if (applied.getBoolean(UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA, false)) {
            restrictions.add(PolicyRestriction.DISALLOW_MOUNT_PHYSICAL_MEDIA);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            FactoryResetProtectionPolicy frpPolicy = dpm.getFactoryResetProtectionPolicy(adminComponent);
            if (frpPolicy != null && frpPolicy.isFactoryResetProtectionEnabled()) {
                restrictions.add(PolicyRestriction.FACTORY_RESET_PROTECTION);
            }
        }
        return restrictions;
    }
}
