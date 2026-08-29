# Icetimize

A client-side Fabric optimization mod for **Minecraft 1.21.11**. Press **U** in game to open the settings menu (rebindable in Controls under the "Icetimize" category).

## Features (all toggleable in the U menu)

**IceView — extended render distance (Bobby-lite)**
- Raises the effective render distance past the vanilla 32-chunk cap (up to 64).
- "Keep explored chunks": chunks the server unloads stay visible as long as they're within your IceView distance, so terrain you've already explored keeps rendering far beyond the server's view distance. Lightweight — chunks are kept in memory only (no disk cache), and are dropped when you move far away, switch dimension, or disconnect.
- On servers that allow a high view distance, the mod also requests more chunks from the server automatically.

**FPS optimizations**
- Entity culling: skip rendering entities beyond a configurable distance (players are never culled).
- Particle culling: far-away particles are never spawned.
- Dynamic FPS: drops the FPS cap while the game window is unfocused, and restores it when you tab back in.
- Quick toggle for entity shadows.

**Ping / latency**
- Low-latency network mode: applies TCP_NODELAY and a low-delay IP TOS flag to the server connection to reduce packet batching jitter. (Honest note: no client mod can lower the physical distance to a server — this trims milliseconds of jitter, not your base ping.)

## Getting the jar

### Option A — GitHub Actions (no tools needed)
1. Create a new GitHub repository and upload this whole folder.
2. GitHub automatically runs the included workflow (`.github/workflows/build.yml`).
3. Open the repo's **Actions** tab → latest run → download the **Icetimize** artifact. The mod jar is inside.

### Option B — Build locally
1. Install a JDK 21 (e.g. Temurin) and Gradle 9+ (or just open the folder in IntelliJ IDEA, which handles Gradle for you).
2. Run `gradle build` in this folder.
3. The jar is in `build/libs/icetimize-1.0.0.jar` (ignore the `-sources` jar).

## Installing (Modrinth App or any launcher)

1. In the Modrinth App, create a profile: Minecraft **1.21.11**, loader **Fabric**.
2. Add **Fabric API** to the profile (from Modrinth).
3. Drop `icetimize-1.0.0.jar` into the profile's `mods` folder (Modrinth App: profile → ⋯ → Open folder → mods).
4. Launch, join a world, press **U**.

Works the same for the vanilla launcher with Fabric Loader installed, Prism, etc. — just put the jar plus Fabric API in the `mods` folder.

## Notes
- Client-side only; safe to join servers (it doesn't touch gameplay, only rendering/network settings on your side).
- Higher IceView distances use more RAM. If you allocate 4 GB or less, stay around 32–40 chunks.
- Config file: `config/icetimize.json` (auto-created).
- Version pins used: Fabric Loader 0.19.3, Fabric API 0.141.6+1.21.11, Mojang mappings for 1.21.11, Loom 1.17.20.
