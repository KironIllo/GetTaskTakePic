package com.kironillo.presentation.ui.history

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.kironillo.domain.model.CompletedTask
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.UserStatistics
import com.kironillo.presentation.R
import com.kironillo.presentation.history.HistoryViewModel
import com.kironillo.presentation.ui.components.ErrorState
import com.kironillo.presentation.ui.components.InlineError
import com.kironillo.presentation.viewmodel.HistoryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

/**
 * Экран истории отправленных фотографий с постраничной загрузкой.
 *
 * @param onBack Колбэк возврата назад.
 * @param viewModel ViewModel истории отправок.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val statistics by viewModel.statistics.collectAsState()
    val statisticsError by viewModel.statisticsError.collectAsState()

    var selectedItem by remember {
        mutableStateOf<SubmissionHistoryItem?>(null)
    }

    var fullScreenBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.stats_title)) },
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            when (val current = state) {
                HistoryUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                is HistoryUiState.Error -> {
                    ErrorState(
                        message = current.message,
                        onRetry = viewModel::loadHistory,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                is HistoryUiState.Success -> {
                    val currentStatistics = statistics
                    val currentStatisticsError = statisticsError
                    val listState = rememberLazyListState()

                    LaunchedEffect(
                        listState.layoutInfo.visibleItemsInfo
                            .lastOrNull()
                            ?.index,
                        listState.layoutInfo.totalItemsCount,
                    ) {
                        val lastVisible =
                            listState
                                .layoutInfo
                                .visibleItemsInfo
                                .lastOrNull()
                                ?.index ?: 0
                        val totalItems = listState.layoutInfo.totalItemsCount

                        if (
                            totalItems > 0 &&
                            lastVisible >= totalItems - 3 &&
                            current.hasMore
                        ) {
                            viewModel.loadNextPage()
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier =
                            Modifier
                                .fillMaxHeight()
                                .widthIn(max = 900.dp)
                                .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item(key = "statistics") {
                            when {
                                currentStatistics != null -> StatisticsHeader(currentStatistics)
                                currentStatisticsError != null ->
                                    InlineError(
                                        message = currentStatisticsError,
                                        onRetry = viewModel::loadStatistics,
                                    )
                                else ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator()
                                    }
                            }
                        }

                        if (currentStatistics != null) {
                            item(key = "completed-title") {
                                Text(
                                    stringResource(R.string.stats_completed_title),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            if (currentStatistics.completedTasks.isEmpty()) {
                                item(key = "completed-empty") {
                                    Text(
                                        stringResource(R.string.stats_completed_empty),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                items(
                                    items = currentStatistics.completedTasks,
                                    key = { "completed-${it.id}" },
                                ) { task ->
                                    CompletedTaskCard(task)
                                }
                            }
                        }

                        item(key = "history-title") {
                            Text(
                                stringResource(R.string.history_title),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        if (current.items.isEmpty()) {
                            item(key = "history-empty") {
                                Text(
                                    stringResource(R.string.history_empty),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(
                                items = current.items,
                                key = { it.id },
                            ) { item ->

                                Card(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedItem = item
                                            },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                    ) {
                                        HistoryPhoto(
                                            storagePath = item.storagePath,
                                            viewModel = viewModel,
                                            height = 200,
                                        )

                                        Spacer(
                                            modifier = Modifier.height(12.dp),
                                        )

                                        Text(stringResource(R.string.history_date, item.createdAt.substringBefore('.').replace('T', ' ')))

                                        Text(resultText(item))

                                        TextButton(
                                            onClick = {
                                                selectedItem = item
                                            },
                                        ) {
                                            Text(stringResource(R.string.action_details))
                                        }
                                    }
                                }
                            }
                        }

                        if (current.isLoadingMore) {
                            item {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        current.loadMoreError?.let { error ->
                            item {
                                InlineError(
                                    message = error,
                                    onRetry = viewModel::loadNextPage,
                                    retryLabel = stringResource(R.string.action_retry_loading),
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Подробности проверки

    selectedItem?.let { item ->

        AlertDialog(
            onDismissRequest = {
                selectedItem = null
            },
            title = {
                Text(stringResource(R.string.history_result_title))
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HistoryPhoto(
                        storagePath = item.storagePath,
                        viewModel = viewModel,
                        height = 260,
                        onPhotoClick = { bitmap ->
                            fullScreenBitmap = bitmap
                        },
                    )

                    Text(stringResource(R.string.history_task, item.taskId))

                    Text(stringResource(R.string.history_date, item.createdAt.substringBefore('.').replace('T', ' ')))

                    item.checkedAt?.let {
                        Text(stringResource(R.string.history_checked, it.substringBefore('.').replace('T', ' ')))
                    }

                    Text(resultText(item))

                    item.feedback?.let {
                        Text(stringResource(R.string.history_feedback, it))
                    }

                    item.confidence?.let {
                        Text(
                            stringResource(
                                R.string.history_confidence,
                                "%.1f".format(it * 100),
                            ),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedItem = null
                    },
                ) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }

    // Полноэкранная фотография

    fullScreenBitmap?.let { bitmap ->

        FullScreenPhoto(
            bitmap = bitmap,
            onDismiss = {
                fullScreenBitmap = null
            },
        )
    }
}

@Composable
private fun StatisticsHeader(statistics: UserStatistics) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "🔥",
                    modifier = Modifier.clearAndSetSemantics {},
                    fontSize = 32.sp,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (statistics.currentStreak > 0) {
                            pluralStringResource(
                                R.plurals.home_streak_days,
                                statistics.currentStreak,
                                statistics.currentStreak,
                            )
                        } else {
                            stringResource(R.string.home_streak_zero)
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.home_streak_best, statistics.bestStreak),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill(
                    value = statistics.completedTasks.size,
                    labelRes = R.string.stats_completed_count,
                    modifier = Modifier.weight(1f),
                )
                StatPill(
                    value = statistics.passedCount,
                    labelRes = R.string.stats_passed_count,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    value: Int,
    labelRes: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            stringResource(labelRes, value),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CompletedTaskCard(task: CompletedTask) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (task.topicTitle.isNotBlank()) {
                Text(task.topicTitle, fontWeight = FontWeight.SemiBold)
            }
            Text(task.prompt)
            Text(
                stringResource(R.string.home_difficulty_label, difficultyLabel(task.difficulty)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            task.completedAt?.let {
                Text(
                    stringResource(R.string.stats_completed_at, formatTimestamp(it)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun difficultyLabel(value: TaskDifficulty): String =
    when (value) {
        TaskDifficulty.EASY -> stringResource(R.string.difficulty_low)
        TaskDifficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
        TaskDifficulty.HARD -> stringResource(R.string.difficulty_high)
    }

private fun formatTimestamp(value: String): String = value.substringBefore('.').replace('T', ' ')

@Composable
private fun resultText(item: SubmissionHistoryItem): String =
    when (item.status.lowercase()) {
        "completed" ->
            if (item.passed == true) {
                stringResource(R.string.history_result_passed)
            } else {
                stringResource(R.string.history_result_failed)
            }

        "queued", "processing" ->
            stringResource(R.string.history_result_checking)

        "failed" ->
            stringResource(R.string.history_result_error)

        else -> stringResource(R.string.history_status, item.status)
    }

@Composable
private fun HistoryPhoto(
    storagePath: String,
    viewModel: HistoryViewModel,
    height: Int,
    onPhotoClick: ((Bitmap) -> Unit)? = null,
) {
    var bitmap by remember(storagePath) {
        mutableStateOf<Bitmap?>(null)
    }

    var loading by remember(storagePath) {
        mutableStateOf(true)
    }

    LaunchedEffect(storagePath) {
        loading = true

        bitmap =
            try {
                withContext(Dispatchers.IO) {
                    val photoUrl = viewModel.getPhotoUrl(storagePath)

                    URL(photoUrl).openStream().use {
                        BitmapFactory.decodeStream(it)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e(
                    "HistoryPhoto",
                    "Failed to load photo: $storagePath",
                    e,
                )
                null
            }

        loading = false
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height.dp)
                .clickable(
                    enabled = bitmap != null && onPhotoClick != null,
                ) {
                    bitmap?.let { onPhotoClick?.invoke(it) }
                },
        contentAlignment = Alignment.Center,
    ) {
        when {
            loading -> CircularProgressIndicator()

            bitmap != null -> {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = stringResource(R.string.cd_submission_photo),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            else -> Text(stringResource(R.string.history_photo_unavailable))
        }
    }
}

@Composable
private fun FullScreenPhoto(
    bitmap: Bitmap,
    onDismiss: () -> Unit,
) {
    var scale by remember {
        mutableFloatStateOf(1f)
    }

    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clipToBounds(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_full_photo),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            bitmap.width.toFloat() / bitmap.height.toFloat(),
                        ).graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }.pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 5f)
                            }
                        },
                contentScale = ContentScale.Fit,
            )

            TextButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}
