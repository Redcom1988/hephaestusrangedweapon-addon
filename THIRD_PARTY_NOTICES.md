# Third-party notices

This project contains assets and code adapted from Tinkers' Construct.
Both the Tinkers' Construct 2 (1.12) and Tinkers' Construct 3 (1.20.1) sources are used under the MIT License.

## Tinkers' Construct 3 (Minecraft 1.20.1)

- Project: Tinkers' Construct 3
- Upstream: https://github.com/SlimeKnights/TinkersConstruct (branch `1.20.1`)
- Copyright: Copyright (c) 2022 SlimeKnights
- License: MIT. Full text in `LICENSE-TinkersConstruct.txt`.

### Textures used or adapted

- Longbow: `limb_top`, `limb_bottom`, `grip`, `bowstring`, `arrow_1`, `arrow_2`, `arrow_3`.
- Crossbow: `limb`, `body`, `bowstring`, `arrow`.
- Javelin: `head`, `handle`, `guard`, `grip`.
- Arrow: `arrow_head`, `arrow_shaft`, `arrow_feather`.
- Part and cast shapes: `bow_limb`, `bowstring`, `fletching`.
- Upgrade icons: `power`, `quick_charge`, `multishot`, `bulk_quiver`, `trick_quiver`, `ballista`, `returning`.

Adaptations:

- The shortbow limb and pulling textures combine the Tinkers longbow top and bottom limbs.
- Bow limb, bowstring, arrow head, and fletching parts are redrawn as grayscale material-tinted parts from the Tinkers shapes.
- Bow limb and arrow head casts are generated in the Hephaestus Tools cast style from the Tinkers cast shapes.

### Code and behavior referenced

- Tool model ammo display and pull states (`ToolModel`, `AbstractToolItemModelProvider`).
- Modular projectile entities (`ModifiableArrow`, `ThrownShuriken`, `ThrownTool`).
- Aligned projectile renderers (`ThrownToolRenderer`, `ThrownShurikenRenderer`).
- Quiver storage and selection modules (`QuiverInventoryModule`, `BulkQuiverModule`, `TrickQuiverModule`).
- Reclaim and indestructible item entity behavior.

## Tinkers' Construct 2 (Minecraft 1.12)

- Project: Tinkers' Construct 2
- Upstream: https://github.com/SlimeKnights/TinkersConstruct (branch `1.12`)
- Copyright: SlimeKnights and contributors
- License: MIT. The upstream 1.12 branch states in its README: "Code, Textures and binaries are licensed under the MIT License." Full text in `LICENSE-TinkersConstruct-1.12.txt`.

### Textures used

- `shuriken.png`, `shuriken2.png`, `shuriken3.png`, `shuriken4.png`, used as the four shuriken blade layers.

### Code and behavior referenced

- `ProjectileCore`: durability-as-ammo model. Current ammo is durability divided by 10; each throw costs 10 durability; the item breaks at 0 ammo.
- `Shuriken`: four knife-blade parts and four model layers.
- `getProjectileStack`: fired projectile carries 1 ammo; a shot that costs no durability gives a 0-ammo projectile copy to prevent duplication.
- `RenderShuriken`: scale, roll, horizontal rotation, and spin behavior.

## Full MIT License text (Tinkers' Construct 3)

```text
MIT License

Copyright (c) 2022 SlimeKnights

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
