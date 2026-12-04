This is Alpha 2 of a major update to FlightAssistant. Please note that there may be critical issues and features may
not work as intended. Please use [Discord](https://discord.gg/5kcBCvnbTp)
or [GitHub](https://github.com/Octol1ttle/FlightAssistant) to discuss this alpha or report any bugs.

## Changes from Alpha 1
- It is now possible to input relative coordinates in fields that expect them (e.g. `~500`)
- Waypoints: New waypoints will now be created with their coordinates set at the current player position, rather than at 0,0,0
- Waypoints: Improved drag-n-drop responsiveness
- Waypoints: Added a warning when an approach waypoint has an altitude lower than that of the landing waypoint
- Select autoflight modes: Prevented the screen from being used when the Auto Flight Computer is disabled or faulted
- The Dismiss/Recall alert buttons are now disabled when there is no alert to dismiss/recall.
- The `AUTO FLT AP OFF` alert sound will no longer loop when the autopilot is disconnected by force
- The `-AP DISC KEY: USE` advisory no longer appears. To clear the alert, dismiss it using the Setup Screen or keybind.
- The default file name in the Save Flight Plan dialog will now have the current date and time in it
- Added an alert `AUTO FLT NO TARGET SPEED`
  - The alert appears when autothrust is enabled, but there is no target speed to follow
- Autothrust will now maintain speed more accurately when using fireworks
- Autopilot will now try more aggressively to follow the vertical profile
- Manual thrust input is now always rendered in the secondary color on the Automation Modes Display
- Adjusted text that appears on the Automation Modes Display to be friendlier to users

## Fixed issues from Alpha 1
- Waypoints: Fixed waypoint drag outline not appearing in singleplayer
- Waypoints: Fixed flight phase names always appearing in English
- Waypoints: Added checks to make sure it is not possible to move waypoints in a way that produces an invalid flight plan
- Waypoints: Fixed problem indicator being off-center on 1.21.9+
- Waypoints: Fixed Climb/Cruise/Descend showing after the Approach phase
