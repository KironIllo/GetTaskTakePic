package com.kironillo.presentation.ui.task

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.adaptive.isCompactHeight
import com.kironillo.presentation.ui.adaptive.isExpandedWidth
import com.kironillo.presentation.ui.components.AppCard
import com.kironillo.presentation.ui.components.PrimaryButton
import com.kironillo.presentation.ui.components.SecondaryButton
import java.io.File
import java.io.FileOutputStream

/**
 * Экран задания с выбором способа получения фотографии.
 *
 * @param task Текущее задание.
 * @param onBack Колбэк возврата назад.
 * @param onPhotoSelected Колбэк выбора или съёмки фотографии.
 */
@Composable
fun TaskScreen(
    task: Task,
    onBack: () -> Unit,
    onPhotoSelected: (Uri) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionTick by rememberSaveable { mutableStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) permissionTick++
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val context = LocalContext.current
    val hasCamera =
        remember {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        }
    var photoError by rememberSaveable { mutableStateOf<String?>(null) }
    val photoSaveError = stringResource(R.string.task_photo_save_error)

    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicturePreview(),
        ) { bitmap ->
            if (bitmap != null) {
                runCatching {
                    val photoFile =
                        File.createTempFile(
                            "task_photo_",
                            ".jpg",
                            context.cacheDir,
                        )
                    FileOutputStream(photoFile).use { output ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
                    }
                    Uri.fromFile(photoFile)
                }.onSuccess(onPhotoSelected)
                    .onFailure {
                        photoError = it.message ?: photoSaveError
                    }
            }
        }

    var showCameraRationale by rememberSaveable { mutableStateOf(false) }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(null)
            } else {
                showCameraRationale = true
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent(),
        ) { uri ->
            uri?.let(onPhotoSelected)
        }

    val takePhotoLabel =
        stringResource(
            if (hasCamera) R.string.task_take_photo else R.string.task_camera_unavailable,
        )
    val onTakePhoto = {
        val hasPermission =
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 28.dp, vertical = 16.dp),
            ) {
                TaskScreenHeader(onBack = onBack)

                if (isCompactHeight() || isExpandedWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        TaskCard(task = task, modifier = Modifier.weight(1f).fillMaxHeight())
                        TaskActions(
                            takePhotoLabel = takePhotoLabel,
                            hasCamera = hasCamera,
                            onTakePhoto = onTakePhoto,
                            onPickGallery = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.widthIn(max = 300.dp).fillMaxHeight(),
                        )
                    }
                } else {
                    TaskCard(
                        task = task,
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TaskActions(
                        takePhotoLabel = takePhotoLabel,
                        hasCamera = hasCamera,
                        onTakePhoto = onTakePhoto,
                        onPickGallery = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    photoError?.let { message ->
        AlertDialog(
            onDismissRequest = { photoError = null },
            title = { Text(stringResource(R.string.task_failure_title)) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { photoError = null }) {
                    Text(stringResource(R.string.action_understand))
                }
            },
        )
    }

    if (showCameraRationale) {
        AlertDialog(
            onDismissRequest = { showCameraRationale = false },
            title = { Text(stringResource(R.string.task_camera_permission_title)) },
            text = { Text(stringResource(R.string.task_camera_permission_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showCameraRationale = false
                    val intent =
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                    context.startActivity(intent)
                }) { Text(stringResource(R.string.action_to_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showCameraRationale = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun TaskCard(
    task: Task,
    modifier: Modifier,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (task.topic.isNotBlank()) {
                Text(
                    text = stringResource(R.string.task_topic, task.topic),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(R.string.task_difficulty, task.difficulty.localizedName()),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.task_text, task.targetObject),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun TaskActions(
    takePhotoLabel: String,
    hasCamera: Boolean,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
    ) {
        PrimaryButton(
            text = takePhotoLabel,
            enabled = hasCamera,
            onClick = onTakePhoto,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        )

        SecondaryButton(
            text = stringResource(R.string.task_pick_gallery),
            onClick = onPickGallery,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .heightIn(min = 60.dp),
        )
    }
}

/**
 * Общий верхний бар экранов задания и проверки.
 *
 * @param onBack Колбэк возврата назад.
 * @param title Необязательный заголовок экрана.
 */
@Composable
internal fun TaskScreenHeader(
    onBack: () -> Unit,
    title: String? = null,
) {
    val backDescription = stringResource(R.string.cd_back)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onBack,
            modifier =
                Modifier
                    .width(48.dp)
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = backDescription },
        ) {
            Text("‹", modifier = Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.headlineLarge)
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title ?: stringResource(R.string.task_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.width(48.dp))
    }
}

@Composable
private fun TaskDifficulty.localizedName(): String =
    when (this) {
        TaskDifficulty.EASY -> stringResource(R.string.difficulty_low)
        TaskDifficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
        TaskDifficulty.HARD -> stringResource(R.string.difficulty_high)
    }
