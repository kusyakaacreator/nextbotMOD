# Changelog

## 0.6.0
- Added a dedicated in-game parkour settings screen reachable from the profile editor.
- Added per-player server-side toggles for Dash, Wall Jump, Wall Bounce, Double Jump, Slide, Wall Run and Speed Boost.
- Persisted ability preferences in player persistent data; abilities remain enabled by default until toggled.
- Enforced ability switches on the logical server, including continuous Wall Run and Speed Boost effects.

## 0.5.0
- Added the in-game Nextbot profile editor for profile creation, spawning and listing.

## 0.7.0
- Added server-authoritative air steering that preserves existing horizontal momentum.
- Added a per-player Air Control toggle in the parkour settings screen and `/nextbot parkour air_control`.
- Smoothed Wall Run momentum retention and extended its maximum active window slightly.
- Slide now temporarily switches the player to the swimming pose to reduce dimensions, then restores the prior normal/crouching pose.
- Updated project version and documentation.

Build status: Forge compilation has not been run in this environment; Java 17 and Gradle are required.

## 0.8.0
- Improved Nextbot pursuit with last-known-target-position memory.
- Added movement-progress-based stuck detection and forced path refresh.
- Increased path refresh responsiveness and enabled pass-through door path planning.
- Clarified that stairs use vanilla ground navigation and custom multi-floor routing is not yet implemented.
