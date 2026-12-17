# Infinite Logic Matrix — Product & Game Specification

## Product
- Android first, Kotlin + Jetpack Compose (native Android implementation).
- Classic Blue + White visual system.
- Offline-first; no account, paid API or subscription required for core gameplay.
- Lightweight UI and local puzzle generation.

## Modes
1. **The Missing Link** — infer a missing value from consistent row patterns.
2. **Cross-Sum Grid** — fill a cell using row and column totals.
3. **Binary Logic Matrix** — satisfy row and column conditions with 0/1.
4. **Find the Sign** — select +, −, × or ÷ to make an equation true.

## Progression
- Begin with compact 2×2 matrices; later expand to 3×3, 4×4 and 5×5.
- Increase number ranges and rule complexity gradually.
- Every puzzle must be generated with a known answer and explanation.
- Time Attack starts at 60 seconds; correct +5 seconds; incorrect −3 seconds; finish at zero.
- Five consecutive correct answers increase the level.

## Current implementation milestone
- Native Android home screen and four selectable modes.
- On-device puzzle generation for all four modes.
- Answer selection, feedback, score, streak, level and optional Time Attack.
- Larger grids, expanded rule families, persistent progress and deeper automated tests remain planned.

## Visual design
White surfaces, light neutral backgrounds, blue primary actions, dark high-contrast text, generous touch targets and clear matrix cells. Avoid neon, orange gradients and excessive decoration.
