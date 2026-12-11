package io.github.swiftstagrime.termuxrunner.ui.features.editor

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.WrapText
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.swiftstagrime.termuxrunner.R
import io.github.swiftstagrime.termuxrunner.domain.util.LanguageUtils
import io.github.swiftstagrime.termuxrunner.ui.extensions.insert
import io.github.swiftstagrime.termuxrunner.ui.extensions.toggleComment
import io.github.swiftstagrime.termuxrunner.ui.preview.DevicePreviews
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val UNDO_LIMIT = 30
private const val AUTO_SAVE_DELAY = 1000L
private const val ANIMATION_DURATION = 300
private const val LINE_HEIGHT_SP = 20
private const val EXTRA_LINES_COUNT = 5
private const val TOOLBAR_HEIGHT_DP = 50
private const val EDITOR_TOP_PADDING_DP = 16
private const val CURSOR_SCROLL_MARGIN_DP = 24

val TextFieldValueSaver =
    listSaver<TextFieldValue, Any>(
        save = { listOf(it.text, it.selection.start, it.selection.end) },
        restore = {
            TextFieldValue(
                text = it[0] as String,
                selection = TextRange(it[1] as Int, it[2] as Int),
            )
        },
    )

val UndoStackSaver =
    listSaver<SnapshotStateList<TextFieldValue>, Any>(
        save = { it.map { tfv -> listOf(tfv.text, tfv.selection.start, tfv.selection.end) } },
        restore = { savedList ->
            val list = mutableStateListOf<TextFieldValue>()
            (savedList as List<List<Any>>).forEach { item ->
                list.add(
                    TextFieldValue(
                        text = item[0] as String,
                        selection = TextRange(item[1] as Int, item[2] as Int),
                    ),
                )
            }
            list
        },
    )

@Composable
fun CodeEditor(
    code: TextFieldValue,
    onCodeChange: (TextFieldValue) -> Unit,
    interpreter: String,
    defaultWrapEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var isSearchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var currentMatchIndex by rememberSaveable { mutableIntStateOf(-1) }
    var isAccessoryVisible by rememberSaveable { mutableStateOf(true) }
    var isWrappingEnabled by rememberSaveable { mutableStateOf(defaultWrapEnabled) }

    val verticalScrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var isFocused by remember { mutableStateOf(false) }
    var editorViewportHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val currentCodeState = rememberUpdatedState(code)
    val currentCode by currentCodeState


    LaunchedEffect(Unit) {
        if (code.selection.min > 0) {
            onCodeChange(code.copy(selection = TextRange(0)))
        }
    }

    LaunchedEffect(isFocused, code.selection, editorViewportHeightPx, textLayoutResult) {
        if (!isFocused) return@LaunchedEffect
        val layout = textLayoutResult ?: return@LaunchedEffect
        val viewport = editorViewportHeightPx
        if (viewport <= 0) return@LaunchedEffect
        val layoutEnd = layout.getLineEnd(layout.lineCount - 1)
        val cursorOffset = currentCode.selection.min.coerceIn(0, layoutEnd)
        val line = layout.getLineForOffset(cursorOffset)
        val topPaddingPx = with(density) { EDITOR_TOP_PADDING_DP.dp.toPx() }.toInt()
        val marginPx = with(density) { CURSOR_SCROLL_MARGIN_DP.dp.toPx() }.toInt()
        val lineTop = (topPaddingPx + layout.getLineTop(line)).toInt()
        val lineBottom = (topPaddingPx + layout.getLineBottom(line)).toInt()
        val current = verticalScrollState.value
        val target =
            when {
                lineTop < current -> lineTop - marginPx
                lineBottom > current + viewport -> lineBottom - viewport + marginPx
                else -> return@LaunchedEffect
            }
        verticalScrollState.scrollTo(target)
    }

    val undoStack = rememberSaveable(saver = UndoStackSaver) { mutableStateListOf(code) }
    val redoStack = rememberSaveable(saver = UndoStackSaver) { mutableStateListOf() }
    var lastUndoSave by rememberSaveable(stateSaver = TextFieldValueSaver) { mutableStateOf(code) }

    val clipboardManager = LocalClipboard.current
    val context = LocalContext.current

    LaunchedEffect(code.text) {
        delay(AUTO_SAVE_DELAY.milliseconds)
        if (lastUndoSave.text != code.text) {
            undoStack.add(code)
            if (undoStack.size > UNDO_LIMIT) undoStack.removeAt(0)
            redoStack.clear()
            lastUndoSave = code
        }
    }

    val searchMatches by remember(code.text, searchQuery) {
        derivedStateOf { findSearchMatches(code.text, searchQuery) }
    }

    LaunchedEffect(searchQuery) {
        currentMatchIndex = if (searchMatches.isNotEmpty()) 0 else -1
    }

    val activeMatchColor = MaterialTheme.colorScheme.primaryContainer
    val passiveMatchColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)

    val searchTransformation =
        remember(
            searchMatches,
            currentMatchIndex,
            isSearchVisible,
            activeMatchColor,
            passiveMatchColor,
        ) {
            if (isSearchVisible && searchMatches.isNotEmpty()) {
                SearchVisualTransformation(
                    searchMatches,
                    currentMatchIndex,
                    activeMatchColor,
                    passiveMatchColor,
                )
            } else {
                VisualTransformation.None
            }
        }

    val actions =
        remember(interpreter) {
            EditorActions(onCodeChange, interpreter, undoStack, redoStack)
        }

    // Stable identities keep the toolbar from recomposing on every keystroke;
    // the handlers read the latest code through `currentCodeState`.
    val toolbarHandlers =
        remember(actions, interpreter, coroutineScope, verticalScrollState, clipboardManager, context) {
            EditorToolbarHandlers(
                onUndo = { actions.undo(actions.onCodeChange) },
                onRedo = { actions.redo(actions.onCodeChange) },
                onToggleSearch = { isSearchVisible = !isSearchVisible },
                onToggleComment = {
                    onCodeChange(
                        currentCodeState.value.toggleComment(
                            LanguageUtils.getCommentSymbol(interpreter),
                        ),
                    )
                },
                onHide = { isAccessoryVisible = false },
                onInsertSymbol = { actions.handleInsertSymbol(currentCodeState.value, it) },
                onSelectAll = { actions.selectAll(currentCodeState.value) },
                onPaste = {
                    val clipData = clipboardManager.nativeClipboard.primaryClip
                    val text =
                        if (clipData != null && clipData.itemCount > 0) {
                            clipData.getItemAt(0).coerceToText(context).toString()
                        } else {
                            null
                        }
                    actions.handlePaste(currentCodeState.value, text)
                },
                onToggleWrap = { isWrappingEnabled = !isWrappingEnabled },
                onScrollTop = { coroutineScope.launch { verticalScrollState.animateScrollTo(0) } },
                onScrollBottom = {
                    coroutineScope.launch {
                        verticalScrollState.animateScrollTo(
                            verticalScrollState.maxValue,
                        )
                    }
                },
            )
        }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            EditorSearchBar(
                visible = isSearchVisible,
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                matchInfo = if (searchMatches.isNotEmpty()) "${currentMatchIndex + 1}/${searchMatches.size}" else null,
                onPrev = {
                    currentMatchIndex = navigateSearch(searchMatches, currentMatchIndex, -1)
                },
                onNext = {
                    currentMatchIndex = navigateSearch(searchMatches, currentMatchIndex, 1)
                },
                onClose = {
                    isSearchVisible = false
                    searchQuery = ""
                },
            )

            MainEditorArea(
                code = code,
                onCodeChange = { actions.handleCodeChange(code, it) },
                textLayoutResult = textLayoutResult,
                onTextLayout = { textLayoutResult = it },
                scrollState = verticalScrollState,
                isWrappingEnabled = isWrappingEnabled,
                visualTransformation = searchTransformation,
                focusRequester = focusRequester,
                onViewportSizeChange = { editorViewportHeightPx = it },
                viewportHeightPx = editorViewportHeightPx,
                onFocusChange = { isFocused = it },
                onBottomClick = { actions.handleBottomClick(code, focusRequester) },
            )
        }

        EditorAccessoryWrapper(
            isVisible = isAccessoryVisible,
            onShow = remember { { isAccessoryVisible = true } },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            EditorAccessoryToolbar(
                undoEnabled = undoStack.size > 1,
                redoEnabled = redoStack.isNotEmpty(),
                onUndo = toolbarHandlers.onUndo,
                onRedo = toolbarHandlers.onRedo,
                onToggleSearch = toolbarHandlers.onToggleSearch,
                onToggleComment = toolbarHandlers.onToggleComment,
                onHide = toolbarHandlers.onHide,
                onInsertSymbol = toolbarHandlers.onInsertSymbol,
                interpreter = interpreter,
                onSelectAll = toolbarHandlers.onSelectAll,
                onPaste = toolbarHandlers.onPaste,
                onToggleWrap = toolbarHandlers.onToggleWrap,
                isWrappingEnabled = isWrappingEnabled,
                onScrollTop = toolbarHandlers.onScrollTop,
                onScrollBottom = toolbarHandlers.onScrollBottom,
            )
        }
    }
}

@Composable
private fun EditorAccessoryWrapper(
    isVisible: Boolean,
    onShow: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedContent(
        targetState = isVisible,
        modifier = modifier,
        label = "ToolbarTransition",
        transitionSpec = {
            val spec = tween<Float>(ANIMATION_DURATION)
            val slide = tween<IntOffset>(ANIMATION_DURATION)
            if (targetState) {
                (slideInVertically(slide) { it } + fadeIn(spec)).togetherWith(fadeOut(spec))
            } else {
                fadeIn(tween(ANIMATION_DURATION, delayMillis = ANIMATION_DURATION))
                    .togetherWith(slideOutVertically(slide) { it } + fadeOut(spec))
            }
        },
    ) { show ->
        if (show) {
            content()
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onShow),
            ) {
                Box(modifier = Modifier.height(36.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        stringResource(R.string.cd_show_toolbar),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

private class EditorToolbarHandlers(
    val onUndo: () -> Unit,
    val onRedo: () -> Unit,
    val onToggleSearch: () -> Unit,
    val onToggleComment: () -> Unit,
    val onHide: () -> Unit,
    val onInsertSymbol: (String) -> Unit,
    val onSelectAll: () -> Unit,
    val onPaste: () -> Unit,
    val onToggleWrap: () -> Unit,
    val onScrollTop: () -> Unit,
    val onScrollBottom: () -> Unit,
)

private class EditorActions(
    val onCodeChange: (TextFieldValue) -> Unit,
    val interpreter: String,
    val undoStack: MutableList<TextFieldValue>,
    val redoStack: MutableList<TextFieldValue>,
) {
    fun undo(update: (TextFieldValue) -> Unit) {
        if (undoStack.size > 1) {
            val current = undoStack.removeAt(undoStack.size - 1)
            redoStack.add(current)
            update(undoStack.last())
        }
    }

    fun redo(update: (TextFieldValue) -> Unit) {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.size - 1)
            undoStack.add(next)
            update(next)
        }
    }

    fun selectAll(current: TextFieldValue) {
        onCodeChange(
            current.copy(
                selection = TextRange(0, current.text.length),
            ),
        )
    }

    fun handlePaste(
        current: TextFieldValue,
        clipboardText: String?,
    ) {
        if (!clipboardText.isNullOrEmpty()) {
            onCodeChange(current.insert(clipboardText))
        }
    }

    fun handleCodeChange(
        oldValue: TextFieldValue,
        newValue: TextFieldValue,
    ) {
        val newText = newValue.text
        val cursor = newValue.selection.start

        if (newText.length != oldValue.text.length + 1) {
            onCodeChange(newValue)
            return
        }

        val char = newText[cursor - 1]
        if (char == '\n') {
            val indent = getIndentation(newText, cursor - 1)
            if (indent.isNotEmpty()) {
                val result = newText.take(cursor) + indent + newText.substring(cursor)
                onCodeChange(
                    newValue.copy(
                        text = result,
                        selection = TextRange(cursor + indent.length),
                    ),
                )
                return
            }
        }

        val pairs = mapOf('(' to ')', '{' to '}', '[' to ']', '"' to '"', '\'' to '\'')
        if (pairs.containsKey(char)) {
            onCodeChange(
                newValue.insert(pairs[char].toString()).copy(selection = TextRange(cursor)),
            )
            return
        }

        onCodeChange(newValue)
    }

    fun handleInsertSymbol(
        current: TextFieldValue,
        symbol: String,
    ) {
        when (symbol) {
            "HOME_KEY" -> {
                val start = current.text.lastIndexOf('\n', current.selection.start - 1) + 1
                onCodeChange(current.copy(selection = TextRange(start)))
            }

            "END_KEY" -> {
                val index = current.text.indexOf('\n', current.selection.start)
                val end = if (index == -1) current.text.length else index
                onCodeChange(current.copy(selection = TextRange(end)))
            }

            "BACKTAB" -> {
                val cursor = current.selection.start
                val lineStart =
                    current.text.lastIndexOf('\n', cursor - 1).let { if (it == -1) 0 else it + 1 }
                val spaces = "    "
                if (current.text.startsWith(spaces, lineStart)) {
                    onCodeChange(
                        current.copy(
                            text = current.text.removeRange(lineStart, lineStart + 4),
                            selection = TextRange((cursor - 4).coerceAtLeast(lineStart)),
                        ),
                    )
                } else if (current.text.startsWith("\t", lineStart)) {
                    onCodeChange(
                        current.copy(
                            text = current.text.removeRange(lineStart, lineStart + 1),
                            selection = TextRange((cursor - 1).coerceAtLeast(lineStart)),
                        ),
                    )
                }
            }

            else -> onCodeChange(current.insert(symbol))
        }
    }

    fun handleBottomClick(
        code: TextFieldValue,
        focus: FocusRequester,
    ) {
        val currentText = code.text
        if (currentText.isNotEmpty() && !currentText.endsWith("\n")) {
            val indent = getIndentation(currentText, currentText.length)
            val newText = "$currentText\n$indent"
            onCodeChange(code.copy(text = newText, selection = TextRange(newText.length)))
        } else {
            onCodeChange(code.copy(selection = TextRange(currentText.length)))
        }
        focus.requestFocus()
    }
}

@Composable
private fun MainEditorArea(
    code: TextFieldValue,
    onCodeChange: (TextFieldValue) -> Unit,
    textLayoutResult: TextLayoutResult?,
    onTextLayout: (TextLayoutResult) -> Unit,
    scrollState: ScrollState,
    isWrappingEnabled: Boolean,
    visualTransformation: VisualTransformation,
    focusRequester: FocusRequester,
    onViewportSizeChange: (Int) -> Unit,
    viewportHeightPx: Int,
    onFocusChange: (Boolean) -> Unit,
    onBottomClick: () -> Unit,
) {
    val bottomBuffer =
        with(LocalDensity.current) {
            (TOOLBAR_HEIGHT_DP.dp + (EXTRA_LINES_COUNT * LINE_HEIGHT_SP).sp.toDp() + 120.dp)
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(Color.Transparent),
    ) {
        LineNumberGutter(
            code.text,
            textLayoutResult,
            scrollState,
            EXTRA_LINES_COUNT,
            TOOLBAR_HEIGHT_DP.dp,
            viewportHeightPx,
        )

        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onSizeChanged { onViewportSizeChange(it.height) }
                    .verticalScroll(scrollState)
                    .then(
                        if (isWrappingEnabled) {
                            Modifier
                        } else {
                            Modifier.horizontalScroll(
                                rememberScrollState(),
                            )
                        },
                    ),
        ) {
            Column {
                BasicTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    onTextLayout = onTextLayout,
                    textStyle =
                        TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            lineHeight = LINE_HEIGHT_SP.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = visualTransformation,
                    modifier =
                        Modifier
                            .then(if (isWrappingEnabled) Modifier.fillMaxWidth() else Modifier)
                            .padding(horizontal = 12.dp)
                            .padding(top = EDITOR_TOP_PADDING_DP.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged { onFocusChange(it.isFocused) }
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                            }.testTag("code_editor_input"),
                    decorationBox = { inner ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box {
                                if (code.text.isEmpty()) {
                                    Text(
                                        stringResource(R.string.editor_placeholder),
                                        modifier = Modifier.padding(top = 2.dp),
                                        color =
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                alpha = 0.5f,
                                            ),
                                    )
                                }
                                inner()
                            }
                        }
                    },
                )
                Spacer(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(bottomBuffer)
                            .clickable(
                                interactionSource =
                                    remember {
                                        MutableInteractionSource()
                                    },
                                indication = null,
                                onClick = onBottomClick,
                            ),
                )
            }
        }
    }
}

private fun getIndentation(
    text: String,
    cursor: Int,
): String {
    if (cursor <= 0) return ""
    val lastNL = text.take(cursor).lastIndexOf('\n')
    val start = if (lastNL == -1) 0 else lastNL + 1
    return text.substring(start, cursor).takeWhile { it.isWhitespace() }
}

private fun findSearchMatches(
    text: String,
    query: String,
): List<IntRange> {
    if (query.isEmpty()) return emptyList()
    val matches = mutableListOf<IntRange>()
    var index = text.indexOf(query, ignoreCase = true)
    while (index >= 0) {
        matches.add(index until (index + query.length))
        index = text.indexOf(query, index + 1, ignoreCase = true)
    }
    return matches
}

private fun navigateSearch(
    matches: List<IntRange>,
    current: Int,
    delta: Int,
): Int {
    if (matches.isEmpty()) return -1
    var next = current + delta
    if (next >= matches.size) next = 0
    if (next < 0) next = matches.size - 1
    return next
}

@Composable
fun EditorSearchBar(
    visible: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    matchInfo: String?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.Search,
                    null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                    textStyle =
                        TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                        ),
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                stringResource(R.string.editor_search_placeholder),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                        inner()
                    },
                )
                if (matchInfo != null) {
                    Text(
                        text = matchInfo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
                IconButton(onClick = onPrev, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        stringResource(R.string.cd_prev_match),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        stringResource(R.string.cd_next_match),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.Close,
                        stringResource(R.string.cd_close_search),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun AccessoryKey(
    symbol: String,
    width: Dp = 36.dp,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .height(40.dp)
                .widthIn(min = width)
                .clip(RoundedCornerShape(8.dp))
                .background(if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
            color = if (highlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun LineNumberGutter(
    text: String,
    layoutResult: TextLayoutResult?,
    scrollState: ScrollState,
    extraLines: Int,
    bottomBuffer: Dp,
    viewportHeightPx: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { 14.sp.toPx() }
    val lineHeightPx = with(density) { 20.sp.toPx() }
    val topPaddingPx = with(density) { EDITOR_TOP_PADDING_DP.dp.toPx() }
    val sidePaddingPx = with(density) { 4.dp.toPx() }
    val bottomBufferPx = with(density) { bottomBuffer.toPx() }

    val numberColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val extraNumberColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f).toArgb()

    val numberPaint =
        remember(numberColor, fontSizePx) {
            TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                textSize = fontSizePx
                color = numberColor
                textAlign = Paint.Align.RIGHT
                letterSpacing = -0.08f
            }
        }
    val extraPaint =
        remember(extraNumberColor, fontSizePx) {
            TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.MONOSPACE
                textSize = fontSizePx
                color = extraNumberColor
                textAlign = Paint.Align.RIGHT
                letterSpacing = -0.08f
            }
        }

    // Offsets at which a new physical (numbered) line starts.
    val lineStarts =
        remember(text) {
            val starts = mutableSetOf<Int>()
            starts.add(0)
            text.forEachIndexed { index, char ->
                if (char == '\n') starts.add(index + 1)
            }
            starts
        }
    val physicalLineCount = remember(text) { text.count { it == '\n' } + 1 }

    // Hugs the widest number drawn; recomputes only when the digit count changes.
    val gutterWidthDp =
        remember(numberPaint, physicalLineCount + extraLines, density) {
            val widest = numberPaint.measureText((physicalLineCount + extraLines).toString())
            with(density) { (widest + 2 * sidePaddingPx + 1f).toDp() }.coerceAtLeast(24.dp)
        }

    val contentHeightPx =
        if (layoutResult != null) {
            topPaddingPx + layoutResult.size.height + extraLines * lineHeightPx + bottomBufferPx
        } else {
            0f
        }

    Box(
        modifier =
            modifier
                .width(gutterWidthDp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                .verticalScroll(scrollState),
    ) {
        if (layoutResult != null) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(with(density) { contentHeightPx.toDp() }),
            ) {
                // Reading scroll here re-runs only the draw phase, not recomposition.
                val viewTop = scrollState.value.toFloat()
                val viewBottom = viewTop + viewportHeightPx
                val layout = layoutResult
                val lineCount = layout.lineCount
                val rightX = size.width - sidePaddingPx

                var physicalLine = 0
                var i = 0
                // Skip (but still count) the visual lines scrolled out above.
                while (i < lineCount && topPaddingPx + layout.getLineBottom(i) < viewTop) {
                    if (lineStarts.contains(layout.getLineStart(i))) physicalLine++
                    i++
                }
                while (i < lineCount && topPaddingPx + layout.getLineTop(i) <= viewBottom) {
                    if (lineStarts.contains(layout.getLineStart(i))) {
                        physicalLine++
                        val baseline =
                            topPaddingPx + layout.getLineTop(i) - numberPaint.ascent()
                        val label = physicalLine.toString()
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawText(
                                label,
                                rightX,
                                baseline,
                                numberPaint,
                            )
                        }
                    }
                    i++
                }
                val extraTop = topPaddingPx + layout.size.height
                if (extraTop + extraLines * lineHeightPx > viewTop && extraTop < viewBottom) {
                    for (e in 0 until extraLines) {
                        val baseline = extraTop + e * lineHeightPx - extraPaint.ascent()
                        val label = (physicalLineCount + e + 1).toString()
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawText(
                                label,
                                rightX,
                                baseline,
                                extraPaint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorAccessoryToolbar(
    undoEnabled: Boolean,
    redoEnabled: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleSearch: () -> Unit,
    onToggleComment: () -> Unit,
    onHide: () -> Unit,
    onInsertSymbol: (String) -> Unit,
    onToggleWrap: () -> Unit,
    onScrollTop: () -> Unit,
    onSelectAll: () -> Unit,
    onPaste: () -> Unit,
    onScrollBottom: () -> Unit,
    isWrappingEnabled: Boolean,
    interpreter: String,
) {
    val snippets =
        remember(interpreter) {
            getSnippetsForInterpreter(interpreter)
        }

    val symbols =
        remember {
            listOf(
                "(",
                ")",
                "{",
                "}",
                "[",
                "]",
                "\"",
                "'",
                "=",
                "$",
                "|",
                "&",
                ";",
                "/",
                "\\",
                "!",
                "<",
                ">",
            )
        }

    Column {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = 4.dp,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        ) {
            Column {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row {
                        IconButton(onClick = onUndo, enabled = undoEnabled) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                stringResource(R.string.cd_undo),
                                tint =
                                    if (undoEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = 0.3f,
                                        )
                                    },
                            )
                        }
                        IconButton(onClick = onRedo, enabled = redoEnabled) {
                            Icon(
                                Icons.AutoMirrored.Filled.Redo,
                                stringResource(R.string.cd_redo),
                                tint =
                                    if (redoEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = 0.3f,
                                        )
                                    },
                            )
                        }
                        IconButton(onClick = onToggleSearch) {
                            Icon(
                                Icons.Default.Search,
                                stringResource(R.string.cd_search),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = onScrollTop) {
                            Icon(
                                Icons.Default.VerticalAlignTop,
                                stringResource(R.string.top),
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        IconButton(onClick = onScrollBottom) {
                            Icon(
                                Icons.Default.VerticalAlignBottom,
                                stringResource(R.string.bottom),
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        IconButton(onClick = onToggleComment) {
                            Icon(
                                Icons.AutoMirrored.Filled.Comment,
                                stringResource(R.string.cd_comment),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = onToggleWrap) {
                            Icon(
                                if (isWrappingEnabled) Icons.AutoMirrored.Filled.WrapText else Icons.AutoMirrored.Filled.FormatAlignLeft,
                                contentDescription = stringResource(R.string.toggle_wrap),
                                tint = if (isWrappingEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(onClick = onSelectAll) {
                            Icon(
                                Icons.Default.SelectAll,
                                contentDescription = stringResource(R.string.select_all),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }

                        IconButton(onClick = onPaste) {
                            Icon(
                                Icons.Default.ContentPaste,
                                contentDescription = stringResource(R.string.paste),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    IconButton(onClick = onHide) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            stringResource(R.string.cd_hide_toolbar),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                LazyRow(
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        AccessoryKey(
                            "⏎",
                            width = 48.dp,
                            highlight = true,
                        ) { onInsertSymbol("\n") }
                    }
                    item { AccessoryKey("⇤", width = 40.dp) { onInsertSymbol("BACKTAB") } }
                    item { AccessoryKey("⇥", width = 40.dp) { onInsertSymbol("    ") } }

                    item { AccessoryKey("Home", width = 50.dp) { onInsertSymbol("HOME_KEY") } }
                    item { AccessoryKey("End", width = 50.dp) { onInsertSymbol("END_KEY") } }

                    items(snippets) { snippet ->
                        AccessoryKey(snippet.label, width = 60.dp) {
                            onInsertSymbol(snippet.code)
                        }
                    }

                    items(symbols) { symbol ->
                        AccessoryKey(symbol) { onInsertSymbol(symbol) }
                    }
                }
            }
        }
    }
}

@DevicePreviews
@Composable
fun CodeEditorPreview() {
    val initialText =
        """
def calculate_sum(a, b):
    result = a + b
    return result

# TODO: Add more functions
        """.trimIndent()

    var codeState by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length),
            ),
        )
    }
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            CodeEditor(
                code = codeState,
                onCodeChange = { codeState = it },
                interpreter = "python",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

fun getSnippetsForInterpreter(interpreter: String): List<Snippet> =
    when (interpreter.trim()) {
        "python", "python3" ->
            listOf(
                Snippet("def", "def name():\n    "),
                Snippet("if", "if condition:\n    "),
                Snippet("print", "print()"),
            )

        "node", "nodejs", "js" ->
            listOf(
                Snippet("func", "function name() {\n    \n}"),
                Snippet("log", "console.log()"),
                Snippet("if", "if (condition) {\n    \n}"),
            )

        "bash", "sh" ->
            listOf(
                Snippet("if", "if [ condition ]; then\n    \nfi"),
                Snippet("echo", "echo \"\""),
                Snippet("var", "VAR=\"value\""),
            )

        "cpp", "g++", "gcc" ->
            listOf(
                Snippet("main", "int main() {\n    return 0;\n}"),
                Snippet("inc", "#include <iostream>"),
                Snippet("out", "std::cout <<  << std::endl;"),
            )

        else -> emptyList()
    }

data class Snippet(
    val label: String,
    val code: String,
)
