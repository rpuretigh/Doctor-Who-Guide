import SwiftUI

@main
struct DoctorWhoGuideApp: App {
    @State private var library = StoryLibrary.bundled()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(library)
                .preferredColorScheme(.dark)
                .tint(.guideBlue)
        }
    }
}

struct RootView: View {
    var body: some View {
        TabView {
            Tab("Stories", systemImage: "square.stack") { StoriesScreen() }
            Tab("Essential", systemImage: "star") { EssentialScreen() }
            Tab("Favorites", systemImage: "heart") { FavoritesScreen() }
            Tab("Search", systemImage: "magnifyingglass", role: searchRole) { SearchScreen() }
        }
    }

    /// Puts the magnifying glass on its own in the bottom corner. iOS 26 does this for
    /// the search role; iOS 27 needs the prominent role instead.
    private var searchRole: TabRole {
        if #available(iOS 27.0, *) { .prominent } else { .search }
    }
}
