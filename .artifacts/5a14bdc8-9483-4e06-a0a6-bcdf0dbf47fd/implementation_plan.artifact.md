# Implementation Plan - Task Editing Functionality

This plan adds the ability to edit the description (`planText`) for any specific day's task.

## Proposed Changes

### UI Components

#### [MODIFY] [MainActivity.kt](file:///C:/Users/ku.vishnu_st/Downloads/New folder/Mobile-App-master/app/src/main/java/com/example/courses/MainActivity.kt)

**1. Edit Button in Active View:**
- Add an `IconButton` with an `Edit` icon in the top-right row of the `ActiveTaskView`, next to the "Close" button.

**2. Edit Task Dialog:**
- [NEW] Create an `EditTaskDialog` composable that uses an `AlertDialog`.
- It will contain an `OutlinedTextField` pre-filled with the current `planText`.
- It will have "Save" and "Cancel" buttons.

**3. State Management:**
- Introduce `editingDayPlan` state (a `DayPlan?`) to track which task is currently being edited in the dialog.
- Update the `dayPlans` state update logic to handle text changes.

### Logic Details
- When "Save" is clicked in the dialog:
    - Update the `dayPlans` list using `.map { ... }` to replace the `planText` for the matching `dayNumber`.
    - Close the dialog.

## Verification Plan

### Automated Tests
- Build verification: `./gradlew assembleDebug`.

### Manual Verification
1.  **Select a task**: Verify it expands in the top half.
2.  **Click Edit button**: Verify an edit dialog appears with the current task text.
3.  **Modify text and Save**:
    *   Verify the dialog closes.
    *   Verify the text updates immediately in the `ActiveTaskView` and in the list (if it was visible).
4.  **Cancel Edit**: Verify the text remains unchanged if "Cancel" is clicked.
