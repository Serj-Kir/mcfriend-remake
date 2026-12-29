# Порт «Бори» на Minecraft 1.20.1 (Fabric)

Статус: **собирается и запускается на сервере** (Fabric 1.20.1, Yarn
`1.20.1+build.10`, Fabric API `0.92.2+1.20.1`, Java 17 bytecode).

## Сборка

```bash
cd mc1201
../gradlew build
```

Готовый JAR: `build/libs/mcfriend-1.20.1-1.5.36.jar`.
Проверка: `unzip -t`, 763 класса, `pack.mcmeta` (`pack_format: 15`),
`fabric.mod.json` с `minecraft: 1.20.1`, `LICENSE_mcfriend`, refmap миксинов.

## Что сделано при переносе с 1.21.1

- Сеть: `FabricPacket`/`PacketType` (Fabric API 1.20.1), все пакеты
  переписаны с `write`/`read`/`прочитать`, включая окно Бори и заказ добычи.
- Интерфейсы: `DrawContext` 1.20.1, спрайты `Draw.спрайт/кусок/часть` поверх
  `DrawContext.drawTexture`; в `src/main/resources/assets/minecraft/textures/gui/sprites`
  добавлены спрайты, которых нет в 1.20.1; шейдер `okno_mir` получил
  обязательный для 1.20.1 список `attributes`.
- Данные/предметы: `ItemStack.writeNbt`/`fromNbt`, `ItemStack.damage(int, T, Consumer)`,
  `SimpleInventory.toNbtList/readNbtList`, аксессор `SimpleInventoryAccess`
  для `stacks`, `EnchantmentHelper`, `Enchantments.*` как `Enchantment`.
- Сущности/мир: `EntityDimensions.width/height` (поля), `EntityType.Builder.setDimensions`,
  `GameEvent` как обычный класс (слушатель `Ears` и `emitGameEvent`), `EntityAttributeModifier`
  на `String`/`UUID`, `StatusEffect` вместо `RegistryEntry`, `teleport(ServerWorld, ...)`,
  `World.getEntitiesByType` возвращает `List<? extends T>`, `NbtIo.writeCompressed(..., File)`.
- Атрибуты/эффекты: `PLAYER_MINING_EFFICIENCY`/`PLAYER_BLOCK_BREAK_SPEED`/
  `GENERIC_STEP_HEIGHT` заменены на расчёт скорости в `Breaking` и `0.6` / `getStepHeight`.
- Звуки: отсутствующие в 1.20.1 `BLOCK_VAULT_*` заменены на `BLOCK_CHEST_*`;
  `SoundEvents.*.value()` восстановлен там, где в 1.20.1 поле — `RegistryEntry.Reference`.
- Совместимость: `MatchException` заменён на `IllegalStateException`, снятие
  квалифицированных `case Foo.BAR` для Java 17.

## Известные отличия/заглушки

- `EntityType.BREEZE`, `Items.MACE`, зачарования `DENSITY`/`WIND_BURST`,
  `ParticleTypes.GUST`, `ENTITY_TYPE` теги `SENSITIVE_TO_*` в 1.20.1 отсутствуют;
  булава/порыв ветра недоступны, вместо тегов — проверки типов сущностей.
- Щит: `ADD_MULTIPLIED_TOTAL` заменён на `MULTIPLY_TOTAL`, `damageArmor`
  реализован поверх `ItemStack.damage(int, LivingEntity, Consumer)`.
- Клиентский запуск через `../gradlew runServer`/`runClient` в dev-режиме
  падает на кириллических именах классов (`UrlConversionException`) — это
  известная особенность Loom dev-запуска; тестировать нужно собранный JAR.
