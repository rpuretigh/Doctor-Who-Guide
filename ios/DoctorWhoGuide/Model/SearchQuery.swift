import Foundation

/// The website's search rules:
/// - plain text matches anywhere
/// - commas, `OR` or `|` match any of the terms
/// - `AND` or `&` needs every term
/// - `NOT`, or `-` before a word, excludes
/// - "quotes" match a whole value, such as a full name or title
///
/// Operators must be in capitals. AND binds tighter than OR; NOT applies to the whole search.
struct SearchQuery: Equatable {
    struct Term: Equatable {
        let text: String
        let isExact: Bool
    }

    private(set) var anyOf: [[Term]] = []
    private(set) var excluded: [Term] = []

    var isEmpty: Bool { anyOf.isEmpty && excluded.isEmpty }

    init(_ input: String) {
        var group: [Term] = []
        var words: [String] = []
        var negated = false

        func add(_ term: Term) {
            guard !term.text.isEmpty else { return }
            if negated { excluded.append(term) } else { group.append(term) }
        }
        func endTerm() {
            if !words.isEmpty {
                add(Term(text: Self.normalize(words.joined(separator: " ")), isExact: false))
                words = []
                negated = false
            }
        }
        func endGroup() {
            endTerm()
            negated = false
            if !group.isEmpty { anyOf.append(group) }
            group = []
        }

        for token in Self.tokens(input) {
            switch token {
            case .quoted(let text):
                endTerm()
                add(Term(text: Self.normalize(text), isExact: true))
                negated = false
            case .word("AND"), .word("&"):
                endTerm()
            case .word("OR"), .word("|"), .word(","):
                endGroup()
            case .word("NOT"), .word("-"):
                endTerm()
                negated = true
            case .word(let word):
                words.append(word)
            }
        }
        endGroup()
    }

    func matches(_ values: [String]) -> Bool {
        func found(_ term: Term) -> Bool {
            values.contains { term.isExact ? $0 == term.text : $0.contains(term.text) }
        }
        if excluded.contains(where: found) { return false }
        return anyOf.isEmpty || anyOf.contains { $0.allSatisfy(found) }
    }

    /// Lowercase, without accents, curly quotes or "æ", so "daemons" finds "The Dæmons".
    static func normalize(_ text: String) -> String {
        text.lowercased()
            .replacingOccurrences(of: "æ", with: "ae")
            .replacingOccurrences(of: "’", with: "'")
            .folding(options: .diacriticInsensitive, locale: nil)
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private enum Token { case word(String), quoted(String) }

    private static func tokens(_ input: String) -> [Token] {
        var result: [Token] = []
        var word = ""
        var quote: String?

        func endWord() {
            if !word.isEmpty { result.append(.word(word)) }
            word = ""
        }

        for character in input {
            // iPhone keyboards type curly quotes.
            let isQuote = "\"“”".contains(character)
            if let text = quote {
                if isQuote {
                    result.append(.quoted(text))
                    quote = nil
                } else {
                    quote = text + String(character)
                }
            } else if isQuote {
                endWord()
                quote = ""
            } else if character.isWhitespace {
                endWord()
            } else if ",&|".contains(character) || (character == "-" && word.isEmpty) {
                // A hyphen inside a word, as in "Nathan-Turner", stays part of it.
                endWord()
                result.append(.word(String(character)))
            } else {
                word.append(character)
            }
        }
        endWord()
        // Still typing the closing quote: search the words as plain text for now.
        if let quote {
            result += quote.split(whereSeparator: \.isWhitespace).map { .word(String($0)) }
        }
        return result
    }
}

extension Story {
    /// Every value the search looks at, normalized.
    var searchValues: [String] {
        var values = [number, title, firstBroadcast, runtime]
        values += doctors + companions + characters + villains + tags + actors
        values += directors + writers + scriptEditors + producers + composers
        values += (summary + whyEssential).map(\.withoutMarkup)
        values += episodes.map(\.name)
        values += [lastBroadcast, animated].compactMap { $0 }
        return values.map(SearchQuery.normalize)
    }
}
