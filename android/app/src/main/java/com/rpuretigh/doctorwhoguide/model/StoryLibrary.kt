package com.rpuretigh.doctorwhoguide.model

/** All stories, with fast search. Everything is on the device. */
class StoryLibrary(val stories: List<Story>) {
    private val byNumber = stories.associateBy(Story::number)
    private val searchIndex = stories.associate { it.number to it.searchValues() }

    fun story(number: String): Story? = byNumber[number]

    fun search(text: String): List<Story> {
        val query = SearchQuery(text)
        if (query.isEmpty) return stories
        return stories.filter { query.matches(searchIndex.getValue(it.number)) }
    }

    /** Every value used in a category, in the order it first appears. */
    fun values(category: FilterCategory): List<String> = stories.flatMap(category.values).distinct()
}
