package io.github.tmrtmr.qnet.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tmrtmr.qnet.QnetUiState
import io.github.tmrtmr.qnet.ui.theme.QnetMint
import io.github.tmrtmr.qnet.ui.theme.QnetMuted
import io.github.tmrtmr.qnet.ui.theme.QnetText

@Composable
fun DocumentSheet(
    state: QnetUiState,
    onDismiss: () -> Unit,
    onTextChange: (String) -> Unit,
    onIncludeChanged: (Boolean) -> Unit,
    onExport: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Description, contentDescription = null, tint = QnetMint)
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                Text(state.documentName ?: "Документ", color = QnetText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Текст можно редактировать и использовать прямо в чате.", color = QnetMuted, fontSize = 11.sp)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = QnetMuted)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Добавлять к сообщениям", color = QnetText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Текст документа станет контекстом диалога.", color = QnetMuted, fontSize = 11.sp)
            }
            Switch(checked = state.includeDocument, onCheckedChange = onIncludeChanged)
        }

        OutlinedTextField(
            value = state.documentText,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp, max = 540.dp),
            shape = RoundedCornerShape(20.dp),
            label = { Text("Содержимое") },
            minLines = 14,
            maxLines = 26,
        )

        Text(
            "PDF открывается как текст для редактирования; исходная вёрстка и сканированные страницы не меняются. Экспорт PDF создаёт новый текстовый PDF.",
            color = QnetMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
            Text("Экспортировать как Markdown")
        }
        Button(onClick = onExportPdf, modifier = Modifier.fillMaxWidth()) {
            Text("Экспортировать как PDF")
        }
        Spacer(Modifier.height(4.dp))
    }
}
