import Foundation

/// One Doctor Who story, decoded from the website's `json/stories.json`.
struct Story: Decodable, Identifiable, Hashable, Sendable {
    let number: String
    let title: String
    let season: String
    let doctors: [String]
    let companions: [String]
    let characters: [String]
    let villains: [String]
    let tags: [String]
    let actors: [String]
    let directors: [String]
    let writers: [String]
    let scriptEditors: [String]
    let producers: [String]
    let composers: [String]
    let firstBroadcast: String
    let lastBroadcast: String?
    let episodeCount: String
    let missingEpisodes: String?
    let animated: String?
    let runtime: String
    let rating: Double?
    let viewers: Double?
    let summary: [String]
    let isEssential: Bool
    let whyEssential: [String]
    let isSuggestedFavorite: Bool
    let poster: String
    let episodes: [Episode]

    var id: String { number }

    private enum CodingKeys: String, CodingKey {
        case number = "Number", title = "Title", season = "Season"
        case doctors = "Doctor", companions = "Companion", characters = "Characters"
        case villains = "Villain", tags = "AdditionalTags", actors = "Actors"
        case directors = "Director", writers = "Writer", scriptEditors = "ScriptEditor"
        case producers = "Producer", composers = "Composer"
        case firstBroadcast = "FirstBroadcast", lastBroadcast = "LastBroadcast"
        case episodeCount = "Episodes", missingEpisodes = "MissingEpisodes", animated = "Animated"
        case runtime = "TotalRuntime", rating = "IMDBRating", viewers = "TotalViewers"
        case summary = "Summary", isEssential = "Essential", whyEssential = "WhyEssential"
        case isSuggestedFavorite = "Favorite", poster = "Poster", episodes = "EpisodeInfo"
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)

        // The scraper writes a bare string for a single value and an array for several.
        func list(_ key: CodingKeys) throws -> [String] {
            guard c.contains(key), try !c.decodeNil(forKey: key) else { return [] }
            if let one = try? c.decode(String.self, forKey: key) { return one.isEmpty ? [] : [one] }
            return try c.decode([String].self, forKey: key).filter { !$0.isEmpty }
        }

        number = try c.decode(String.self, forKey: .number)
        title = try c.decode(String.self, forKey: .title)
        season = try c.decode(String.self, forKey: .season)
        doctors = try list(.doctors)
        companions = try list(.companions)
        characters = try list(.characters)
        villains = try list(.villains)
        tags = try list(.tags)
        actors = try list(.actors)
        directors = try list(.directors)
        writers = try list(.writers)
        scriptEditors = try list(.scriptEditors)
        producers = try list(.producers)
        composers = try list(.composers)
        firstBroadcast = try c.decode(String.self, forKey: .firstBroadcast)
        lastBroadcast = try c.decodeIfPresent(String.self, forKey: .lastBroadcast)
        episodeCount = try c.decode(String.self, forKey: .episodeCount)
        missingEpisodes = try c.decodeIfPresent(String.self, forKey: .missingEpisodes)
        animated = try c.decodeIfPresent(String.self, forKey: .animated)
        runtime = try c.decode(String.self, forKey: .runtime)
        rating = try c.decodeIfPresent(Double.self, forKey: .rating)
        viewers = try c.decodeIfPresent(Double.self, forKey: .viewers)
        summary = try list(.summary).map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
        isEssential = try c.decode(Bool.self, forKey: .isEssential)
        whyEssential = try list(.whyEssential).map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
        isSuggestedFavorite = try c.decodeIfPresent(Bool.self, forKey: .isSuggestedFavorite) ?? false
        poster = try c.decode(String.self, forKey: .poster)
        episodes = try c.decode([Episode].self, forKey: .episodes)
    }

    static func == (a: Story, b: Story) -> Bool { a.number == b.number }
    func hash(into hasher: inout Hasher) { hasher.combine(number) }
}

struct Episode: Decodable, Sendable {
    let name: String
    let runtime: String
    let date: String
    let code: String?
    let status: String?

    private enum CodingKeys: String, CodingKey {
        case name = "EpisodeName", runtime = "EpisodeRuntime", date = "EpisodeDate"
        case code = "EpisodeSeason", status = "EpisodeStatus"
    }
}

extension Story {
    enum Survival: String {
        case complete = "Complete"
        case partial = "Partially missing"
        case missing = "Completely missing"
    }

    var survival: Survival {
        guard let missingEpisodes else { return .complete }
        return missingEpisodes == episodeCount ? .missing : .partial
    }

    /// "4", or "2 of 4 survive" when some episodes are missing.
    var episodeSummary: String {
        guard let missing = missingEpisodes.flatMap({ Int($0) }), let total = Int(episodeCount) else {
            return episodeCount
        }
        return "\(total - missing) of \(total) survive"
    }

    /// Episode names start with the story title, which the story page already shows.
    func shortName(of episode: Episode) -> String {
        let prefix = title + ": "
        return episode.name.hasPrefix(prefix) ? String(episode.name.dropFirst(prefix.count)) : episode.name
    }

    var isAnimated: Bool { animated != nil && animated != "Not Animated" }

    var airedText: String {
        let first = BroadcastDate.text(firstBroadcast)
        guard let lastBroadcast, lastBroadcast != firstBroadcast else { return first }
        return "\(first) – \(BroadcastDate.text(lastBroadcast))"
    }
}

/// Broadcast dates are calendar days, so they are read and shown in UTC.
/// Using the phone's time zone would show the previous day in the Americas.
enum BroadcastDate {
    static func date(_ iso: String) -> Date? {
        try? Date(iso, strategy: .iso8601.year().month().day())
    }

    static func text(_ iso: String) -> String {
        guard let date = date(iso) else { return iso }
        var style = Date.FormatStyle(date: .abbreviated, time: .omitted)
        style.timeZone = .gmt
        return date.formatted(style)
    }
}

extension String {
    /// The JSON marks story titles with `<i>` tags; show them as italics.
    var italicMarkup: AttributedString {
        let markdown = replacingOccurrences(of: "*", with: "\\*")
            .replacingOccurrences(of: "<i>", with: "*")
            .replacingOccurrences(of: "</i>", with: "*")
        let options = AttributedString.MarkdownParsingOptions(interpretedSyntax: .inlineOnlyPreservingWhitespace)
        return (try? AttributedString(markdown: markdown, options: options)) ?? AttributedString(withoutMarkup)
    }

    var withoutMarkup: String {
        replacingOccurrences(of: "<i>", with: "").replacingOccurrences(of: "</i>", with: "")
    }
}
