import SwiftUI

struct StoriesScreen: View {
    @Environment(StoryLibrary.self) private var library

    var body: some View {
        NavigationStack {
            StoryList(stories: library.stories) { EmptyView() }
                .navigationTitle("Doctor Who Guide")
        }
    }
}

struct EssentialScreen: View {
    @Environment(StoryLibrary.self) private var library

    var body: some View {
        NavigationStack {
            StoryList(stories: library.stories.filter(\.isEssential), hiddenFlags: [.essential]) {
                DisclosureGroup("About these picks") {
                    // Same text as the Essential blurb in index.html.
                    VStack(alignment: .leading, spacing: 10) {
                        Text("For those of you who want to watch **Classic Who** without sitting through 600+ episodes, here is a selection of stories from each Doctor that I've personally deemed “essential viewing.”")
                        Text("These stories were chosen because they're either crucial to the lore (such as introducing Doctors, companions, and villains for the first time), have major cultural relevance, or are really well written, entertaining stories that showcase the best of Doctor Who.")
                        Text("Naturally, some of these picks are my opinion, but I tried to choose what would make a good breadth and variety of stories for first-time viewers to experience.")
                    }
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .padding(.top, 8)
                }
                .padding()
                .background(.guideCard, in: .rect(cornerRadius: 14))
            }
            .navigationTitle("Essential")
        }
    }
}

struct FavoritesScreen: View {
    @Environment(StoryLibrary.self) private var library

    var body: some View {
        NavigationStack {
            if library.favorites.isEmpty {
                ContentUnavailableView(
                    "No Favorites", systemImage: "heart",
                    description: Text("Tap the heart on a story to keep it here.")
                )
                .navigationTitle("Favorites")
            } else {
                StoryList(stories: library.stories.filter { library.isFavorite($0) }) { EmptyView() }
                    .navigationTitle("Favorites")
            }
        }
    }
}

struct SearchScreen: View {
    @Environment(StoryLibrary.self) private var library
    @State private var text = ""

    var body: some View {
        NavigationStack {
            StoryList(stories: library.search(text), searchText: text) {
                if text.isEmpty { SearchTips() }
            }
            .navigationTitle("Search")
            .searchable(
                text: $text,
                // Without this, iOS 27 does not show the field on iPhone.
                placement: .navigationBarDrawer(displayMode: .always),
                prompt: "Stories, cast, villains…"
            )
            .autocorrectionDisabled()
        }
    }
}

private struct SearchTips: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Search tips").font(.headline)
            Text("**Daleks, Cybermen** finds either one")
            Text("**Daleks AND Davros** finds both together")
            Text("**Daleks NOT Davros** leaves one out")
            Text("**\"Survival\"** matches a full name or title")
        }
        .font(.subheadline)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(.guideCard, in: .rect(cornerRadius: 14))
    }
}
