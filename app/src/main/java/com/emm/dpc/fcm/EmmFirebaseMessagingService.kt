package com.emm.dpc.fcm

import android.util.Log
import com.emm.dpc.policy.DevicePolicyController
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles FCM data payloads and maps them to DevicePolicyManager actions.
 * Example payload: { "action": "lock_factory_reset" } or { "action": "unlock_factory_reset" }
 */
@AndroidEntryPoint
class EmmFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var policyController: DevicePolicyController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data ?: return
        val action = data[KEY_ACTION] ?: return
        serviceScope.launch {
            handleAction(action, data)
        }
    }

    private fun handleAction(action: String, data: Map<String, String>) {
        when (action) {
            ACTION_LOCK_FACTORY_RESET -> {
                policyController.setFactoryResetDisallowed(true).fold(
                    onSuccess = { Log.d(TAG, "Factory reset disallowed") },
                    onFailure = { Log.e(TAG, "Failed to set factory reset restriction", it) }
                )
            }
            ACTION_UNLOCK_FACTORY_RESET -> {
                policyController.setFactoryResetDisallowed(false).fold(
                    onSuccess = { Log.d(TAG, "Factory reset allowed") },
                    onFailure = { Log.e(TAG, "Failed to clear factory reset restriction", it) }
                )
            }
            ACTION_LOCK_PHYSICAL_MEDIA -> {
                policyController.setMountPhysicalMediaDisallowed(true).fold(
                    onSuccess = { Log.d(TAG, "Physical media mount disallowed") },
                    onFailure = { Log.e(TAG, "Failed to set physical media restriction", it) }
                )
            }
            ACTION_UNLOCK_PHYSICAL_MEDIA -> {
                policyController.setMountPhysicalMediaDisallowed(false).fold(
                    onSuccess = { Log.d(TAG, "Physical media mount allowed") },
                    onFailure = { Log.e(TAG, "Failed to clear physical media restriction", it) }
                )
            }
            ACTION_ENABLE_FRP -> {
                val accounts = data[KEY_ACCOUNTS]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
                policyController.setFactoryResetProtectionPolicy(true, accounts).fold(
                    onSuccess = { Log.d(TAG, "FRP enabled") },
                    onFailure = { Log.e(TAG, "Failed to set FRP policy", it) }
                )
            }
            ACTION_DISABLE_FRP -> {
                policyController.setFactoryResetProtectionPolicy(false).fold(
                    onSuccess = { Log.d(TAG, "FRP disabled") },
                    onFailure = { Log.e(TAG, "Failed to clear FRP policy", it) }
                )
            }
            else -> Log.w(TAG, "Unknown FCM action: $action")
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token: $token")
        // Send token to your backend for targeting this device
    }

    companion object {
        private const val TAG = "EmmFCM"
        private const val KEY_ACTION = "action"
        private const val KEY_ACCOUNTS = "accounts"

        const val ACTION_LOCK_FACTORY_RESET = "lock_factory_reset"
        const val ACTION_UNLOCK_FACTORY_RESET = "unlock_factory_reset"
        const val ACTION_LOCK_PHYSICAL_MEDIA = "lock_physical_media"
        const val ACTION_UNLOCK_PHYSICAL_MEDIA = "unlock_physical_media"
        const val ACTION_ENABLE_FRP = "enable_frp"
        const val ACTION_DISABLE_FRP = "disable_frp"
    }
}
