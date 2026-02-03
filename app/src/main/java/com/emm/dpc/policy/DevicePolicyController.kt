package com.emm.dpc.policy

import android.app.admin.DevicePolicyManager
import android.app.admin.FactoryResetProtectionPolicy
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central controller for applying and querying device policies.
 * Only effective when this app is the Device Owner.
 */
@Singleton
class DevicePolicyController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dpm: DevicePolicyManager,
    private val adminComponent: ComponentName
) {

    fun isDeviceOwner(): Boolean = dpm.isDeviceOwnerApp(context.packageName)

    fun isAdminActive(): Boolean = dpm.isAdminActive(adminComponent)

    /**
     * Apply or clear user restrictions. Only takes effect when app is Device Owner.
     */
    fun setFactoryResetDisallowed(disallow: Boolean): Result<Unit> = runCatching {
        requireDeviceOwner()
        if (disallow) {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
        } else {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
        }
    }

    fun setMountPhysicalMediaDisallowed(disallow: Boolean): Result<Unit> = runCatching {
        requireDeviceOwner()
        if (disallow) {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA)
        } else {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA)
        }
    }

    /**
     * Set Factory Reset Protection policy (API 30+).
     * When enabled with accounts, device can only be unlocked after untrusted factory reset by those accounts.
     */
    fun setFactoryResetProtectionPolicy(enabled: Boolean, accountNames: List<String>? = null): Result<Unit> = runCatching {
        requireDeviceOwner()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return@runCatching
        val policy = FactoryResetProtectionPolicy.Builder()
            .setFactoryResetProtectionEnabled(enabled)
            .apply {
                accountNames?.let { setFactoryResetProtectionAccounts(it) }
            }
            .build()
        dpm.setFactoryResetProtectionPolicy(adminComponent, policy)
    }

    private fun requireDeviceOwner() {
        check(isDeviceOwner()) { "App is not Device Owner. Policy changes require Device Owner." }
    }

    fun getActiveRestrictions(): List<PolicyRestriction> {
        if (!isDeviceOwner()) return emptyList()
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager ?: return emptyList()
        val restrictions = mutableListOf<PolicyRestriction>()
        val applied = userManager.getUserRestrictions()
        if (applied.getBoolean(UserManager.DISALLOW_FACTORY_RESET, false)) {
            restrictions.add(PolicyRestriction.DISALLOW_FACTORY_RESET)
        }
        if (applied.getBoolean(UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA, false)) {
            restrictions.add(PolicyRestriction.DISALLOW_MOUNT_PHYSICAL_MEDIA)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val frpPolicy = dpm.getFactoryResetProtectionPolicy(adminComponent)
            if (frpPolicy?.isFactoryResetProtectionEnabled == true) {
                restrictions.add(PolicyRestriction.FACTORY_RESET_PROTECTION)
            }
        }
        return restrictions
    }
}

enum class PolicyRestriction(val displayName: String) {
    DISALLOW_FACTORY_RESET("Block factory reset"),
    DISALLOW_MOUNT_PHYSICAL_MEDIA("Block physical media (USB storage)"),
    FACTORY_RESET_PROTECTION("Factory Reset Protection (FRP) enabled")
}
