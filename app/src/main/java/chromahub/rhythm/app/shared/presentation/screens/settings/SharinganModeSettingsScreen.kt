/*
 * SPDX-FileCopyrightText: 2026 LS Studio
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package chromahub.rhythm.app.shared.presentation.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.shared.data.model.AppSettings
import chromahub.rhythm.app.shared.presentation.components.common.CollapsibleHeaderScreen

@Composable
fun SharinganModeSettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val appSettings = AppSettings.getInstance(context)
    val playerThemeId by appSettings.playerThemeId.collectAsState()
    val backgroundUri by appSettings.sharinganBackgroundUri.collectAsState()
    val backgroundStyle by appSettings.sharinganBackgroundStyle.collectAsState()
    val accent by appSettings.sharinganAccent.collectAsState()
    val isEnabled = playerThemeId == "SHARINGAN"

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable grants.
            }
            appSettings.setSharinganBackgroundUri(uri.toString())
        }
    }

    CollapsibleHeaderScreen(
        title = "Modo Sharingan",
        showBackButton = true,
        onBackClick = onBackClick
    ) { modifier ->
        LazyColumn(
            modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF211017)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Activar Modo Sharingan", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Usar el reproductor clásico de tres tomoe",
                                color = Color(0xFFD7B9C0),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { enabled ->
                                appSettings.setPlayerThemeId(if (enabled) "SHARINGAN" else "EXPRESSIVE")
                            }
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Fondos del reproductor", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Elegí el ambiente que acompaña al Sharingan.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DEFAULT" to "Clásico", "NIGHT" to "Noche", "EMBER" to "Brasas").forEach { (id, label) ->
                            FilterChip(
                                selected = backgroundStyle == id,
                                onClick = { appSettings.setSharinganBackgroundStyle(id) },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { imagePicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (backgroundUri == null) "Elegir imagen de mi galería" else "Cambiar imagen personalizada")
                    }
                    if (backgroundUri != null) {
                        OutlinedButton(
                            onClick = { appSettings.setSharinganBackgroundUri(null) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quitar imagen personalizada")
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Color del tema", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Cambia los detalles y controles del reproductor.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("RED" to "Rojo", "VIOLET" to "Violeta", "CRIMSON" to "Carmesí").forEach { (id, label) ->
                            FilterChip(
                                selected = accent == id,
                                onClick = { appSettings.setSharinganAccent(id) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "La portada de cada canción permanece limpia: el ojo Sharingan se muestra únicamente como fondo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
