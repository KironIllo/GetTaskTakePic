package com.kironillo.presentation.ui.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.components.CelebrationOverlay
import com.kironillo.presentation.ui.components.PrimaryButton
import com.kironillo.presentation.viewmodel.ReviewUiState
import com.kironillo.presentation.viewmodel.ReviewViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Экран проверки выбранной фотографии и отображения результата.
 *
 * @param taskId Идентификатор задания.
 * @param photoUri URI выбранной фотографии.
 * @param onBack Колбэк возврата назад.
 * @param onGoHome Переход на главный экран.
 * @param viewModel ViewModel проверки фотографии.
 */
@Composable
fun ReviewScreen(
    taskId: String,
    photoUri: Uri,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val result = (uiState as? ReviewUiState.Success)?.result
    val passed = result?.passed == true
    val photoReadError = stringResource(R.string.review_photo_read_error)
    val genericError = stringResource(R.string.review_generic_error)

    LaunchedEffect(result) {
        if (result != null) vibrateForResult(context, passed)
    }

    val photoResult by produceState<Result<Bitmap>?>(
        initialValue = null,
        key1 = photoUri,
    ) {
        value =
            withContext(Dispatchers.IO) {
                runCatching {
                    val decoded =
                        if (photoUri.scheme == "file") {
                            BitmapFactory.decodeFile(photoUri.path)
                        } else {
                            context.contentResolver.openInputStream(photoUri)?.use {
                                BitmapFactory.decodeStream(it)
                            }
                        }
                    decoded ?: error(photoReadError)
                }
            }
    }
    val bitmap = photoResult?.getOrNull()

    LaunchedEffect(taskId, photoUri, photoResult) {
        if (bitmap != null && uiState is ReviewUiState.Idle) {
            viewModel.submitPhoto(
                taskId = taskId,
                photoPath = photoUri.toString(),
            )
        }
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.fillMaxHeight().widthIn(max = 720.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    val closeDescription = stringResource(R.string.cd_close)
                    TextButton(
                        onClick = onBack,
                        modifier =
                            Modifier
                                .width(48.dp)
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = closeDescription },
                    ) {
                        Text("×", modifier = Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.headlineMedium)
                    }
                }

                when {
                    photoResult == null -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    bitmap == null -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.review_photo_load_error),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    else -> {
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_selected_photo),
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                when (val state = uiState) {
                    ReviewUiState.Idle,
                    ReviewUiState.Loading,
                    is ReviewUiState.Processing,
                    -> {
                        CircularProgressIndicator(modifier = Modifier.padding(20.dp))
                        Text(
                            stringResource(R.string.review_checking),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            if (state is ReviewUiState.Loading) {
                                stringResource(R.string.review_uploading)
                            } else {
                                stringResource(R.string.review_waiting)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }

                    is ReviewUiState.Success -> {
                        Text(
                            if (state.result.passed == true) {
                                stringResource(R.string.review_success)
                            } else {
                                stringResource(R.string.review_failed)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color =
                                if (state.result.passed == true) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            textAlign = TextAlign.Center,
                        )
                        state.result.feedback?.let {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(it, textAlign = TextAlign.Center)
                        }
                        state.result.confidence?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stringResource(R.string.review_confidence, (it * 100).toInt()))
                        }
                        if (state.result.passed == true) {
                            state.currentStreak?.takeIf { it > 0 }?.let { streak ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    pluralStringResource(R.plurals.home_streak_days, streak, streak),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        PrimaryButton(
                            text = stringResource(R.string.action_go_home),
                            onClick = onGoHome,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        )
                    }

                    is ReviewUiState.Error -> {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            if (passed) {
                CelebrationOverlay(Modifier.fillMaxSize())
            }

            if (photoResult?.isFailure == true) {
                AlertDialog(
                    onDismissRequest = onBack,
                    title = { Text(stringResource(R.string.task_failure_title)) },
                    text = { Text(stringResource(R.string.review_photo_load_error_dialog)) },
                    confirmButton = {
                        TextButton(onClick = onBack) {
                            Text(stringResource(R.string.action_close))
                        }
                    },
                )
            }

            if (uiState is ReviewUiState.Error) {
                val error = (uiState as ReviewUiState.Error).message
                AlertDialog(
                    onDismissRequest = onBack,
                    title = { Text(stringResource(R.string.task_failure_title)) },
                    text = {
                        Text(error.ifBlank { genericError })
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.submitPhoto(
                                    taskId = taskId,
                                    photoPath = photoUri.toString(),
                                )
                            },
                        ) {
                            Text(stringResource(R.string.action_retry))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onBack) {
                            Text(stringResource(R.string.action_close))
                        }
                    },
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun vibrateForResult(
    context: Context,
    passed: Boolean,
) {
    val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        } ?: return
    if (!vibrator.hasVibrator()) return

    val effect =
        if (passed) {
            VibrationEffect.createOneShot(45, 90)
        } else {
            VibrationEffect.createWaveform(longArrayOf(0, 95, 70, 95), intArrayOf(0, 230, 0, 230), -1)
        }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
    } else {
        vibrator.vibrate(effect)
    }
}
