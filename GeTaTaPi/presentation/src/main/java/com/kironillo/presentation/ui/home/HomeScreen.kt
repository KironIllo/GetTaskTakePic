package com.kironillo.presentation.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.Topic
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.adaptive.currentWidthSizeClass
import com.kironillo.presentation.ui.adaptive.isCompactWidth
import com.kironillo.presentation.ui.adaptive.isExpandedWidth
import com.kironillo.presentation.ui.components.ErrorState
import com.kironillo.presentation.ui.components.InlineError
import com.kironillo.presentation.viewmodel.HomeUiState
import com.kironillo.presentation.viewmodel.HomeViewModel

/**
 * Главный экран приложения с заданиями, темами и статистикой.
 *
 * Связывает состояние [HomeViewModel] с адаптивным stateless-контентом.
 *
 * @param onLogout Колбэк выхода из аккаунта.
 * @param onTaskSelected Колбэк выбора задания.
 * @param viewModel ViewModel главного экрана.
 * @param onHistory Переход к истории отправок.
 * @param onProfile Переход к профилю.
 * @param onSettings Переход к настройкам.
 * @param onMap Переход к карте.
 */
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onTaskSelected: (Task) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onMap: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val topics by viewModel.topics.collectAsState()
    val selectedTopic by viewModel.selectedTopicId.collectAsState()
    val topicsError by viewModel.topicsError.collectAsState()
    val difficulty by viewModel.selectedDifficulty.collectAsState()
    val creating by viewModel.isCreatingTask.collectAsState()
    val createError by viewModel.createTaskError.collectAsState()
    val logoutError by viewModel.logoutError.collectAsState()
    val loggingOut by viewModel.isLoggingOut.collectAsState()
    val statistics by viewModel.statistics.collectAsState()
    val createTaskRetry: () -> Unit = { viewModel.createTask(onTaskSelected) }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, viewModel) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshTasks() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    HomeContent(
        uiState = uiState,
        topics = topics,
        selectedTopicId = selectedTopic,
        topicsError = topicsError,
        difficulty = difficulty,
        creating = creating,
        createError = createError,
        logoutError = logoutError,
        loggingOut = loggingOut,
        currentStreak = statistics?.currentStreak ?: 0,
        bestStreak = statistics?.bestStreak ?: 0,
        onSelectTopic = viewModel::selectTopic,
        onSelectDifficulty = viewModel::selectDifficulty,
        onCreateTask = createTaskRetry,
        onRetryTopics = viewModel::loadTopics,
        onRetryCreate = if (selectedTopic != null && !creating) createTaskRetry else null,
        onRetryTasks = viewModel::loadTasks,
        onTaskSelected = onTaskSelected,
        onProfile = onProfile,
        onLogout = { viewModel.logout(onLogout) },
        onHistory = onHistory,
        onSettings = onSettings,
        onMap = onMap,
    )
}

/**
 * Stateless home screen. Kept public so screenshots and previews can render the
 * real adaptive layout without network access or a ViewModel.
 */
@Composable
fun HomeContent(
    uiState: HomeUiState,
    topics: List<Topic>,
    selectedTopicId: String?,
    topicsError: String?,
    difficulty: TaskDifficulty,
    creating: Boolean,
    createError: String?,
    logoutError: String?,
    loggingOut: Boolean,
    currentStreak: Int,
    bestStreak: Int,
    onSelectTopic: (String) -> Unit,
    onSelectDifficulty: (TaskDifficulty) -> Unit,
    onCreateTask: () -> Unit,
    onRetryTopics: () -> Unit,
    onRetryCreate: (() -> Unit)?,
    onRetryTasks: () -> Unit,
    onTaskSelected: (Task) -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onMap: () -> Unit,
) {
    val widthSizeClass = currentWidthSizeClass()
    val twoPane = widthSizeClass != WindowWidthSizeClass.Compact

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            HomeBottomBar(
                onHistory = onHistory,
                onSettings = onSettings,
                onMap = onMap,
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            HomeTopBar(
                wide = twoPane,
                loggingOut = loggingOut,
                onProfile = onProfile,
                onLogout = onLogout,
            )

            if (twoPane) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    HomeActionPane(
                        modifier = Modifier.weight(0.95f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        topics = topics,
                        selectedTopicId = selectedTopicId,
                        topicsError = topicsError,
                        difficulty = difficulty,
                        creating = creating,
                        createError = createError,
                        logoutError = logoutError,
                        currentStreak = currentStreak,
                        bestStreak = bestStreak,
                        onSelectTopic = onSelectTopic,
                        onSelectDifficulty = onSelectDifficulty,
                        onCreateTask = onCreateTask,
                        onRetryTopics = onRetryTopics,
                        onRetryCreate = onRetryCreate,
                    )

                    Column(
                        modifier = Modifier.weight(1.05f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    ) {
                        HomeTasksSection(
                            uiState = uiState,
                            onTaskSelected = onTaskSelected,
                            onRetry = onRetryTasks,
                        )
                    }
                }
            } else {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                ) {
                    HomeActionPane(
                        modifier = Modifier.fillMaxWidth(),
                        topics = topics,
                        selectedTopicId = selectedTopicId,
                        topicsError = topicsError,
                        difficulty = difficulty,
                        creating = creating,
                        createError = createError,
                        logoutError = logoutError,
                        currentStreak = currentStreak,
                        bestStreak = bestStreak,
                        onSelectTopic = onSelectTopic,
                        onSelectDifficulty = onSelectDifficulty,
                        onCreateTask = onCreateTask,
                        onRetryTopics = onRetryTopics,
                        onRetryCreate = onRetryCreate,
                    )

                    HomeTasksSection(
                        uiState = uiState,
                        onTaskSelected = onTaskSelected,
                        onRetry = onRetryTasks,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    wide: Boolean,
    loggingOut: Boolean,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
) {
    val stackActions = !wide && LocalDensity.current.fontScale >= 1.3f
    val brand = stringResource(R.string.app_brand)

    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                brand,
                modifier = Modifier.weight(1f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!stackActions) {
                HomeHeaderActions(loggingOut = loggingOut, onProfile = onProfile, onLogout = onLogout)
            }
        }
        if (stackActions) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                HomeHeaderActions(loggingOut = loggingOut, onProfile = onProfile, onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun HomeHeaderActions(
    loggingOut: Boolean,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(
            onClick = onProfile,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.home_profile))
        }
        TextButton(
            onClick = onLogout,
            enabled = !loggingOut,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            if (loggingOut) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(
                    stringResource(R.string.home_logout),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HomeActionPane(
    modifier: Modifier,
    topics: List<Topic>,
    selectedTopicId: String?,
    topicsError: String?,
    difficulty: TaskDifficulty,
    creating: Boolean,
    createError: String?,
    logoutError: String?,
    currentStreak: Int,
    bestStreak: Int,
    onSelectTopic: (String) -> Unit,
    onSelectDifficulty: (TaskDifficulty) -> Unit,
    onCreateTask: () -> Unit,
    onRetryTopics: () -> Unit,
    onRetryCreate: (() -> Unit)?,
) {
    Column(modifier) {
        StreakCard(currentStreak = currentStreak, bestStreak = bestStreak)

        Text(
            stringResource(R.string.home_topics_title),
            Modifier.padding(top = 34.dp, bottom = 18.dp),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        if (topics.isEmpty() && topicsError != null) {
            ErrorState(
                message = topicsError,
                onRetry = onRetryTopics,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        } else if (topics.isEmpty()) {
            Text(
                stringResource(R.string.home_topics_loading),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(8.dp),
            )
        } else {
            TopicGrid(
                topics = topics,
                selectedTopicId = selectedTopicId,
                onSelectTopic = onSelectTopic,
            )
        }

        Text(
            stringResource(R.string.home_difficulty),
            Modifier.padding(start = 6.dp, top = 16.dp, bottom = 16.dp),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DifficultyChip(
                label = stringResource(R.string.difficulty_low),
                value = TaskDifficulty.EASY,
                selected = difficulty,
                modifier = Modifier.weight(1f),
                onSelect = onSelectDifficulty,
            )
            DifficultyChip(
                label = stringResource(R.string.difficulty_medium),
                value = TaskDifficulty.MEDIUM,
                selected = difficulty,
                modifier = Modifier.weight(1f),
                onSelect = onSelectDifficulty,
            )
            DifficultyChip(
                label = stringResource(R.string.difficulty_high),
                value = TaskDifficulty.HARD,
                selected = difficulty,
                modifier = Modifier.weight(1f),
                onSelect = onSelectDifficulty,
            )
        }

        Button(
            onClick = onCreateTask,
            enabled = !creating && selectedTopicId != null,
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp).heightIn(min = 58.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            if (creating) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    Text(stringResource(R.string.home_creating_task), fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            } else {
                Text(stringResource(R.string.home_create_task), fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }

        createError?.let { message ->
            InlineError(
                message = message,
                onRetry = onRetryCreate,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        logoutError?.let { message ->
            InlineError(message = message, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun StreakCard(
    currentStreak: Int,
    bestStreak: Int,
) {
    val streakText =
        if (currentStreak > 0) {
            pluralStringResource(R.plurals.home_streak_days, currentStreak, currentStreak)
        } else {
            stringResource(R.string.home_streak_zero)
        }
    val subtitle =
        if (bestStreak > 0) {
            stringResource(R.string.home_streak_best, bestStreak)
        } else {
            stringResource(R.string.home_streak_hint)
        }
    val description = "$streakText. $subtitle"

    Row(
        Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp),
            ).clearAndSetSemantics { contentDescription = description }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StreakFlame(active = currentStreak > 0)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                streakText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StreakFlame(active: Boolean) {
    if (!active) {
        Text(
            "🔥",
            modifier = Modifier.alpha(0.45f).clearAndSetSemantics {},
            fontSize = 34.sp,
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "streak-flame")
    val scale by
        transition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "streak-flame-scale",
        )
    Text(
        "🔥",
        modifier = Modifier.scale(scale).clearAndSetSemantics {},
        fontSize = 34.sp,
    )
}

@Composable
private fun TopicGrid(
    topics: List<Topic>,
    selectedTopicId: String?,
    onSelectTopic: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val minCell = 132.dp * fontScale
        val columns =
            when {
                isCompactWidth() -> 2
                else -> (maxWidth / minCell).toInt().coerceIn(2, if (isExpandedWidth()) 4 else 3)
            }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            topics.chunked(columns).forEach { rowTopics ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowTopics.forEach { topic ->
                        val selected = topic.id == selectedTopicId
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 76.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(12.dp),
                                ).selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { onSelectTopic(topic.id) },
                                ).padding(horizontal = 8.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                topic.title,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                autoSize =
                                    TextAutoSize.StepBased(
                                        minFontSize = 10.sp,
                                        maxFontSize = 14.sp,
                                        stepSize = 0.5.sp,
                                    ),
                            )
                        }
                    }
                    repeat(columns - rowTopics.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTasksSection(
    uiState: HomeUiState,
    onTaskSelected: (Task) -> Unit,
    onRetry: () -> Unit,
) {
    when (uiState) {
        HomeUiState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
        is HomeUiState.Content -> {
            Text(
                stringResource(R.string.home_my_tasks),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
            )
            uiState.tasks.forEach { task ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable(role = Role.Button) { onTaskSelected(task) },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(task.topic, fontWeight = FontWeight.SemiBold)
                        Text(task.targetObject)
                        Text(
                            stringResource(R.string.home_difficulty_label, difficultyLabel(task.difficulty)),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
        HomeUiState.Empty -> Unit
        is HomeUiState.Error ->
            ErrorState(
                message = uiState.message,
                onRetry = onRetry,
                modifier = Modifier.padding(vertical = 8.dp),
            )
    }
}

@Composable
private fun DifficultyChip(
    label: String,
    value: TaskDifficulty,
    selected: TaskDifficulty,
    modifier: Modifier,
    onSelect: (TaskDifficulty) -> Unit,
) {
    val isSelected = value == selected
    Box(
        modifier
            .heightIn(min = 52.dp)
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(16.dp),
            ).selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = { onSelect(value) },
            ).padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color =
                if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HomeBottomBar(
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onMap: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomItem(stringResource(R.string.home_nav_home), true, {}, Modifier.weight(1f))
        BottomItem(stringResource(R.string.home_nav_stats), false, onHistory, Modifier.weight(1f))
        BottomItem(stringResource(R.string.home_nav_map), false, onMap, Modifier.weight(1f))
        BottomItem(stringResource(R.string.home_nav_settings), false, onSettings, Modifier.weight(1f))
    }
}

@Composable
private fun BottomItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Text(
        label,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.Tab,
                    onClick = onClick,
                ).padding(horizontal = 4.dp, vertical = 10.dp),
        color =
            if (!enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            } else if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        fontSize = 14.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        autoSize =
            TextAutoSize.StepBased(
                minFontSize = 9.sp,
                maxFontSize = 14.sp,
                stepSize = 0.5.sp,
            ),
    )
}

@Composable
private fun difficultyLabel(value: TaskDifficulty): String =
    when (value) {
        TaskDifficulty.EASY -> stringResource(R.string.difficulty_low)
        TaskDifficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
        TaskDifficulty.HARD -> stringResource(R.string.difficulty_high)
    }
