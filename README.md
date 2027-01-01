<p align="center">
  <img alt="Unchanged World" src="docs/banner.png">
</p>

- **Default 1.6.4** generates the world exactly as Minecraft 1.6.4 did.
- **Large Biomes 1.6.4** generates the 1.6.4 Large Biomes world type.
- **Integrated 1.6.4** customizable world gen in which you can mix 1.6.4 and 1.7 world gen.

## Requirements
- [UniMixins](https://www.curseforge.com/minecraft/mc-mods/unimixins)

## How to use

**World Type** in the world creation menu has three new options: *Default 1.6.4*, *Large Biomes 1.6.4* and *Integrated 1.6.4*.

On a server, set `level-type=default_1_6_4`, `level-type=large_1_6_4` or `level-type=integrated_1_6_4` in `server.properties` before the world is created.

## Configuration

Integrated 1.6.4 is configured in `config/unchangedworld.cfg`. Changes only affect newly generated chunks.

- **Generator**: biome layout from 1.6.4, 1.7.10, 1.1 or Beta 1.8, terrain, biome heights from 1.6.4, 1.1 or Beta 1.8, amplified terrain, caves, ravines, lighting, climate, surface rules, animal spawns, dungeons, mineshafts, stronghold biomes and chest books.
- **Biomes**: biome size from 0.5x to 8x, modded biomes, how common each vanilla biome is, the weight of the vanilla biomes against modded ones, climate zones and how common each one is, the 1.7.10 biomes and their deep ocean islands.
- **Surface**: gravel sea floors, deeper sandstone and stone patches on extreme hills.
- **Decoration**: each 1.7.10 plant feature on or off and the 1.6.4 jungle vines.
- **Trees**: 1.7.10 tree selection for forests, extreme hills, ice plains and jungles.

## Mod compatibility

- Compatible with Modded biomes.
- Compatible with Colored Lights (RPLE).
- Compatible with EndlessIDs.
- Compatible with Climate Control.
- Compatible with Highlands.
- If you use Biomes O' Plenty, open config/biomesoplenty/biomegen.cfg and set every line under "vanilla biomes to override" to false, otherwise BoP replaces the vanilla biomes with its own versions. If you are okay with this, then just leave it.

