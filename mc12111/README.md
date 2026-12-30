# Порт «Бори» на Minecraft 1.21.11 (Fabric)

Статус: **собирается и запускается на сервере** (Fabric 1.21.11, Yarn
`1.21.11+build.6`, Fabric Loader `0.20.1`, Fabric API `0.141.4+1.21.11`,
Loom `1.15.5`, Gradle 9.3.1, Java 21).

## Сборка

```bash
cd mc12111
./gradlew build
```

Готовый JAR: `build/libs/mcfriend-1.21.11-1.5.36.jar`.
Проверка: `unzip -t` — OK, 769 классов, `fabric.mod.json` с
`minecraft: 1.21.11` и entrypoint'ами, 18 common + 2 client миксина,
`pack.mcmeta` для 1.21.11 (`pack_format: 75`, `min_format: [75,0]`,
`max_format: [94,1]`, `supported_formats: [75,94]`).

## Что сделано при переносе с 1.21.1

- Переименования сущностей 1.21.11: `getWorld()` → `getEntityWorld()`,
  `getPos()` → `getEntityPos()`, новые сигнатуры `teleport`, `damage`,
  `dropStack`, `tryAttack`, `getEnvironmentAttributes` — через
  `compat/ApiCompat`.
- Предметы: удалённые `ToolItem`/`ArmorItem`/`SwordItem`/`PickaxeItem`
  заменены компонентами и тегами (`compat/ItemCompat`). В 1.21.11
  `Item.Settings` требует `registryKey` до создания предмета — добавлен
  `ItemCompat.settings(id)`.
- NBT/данные: `Optional`-геттеры, `NbtCompat`, `PersistentCompat`
  (`PersistentStateType` + `Codec`), `TrackedCompat` (свой NBT-обработчик
  `DataTracker`).
- Клиент: рендереры переведены на render-state API (`McFriendRenderState`),
  GUI — на `Matrix3x2fStack`/`RenderPipelines` (`compat/GuiPose`,
  `compat/ClientCompat`), новые сигнатуры скриншотов и звуков,
  `RecordingVertexConsumer` вместо старого буфера вершин.
- Миксины: исправлены дескрипторы под 1.21.11 (`ServerLevelToWindow`,
  `BiomeForced`, `ChunkBlockChange`), `OrbAccess` → `@Invoker("setValue")`,
  `FallingBlockAccess` → `@Accessor("blockState")`. `ModelHeads` не
  перенесён (в 1.21.11 другая модель головы).

## Известные отличия/заглушки

- `client/okno/КамераБори.java` — совместимая заглушка вместо старого
  3D-обзора на `VertexBuffer` + кастомном шейдере: используется
  `InventoryScreen.drawEntity` (тот же fallback, что уже был в
  `ОкноБориScreen`).
- FBO-эффекты затемнения/плавного фона в `MineScreen`, `FightScreen`,
  `ОкноБориScreen` упрощены до обычной отрисовки.
- Проверен только серверный запуск; клиентская часть (рендер, экраны,
  миксины клиента) в игре не тестировалась.

## Проверка запуска

Настоящий Fabric-сервер 1.21.11 (fabric-loader 0.20.1 + fabric-api
0.141.4+1.21.11, Java 21): мод загрузился, миксины применились, мир
стартовал (`Done`), ошибок `pack metadata` и тика мира нет.
