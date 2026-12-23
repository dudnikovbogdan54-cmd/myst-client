# Alox Visuals

Client-side visual Fabric mod for Minecraft Java 1.21.11 and Java 21.

Alox Visuals is designed mobile-first for Android launchers, including MojoLauncher. Compatibility must still be verified on each device and renderer combination; a successful desktop build is not proof of Android runtime compatibility.

## Features

- HUD: watermark, FPS, coordinates, server ping, Target HUD, direction and speed.
- Visuals: custom crosshair, FullBright, Jump Circles, Trails and China Hat.
- Marks: persistent 3D waypoints with names, colors, dimensions and distance labels.
- Utilities: hold C for temporary zoom; configurable module keybinds.
- Streamer Mode: local aliases in the TAB list.
- ClickGUI: compact dark interface, violet-blue accents, module search and touch-friendly controls.
- HUD Editor: move HUD panels and save their positions.

Only client-side visual presentation is changed. The mod does not change server gameplay state.

## Controls

- Right Shift — open Alox Visuals.
- K — open Alox Visuals.
- /aloxgui — open the menu.
- /mystgui — legacy command alias.
- B — add a waypoint at the current position.
- C (hold) — temporary zoom when enabled.

## Configuration migration

The legacy technical mod id and resource namespace mystclient are intentionally retained to avoid breaking existing installations and resource lookups.

On first launch, settings are read from the old files when the new files do not exist, then copied to the new names:

- mystclient.json → aloxvisuals.json
- mystclient-streamer.json → aloxvisuals-streamer.json
- mystclient_waypoints.json → aloxvisuals_waypoints.json

Legacy files are left untouched as a safety backup. New saves go to the Alox Visuals filenames.

## Compatibility

- Minecraft Java 1.21.11
- Fabric Loader 0.19.5+
- Fabric API for 1.21.11
- Java 21 runtime

The build uses JDK 25 for Loom and compiles Java 21 bytecode. Android 15 / MojoLauncher / LTW / OpenGL ES / Zink require in-game device testing.

## Build

Run ./gradlew build.

The release JAR is written to build/libs/Alox-Visuals-<version>.jar. GitHub Actions also builds on pushes to main and codex/** branches.

## Technical compatibility note

The resource namespace, Fabric mod id, entrypoint package and mixin package remain legacy identifiers for this migration. They are implementation identifiers, not user-facing branding.

## Current build request

This commit refreshes the project documentation and triggers the existing GitHub Actions build pipeline. The CI artifact is the authoritative compiled JAR for this revision.
