package com.rpuretigh.doctorwhoguide.model

enum class FilterCategory(val label: String, val values: (Story) -> List<String>) {
    Doctor("Doctor", Story::doctors),
    Season("Season", { listOf(it.season) }),
    Companion("Companion", Story::companions),
    Villain("Villain", Story::villains),
    Producer("Producer", Story::producers),
    Writer("Writer", Story::writers),
    Director("Director", Story::directors),
    ScriptEditor("Script Editor", Story::scriptEditors),
    Composer("Composer", Story::composers);

    fun labelFor(value: String): String = if (this == Season) "Season $value" else value
}

enum class StoryFlag(val label: String, val matches: (Story) -> Boolean) {
    Essential("Essential", Story::isEssential),
    Missing("Missing episodes", { it.missingEpisodes != null }),
    Animated("Animated", Story::isAnimated),
}

enum class StorySort(val label: String) {
    Number("Story number"),
    Title("Title"),
    Rating("Rating (IMDb)"),
    Viewers("Viewers (UK)"),
}

/** The filters and sort order chosen on one screen. */
data class StoryCriteria(
    val flags: Set<StoryFlag> = emptySet(),
    val selections: Map<FilterCategory, Set<String>> = emptyMap(),
    val sort: StorySort = StorySort.Number,
    val isReversed: Boolean = false,
) {
    val filterCount: Int get() = flags.size + selections.values.sumOf { it.size }

    fun withoutFilters() = copy(flags = emptySet(), selections = emptyMap())

    fun toggle(flag: StoryFlag) = copy(flags = flags.toggled(flag))

    fun toggle(value: String, category: FilterCategory): StoryCriteria {
        val chosen = selections[category].orEmpty().toggled(value)
        return copy(
            selections = if (chosen.isEmpty()) selections - category else selections + (category to chosen)
        )
    }

    /** Any chosen value within a category, and every category, must match. */
    fun matches(story: Story): Boolean =
        flags.all { it.matches(story) } &&
            selections.all { (category, chosen) -> category.values(story).any { it in chosen } }

    /** [stories] must be in story order. Ratings and viewers start with the highest. */
    fun applyTo(stories: List<Story>): List<Story> {
        val matching = stories.filter(::matches)
        return when (sort) {
            StorySort.Number -> if (isReversed) matching.reversed() else matching
            StorySort.Title ->
                if (isReversed) matching.sortedByDescending(::titleKey) else matching.sortedBy(::titleKey)
            StorySort.Rating -> matching.sortedByFigure(Story::rating)
            StorySort.Viewers -> matching.sortedByFigure(Story::viewers)
        }
    }

    /** Stories with no figure go last in either direction. */
    private fun List<Story>.sortedByFigure(figure: (Story) -> Double?): List<Story> {
        val order = if (isReversed) naturalOrder<Double>() else reverseOrder()
        return sortedWith(compareBy(nullsLast(order), figure))
    }

    private fun titleKey(story: Story): String =
        SearchQuery.normalize(story.title.replace(leadingArticle, ""))
}

private val leadingArticle = Regex("^(The|An|A) ")

fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
