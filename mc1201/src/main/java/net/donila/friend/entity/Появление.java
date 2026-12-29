/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.entity.МирЗагружен;
import net.donila.friend.item.ModItems;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Язык;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Уход;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.PersistentState;
import net.minecraft.world.ServerWorldAccess;
import java.util.List;
import net.minecraft.world.World;

public final class Появление
extends PersistentState {
    private static final String ИМЯ = "mcfriend_borya_appeared";
    private static final long ПЕРВЫЕ_ДНИ = 1L;
    public static boolean первыеДниНаСтенде;
    private static final boolean СТЕНД;
    private static final long НОВЫЙ_МИР = 1200L;
    private boolean решено;
    private final Map<String, String> владельцы = new HashMap<String, String>();
    private final Map<String, Long> ждалБорю = new HashMap<String, Long>();
    private static final Set<UUID> ЗАГРУЖЕНЫ;

    public static boolean первыеДни(World мир) {
        return (!СТЕНД || первыеДниНаСтенде) && мир.getTimeOfDay() / 24000L < 1L;
    }

    private Появление() {
    }

    private static Появление load(NbtCompound тег) {
        NbtCompound карта;
        Появление память = new Появление();
        память.решено = тег.getBoolean("решено");
        if (тег.contains("Хозяева")) {
            карта = тег.getCompound("Хозяева");
            for (String ключ : карта.getKeys()) {
                память.владельцы.put(ключ, карта.getString(ключ));
            }
        }
        if (тег.contains("ЖдалБорю")) {
            карта = тег.getCompound("ЖдалБорю");
            for (String ключ : карта.getKeys()) {
                память.ждалБорю.put(ключ, карта.getLong(ключ));
            }
        }
        return память;
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("решено", this.решено);
        NbtCompound карта = new NbtCompound();
        for (Map.Entry<String, String> e : this.владельцы.entrySet()) {
            карта.putString(e.getKey(), e.getValue());
        }
        nbt.put("Хозяева", (NbtElement)карта);
        NbtCompound ждал = new NbtCompound();
        for (Map.Entry<String, Long> e : this.ждалБорю.entrySet()) {
            ждал.putLong(e.getKey(), e.getValue().longValue());
        }
        nbt.put("ЖдалБорю", (NbtElement)ждал);
        return nbt;
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((связь, отправитель, сервер) -> {
            Язык.установить("ru_ru");
            if (Lines.нужноПеречитать()) {
                Lines.load();
            }
            Появление.вошёл(связь.getPlayer(), сервер);
            Появление.обновитьИмена(сервер);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((связь, сервер) -> {
            ЗАГРУЖЕНЫ.remove(связь.getPlayer().getUuid());
            Появление.обновитьИмена(сервер);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((старый, новый, жив) -> {
            if (!жив && новый != null) {
                Появление.послеСмерти(новый);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(МирЗагружен.TYPE, (знак, player, responseSender) -> player.server.execute(() -> Появление.загрузился(player)));
    }

    private static void послеСмерти(ServerPlayerEntity игрок) {
        MinecraftServer сервер = игрок.getServer();
        if (сервер == null || игрок.isSpectator() || Уход.ушёл((World)игрок.getServerWorld())) {
            return;
        }
        Появление память = Появление.память(сервер);
        if (Появление.ужеЕсть(игрок)) {
            return;
        }
        if (Появление.найтиПоХозяину(сервер, игрок.getUuid()) != null) {
            return;
        }
        ItemStack яйцо = new ItemStack((ItemConvertible)ModItems.BORYA_EGG);
        if (!игрок.getInventory().contains(яйцо)) {
            игрок.getInventory().insertStack(яйцо);
            игрок.sendMessage((Text)Text.literal((String)Язык.т("Боря: яйцо снова у тебя — можешь позвать меня.")), false);
            McFriend.LOGGER.info("Боря: яйцо возвращено после смерти игроку {}", игрок.getName().getString());
        }
    }

    public static void загрузился(ServerPlayerEntity игрок) {
        if (игрок != null) {
            ЗАГРУЖЕНЫ.add(игрок.getUuid());
        }
    }

    static boolean загружен(PlayerEntity игрок) {
        return ЗАГРУЖЕНЫ.contains(игрок.getUuid());
    }

    public static void поздороваться(BoryaEntity боря) {
        if (боря.здоровался()) {
            боря.поздороваться(false);
            return;
        }
        if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
            боря.поздороваться(false);
            return;
        }
        for (PlayerEntity игрок : боря.getWorld().getPlayers()) {
            if (!игрок.isAlive() || игрок.isSpectator() || !Появление.загружен(игрок) || !Teleport.наЭкране(игрок, боря) || !Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) continue;
            боря.здоровался(true);
            боря.поздороваться(false);
            McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
            return;
        }
    }

    private static Появление память(MinecraftServer сервер) {
        return (Появление)сервер.getOverworld().getPersistentStateManager().getOrCreate(Появление::load, Появление::new, ИМЯ);
    }

    private static BoryaEntity найти(MinecraftServer сервер, String uuid) {
        for (ServerWorld мир : сервер.getWorlds()) {
            Iterator iterator = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && uuid.equals(б.getUuid().toString())).iterator();
            if (!iterator.hasNext()) continue;
            BoryaEntity боря = (BoryaEntity)iterator.next();
            return боря;
        }
        return null;
    }

    private static BoryaEntity найтиПоХозяину(MinecraftServer сервер, UUID хозяин) {
        for (ServerWorld мир : сервер.getWorlds()) {
            Iterator iterator = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && хозяин.equals(б.хозяин())).iterator();
            if (!iterator.hasNext()) continue;
            BoryaEntity боря = (BoryaEntity)iterator.next();
            return боря;
        }
        return null;
    }

    private static UUID разобратьUuid(String значение) {
        if (значение == null || значение.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(значение);
        }
        catch (IllegalArgumentException беда) {
            return null;
        }
    }

    private static boolean записьЖива(MinecraftServer сервер, String uuid) {
        if (Появление.найти(сервер, uuid) != null) {
            return true;
        }
        UUID разобранный = Появление.разобратьUuid(uuid);
        return разобранный != null && OwnLoading.помнит(сервер, разобранный);
    }

    private static boolean снятьУстаревшуюЗапись(MinecraftServer сервер, Появление память, String ключ, String uuid) {
        boolean изменено;
        if (Появление.записьЖива(сервер, uuid)) {
            return false;
        }
        boolean bl = изменено = память.владельцы.remove(ключ) != null;
        if (память.ждалБорю.remove(ключ) != null) {
            изменено = true;
        }
        if (изменено) {
            память.markDirty();
            McFriend.LOGGER.info("Боря: запись о прежнем Боре устарела ({}) — снимаю", uuid);
        }
        return true;
    }

    public static boolean ужеЕсть(ServerPlayerEntity игрок) {
        MinecraftServer сервер = игрок.getServer();
        if (сервер == null) {
            return false;
        }
        Появление память = Появление.память(сервер);
        String ключ = игрок.getUuid().toString();
        String известный = память.владельцы.get(ключ);
        if (известный != null && !Появление.снятьУстаревшуюЗапись(сервер, память, ключ, известный)) {
            return true;
        }
        BoryaEntity свой = Появление.найтиПоХозяину(сервер, игрок.getUuid());
        if (свой != null) {
            String uuid = свой.getUuid().toString();
            if (!uuid.equals(память.владельцы.get(ключ))) {
                память.владельцы.put(ключ, uuid);
                память.ждалБорю.remove(ключ);
                память.markDirty();
            }
            return true;
        }
        return false;
    }

    private static void вошёл(ServerPlayerEntity игрок, MinecraftServer сервер) {
        Object боря;
        ЗАГРУЖЕНЫ.remove(игрок.getUuid());
        if (System.getProperty("fabric-api.gametest") != null || игрок.isSpectator()) {
            return;
        }
        ServerWorld мир = игрок.getServerWorld();
        if (Уход.ушёл((World)мир)) {
            return;
        }
        Появление память = Появление.память(сервер);
        String ключ = игрок.getUuid().toString();
        String известный = память.владельцы.get(ключ);
        if (известный != null) {
            боря = Появление.найти(сервер, известный);
            if (боря != null) {
                ((BoryaEntity)боря).хозяин(игрок.getUuid());
                Появление.назвать((BoryaEntity)боря, игрок);
                if (((BoryaEntity)боря).getWorld() == мир) {
                    ((BoryaEntity)боря).поздороваться(true);
                }
                память.ждалБорю.remove(ключ);
                память.markDirty();
                return;
            }
            if (!Появление.снятьУстаревшуюЗапись(сервер, память, ключ, известный)) {
                Long с = память.ждалБорю.get(ключ);
                if (с == null) {
                    память.ждалБорю.put(ключ, сервер.getOverworld().getTime());
                    память.markDirty();
                }
                return;
            }
        }
        List<? extends BoryaEntity> свободные = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.хозяин() == null && б.squaredDistanceTo((Entity)игрок) <= 4096.0);
        if (!свободные.isEmpty()) {
            BoryaEntity боря2 = свободные.get(0);
            боря2.хозяин(игрок.getUuid());
            память.владельцы.put(ключ, боря2.getUuid().toString());
            память.ждалБорю.remove(ключ);
            память.markDirty();
            Появление.назвать(боря2, игрок);
            боря2.поздороваться(true);
            return;
        }
        BoryaEntity свой = Появление.найтиПоХозяину(сервер, игрок.getUuid());
        if (свой != null) {
            память.владельцы.put(ключ, свой.getUuid().toString());
            память.ждалБорю.remove(ключ);
            память.markDirty();
            return;
        }
        if (!ДругойМир.верхний((World)мир)) {
            return;
        }
        ItemStack яйцо = new ItemStack((ItemConvertible)ModItems.BORYA_EGG);
        if (!игрок.getInventory().contains(яйцо)) {
            игрок.getInventory().insertStack(яйцо);
            игрок.sendMessage((Text)Text.literal((String)Язык.т("Боря: решишь позвать меня — используй яйцо Бори.")), false);
            McFriend.LOGGER.info("Боря: выдано яйцо игроку {}", игрок.getName().getString());
        }
    }

    public static BoryaEntity вернуть(ServerPlayerEntity игрок) {
        BoryaEntity боря;
        if (игрок == null || игрок.isSpectator()) {
            return null;
        }
        MinecraftServer сервер = игрок.getServer();
        if (сервер == null) {
            return null;
        }
        ServerWorld мир = игрок.getServerWorld();
        if (!ДругойМир.верхний((World)мир)) {
            return null;
        }
        Появление память = Появление.память(сервер);
        String ключ = игрок.getUuid().toString();
        String известный = память.владельцы.get(ключ);
        BoryaEntity живой = Появление.найтиПоХозяину(сервер, игрок.getUuid());
        if (живой == null && известный != null && (живой = Появление.найти(сервер, известный)) == null) {
            UUID uuid = Появление.разобратьUuid(известный);
            if (uuid != null && OwnLoading.помнит(сервер, uuid)) {
                return null;
            }
            память.владельцы.remove(ключ);
            память.ждалБорю.remove(ключ);
            память.markDirty();
            известный = null;
        }
        if (живой != null) {
            Появление.закрепить(живой, игрок);
            return живой;
        }
        boolean свойБыл = известный != null;
        boolean оператор = сервер.getPlayerManager().isOperator(игрок.getGameProfile());
        ItemStack яйцо = new ItemStack((ItemConvertible)ModItems.BORYA_EGG);
        boolean естьЯйцо = игрок.getInventory().contains(яйцо);
        if (!(свойБыл || оператор || естьЯйцо)) {
            return null;
        }
        Уход.вернуть(мир);
        if (!свойБыл && !оператор) {
            Появление.забратьЯйцо(игрок);
        }
        if ((боря = Появление.появиться(игрок)) == null) {
            return null;
        }
        Появление.закрепить(боря, игрок);
        боря.поздороваться(true);
        return боря;
    }

    private static void забратьЯйцо(ServerPlayerEntity игрок) {
        for (int i = 0; i < игрок.getInventory().size(); ++i) {
            ItemStack стек = игрок.getInventory().getStack(i);
            if (!стек.isOf(ModItems.BORYA_EGG)) continue;
            стек.decrement(1);
            return;
        }
    }

    public static void забыть(BoryaEntity боря) {
        MinecraftServer сервер = боря.getServer();
        if (сервер == null) {
            return;
        }
        Появление память = Появление.память(сервер);
        String uuid = боря.getUuid().toString();
        boolean изменено = память.владельцы.entrySet().removeIf(запись -> uuid.equals(запись.getValue()));
        if (боря.хозяин() != null) {
            String хозяин = боря.хозяин().toString();
            if (uuid.equals(память.владельцы.get(хозяин))) {
                память.владельцы.remove(хозяин);
                изменено = true;
            }
            if (память.ждалБорю.remove(хозяин) != null) {
                изменено = true;
            }
        }
        if (изменено) {
            память.markDirty();
            McFriend.LOGGER.info("Боря: запись хозяина снята ({})", uuid);
            Появление.обновитьИмена(сервер);
        }
    }

    public static void закрепить(BoryaEntity боря, ServerPlayerEntity игрок) {
        боря.хозяин(игрок.getUuid());
        Появление память = Появление.память(игрок.getServer());
        память.владельцы.put(игрок.getUuid().toString(), боря.getUuid().toString());
        память.ждалБорю.remove(игрок.getUuid().toString());
        память.markDirty();
        Появление.назвать(боря, игрок);
        OwnLoading.держать(боря);
        Появление.обновитьИмена(игрок.getServer());
    }

    static void назвать(BoryaEntity боря, ServerPlayerEntity игрок) {
        if (!Появление.показыватьХозяина(игрок.getServer())) {
            боря.setCustomName(null);
            боря.setCustomNameVisible(false);
            return;
        }
        Formatting[] цвета = new Formatting[]{Formatting.GOLD, Formatting.YELLOW, Formatting.GREEN, Formatting.AQUA, Formatting.LIGHT_PURPLE, Formatting.RED, Formatting.BLUE, Formatting.DARK_GREEN};
        Formatting цвет = цвета[Math.abs(игрок.getUuid().hashCode()) % цвета.length];
        MutableText имя = Text.literal((String)(Язык.т("Боря") + " · " + игрок.getName().getString())).formatted(цвет);
        боря.setCustomName((Text)имя);
        боря.setCustomNameVisible(true);
        McFriend.LOGGER.info("Боря: закреплён за {} ({})", игрок.getName().getString(), имя.getString());
    }

    private static boolean показыватьХозяина(MinecraftServer сервер) {
        if (сервер == null) {
            return false;
        }
        if (сервер.isDedicated()) {
            return true;
        }
        return Появление.память((MinecraftServer)сервер).владельцы.size() > 1;
    }

    public static void обновитьИмена(MinecraftServer сервер) {
        if (сервер == null) {
            return;
        }
        for (ServerWorld мир : сервер.getWorlds()) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive())) {
                ServerPlayerEntity игрок;
                UUID хозяин = боря.хозяин();
                if (хозяин == null || (игрок = сервер.getPlayerManager().getPlayer(хозяин)) == null) continue;
                Появление.назвать(боря, игрок);
            }
        }
    }

    public static BoryaEntity появиться(ServerPlayerEntity игрок) {
        ServerWorld мир = игрок.getServerWorld();
        if (!ДругойМир.верхний((World)мир)) {
            McFriend.LOGGER.info("Боря: в {} не появляюсь — только в обычном мире", мир.getRegistryKey().getValue().getPath());
            return null;
        }
        if (Уход.ушёл((World)мир)) {
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
            return null;
        }
        BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.create((World)мир);
        if (боря == null) {
            return null;
        }
        боря.bag().setStack(27, КиркаХозяйки.новая());
        BlockPos я = игрок.getBlockPos();
        BlockPos место = Spots.near((BlockView)мир, Spots.of((World)мир), я, 1, 3, 3, 2, я, боря.getHeight());
        if (место == null) {
            место = Spots.near((BlockView)мир, Spots.of((World)мир), я, 0, 1, 2, 1, я, боря.getHeight());
        }
        Vec3d где = Vec3d.ofBottomCenter((Vec3i)(место != null ? место : я));
        float поворот = (float)(Math.atan2(игрок.getZ() - где.z, игрок.getX() - где.x) * 180.0 / Math.PI) - 90.0f;
        боря.refreshPositionAndAngles(где.x, где.y, где.z, поворот, 0.0f);
        боря.setHeadYaw(поворот);
        боря.initialize((ServerWorldAccess)мир, мир.getLocalDifficulty(боря.getBlockPos()), SpawnReason.COMMAND, null, null);
        if (!мир.spawnEntity((Entity)боря)) {
            McFriend.LOGGER.warn("Боря: мир не принял новую сущность рядом с {} ({})", игрок.getName().getString(), где);
            боря.discard();
            return null;
        }
        McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", боря.getBlockPos().toShortString());
        return боря;
    }

    static {
        СТЕНД = System.getProperty("fabric-api.gametest") != null;
        ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();
    }
}

