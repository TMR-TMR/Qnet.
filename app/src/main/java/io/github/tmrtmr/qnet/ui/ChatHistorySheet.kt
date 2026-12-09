package io.github.tmrtmr.qnet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tmrtmr.qnet.data.ChatSessionSummary
import io.github.tmrtmr.qnet.ui.theme.QnetBorder
import io.github.tmrtmr.qnet.ui.theme.QnetMint
import io.github.tmrtmr.qnet.ui.theme.QnetMuted
import io.github.tmrtmr.qnet.ui.theme.QnetSurface
import io.github.tmrtmr.qnet.ui.theme.QnetText
import java.text.DateFormat
import java.util.Date

@Composable
fun ChatHistorySheet(
    chats: List<ChatSessionSummary>,
    activeChatId: String,
    onOpenChat: (String) -> Unit,
    onNewChat: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("История чатов", color = QnetText, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Text("Хранится только на этом устройстве", color = QnetMuted, fontSize = 11.sp)
            }
            Button(onClick = onNewChat) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Новый", modifier = Modifier.padding(start = 4.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        if (chats.isEmpty()) {
            Text("Сохранённых бесед пока нет. Отправьте сообщение — и чат появится здесь.", color = QnetMuted, fontSize = 13.sp, lineHeight = 19.sp)
        } else {
            chats.forEach { chat ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenChat(chat.id) },
                    color = QnetSurface,
                    shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(1.dp, if (chat.id == activeChatId) QnetMint.copy(alpha = 0.55f) else QnetBorder),
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, tint = QnetMint)
                        Column(Modifier.weight(1f)) {
                            Text(chat.title, color = QnetText, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(chat.updatedAt)), color = QnetMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
