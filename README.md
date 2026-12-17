# Infinite Logic Matrix

An offline-first brain-training puzzle and basic-math game built with **Flutter + Dart**.

## Product direction
- **App name:** Infinite Logic Matrix
- **Framework:** Flutter
- **Language:** Dart
- **Visual theme:** Classic Blue + White Android app UI
- **Experience:** Clean, readable, responsive, accessible and distraction-free
- **Core principle:** Zero Repetition — generate fresh puzzles with validated solutions.

## Game modes
1. **The Missing Link** — Find missing values by identifying row/column patterns and arithmetic relationships.
2. **Cross-Sum Grid** — Complete a number matrix so every row and column matches its target sum.
3. **Binary Logic Matrix** — Fill a 0/1 grid while satisfying line-balance and sequence constraints.
4. **Find the Sign** — Select missing arithmetic operators to make each equation valid.

## Infinite progression
- Start with small 2×2 puzzles and progressively introduce 3×3, 4×4 and 5×5 grids.
- Introduce arithmetic rules gradually, then combine rules in later stages.
- Time Attack starts at 60 seconds: +5 seconds for a correct solution and -3 seconds for an incorrect one.
- Adaptive difficulty responds to performance. A streak of five correct answers can increase number ranges; repeated difficulty can reduce complexity.
- Puzzle generation must always include a verified solution, uniqueness checks where applicable, and a reliable answer validator. Random numbers alone are not sufficient.

## Proposed app structure
- Home / mode selection
- Game screen
- Pause and result screens
- Progress and best-score history
- Settings (sound, haptics, difficulty preferences)

## Technical principles
- Offline-first: core gameplay must work without an internet connection.
- No paid API or subscription dependency.
- Separate puzzle generators, validators, game state, and UI widgets.
- Use deterministic seeds in tests so generated puzzle cases can be reproduced.
- Keep animations smooth and lightweight for entry-level Android devices.

## Development status
This repository previously contained an early Kotlin/Jetpack Compose Video Studio prototype. That work is paused. The new product direction is Flutter-based Infinite Logic Matrix. The legacy Android files are retained temporarily so the migration is non-destructive; they are not the implementation target for this game.

## Planned implementation order
1. Flutter project foundation and blue/white design system.
2. Home screen and navigation between four modes.
3. Puzzle models, generators, validators and unit tests.
4. Missing Link mode, then Cross-Sum, Binary Logic and Find the Sign.
5. Timer, scoring, adaptive difficulty and local progress.
6. Android build, device testing, accessibility and performance checks.
