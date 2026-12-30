import ImageIO
import SwiftUI

/// A story poster, decoded at roughly the size it is shown to keep scrolling smooth.
struct Poster: View {
    let story: Story
    let pixelSize: Int

    @State private var image: CGImage?

    static func url(for story: Story) -> URL {
        Bundle.main.bundleURL.appending(path: story.poster)
    }

    var body: some View {
        Color.guideCard
            .aspectRatio(2 / 3, contentMode: .fit)
            .overlay {
                if let image {
                    Image(decorative: image, scale: 1).resizable().scaledToFill()
                }
            }
            .clipShape(.rect(cornerRadius: 10))
            .accessibilityHidden(true)
            .task(id: story.id) {
                image = await PosterCache.shared.image(at: Self.url(for: story), pixelSize: pixelSize)
            }
    }
}

private actor PosterCache {
    static let shared = PosterCache()
    private let cache = NSCache<NSString, CGImage>()

    init() { cache.countLimit = 120 }

    func image(at url: URL, pixelSize: Int) -> CGImage? {
        let key = "\(pixelSize)-\(url.lastPathComponent)" as NSString
        if let cached = cache.object(forKey: key) { return cached }
        let options: [CFString: Any] = [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceShouldCacheImmediately: true,
            kCGImageSourceThumbnailMaxPixelSize: pixelSize,
        ]
        guard let source = CGImageSourceCreateWithURL(url as CFURL, nil),
              let image = CGImageSourceCreateThumbnailAtIndex(source, 0, options as CFDictionary)
        else { return nil }
        cache.setObject(image, forKey: key)
        return image
    }
}
