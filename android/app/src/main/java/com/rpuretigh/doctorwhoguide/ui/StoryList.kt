package com.rpuretigh.doctorwhoguide.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rpuretigh.doctorwhoguide.R
import com.rpuretigh.doctorwhoguide.model.FilterCategory
import com.rpuretigh.doctorwhoguide.model.Story
import com.rpuretigh.doctorwhoguide.model.StoryCriteria
import com.rpuretigh.doctorwhoguide.model.StoryFlag
import com.rpuretigh.doctorwhoguide.model.StoryLibrary
import com.rpuretigh.doctorwhoguide.model.StorySort

/** A scrolling list of stories with sort and filter buttons. Shows several columns on tablets. */
@Composable
fun StoryList(
    title: String,
    stories: List<Story>,
    library: StoryLibrary,
    favorites: Set<String>,
    criteria: StoryCriteria,
    onCriteriaChange: (StoryCriteria) -> Unit,
    hiddenFlags: Set<StoryFlag>,
    emptyMessage: String,
    onOpen: (Story) -> Unit,
    pinned: @Composable () -> Unit,
    header: (@Composable () -> Unit)?,
) {
    var showsFilters by rememberSaveable { mutableStateOf(false) }
    val results = remember(stories, criteria) { criteria.applyTo(stories) }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            SortButton(criteria, onCriteriaChange)
            IconButton(onClick = { showsFilters = true }) {
                Icon(
                    painterResource(R.drawable.ic_tune),
                    contentDescription = "Filter, ${criteria.filterCount} active",
                    tint = if (criteria.filterCount > 0) GuideColors.Yellow else GuideColors.Blue,
                )
            }
        }
        pinned()
        if (criteria.filterCount > 0) ActiveFilters(criteria, onCriteriaChange)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            modifier = Modifier.fillMaxSize(),
            // Leaves room to scroll the last story above the tab bar.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 130.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (header != null) item(span = { GridItemSpan(maxLineSpan) }) { header() }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (results.size == 1) "1 story" else "${results.size} stories",
                    color = GuideColors.Secondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (results.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        emptyMessage,
                        Modifier.padding(vertical = 60.dp),
                        color = GuideColors.Secondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            items(results, key = Story::number) { story ->
                StoryRow(story, isFavorite = story.number in favorites, onClick = { onOpen(story) })
            }
        }
    }
    if (showsFilters) {
        FilterSheet(library, criteria, onCriteriaChange, hiddenFlags, results.size) { showsFilters = false }
    }
}

@Composable
private fun SortButton(criteria: StoryCriteria, onChange: (StoryCriteria) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { isOpen = true }) {
            Icon(painterResource(R.drawable.ic_sort), contentDescription = "Sort", tint = GuideColors.Blue)
        }
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }) {
            for (sort in StorySort.entries) {
                CheckableMenuItem(sort.label, isChecked = criteria.sort == sort) {
                    isOpen = false
                    onChange(criteria.copy(sort = sort))
                }
            }
            HorizontalDivider()
            CheckableMenuItem("Reverse order", isChecked = criteria.isReversed) {
                isOpen = false
                onChange(criteria.copy(isReversed = !criteria.isReversed))
            }
        }
    }
}

@Composable
private fun CheckableMenuItem(label: String, isChecked: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        onClick = onClick,
        leadingIcon = {
            if (isChecked) Icon(painterResource(R.drawable.ic_check), contentDescription = "Selected")
        },
    )
}

@Composable
private fun ActiveFilters(criteria: StoryCriteria, onChange: (StoryCriteria) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (flag in StoryFlag.entries.filter { it in criteria.flags }) {
            FilterChip(flag.label) { onChange(criteria.toggle(flag)) }
        }
        for (category in FilterCategory.entries) {
            for (value in criteria.selections[category].orEmpty()) {
                FilterChip(category.labelFor(value)) { onChange(criteria.toggle(value, category)) }
            }
        }
        TextButton(onClick = { onChange(criteria.withoutFilters()) }) { Text("Clear all") }
    }
}

@Composable
private fun FilterChip(label: String, onRemove: () -> Unit) {
    InputChip(
        selected = true,
        onClick = onRemove,
        label = { Text(label) },
        trailingIcon = {
            Icon(painterResource(R.drawable.ic_close), contentDescription = "Remove filter", Modifier.size(16.dp))
        },
    )
}

@Composable
private fun StoryRow(story: Story, isFavorite: Boolean, onClick: () -> Unit) {
    Surface(onClick, shape = RoundedCornerShape(14.dp), color = GuideColors.Card) {
        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Poster(story, isThumbnail = true, Modifier.width(84.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(story.number, color = GuideColors.Secondary, style = MaterialTheme.typography.bodySmall)
                    if (story.isEssential) Badge(R.drawable.ic_star, "Essential", GuideColors.Yellow)
                    if (isFavorite) Badge(R.drawable.ic_heart, "Favorite", GuideColors.Red)
                }
                Text(
                    story.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (story.doctors.isNotEmpty()) {
                    Text(
                        story.doctors.joinToString(),
                        color = GuideColors.Blue,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    listOfNotNull(
                        "Season ${story.season}",
                        story.firstBroadcast.take(4),
                        story.rating?.let { "★ %.1f".format(it) },
                    ).joinToString(" · "),
                    color = GuideColors.Secondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun Badge(icon: Int, label: String, color: Color) {
    Icon(painterResource(icon), contentDescription = label, Modifier.size(14.dp), tint = color)
}
