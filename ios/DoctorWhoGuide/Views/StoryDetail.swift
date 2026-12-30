import SwiftUI

struct StoryDetail: View {
    @Environment(StoryLibrary.self) private var library
    let story: Story

    private enum Section: String, CaseIterable {
        case summary = "Summary", people = "Cast & Crew", episodes = "Episodes"
    }
    @State private var section = Section.summary

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Poster(story: story, pixelSize: 1500)
                    .frame(maxWidth: 280)
                    .frame(maxWidth: .infinity)
                heading
                facts
                if story.isEssential && !story.whyEssential.isEmpty { essentialCard }
                Picker("Section", selection: $section) {
                    ForEach(Section.allCases, id: \.self) { Text($0.rawValue) }
                }
                .pickerStyle(.segmented)
                switch section {
                case .summary: paragraphs(story.summary)
                case .people: people
                case .episodes: episodes
                }
            }
            .frame(maxWidth: 700)
            .padding()
            .frame(maxWidth: .infinity)
        }
        .background(.guideBackground)
        .navigationTitle(story.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            let isFavorite = library.isFavorite(story)
            Button(isFavorite ? "Remove favorite" : "Add favorite",
                   systemImage: isFavorite ? "heart.fill" : "heart") {
                library.toggleFavorite(story)
            }
            .sensoryFeedback(.selection, trigger: isFavorite)
        }
    }

    private var heading: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Story \(story.number) · Season \(story.season)")
                .font(.subheadline)
                .foregroundStyle(.secondary)
            Text(story.title).font(.largeTitle.bold()).fontDesign(.serif)
            if !story.doctors.isEmpty {
                Text(story.doctors.joined(separator: ", ")).foregroundStyle(.guideBlue)
            }
        }
    }

    private var facts: some View {
        VStack(alignment: .leading, spacing: 10) {
            fact("Aired", story.airedText)
            fact("Episodes", story.episodeSummary)
            fact("Runtime", story.runtime)
            if let rating = story.rating { fact("IMDb rating", rating.formatted(.number.precision(.fractionLength(1)))) }
            if !story.companions.isEmpty { fact("Companions", story.companions.joined(separator: ", ")) }
            if !story.villains.isEmpty { fact("Villains", story.villains.joined(separator: ", ")) }
            // Later stories all survive, so the status only matters for the first two Doctors.
            if story.missingEpisodes != nil || (Int(story.number) ?? .max) < 51 {
                fact("Status", story.survival.rawValue, color: survivalColor)
            }
            if let animated = story.animated { fact("Animation", animated) }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(.guideCard, in: .rect(cornerRadius: 14))
    }

    private var survivalColor: Color {
        switch story.survival {
        case .complete: .guideGreen
        case .partial: .guidePaleYellow
        case .missing: .guideRed
        }
    }

    private func fact(_ label: String, _ value: String, color: Color = .white) -> some View {
        LabeledContent {
            Text(value).foregroundStyle(color).multilineTextAlignment(.trailing)
        } label: {
            Text(label).foregroundStyle(.secondary)
        }
        .font(.subheadline)
    }

    private var essentialCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Label("Why it's essential", systemImage: "star.fill")
                .font(.headline)
                .foregroundStyle(.guideYellow)
            paragraphs(story.whyEssential)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(.guideYellow.opacity(0.12), in: .rect(cornerRadius: 14))
    }

    private func paragraphs(_ texts: [String]) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            ForEach(texts.indices, id: \.self) { Text(texts[$0].italicMarkup) }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .textSelection(.enabled)
    }

    private var people: some View {
        VStack(alignment: .leading, spacing: 16) {
            names("Director", story.directors)
            names("Writer", story.writers)
            names("Script Editor", story.scriptEditors)
            names("Producer", story.producers)
            names("Composer", story.composers)
            names("Cast", story.actors)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private func names(_ role: String, _ people: [String]) -> some View {
        if !people.isEmpty {
            VStack(alignment: .leading, spacing: 4) {
                Text(role).font(.headline).fontDesign(.serif)
                Text(people.joined(separator: "\n")).foregroundStyle(.secondary)
            }
        }
    }

    private var episodes: some View {
        VStack(alignment: .leading, spacing: 14) {
            ForEach(story.episodes.indices, id: \.self) { index in
                let episode = story.episodes[index]
                VStack(alignment: .leading, spacing: 3) {
                    Text(story.shortName(of: episode)).font(.headline)
                    Text([episode.code, BroadcastDate.text(episode.date), episode.runtime]
                        .compactMap { $0 }.joined(separator: " · "))
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                    if let status = episode.status {
                        Text(status).font(.subheadline).foregroundStyle(.guideRed)
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
