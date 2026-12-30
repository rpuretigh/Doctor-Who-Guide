import SwiftUI

/// Colors from the website's `scss/base/_colors.scss`.
extension ShapeStyle where Self == Color {
    static var guideBackground: Color { Color(hex: 0x161616) }
    static var guideCard: Color { Color(hex: 0x232323) }
    static var guideBlue: Color { Color(hex: 0x87C0FF) }
    static var guideYellow: Color { Color(hex: 0xFFD100) }
    static var guideGreen: Color { Color(hex: 0x8BFF78) }
    static var guidePaleYellow: Color { Color(hex: 0xFFE76A) }
    static var guideRed: Color { Color(hex: 0xFF7171) }
}

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double(hex >> 16 & 0xFF) / 255,
            green: Double(hex >> 8 & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}
