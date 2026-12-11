package io.github.swiftstagrime.termuxrunner.ui.features.home

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.swiftstagrime.termuxrunner.R
import io.github.swiftstagrime.termuxrunner.domain.model.Automation
import io.github.swiftstagrime.termuxrunner.domain.model.Category
import io.github.swiftstagrime.termuxrunner.domain.model.Script
import io.github.swiftstagrime.termuxrunner.ui.components.ScriptIcon
import io.github.swiftstagrime.termuxrunner.ui.features.home.components.QuickSettingsBanner
import io.github.swiftstagrime.termuxrunner.ui.features.scriptconfigdialog.ScriptConfigDialog
import io.github.swiftstagrime.termuxrunner.ui.features.scriptconfigdialog.ScriptConfigState
import io.github.swiftstagrime.termuxrunner.ui.preview.DevicePreviews
import io.github.swiftstagrime.termuxrunner.ui.preview.sampleScripts
import io.github.swiftstagrime.termuxrunner.ui.preview.stubHomeActions
import io.github.swiftstagrime.termuxrunner.ui.theme.ScriptRunnerForTermuxTheme

data class HomeActions(
    val onSearchQueryChange: (String) -> Unit,
    val onOpenConfig: (Script) -> Unit,
    val onDismissConfig: () -> Unit,
    val onAddClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onScriptCodeClick: (Script) -> Unit,
    val onRunClick: (Script) -> Unit,
    val onDeleteScript: (Script) -> Unit,
    val onDuplicateScript: (Script) -> Unit,
    val onCreateShortcutClick: (Script) -> Unit,
    val onUpdateScript: (Script) -> Unit,
    val onHeartbeatToggle: (Boolean) -> Unit,
    val onRequestBatteryUnrestricted: () -> Unit,
    val onRequestNotificationPermission: () -> Unit,
    val onProcessImage: suspend (Uri) -> String?,
    val onCategorySelect: (Int?) -> Unit,
    val onSortOptionChange: (SortOption) -> Unit,
    val onAddNewCategory: (String) -> Unit,
    val onDeleteCategory: (Category) -> Unit,
    val onMove: (Int, Int) -> Unit,
    val onTileSettingsClick: () -> Unit,
    val onNavigateToAutomation: () -> Unit,
    val onNavigateToScriptHistory: (Script) -> Unit,
    val onExportScript: (Script) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    searchQuery: String,
    configState: ScriptConfigState?,
    originalScript: Script?,
    allAutomations: List<Automation>,
    isBatteryUnrestricted: Boolean,
    selectedCategoryId: Int?,
    sortOption: SortOption,
    bannerEnabled: Boolean,
    snackbarHostState: SnackbarHostState,
    actions: HomeActions,
) {
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val outerBackgroundColor = MaterialTheme.colorScheme.surface
    val sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest

    BackHandler(enabled = isSearchActive) {
        isSearchActive = false
        actions.onSearchQueryChange("")
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = outerBackgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CollapsingHomeTopBar(
                isSearchActive = isSearchActive,
                searchQuery = searchQuery,
                sortOption = sortOption,
                scrollBehavior = scrollBehavior,
                onToggleSearch = { isSearchActive = it },
                actions = actions,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = actions.onAddClick,
                modifier =
                    Modifier
                        .testTag("fab_add_script")
                        .padding(end = 8.dp, bottom = 8.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            ) {
                Icon(Icons.Default.Add, stringResource(R.string.cd_add_script))
            }
        },
    ) { padding ->
        Surface(
            modifier =
                Modifier
                    .padding(padding)
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 8.dp)
                    .fillMaxSize(),
            color = sheetContainerColor,
            shape = RoundedCornerShape(32.dp),
            shadowElevation = 1.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState) {
                    is HomeUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    is HomeUiState.Success -> {
                        ScriptList(
                            uiState = uiState,
                            searchQuery = searchQuery,
                            selectedCategoryId = selectedCategoryId,
                            sortOption = sortOption,
                            isSearchActive = isSearchActive,
                            bannerEnabled = bannerEnabled,
                            actions = actions,
                        )
                    }
                }
            }
        }

        if (configState != null && originalScript != null && uiState is HomeUiState.Success) {
            ScriptConfigDialog(
                state = configState,
                script = originalScript,
                categories = uiState.categories,
                allAutomations = allAutomations,
                onDismiss = actions.onDismissConfig,
                onSave = { updatedScript ->
                    actions.onUpdateScript(updatedScript)
                    actions.onDismissConfig()
                },
                onProcessImage = actions.onProcessImage,
                onHeartbeatToggle = actions.onHeartbeatToggle,
                isBatteryUnrestricted = isBatteryUnrestricted,
                onRequestBatteryUnrestricted = actions.onRequestBatteryUnrestricted,
                onAddNewCategory = actions.onAddNewCategory,
                onRequestNotificationPermission = actions.onRequestNotificationPermission,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CollapsingHomeTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    sortOption: SortOption,
    scrollBehavior: TopAppBarScrollBehavior,
    onToggleSearch: (Boolean) -> Unit,
    actions: HomeActions,
) {
    val appBarBgColor = MaterialTheme.colorScheme.surface

    Column(modifier = Modifier.background(appBarBgColor)) {
        if (isSearchActive) {
            TopAppBar(
                title = { SearchField(searchQuery, actions.onSearchQueryChange) },
                navigationIcon = {
                    IconButton(onClick = {
                        onToggleSearch(false)
                        actions.onSearchQueryChange("")
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.cd_close_search),
                        )
                    }
                },
                actions = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { actions.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, stringResource(R.string.cd_clear_search))
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
            )
        } else {
            LargeTopAppBar(
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                title = {
                    Text(
                        stringResource(R.string.home_title),
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    AppBarActions(sortOption, actions, onToggleSearch)
                },
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                stringResource(R.string.search_placeholder),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        },
        singleLine = true,
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AppBarActions(
    sortOption: SortOption,
    actions: HomeActions,
    onToggleSearch: (Boolean) -> Unit,
) {
    IconButton(onClick = { onToggleSearch(true) }) {
        Icon(Icons.Default.Search, stringResource(R.string.cd_search))
    }
    IconButton(
        onClick = actions.onNavigateToAutomation,
        modifier = Modifier.testTag("home_automation_btn"),
    ) {
        Icon(Icons.Default.Schedule, stringResource(R.string.cd_automation))
    }
    SortMenu(currentSort = sortOption, onSortSelected = actions.onSortOptionChange)
    IconButton(
        onClick = actions.onSettingsClick,
        modifier = Modifier.testTag("home_settings_btn"),
    ) {
        Icon(Icons.Default.Settings, stringResource(R.string.cd_settings))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScriptList(
    uiState: HomeUiState.Success,
    searchQuery: String,
    selectedCategoryId: Int?,
    sortOption: SortOption,
    isSearchActive: Boolean,
    bannerEnabled: Boolean,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val uncategorizedLabel = stringResource(R.string.uncategorized)

    val showBanner = bannerEnabled && !isSearchActive && searchQuery.isEmpty()
    val showTabs = !isSearchActive

    var listOffset = 0
    if (showBanner) listOffset++
    if (showTabs) listOffset++

    val lazyListState = rememberLazyListState()
    // The scroll key includes the sort option: switching the sort order resets the
    // scroll to the top (the LazyList would otherwise scroll to follow the previously
    // first visible item, which ends up somewhere else in the new order), and each
    // sort option remembers its own scroll position.
    val scrollKey =
        remember(selectedCategoryId, searchQuery, sortOption) {
            val baseKey =
                if (searchQuery.isNotEmpty()) {
                    "search_$searchQuery"
                } else {
                    selectedCategoryId?.toString() ?: "ALL_LIST_PERSISTENCE_KEY"
                }
            "${baseKey}_$sortOption"
        }

    val scrollPositions = rememberSaveable { mutableMapOf<String, Pair<Int, Int>>() }
    LaunchedEffect(scrollKey) {
        val saved = scrollPositions[scrollKey]
        if (saved != null) {
            lazyListState.scrollToItem(saved.first, saved.second)
        } else {
            lazyListState.scrollToItem(0, 0)
        }
    }

    LaunchedEffect(lazyListState, scrollKey) {
        snapshotFlow {
            if (lazyListState.isScrollInProgress) {
                lazyListState.firstVisibleItemIndex to lazyListState.firstVisibleItemScrollOffset
            } else {
                null
            }
        }.collect { position ->
            if (position != null) scrollPositions[scrollKey] = position
        }
    }

    val isManualSort = sortOption == SortOption.MANUAL
    var draggedItemIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var dragOffset by rememberSaveable { mutableFloatStateOf(0f) }

    LazyColumn(
        state = lazyListState,
        contentPadding = PaddingValues(top = 0.dp, start = 12.dp, end = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
            modifier
                .fillMaxSize()
                .then(
                    if (isManualSort) {
                        Modifier.pointerInput(Unit) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { offset ->
                                    lazyListState.layoutInfo.visibleItemsInfo
                                        .find {
                                            it.offset <= offset.y.toInt() && (it.offset + it.size) >= offset.y.toInt()
                                        }?.let { item ->
                                            if (item.index >= listOffset) {
                                                draggedItemIndex = item.index
                                            }
                                        }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset += dragAmount.y
                                    val currentIdx =
                                        draggedItemIndex ?: return@detectDragGesturesAfterLongPress
                                    val layoutInfo = lazyListState.layoutInfo
                                    val currentItem =
                                        layoutInfo.visibleItemsInfo.find { it.index == currentIdx }

                                    currentItem?.let {
                                        val targetCenter = it.offset + (it.size / 2) + dragOffset
                                        val targetItem =
                                            layoutInfo.visibleItemsInfo.find { info ->
                                                targetCenter.toInt() in info.offset..(info.offset + info.size)
                                            }

                                        if (targetItem != null &&
                                            targetItem.index != currentIdx &&
                                            targetItem.index >= listOffset
                                        ) {
                                            actions.onMove(
                                                currentIdx - listOffset,
                                                targetItem.index - listOffset,
                                            )
                                            draggedItemIndex = targetItem.index
                                            dragOffset = 0f
                                        }
                                    }
                                },
                                onDragEnd = {
                                    draggedItemIndex = null
                                    dragOffset = 0f
                                },
                                onDragCancel = {
                                    draggedItemIndex = null
                                    dragOffset = 0f
                                },
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
    ) {
        if (showBanner) {
            item(key = "banner_header") {
                Box(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                    QuickSettingsBanner(
                        uiState.tileMappings,
                        actions.onRunClick,
                        actions.onTileSettingsClick,
                        actions.onTileSettingsClick,
                    )
                }
            }
        }

        if (showTabs) {
            stickyHeader(key = "category_tabs_sticky") {
                Box(modifier = Modifier.zIndex(2f)) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(vertical = 8.dp),
                    ) {
                        CategoryTabs(
                            uiState.categories,
                            selectedCategoryId,
                            actions.onCategorySelect,
                            actions.onDeleteCategory,
                        )
                    }

                    val fadeHeight = 16.dp
                    val backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest

                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(fadeHeight)
                                .align(Alignment.BottomCenter)
                                .offset(y = fadeHeight)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(backgroundColor, Color.Transparent),
                                    ),
                                ),
                    )
                }
            }
        }

        val showHeaders = selectedCategoryId == null && searchQuery.isEmpty() && !isManualSort

        if (showHeaders) {
            uiState.scripts.groupBy { it.categoryId }.forEach { (catId, scripts) ->
                val catName = uiState.categories.find { it.id == catId }?.name ?: uncategorizedLabel
                item(key = "header_$catId") { CategoryHeader(catName) }
                items(items = scripts, key = { it.id }) { script ->
                    ScriptItem(
                        script = script,
                        onCodeClick = actions.onScriptCodeClick,
                        onConfigClick = actions.onOpenConfig,
                        onRunClick = actions.onRunClick,
                        onDeleteClick = actions.onDeleteScript,
                        onDuplicateClick = actions.onDuplicateScript,
                        onCreateShortcutClick = actions.onCreateShortcutClick,
                        onHistoryClick = actions.onNavigateToScriptHistory,
                        onExportClick = actions.onExportScript,
                    )
                }
            }
        } else {
            itemsIndexed(
                items = uiState.scripts,
                key = { _, script -> script.id },
            ) { index, script ->
                val absoluteIndex = index + listOffset
                val isDragging = absoluteIndex == draggedItemIndex

                val itemModifier =
                    if (isDragging) {
                        Modifier
                            .zIndex(3f)
                            .graphicsLayer {
                                translationY = dragOffset
                                scaleX = 1.04f
                                scaleY = 1.04f
                                alpha = 0.9f
                                shadowElevation = 8.dp.toPx()
                            }
                    } else {
                        Modifier
                    }

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .then(itemModifier),
                ) {
                    ScriptItem(
                        script = script,
                        onCodeClick = actions.onScriptCodeClick,
                        onConfigClick = actions.onOpenConfig,
                        onRunClick = actions.onRunClick,
                        onDeleteClick = actions.onDeleteScript,
                        onDuplicateClick = actions.onDuplicateScript,
                        onCreateShortcutClick = actions.onCreateShortcutClick,
                        onHistoryClick = actions.onNavigateToScriptHistory,
                        onExportClick = actions.onExportScript,
                    )
                }
            }
        }
    }
}

/** One-line card preview; does bounded work regardless of script size. */
private fun codePreview(code: String): String =
    code
        .trimStart()
        .take(64)
        .replace('\n', ' ')
        .trim()
        .take(50)

@Composable
private fun ScriptItem(
    script: Script,
    onCodeClick: (Script) -> Unit,
    onConfigClick: (Script) -> Unit,
    onRunClick: (Script) -> Unit,
    onDeleteClick: (Script) -> Unit,
    onDuplicateClick: (Script) -> Unit,
    onCreateShortcutClick: (Script) -> Unit,
    onHistoryClick: (Script) -> Unit,
    onExportClick: (Script) -> Unit,
) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onCodeClick(script) },
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScriptIcon(
                iconPath = script.iconPath,
                modifier = Modifier.size(56.dp),
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = script.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = codePreview(script.code),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledIconButton(
                    onClick = { onRunClick(script) },
                    modifier = Modifier.size(40.dp),
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.cd_run_script),
                        modifier = Modifier.size(20.dp),
                    )
                }

                ScriptContextMenu(
                    script = script,
                    onConfigClick = onConfigClick,
                    onCreateShortcutClick = onCreateShortcutClick,
                    onDeleteClick = onDeleteClick,
                    onDuplicateClick = onDuplicateClick,
                    onHistoryClick = onHistoryClick,
                    onExportClick = onExportClick,
                )
            }
        }
    }
}

@Composable
private fun ScriptContextMenu(
    script: Script,
    onConfigClick: (Script) -> Unit,
    onCreateShortcutClick: (Script) -> Unit,
    onDeleteClick: (Script) -> Unit,
    onDuplicateClick: (Script) -> Unit,
    onHistoryClick: (Script) -> Unit,
    onExportClick: (Script) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { showMenu = true }) {
            Icon(
                Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.more),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 4.dp,
            modifier = Modifier.width(180.dp),
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.menu_configuration),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Settings,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onConfigClick(script)
                },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.menu_pin_shortcut),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.PushPin,
                        null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onCreateShortcutClick(script)
                },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.history_title),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.History,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onHistoryClick(script)
                },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.menu_export_script),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Download,
                        null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onExportClick(script)
                },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.menu_duplicate),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.ContentCopy,
                        null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onDuplicateClick(script)
                },
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.menu_delete),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = {
                    showMenu = false
                    onDeleteClick(script)
                },
            )
        }
    }
}

@Composable
fun SortMenu(
    currentSort: SortOption,
    onSortSelected: (SortOption) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { showMenu = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.sort))
        }
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = RoundedCornerShape(12),
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.manual_grouped)) },
                onClick = {
                    onSortSelected(SortOption.MANUAL)
                    showMenu = false
                },
                leadingIcon = {
                    if (currentSort == SortOption.MANUAL) {
                        Icon(
                            Icons.Default.DragIndicator,
                            stringResource(R.string.manual),
                        )
                    }
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.name_a_z)) },
                onClick = {
                    onSortSelected(SortOption.NAME_ASC)
                    showMenu = false
                },
                leadingIcon = {
                    if (currentSort == SortOption.NAME_ASC) {
                        Icon(
                            Icons.Default.SortByAlpha,
                            stringResource(R.string.a_z),
                        )
                    }
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.date_flat_list)) },
                onClick = {
                    onSortSelected(SortOption.DATE_NEWEST)
                    showMenu = false
                },
                leadingIcon = {
                    if (currentSort == SortOption.DATE_NEWEST) {
                        Icon(
                            Icons.Default.History,
                            stringResource(R.string.newest_by_date),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun CategoryHeader(name: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp),
        modifier =
            Modifier
                .padding(top = 2.dp, bottom = 2.dp),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun CategoryTabs(
    categories: List<Category>,
    selectedCategoryId: Int?,
    onCategorySelect: (Int?) -> Unit,
    onDeleteCategory: (Category) -> Unit,
) {
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }

    LazyRow(
        contentPadding = PaddingValues(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item {
            CategoryChip(
                label = stringResource(R.string.label_all),
                isSelected = selectedCategoryId == null,
                onClick = { onCategorySelect(null) },
            )
        }

        items(categories, key = { it.id }) { category ->
            CategoryChip(
                label = category.name,
                isSelected = selectedCategoryId == category.id,
                onClick = { onCategorySelect(category.id) },
                onLongClick = { categoryToEdit = category },
            )
        }
    }

    categoryToEdit?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToEdit = null },
            title = { Text(stringResource(R.string.delete_category)) },
            text = {
                Text(
                    stringResource(
                        R.string.scripts_in_will_be_moved_to_uncategorized_this_cannot_be_undone,
                        cat.name,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCategory(cat)
                    categoryToEdit = null
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    categoryToEdit = null
                }) { Text(stringResource(R.string.cancel)) }
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(28.dp),
        )
    }
}

@Composable
private fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    var isPressed by remember { mutableStateOf(false) }

    val backgroundColor =
        when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            isPressed -> MaterialTheme.colorScheme.surfaceContainerHighest
            else -> MaterialTheme.colorScheme.surfaceContainer
        }

    val contentColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        }

    val borderColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        }

    Surface(
        modifier =
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            try {
                                isPressed = true
                                awaitRelease()
                            } finally {
                                isPressed = false
                            }
                        },
                        onTap = { onClick() },
                        onLongPress = {
                            isPressed = false
                            onLongClick?.invoke()
                        },
                    )
                },
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@DevicePreviews
@Composable
fun PreviewHomeScreen() {
    ScriptRunnerForTermuxTheme {
        HomeScreen(
            uiState = HomeUiState.Success(sampleScripts, emptyList(), emptyMap()),
            searchQuery = "",
            configState = null,
            originalScript = null,
            allAutomations = emptyList(),
            isBatteryUnrestricted = false,
            selectedCategoryId = null,
            sortOption = SortOption.NAME_ASC,
            bannerEnabled = true,
            snackbarHostState = SnackbarHostState(),
            actions = stubHomeActions,
        )
    }
}

@Preview(name = "Empty Home", showBackground = true)
@Composable
private fun PreviewEmptyHome() {
    ScriptRunnerForTermuxTheme {
        HomeScreen(
            uiState = HomeUiState.Success(emptyList(), emptyList(), emptyMap()),
            searchQuery = "",
            configState = null,
            originalScript = null,
            allAutomations = emptyList(),
            isBatteryUnrestricted = false,
            selectedCategoryId = null,
            sortOption = SortOption.NAME_ASC,
            bannerEnabled = true,
            snackbarHostState = SnackbarHostState(),
            actions = stubHomeActions,
        )
    }
}
