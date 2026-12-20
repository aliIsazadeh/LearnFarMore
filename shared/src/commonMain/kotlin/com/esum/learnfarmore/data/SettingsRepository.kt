package com.esum.learnfarmore.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

class SettingsRepository(
    private val store: JsonFileStore,
    private val secrets: SecretStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val mutex = Mutex()
    private val _settings = MutableStateFlow(ProviderSettings())
    val settings: StateFlow<ProviderSettings> = _settings.asStateFlow()

    suspend fun load() = withContext(ioDispatcher) {
        mutex.withLock {
            val loaded = runCatching { store.read(FILE, ProviderSettings.serializer()) }.getOrNull() ?: ProviderSettings()
            if (loaded.savedTokens.isEmpty()) {
                val migrated = ProviderKind.entries.mapNotNull { kind ->
                    val legacySecret = secrets.get(legacyKeyName(kind))?.trim()?.takeIf { it.isNotEmpty() }
                        ?: return@mapNotNull null
                    val id = legacyTokenId(kind)
                    secrets.put(tokenKeyName(id), legacySecret)
                    secrets.remove(legacyKeyName(kind))
                    SavedToken(
                        id = id,
                        provider = kind,
                        model = if (kind == loaded.provider) loaded.model else kind.defaultModel,
                        baseUrl = if (kind == loaded.provider) loaded.baseUrl else "",
                        keyHint = maskApiKey(legacySecret),
                        fastModel = if (kind == loaded.provider) loaded.fastModel else "",
                    )
                }
                if (migrated.isNotEmpty()) {
                    val active = migrated.firstOrNull { it.provider == loaded.provider }
                    val updated = loaded.copy(
                        savedTokens = migrated,
                        activeTokenId = active?.id,
                    )
                    store.write(FILE, ProviderSettings.serializer(), updated)
                    _settings.value = updated
                    return@withLock
                }
                _settings.value = loaded
                return@withLock
            }

            val validTokens = loaded.savedTokens.filter {
                !secrets.get(tokenKeyName(it.id)).isNullOrBlank() || !it.requiresApiKey()
            }
            val activeMissing = loaded.activeTokenId != null && validTokens.none { it.id == loaded.activeTokenId }
            if (validTokens.size != loaded.savedTokens.size || activeMissing) {
                val newActive = validTokens.firstOrNull { it.id == loaded.activeTokenId }
                    ?: validTokens.firstOrNull { it.provider == loaded.provider }
                    ?: validTokens.firstOrNull()
                val cleaned = if (newActive != null) {
                    loaded.copy(
                        provider = newActive.provider,
                        model = newActive.model,
                        baseUrl = newActive.baseUrl,
                        fastModel = newActive.fastModel,
                        savedTokens = validTokens,
                        activeTokenId = newActive.id,
                    )
                } else {
                    loaded.copy(
                        savedTokens = validTokens,
                        activeTokenId = null,
                    )
                }
                store.write(FILE, ProviderSettings.serializer(), cleaned)
                _settings.value = cleaned
            } else {
                _settings.value = loaded
            }
        }
    }

    /** A null [apiKey] keeps the stored keys; a non-blank one stacks a new token; a blank one removes the active token for that provider. */
    suspend fun save(
        settings: ProviderSettings,
        apiKey: String?,
        tokenLabel: String = "",
    ) = withContext(ioDispatcher) {
        mutex.withLock {
            val current = _settings.value
            val cleanModel = settings.model.trim().ifEmpty { settings.provider.defaultModel }
            val cleanBaseUrl = settings.baseUrl.trim()
            val cleanFastModel = settings.fastModel.trim()

            val updated = when {
                !apiKey.isNullOrBlank() -> {
                    val trimmedKey = apiKey.trim()
                    val id = Uuid.random().toString()
                    secrets.put(tokenKeyName(id), trimmedKey)
                    val token = SavedToken(
                        id = id,
                        provider = settings.provider,
                        label = tokenLabel.trim(),
                        model = cleanModel,
                        baseUrl = cleanBaseUrl,
                        keyHint = maskApiKey(trimmedKey),
                        fastModel = cleanFastModel,
                    )
                    current.copy(
                        provider = token.provider,
                        model = token.model,
                        baseUrl = token.baseUrl,
                        fastModel = token.fastModel,
                        probeLimit = settings.probeLimit,
                        defaultSessionMode = settings.defaultSessionMode,
                        themeMode = settings.themeMode,
                        themeStyle = settings.themeStyle,
                        normalAccentColor = settings.normalAccentColor,
                        fontSize = settings.fontSize,
                        language = settings.language,
                        allowWrittenQuestions = settings.allowWrittenQuestions,
                        savedTokens = current.savedTokens + token,
                        activeTokenId = token.id,
                    )
                }

                apiKey == null -> {
                    val active = current.activeToken()
                    if (active != null && active.provider == settings.provider) {
                        val updatedTokens = current.savedTokens.map { token ->
                            if (token.id == active.id) {
                                token.copy(model = cleanModel, baseUrl = cleanBaseUrl, fastModel = cleanFastModel)
                            } else {
                                token
                            }
                        }
                        current.copy(
                            provider = settings.provider,
                            model = cleanModel,
                            baseUrl = cleanBaseUrl,
                            fastModel = cleanFastModel,
                            probeLimit = settings.probeLimit,
                            defaultSessionMode = settings.defaultSessionMode,
                            themeMode = settings.themeMode,
                            themeStyle = settings.themeStyle,
                            normalAccentColor = settings.normalAccentColor,
                            fontSize = settings.fontSize,
                            language = settings.language,
                            allowWrittenQuestions = settings.allowWrittenQuestions,
                            savedTokens = updatedTokens,
                            activeTokenId = active.id,
                        )
                    } else {
                        val matching = current.savedTokens.firstOrNull { it.provider == settings.provider }
                        val updatedTokens = if (matching != null) {
                            current.savedTokens.map { token ->
                                if (token.id == matching.id) {
                                    token.copy(model = cleanModel, baseUrl = cleanBaseUrl, fastModel = cleanFastModel)
                                } else {
                                    token
                                }
                            }
                        } else {
                            current.savedTokens
                        }
                        current.copy(
                            provider = settings.provider,
                            model = cleanModel,
                            baseUrl = cleanBaseUrl,
                            fastModel = cleanFastModel,
                            probeLimit = settings.probeLimit,
                            defaultSessionMode = settings.defaultSessionMode,
                            themeMode = settings.themeMode,
                            themeStyle = settings.themeStyle,
                            normalAccentColor = settings.normalAccentColor,
                            fontSize = settings.fontSize,
                            language = settings.language,
                            allowWrittenQuestions = settings.allowWrittenQuestions,
                            savedTokens = updatedTokens,
                            activeTokenId = matching?.id,
                        )
                    }
                }

                else -> {
                    // Non-null blank apiKey removes only the active token for this provider (if any) and legacy key.
                    secrets.remove(legacyKeyName(settings.provider))
                    val active = current.activeToken()
                    if (active != null && active.provider == settings.provider) {
                        secrets.remove(tokenKeyName(active.id))
                        if (active.id == legacyTokenId(active.provider)) {
                            secrets.remove(legacyKeyName(active.provider))
                        }
                        val remaining = current.savedTokens.filterNot { it.id == active.id }
                        val next = remaining.firstOrNull { it.provider == settings.provider } ?: remaining.firstOrNull()
                        if (next != null) {
                            current.copy(
                                provider = next.provider,
                                model = next.model,
                                baseUrl = next.baseUrl,
                                fastModel = next.fastModel,
                                probeLimit = settings.probeLimit,
                                defaultSessionMode = settings.defaultSessionMode,
                                themeMode = settings.themeMode,
                                themeStyle = settings.themeStyle,
                                normalAccentColor = settings.normalAccentColor,
                                fontSize = settings.fontSize,
                                language = settings.language,
                                allowWrittenQuestions = settings.allowWrittenQuestions,
                                savedTokens = remaining,
                                activeTokenId = next.id,
                            )
                        } else {
                            current.copy(
                                provider = settings.provider,
                                model = cleanModel,
                                baseUrl = cleanBaseUrl,
                                fastModel = cleanFastModel,
                                probeLimit = settings.probeLimit,
                                defaultSessionMode = settings.defaultSessionMode,
                                themeMode = settings.themeMode,
                                themeStyle = settings.themeStyle,
                                normalAccentColor = settings.normalAccentColor,
                                fontSize = settings.fontSize,
                                language = settings.language,
                                allowWrittenQuestions = settings.allowWrittenQuestions,
                                savedTokens = remaining,
                                activeTokenId = null,
                            )
                        }
                    } else {
                        current.copy(
                            provider = settings.provider,
                            model = cleanModel,
                            baseUrl = cleanBaseUrl,
                            fastModel = cleanFastModel,
                            probeLimit = settings.probeLimit,
                            defaultSessionMode = settings.defaultSessionMode,
                            themeMode = settings.themeMode,
                            themeStyle = settings.themeStyle,
                            normalAccentColor = settings.normalAccentColor,
                            fontSize = settings.fontSize,
                            language = settings.language,
                            allowWrittenQuestions = settings.allowWrittenQuestions,
                        )
                    }
                }
            }

            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    /** Updates appearance preferences immediately without modifying saved API tokens. */
    suspend fun updateAppearance(
        themeStyle: ThemeStyle,
        normalAccentColor: NormalAccentColor,
        themeMode: ThemeMode,
        fontSize: FontSizePreset,
    ) = withContext(ioDispatcher) {
        mutex.withLock {
            val updated = _settings.value.copy(
                themeStyle = themeStyle,
                normalAccentColor = normalAccentColor,
                themeMode = themeMode,
                fontSize = fontSize,
            )
            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    suspend fun addToken(
        provider: ProviderKind,
        apiKey: String,
        label: String = "",
        model: String = provider.defaultModel,
        baseUrl: String = "",
        probeLimit: Int? = _settings.value.probeLimit,
        defaultSessionMode: SessionDisplayMode = _settings.value.defaultSessionMode,
        activate: Boolean = true,
        fastModel: String = "",
    ): SavedToken {
        val trimmedKey = apiKey.trim()
        val trimmedUrl = baseUrl.trim()
        require(trimmedKey.isNotBlank() || (provider == ProviderKind.OPENAI_COMPATIBLE && trimmedUrl.isNotBlank())) {
            "API key must not be blank."
        }
        return withContext(ioDispatcher) {
            mutex.withLock {
                val current = _settings.value
                val id = Uuid.random().toString()
                if (trimmedKey.isNotBlank()) {
                    secrets.put(tokenKeyName(id), trimmedKey)
                }
                val token = SavedToken(
                    id = id,
                    provider = provider,
                    label = label.trim(),
                    model = model.trim().ifEmpty { provider.defaultModel },
                    baseUrl = trimmedUrl,
                    keyHint = maskApiKey(trimmedKey),
                    fastModel = fastModel.trim(),
                )
                val updatedTokens = current.savedTokens + token
                val updated = if (activate) {
                    current.copy(
                        provider = token.provider,
                        model = token.model,
                        baseUrl = token.baseUrl,
                        fastModel = token.fastModel,
                        probeLimit = probeLimit,
                        defaultSessionMode = defaultSessionMode,
                        savedTokens = updatedTokens,
                        activeTokenId = token.id,
                    )
                } else {
                    current.copy(
                        probeLimit = probeLimit,
                        defaultSessionMode = defaultSessionMode,
                        savedTokens = updatedTokens,
                    )
                }
                store.write(FILE, ProviderSettings.serializer(), updated)
                _settings.value = updated
                token
            }
        }
    }

    suspend fun selectToken(tokenId: String) = withContext(ioDispatcher) {
        mutex.withLock {
            val current = _settings.value
            val token = current.savedTokens.firstOrNull { it.id == tokenId } ?: return@withLock
            val updated = current.copy(
                provider = token.provider,
                model = token.model,
                baseUrl = token.baseUrl,
                fastModel = token.fastModel,
                activeTokenId = token.id,
            )
            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    /** Updates an existing saved token's metadata and optionally replaces its stored API key. */
    suspend fun updateToken(
        tokenId: String,
        provider: ProviderKind,
        label: String = "",
        model: String = provider.defaultModel,
        baseUrl: String = "",
        fastModel: String = "",
        apiKey: String? = null,
    ): SavedToken? {
        val trimmedKey = apiKey?.trim().orEmpty()
        val trimmedUrl = baseUrl.trim()
        return withContext(ioDispatcher) {
            mutex.withLock {
                val current = _settings.value
                val existing = current.savedTokens.firstOrNull { it.id == tokenId } ?: return@withLock null
                val hasExistingKey = !secrets.get(tokenKeyName(tokenId)).isNullOrBlank()
                require(trimmedKey.isNotBlank() || hasExistingKey || !requiresApiKey(provider, trimmedUrl)) {
                    "API key must not be blank."
                }
                if (trimmedKey.isNotBlank()) {
                    secrets.put(tokenKeyName(tokenId), trimmedKey)
                }
                val updatedToken = existing.copy(
                    provider = provider,
                    label = label.trim(),
                    model = model.trim().ifEmpty { provider.defaultModel },
                    baseUrl = trimmedUrl,
                    fastModel = fastModel.trim(),
                    keyHint = if (trimmedKey.isNotBlank()) maskApiKey(trimmedKey) else existing.keyHint,
                )
                val updatedTokens = current.savedTokens.map { if (it.id == tokenId) updatedToken else it }
                val updated = if (current.activeTokenId == tokenId) {
                    current.copy(
                        provider = updatedToken.provider,
                        model = updatedToken.model,
                        baseUrl = updatedToken.baseUrl,
                        fastModel = updatedToken.fastModel,
                        savedTokens = updatedTokens,
                    )
                } else {
                    current.copy(savedTokens = updatedTokens)
                }
                store.write(FILE, ProviderSettings.serializer(), updated)
                _settings.value = updated
                updatedToken
            }
        }
    }

    /** Toggles whether the tutor may ask written free-text questions. */
    suspend fun setAllowWrittenQuestions(enabled: Boolean) = withContext(ioDispatcher) {
        mutex.withLock {
            val updated = _settings.value.copy(allowWrittenQuestions = enabled)
            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    /** Updates study and language preferences immediately without modifying saved API tokens. */
    suspend fun updatePreferences(
        defaultSessionMode: SessionDisplayMode,
        language: AppLanguage,
        probeLimit: Int?,
    ) = withContext(ioDispatcher) {
        mutex.withLock {
            val updated = _settings.value.copy(
                defaultSessionMode = defaultSessionMode,
                language = language,
                probeLimit = probeLimit,
            )
            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    suspend fun removeToken(tokenId: String) = withContext(ioDispatcher) {
        mutex.withLock {
            secrets.remove(tokenKeyName(tokenId))
            if (tokenId.startsWith(LEGACY_PREFIX)) {
                ProviderKind.entries.firstOrNull { legacyTokenId(it) == tokenId }?.let { kind ->
                    secrets.remove(legacyKeyName(kind))
                }
            }
            val current = _settings.value
            val remaining = current.savedTokens.filterNot { it.id == tokenId }
            val updated = applyRemovalToSettings(current, remaining, removedId = tokenId)
            store.write(FILE, ProviderSettings.serializer(), updated)
            _settings.value = updated
        }
    }

    suspend fun activeApiKey(): String? = withContext(ioDispatcher) {
        val current = _settings.value
        val activeId = current.activeTokenId
        if (activeId != null) {
            secrets.get(tokenKeyName(activeId))
        } else {
            secrets.get(legacyKeyName(current.provider))
        }
    }

    suspend fun apiKeyForToken(tokenId: String): String? = withContext(ioDispatcher) {
        secrets.get(tokenKeyName(tokenId))
    }

    suspend fun apiKey(provider: ProviderKind): String? = withContext(ioDispatcher) {
        val current = _settings.value
        val active = current.activeToken()
        if (active != null && active.provider == provider) {
            return@withContext secrets.get(tokenKeyName(active.id))
        }
        val firstMatching = current.savedTokens.firstOrNull { it.provider == provider }
        if (firstMatching != null) {
            return@withContext secrets.get(tokenKeyName(firstMatching.id))
        }
        secrets.get(legacyKeyName(provider))
    }

    suspend fun removeApiKey(provider: ProviderKind) = withContext(ioDispatcher) {
        mutex.withLock {
            secrets.remove(legacyKeyName(provider))
            val current = _settings.value
            val active = current.activeToken()
            if (active != null && active.provider == provider) {
                secrets.remove(tokenKeyName(active.id))
                val remaining = current.savedTokens.filterNot { it.id == active.id }
                val updated = applyRemovalToSettings(current, remaining, removedId = active.id)
                store.write(FILE, ProviderSettings.serializer(), updated)
                _settings.value = updated
            }
        }
    }

    private fun applyRemovalToSettings(
        current: ProviderSettings,
        remaining: List<SavedToken>,
        removedId: String,
    ): ProviderSettings {
        if (current.activeTokenId != removedId) {
            return current.copy(savedTokens = remaining)
        }
        val next = remaining.firstOrNull { it.provider == current.provider } ?: remaining.firstOrNull()
        return if (next != null) {
            current.copy(
                provider = next.provider,
                model = next.model,
                baseUrl = next.baseUrl,
                fastModel = next.fastModel,
                savedTokens = remaining,
                activeTokenId = next.id,
            )
        } else {
            current.copy(
                provider = ProviderKind.ANTHROPIC,
                model = ProviderKind.ANTHROPIC.defaultModel,
                baseUrl = "",
                fastModel = "",
                savedTokens = remaining,
                activeTokenId = null,
            )
        }
    }

    private fun tokenKeyName(id: String) = "api_key_token_$id"

    private fun legacyKeyName(provider: ProviderKind) = "api_key_${provider.name.lowercase()}"

    private fun legacyTokenId(provider: ProviderKind) = "$LEGACY_PREFIX${provider.name.lowercase()}"

    private companion object {
        const val FILE = "settings.json"
        const val LEGACY_PREFIX = "legacy-"
    }
}
