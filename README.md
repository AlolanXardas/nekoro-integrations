# Nekoro Integrations

Integrations between Cobblemon, Create, MineColonies and cooking mods, in one mod instead of many small addons.
Every part works only when its mods are installed.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/nekoro-i)

## Features

- Crops, flour and dough of different mods share the same tags.
- Duplicate crops of cooking mods turn into one main version in the crafting grid, and JEI hides the duplicates.
- Cooking pot recipes of Farmer's Delight work in the Cobblemon campfire pot, and the other way around.
- Create mills grain into flour, mixes dough, cuts like a Farmer's Delight knife, compacts blaze powder into blaze
  rods and mixes Poke Balls.
- The Create saw fells whole Dynamic Trees trees, with their own drops.
- A Slugma or Magcargo can heat a Blaze Burner, and you can take it back out.
- Cobblemon food used on your Pokemon feeds it instead of opening the party screen.
- Jade shows the catch chance of wild Pokemon and details of MineColonies buildings and colonists.
- Some parts are not in every loader yet.

## Versions

| Minecraft | Loaders |
|---|---|
| 1.21.1 | NeoForge, Fabric |

## Building

`source/build-all.ps1` builds both loaders into `release/<number>`. The NeoForge build compiles against jars of
other mods in `source/neoforge-1.21.1/libs`, which are not in this repository (Jade, Cobblemon with kotlin-stdlib,
MineColonies, Structurize, BlockUI, Domum Ornamentum, JEI, Create and Dynamic Trees from their own download pages).

## License

MIT.
The Create saw on Dynamic Trees is based on Dynamic Trees - Create by PixellCubed, under the MIT License.
