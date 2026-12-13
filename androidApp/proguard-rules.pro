# LearnFarMore Android R8 / ProGuard rules
# Keep rules are intentionally minimal and scoped to runtime reflection / serialization needs.

# Preserve generic signatures, annotations, and inner-class metadata required by
# kotlinx.serialization, Navigation Compose type-safe routes, and Kotlin metadata.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# ---------------------------------------------------------------------------
# kotlinx.serialization
# ---------------------------------------------------------------------------
# Keep serializer() entry points on @Serializable classes, objects, and companions
# (covers Navigation Compose routes, API DTOs, domain models, and sealed LhMessage subtypes).
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep generated $$serializer classes and @Serializable model structure in app packages.
-keep,includedescriptorclasses class com.esum.learnfarmore.**$$serializer { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.esum.learnfarmore.** {
    *** Companion;
}
-keepclasseswithmembers class com.esum.learnfarmore.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class com.esum.learnfarmore.**$Companion {
    *** $$INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.esum.learnfarmore.** {
    <fields>;
    <init>(...);
}

# Keep enum values()/valueOf() for @Serializable enums serialized by name.
-keepclassmembers enum com.esum.learnfarmore.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---------------------------------------------------------------------------
# Ktor / OkHttp
# ---------------------------------------------------------------------------
# Keep ServiceLoader-discovered Ktor client engine containers.
-keep class * implements io.ktor.client.HttpClientEngineContainer {
    <init>();
}

# Preserve Ktor network/timeout exception names inspected by ModelClient.friendlyError().
-keepnames class io.ktor.client.network.**
-keepnames class io.ktor.client.plugins.HttpRequestTimeoutException
-keepnames class io.ktor.util.network.UnresolvedAddressException

# ---------------------------------------------------------------------------
# Compose / Coroutines / Android Keystore
# ---------------------------------------------------------------------------
# Jetpack Compose, Compose Multiplatform, kotlinx.coroutines, and OkHttp ship
# their own consumer ProGuard rules in their AARs/JARs.
# AndroidSecretStore uses framework AndroidKeyStore and javax.crypto APIs directly
# (no androidx.security.crypto dependency), so no extra crypto keep rules are needed.
