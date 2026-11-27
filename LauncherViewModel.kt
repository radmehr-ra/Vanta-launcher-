package app.vanta.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.vanta.launcher.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LauncherViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository(app)
    private val store = SettingsStore(app)
    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()
    val settings: StateFlow<LauncherSettings> = store.flow.stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())
    init { refresh() }
    fun refresh() { viewModelScope.launch(Dispatchers.IO) { _apps.value = repo.loadApps() } }
    fun launch(a: AppEntry) = repo.launch(a)
    fun appInfo(a: AppEntry) = repo.appInfo(a.packageName)
    fun update(transform: (LauncherSettings) -> LauncherSettings) { viewModelScope.launch { store.update(transform) } }
    fun reset() { viewModelScope.launch { store.reset() } }
    fun toggleDock(a: AppEntry) = update { s ->
        val set=s.dockComponents.toMutableSet(); if (!set.add(a.key)) set.remove(a.key)
        s.copy(dockComponents=set)
    }
    fun toggleHidden(a: AppEntry) = update { s ->
        val set=s.hiddenPackages.toMutableSet(); if (!set.add(a.packageName)) set.remove(a.packageName)
        s.copy(hiddenPackages=set)
    }
}
