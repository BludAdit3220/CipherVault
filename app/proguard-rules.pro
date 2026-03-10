# CipherVault ProGuard Rules

# Keep crypto classes intact - critical for correct operation
-keep class com.ciphervault.CryptoEngine { *; }
-keep class com.ciphervault.FileUtils { *; }

# Keep javax.crypto
-keep class javax.crypto.** { *; }
-keep class javax.crypto.spec.** { *; }
-keep class java.security.** { *; }

# AndroidX
-keep class androidx.** { *; }
-dontwarn androidx.**

# Material Components
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# General Android rules
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.view.View
