# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# --- Scheduler 2.0 ---
# Paper DB stores our model classes with Kryo (reflection on field names).
# Renaming or removing them would make old saved data unreadable after an update.
-keep class com.xve.scheduler.core.** { *; }
-keepclassmembers class com.xve.scheduler.core.** { *; }
-keep class io.paperdb.** { *; }
-keep class com.esotericsoftware.** { *; }
-keep class de.javakaffee.kryoserializers.** { *; }
-keep class org.objenesis.** { *; }
-dontwarn com.esotericsoftware.**
-dontwarn org.objenesis.**
-dontwarn sun.misc.Unsafe
-dontwarn java.beans.**
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
