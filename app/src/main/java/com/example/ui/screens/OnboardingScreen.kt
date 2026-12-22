package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.LocalizedStrings
import com.example.model.ApiProvider
import com.example.viewmodel.ApiTestState

@Composable
fun OnboardingScreen(
    strings: LocalizedStrings,
    apiTestState: ApiTestState,
    onTestKey: (ApiProvider, String, String) -> Unit,
    onConfirm: (ApiProvider, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProvider by remember { mutableStateOf(ApiProvider.GEMINI) }
    var apiKey by remember { mutableStateOf("") }
    var modelName by remember { mutableStateOf(ApiProvider.GEMINI.defaultModel) }
    var showKey by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(185.dp).clip(RoundedCornerShape(24.dp))) {
                Image(painter = painterResource(R.drawable.img_chess_hero_1797957949644), contentDescription = strings.appName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xEE14181D), Color(0x8814181D), Color.Transparent))).padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.appName, style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(strings.onboardingTitle, style = MaterialTheme.typography.titleMedium, color = Color(0xFFE5E7EB))
                    }
                }
            }
            Text(strings.onboardingSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(strings.chooseApiProvider, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProviderOptionCard("Gemini API", strings.geminiDesc, Icons.Filled.AutoAwesome, selectedProvider == ApiProvider.GEMINI, {
                    selectedProvider = ApiProvider.GEMINI; modelName = ApiProvider.GEMINI.defaultModel; validationError = null
                }, Modifier.weight(1f).testTag("provider_gemini"))
                ProviderOptionCard("OpenRouter", strings.openRouterDesc, Icons.Filled.Hub, selectedProvider == ApiProvider.OPENROUTER, {
                    selectedProvider = ApiProvider.OPENROUTER; modelName = ApiProvider.OPENROUTER.defaultModel; validationError = null
                }, Modifier.weight(1f).testTag("provider_openrouter"))
            }
            OutlinedTextField(
                value = apiKey, onValueChange = { apiKey = it; validationError = null },
                label = { Text(strings.apiKeyLabel) }, placeholder = { Text(strings.apiKeyPlaceholder) },
                leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                trailingIcon = { IconButton(onClick = { showKey = !showKey }) { Icon(if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = null) } },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().testTag("onboarding_api_key_input")
            )
            OutlinedTextField(
                value = modelName, onValueChange = { modelName = it }, label = { Text(strings.modelLabel) },
                singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().testTag("onboarding_model_input")
            )
            validationError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            when (apiTestState) {
                ApiTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF22C55E), modifier = Modifier.size(18.dp))
                    Text(strings.connectionOk, color = Color(0xFF22C55E), style = MaterialTheme.typography.bodySmall)
                }
                is ApiTestState.Failed -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Text(strings.connectionFailed, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                else -> {}
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { if (apiKey.isBlank()) validationError = strings.enterValidKey else onTestKey(selectedProvider, apiKey, modelName) },
                    enabled = apiTestState !is ApiTestState.Testing, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp).testTag("onboarding_test_button")
                ) {
                    if (apiTestState is ApiTestState.Testing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(strings.testConnection)
                }
                Button(
                    onClick = { if (apiKey.isBlank()) validationError = strings.enterValidKey else onConfirm(selectedProvider, apiKey, modelName) },
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(52.dp).testTag("onboarding_ok_button")
                ) { Text(strings.okContinue, style = MaterialTheme.typography.titleMedium) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Text(strings.securityHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = "${strings.developerLabel}: ${strings.developerName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp)
                    .testTag("onboarding_developer_label")
            )
        }
    }
}

@Composable
private fun ProviderOptionCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        tonalElevation = if (selected) 4.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}
