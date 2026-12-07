# TRSGOKI CLIENT 1.21.1 - decompiled source

Decompiled from `TRSGOKI-CLIENT-1_21_1.jar` (mod id `trsgoki-client`, v1.0.3, package `dlindustries.vigillant.system`)
with Vineflower 1.11.1, then renamed from Fabric intermediary (`class_310`, `method_1551`) to Yarn 1.21.1 names.

## Layout
- `src/main/java`      - all 158 classes (event system, modules, GUI, mixins)
- `src/main/resources` - fabric.mod.json, client.mixins.json, assets

## Using it
1. Generate a fresh Fabric template for Minecraft 1.21.1 at https://fabricmc.net/develop (Yarn mappings, Fabric API).
2. Copy `src/main/java/dlindustries` and the contents of `src/main/resources` into the template (keep the template's build files).
3. Build with `./gradlew build`.

## Known rough edges (decompiler output, not tested to compile)
- 72 enum constants and 4 methods could not be named offline and are still `field_NNNN` / `method_NNNN`
  (e.g. `Type.field_1331`, `Direction.field_11033`). Look them up in Yarn and rename; the compiler will point to each one.
- Local variables are `var1`, `var2`... and some lambdas/switches are restructured, as always with decompiled code.
- Mixin target strings were renamed to Yarn names too, which is what you want in a dev environment.
- `client.mixins.json` had its `refmap` line removed; Loom generates a new one.
