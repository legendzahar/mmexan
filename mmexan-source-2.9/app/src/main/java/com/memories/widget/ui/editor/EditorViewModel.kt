package com.memories.widget.ui.editor

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.Photo
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.widget.WidgetScheduler
import com.memories.widget.widget.WidgetUpdater
import kotlinx.coroutines.launch

class EditorViewModel(
    private val app: MemoriesApp,
    private val initialId: Long
) : ViewModel() {

    private val repository = app.repository

    var config by mutableStateOf(WidgetConfig())
        private set
    var photos by mutableStateOf<List<Photo>>(emptyList())
        private set
    var configId by mutableStateOf(0L)
        private set
    var loading by mutableStateOf(true)
        private set
    var importing by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var saved = false

    init {
        viewModelScope.launch {
            val id = if (initialId == 0L) repository.createDraft() else initialId
            configId = id
            repository.config(id)?.let { config = it }
            loading = false
            repository.observePhotos(id).collect { photos = it }
        }
    }

    fun update(block: (WidgetConfig) -> WidgetConfig) {
        config = block(config)
    }

    fun clearError() {
        error = null
    }

    fun addPhotos(uris: List<Uri>) {
        if (uris.isEmpty() || configId == 0L) return
        viewModelScope.launch {
            importing = true
            try {
                repository.addPhotos(configId, uris)
            } finally {
                importing = false
            }
        }
    }
    fun replaceWithSingle(uri: Uri) {
        if (configId == 0L) return
        viewModelScope.launch {
            importing = true
            try {
                repository.photos(configId).forEach { repository.removePhoto(it) }
                repository.addPhotos(configId, listOf(uri))
                update { it.copy(photoMode = PhotoMode.SINGLE) }
            } finally {
                importing = false
            }
        }
    }

    fun addDemoPhotos() {
        if (configId == 0L) return
        viewModelScope.launch {
            importing = true
            try {
                repository.addDemoPhotos(configId)
            } finally {
                importing = false
            }
        }
    }

    fun removePhoto(photo: Photo) {
        viewModelScope.launch { repository.removePhoto(photo) }
    }

    fun movePhoto(photo: Photo, delta: Int) {
        viewModelScope.launch { repository.movePhoto(configId, photo.id, delta) }
    }

    fun save(onDone: (Long) -> Unit) {
        if (photos.isEmpty()) {
            error = "Добавьте хотя бы одну фотографию"
            return
        }
        viewModelScope.launch {
            var target = config.copy(id = configId, isDraft = false)
            if (target.photoMode == PhotoMode.SINGLE && photos.size > 1) {
                photos.drop(1).forEach { repository.removePhoto(it) }
            }
            val id = repository.save(target)
            if (id != configId) {
                repository.reassignPhotos(configId, id)
            }
            if (repository.photos(id).isEmpty() && photos.isNotEmpty()) {
                repository.attachPhotosByPath(id, photos.map { it.path })
            }
            if (repository.photos(id).isEmpty()) {
                error = "Фотографии не сохранились — добавьте их ещё раз"
                return@launch
            }
            target = target.copy(id = id, appWidgetId = config.appWidgetId)
            config = target
            saved = true
            WidgetScheduler.reschedule(app, target)
            WidgetUpdater.updateConfig(app, id)
            onDone(id)
        }
    }

    fun discardIfDraft() {
        if (saved || configId == 0L) return
        val id = configId
        viewModelScope.launch { repository.discardDraft(id) }
    }
}
