package com.rpuretigh.doctorwhoguide.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** One Doctor Who story, read from the website's `json/stories.json`. */
data class Story(
    val number: String,
    val title: String,
    val season: String,
    val doctors: List<String>,
    val companions: List<String>,
    val characters: List<String>,
    val villains: List<String>,
    val tags: List<String>,
    val actors: List<String>,
    val directors: List<String>,
    val writers: List<String>,
    val scriptEditors: List<String>,
    val producers: List<String>,
    val composers: List<String>,
    val firstBroadcast: String,
    val lastBroadcast: String?,
    val episodeCount: String,
    val missingEpisodes: String?,
    val animated: String?,
    val runtime: String,
    val rating: Double?,
    val viewers: Double?,
    val summary: List<String>,
    val isEssential: Boolean,
    val whyEssential: List<String>,
    val isSuggestedFavorite: Boolean,
    val poster: String,
    val episodes: List<Episode>,
) {
    enum class Survival(val label: String) {
        Complete("Complete"),
        Partial("Partially missing"),
        Missing("Completely missing"),
    }

    val survival: Survival
        get() = when (missingEpisodes) {
            null -> Survival.Complete
            episodeCount -> Survival.Missing
            else -> Survival.Partial
        }

    /** "4", or "2 of 4 survive" when some episodes are missing. */
    val episodeSummary: String
        get() {
            val missing = missingEpisodes?.toIntOrNull() ?: return episodeCount
            val total = episodeCount.toIntOrNull() ?: return episodeCount
            return "${total - missing} of $total survive"
        }

    val isAnimated: Boolean get() = animated != null && animated != "Not Animated"

    val airedText: String
        get() {
            val first = broadcastDateText(firstBroadcast)
            if (lastBroadcast == null || lastBroadcast == firstBroadcast) return first
            return "$first – ${broadcastDateText(lastBroadcast)}"
        }

    /** Episode names start with the story title, which the story page already shows. */
    fun shortName(episode: Episode): String = episode.name.removePrefix("$title: ")
}

data class Episode(
    val name: String,
    val runtime: String,
    val date: String,
    val code: String?,
    val status: String?,
)

fun broadcastDateText(iso: String): String =
    LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun parseStories(json: String): List<Story> =
    Json.parseToJsonElement(json).jsonArray.map { story(it.jsonObject) }

private fun story(json: JsonObject) = Story(
    number = json.text("Number"),
    title = json.text("Title"),
    season = json.text("Season"),
    doctors = json.list("Doctor"),
    companions = json.list("Companion"),
    characters = json.list("Characters"),
    villains = json.list("Villain"),
    tags = json.list("AdditionalTags"),
    actors = json.list("Actors"),
    directors = json.list("Director"),
    writers = json.list("Writer"),
    scriptEditors = json.list("ScriptEditor"),
    producers = json.list("Producer"),
    composers = json.list("Composer"),
    firstBroadcast = json.text("FirstBroadcast"),
    lastBroadcast = json.textOrNull("LastBroadcast"),
    episodeCount = json.text("Episodes"),
    missingEpisodes = json.textOrNull("MissingEpisodes"),
    animated = json.textOrNull("Animated"),
    runtime = json.text("TotalRuntime"),
    rating = json["IMDBRating"]?.jsonPrimitive?.doubleOrNull,
    viewers = json["TotalViewers"]?.jsonPrimitive?.doubleOrNull,
    summary = json.list("Summary").map(String::trim),
    isEssential = json.getValue("Essential").jsonPrimitive.boolean,
    whyEssential = json.list("WhyEssential").map(String::trim),
    isSuggestedFavorite = json["Favorite"]?.jsonPrimitive?.boolean ?: false,
    poster = json.text("Poster"),
    episodes = json.getValue("EpisodeInfo").jsonArray.map { episode(it.jsonObject) },
)

private fun episode(json: JsonObject) = Episode(
    name = json.text("EpisodeName"),
    runtime = json.text("EpisodeRuntime"),
    date = json.text("EpisodeDate"),
    code = json.textOrNull("EpisodeSeason"),
    status = json.textOrNull("EpisodeStatus"),
)

private fun JsonObject.text(key: String): String = getValue(key).jsonPrimitive.content

private fun JsonObject.textOrNull(key: String): String? = get(key)?.jsonPrimitive?.contentOrNull

/** The scraper writes a bare string for a single value and an array for several. */
private fun JsonObject.list(key: String): List<String> = when (val value = get(key)) {
    null, JsonNull -> emptyList()
    is JsonPrimitive -> listOf(value.content)
    is JsonArray -> value.map { it.jsonPrimitive.content }
    is JsonObject -> error("$key should be text or a list")
}.filter { it.isNotEmpty() }
