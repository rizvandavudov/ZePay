# ================== ZEPAY PROGUARD (RELEASE) ==================

# Kaynak fayl adı və sətir nömrələrini saxla (crash stack üçün faydalıdır)
-keepattributes SourceFile,LineNumberTable,Signature,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations
-renamesourcefileattribute SourceFile

# ================== ROOM ==================
# Room annotasiyaları, generasiya və DB bazası
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# DAO və entity-lər (paket yeri dəyişərsə də təhlükəsiz qalmaq üçün annotasiya əsaslı saxla)
-keep class * {
    @androidx.room.* <fields>;
    @androidx.room.* <methods>;
    @androidx.room.* <init>(...);
}

# Sənin data paketini də sahə adları ilə saxla (Gson üçün önəmli)
-keep class com.example.zepay.data.entities.** { *; }
-keepclassmembers class com.example.zepay.data.entities.** { <fields>; }

# ================== HILT / DAGGER ==================
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-dontwarn dagger.hilt.internal.**
# Hilt Application və ViewModel-lər
-keep class * extends android.app.Application { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
# Hilt tərəfindən generasiya olunan prefikslər
-keep class hilt_aggregated_deps.** { *; }
-keep class dagger.hilt.internal.generated.** { *; }
-keep class **_HiltModules { *; }
-keep class Hilt_* { *; }
-keep class * extends dagger.hilt.android.internal.lifecycle.HiltViewModelFactory { *; }

# ================== GSON ==================
-keepattributes Signature
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken { *; }

# (Əgər Gson field adları ilə işləyirsə və @SerializedName istifadə etmirsə)
-keepclassmembers class com.example.zepay.repository.BackupData { <fields>; }
-keepclassmembers class com.example.zepay.data.entities.** { <fields>; }

# ================== COMPOSE ==================
# Compose runtime/UI saxla (AGP 8 + R8 ilə çox vaxt lazım deyil, amma sabitlik üçün)
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-dontwarn androidx.compose.**

# ================== LOTTIE ==================
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# ================== KOTLIN / COROUTINES ==================
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-keepclassmembernames class kotlinx.** { volatile <fields>; }
-dontwarn kotlinx.coroutines.**

# ================== JAVA DATE/TIME ==================
-keep class java.time.** { *; }

# ================== LOG OPTİMİZASİYALARI ==================
# Release-də Log çağırışlarını sil (side-effects yoxdur)
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
    public static *** wtf(...);
}

# System.out/err
-assumenosideeffects class java.io.PrintStream {
    public void println(...);
    public void print(...);
}

# ================== DİGƏR XƏBƏRDARLIQLAR ==================
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
