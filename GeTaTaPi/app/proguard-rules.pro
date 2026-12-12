# ===========================================
# Retrofit
# ===========================================
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# ===========================================
# OkHttp
# ===========================================
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# ===========================================
# Gson (модели DTO)
# ===========================================
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.kironillo.data.remote.dto.** { *; }
-keep class com.kironillo.data.remote.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-dontwarn sun.misc.**

# ===========================================
# Hilt / Dagger
# ===========================================
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper
-keepclasseswithmembernames class * { @javax.inject.Inject <init>(...); }
-keepclasseswithmembernames class * { @javax.inject.Inject <fields>; }

# ===========================================
# Kotlin Coroutines
# ===========================================
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-dontwarn kotlinx.coroutines.**

# ===========================================
# Jetpack Compose
# ===========================================
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# ===========================================
# osmdroid (если добавляете карту)
# ===========================================
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# ===========================================
# Сохраняем имена доменных моделей (для Gson)
# ===========================================
-keep class com.kironillo.domain.model.** { *; }
