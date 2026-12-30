import Foundation
import Observation

/// All stories, plus the user's favorites. Everything is on the device.
@MainActor @Observable
final class StoryLibrary {
    let stories: [Story]
    private(set) var favorites: Set<String>

    @ObservationIgnored private let searchIndex: [String: [String]]
    @ObservationIgnored private let defaults: UserDefaults
    private static let favoritesKey = "favorites"

    init(stories: [Story], defaults: UserDefaults = .standard) {
        self.stories = stories
        self.defaults = defaults
        searchIndex = Dictionary(uniqueKeysWithValues: stories.map { ($0.number, $0.searchValues) })
        // On first launch, start from the favorites already marked in the site's data.
        favorites = defaults.stringArray(forKey: Self.favoritesKey).map(Set.init)
            ?? Set(stories.filter(\.isSuggestedFavorite).map(\.number))
    }

    /// The JSON is part of the app, so failing to read it is a build mistake.
    static func bundled() -> StoryLibrary {
        guard let url = Bundle.main.url(forResource: "stories", withExtension: "json") else {
            fatalError("stories.json is missing from the app")
        }
        do {
            return StoryLibrary(stories: try load(from: url))
        } catch {
            fatalError("stories.json could not be read: \(error)")
        }
    }

    nonisolated static func load(from url: URL) throws -> [Story] {
        try JSONDecoder().decode([Story].self, from: Data(contentsOf: url))
    }

    func search(_ text: String) -> [Story] {
        let query = SearchQuery(text)
        guard !query.isEmpty else { return stories }
        return stories.filter { query.matches(searchIndex[$0.number] ?? []) }
    }

    /// Every value used in a category, in the order it first appears.
    func values(for category: FilterCategory) -> [String] {
        var seen = Set<String>()
        return stories.flatMap(category.values).filter { seen.insert($0).inserted }
    }

    func isFavorite(_ story: Story) -> Bool { favorites.contains(story.number) }

    func toggleFavorite(_ story: Story) {
        favorites.formSymmetricDifference([story.number])
        defaults.set(favorites.sorted(), forKey: Self.favoritesKey)
    }
}
