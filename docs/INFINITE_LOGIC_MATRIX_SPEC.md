# Infinite Logic Matrix — Product & Game Specification

## 1. Product identity
- Name: Infinite Logic Matrix
- Platform: Android first
- Framework: Flutter
- Language: Dart
- Theme: classic blue and white
- Connectivity: all core gameplay offline

## 2. Core gameplay contract
Every puzzle generator must return a puzzle definition, expected solution, difficulty metadata and validation rules. A puzzle must be checked before it is shown. The UI must never treat an unvalidated random arrangement as a playable question.

## 3. Modes

### 3.1 The Missing Link
A matrix contains known values and one or two unknown cells. Rules may apply across rows or columns, including arithmetic sequences and simple relationships. The generator must select a rule family, create a valid matrix and confirm the missing value(s).

### 3.2 Cross-Sum Grid
Each row and column has a target total. The player fills empty cells to satisfy both directions. The generator must create a solvable grid and verify all row and column totals. Difficulty can scale through grid size and number range.

### 3.3 Binary Logic Matrix
Cells contain 0 or 1. Rules may include balanced counts and restrictions such as no three consecutive 1s. Rules must be shown clearly, and generated boards must have at least one valid completion. Prefer unique solutions for authored early levels.

### 3.4 Find the Sign
Numbers and a target result are provided, while one or more operators are hidden. Supported operators: +, −, × and ÷. Division must be exact unless a level explicitly states otherwise. Define evaluation precedence clearly; use standard arithmetic precedence or explicitly designed left-to-right evaluation, never an ambiguous mixture.

## 4. Progression and Time Attack
- Initial grid: 2×2; later sizes: 3×3, 4×4 and 5×5.
- Start a Time Attack run with 60 seconds.
- Correct answer: add 5 seconds.
- Incorrect answer: subtract 3 seconds.
- End the run when the timer reaches zero.
- A streak of five correct answers may raise the number range and/or rule complexity.
- Repeated errors or prolonged difficulty may lower complexity.
- Difficulty changes must be gradual and bounded so the game remains fair.

## 5. Suggested architecture
- core/: theme, shared utilities, constants
- features/home/: home and mode selection
- features/game/: game session, timer, score and result
- features/missing_link/: generator, validator and screen
- features/cross_sum/: generator, validator and screen
- features/binary_logic/: generator, validator and screen
- features/find_the_sign/: generator, validator and screen
- data/: local progress and settings

Keep puzzle logic independent from Flutter widgets so it can be unit-tested.

## 6. Visual design principles
- White surfaces and light neutral backgrounds.
- Blue as the primary action and focus color.
- Dark, high-contrast text.
- Clear grid cell borders, generous touch targets and readable number typography.
- Classic app navigation and cards; avoid neon, orange gradients, excessive glass effects and decorative clutter.
- Responsive layouts for different Android screen sizes.

## 7. Quality and acceptance checks
- Unit tests for every generator and validator.
- Test edge cases: zero, negative values where supported, repeated values, division and maximum grid size.
- Verify every generated puzzle has a solution before display.
- Timer cannot go below zero; pause/resume must not create duplicate timers.
- Score and streak updates happen exactly once per submitted answer.
- Core modes remain usable offline.
- Test performance on lower-memory Android devices.
