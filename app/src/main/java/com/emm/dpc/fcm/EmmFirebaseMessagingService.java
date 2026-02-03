package com.emm.dpc.fcm;

import android.util.Log;

import com.emm.dpc.policy.DevicePolicyController;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collections;

import dagger.hilt.android.AndroidEntryPoint;

import javax.inject.Inject;

/**
 * Handles FCM data payloads and maps them to DevicePolicyManager actions.
 * Example payload: { "action": "lock_factory_reset" }
 */
@AndroidEntryPoint
public class EmmFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "EmmFCM";
    private static final String KEY_ACTION = "action";
    private static final String KEY_ACCOUNTS = "accounts";

    public static final String ACTION_LOCK_FACTORY_RESET = "lock_factory_reset";
    public static final String ACTION_UNLOCK_FACTORY_RESET = "unlock_factory_reset";
    public static final String ACTION_LOCK_PHYSICAL_MEDIA = "lock_physical_media";
    public static final String ACTION_UNLOCK_PHYSICAL_MEDIA = "unlock_physical_media";
    public static final String ACTION_ENABLE_FRP = "enable_frp";
    public static final String ACTION_DISABLE_FRP = "disable_frp";

    @Inject
    DevicePolicyController policyController;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Map<String, String> data = remoteMessage.getData();
        if (data == null) return;
        String action = data.get(KEY_ACTION);
        if (action == null) return;
        handleAction(action, data);
    }

    private void handleAction(String action, Map<String, String> data) {
        try {
            switch (action) {
                case ACTION_LOCK_FACTORY_RESET:
                    policyController.setFactoryResetDisallowed(true);
                    Log.d(TAG, "Factory reset disallowed");
                    break;
                case ACTION_UNLOCK_FACTORY_RESET:
                    policyController.setFactoryResetDisallowed(false);
                    Log.d(TAG, "Factory reset allowed");
                    break;
                case ACTION_LOCK_PHYSICAL_MEDIA:
                    policyController.setMountPhysicalMediaDisallowed(true);
                    Log.d(TAG, "Physical media mount disallowed");
                    break;
                case ACTION_UNLOCK_PHYSICAL_MEDIA:
                    policyController.setMountPhysicalMediaDisallowed(false);
                    Log.d(TAG, "Physical media mount allowed");
                    break;
                case ACTION_ENABLE_FRP: {
                    String accountsStr = data.get(KEY_ACCOUNTS);
                    List<String> accounts = parseAccounts(accountsStr);
                    policyController.setFactoryResetProtectionPolicy(true, accounts);
                    Log.d(TAG, "FRP enabled");
                    break;
                }
                case ACTION_DISABLE_FRP:
                    policyController.setFactoryResetProtectionPolicy(false, null);
                    Log.d(TAG, "FRP disabled");
                    break;
                default:
                    Log.w(TAG, "Unknown FCM action: " + action);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to apply action: " + action, e);
        }
    }

    private static List<String> parseAccounts(String accountsStr) {
        if (accountsStr == null || accountsStr.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<String> list = new ArrayList<>();
        for (String s : accountsStr.split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "FCM token: " + token);
    }
}
