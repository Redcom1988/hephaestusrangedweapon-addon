# Hephaestus Ranged Weapons

An addon for **Hephaestus Tools 1.1.0 on Minecraft 1.21.1 / NeoForge**.
It ports the ranged weapon ideas from Tinkers Construct 3.12.1 (Minecraft 1.20.1 / Forge).

## Versions

- Minecraft: **1.21.1**
- NeoForge: **21.1.220 or newer**
- Hephaestus Tools: **1.1.0 or newer** (the 1.21.1 build)
- TitamLib: **1.0.3 or newer**
- Player Animation Library: **1.1.0 or newer** (1.1.6 is used for the build, 1.1.7 works)

Hephaestus Tools 1.1.0 for 1.21.1 does not have bow parts. This addon adds its own `bow_limb` and `bowstring` parts, casts, textures, and recipes.

## Items

| Item | Parts | Behaviour |
| --- | --- | --- |
| Shortbow | bow limb, tool handle, bowstring | Fast draw, lower damage. |
| Longbow | 2 bow limbs, tool handle, bowstring | Slow draw, high damage. Supports Ballista. |
| Crossbow | bow limb, tool handle, bowstring | Loads one shot, then fires on the next use. |
| Javelin | small blade, tool handle, bow limb, tool binding | Left click to stab. Hold right click to charge and throw. The thrown javelin drops as an item. |
| Shuriken | 2 arrow heads | Stackable to 16. Each throw uses one item. |
| Modular Arrow | arrow head, tool handle, fletching | Works in vanilla bows and in this addon's bows. The head adds bonus damage. |

New parts: `bow_limb`, `bowstring`, `arrow_head`, and `fletching`. Each has a cast and casting/melting recipes.

## Upgrades

- `power` (max 5): +0.5 base projectile damage per level.
- `quick_draw` (max 3): +25% draw and load speed per level. It also speeds up the javelin throw.
- `multishot` (max 1): fires three projectiles in a spread and uses three ammo.
- `bulk_quiver` (max 3): adds 2 quiver slots of 64 arrows per level. Used after your inventory arrows run out.
- `trick_quiver` (max 1): adds three quiver slots of 32 arrows each.
- `ballista` (max 1): a longbow fires the tool in your other hand. It deals 3 durability damage to that tool. Longbow only.
- `reclaim` (max 1): thrown shurikens, arrows, and javelins drop as indestructible items after hitting an entity. The Netherite upgrade also enables this.

### Quiver controls

- **Open the quiver:** sneak and use the bow or crossbow, or sneak and attack an entity.
- **Load:** put arrows into the quiver slots. Bulk Quiver gives 2 slots of 64 per level. Trick Quiver gives 3 slots of 32.
- **Trick Quiver select:** attack an entity to cycle the three slots and the off state.
- **Fire:** use the bow or crossbow normally. The trick quiver uses its selected slot first, then your inventory, then the bulk quiver.

Built-in Hephaestus Tools upgrades and material stats also apply.
`Sharpness` adds melee damage, which feeds the projectile damage formula. `Flame` sets fired projectiles on fire.
Quiver and Ballista upgrades use the normal `COMBAT` role. Other combat tools can take them, but only bows, crossbows, and the longbow use their effects.

## Ammo and recovery

Shurikens and Modular Arrows use the Tinkers 1.12 ammo model: stack size 1, durability is ammo, and 10 durability is spent per throw or shot.
The arrow or shuriken stays in your inventory or quiver and becomes broken at 0 durability. Repair it at the Hephaestus tables.
A paid shot creates an impact projectile with 10 durability (1 ammo). It sticks in a block or drops, and can be picked up.
A shot that costs no durability, such as a creative or indestructible shot, creates a non-pickup projectile copy so it cannot duplicate items.
Javelins are reusable durability weapons. They stick in blocks and can be picked up.

Quiver slots hold normal arrows in stacks of 64 (Bulk) or 32 (Trick). Modular Arrows take 1 slot each.
`reclaim` makes projectiles that would be lost on an entity hit drop as indestructible items. It does not restore durability.

## Levelling

Ranged hits with this addon's bows, crossbows, javelins, and shurikens give Hephaestus Tools XP.
The hit gives `max(1, damage dealt / 3)` XP, the same formula as melee hits in Hephaestus Tools.
A ranged kill gives +5 XP, the same flat kill bonus as melee kills.
XP does not depend on the killed mob's max health.

## Rendering

Tools use a Hephaestus-style custom item renderer (`RangedToolRenderer`). It draws the registered grayscale layers and tints them by material color. The renderer also swaps in pulling limb and string layers, adds a nocked arrow while a bow is drawn, and adds an arrow to a loaded crossbow. The nocked arrow uses the ammo head material color.

## Not ported yet

- Throwing axe and fishing rod.
- Firing a tool from the quiver with Ballista. This version uses the tool in your other hand.
- Ranged-only modifiers: freezing, impaling, punch, scope, sinistral, crystalline, holy, and bouncing arrows.
- Tinkers' exact material stat types for limbs, grips, shafts, and fletching.
- Entity modifiers on projectiles.
- Modifier overlay textures on item models.

## Build

Hephaestus Tools from the `1.21/main` branch must be in your local Maven repository first:

```bash
cd ../hephaestustools
git checkout 1.21/main
./gradlew publishToMavenLocal
cd ../hephaestusrangedweapons
./gradlew build
```

The built jar is in `build/libs/`:

`hephaestus_ranged_weapons-neoforge-1.21.1-0.1.0.jar`

## Assets and licence

Code is MIT licensed. See `LICENSE`.

Textures and code behaviour are adapted from **Tinkers Construct 3** (1.20.1) and **Tinkers Construct 2** (1.12), both under the MIT License.
See `THIRD_PARTY_NOTICES.md` for the full file list and attributions.
See `LICENSE-TinkersConstruct.txt` (Tinkers Construct 3, Copyright (c) 2022 SlimeKnights) and `LICENSE-TinkersConstruct-1.12.txt` (Tinkers Construct 2, Copyright SlimeKnights and contributors).

- `shortbow` limb and pull textures combine the Tinkers longbow top and bottom limb textures.
- `longbow`, `crossbow`, `javelin`, `shuriken`, and `arrow` layers use the matching Tinkers textures.
- Upgrade icons use Tinkers Construct 3 textures.
- Shuriken blade layers `blade`, `blade2`, `blade3`, `blade4` use Tinkers Construct 2 shuriken textures.
- Bow limb, bowstring, arrow head, and fletching shapes use Tinkers part shapes.
- Bow limb and arrow head casts are generated in the Hephaestus Tools cast style: a copper cast body with the matching part shape cut out.
- Bowstring and fletching are part-builder parts only. They have material rules and no casts.
- Arrow head accepts structural materials. Bow limbs accept structural materials. Bowstrings accept string, leather, and flexible materials. Fletching accepts feather, leaf, paper, wool, leather, bone, wood, and similar light materials.

Material tinting is done at runtime by Hephaestus Tools. The textures stay grayscale.
