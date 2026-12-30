package com.example.mova_projectfinal.screen.downloadsettings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.core.util.formatBytes
import com.example.mova_projectfinal.domain.model.AudioQuality
import com.example.mova_projectfinal.domain.model.StorageInfo
import com.example.mova_projectfinal.domain.model.SubtitleLanguage
import com.example.mova_projectfinal.domain.model.VideoQuality
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

private val DividerColor = Color(0xFF35383F)

@Composable
fun DownloadSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: DownloadSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                DownloadSettingsContract.Effect.NavigateBack -> onNavigateBack()
                is DownloadSettingsContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Üst panel
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.onIntent(DownloadSettingsContract.Intent.BackClicked) }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Download & Playback Settings",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            SettingsCard {
                SwitchRow(
                    icon = Icons.Outlined.Wifi,
                    label = "Wi-Fi Only",
                    checked = state.settings.wifiOnly,
                    onCheckedChange = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.WifiOnlyChanged(it))
                    }
                )
                RowDivider()
                SwitchRow(
                    icon = Icons.Outlined.CloudDownload,
                    label = "Smart Downloads",
                    checked = state.settings.smartDownloads,
                    onCheckedChange = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.SmartDownloadsChanged(it))
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            SettingsCard {
                ValueRow(
                    icon = Icons.Outlined.HighQuality,
                    label = "Video Quality",
                    value = state.settings.videoQuality.label,
                    onClick = {
                        viewModel.onIntent(
                            DownloadSettingsContract.Intent.PickerOpened(
                                DownloadSettingsContract.Picker.VIDEO_QUALITY
                            )
                        )
                    }
                )
                RowDivider()
                ValueRow(
                    icon = Icons.Outlined.GraphicEq,
                    label = "Audio Quality",
                    value = state.settings.audioQuality.label,
                    onClick = {
                        viewModel.onIntent(
                            DownloadSettingsContract.Intent.PickerOpened(
                                DownloadSettingsContract.Picker.AUDIO_QUALITY
                            )
                        )
                    }
                )
                RowDivider()
                ValueRow(
                    icon = Icons.Outlined.Subtitles,
                    label = "Subtitle Language",
                    value = state.settings.subtitleLanguage.label,
                    onClick = {
                        viewModel.onIntent(
                            DownloadSettingsContract.Intent.PickerOpened(
                                DownloadSettingsContract.Picker.SUBTITLE_LANGUAGE
                            )
                        )
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            SettingsCard {
                ActionRow(
                    icon = Icons.Outlined.Delete,
                    iconTint = MovaRed,
                    label = "Delete All Downloads",
                    trailing = null,
                    onClick = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.DeleteDownloadsClicked)
                    }
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Outlined.CleaningServices,
                    iconTint = MovaTextSecondary,
                    label = "Delete Cache",
                    trailing = formatBytes(state.cacheSizeBytes),
                    onClick = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.ClearCacheClicked)
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
        }

        StorageCard(state.storage)
    }

    // Seçim pəncərələri
    when (state.picker) {
        DownloadSettingsContract.Picker.VIDEO_QUALITY -> OptionDialog(
            title = "Video Quality",
            options = VideoQuality.entries,
            selected = state.settings.videoQuality,
            label = { it.label },
            onSelect = {
                viewModel.onIntent(DownloadSettingsContract.Intent.VideoQualitySelected(it))
            },
            onDismiss = { viewModel.onIntent(DownloadSettingsContract.Intent.PickerDismissed) }
        )

        DownloadSettingsContract.Picker.AUDIO_QUALITY -> OptionDialog(
            title = "Audio Quality",
            options = AudioQuality.entries,
            selected = state.settings.audioQuality,
            label = { it.label },
            onSelect = {
                viewModel.onIntent(DownloadSettingsContract.Intent.AudioQualitySelected(it))
            },
            onDismiss = { viewModel.onIntent(DownloadSettingsContract.Intent.PickerDismissed) }
        )

        DownloadSettingsContract.Picker.SUBTITLE_LANGUAGE -> OptionDialog(
            title = "Subtitle Language",
            options = SubtitleLanguage.entries,
            selected = state.settings.subtitleLanguage,
            label = { it.label },
            onSelect = {
                viewModel.onIntent(DownloadSettingsContract.Intent.SubtitleSelected(it))
            },
            onDismiss = { viewModel.onIntent(DownloadSettingsContract.Intent.PickerDismissed) }
        )

        null -> Unit
    }

    if (state.showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.onIntent(DownloadSettingsContract.Intent.ClearCacheDismissed)
            },
            containerColor = MovaSurface,
            title = {
                Text("Delete Cache", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This will free ${formatBytes(state.cacheSizeBytes)}. " +
                            "Images will be downloaded again when needed.",
                    color = MovaTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.ClearCacheConfirmed)
                    }
                ) {
                    Text("Delete", color = MovaRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.onIntent(DownloadSettingsContract.Intent.ClearCacheDismissed)
                    }
                ) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MovaSurface),
        content = content
    )
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = DividerColor,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MovaTextSecondary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MovaRed,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = DividerColor,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun ValueRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MovaTextSecondary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(text = value, color = MovaTextSecondary, fontSize = 12.sp)
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MovaTextSecondary
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    trailing: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Text(text = trailing, color = MovaTextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StorageCard(storage: StorageInfo?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MovaSurface)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Storage,
                contentDescription = null,
                tint = MovaRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Device Storage",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = storage?.let {
                    "Used ${formatBytes(it.usedBytes)} of ${formatBytes(it.totalBytes)}"
                } ?: "–",
                color = MovaTextSecondary,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(DividerColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(storage?.fraction ?: 0f)
                    .background(MovaRed)
            ) {}
        }
    }
}

@Composable
private fun <T> OptionDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MovaSurface,
        title = {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MovaRed,
                                unselectedColor = MovaTextSecondary
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(text = label(option), color = Color.White, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}