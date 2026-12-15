package com.monolith.launcher.ui.drawer

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monolith.launcher.MonolithApplication
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.DrawerSortOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
sealed interface DrawerItem {
    val key: String

    @Immutable
    data class SectionHeader(val letter: Char) : DrawerItem {
        override val key: String = "header_$letter"
    }

    @Immutable
    data class AppEntry(val app: AppInfo) : DrawerItem {
        override val key: String = app.id
    }
}

@Immutable
data class DrawerUiState(
    val items: List<DrawerItem> = emptyList(),
    val availableLetters: List<Char> = emptyList(),
    val letterIndexMap: Map<Char, Int> = emptyMap(),
    val singleMatch: AppInfo? = null,
    val totalVisibleCount: Int = 0
)

class AppDrawerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MonolithApplication
    private val appRepo = app.appRepository
    private val settingsRepo = app.settingsRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val drawerState: StateFlow<DrawerUiState> = combine(
        appRepo.apps,
        settingsRepo.settings,
        _searchQuery
    ) { allApps, settings, rawQuery ->
        val query = rawQuery.trim()
        val visible = allApps.filter { it.id !in settings.hiddenAppIds }
        val filtered = if (query.isEmpty()) {
            visible
        } else {
            visible.filter { it.label.contains(query, ignoreCase = true) }
        }

        val sorted = when (settings.drawerSortOrder) {
            DrawerSortOrder.A_TO_Z -> filtered.sortedWith(
                compareBy<AppInfo> { it.sortLetter == '#' }.thenBy { it.uppercaseLabel }
            )
            DrawerSortOrder.Z_TO_A -> filtered.sortedWith(
                compareBy<AppInfo> { it.sortLetter == '#' }.thenByDescending { it.uppercaseLabel }
            )
        }

        val items = ArrayList<DrawerItem>(sorted.size + 27)
        val letterMap = LinkedHashMap<Char, Int>()
        var currentLetter: Char? = null

        for (entry in sorted) {
            val letter = entry.sortLetter
            if (letter != currentLetter) {
                currentLetter = letter
                letterMap[letter] = items.size
                items.add(DrawerItem.SectionHeader(letter))
            }
            items.add(DrawerItem.AppEntry(entry))
        }

        DrawerUiState(
            items = items,
            availableLetters = letterMap.keys.toList(),
            letterIndexMap = letterMap,
            singleMatch = if (query.isNotEmpty() && sorted.size == 1) sorted.first() else null,
            totalVisibleCount = sorted.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DrawerUiState()
    )

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun hideApp(appId: String) {
        viewModelScope.launch {
            settingsRepo.hideApp(appId)
        }
    }
}
