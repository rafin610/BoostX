# Room & Coroutines
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Haze blur reflection/runtime guards
-dontwarn dev.chrisbanes.haze.**

# AndroidX DataStore & Domain Models
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.boostx.app.domain.model.** { *; }
-keep class com.boostx.app.shizuku.** { *; }
-keep class com.boostx.app.data.shizuku.ShizukuMemoryUserService {
    public <init>();
    *;
}
-keep class rikka.shizuku.** { *; }
-dontwarn rikka.shizuku.**
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
