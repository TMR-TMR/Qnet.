package io.github.tmrtmr.qnet.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tmrtmr.qnet.QnetUiState
import io.github.tmrtmr.qnet.core.ChatEntry
import io.github.tmrtmr.qnet.core.MascotMood
import io.github.tmrtmr.qnet.core.MascotMoodResolver
import io.github.tmrtmr.qnet.core.MessageRole
import io.github.tmrtmr.qnet.core.SourceLink
import io.github.tmrtmr.qnet.ui.theme.QnetAmber
import io.github.tmrtmr.qnet.ui.theme.QnetBorder
import io.github.tmrtmr.qnet.ui.theme.QnetCanvas
import io.github.tmrtmr.qnet.ui.theme.QnetDanger
import io.github.tmrtmr.qnet.ui.theme.QnetInk
import io.github.tmrtmr.qnet.ui.theme.QnetMint
import io.github.tmrtmr.qnet.ui.theme.QnetMuted
import io.github.tmrtmr.qnet.ui.theme.QnetSurface
import io.github.tmrtmr.qnet.ui.theme.QnetText

@Composable
fun QnetMark(size: Dp = 34.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFB7F9E5), Color(0xFF72C8B2), Color(0xFF2A554F)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "q",
            color = QnetInk,
            fontSize = (size.value * 0.68f).sp,
            lineHeight = (size.value * 0.72f).sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
fun QnetMascot(active: Boolean, mood: MascotMood = MascotMood.WAITING, size: Dp = 38.dp) {
    val transition = rememberInfiniteTransition(label = "qnet-mascot")
    val bobTarget = when (mood) {
        MascotMood.WAITING -> -0.8f
        MascotMood.THINKING -> -2.4f
        MascotMood.SPEAKING -> -1.7f
        MascotMood.SEARCHING -> -1.1f
        MascotMood.IMAGE -> -1.8f
        MascotMood.MUSIC -> -3.2f
        MascotMood.VIDEO -> -2.0f
        MascotMood.ERROR -> 0.6f
        MascotMood.AGREE -> -2.0f
        MascotMood.DISAGREE -> 0.5f
    }
    val motionDuration = when (mood) {
        MascotMood.MUSIC -> 280
        MascotMood.ERROR, MascotMood.DISAGREE -> 160
        MascotMood.VIDEO -> 480
        else -> if (active) 340 else 1_500
    }
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = bobTarget,
        animationSpec = infiniteRepeatable(tween(motionDuration), RepeatMode.Reverse),
        label = "mascot-bob",
    )
    val tiltTarget = when (mood) {
        MascotMood.MUSIC -> 4f
        MascotMood.IMAGE -> -3f
        MascotMood.ERROR, MascotMood.DISAGREE -> 6f
        else -> 0f
    }
    val tilt by transition.animateFloat(
        initialValue = 0f,
        targetValue = tiltTarget,
        animationSpec = infiniteRepeatable(tween(motionDuration), RepeatMode.Reverse),
        label = "mascot-tilt",
    )
    val cueScale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(if (active) 340 else 900), RepeatMode.Reverse),
        label = "mascot-cue-pulse",
    )
    val eyeOpen by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2_200
                1f at 0
                1f at 1_850
                0.12f at 1_890
                1f at 1_940
                1f at 2_200
            },
            RepeatMode.Restart,
        ),
        label = "mascot-blink",
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                translationY = bob.dp.toPx()
                rotationZ = tilt
            }
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFFB7F9E5), Color(0xFF5C9B89)))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(3.dp)) {
            val canvasSize = this.size
            val cat = androidx.compose.ui.graphics.Path().apply {
                moveTo(canvasSize.width * 0.18f, canvasSize.height * 0.40f)
                lineTo(canvasSize.width * 0.24f, canvasSize.height * 0.10f)
                lineTo(canvasSize.width * 0.43f, canvasSize.height * 0.27f)
                quadraticTo(canvasSize.width * 0.50f, canvasSize.height * 0.23f, canvasSize.width * 0.57f, canvasSize.height * 0.27f)
                lineTo(canvasSize.width * 0.76f, canvasSize.height * 0.10f)
                lineTo(canvasSize.width * 0.82f, canvasSize.height * 0.40f)
                quadraticTo(canvasSize.width * 0.88f, canvasSize.height * 0.77f, canvasSize.width * 0.50f, canvasSize.height * 0.82f)
                quadraticTo(canvasSize.width * 0.12f, canvasSize.height * 0.77f, canvasSize.width * 0.18f, canvasSize.height * 0.40f)
                close()
            }
            drawPath(cat, Color(0xFF13231F))
            val eyeY = canvasSize.height * if (mood == MascotMood.THINKING || mood == MascotMood.SEARCHING) 0.46f else 0.48f
            val pupilShift = when (mood) {
                MascotMood.THINKING -> Offset(-canvasSize.width * 0.018f, -canvasSize.height * 0.025f)
                MascotMood.SEARCHING, MascotMood.VIDEO -> Offset(canvasSize.width * 0.018f, 0f)
                MascotMood.IMAGE -> Offset(0f, canvasSize.height * 0.02f)
                else -> Offset.Zero
            }
            drawCircle(Color(0xFFFFF2DB), canvasSize.minDimension * 0.055f * eyeOpen, Offset(canvasSize.width * 0.37f, eyeY))
            drawCircle(Color(0xFFFFF2DB), canvasSize.minDimension * 0.055f * eyeOpen, Offset(canvasSize.width * 0.63f, eyeY))
            drawCircle(Color(0xFF13231F), canvasSize.minDimension * 0.026f * eyeOpen, Offset(canvasSize.width * 0.38f, eyeY) + pupilShift)
            drawCircle(Color(0xFF13231F), canvasSize.minDimension * 0.026f * eyeOpen, Offset(canvasSize.width * 0.64f, eyeY) + pupilShift)
            drawCircle(Color(0xFFF0AFA2), canvasSize.minDimension * 0.035f, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.57f))
            val mouthColor = Color(0xFF13231F)
            val mouthWidth = canvasSize.minDimension * 0.025f
            when (mood) {
                MascotMood.SPEAKING -> drawCircle(mouthColor, canvasSize.minDimension * 0.045f, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.67f))
                MascotMood.ERROR, MascotMood.DISAGREE -> {
                    drawLine(mouthColor, Offset(canvasSize.width * 0.44f, canvasSize.height * 0.68f), Offset(canvasSize.width * 0.50f, canvasSize.height * 0.65f), mouthWidth)
                    drawLine(mouthColor, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.65f), Offset(canvasSize.width * 0.56f, canvasSize.height * 0.68f), mouthWidth)
                }
                MascotMood.AGREE, MascotMood.MUSIC -> {
                    drawLine(mouthColor, Offset(canvasSize.width * 0.44f, canvasSize.height * 0.65f), Offset(canvasSize.width * 0.50f, canvasSize.height * 0.69f), mouthWidth)
                    drawLine(mouthColor, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.69f), Offset(canvasSize.width * 0.56f, canvasSize.height * 0.65f), mouthWidth)
                }
                else -> {
                    drawLine(mouthColor, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.59f), Offset(canvasSize.width * 0.50f, canvasSize.height * 0.64f), mouthWidth)
                    drawLine(mouthColor, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.64f), Offset(canvasSize.width * 0.44f, canvasSize.height * 0.66f), mouthWidth)
                    drawLine(mouthColor, Offset(canvasSize.width * 0.50f, canvasSize.height * 0.64f), Offset(canvasSize.width * 0.56f, canvasSize.height * 0.66f), mouthWidth)
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(13.dp)
                .graphicsLayer { scaleX = cueScale; scaleY = cueScale }
                .clip(CircleShape)
                .background(
                    when (mood) {
                        MascotMood.ERROR, MascotMood.DISAGREE -> QnetDanger
                        MascotMood.AGREE -> QnetMint
                        else -> QnetAmber
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(MascotMoodResolver.cue(mood), color = QnetInk, fontSize = 8.sp, lineHeight = 8.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(size * 0.38f)
                .clip(CircleShape)
                .background(QnetAmber),
            contentAlignment = Alignment.Center,
        ) {
            Text("Q", color = QnetInk, fontSize = (size.value * 0.22f).sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        color = QnetSurface,
        shape = shape,
        border = BorderStroke(1.dp, QnetBorder),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(Color(0x1CFFFFFF), Color(0x03000000))),
                )
                .padding(padding),
            content = content,
        )
    }
}

@Composable
fun QnetTopBar(
    state: QnetUiState,
    onSettings: () -> Unit,
    onNewChat: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val mascotMood = MascotMoodResolver.resolve(
        runtimeReady = state.runtimeReady,
        chatBusy = state.chatBusy,
        modelBusy = state.modelBusy,
        activityStatus = state.activityStatus,
        latestAssistantText = state.messages.lastOrNull { it.role == MessageRole.ASSISTANT }?.content,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        QnetMascot(active = state.chatBusy || state.modelBusy, mood = mascotMood, size = 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    state.chatBusy -> "Думаю над ответом…"
                    state.modelBusy -> "Загружаю модель…"
                    state.runtimeReady -> "Готов к беседе"
                    else -> "Ассистент Qnet"
                },
                color = QnetText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (state.runtimeReady) QnetMint else QnetAmber),
                )
                Text(
                    text = state.runtimeStatus,
                    color = QnetMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Surface(
            color = Color(0x201DCCC0),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0x287DCCB7)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = state.tokenRate?.let { "%.1f".format(java.util.Locale.US, it) } ?: "—",
                    color = QnetMint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("TOK/S", color = QnetMuted, fontSize = 8.sp, letterSpacing = 0.6.sp)
            }
        }
        IconButton(onClick = onOpenHistory, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Filled.History, contentDescription = "История чатов", tint = QnetMuted)
        }
        IconButton(onClick = onNewChat, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Filled.Add, contentDescription = "Новый чат", tint = QnetMuted)
        }
        IconButton(onClick = onSettings, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Filled.Settings, contentDescription = "Настройки", tint = QnetMuted)
        }
    }
}

@Composable
fun EmptyConversation(onQuickPrompt: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(78.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x6676D5BB), Color(0x1C53AA96), Color.Transparent),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            QnetMark(48.dp)
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = "Одна беседа.\nМного возможностей.",
            color = QnetText,
            fontSize = 33.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-1.3).sp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Локальные модели, документы и интернет-поиск — в одном чате.",
            color = QnetMuted,
            fontSize = 14.sp,
            lineHeight = 21.sp,
        )
        Spacer(Modifier.height(24.dp))
        Text("Попробуйте", color = QnetMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickPrompt("Объясни фрагмент кода простыми словами", onQuickPrompt)
            QuickPrompt("Подготовь краткое резюме документа", onQuickPrompt)
            QuickPrompt("Найди актуальную информацию в сети", onQuickPrompt)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Модели загружаются в настройках. До загрузки ответы не генерируются.",
            color = QnetMuted.copy(alpha = 0.78f),
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun QuickPrompt(text: String, onClick: (String) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick(text) },
        color = Color(0x121FCCC0),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, QnetBorder),
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), color = QnetText, fontSize = 13.sp)
    }
}

@Composable
fun ChatThread(
    state: QnetUiState,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        items(state.messages, key = ChatEntry::id) { entry ->
            val active = state.chatBusy && entry.role == MessageRole.ASSISTANT && entry.id == state.messages.lastOrNull()?.id
            ChatMessageRow(
                entry = entry,
                activityStatus = state.activityStatus.takeIf { active },
                activityDetails = state.activityDetails.takeIf { active },
            )
        }
    }
}

@Composable
private fun ChatMessageRow(
    entry: ChatEntry,
    activityStatus: String?,
    activityDetails: String?,
) {
    var detailsExpanded by remember(entry.id) { mutableStateOf(false) }
    val isUser = entry.role == MessageRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!isUser) {
            QnetMark(26.dp)
            Spacer(Modifier.width(10.dp))
        }
        Column(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.88f else 0.94f),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
        ) {
            if (!isUser) {
                Text("Qnet · локально", color = QnetMuted, fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp, bottom = 5.dp))
            }
            Surface(
                color = if (isUser) Color(0xFF18312E) else Color.Transparent,
                shape = RoundedCornerShape(
                    topStart = 21.dp,
                    topEnd = 21.dp,
                    bottomEnd = if (isUser) 7.dp else 21.dp,
                    bottomStart = if (isUser) 21.dp else 7.dp,
                ),
                border = if (isUser) BorderStroke(1.dp, Color(0x3A9DE5D0)) else null,
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                    if (entry.attachmentLabel != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Image, contentDescription = null, tint = QnetMint, modifier = Modifier.size(15.dp))
                            Text(entry.attachmentLabel, color = QnetMint, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    if (activityStatus != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { detailsExpanded = !detailsExpanded }
                                .defaultMinSize(minHeight = 38.dp)
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            LoadingDots()
                            Text(activityStatus, modifier = Modifier.weight(1f), color = QnetMint, fontSize = 11.sp)
                            Text(if (detailsExpanded) "Скрыть" else "Подробнее", color = QnetMuted, fontSize = 10.sp)
                        }
                        if (detailsExpanded && !activityDetails.isNullOrBlank()) {
                            Text(activityDetails, color = QnetMuted, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                    if (entry.content.isNotBlank()) {
                        if (activityStatus != null) Spacer(Modifier.height(6.dp))
                        SelectionContainer {
                            Text(
                                text = entry.content,
                                color = QnetText,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                            )
                        }
                    }
                }
            }
            if (entry.sources.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("ИСТОЧНИКИ", color = QnetMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    entry.sources.forEachIndexed { index, source -> SourceRow(index + 1, source) }
                }
            }
        }
    }
}

@Composable
private fun SourceRow(index: Int, source: SourceLink) {
    val uriHandler = LocalUriHandler.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { runCatching { uriHandler.openUri(source.url) } },
        color = Color(0x12161E21),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, QnetBorder),
    ) {
        Column(Modifier.padding(11.dp)) {
            Text("$index  ${source.title}", color = QnetMint, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (source.snippet.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(source.snippet, color = QnetMuted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(4.dp))
            Text(source.url, color = QnetAmber, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun LoadingDots() {
    val transition = rememberInfiniteTransition(label = "loading-dots")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), repeatMode = RepeatMode.Reverse),
        label = "loading-alpha",
    )
    Text("···", color = QnetMuted.copy(alpha = alpha), fontSize = 13.sp)
}

@Composable
fun Composer(
    state: QnetUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachImage: () -> Unit,
    onImportDocument: () -> Unit,
    onCreateDocument: () -> Unit,
    onOpenDocument: () -> Unit,
    onOpenSettings: () -> Unit,
    onRemoveImage: () -> Unit,
) {
    var attachmentsOpen by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        AnimatedVisibility(visible = state.documentName != null || state.imageName != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                if (state.documentName != null) {
                    AssistChip(
                        onClick = onOpenDocument,
                        label = { Text(state.documentName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
                if (state.imageName != null) {
                    AssistChip(
                        onClick = onRemoveImage,
                        label = { Text(state.imageName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Удалить изображение", modifier = Modifier.size(14.dp)) },
                    )
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xE5151D21),
            shape = RoundedCornerShape(25.dp),
            border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
            shadowElevation = 12.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(start = 8.dp, top = 7.dp, end = 8.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box {
                        IconButton(onClick = { attachmentsOpen = true }, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Filled.Add, contentDescription = "Добавить вложение", tint = QnetMuted)
                        }
                        DropdownMenu(expanded = attachmentsOpen, onDismissRequest = { attachmentsOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Прикрепить изображение") },
                                leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null) },
                                onClick = { attachmentsOpen = false; onAttachImage() },
                            )
                            DropdownMenuItem(
                                text = { Text("Импортировать документ") },
                                leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                                onClick = { attachmentsOpen = false; onImportDocument() },
                            )
                            DropdownMenuItem(
                                text = { Text("Создать документ") },
                                leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                                onClick = { attachmentsOpen = false; onCreateDocument() },
                            )
                        }
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .padding(vertical = 12.dp),
                        textStyle = TextStyle(color = QnetText, fontSize = 15.sp, lineHeight = 21.sp),
                        cursorBrush = SolidColor(QnetMint),
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { if (!state.chatBusy) onSend() }),
                        decorationBox = { innerTextField ->
                            Box {
                                if (draft.isBlank()) Text("Спросите что-нибудь…", color = QnetMuted, fontSize = 15.sp)
                                innerTextField()
                            }
                        },
                    )
                    FilledIconButton(
                        onClick = onSend,
                        enabled = draft.isNotBlank() && !state.chatBusy,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = "Отправить")
                    }
                }
                HorizontalDivider(color = Color(0x1FFFFFFF), thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenSettings)
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(if (state.selectedModel != null) QnetMint else QnetAmber))
                        Text(
                            text = state.selectedModel?.substringAfterLast('/') ?: "Добавьте модель",
                            color = QnetMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (state.internetEnabled) "WEB ON" else "LOCAL", color = if (state.internetEnabled) QnetMint else QnetMuted, fontSize = 9.sp, letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold)
                        Text("·", color = QnetAmber, fontSize = 12.sp)
                        Text(state.computeUnit.uppercase(), color = QnetMuted, fontSize = 9.sp, letterSpacing = 0.8.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun NoticePill(message: String, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xF01B2528),
        border = BorderStroke(1.dp, Color(0x35E8B77C)),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(message, modifier = Modifier.weight(1f), color = QnetText, fontSize = 12.sp, lineHeight = 17.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.Close, contentDescription = "Скрыть", tint = QnetMuted, modifier = Modifier.size(16.dp))
        }
    }
}
