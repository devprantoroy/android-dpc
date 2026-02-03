package com.emm.dpc.receiver

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PersistableBundle
import android.os.UserManager
import android.util.Log
import android.widget.Toast

/**
 * Handles device administrator lifecycle and policy events.
 * This receiver must be the component set as Device Owner via ADB.
 */
class EmmDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device admin enabled")
        Toast.makeText(context, "EMM Device Admin enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device admin disabled")
        Toast.makeText(context, "EMM Device Admin disabled", Toast.LENGTH_SHORT).show()
    }

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        Log.d(TAG, "Profile provisioning complete")

        val adminExtras = getAdminExtrasBundle(intent) ?: return
        if (!adminExtras.getBoolean(KEY_PREVENT_RESET, false)) return

        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return
        val admin = ComponentName(context, EmmDeviceAdminReceiver::class.java)
        if (!dpm.isDeviceOwnerApp(context.packageName)) {
            Log.w(TAG, "prevent_reset in admin extras but app is not device owner; skipping DISALLOW_FACTORY_RESET")
            return
        }
        try {
            dpm.addUserRestriction(admin, UserManager.DISALLOW_FACTORY_RESET)
            Log.d(TAG, "Applied DISALLOW_FACTORY_RESET from provisioning admin extras (prevent_reset=true)")
            Toast.makeText(context, "Factory reset restricted by policy", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to add DISALLOW_FACTORY_RESET", e)
        }
    }

    /**
     * Reads PROVISIONING_ADMIN_EXTRAS_BUNDLE from the provisioning intent.
     */
    private fun getAdminExtrasBundle(intent: Intent): PersistableBundle? {
        val key = DevicePolicyManager.EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(key, PersistableBundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(key)
        }
    }

    override fun onLockTaskModeEntering(context: Context, intent: Intent, pkg: String) {
        super.onLockTaskModeEntering(context, intent, pkg)
        Log.d(TAG, "Lock task mode entering: $pkg")
    }

    override fun onLockTaskModeExiting(context: Context, intent: Intent) {
        super.onLockTaskModeExiting(context, intent)
        Log.d(TAG, "Lock task mode exiting")
    }

    override fun onPasswordChanged(context: Context, intent: Intent) {
        super.onPasswordChanged(context, intent)
        Log.d(TAG, "Password changed")
    }

    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        Log.d(TAG, "Password failed")
    }

    companion object {
        private const val TAG = "EmmDeviceAdminReceiver"
        /** Key in admin extras bundle: when true, DISALLOW_FACTORY_RESET is applied at provisioning complete. */
        private const val KEY_PREVENT_RESET = "prevent_reset"
    }
}
