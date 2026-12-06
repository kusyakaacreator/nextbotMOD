# Nextbot: Ultimate Escape — Forge 1.20.1

**Milestone 0.8.0 — Nextbot AI pursuit improvements**  
Minecraft 1.20.1 · Forge 47.3.0 · Java 17

## Build

1. Install a 64-bit JDK 17 and Gradle 8.x.
2. From this directory run `gradle build`.
3. The mod JAR is written to `build/libs/NextbotUltimateEscape-0.7.0.jar`.
4. Put the JAR in `.minecraft/mods` alongside Forge 1.20.1.

The source package does not include a prebuilt JAR. A Gradle wrapper is not included.

## In-game profile editor

Press **M** (rebindable in Options → Controls → Nextbot: Ultimate Escape) to open the profile editor. Enter the profile ID, display name, speed, contact damage, render width and height. **Save profile** sends the existing server-side `/nextbot create` command; **Призвать** sends `/nextbot spawn <id>`; **Список** sends `/nextbot list`.

The editor uses server commands, so operator permission level 2 is required for profile creation and spawning. On a multiplayer server the profile is stored by the server, while each client still needs its own copy of the image.

### Custom images

Place a PNG/JPG/JPEG named after the profile ID in `config/ultimateescape/textures/`, e.g. `granny.png`. The editor does not yet include a native file picker or upload images to a server. Missing or invalid images use the bundled default texture.

## Parkour controls

Open **Options → Controls → Nextbot: Ultimate Escape** to rebind keys.

- **G** — Dash.
- **V** — Manual Wall Jump.
- **Space while airborne** — Double Jump.
- **C (hold)** — Wall Run.
- **X** — Slide.
- **Left Ctrl (hold)** — Speed Boost.
- **M** — Open the Nextbot profile editor.
- In the editor, **Настройки паркура** opens per-player ability switches. Each button runs `/nextbot parkour <ability>` and toggles that ability on the server; the server confirms the new state in chat.
- Automatic Wall Bounce triggers on first airborne wall collision. Air Control is enabled by default and can be toggled with `/nextbot parkour air_control`.

Movement actions are validated and applied on the logical server.

## AI pursuit improvements in 0.8.0

- Nextbot keeps the last known player position for a short search window if its target is temporarily lost.
- Pursuit paths refresh every five ticks so the mob reacts more quickly to moving targets and turns.
- Stuck detection checks actual movement progress and forces a fresh navigation path after a sustained blockage.
- Door navigation is configured to both plan through and open doors where vanilla pathfinding supports it.
- Stair traversal continues to rely on Minecraft's built-in ground path navigation; this is not a custom multi-floor planner and does not guarantee elevator or every modded-structure traversal.

## Implemented foundation

- Nextbot entity, camera-facing textured quad renderer and profile-specific image selection.
- Persistent JSON profiles with speed, contact damage and render dimensions.
- In-game profile form for creating/updating, spawning and listing profiles.
- In-game per-player parkour settings for enabling/disabling Dash, Wall Jump, Wall Bounce, Double Jump, Slide, Wall Run, Speed Boost and Air Control; states persist in player data.
- `/nextbot create`, `/nextbot spawn`, `/nextbot list` and `/nextbot reload` commands.
- Pathfinding chase with last-known-position search, stuck recovery, periodic repathing, door navigation and lethal contact attack.
- Dash, Wall Jump, Double Jump, Wall Run, momentum Slide with a lowered swimming pose, Speed Boost, steerable Air Control and server-validated Wall Bounce.

## Parkour settings

Use `/nextbot parkour dash`, `/nextbot parkour wall_jump`, `/nextbot parkour wall_bounce`, `/nextbot parkour double_jump`, `/nextbot parkour slide`, `/nextbot parkour wall_run` , `/nextbot parkour boost` or `/nextbot parkour air_control` to toggle an ability for yourself. Abilities are enabled by default. The settings are stored in the player persistent data and apply on the logical server.

## Known limitations

- AI navigation still uses vanilla Minecraft ground pathfinding. Stuck recovery can request a new route, but cannot guarantee a route through unsupported modded doors, ladders, elevators, or disconnected floors.

- No in-game image picker/upload; image files must be copied manually to the config texture directory on each client.
- The GUI is a profile form, not a full visual browser of all saved profiles; use its **Список** action to print the server list to chat.
- Wall Run has no reliable corner transitions; Wall Bounce is a collision-triggered impulse rather than full wall-normal physics.
- Air steering is a lightweight server-side acceleration assist, not a full Source-engine air-strafe simulation. Slide temporarily uses the swimming pose to lower the player dimensions; collision compatibility should be tested in-game.
- Multi-floor route planning (stairs/elevators/building-entry heuristics) is not implemented.
- Custom image bytes are not transmitted by the server.

## Build verification status

A Forge compile has **not** been run in this environment: no Gradle executable or Gradle wrapper is available. Java 21 is installed, while this project targets Java 17. No compiled JAR is included or claimed as verified. Build with JDK 17 and Gradle 8.x with internet access, then test in Forge 1.20.1.
