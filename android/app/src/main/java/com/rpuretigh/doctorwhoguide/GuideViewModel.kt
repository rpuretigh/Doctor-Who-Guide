package com.rpuretigh.doctorwhoguide

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rpuretigh.doctorwhoguide.model.Story
import com.rpuretigh.doctorwhoguide.model.StoryCriteria
import com.rpuretigh.doctorwhoguide.model.StoryLibrary
import com.rpuretigh.doctorwhoguide.model.parseStories
import com.rpuretigh.doctorwhoguide.model.toggled
import com.rpuretigh.doctorwhoguide.ui.GuideTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GuideViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("guide", Context.MODE_PRIVATE)

    /** Null for the moment it takes to read the stories at launch. */
    var library by mutableStateOf<StoryLibrary?>(null)
        private set

    var favorites by mutableStateOf(emptySet<String>())
        private set

    var searchText by mutableStateOf("")

    private val criteria = mutableStateMapOf<GuideTab, StoryCriteria>()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val json = application.assets.open("stories.json").bufferedReader().use { it.readText() }
                StoryLibrary(parseStories(json))
            }
            // On first launch, start from the favorites already marked in the site's data.
            favorites = preferences.getStringSet(FAVORITES, null)?.toSet()
                ?: loaded.stories.filter(Story::isSuggestedFavorite).map(Story::number).toSet()
            library = loaded
        }
    }

    fun criteria(tab: GuideTab): StoryCriteria = criteria[tab] ?: StoryCriteria()

    fun setCriteria(tab: GuideTab, value: StoryCriteria) {
        criteria[tab] = value
    }

    fun toggleFavorite(story: Story) {
        favorites = favorites.toggled(story.number)
        preferences.edit { putStringSet(FAVORITES, favorites) }
    }

    private companion object {
        const val FAVORITES = "favorites"
    }
}
