# bolt-core

Shared **Kotlin Multiplatform (KMP)** core library and **responsive Web UI** layer consumed by both **CineBolt** and **AniBolt** across:

- **Android TV** (10-foot D-pad)
- **Android Tablet** (touch + split/rail layout)
- **Android Phone** (touch + bottom tab bar)
- **iOS & iPadOS** (via `BoltCore.xcframework` + SwiftUI/WKWebView shells)

## Structure

```
bolt-core/
├── core/                           # Kotlin Multiplatform module (com.bolt:core:1.0.0)
│   └── src/
│       ├── commonMain/             # Shared domain models, FormFactor, BoltLaunchUrl, VietnameseText, HlsPlaylistRewriter
│       ├── commonTest/             # Cross-platform unit tests
│       ├── jvmMain/                # JVM / Android actuals
│       └── iosMain/                # iOS / iPadOS actuals (UIKit idiom detection -> XCFramework)
└── shared-ui/                      # Shared responsive UI layer synced into both apps
    ├── responsive.css              # Adaptive TV / Tablet / Phone CSS with safe-area insets
    └── adaptive.js                 # Form-factor detection, native touch UX, Android/iOS bridge
```

## Consumption

- **Android (CineBolt & AniBolt)**: Included via Gradle composite build (`includeBuild(...)`) as `implementation("com.bolt:core:1.0.0")`.
- **iOS & iPadOS**: Built on macOS (`./gradlew :core:assembleBoltCoreXCFramework`) and linked into `CineBolt/ios` and `anime-tv/ios` via XcodeGen + GitHub Actions (`macos-latest`).
- **Shared UI**: Copied into each app's `UI/` & Android/iOS bundle by `scripts/sync-ui.cjs`.

## License

MIT License — built for study and educational purposes.
