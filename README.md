# Nextbot: Ultimate Escape — Forge 1.20.1

**Milestone 0.4.0 — Parkour movement refinement**

Minecraft 1.20.1 · Forge 47.3.0 · Java 17

## Build

1. Install a 64-bit JDK 17 and Gradle 8.x.
2. From this directory run `gradle build`.
3. The mod JAR is written to `build/libs/NextbotUltimateEscape-0.4.0.jar`.
4. Put the JAR in `.minecraft/mods` alongside Forge 1.20.1.

The first build downloads ForgeGradle and Minecraft dependencies and requires internet access. This source package does not include a prebuilt JAR.

## Parkour controls

Open **Options → Controls → Nextbot: Ultimate Escape** to rebind keys.

- **G** — Dash (server-validated cooldown).
- **V** — Manual Wall Jump (requires airborne wall contact).
- **Space while airborne** — Double Jump (once per airtime).
- **C (hold)** — Wall Run (requires wall contact; limited duration).
- **X** — Slide (grounded momentum burst with cooldown).
- **Left Ctrl (hold)** — Speed Boost (ground and air acceleration).
- **Automatic Wall Bounce** — triggers on first airborne wall collision; the server validates wall contact and applies a speed-scaled rebound.

## Movement behavior in 0.4.0

- Wall Bounce is server-authoritative, checks actual horizontal collision, has a cooldown, and scales the rebound impulse with incoming horizontal speed.
- Wall Run preserves horizontal momentum and suppresses most downward velocity while wall contact and the bound key are maintained. It ends on landing, loss of wall contact, entering water/bubble columns, starting flight, or reaching its time limit.
- Double Jump is limited to once per airtime and resets on landing.
- Slide is a short grounded momentum-carry window; it does not change the player's collision dimensions.
- Speed Boost applies a forward acceleration assist with separate ground/air speed caps.
- Movement impulses and cooldowns are applied on the logical server for multiplayer consistency.

## Nextbot profiles

The server creates `config/ultimateescape/textures/` on first start. Place one image per profile there. Supported image formats: PNG, JPG and JPEG. Use the profile ID as the filename, for example `granny.png` or `granny.jpg`. In multiplayer, every client who should see a custom image needs the same image in its own client config folder. Missing or invalid images fall back to the bundled default image.

Commands (operator permission required):

- `/nextbot create <id> <name> <speed> <damage> <width> <height>` — create or replace a profile and save it in `config/ultimateescape/profiles.json`.
- `/nextbot spawn <id>` — spawn that profile at your position.
- `/nextbot list` — list saved profiles.
- `/nextbot reload` — reload the profile JSON after manual edits.

Example:

`/nextbot create sanic "Sanic the Hedgehog" 1.7 1000 1.35 2.2`

Then place `sanic.png` in `config/ultimateescape/textures/` and run `/nextbot spawn sanic`.

## Current implemented foundation

- Registered Nextbot entity and spawn egg.
- Camera-facing textured quad renderer (no vanilla mob model).
- Runtime per-profile image selection from local PNG/JPG/JPEG files.
- Named profiles with saved speed, contact damage and render dimensions.
- Profile persistence in `config/ultimateescape/profiles.json`.
- `/nextbot create`, `spawn`, `list` and `reload` management commands.
- Entity-synced profile ID and image dimensions for multiplayer rendering.
- Persistent entity profile data across world saves.
- Pathfinding chase with periodic repathing, door-opening navigation and lethal contact attack.
- Dash, Wall Jump, Double Jump, Wall Run, Slide, Speed Boost and server-validated Wall Bounce.

## Known limitations — not represented as finished features

- No graphical profile editor or in-game image picker yet; profile management is command/config based.
- Wall Run does not yet provide reliable corner transitions or arbitrary wall geometry traversal.
- Wall Bounce is a collision-triggered rebound, not a full trick-system with wall-normal sampling.
- Slide does not currently lower the player hitbox.
- Air steering is not a custom Source-engine movement simulation.
- Multi-floor route planning (stairs/elevators/building-entry heuristics) is not implemented.
- Custom image bytes are not transmitted by the server; distribute matching image files to clients separately.

## Build verification

This environment does not have a Gradle executable or Gradle wrapper available, so a Forge compilation could not be run here. Run `gradle build` with JDK 17 and internet access before treating this milestone as a verified binary release. No compiled JAR is claimed in this source package.
