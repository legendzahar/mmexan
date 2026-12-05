package com.memories.widget.ui.editor

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.Photo
import com.memories.widget.ui.MorphLoadingIndicator
import com.memories.widget.ui.SkeletonBlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    configId: Long,
    onBack: () -> Unit,
    onCrop: (Long, Long) -> Unit,
    onOpenPhoto: (Long) -> Unit,
    onSaved: (Long) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as MemoriesApp
    val vm: EditorViewModel = viewModel(
        key = "editor-$configId",
        factory = viewModelFactory {
            initializer { EditorViewModel(app, configId) }
        }
    )
    val config = vm.config
    val photos = vm.photos
    val snackbar = remember { SnackbarHostState() }
    var actionPhoto by remember { mutableStateOf<Photo?>(null) }

    val close = {
        vm.discardIfDraft()
        onBack()
    }
    BackHandler(onBack = close)

    val multiPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris -> vm.addPhotos(uris) }
    val singlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { vm.replaceWithSingle(it) } }

    LaunchedEffect(vm.error) {
        vm.error?.let {
            snackbar.showSnackbar(it)
            vm.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (configId == 0L) "Новый виджет" else config.name,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = close) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(onClick = { vm.save { id -> onSaved(id) } }) { Text("Сохранить") }
                }
            )
        }
    ) { padding ->
        if (vm.loading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    shape = RoundedCornerShape(24.dp)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
                MorphLoadingIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(72.dp)
                )
            }
        } else {
            val previewPhoto = if (photos.isEmpty()) null
            else photos[config.currentIndex.mod(photos.size)]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                PreviewStage(
                    config = config,
                    photo = previewPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                EditorPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.08f),
                    config = config,
                    photos = photos,
                    importing = vm.importing,
                    onUpdate = vm::update,
                    onPick = {
                        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        if (config.photoMode == com.memories.widget.domain.PhotoMode.SINGLE) {
                            singlePicker.launch(request)
                        } else {
                            multiPicker.launch(request)
                        }
                    },
                    onPhotoClick = { actionPhoto = it },
                    onDemo = vm::addDemoPhotos
                )
            }
        }
    }

    actionPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { actionPhoto = null },
            title = { Text("Фотография") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        actionPhoto = null
                        onCrop(vm.configId, photo.id)
                    }) { Text("Обрезать под форму") }
                    TextButton(onClick = {
                        actionPhoto = null
                        onOpenPhoto(photo.id)
                    }) { Text("Открыть на весь экран") }
                    TextButton(onClick = {
                        actionPhoto = null
                        vm.movePhoto(photo, -1)
                    }) { Text("Переместить раньше") }
                    TextButton(onClick = {
                        actionPhoto = null
                        vm.movePhoto(photo, 1)
                    }) { Text("Переместить позже") }
                    TextButton(onClick = {
                        actionPhoto = null
                        vm.removePhoto(photo)
                    }) { Text("Удалить из виджета") }
                }
            },
            confirmButton = {
                TextButton(onClick = { actionPhoto = null }) { Text("Закрыть") }
            }
        )
    }
}
