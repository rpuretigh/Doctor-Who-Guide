package com.rpuretigh.doctorwhoguide.model

import java.text.Normalizer

/**
 * The website's search rules, matching the iOS app:
 * - plain text matches anywhere
 * - commas, `OR` or `|` match any of the terms
 * - `AND` or `&` needs every term
 * - `NOT`, or `-` before a word, excludes
 * - "quotes" match a whole value, such as a full name or title
 *
 * Operators must be in capitals. AND binds tighter than OR; NOT applies to the whole search.
 */
class SearchQuery(input: String) {
    private data class Term(val text: String, val isExact: Boolean) {
        fun isIn(values: List<String>) = values.any { if (isExact) it == text else text in it }
    }

    private val anyOf = mutableListOf<List<Term>>()
    private val excluded = mutableListOf<Term>()

    val isEmpty: Boolean get() = anyOf.isEmpty() && excluded.isEmpty()

    init {
        var group = mutableListOf<Term>()
        val words = mutableListOf<String>()
        var negated = false

        fun add(term: Term) {
            if (term.text.isEmpty()) return
            if (negated) excluded += term else group += term
        }

        fun endTerm() {
            if (words.isEmpty()) return
            add(Term(normalize(words.joinToString(" ")), isExact = false))
            words.clear()
            negated = false
        }

        fun endGroup() {
            endTerm()
            negated = false
            if (group.isNotEmpty()) anyOf += group
            group = mutableListOf()
        }

        for (token in tokens(input)) {
            when {
                token.isQuoted -> {
                    endTerm()
                    add(Term(normalize(token.text), isExact = true))
                    negated = false
                }
                token.text == "AND" || token.text == "&" -> endTerm()
                token.text == "OR" || token.text == "|" || token.text == "," -> endGroup()
                token.text == "NOT" || token.text == "-" -> {
                    endTerm()
                    negated = true
                }
                else -> words += token.text
            }
        }
        endGroup()
    }

    /** [values] must already be normalized. */
    fun matches(values: List<String>): Boolean =
        excluded.none { it.isIn(values) } &&
            (anyOf.isEmpty() || anyOf.any { group -> group.all { it.isIn(values) } })

    private data class Token(val text: String, val isQuoted: Boolean = false)

    companion object {
        private val accents = Regex("\\p{Mn}+")

        /** Lowercase, without accents, curly quotes or "æ", so "daemons" finds "The Dæmons". */
        fun normalize(text: String): String =
            Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
                .replace(accents, "")
                .replace("æ", "ae")
                .replace('’', '\'')
                .trim()

        private fun tokens(input: String): List<Token> {
            val result = mutableListOf<Token>()
            val word = StringBuilder()
            var quote: StringBuilder? = null

            fun endWord() {
                if (word.isNotEmpty()) result += Token(word.toString())
                word.clear()
            }

            for (character in input) {
                val isQuote = character in "\"“”"
                val open = quote
                when {
                    open != null && isQuote -> {
                        result += Token(open.toString(), isQuoted = true)
                        quote = null
                    }
                    open != null -> open.append(character)
                    isQuote -> {
                        endWord()
                        quote = StringBuilder()
                    }
                    character.isWhitespace() -> endWord()
                    // A hyphen inside a word, as in "Nathan-Turner", stays part of it.
                    character in ",&|" || (character == '-' && word.isEmpty()) -> {
                        endWord()
                        result += Token(character.toString())
                    }
                    else -> word.append(character)
                }
            }
            endWord()
            // Still typing the closing quote: search the words as plain text for now.
            quote?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }?.forEach { result += Token(it) }
            return result
        }
    }
}

/** Every value the search looks at, normalized. */
fun Story.searchValues(): List<String> = buildList {
    addAll(listOf(number, title, firstBroadcast, runtime))
    listOf(doctors, companions, characters, villains, tags, actors).forEach(::addAll)
    listOf(directors, writers, scriptEditors, producers, composers).forEach(::addAll)
    (summary + whyEssential).forEach { add(it.replace("<i>", "").replace("</i>", "")) }
    episodes.forEach { add(it.name) }
    addAll(listOfNotNull(lastBroadcast, animated))
}.map(SearchQuery::normalize)
