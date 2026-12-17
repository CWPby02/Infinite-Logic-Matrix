# Infinite Logic Matrix

An offline-first logic and mathematics puzzle game for Android, built with **Kotlin + Jetpack Compose**.

## Product
- **App name:** Infinite Logic Matrix
- **Platform:** Android
- **Framework:** Native Android / Jetpack Compose
- **Visual theme:** Classic Blue + White
- **Core principle:** Fresh on-device puzzles with known answers and explanations.

## Game modes
1. **The Missing Link** — Find a missing value by identifying a consistent row pattern.
2. **Cross-Sum Grid** — Complete a 2×2 number matrix using row and column totals.
3. **Binary Logic Matrix** — Complete a 0/1 matrix using row and column conditions.
4. **Find the Sign** — Select +, −, × or ÷ to make an equation correct.

## Available in the first playable build
- Blue-and-white home screen and four selectable game modes.
- On-device puzzle generation; core play does not require internet.
- Multiple-choice answers with immediate feedback and explanations.
- Score, best score, streak and level tracking during the current installation.
- Optional Time Attack: starts at 60 seconds, correct answer +5 seconds, incorrect answer −3 seconds.
- Five consecutive correct answers increase the level and number range.
- Initial generator tests covering answer availability and mode-specific rules.

## Planned improvements
- Expand matrices from 2×2 to 3×3, 4×4 and 5×5.
- Add more pattern families, layered constraints and more robust uniqueness validation.
- Persist progress and settings across app restarts.
- Add a proper pause/results flow, sound and haptics settings.
- Broaden automated tests and verify on real Android devices, including lower-memory phones.

## Technical principles
- Offline-first; no paid API or subscription dependency.
- Keep puzzle logic separate from UI.
- Lightweight layouts and readable touch targets.
- Every generated puzzle carries its expected answer and an explanation.

## Build
The GitHub Actions workflow builds a debug APK on each push and uploads it as the **Infinite-Logic-Matrix-debug** artifact. Open the repository's Actions tab, select the latest successful run, and download its artifact.
