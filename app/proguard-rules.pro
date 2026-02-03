# Add project specific ProGuard rules here.
# Keep Device Admin and FCM related classes
-keep class com.emm.dpc.receiver.** { *; }
-keep class com.emm.dpc.fcm.** { *; }
# Firebase
-keepattributes Signature
-keepattributes *Annotation*
