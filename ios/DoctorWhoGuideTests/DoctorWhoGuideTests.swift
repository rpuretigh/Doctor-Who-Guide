import Foundation
import Testing
@testable import DoctorWhoGuide

@MainActor
struct DoctorWhoGuideTests {
    let library: StoryLibrary

    init() throws {
        let url = try #require(Bundle.main.url(forResource: "stories", withExtension: "json"))
        let defaults = try #require(UserDefaults(suiteName: "tests-\(UUID().uuidString)"))
        library = StoryLibrary(stories: try StoryLibrary.load(from: url), defaults: defaults)
    }

    private func titles(_ search: String) -> Set<String> { Set(library.search(search).map(\.title)) }

    @Test func everyStoryHasAPosterInTheApp() {
        #expect(library.stories.count == 159)
        for story in library.stories {
            #expect(FileManager.default.fileExists(atPath: Poster.url(for: story).path), "\(story.title)")
        }
    }

    @Test func searchOperators() {
        let daleks = titles("dalek"), cybermen = titles("cybermen")
        #expect(titles("dalek, cybermen") == daleks.union(cybermen))
        #expect(titles("dalek OR cybermen") == daleks.union(cybermen))
        #expect(titles("dalek AND cybermen") == daleks.intersection(cybermen))
        #expect(titles("dalek NOT cybermen") == daleks.subtracting(cybermen))
        #expect(titles("\"survival\"") == ["Survival"])
        #expect(titles("“Survival”") == ["Survival"])
        #expect(titles("daemons").contains("The Dæmons"))
        #expect(titles("Nathan-Turner").count > 40)
    }

    @Test func filtersCombine() {
        var criteria = StoryCriteria()
        criteria.toggle("First Doctor", in: .doctor)
        criteria.toggle("Second Doctor", in: .doctor)
        criteria.toggle(.missing)
        let result = criteria.apply(to: library.stories)
        // "Mission to the Unknown" is missing too, but features no Doctor.
        #expect(result.count == 25)
        criteria.clearFilters()
        #expect(criteria.apply(to: library.stories).count == 159)
    }

    @Test func broadcastDatesDoNotShift() throws {
        let story = try #require(library.stories.first)
        #expect(BroadcastDate.text(story.firstBroadcast).contains("23"))
    }

    @Test func favoritesToggle() throws {
        let story = try #require(library.stories.first)
        let before = library.isFavorite(story)
        library.toggleFavorite(story)
        #expect(library.isFavorite(story) != before)
    }
}
