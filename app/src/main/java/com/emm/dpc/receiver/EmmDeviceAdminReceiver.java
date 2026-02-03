package com.emm.dpc.receiver;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PersistableBundle;
import android.os.UserManager;
import android.util.Log;
import android.widget.Toast;

/**
 * Handles device administrator lifecycle and policy events.
 * This receiver must be the component set as Device Owner via ADB.
 */
public class EmmDeviceAdminReceiver extends DeviceAdminReceiver {

    private static final String TAG = "EmmDeviceAdminReceiver";
    /** Key in admin extras bundle: when true, DISALLOW_FACTORY_RESET is applied at provisioning complete. */
    private static final String KEY_PREVENT_RESET = "prevent_reset";

    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Log.d(TAG, "Device admin enabled");
        Toast.makeText(context, "EMM Device Admin enabled", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        super.onDisabled(context, intent);
        Log.d(TAG, "Device admin disabled");
        Toast.makeText(context, "EMM Device Admin disabled", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onProfileProvisioningComplete(Context context, Intent intent) {
        super.onProfileProvisioningComplete(context, intent);
        Log.d(TAG, "Profile provisioning complete");

        PersistableBundle adminExtras = getAdminExtrasBundle(intent);
        if (adminExtras == null || !adminExtras.getBoolean(KEY_PREVENT_RESET, false)) {
            return;
        }

        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm == null) return;

        ComponentName admin = new ComponentName(context, EmmDeviceAdminReceiver.class);
        if (!dpm.isDeviceOwnerApp(context.getPackageName())) {
            Log.w(TAG, "prevent_reset in admin extras but app is not device owner; skipping DISALLOW_FACTORY_RESET");
            return;
        }
        try {
            dpm.addUserRestriction(admin, UserManager.DISALLOW_FACTORY_RESET);
            Log.d(TAG, "Applied DISALLOW_FACTORY_RESET from provisioning admin extras (prevent_reset=true)");
            Toast.makeText(context, "Factory reset restricted by policy", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            Log.e(TAG, "Failed to add DISALLOW_FACTORY_RESET", e);
        }
    }

    /**
     * Reads PROVISIONING_ADMIN_EXTRAS_BUNDLE from the provisioning intent.
     */
    private PersistableBundle getAdminExtrasBundle(Intent intent) {
        String key = DevicePolicyManager.EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(key, PersistableBundle.class);
        } else {
            return intent.getParcelableExtra(key);
        }
    }

    @Override
    public void onLockTaskModeEntering(Context context, Intent intent, String pkg) {
        super.onLockTaskModeEntering(context, intent, pkg);
        Log.d(TAG, "Lock task mode entering: " + pkg);
    }

    @Override
    public void onLockTaskModeExiting(Context context, Intent intent) {
        super.onLockTaskModeExiting(context, intent);
        Log.d(TAG, "Lock task mode exiting");
    }

    @Override
    public void onPasswordChanged(Context context, Intent intent) {
        super.onPasswordChanged(context, intent);
        Log.d(TAG, "Password changed");
    }

    @Override
    public void onPasswordFailed(Context context, Intent intent) {
        super.onPasswordFailed(context, intent);
        Log.d(TAG, "Password failed");
    }
}
