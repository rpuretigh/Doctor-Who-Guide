package com.rpuretigh.doctorwhoguide.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rpuretigh.doctorwhoguide.GuideViewModel
import com.rpuretigh.doctorwhoguide.R
import com.rpuretigh.doctorwhoguide.model.Story
import com.rpuretigh.doctorwhoguide.model.StoryLibrary

enum class GuideTab(val label: String, @param:DrawableRes val icon: Int) {
    Stories("Stories", R.drawable.ic_stories),
    Essential("Essential", R.drawable.ic_star),
    Favorites("Favorites", R.drawable.ic_heart),
    Search("Search", R.drawable.ic_search),
}

@Composable
fun GuideApp(guide: GuideViewModel) {
    val navigation = rememberNavController()
    // Surface also makes text and icons white by default.
    Surface(Modifier.fillMaxSize()) {
        val library = guide.library ?: return@Surface
        NavHost(navigation, startDestination = "home") {
            composable("home") {
                Home(guide, library, onOpen = {
                    navigation.navigate("story/${it.number}") { launchSingleTop = true }
                })
            }
            composable("story/{number}") { entry ->
                val story = entry.arguments?.getString("number")?.let(library::story)
                if (story != null) {
                    StoryDetail(
                        story = story,
                        isFavorite = story.number in guide.favorites,
                        onToggleFavorite = { guide.toggleFavorite(story) },
                        onBack = { navigation.popBackStack("home", inclusive = false) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Home(guide: GuideViewModel, library: StoryLibrary, onOpen: (Story) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(GuideTab.Stories) }
    val screens = rememberSaveableStateHolder()
    BackHandler(enabled = tab != GuideTab.Stories) { tab = GuideTab.Stories }

    Box(Modifier.fillMaxSize()) {
        // Keeps each tab's scroll position while another tab is open.
        screens.SaveableStateProvider(tab.name) { TabScreen(tab, guide, library, onOpen) }
        TabBar(tab, onSelect = { tab = it }, Modifier.align(Alignment.BottomCenter))
    }
}

/** Three tabs, with the magnifying glass on its own in the corner like the iOS app. */
@Composable
private fun TabBar(selected: GuideTab, onSelect: (GuideTab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.navigationBarsPadding().padding(12.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = GuideColors.Raised, shadowElevation = 8.dp) {
            Row(Modifier.padding(5.dp)) {
                for (tab in GuideTab.entries - GuideTab.Search) {
                    val isSelected = tab == selected
                    Column(
                        Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFF454545) else Color.Transparent)
                            .selectable(isSelected, role = Role.Tab) { onSelect(tab) }
                            .width(86.dp)
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val tint = if (isSelected) GuideColors.Blue else Color.White
                        Icon(painterResource(tab.icon), contentDescription = null, tint = tint)
                        Text(tab.label, color = tint, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        val isSearching = selected == GuideTab.Search
        Surface(shape = CircleShape, color = GuideColors.Raised, shadowElevation = 8.dp) {
            Box(
                Modifier.size(62.dp).selectable(isSearching, role = Role.Tab) { onSelect(GuideTab.Search) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_search),
                    contentDescription = "Search",
                    tint = if (isSearching) GuideColors.Blue else Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
