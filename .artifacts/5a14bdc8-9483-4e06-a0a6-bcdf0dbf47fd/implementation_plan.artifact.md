# Implementation Plan - Deadlock Aesthetic Refactor

This plan aims to refactor the app's UI to match the moody, gothic, steampunk aesthetic of the "Deadlock" image provided.

## User Review Required

> [!IMPORTANT]
> - I will be forcing a dark theme to match the noir atmosphere of the image.
> - The color palette will consist of deep navy/black, warm amber/gold, and a ghostly neon white/cyan.
> - I will use serif fonts for primary headlines to mimic the "DEADLOCK" sign.

## Proposed Changes

### Theme & Styling

#### [MODIFY] [Color.kt](file:///C:/Users/ku.vishnu_st/Downloads/New folder/Mobile-App-master/app/src/main/java/com/example/courses/ui/theme/Color.kt)
- Define `DeadlockBackground` (Dark Slate/Black).
- Define `DeadlockAmber` (Warm Gold for highlights).
- Define `DeadlockNeon` (Ghostly Cyan/White for signs).
- Define `DeadlockSanguine` (Deep Red for accents).

#### [MODIFY] [Type.kt](file:///C:/Users/ku.vishnu_st/Downloads/New folder/Mobile-App-master/app/src/main/java/com/example/courses/ui/theme/Type.kt)
- Update `Typography` to use `FontFamily.Serif` for `headlineLarge`, `headlineMedium`, and `titleLarge` to match the gothic sign style.

#### [MODIFY] [Theme.kt](file:///C:/Users/ku.vishnu_st/Downloads/New folder/Mobile-App-master/app/src/main/java/com/example/courses/ui/theme/Theme.kt)
- Update `DarkColorScheme` with the new Deadlock palette.
- Set `dynamicColor` to false by default to ensure the custom aesthetic is preserved.

### UI Components

#### [MODIFY] [MainActivity.kt](file:///C:/Users/ku.vishnu_st/Downloads/New folder/Mobile-App-master/app/src/main/java/com/example/courses/MainActivity.kt)
- **Background**: Apply a subtle vertical gradient to the main container (Dark Navy to Black).
- **ActiveTaskView**:
    - Style the card with a thin `DeadlockAmber` border.
    - Add a glowing effect to the "Important Info" text using a custom shadow.
    - Use the "Deadlock" serif font for the task title.
- **Task Cards**:
    - Use a translucent dark background with a subtle border.
    - Style the day number with a glowing neon effect when selected.
- **Search & Filter Bar**:
    - Style the search bar with a ghostly white outline.
    - Customize `FilterChip` colors to use amber for selection.

## Verification Plan

### Automated Tests
- Build verification: `./gradlew assembleDebug`.

### Manual Verification
1.  Verify the background is a moody dark gradient.
2.  Check that headlines use a serif font.
3.  Ensure the "Complete" button (still green but maybe adjusted for contrast) and other elements match the new palette.
4.  Verify the "Active" task card has an amber highlight.
