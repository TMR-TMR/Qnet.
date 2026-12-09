package io.github.tmrtmr.qnet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tmrtmr.qnet.QnetUiState
import io.github.tmrtmr.qnet.models.ModelPreset
import io.github.tmrtmr.qnet.models.recommendedModels
import io.github.tmrtmr.qnet.ui.theme.QnetAmber
import io.github.tmrtmr.qnet.ui.theme.QnetBorder
import io.github.tmrtmr.qnet.ui.theme.QnetMint
import io.github.tmrtmr.qnet.ui.theme.QnetMuted
import io.github.tmrtmr.qnet.ui.theme.QnetSurface
import io.github.tmrtmr.qnet.ui.theme.QnetText

@Composable
fun SettingsSheet(
    state: QnetUiState,
    onDismiss: () -> Unit,
    onPickModel: () -> Unit,
    onDownloadPreset: (ModelPreset) -> Unit,
    onDownloadCustom: () -> Unit,
    onCustomRepositoryChange: (String) -> Unit,
    onCustomPrecisionChange: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onRemoveModel: (String) -> Unit,
    onRefreshModels: () -> Unit,
    onInternetChanged: (Boolean) -> Unit,
    onComputeUnitChanged: (String) -> Unit,
    onChipsetChanged: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Модели и настройки", color = QnetText, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(state.runtimeStatus, color = if (state.runtimeReady) QnetMint else QnetAmber, fontSize = 12.sp)
            }
            IconButton(onClick = onRefreshModels, enabled = state.runtimeReady && !state.modelBusy) {
                Icon(Icons.Filled.Refresh, contentDescription = "Обновить библиотеку", tint = QnetMuted)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = QnetMuted)
            }
        }

        GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(15.dp)) {
            Text("ПРИВАТНОСТЬ", color = QnetMint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
            Spacer(Modifier.height(7.dp))
            Text(
                "Инференс идёт на устройстве. Сеть используется для загрузки выбранных моделей и, только после включения ниже, веб-поиска.",
                color = QnetMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Библиотека моделей", "Скачайте модель внутри приложения или импортируйте файл.")
            if (state.modelBusy) {
                Surface(color = QnetSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, QnetBorder)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(state.modelProgressLabel ?: "Подготавливаю модель…", color = QnetText, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = QnetMint)
                    }
                }
            }
            recommendedModels.forEach { preset ->
                ModelPresetCard(
                    preset = preset,
                    installed = preset.repository in state.models,
                    selected = preset.repository == state.selectedModel,
                    busy = state.modelBusy,
                    onDownload = { onDownloadPreset(preset) },
                    onSelect = { onSelectModel(preset.repository) },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.customRepository,
                    onValueChange = onCustomRepositoryChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Hugging Face · owner/model") },
                    placeholder = { Text("например, unsloth/Qwen3-0.6B-GGUF") },
                    singleLine = true,
                    enabled = !state.modelBusy,
                )
                OutlinedTextField(
                    value = state.customPrecision,
                    onValueChange = onCustomPrecisionChange,
                    modifier = Modifier.width(86.dp),
                    label = { Text("Квант.") },
                    singleLine = true,
                    enabled = !state.modelBusy,
                )
            }
            Button(
                onClick = onDownloadCustom,
                enabled = state.runtimeReady && !state.modelBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Загрузить репозиторий модели")
            }
            OutlinedButton(
                onClick = onPickModel,
                enabled = state.runtimeReady && !state.modelBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Импортировать GGUF или ZIP")
            }
            Text(
                "Публичные модели загружаются из выбранного репозитория. Гейтированные репозитории, требующие токен доступа, пока не поддерживаются.",
                color = QnetMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
        }

        if (state.models.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                SectionHeading("Установлено на устройстве", "Модельные файлы остаются в локальном хранилище.")
                state.models.forEach { model ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = QnetSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, if (model == state.selectedModel) QnetMint.copy(alpha = 0.48f) else QnetBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !state.modelBusy) { onSelectModel(model) }
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = model == state.selectedModel, onClick = { onSelectModel(model) }, enabled = !state.modelBusy)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(model.substringAfterLast('/'), color = QnetText, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(model, color = QnetMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            TextButton(onClick = { onRemoveModel(model) }, enabled = !state.modelBusy) {
                                Text("Удалить", color = QnetAmber, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = QnetBorder)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Ускоритель", "Авто выберет рекомендуемый backend для модели.")
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("auto" to "Авто", "npu" to "Hexagon NPU", "gpu" to "GPU", "cpu" to "CPU").forEach { (value, label) ->
                    FilterChip(
                        selected = state.computeUnit == value,
                        onClick = { onComputeUnitChanged(value) },
                        label = { Text(label, fontSize = 11.sp) },
                    )
                }
            }
            OutlinedTextField(
                value = state.chipset,
                onValueChange = onChipsetChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ID чипсета для Qualcomm AI Hub") },
                placeholder = { Text("SM8750 или SM8850") },
                singleLine = true,
            )
            Text(
                "Модели Qualcomm AI Hub предварительно собраны для конкретного SoC и работают только на совместимом Hexagon NPU. Для GGUF выбирайте NPU, GPU или CPU.",
                color = QnetMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
        }

        HorizontalDivider(color = QnetBorder)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Веб-поиск", color = QnetText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(3.dp))
                Text("Включайте, когда нужны свежие сведения. Запросы будут отправляться в DuckDuckGo.", color = QnetMuted, fontSize = 11.sp, lineHeight = 16.sp)
            }
            Switch(checked = state.internetEnabled, onCheckedChange = onInternetChanged)
        }
    }
}

@Composable
private fun ModelPresetCard(
    preset: ModelPreset,
    installed: Boolean,
    selected: Boolean,
    busy: Boolean,
    onDownload: () -> Unit,
    onSelect: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = QnetSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) QnetMint.copy(alpha = 0.5f) else QnetBorder),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(preset.title, modifier = Modifier.weight(1f), color = QnetText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(if (preset.chipsetRequired) "QNN · NPU" else "GGUF", color = QnetMint, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.7.sp)
            }
            Text(preset.detail, color = QnetMuted, fontSize = 11.sp, lineHeight = 16.sp)
            Text(preset.repository, color = QnetMuted.copy(alpha = 0.8f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (installed) {
                OutlinedButton(onClick = onSelect, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selected) "Выбрана" else "Выбрать модель")
                }
            } else {
                OutlinedButton(onClick = onDownload, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Загрузить в библиотеку")
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = QnetText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = QnetMuted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}
