# Add project specific ProGuard rules here.
# Keep Retrofit
-keepattributes Signature
-keepattributes *Annotation*

# Keep Gson
-keep class dev.leaderboard.sdk.core.models.** { *; }
