package com.kironillo.presentation.ui.map

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.components.ErrorState
import com.kironillo.presentation.viewmodel.MapUiState
import com.kironillo.presentation.viewmodel.MapViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.net.URL

/** Показывает геометки фотографий пользователя и открывает выбранный снимок. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    viewModel: MapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<SubmissionHistoryItem?>(null) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_nav_map)) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val current = state) {
                MapUiState.Loading -> CircularProgressIndicator()
                MapUiState.Error ->
                    ErrorState(
                        message = stringResource(R.string.map_load_error),
                        onRetry = viewModel::loadPhotos,
                    )
                is MapUiState.Ready -> {
                    if (current.photos.isEmpty()) {
                        Text(stringResource(R.string.map_empty), Modifier.padding(24.dp))
                    } else {
                        PhotoMap(current.photos) { selected = it }
                        TextButton(
                            onClick = { selected = current.photos.first() },
                            modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                            Text(stringResource(R.string.map_latest_photo))
                        }
                    }
                }
            }
        }
    }
    selected?.let { PhotoDialog(it, viewModel) { selected = null } }
}

@Composable
private fun PhotoMap(
    photos: List<SubmissionHistoryItem>,
    onSelect: (SubmissionHistoryItem) -> Unit,
) {
    var mapView by remember { mutableStateOf<MapView?>(null) }
    val attribution = stringResource(R.string.map_attribution)
    val markerLabel = stringResource(R.string.cd_submission_photo)
    mapView?.let { map ->
        LifecycleResumeEffect(map) {
            map.onResume()
            onPauseOrDispose { map.onPause() }
        }
    }
    Column(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxSize(),
            factory = { context ->
                Configuration.getInstance().userAgentValue = context.packageName
                MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    photos.forEach { photo ->
                        val point =
                            GeoPoint(
                                requireNotNull(photo.latitude).coerceIn(-85.0511, 85.0511),
                                requireNotNull(photo.longitude),
                            )
                        overlays.add(
                            Marker(this).apply {
                                position = point
                                title = markerLabel
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    onSelect(photo)
                                    true
                                }
                            },
                        )
                    }
                    controller.setZoom(12.0)
                    controller.setCenter((overlays.first() as Marker).position)
                    mapView = this
                }
            },
            onRelease = { it.onDetach() },
        )
        Text(attribution, Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
    }
}

@Composable
private fun PhotoDialog(
    photo: SubmissionHistoryItem,
    viewModel: MapViewModel,
    onDismiss: () -> Unit,
) {
    val preview by produceState<Pair<Boolean, ImageBitmap?>>(true to null, photo.id) {
        val bitmap =
            try {
                withContext(Dispatchers.IO) {
                    val connection =
                        URL(viewModel.getPhotoUrl(photo.storagePath)).openConnection().apply {
                            connectTimeout = 10_000
                            readTimeout = 10_000
                        }
                    connection.getInputStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        value = false to bitmap
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cd_submission_photo)) },
        text = {
            Column {
                val (loading, bitmap) = preview
                when {
                    loading -> CircularProgressIndicator()
                    bitmap != null ->
                        Image(
                            bitmap = bitmap,
                            contentDescription = stringResource(R.string.cd_submission_photo),
                            modifier = Modifier.heightIn(max = 280.dp),
                        )
                    else -> Text(stringResource(R.string.history_photo_unavailable))
                }
                Text(stringResource(R.string.map_sent_at, photo.createdAt.substringBefore('.').replace('T', ' ')))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_back)) }
        },
    )
}
