# Add project specific ProGuard rules here.
# This app ships with minifyEnabled false by default (see app/build.gradle.kts),
# so these rules are provided for completeness if the user later enables R8/ProGuard
# when generating a signed release build.

-keep class com.academy.manager.data.** { *; }
-keep class androidx.room.** { *; }
-dontwarn org.jetbrains.annotations.**
