# VoidClient 0.2 — Fabric / Minecraft 1.21.11

Java 21 client-side starter with a dark purple/black ClickGUI and persistent profile switching.

## Profiles
- `PvP`: preset for a compact HUD / crosshair / name-tag layout.
- `BaseFinder`: preset for exploration UI toggles and loaded-data-oriented tools.
- Click **Save** to persist the currently selected profile. Toggling a module also saves it.
- Profiles are stored at `.minecraft/config/voidclient/<profile>.json`; active profile is stored in `active-profile.txt`.

## Controls
- Right Shift: open GUI
- Escape: close GUI
- Left click: choose category, switch profile, toggle module
- Mouse wheel: scroll modules

## Build
Java 25 (for Gradle; the mod itself targets Java 21). Gradle wrapper is included.

```bash
./gradlew build        # Windows: gradlew.bat build
```
Or push to GitHub: the workflow builds it and offers the JAR under Actions > Artifacts.
Install `build/libs/voidclient-0.2.0.jar` (not `-sources`) together with Fabric API.

## Important implementation status
The module list is registered for the GUI and profile system. Most entries remain placeholders and do not implement their named behavior. This project intentionally does not implement automated combat, aim/trigger automation, reach changes, server evasion, hidden-player tracking, or discovery of unloaded/hidden chunks. `ChunkFinder` and related exploration entries are placeholders pending a legitimate loaded-world map/marker implementation. Use on worlds/servers where client mods are permitted.

The build has not been run in this environment; verify with the Gradle commands above.
