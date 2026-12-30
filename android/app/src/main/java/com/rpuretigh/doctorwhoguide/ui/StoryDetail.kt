package com.rpuretigh.doctorwhoguide.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rpuretigh.doctorwhoguide.R
import com.rpuretigh.doctorwhoguide.model.Story
import com.rpuretigh.doctorwhoguide.model.broadcastDateText

private enum class Section(val label: String) {
    Summary("Summary"),
    People("Cast & Crew"),
    Episodes("Episodes"),
}

@Composable
fun StoryDetail(story: Story, isFavorite: Boolean, onToggleFavorite: () -> Unit, onBack: () -> Unit) {
    var section by rememberSaveable { mutableStateOf(Section.Summary) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack) { Icon(painterResource(R.drawable.ic_back), contentDescription = "Back") }
            Text(
                story.title,
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onToggleFavorite) {
                Icon(
                    painterResource(if (isFavorite) R.drawable.ic_heart else R.drawable.ic_heart_outline),
                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                    tint = if (isFavorite) GuideColors.Red else GuideColors.Blue,
                )
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 700.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Poster(story, isThumbnail = false, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 280.dp))
                Heading(story)
                Facts(story)
                if (story.isEssential && story.whyEssential.isNotEmpty()) EssentialCard(story)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Section.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = section == item,
                            onClick = { section = item },
                            shape = SegmentedButtonDefaults.itemShape(index, Section.entries.size),
                            icon = {},
                            label = { Text(item.label, maxLines = 1) },
                        )
                    }
                }
                when (section) {
                    Section.Summary -> Paragraphs(story.summary)
                    Section.People -> People(story)
                    Section.Episodes -> Episodes(story)
                }
            }
        }
    }
}

@Composable
private fun Heading(story: Story) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Story ${story.number} · Season ${story.season}",
            color = GuideColors.Secondary,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            story.title,
            Modifier.semantics { heading() },
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge,
        )
        if (story.doctors.isNotEmpty()) Text(story.doctors.joinToString(), color = GuideColors.Blue)
    }
}

@Composable
private fun Facts(story: Story) {
    InfoCard {
        Fact("Aired", story.airedText)
        Fact("Episodes", story.episodeSummary)
        Fact("Runtime", story.runtime)
        story.rating?.let { Fact("IMDb rating", "%.1f".format(it)) }
        if (story.companions.isNotEmpty()) Fact("Companions", story.companions.joinToString())
        if (story.villains.isNotEmpty()) Fact("Villains", story.villains.joinToString())
        // Later stories all survive, so the status only matters for the first two Doctors.
        if (story.missingEpisodes != null || (story.number.toIntOrNull() ?: Int.MAX_VALUE) < 51) {
            Fact(
                "Status",
                story.survival.label,
                when (story.survival) {
                    Story.Survival.Complete -> GuideColors.Green
                    Story.Survival.Partial -> GuideColors.PaleYellow
                    Story.Survival.Missing -> GuideColors.Red
                },
            )
        }
        story.animated?.let { Fact("Animation", it) }
    }
}

@Composable
private fun Fact(label: String, value: String, color: Color = Color.White) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(label, color = GuideColors.Secondary, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            Modifier.weight(1f),
            color = color,
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun EssentialCard(story: Story) {
    InfoCard(color = Color(0xFF322C13)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_star), contentDescription = null, Modifier.size(20.dp), GuideColors.Yellow)
            Text("Why it's essential", color = GuideColors.Yellow, style = MaterialTheme.typography.titleMedium)
        }
        Paragraphs(story.whyEssential)
    }
}

@Composable
private fun Paragraphs(texts: List<String>) {
    SelectionContainer {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // The JSON marks story titles with <i> tags.
            for (text in texts) Text(AnnotatedString.fromHtml(text))
        }
    }
}

@Composable
private fun People(story: Story) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for ((role, names) in listOf(
            "Director" to story.directors,
            "Writer" to story.writers,
            "Script Editor" to story.scriptEditors,
            "Producer" to story.producers,
            "Composer" to story.composers,
            "Cast" to story.actors,
        )) {
            if (names.isEmpty()) continue
            Column {
                Text(role, fontFamily = FontFamily.Serif, style = MaterialTheme.typography.titleMedium)
                for (name in names) Text(name, color = GuideColors.Secondary)
            }
        }
    }
}

@Composable
private fun Episodes(story: Story) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        for (episode in story.episodes) {
            Column {
                Text(story.shortName(episode), style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(episode.code, broadcastDateText(episode.date), episode.runtime).joinToString(" · "),
                    color = GuideColors.Secondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                episode.status?.let {
                    Text(it, color = GuideColors.Red, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
