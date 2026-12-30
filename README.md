# Day Client (0.1.0, Minecraft 26.2, Fabric)

A PvP HUD client built for Bedwars. **Status: not yet compiled against Minecraft or tested in game.**

## Mods
FPS, CPS, Ping, Coordinates, Keystrokes, Armor Status, Potion Timers,
Bedwars Resources (iron, gold, diamond, emerald), Block Counter, Toggle Sprint.

Press **Right Shift** in game: click to switch mods on or off, drag widgets to move them.

## Build the jar (free, in a browser)
1. Create a new repository on github.com.
2. Unzip this project and upload everything into the repository.
3. Check that `.github/workflows/build.yml` is there (computers often hide folders starting with a dot).
   If it is missing, use "Add file > Create new file", type that path as the name and paste the contents.
4. Open the **Actions** tab. A green run has `day-client-jar` to download at the bottom.
   A red run means a compile error: copy the error text and send it to Claude.

## Install
1. Install Fabric Loader for 26.2 (0.19.3 or newer) from fabricmc.net.
2. Put Fabric API (26.2) and the Day Client jar (the one without `-sources`) in your `mods` folder.
3. Start the `fabric-loader-26.2` profile.

Servers have their own mod rules. Check them before joining.
