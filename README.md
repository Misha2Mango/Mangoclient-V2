# Mango Client (Fabric, Minecraft 1.21.11)

Client-side utility mod for your own single player worlds.

## Build
Requires JDK 21.

    ./gradlew build          (Windows: gradlew.bat build)

The jar ends up in `build/libs/mango-client-1.0.0.jar` (not the `-sources` one).
Drop it in your `.minecraft/mods` folder next to Fabric API for 1.21.11.

## Use
Right Shift (in a world) opens the menu.
Left-click a card to toggle, right-click for options and keybind.
Config (keybinds + settings) is saved to `config/mangoclient.json`.

## Notes
- Boat fly: Space = up, Ctrl (sprint key) = down. Sneak would dismount you.
- Fly "Creative" mode works through the integrated server; use "Velocity" if it ever misbehaves.
- BaseFinder is a heuristic (villages can score high). Raise Min Score to cut noise.
