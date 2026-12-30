package com.rpuretigh.doctorwhoguide.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.rpuretigh.doctorwhoguide.GuideViewModel
import com.rpuretigh.doctorwhoguide.R
import com.rpuretigh.doctorwhoguide.model.Story
import com.rpuretigh.doctorwhoguide.model.StoryFlag
import com.rpuretigh.doctorwhoguide.model.StoryLibrary

@Composable
fun TabScreen(tab: GuideTab, guide: GuideViewModel, library: StoryLibrary, onOpen: (Story) -> Unit) {
    val searchText = guide.searchText
    val favorites = guide.favorites
    val stories = when (tab) {
        GuideTab.Stories -> library.stories
        GuideTab.Essential -> remember(library) { library.stories.filter(Story::isEssential) }
        GuideTab.Favorites -> remember(library, favorites) { library.stories.filter { it.number in favorites } }
        GuideTab.Search -> remember(library, searchText) { library.search(searchText) }
    }
    StoryList(
        title = if (tab == GuideTab.Stories) "Doctor Who Guide" else tab.label,
        stories = stories,
        library = library,
        favorites = favorites,
        criteria = guide.criteria(tab),
        onCriteriaChange = { guide.setCriteria(tab, it) },
        hiddenFlags = if (tab == GuideTab.Essential) setOf(StoryFlag.Essential) else emptySet(),
        emptyMessage = when {
            tab == GuideTab.Favorites && favorites.isEmpty() -> "Tap the heart on a story to keep it here."
            tab == GuideTab.Search && stories.isEmpty() -> "No results for “$searchText”"
            else -> "No matching stories. Try removing a filter."
        },
        onOpen = onOpen,
        pinned = {
            if (tab == GuideTab.Search) SearchField(searchText, onChange = { guide.searchText = it })
        },
        header = when {
            tab == GuideTab.Essential -> { { EssentialIntro() } }
            tab == GuideTab.Search && searchText.isEmpty() -> { { SearchTips() } }
            else -> null
        },
    )
}

@Composable
private fun SearchField(text: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    TextField(
        value = text,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 10.dp),
        placeholder = { Text("Stories, cast, villains…") },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun SearchTips() {
    InfoCard {
        Text("Search tips", style = MaterialTheme.typography.titleMedium)
        for (tip in listOf(
            "<b>Daleks, Cybermen</b> finds either one",
            "<b>Daleks AND Davros</b> finds both together",
            "<b>Daleks NOT Davros</b> leaves one out",
            "<b>\"Survival\"</b> matches a full name or title",
        )) {
            Text(AnnotatedString.fromHtml(tip), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Same text as the Essential blurb in the website's index.html. */
@Composable
private fun EssentialIntro() {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    InfoCard(Modifier.clickable { isOpen = !isOpen }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("About these picks", Modifier.weight(1f), color = GuideColors.Blue)
            Icon(
                painterResource(R.drawable.ic_chevron),
                contentDescription = if (isOpen) "Hide" else "Show",
                modifier = Modifier.rotate(if (isOpen) 90f else 0f),
            )
        }
        if (isOpen) {
            for (paragraph in listOf(
                "For those of you who want to watch <b>Classic Who</b> without sitting through 600+ episodes, here is a selection of stories from each Doctor that I've personally deemed “essential viewing.”",
                "These stories were chosen because they're either crucial to the lore (such as introducing Doctors, companions, and villains for the first time), have major cultural relevance, or are really well written, entertaining stories that showcase the best of Doctor Who.",
                "Naturally, some of these picks are my opinion, but I tried to choose what would make a good breadth and variety of stories for first-time viewers to experience.",
            )) {
                Text(
                    AnnotatedString.fromHtml(paragraph),
                    color = GuideColors.Secondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    color: Color = GuideColors.Card,
    content: @Composable () -> Unit,
) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = color, contentColor = Color.White) {
        Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}
