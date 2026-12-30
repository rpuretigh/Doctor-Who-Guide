import SwiftUI

/// A scrolling list of stories with sort and filter buttons. Shows several columns on iPad.
struct StoryList<Header: View>: View {
    let stories: [Story]
    var hiddenFlags: Set<StoryFlag> = []
    var searchText = ""
    @ViewBuilder let header: Header

    @State private var criteria = StoryCriteria()
    @State private var showsFilters = false

    var body: some View {
        let results = criteria.apply(to: stories)

        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                header
                if criteria.filterCount > 0 { ActiveFilters(criteria: $criteria) }
                Text("^[\(results.count) story](inflect: true)")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 320), spacing: 14)], spacing: 14) {
                    ForEach(results) { story in
                        NavigationLink(value: story) { StoryRow(story: story) }
                            .buttonStyle(.plain)
                    }
                }
            }
            .padding(.horizontal)
            .padding(.bottom)
        }
        .overlay {
            if results.isEmpty {
                if criteria.filterCount == 0 && !searchText.isEmpty {
                    ContentUnavailableView.search(text: searchText)
                } else {
                    ContentUnavailableView(
                        "No Matching Stories", systemImage: "line.3.horizontal.decrease",
                        description: Text("Try removing a filter.")
                    )
                    .allowsHitTesting(false)
                }
            }
        }
        .background(.guideBackground)
        .navigationDestination(for: Story.self) { StoryDetail(story: $0) }
        .toolbar {
            ToolbarItemGroup(placement: .topBarTrailing) {
                SortMenu(criteria: $criteria)
                Button("Filter", systemImage: "slider.horizontal.3") { showsFilters = true }
                    .tint(criteria.filterCount > 0 ? .guideYellow : .guideBlue)
                    .accessibilityValue("\(criteria.filterCount) active")
            }
        }
        .sheet(isPresented: $showsFilters) {
            FilterSheet(criteria: $criteria, hiddenFlags: hiddenFlags, resultCount: results.count)
        }
    }
}

private struct SortMenu: View {
    @Binding var criteria: StoryCriteria

    var body: some View {
        Menu("Sort", systemImage: "arrow.up.arrow.down") {
            Picker("Sort by", selection: $criteria.sort) {
                ForEach(StorySort.allCases) { Text($0.rawValue).tag($0) }
            }
            Toggle("Reverse order", isOn: $criteria.isReversed)
        }
    }
}

private struct ActiveFilters: View {
    @Binding var criteria: StoryCriteria

    var body: some View {
        ScrollView(.horizontal) {
            HStack {
                ForEach(StoryFlag.allCases.filter(criteria.flags.contains)) { flag in
                    chip(flag.rawValue) { criteria.toggle(flag) }
                }
                ForEach(FilterCategory.allCases) { category in
                    ForEach((criteria.selections[category] ?? []).sorted(), id: \.self) { value in
                        chip(category.label(for: value)) { criteria.toggle(value, in: category) }
                    }
                }
                Button("Clear all") { criteria.clearFilters() }
                    .font(.subheadline)
            }
        }
        .scrollIndicators(.hidden)
    }

    private func chip(_ label: String, remove: @escaping () -> Void) -> some View {
        Button(action: remove) {
            HStack(spacing: 6) {
                Text(label)
                Image(systemName: "xmark").imageScale(.small)
            }
            .font(.subheadline)
        }
        .buttonStyle(.bordered)
        .buttonBorderShape(.capsule)
        .accessibilityLabel("Remove filter \(label)")
    }
}

private struct StoryRow: View {
    @Environment(StoryLibrary.self) private var library
    let story: Story

    var body: some View {
        HStack(spacing: 14) {
            Poster(story: story, pixelSize: 420).frame(width: 84)
            VStack(alignment: .leading, spacing: 5) {
                HStack {
                    Text(story.number).foregroundStyle(.secondary)
                    if story.isEssential {
                        Image(systemName: "star.fill")
                            .foregroundStyle(.guideYellow)
                            .accessibilityLabel("Essential")
                    }
                    if library.isFavorite(story) {
                        Image(systemName: "heart.fill")
                            .foregroundStyle(.guideRed)
                            .accessibilityLabel("Favorite")
                    }
                }
                .font(.caption)
                Text(story.title).font(.headline).fontDesign(.serif)
                if !story.doctors.isEmpty {
                    Text(story.doctors.joined(separator: ", "))
                        .font(.subheadline)
                        .foregroundStyle(.guideBlue)
                }
                Text(details).font(.caption).foregroundStyle(.secondary)
            }
            Spacer(minLength: 0)
        }
        .padding(10)
        .frame(maxHeight: .infinity)
        .background(.guideCard, in: .rect(cornerRadius: 14))
        .contentShape(.rect)
        .accessibilityElement(children: .combine)
    }

    private var details: String {
        var parts = ["Season \(story.season)", String(story.firstBroadcast.prefix(4))]
        if let rating = story.rating { parts.append("★ \(rating.formatted(.number.precision(.fractionLength(1))))") }
        return parts.joined(separator: " · ")
    }
}
