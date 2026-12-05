package com.memories.widget.ui.home

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memories.widget.MemoriesApp
import com.memories.widget.widget.WidgetPinner
import com.memories.widget.widget.WidgetScheduler
import com.memories.widget.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MemoriesApp
    private val repository = app.repository

    private val _loaded = MutableStateFlow(false)
    val loaded = _loaded.asStateFlow()

    val widgets = repository.observeSummaries()
        .onEach { _loaded.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun duplicate(id: Long) {
        viewModelScope.launch {
            val newId = repository.duplicate(id)
            if (newId > 0) {
                repository.config(newId)?.let { WidgetScheduler.reschedule(app, it) }
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            WidgetScheduler.cancel(app, id)
            repository.delete(id)
            WidgetUpdater.updateAll(app)
        }
    }

    fun pin(activity: Activity, id: Long, onUnsupported: () -> Unit) {
        if (!WidgetPinner.requestPin(activity, id)) onUnsupported()
    }

    fun openFirstPhoto(id: Long, onResult: (Long) -> Unit) {
        viewModelScope.launch {
            val photo = repository.photos(id).firstOrNull()
            if (photo != null) onResult(photo.id)
        }
    }
}
