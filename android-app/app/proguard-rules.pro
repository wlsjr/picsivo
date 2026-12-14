# ProGuard/R8 rules for PicSivo

# Keep JNI functions
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class com.wlsjr.picsivo.app.compress.PicsivoEngine {
    *;
}

# Keep Room entities
-keep class com.wlsjr.picsivo.app.data.local.CompressionRecord { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Keep Hilt
-dontwarn dagger.**
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel

# Keep new ViewModels
-keep class com.wlsjr.picsivo.app.viewmodel.HistoryViewModel { *; }
-keep class com.wlsjr.picsivo.app.viewmodel.DetailViewModel { *; }

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }
-keepattributes *Annotation*

# Keep Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep data classes used in serialization
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Coil
-dontwarn coil.**
