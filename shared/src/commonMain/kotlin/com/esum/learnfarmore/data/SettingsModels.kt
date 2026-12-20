package com.esum.learnfarmore.data

import kotlinx.serialization.Serializable

@Serializable
enum class ProviderKind(val defaultModel: String) {
    ANTHROPIC("claude-sonnet-4-5"),
    OPENAI_COMPATIBLE("gpt-5"),
    GROK("grok-4.7"),
}

@Serializable
enum class SessionDisplayMode {
    FOCUS,
    CHAT,
    CARDS,
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
enum class ThemeStyle(val displayName: String, val subtitle: String) {
    NORMAL("Normal", "Earth Study · Warm paper"),
    DIGITAL_ART("Digital Art", "Chroma Studio · Vibrant"),
    SCI_FI("Sci-Fi", "Orbital HUD · Neon"),
    HIGH_CONTRAST("High Contrast", "WCAG AAA · Bold"),
    FOCUS("Focus", "Deep Focus · Calm slate"),
}

@Serializable
enum class NormalAccentColor(val displayName: String) {
    ROASTED_PECAN("Pecan"),
    SAGE_MOSS("Sage"),
    OCEAN_SLATE("Ocean"),
    TERRACOTTA_CLAY("Terracotta"),
    AMBER_OCHRE("Ochre"),
    DEEP_PLUM("Plum"),
    COBALT_INK("Cobalt"),
    CHARCOAL_STONE("Charcoal"),
}

@Serializable
enum class FontSizePreset(val scale: Float) {
    SMALL(0.9f),
    DEFAULT(1.0f),
    LARGE(1.15f),
}

@Serializable
enum class AppLanguage(
    val code: String,
    val displayName: String,
    val englishName: String,
    val isRtl: Boolean,
) {
    ENGLISH("en", "English", "English", false),
    PERSIAN("fa", "فارسی (Persian)", "Persian", true),
    ARABIC("ar", "العربية", "Arabic", true),
    SPANISH("es", "Español", "Spanish", false),
    FRENCH("fr", "Français", "French", false),
    GERMAN("de", "Deutsch", "German", false),
    RUSSIAN("ru", "Русский", "Russian", false),
    CHINESE("zh", "简体中文", "Chinese (Simplified)", false),
    JAPANESE("ja", "日本語", "Japanese", false),
    KOREAN("ko", "한국어", "Korean", false),
}

@Serializable
data class SavedToken(
    val id: String,
    val provider: ProviderKind,
    val label: String = "",
    val model: String = provider.defaultModel,
    val baseUrl: String = "",
    val keyHint: String = "",
    val fastModel: String = "",
) {
    fun requiresApiKey(): Boolean = requiresApiKey(provider, baseUrl)
}

internal fun requiresApiKey(provider: ProviderKind, baseUrl: String): Boolean =
    provider != ProviderKind.OPENAI_COMPATIBLE || baseUrl.isBlank()

fun maskApiKey(rawKey: String): String {
    val trimmed = rawKey.trim()
    return when {
        trimmed.isEmpty() -> ""
        trimmed.length >= 8 -> "••••${trimmed.takeLast(4)}"
        else -> "••••"
    }
}

@Serializable
data class ProviderSettings(
    val provider: ProviderKind = ProviderKind.ANTHROPIC,
    val model: String = ProviderKind.ANTHROPIC.defaultModel,
    /** Empty means the provider's public endpoint. */
    val baseUrl: String = "",
    /** Testing flag: caps probe questions per session. Null lets the teacher decide when probing is done. */
    val probeLimit: Int? = null,
    val defaultSessionMode: SessionDisplayMode = SessionDisplayMode.FOCUS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themeStyle: ThemeStyle = ThemeStyle.NORMAL,
    val normalAccentColor: NormalAccentColor = NormalAccentColor.ROASTED_PECAN,
    val fontSize: FontSizePreset = FontSizePreset.DEFAULT,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val savedTokens: List<SavedToken> = emptyList(),
    val activeTokenId: String? = null,
    val fastModel: String = "",
    val allowWrittenQuestions: Boolean = false,
) {
    /** Only a custom OpenAI-compatible endpoint (for example a local server) may run without a key. */
    fun requiresApiKey(): Boolean = requiresApiKey(provider, baseUrl)

    fun activeToken(): SavedToken? = activeTokenId?.let { id -> savedTokens.firstOrNull { it.id == id } }

    fun backgroundModel(): String = fastModel.trim().ifBlank { model }
}
