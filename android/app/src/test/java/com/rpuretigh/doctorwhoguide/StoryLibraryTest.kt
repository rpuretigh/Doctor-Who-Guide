package com.rpuretigh.doctorwhoguide

import com.rpuretigh.doctorwhoguide.model.FilterCategory
import com.rpuretigh.doctorwhoguide.model.StoryCriteria
import com.rpuretigh.doctorwhoguide.model.StoryFlag
import com.rpuretigh.doctorwhoguide.model.StoryLibrary
import com.rpuretigh.doctorwhoguide.model.StorySort
import com.rpuretigh.doctorwhoguide.model.broadcastDateText
import com.rpuretigh.doctorwhoguide.model.parseStories
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Runs against the website's real data. The working folder is `android/app`. */
class StoryLibraryTest {
    private val site = File("../..")
    private val library = StoryLibrary(parseStories(File(site, "json/stories.json").readText()))

    private fun titles(search: String) = library.search(search).map { it.title }.toSet()

    @Test
    fun everyStoryHasAPosterAndReadableDates() {
        assertEquals(159, library.stories.size)
        for (story in library.stories) {
            assertTrue(story.title, File(site, story.poster).isFile)
            assertTrue(story.airedText.isNotEmpty())
            story.episodes.forEach { broadcastDateText(it.date) }
        }
    }

    @Test
    fun searchOperators() {
        val daleks = titles("dalek")
        val cybermen = titles("cybermen")
        assertEquals(20, daleks.size)
        assertEquals(11, cybermen.size)
        assertEquals(daleks + cybermen, titles("dalek, cybermen"))
        assertEquals(daleks + cybermen, titles("dalek OR cybermen"))
        assertEquals(daleks intersect cybermen, titles("dalek AND cybermen"))
        assertEquals(daleks - cybermen, titles("dalek NOT cybermen"))
        assertEquals(daleks - cybermen, titles("dalek -cybermen"))
        assertEquals(setOf("Survival"), titles("\"survival\""))
        assertEquals(setOf("Survival"), titles("“Survival”"))
        assertTrue("The Dæmons" in titles("daemons"))
        assertTrue(titles("Nathan-Turner").size > 40)
        assertEquals(159, library.search("  ").size)
    }

    @Test
    fun filtersCombine() {
        val criteria = StoryCriteria()
            .toggle("First Doctor", FilterCategory.Doctor)
            .toggle("Second Doctor", FilterCategory.Doctor)
            .toggle(StoryFlag.Missing)
        // "Mission to the Unknown" is missing too, but features no Doctor.
        assertEquals(25, criteria.applyTo(library.stories).size)
        assertEquals(159, criteria.withoutFilters().applyTo(library.stories).size)
    }

    @Test
    fun sorting() {
        fun sorted(sort: StorySort, reversed: Boolean = false) =
            StoryCriteria(sort = sort, isReversed = reversed).applyTo(library.stories).map { it.title }
        assertEquals("The Abominable Snowmen", sorted(StorySort.Title).first())
        assertEquals("Genesis of the Daleks", sorted(StorySort.Rating).first())
        assertEquals("The Twin Dilemma", sorted(StorySort.Rating, reversed = true).first())
        // "Shada" has no viewing figures, so it is last either way.
        assertEquals("Shada", sorted(StorySort.Viewers).last())
        assertEquals("Shada", sorted(StorySort.Viewers, reversed = true).last())
    }
}
