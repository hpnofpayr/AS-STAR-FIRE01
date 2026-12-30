# Hardened R8 / ProGuard rules for AS Star Fire

# Strip verbose/debug/info logs from release builds so runtime details are never leaked
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Hide original source file names in obfuscated stack traces
-renamesourcefileattribute SourceFile

# Preserve Firestore data models annotated with @Keep
-keep @androidx.annotation.Keep class * { *; }

# Keep Agora native voice SDK bindings intact
-keep class io.agora.** { *; }
-dontwarn io.agora.**

# Keep ML Kit face detection bindings intact
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
