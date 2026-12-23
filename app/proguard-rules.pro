# Tarapur Help & Seva - R8 / ProGuard Obfuscation & Shrink Rules
# Preserves reflection-dependent Firestore, Room, Auth, and networking models
# while obfuscating application logic and security checks.

# Keep standard line-number metadata stripped of real source filenames
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-renamesourcefileattribute SourceFile

# Preserve Firestore & Room data models used with reflection (toObject / serialization)
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** { *; }

# Keep Firebase Firestore annotations & model constructors
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
    @com.google.firebase.firestore.Exclude <fields>;
}

# Keep Room database implementations & generated DAOs
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Jetpack Credential Manager & Google Identity Services classes
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# OkHttp optional platform dependencies (prevents R8 missing-class warnings)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Strip verbose, debug, and info logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
