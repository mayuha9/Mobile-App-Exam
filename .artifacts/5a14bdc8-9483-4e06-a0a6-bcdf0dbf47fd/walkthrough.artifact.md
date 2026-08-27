# Walkthrough - Deadlock Aesthetic Refactor

I have completely overhauled the app's UI to match the "Deadlock" aesthetic: a moody, gothic-steampunk atmosphere with noir lighting and neon signage.

## Key Changes

### 🌑 Noir Theme & Palette
- **Color Overhaul**: Replaced the default Material colors with a custom "Deadlock" palette:
    - **DeadlockBackground**: A deep, moody navy-black (#0A0E14).
    - **DeadlockAmber**: Warm, vintage gold highlights reminiscent of streetlights (#FFB347).
    - **DeadlockNeon**: A ghostly cyan-white for a signature "glow" effect (#E0F7FA).
- **Forced Dark Mode**: The theme now ignores system settings to ensure the atmospheric noir look is preserved.
- **Vertical Gradient**: Applied a subtle navy-to-black gradient across the entire background for depth.

### 🏛️ Gothic Typography
- **Serif Signage**: Integrated serif fonts for all major headlines and task titles, echoing the weathered steampunk aesthetic of the "DEADLOCK" sign.
- **Glowing Text**: Added a cyan glow (shadow) to primary task information to make it pop against the dark background.

### ⚙️ Steampunk UI Components
- **Active Task Card**:
    - Re-styled as "THE SANGUINE ORACLE" with an amber border and glowing headlines.
    - Used uppercase typography for a bold, industrial feel.
    - Added high-elevation amber shadows to create a floating, illuminated effect.
- **Translucent Task List**:
    - Task cards are now semi-transparent dark surfaces with thin neon borders.
    - The task status is indicated by color-coded text (Amber for active, Green for completed).
- **Custom Controls**:
    - **Complete Button**: Now a vibrant green with a matching glow. For completed tasks, it dynamically transforms into a red "UNCOMPLETE TASK" button to allow toggling status.
    - **Search & Filter Bar**: "Squeezed" at the bottom with neon outlines and amber active states.

## Verification Results

### Automated Tests
- Build verification: `:app:assembleDebug` passed successfully.

### Manual Verification
1. **Visual Style**: Confirmed the background gradient and serif typography match the gothic steampunk theme.
2. **Glow Effects**: Verified that task dates and the "Complete" button have the signature cyan/green glow.
3. **Interactions**: Confirmed that searching and filtering continue to work seamlessly within the new aesthetic.
