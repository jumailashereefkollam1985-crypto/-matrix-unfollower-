# MATRIX UNFOLLOWER — Android starter project

## Included in this starter
- Red/white Android dashboard
- Accessibility-service setup
- Floating control panel with show/hide controls
- Scroll up / scroll down gestures
- Screen-label finder for visible Follow / Following / Unfollow / Remove text
- 25 manually saved coordinate slots, persisted locally
- One coordinate tap only after a confirmation dialog
- Start / Pause / Stop status controls
- GitHub Actions workflow to build a debug APK

## Important boundaries and limitations
- Does not ask for or store Instagram passwords.
- The label finder only reports visible labels; it does not activate them.
- No unattended repeated clicking, mass-unfollow loop, or automatic bulk account action is included.
- Every coordinate tap requires an explicit confirmation. Use only where permitted and review the target screen.
- Account-list import, Instagram API integration, and automated account actions are not implemented.

## Build
Push the project contents to the `main` branch. Open **Actions**, select **MATRIX Android APK**, and run the workflow (or let a push trigger it). Download the `MATRIX-UNFOLLOWER-APK` artifact after a successful run.
