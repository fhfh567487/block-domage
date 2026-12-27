# Damager Block

Fabric mod for Minecraft Java 1.21.11.

## First playable version
- Adds a craftable **Блок Дамагер**.
- Uses a crying obsidian block texture.
- Every second scans for the nearest hostile mob in roughly a 2-block radius.
- Deals 4 damage points (2 hearts) and emits critical-hit particles.
- The logic runs on the world/server side and works in singleplayer.

Crafting: obsidian around a nether star, with a diamond block in the center.

## Build
GitHub Actions builds the mod automatically on every push. Download the
`damager-block-fabric-1.21.11` artifact from the Actions run.

This is the first gameplay foundation. A custom menu, sword slot, stored
loot/XP, and statistics are not included yet.
