import Foundation

enum FilterCategory: String, CaseIterable, Identifiable {
    case doctor = "Doctor", season = "Season", companion = "Companion", villain = "Villain"
    case producer = "Producer", writer = "Writer", director = "Director"
    case scriptEditor = "Script Editor", composer = "Composer"

    var id: Self { self }

    func values(in story: Story) -> [String] {
        switch self {
        case .doctor: story.doctors
        case .season: [story.season]
        case .companion: story.companions
        case .villain: story.villains
        case .producer: story.producers
        case .writer: story.writers
        case .director: story.directors
        case .scriptEditor: story.scriptEditors
        case .composer: story.composers
        }
    }

    func label(for value: String) -> String {
        self == .season ? "Season \(value)" : value
    }
}

enum StoryFlag: String, CaseIterable, Identifiable {
    case essential = "Essential", missing = "Missing episodes", animated = "Animated"

    var id: Self { self }

    func matches(_ story: Story) -> Bool {
        switch self {
        case .essential: story.isEssential
        case .missing: story.missingEpisodes != nil
        case .animated: story.isAnimated
        }
    }
}

enum StorySort: String, CaseIterable, Identifiable {
    case number = "Story number", title = "Title", rating = "Rating (IMDb)", viewers = "Viewers (UK)"

    var id: Self { self }
}

/// The filters and sort order chosen on one screen.
struct StoryCriteria: Equatable {
    var flags: Set<StoryFlag> = []
    var selections: [FilterCategory: Set<String>] = [:]
    var sort: StorySort = .number
    var isReversed = false

    var filterCount: Int { flags.count + selections.values.reduce(0) { $0 + $1.count } }

    mutating func clearFilters() {
        flags = []
        selections = [:]
    }

    mutating func toggle(_ flag: StoryFlag) {
        flags.formSymmetricDifference([flag])
    }

    mutating func toggle(_ value: String, in category: FilterCategory) {
        var values = selections[category] ?? []
        values.formSymmetricDifference([value])
        selections[category] = values.isEmpty ? nil : values
    }

    /// Any chosen value within a category, and every category, must match.
    func matches(_ story: Story) -> Bool {
        flags.allSatisfy { $0.matches(story) } && selections.allSatisfy { category, chosen in
            category.values(in: story).contains(where: chosen.contains)
        }
    }

    /// `stories` must be in story order. Ratings and viewers start with the highest.
    func apply(to stories: [Story]) -> [Story] {
        let matching = stories.filter(matches)
        switch sort {
        case .number:
            return isReversed ? matching.reversed() : matching
        case .title:
            return matching.sorted {
                let order = Self.titleKey($0).localizedStandardCompare(Self.titleKey($1))
                return order == (isReversed ? .orderedDescending : .orderedAscending)
            }
        case .rating:
            return Self.sorted(matching, by: \.rating, lowestFirst: isReversed)
        case .viewers:
            return Self.sorted(matching, by: \.viewers, lowestFirst: isReversed)
        }
    }

    /// Stories with no figure go last in either direction.
    private static func sorted(_ stories: [Story], by value: (Story) -> Double?, lowestFirst: Bool) -> [Story] {
        stories.sorted { a, b in
            guard let x = value(a) else { return false }
            guard let y = value(b) else { return true }
            return lowestFirst ? x < y : x > y
        }
    }

    private static func titleKey(_ story: Story) -> String {
        for article in ["The ", "An ", "A "] where story.title.hasPrefix(article) {
            return String(story.title.dropFirst(article.count))
        }
        return story.title
    }
}
