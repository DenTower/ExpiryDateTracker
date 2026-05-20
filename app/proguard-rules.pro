# =============================================================================
# ProducTime — release shrink/obfuscate rules
# =============================================================================

# Keep crash-friendly file/line info
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# -----------------------------------------------------------------------------
# Kotlin
# -----------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeVisibleTypeAnnotations
-keepattributes AnnotationDefault
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes Exceptions

# Kotlinx Coroutines (Play Services integration uses reflection)
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }

# -----------------------------------------------------------------------------
# kotlinx.serialization
# -----------------------------------------------------------------------------
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep generated serializers (named "Companion" + $$serializer fields)
-keepclassmembers class **$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.expirydatetracker.**$$serializer { *; }
-keepclassmembers class com.example.expirydatetracker.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.expirydatetracker.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# -----------------------------------------------------------------------------
# Hilt / Dagger
# -----------------------------------------------------------------------------
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep,allowobfuscation @interface dagger.**
-keep,allowobfuscation @interface javax.inject.**
-keep class javax.inject.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.hilt.work.HiltWorkerFactory { *; }
-keep,allowobfuscation @dagger.hilt.android.HiltAndroidApp class *
-keep,allowobfuscation @dagger.hilt.android.AndroidEntryPoint class *

# -----------------------------------------------------------------------------
# Room
# -----------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers @androidx.room.Entity class * { <fields>; }

# -----------------------------------------------------------------------------
# WorkManager + AssistedInject (HiltWorker)
# -----------------------------------------------------------------------------
-keep class androidx.work.impl.background.systemjob.SystemJobService { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }

# -----------------------------------------------------------------------------
# Ktor Client (CIO)
# -----------------------------------------------------------------------------
-dontwarn io.netty.**
-dontwarn org.slf4j.**

-keep class io.ktor.client.** { *; }
-keep class io.ktor.client.engine.cio.** { *; }
-keep class io.ktor.client.plugins.** { *; }
-keep class io.ktor.serialization.kotlinx.json.** { *; }
-keep class io.ktor.utils.io.** { *; }
-keep class io.ktor.util.** { *; }
-keepclassmembers class io.ktor.** { *; }

-dontwarn io.ktor.**
-dontwarn kotlinx.atomicfu.**

# -----------------------------------------------------------------------------
# ML Kit (text recognition + barcode scanning)
# -----------------------------------------------------------------------------
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_** { *; }
-keep class com.google.android.gms.internal.mlkit_common.** { *; }
-dontwarn com.google.mlkit.**

# -----------------------------------------------------------------------------
# AndroidX CameraX
# -----------------------------------------------------------------------------
-keep class androidx.camera.** { *; }

# -----------------------------------------------------------------------------
# Coil
# -----------------------------------------------------------------------------
-dontwarn coil.**

# -----------------------------------------------------------------------------
# OkHttp / Conscrypt (transitive via Ktor/ML Kit) — common quiet rules
# -----------------------------------------------------------------------------
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# -----------------------------------------------------------------------------
# Project DTOs — kept by @Serializable rules above. Add explicit safety net:
# -----------------------------------------------------------------------------
-keep class com.example.expirydatetracker.data.remote.dto.** { *; }
-keep class com.example.expirydatetracker.data.local.** { *; }
-keep class com.example.expirydatetracker.domain.model.** { *; }
