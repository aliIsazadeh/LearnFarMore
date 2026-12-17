package com.esum.learnfarmore.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.esum.learnfarmore.data.ProviderKind
import com.esum.learnfarmore.data.SavedToken
import com.esum.learnfarmore.data.requiresApiKey
import com.esum.learnfarmore.ui.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ProviderEditorSheet(
    editingToken: SavedToken?,
    onDismiss: () -> Unit,
    onSave: (
        editingTokenId: String?,
        provider: ProviderKind,
        label: String,
        model: String,
        baseUrl: String,
        fastModel: String,
        apiKey: String,
    ) -> Unit,
) {
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var provider by rememberSaveable(editingToken?.id) { mutableStateOf(editingToken?.provider ?: ProviderKind.ANTHROPIC) }
    var label by rememberSaveable(editingToken?.id) { mutableStateOf(editingToken?.label.orEmpty()) }
    var model by rememberSaveable(editingToken?.id) { mutableStateOf(editingToken?.model ?: ProviderKind.ANTHROPIC.defaultModel) }
    var fastModel by rememberSaveable(editingToken?.id) { mutableStateOf(editingToken?.fastModel.orEmpty()) }
    var baseUrl by rememberSaveable(editingToken?.id) { mutableStateOf(editingToken?.baseUrl.orEmpty()) }
    var apiKey by rememberSaveable(editingToken?.id) { mutableStateOf("") }
    var showApiKey by rememberSaveable { mutableStateOf(false) }

    val isEditing = editingToken != null
    val hasExistingKey = editingToken?.keyHint?.isNotBlank() == true
    val needsKey = requiresApiKey(provider, baseUrl.trim())
    val canSave = apiKey.isNotBlank() || !needsKey || hasExistingKey

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (isEditing) strings.providerEditorEditTitle else strings.providerEditorAddTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProviderKind.entries.forEach { entry ->
                    val selected = provider == entry
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val previousDefault = provider.defaultModel
                            provider = entry
                            if (model.isBlank() || model == previousDefault) {
                                model = entry.defaultModel
                            }
                        },
                        label = { Text(providerLabel(entry, strings)) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else {
                            null
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            val ltrInputStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr)

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.providerEditorProfileNameLabel) },
                placeholder = { Text(strings.providerEditorProfileNamePlaceholder) },
                singleLine = true,
            )

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = ltrInputStyle,
                label = { Text(strings.providerEditorApiKeyLabel) },
                placeholder = {
                    Text(
                        when {
                            hasExistingKey -> strings.providerEditorApiKeyKeepPlaceholder
                            !needsKey -> strings.providerEditorApiKeyOptionalPlaceholder
                            else -> strings.providerEditorApiKeyPastePlaceholder
                        },
                    )
                },
                supportingText = {
                    Text(
                        if (editingToken != null && editingToken.keyHint.isNotBlank()) {
                            strings.providerEditorCurrentKeyHint(isolateLtr(editingToken.keyHint))
                        } else {
                            strings.providerEditorEncryptedHint
                        },
                    )
                },
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showApiKey = !showApiKey }) {
                        Text(if (showApiKey) strings.hide else strings.show)
                    }
                },
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
            )

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = ltrInputStyle,
                label = { Text(strings.providerEditorModelLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
            )

            OutlinedTextField(
                value = fastModel,
                onValueChange = { fastModel = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = ltrInputStyle,
                label = { Text(strings.providerEditorFastModelLabel) },
                placeholder = { Text(fastModelPlaceholder(provider)) },
                supportingText = {
                    Text(strings.providerEditorFastModelSupporting)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
            )

            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = ltrInputStyle,
                label = { Text(strings.providerEditorEndpointLabel) },
                supportingText = { Text(endpointHint(provider, strings)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
            )

            Button(
                onClick = {
                    onSave(editingToken?.id, provider, label, model, baseUrl, fastModel, apiKey)
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    if (isEditing) strings.providerEditorSaveChanges else strings.providerEditorSaveProvider,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
