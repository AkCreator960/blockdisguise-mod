# Block Disguise Mod (Minecraft Forge 1.20.1)

A lightweight Forge 1.20.1 mod that lets you copy the visual appearance (BlockState) of any full block and apply it onto **any vanilla or modded block** (including TileEntities/BlockEntities like Armourer's Workshop Hologram Projectors) without breaking their functionality.

## How to Use In-Game
1. Obtain the **Block Disguiser** item (found in the **Tools & Utilities** creative tab, or via `/give @s blockdisguise:disguiser`).
2. **Shift + Right-Click** on any block to copy its appearance.
3. **Right-Click** on any target block (e.g. a Hologram Projector, chest, furnace, or machine) to disguise it with the copied texture!
4. **Shift + Right-Click** the disguised block (or break it) to clear the disguise.

---

## How to Compile into a `.jar` File
1. Make sure you have **Java 17 (JDK 17)** installed (`java -version` should show version 17).
2. Download the official **Minecraft Forge 1.20.1 MDK** from [files.minecraftforge.net](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html).
3. Extract the Forge MDK into a folder, **delete its `src/` folder**, and copy everything from this zip (`build.gradle`, `gradle.properties`, `settings.gradle`, `src/`) into that MDK folder, overwriting the existing files.
4. Open a terminal / Command Prompt in that folder and run:
   - **Windows:** `gradlew.bat build`
   - **Mac / Linux:** `./gradlew build`
5. Once complete, grab your compiled mod from:
   `build/libs/blockdisguise-1.0.0.jar`
6. Drop `blockdisguise-1.0.0.jar` into your Minecraft `.minecraft/mods/` folder!
