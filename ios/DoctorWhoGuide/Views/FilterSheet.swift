import SwiftUI

struct FilterSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var criteria: StoryCriteria
    let hiddenFlags: Set<StoryFlag>
    let resultCount: Int

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    ForEach(StoryFlag.allCases.filter { !hiddenFlags.contains($0) }) { flag in
                        Toggle(flag.rawValue, isOn: Binding(
                            get: { criteria.flags.contains(flag) },
                            set: { _ in criteria.toggle(flag) }
                        ))
                    }
                }
                Section("Filter by") {
                    ForEach(FilterCategory.allCases) { category in
                        NavigationLink {
                            FilterValues(category: category, criteria: $criteria)
                        } label: {
                            LabeledContent(category.rawValue) {
                                if let count = criteria.selections[category]?.count { Text("\(count)") }
                            }
                        }
                    }
                }
            }
            .navigationTitle("Filters")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Reset") { criteria.clearFilters() }
                        .disabled(criteria.filterCount == 0)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Show \(resultCount)") { dismiss() }
                }
            }
        }
        .presentationDetents([.medium, .large])
    }
}

private struct FilterValues: View {
    @Environment(StoryLibrary.self) private var library
    let category: FilterCategory
    @Binding var criteria: StoryCriteria
    @State private var text = ""

    var body: some View {
        let values = library.values(for: category)
        let shown = text.isEmpty ? values : values.filter { $0.localizedStandardContains(text) }
        let list = List(shown, id: \.self) { value in
            let isChosen = criteria.selections[category]?.contains(value) ?? false
            Button {
                criteria.toggle(value, in: category)
            } label: {
                HStack {
                    Text(category.label(for: value)).foregroundStyle(.white)
                    Spacer()
                    if isChosen { Image(systemName: "checkmark") }
                }
            }
            .accessibilityAddTraits(isChosen ? .isSelected : [])
        }
        .navigationTitle(category.rawValue)
        .navigationBarTitleDisplayMode(.inline)

        // Long lists, such as writers, get their own search field.
        if values.count > 12 {
            list.searchable(text: $text, placement: .navigationBarDrawer(displayMode: .always))
        } else {
            list
        }
    }
}
