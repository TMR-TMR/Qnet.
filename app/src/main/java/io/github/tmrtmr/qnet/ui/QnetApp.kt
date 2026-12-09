package io.github.tmrtmr.qnet.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.tmrtmr.qnet.QnetUiState
import io.github.tmrtmr.qnet.QnetViewModel
import io.github.tmrtmr.qnet.ui.theme.QnetCanvas
import io.github.tmrtmr.qnet.ui.theme.QnetInk
import io.github.tmrtmr.qnet.ui.theme.QnetTheme

@Composable
fun QnetApp(viewModel: QnetViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    QnetTheme(themeId = state.themeId) {
        QnetAppContent(viewModel, state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QnetAppContent(viewModel: QnetViewModel, state: QnetUiState) {
    var draft by rememberSaveable { mutableStateOf("") }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var historyOpen by rememberSaveable { mutableStateOf(false) }
    var documentOpen by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importModel)
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::attachImage)
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importDocument)
    }
    val exportDocument = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { uri ->
        uri?.let(viewModel::exportDocument)
    }
    val exportPdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let(viewModel::exportPdf)
    }

    LaunchedEffect(state.chatId, state.messages.lastOrNull()?.content?.length, state.chatBusy) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(QnetCanvas, QnetInk)))
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding(),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1E75D5BB), Color(0x0875D5BB), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.1f),
                    radius = size.minDimension * 0.74f,
                ),
                radius = size.minDimension * 0.74f,
                center = Offset(size.width * 0.92f, size.height * 0.1f),
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            QnetTopBar(
                state = state,
                onSettings = { settingsOpen = true },
                onNewChat = viewModel::newChat,
                onOpenHistory = { historyOpen = true },
            )
            if (state.notice != null) {
                NoticePill(message = state.notice.orEmpty(), onDismiss = viewModel::clearNotice)
            }
            if (state.messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    EmptyConversation(onQuickPrompt = { draft = it })
                }
            } else {
                ChatThread(
                    state = state,
                    listState = listState,
                    modifier = Modifier.weight(1f),
                )
            }
            Composer(
                state = state,
                draft = draft,
                onDraftChange = { draft = it },
                onSend = {
                    viewModel.sendMessage(draft)
                    draft = ""
                },
                onAttachImage = { imagePicker.launch(arrayOf("image/*")) },
                onImportDocument = { documentPicker.launch(arrayOf("text/*", "application/pdf", "application/json", "application/xml")) },
                onCreateDocument = { viewModel.createDocument(); documentOpen = true },
                onOpenDocument = { documentOpen = true },
                onOpenSettings = { settingsOpen = true },
                onRemoveImage = viewModel::removeImage,
            )
        }

        if (settingsOpen) {
            ModalBottomSheet(
                onDismissRequest = { settingsOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = QnetCanvas,
                contentColor = Color.White,
                dragHandle = null,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            ) {
                SettingsSheet(
                    state = state,
                    onDismiss = { settingsOpen = false },
                    onPickModel = { modelPicker.launch(arrayOf("*/*")) },
                    onDownloadPreset = viewModel::downloadPreset,
                    onDownloadCustom = viewModel::downloadCustomModel,
                    onCustomRepositoryChange = viewModel::setCustomRepository,
                    onCustomPrecisionChange = viewModel::setCustomPrecision,
                    onSearchHuggingFace = viewModel::searchHuggingFace,
                    onHuggingFaceQueryChange = viewModel::setHuggingFaceQuery,
                    onDownloadHuggingFaceFile = viewModel::downloadHuggingFaceFile,
                    onSelectModel = viewModel::selectModel,
                    onRemoveModel = viewModel::removeModel,
                    onRefreshModels = viewModel::refreshModels,
                    onInternetChanged = viewModel::setInternetEnabled,
                    onComputeUnitChanged = viewModel::setComputeUnit,
                    onChipsetChanged = viewModel::setChipset,
                    onThemeChanged = viewModel::setThemeId,
                )
            }
        }

        if (historyOpen) {
            ModalBottomSheet(
                onDismissRequest = { historyOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = QnetCanvas,
                contentColor = Color.White,
                dragHandle = null,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            ) {
                ChatHistorySheet(
                    chats = state.chatHistory,
                    activeChatId = state.chatId,
                    onOpenChat = { chatId -> viewModel.openChat(chatId); historyOpen = false },
                    onNewChat = { viewModel.newChat(); historyOpen = false },
                )
            }
        }

        if (documentOpen) {
            ModalBottomSheet(
                onDismissRequest = { documentOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = QnetCanvas,
                contentColor = Color.White,
                dragHandle = null,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            ) {
                DocumentSheet(
                    state = state,
                    onDismiss = { documentOpen = false },
                    onTextChange = viewModel::updateDocumentText,
                    onIncludeChanged = viewModel::setDocumentIncluded,
                    onExport = { exportDocument.launch(exportName(state.documentName)) },
                    onExportPdf = { exportPdf.launch(exportPdfName(state.documentName)) },
                )
            }
        }
    }
}

private fun exportName(name: String?): String {
    val base = name?.substringBeforeLast('.', name)?.takeIf(String::isNotBlank) ?: "qnet-document"
    return "$base.md"
}

private fun exportPdfName(name: String?): String {
    val base = name?.substringBeforeLast('.', name)?.takeIf(String::isNotBlank) ?: "qnet-document"
    return "$base.pdf"
}
