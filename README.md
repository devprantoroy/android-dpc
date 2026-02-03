# EMM Device Policy Controller (DPC)

A professional Android Enterprise Mobility Management (EMM) application that acts as a **Device Policy Controller (DPC)**. Built with **Java**, View-based UI (Material Components), Hilt, and LiveData.

## Features

- **DeviceAdminReceiver**: Handles device administrator lifecycle and policy events.
- **DevicePolicyManager**: Enforces:
  - `DISALLOW_FACTORY_RESET` – block factory reset from Settings
  - `DISALLOW_MOUNT_PHYSICAL_MEDIA` – block mounting physical/USB storage
  - **Factory Reset Protection (FRP)** – `setFactoryResetProtectionPolicy` (API 30+) to lock device to accounts after untrusted factory reset
- **FCM**: Firebase Cloud Messaging data payloads trigger policy actions (e.g. `{"action": "lock_factory_reset"}`).
- **Dashboard**: View-based UI (Material Toolbar, Cards) showing Device Owner status and active restrictions.

## Requirements

- Android 11 (API 30) or higher (minSdk 30 for FRP policy).
- Device **must** be provisioned with this app as **Device Owner** for policies to take effect (see below).

## Provisioning as Device Owner (ADB)

**Device Owner cannot be set through the normal device UI.** It must be set via ADB on a device with **no accounts** (no Google account, no secondary user). Factory reset the device, skip adding any account, then:

1. Install the app (e.g. from Android Studio or `adb install app/build/outputs/apk/debug/app-debug.apk`).

2. **Remove the app from the launcher** (so the device has no launcher). Device Owner can only be set when there is no existing user setup (or when the device has no launcher, depending on OEM). The common approach is to use a **setup wizard** or to run the command right after a factory reset before the user adds an account.

   For **testing on a clean device** (factory reset, no accounts added):

   ```bash
   # Ensure the device has no accounts and only one user
   adb shell pm list users

   # Set this app as Device Owner (replace with your package and receiver class)
   adb shell dpm set-device-owner com.emm.dpc/.receiver.EmmDeviceAdminReceiver
   ```

   If you see `Not allowed to set the device owner because there are already some accounts on the device`, remove all accounts and try again, or use a fresh factory reset.

3. **Re-enable the launcher** (optional): If you had to hide the launcher to set Device Owner, you can re-enable it after:

   ```bash
   adb shell pm enable com.emm.dpc
   adb shell cmd package set-home-activity com.emm.dpc/.ui.MainActivity
   ```

   Or simply launch the app from `adb shell am start -n com.emm.dpc/.ui.MainActivity`.

### Clearing Device Owner (for testing)

```bash
adb shell dpm remove-active-admin com.emm.dpc/.receiver.EmmDeviceAdminReceiver
```

## FCM Data Payloads

Send **data** messages (not notification-only) with an `action` key. Supported actions:

| Action | Effect |
|--------|--------|
| `lock_factory_reset` | Enable DISALLOW_FACTORY_RESET |
| `unlock_factory_reset` | Clear DISALLOW_FACTORY_RESET |
| `lock_physical_media` | Enable DISALLOW_MOUNT_PHYSICAL_MEDIA |
| `unlock_physical_media` | Clear DISALLOW_MOUNT_PHYSICAL_MEDIA |
| `enable_frp` | Enable FRP (optional `accounts` comma-separated in payload) |
| `disable_frp` | Disable FRP |

Example JSON payload:

```json
{"action": "lock_factory_reset"}
```

With accounts for FRP:

```json
{"action": "enable_frp", "accounts": "user@example.com,admin@example.com"}
```

## Firebase Setup

1. Create a project in [Firebase Console](https://console.firebase.google.com).
2. Add an Android app with package name `com.emm.dpc`.
3. Download `google-services.json` from the Firebase Console and **replace** the placeholder at `app/google-services.json`.
4. Build and run; FCM will register and you can target the device using the token logged in `EmmFirebaseMessagingService.onNewToken`.

## Permissions (AndroidManifest)

- `BIND_DEVICE_ADMIN` – required for the Device Admin receiver.
- `MANAGE_DEVICE_ADMIN` – declared as requested; may be restricted to system/signature on some devices.
- `INTERNET` – for FCM and network.

## Architecture

- **Hilt** for dependency injection (`DevicePolicyManager`, `ComponentName`, `DevicePolicyController`).
- **ViewModel** + **LiveData** for the dashboard UI state.
- **ViewBinding** and XML layouts for the status dashboard (Device Owner yes/no, active restrictions list).

## Project structure

```
app/src/main/java/com/emm/dpc/
├── EmmApplication.java
├── di/AppModule.java
├── receiver/EmmDeviceAdminReceiver.java
├── policy/DevicePolicyController.java
├── policy/PolicyRestriction.java
├── fcm/EmmFirebaseMessagingService.java
└── ui/
    ├── MainActivity.java
    ├── EmDashboardViewModel.java
    └── DashboardState.java
```

## License

Use for evaluation and development. Ensure compliance with Android Enterprise and your organization’s policies before production deployment.
