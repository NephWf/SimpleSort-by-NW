# Simple Sort (SimpleSort by NW)

A client-side Fabric mod for Minecraft 26.4 that sorts chests, barrels, shulker boxes and your inventory with one key or one button. Works on vanilla servers.

- **Y** (rebindable) or the funnel button sorts the open container or your inventory.
- **Up-arrow button** (left of the sort button, only in chest, barrel and shulker box screens) quick-deposits everything from your main inventory and hotbar that the container already has. It never touches the held item, armor or the offhand, and never moves bundles. Matching is by item type.
- **Sorted by category first, alphabetically inside each category:** wood, earth, stone, ores and resources, colored blocks, tools, weapons and armor, food, redstone and transport, plants, mob drops, brewing, functional blocks, misc, spawn eggs.
- **Bundle-safe:** a normal click would make a bundle swallow the item, so every move that involves a bundle goes through a hotbar swap, and no item ends up inside a bundle.

![Quick-deposit and sort button icons](docs/icons-preview.png)

**Requirements:** Minecraft 26.4, Fabric Loader 0.19.5+, Fabric API, Java 25.

## Building

```
./gradlew build
```
The jar is written to `build/libs/`.

## License

GPL-3.0-or-later. See [LICENSE](LICENSE).
