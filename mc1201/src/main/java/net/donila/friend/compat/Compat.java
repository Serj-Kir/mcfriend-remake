/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class Compat {
    private static final List<String> МОДЫ = List.of("tacz", "create", "smart_npc", "sophisticatedbackpacks", "aeronautics", "valkyrienskies");
    private static final Map<String, Boolean> ЕСТЬ = new ConcurrentHashMap<String, Boolean>();
    private static boolean проверено;
    private static final Map<Block, String> ПУТЬ_БЛОКА;
    private static final Set<String> ОПАСНЫЕ_БЛОКИ;
    private static final List<String> ЧАСТИ_МЕХАНИЗМА;
    private static final Set<String> ОБОРУДОВАНИЕ_CREATE;
    private static final Set<String> ЦЕННОЕ_CREATE;
    private static volatile Class<?> КЛАСС_НПС;
    private static volatile boolean КЛАСС_НПС_ИСКАЛИ;
    private static volatile МетодыНпс МЕТОДЫ_НПС;
    private static volatile boolean МЕТОДЫ_НПС_ИСКАЛИ;
    private static final Map<World, СнимокNpc> СНИМКИ_НПС;
    private static final Map<BoryaEntity, Long> ЛОГ_НПС;

    public static boolean включён() {
        return Settings.get().compatMods;
    }

    public static boolean установлен(String id) {
        return ЕСТЬ.computeIfAbsent(id, Compat::найтиПоId);
    }

    private static boolean найтиПоId(String id) {
        try {
            Class<?> ф = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object инст = ф.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            return (Boolean)инст.getClass().getMethod("isModLoaded", String.class).invoke(инст, id);
        }
        catch (Throwable throwable) {
            for (String имя : List.of("net.neoforged.fml.ModList", "net.minecraftforge.fml.ModList")) {
                try {
                    Class<?> к = Class.forName(имя);
                    Object список = к.getMethod("get", new Class[0]).invoke(null, new Object[0]);
                    return (Boolean)список.getClass().getMethod("isLoaded", String.class).invoke(список, id);
                }
                catch (Throwable throwable2) {
                }
            }
            return false;
        }
    }

    public static boolean createУстановлен() {
        return Compat.включён() && Compat.установлен("create");
    }

    public static boolean нуженПростойФон() {
        return Compat.установлен("sodium") || Compat.установлен("iris") || Compat.установлен("embeddium") || Compat.установлен("oculus");
    }

    public static boolean smartNpcУстановлен() {
        return Compat.включён() && Compat.установлен("smart_npc");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Class<?> классНпс() {
        if (КЛАСС_НПС_ИСКАЛИ) {
            return КЛАСС_НПС;
        }
        Class<Compat> clazz = Compat.class;
        synchronized (Compat.class) {
            if (КЛАСС_НПС_ИСКАЛИ) {
                // ** MonitorExit[var0] (shouldn't be in output)
                return КЛАСС_НПС;
            }
            try {
                КЛАСС_НПС = Class.forName("com.pla.smart_npc.entity.PlayerNpcEntity");
            }
            catch (Throwable t) {
                КЛАСС_НПС = null;
            }
            КЛАСС_НПС_ИСКАЛИ = true;
            // ** MonitorExit[var0] (shouldn't be in output)
            return КЛАСС_НПС;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static МетодыНпс методыНпс() {
        if (МЕТОДЫ_НПС_ИСКАЛИ) {
            return МЕТОДЫ_НПС;
        }
        Class<Compat> clazz = Compat.class;
        synchronized (Compat.class) {
            if (МЕТОДЫ_НПС_ИСКАЛИ) {
                // ** MonitorExit[var0] (shouldn't be in output)
                return МЕТОДЫ_НПС;
            }
            Class<?> к = Compat.классНпс();
            if (к == null) {
                МЕТОДЫ_НПС_ИСКАЛИ = true;
                // ** MonitorExit[var0] (shouldn't be in output)
                return null;
            }
            Method ящик = null;
            Method дом = null;
            Method начало = null;
            Method ширина = null;
            Method глубина = null;
            try {
                ящик = к.getMethod("getOwnedChestPos", new Class[0]);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                ClassLoader з = к.getClassLoader();
                Class<?> у = Class.forName("com.pla.smart_npc.util.PlayerNpcHomeUtil", false, з);
                дом = у.getMethod("getHome", к);
                Class<?> а = Class.forName("com.pla.smart_npc.util.PlayerNpcHomeUtil$HomeArea", false, з);
                начало = а.getMethod("origin", new Class[0]);
                ширина = а.getMethod("width", new Class[0]);
                глубина = а.getMethod("depth", new Class[0]);
            }
            catch (Throwable t) {
                дом = null;
                начало = null;
                ширина = null;
                глубина = null;
            }
            МЕТОДЫ_НПС = new МетодыНпс(ящик, дом, начало, ширина, глубина);
            МЕТОДЫ_НПС_ИСКАЛИ = true;
            // ** MonitorExit[var0] (shouldn't be in output)
            return МЕТОДЫ_НПС;
        }
    }

    public static boolean этоУмныйНпс(Entity e) {
        if (e == null || !Compat.smartNpcУстановлен()) {
            return false;
        }
        Class<?> к = Compat.классНпс();
        if (к != null && к.isInstance(e)) {
            return true;
        }
        try {
            Identifier ид;
            if (e.getType() != null && (ид = Registries.ENTITY_TYPE.getId(e.getType())) != null && "smart_npc".equals(ид.getNamespace())) {
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return e.getClass().getName().startsWith("com.pla.smart_npc.");
    }

    private static void добавитьКровать(ServerWorld мир, СнимокNpc с, BlockPos где) {
        BlockPos p = где.toImmutable();
        с.кровати.add(p.asLong());
        for (Direction d : Direction.Type.HORIZONTAL) {
            BlockPos n = p.offset(d);
            if (!(мир.getBlockState(n).getBlock() instanceof BedBlock)) continue;
            с.кровати.add(n.asLong());
        }
    }

    private static void добавитьЯщик(ServerWorld мир, СнимокNpc с, BlockPos где) {
        BlockPos p = где.toImmutable();
        с.сундуки.add(p.asLong());
        BlockState st = мир.getBlockState(p);
        if (!(st.getBlock() instanceof ChestBlock)) {
            return;
        }
        ChestType тип = (ChestType)st.get((Property)Properties.CHEST_TYPE);
        if (тип == ChestType.SINGLE) {
            return;
        }
        Direction лицом = ChestBlock.getFacing((BlockState)st);
        if (лицом == null) {
            return;
        }
        for (Direction d : new Direction[]{лицом.rotateYClockwise(), лицом.rotateYCounterclockwise()}) {
            BlockPos n = p.offset(d);
            BlockState sn = мир.getBlockState(n);
            if (!(sn.getBlock() instanceof ChestBlock) || sn.getBlock() != st.getBlock() || ChestBlock.getFacing((BlockState)sn) != лицом || sn.get((Property)Properties.CHEST_TYPE) == ChestType.SINGLE || sn.get((Property)Properties.CHEST_TYPE) == тип) continue;
            с.сундуки.add(n.asLong());
        }
    }

    private static СнимокNpc собратьСнимок(ServerWorld мир, long сейчас) {
        СнимокNpc с = new СнимокNpc();
        с.время = сейчас;
        МетодыНпс м = Compat.методыНпс();
        for (Entity e : мир.iterateEntities()) {
            Object в2;
            BlockPos кровать;
            LivingEntity le;
            if (!Compat.этоУмныйНпс(e)) continue;
            if (e instanceof LivingEntity && (le = (LivingEntity)e).isSleeping() && (кровать = (BlockPos)le.getSleepingPosition().orElse(null)) != null) {
                Compat.добавитьКровать(мир, с, кровать);
            }
            if (м == null) continue;
            if (м.ящик != null) {
                try {
                    в2 = м.ящик.invoke(e, new Object[0]);
                    if (в2 instanceof BlockPos) {
                        BlockPos p = (BlockPos)в2;
                        Compat.добавитьЯщик(мир, с, p);
                    }
                }
                catch (Throwable в3) {
                    // empty catch block
                }
            }
            if (м.дом == null) continue;
            try {
                Optional о;
                в2 = м.дом.invoke(null, e);
                if (!(в2 instanceof Optional) || !(о = (Optional)в2).isPresent()) continue;
                Object обл = о.get();
                Object нач = м.начало.invoke(обл, new Object[0]);
                Object ш = м.ширина.invoke(обл, new Object[0]);
                Object г = м.глубина.invoke(обл, new Object[0]);
                if (!(нач instanceof BlockPos)) continue;
                BlockPos origin = (BlockPos)нач;
                if (!(ш instanceof Number)) continue;
                Number шw = (Number)ш;
                if (!(г instanceof Number)) continue;
                Number гd = (Number)г;
                int width = шw.intValue();
                int depth = гd.intValue();
                if (width <= 0 || depth <= 0) continue;
                width = Math.min(width, 512);
                depth = Math.min(depth, 512);
                int x1 = origin.getX();
                int z1 = origin.getZ();
                int y1 = origin.getY();
                с.дома.add(new ДомНпс(x1, y1, z1, x1 + width - 1, y1 + 6, z1 + depth - 1));
            }
            catch (Throwable throwable) {}
        }
        return с;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static СнимокNpc снимок(World мир) {
        if (!(мир instanceof ServerWorld)) {
            return null;
        }
        ServerWorld sw = (ServerWorld)мир;
        long сейчас = sw.getTime();
        Map<World, СнимокNpc> map = СНИМКИ_НПС;
        synchronized (map) {
            СнимокNpc с = СНИМКИ_НПС.get(sw);
            if (с != null && сейчас >= с.время && сейчас - с.время < 20L) {
                return с;
            }
            с = Compat.собратьСнимок(sw, сейчас);
            СНИМКИ_НПС.put((World)sw, с);
            return с;
        }
    }

    public static boolean smartNpcЯщик(World мир, BlockPos где) {
        if (где == null || !Compat.smartNpcУстановлен()) {
            return false;
        }
        СнимокNpc с = Compat.снимок(мир);
        return с != null && с.сундуки.contains(где.asLong());
    }

    public static boolean smartNpcДом(World мир, BlockPos где) {
        if (где == null || !Compat.smartNpcУстановлен()) {
            return false;
        }
        СнимокNpc с = Compat.снимок(мир);
        if (с == null) {
            return false;
        }
        for (ДомНпс д : с.дома) {
            if (!д.внутри(где)) continue;
            return true;
        }
        return false;
    }

    public static boolean smartNpcКровать(World мир, BlockPos где) {
        if (где == null || !Compat.smartNpcУстановлен()) {
            return false;
        }
        СнимокNpc с = Compat.снимок(мир);
        return с != null && с.кровати.contains(где.asLong());
    }

    public static boolean smartNpcОхраняемыйБлок(World мир, BlockPos где) {
        if (где == null || !Compat.smartNpcУстановлен()) {
            return false;
        }
        СнимокNpc с = Compat.снимок(мир);
        if (с == null) {
            return false;
        }
        long ключ = где.asLong();
        if (с.сундуки.contains(ключ) || с.кровати.contains(ключ)) {
            return true;
        }
        for (ДомНпс д : с.дома) {
            if (!д.внутри(где)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean smartNpcНельзя(BoryaEntity who, BlockPos где) {
        if (who == null || где == null || !Compat.smartNpcОхраняемыйБлок(who.getWorld(), где)) {
            return false;
        }
        World мир = who.getWorld();
        long сейчас = мир.getTime();
        boolean сказать = false;
        Map<BoryaEntity, Long> map = ЛОГ_НПС;
        synchronized (map) {
            Long было = ЛОГ_НПС.get(who);
            if (было == null || сейчас - было >= 200L) {
                ЛОГ_НПС.put(who, сейчас);
                сказать = true;
            }
        }
        if (сказать && !мир.isClient) {
            boolean ящик = Compat.smartNpcЯщик(мир, где);
            String что = ящик ? "сундук" : (Compat.smartNpcКровать(мир, где) ? "кровать" : "дом");
            McFriend.LOGGER.info("Боря: SmartNpc — не трогаю {} в {}", что, где.toShortString());
            Remark.сказать(who, ящик ? Lines.МОД_SMART_NPC_СУНДУК : Lines.МОД_SMART_NPC_ДОМ, Compat.class);
        }
        return true;
    }

    private static boolean соседSmartNpcРядом(BoryaEntity who) {
        return !who.getWorld().getOtherEntities((Entity)who, who.getBoundingBox().expand(16.0), e -> Compat.smartNpcУстановлен() && Compat.этоУмныйНпс(e)).isEmpty();
    }

    private static Identifier ид(ItemStack s) {
        return Registries.ITEM.getId(s.getItem());
    }

    private static String путьБлока(Block block) {
        return ПУТЬ_БЛОКА.computeIfAbsent(block, б -> {
            Identifier id = Registries.BLOCK.getId(б);
            return "create".equals(id.getNamespace()) ? id.getPath() : "";
        });
    }

    private static boolean этоCreate(BlockState state) {
        return state != null && !state.isAir() && !Compat.путьБлока(state.getBlock()).isEmpty();
    }

    public static boolean этоПушка(ItemStack s) {
        if (s.isEmpty() || !Compat.включён()) {
            return false;
        }
        Identifier ид = Compat.ид(s);
        if ("tacz".equals(ид.getNamespace())) {
            return s.getItem().getClass().getSimpleName().contains("Gun");
        }
        return "create".equals(ид.getNamespace()) && "potato_cannon".equals(ид.getPath());
    }

    public static boolean рюкзак(ItemStack s) {
        if (s.isEmpty() || !Compat.включён()) {
            return false;
        }
        Identifier ид = Compat.ид(s);
        return "sophisticatedbackpacks".equals(ид.getNamespace()) && ид.getPath().contains("backpack");
    }

    public static boolean createОборудование(ItemStack s) {
        if (s.isEmpty() || !Compat.createУстановлен()) {
            return false;
        }
        Identifier ид = Compat.ид(s);
        return "create".equals(ид.getNamespace()) && ОБОРУДОВАНИЕ_CREATE.contains(ид.getPath());
    }

    public static String createЦенность(ItemStack s) {
        if (s.isEmpty() || !Compat.createУстановлен()) {
            return null;
        }
        Identifier ид = Compat.ид(s);
        if (!"create".equals(ид.getNamespace()) || !ЦЕННОЕ_CREATE.contains(ид.getPath())) {
            return null;
        }
        return switch (ид.getPath()) {
            case "refined_radiance" -> "сияние";
            case "shadow_steel" -> "тень";
            default -> "хром";
        };
    }

    public static boolean защищено(ItemStack s) {
        return Compat.этоПушка(s) || Compat.рюкзак(s) || Compat.createОборудование(s);
    }

    private static boolean лётныйМод() {
        return Compat.установлен("aeronautics") || Compat.установлен("valkyrienskies");
    }

    public static boolean createОпасныйБлок(BlockState state) {
        return state != null && !state.isAir() && ОПАСНЫЕ_БЛОКИ.contains(Compat.путьБлока(state.getBlock()));
    }

    public static boolean createОхраняемыйБлок(BlockState state) {
        return Compat.createУстановлен() && Compat.этоCreate(state);
    }

    public static boolean createХранилищеБлок(BlockState state) {
        return Compat.createУстановлен() && Compat.thisПуть(state).equals("item_vault");
    }

    private static String thisПуть(BlockState state) {
        return state == null || state.isAir() ? "" : Compat.путьБлока(state.getBlock());
    }

    public static boolean createТранспорт(Entity e) {
        if (e == null) {
            return false;
        }
        try {
            Identifier ид = Registries.ENTITY_TYPE.getId(e.getType());
            if (ид != null && "create".equals(ид.getNamespace())) {
                return true;
            }
        }
        catch (Throwable ид) {
            // empty catch block
        }
        String имя = e.getClass().getSimpleName();
        return имя.contains("Contraption") || имя.equals("SeatEntity") || имя.contains("Carriage");
    }

    public static Inventory createХранилище(BlockEntity entity) {
        if (entity == null || !Compat.createУстановлен()) {
            return null;
        }
        try {
            BlockState state;
            BlockState blockState = state = entity.getWorld() == null ? null : entity.getWorld().getBlockState(entity.getPos());
            if (!Compat.createХранилищеБлок(state)) {
                return null;
            }
            Method взять = entity.getClass().getMethod("getInventoryOfBlock", new Class[0]);
            Object склад = взять.invoke(entity, new Object[0]);
            if (склад == null) {
                return null;
            }
            return new ХранилищеCreate(entity, склад);
        }
        catch (Throwable t) {
            return null;
        }
    }

    private static boolean механизм(String путь) {
        for (String часть : ЧАСТИ_МЕХАНИЗМА) {
            if (!путь.contains(часть)) continue;
            return true;
        }
        return false;
    }

    private void создатьРядом(BoryaEntity who) {
        World мир = who.getWorld();
        BlockPos ноги = who.getBlockPos();
        String под = Compat.путьБлока(мир.getBlockState(ноги.down()).getBlock());
        String в = Compat.путьБлока(мир.getBlockState(ноги).getBlock());
        if ("belt".equals(под) || "belt".equals(в) || "chain_conveyor".equals(под) || "chain_conveyor".equals(в)) {
            Remark.сказать(who, Lines.МОД_CREATE_БЕЛЬТ, this);
            return;
        }
        boolean опасность = false;
        boolean механизм = false;
        for (int dx = -2; dx <= 2 && !опасность; ++dx) {
            block1: for (int dz = -2; dz <= 2 && !опасность; ++dz) {
                for (int dy = -1; dy <= 2; ++dy) {
                    String путь = Compat.путьБлока(мир.getBlockState(ноги.add(dx, dy, dz)).getBlock());
                    if (путь.isEmpty()) continue;
                    if (ОПАСНЫЕ_БЛОКИ.contains(путь)) {
                        опасность = true;
                        continue block1;
                    }
                    if (!Compat.механизм(путь)) continue;
                    механизм = true;
                }
            }
        }
        if (опасность) {
            Remark.сказать(who, Lines.МОД_CREATE_ОПАСНО, this);
        } else if (механизм) {
            Remark.сказать(who, Lines.МОД_CREATE_МЕХАНИЗМ, this);
        }
    }

    public static synchronized void проверить() {
        if (проверено) {
            return;
        }
        проверено = true;
        StringBuilder список = new StringBuilder();
        for (String id : МОДЫ) {
            if (!Compat.установлен(id)) continue;
            список.append(id).append(' ');
        }
        McFriend.LOGGER.info("Боря: совместимость — включена {}, чужие моды: {}", (Compat.включён() ? "да" : "нет"), (список.length() == 0 ? "нет" : список.toString().trim()));
    }

    public void tick(BoryaEntity who) {
        Compat.проверить();
        if (!Compat.включён() || who.age % 20 != 0 || who.isSleeping() || who.вОбмороке()) {
            return;
        }
        if (Compat.этоПушка(who.getMainHandStack())) {
            Remark.сказать(who, Lines.МОД_ОРУЖИЕ, this);
            return;
        }
        if (Compat.лётныйМод() && (who.hasVehicle() || who.isFallFlying())) {
            Remark.сказать(who, Lines.МОД_ЛЕТИТ, this);
            return;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!Compat.рюкзак(who.bag().getStack(i))) continue;
            Remark.сказать(who, Lines.МОД_РЮКЗАК, this);
            return;
        }
        if (Compat.smartNpcУстановлен() && who.age % 100 == 0 && Compat.соседSmartNpcРядом(who)) {
            Remark.сказать(who, Lines.МОД_SMART_NPC_СОСЕД, Compat.class);
        }
        if (Compat.createУстановлен()) {
            int i;
            PlayerEntity хозяин = who.свойРядом(64.0);
            if (хозяин != null && хозяин.getVehicle() != null && Compat.createТранспорт(хозяин.getVehicle())) {
                Remark.сказать(who, Lines.МОД_CREATE_ПОЕЗД, this);
                return;
            }
            if (Compat.createОборудование(who.getMainHandStack()) || Compat.createОборудование(who.getOffHandStack())) {
                Remark.сказать(who, Lines.МОД_CREATE_ПОДАРОК, this);
                return;
            }
            for (i = 0; i < who.bag().size(); ++i) {
                if (!Compat.createОборудование(who.bag().getStack(i))) continue;
                Remark.сказать(who, Lines.МОД_CREATE_ПОДАРОК, this);
                return;
            }
            for (i = 0; i < who.bag().size(); ++i) {
                ItemStack s = who.bag().getStack(i);
                if (s.isEmpty() || !"create".equals(Compat.ид(s).getNamespace())) continue;
                Remark.сказать(who, Lines.МОД_ВЕЩЬ, this);
                return;
            }
            if (who.age % 40 == 0) {
                this.создатьРядом(who);
            }
        }
    }

    static {
        ПУТЬ_БЛОКА = new ConcurrentHashMap<Block, String>();
        ОПАСНЫЕ_БЛОКИ = Set.of("crushing_wheel", "mechanical_saw", "mechanical_drill", "deployer", "mechanical_harvester", "mechanical_plough", "mechanical_roller");
        ЧАСТИ_МЕХАНИЗМА = List.of("cogwheel", "shaft", "gearbox", "gearshift", "clutch", "bearing", "piston", "gantry", "belt", "chain_conveyor", "chain_drive", "press", "mixer", "drill", "saw", "plough", "roller", "harvester", "millstone", "fan", "propeller", "mechanical", "water_wheel", "flywheel", "steam_engine", "crushing_wheel", "turntable", "pump", "crafter", "depot", "funnel", "chute", "basin", "spout", "deployer");
        ОБОРУДОВАНИЕ_CREATE = Set.of("wrench", "extendo_grip", "wand_of_symmetry", "handheld_worldshaper", "clipboard", "schedule", "shopping_list", "crafting_blueprint", "schematic", "empty_schematic", "schematic_and_quill", "goggles", "copper_backtank", "netherite_backtank", "potato_cannon", "copper_diving_helmet", "copper_diving_boots", "netherite_diving_helmet", "netherite_diving_boots", "linked_controller", "transmitter");
        ЦЕННОЕ_CREATE = Set.of("refined_radiance", "shadow_steel", "chromatic_compound");
        СНИМКИ_НПС = new WeakHashMap<World, СнимокNpc>();
        ЛОГ_НПС = new WeakHashMap<BoryaEntity, Long>();
    }

    private static final class МетодыНпс {
        final Method ящик;
        final Method дом;
        final Method начало;
        final Method ширина;
        final Method глубина;

        МетодыНпс(Method ящик, Method дом, Method начало, Method ширина, Method глубина) {
            this.ящик = ящик;
            this.дом = дом;
            this.начало = начало;
            this.ширина = ширина;
            this.глубина = глубина;
        }
    }

    private static final class СнимокNpc {
        long время = Long.MIN_VALUE;
        final Set<Long> сундуки = new HashSet<Long>();
        final Set<Long> кровати = new HashSet<Long>();
        final List<ДомНпс> дома = new ArrayList<ДомНпс>();

        private СнимокNpc() {
        }
    }

    private record ДомНпс(int x1, int y1, int z1, int x2, int y2, int z2) {
        boolean внутри(BlockPos p) {
            return p.getX() >= this.x1 && p.getX() <= this.x2 && p.getY() >= this.y1 && p.getY() <= this.y2 && p.getZ() >= this.z1 && p.getZ() <= this.z2;
        }
    }

    private static final class ХранилищеCreate
    implements Inventory {
        private final BlockEntity сущность;
        private final Object склад;
        private final Method слотов;
        private final Method взять;
        private final Method положить;
        private final Method можно;

        ХранилищеCreate(BlockEntity сущность, Object склад) throws NoSuchMethodException {
            Method проверка;
            this.сущность = сущность;
            this.склад = склад;
            Class<?> к = склад.getClass();
            this.слотов = к.getMethod("getSlots", new Class[0]);
            this.взять = к.getMethod("getStackInSlot", Integer.TYPE);
            this.положить = к.getMethod("setStackInSlot", Integer.TYPE, ItemStack.class);
            try {
                проверка = к.getMethod("isItemValid", Integer.TYPE, ItemStack.class);
            }
            catch (NoSuchMethodException нет) {
                проверка = null;
            }
            this.можно = проверка;
        }

        public int size() {
            try {
                Object n = this.слотов.invoke(this.склад, new Object[0]);
                return n instanceof Integer ? (Integer)n : 0;
            }
            catch (Throwable t) {
                return 0;
            }
        }

        public boolean isEmpty() {
            for (int i = 0; i < this.size(); ++i) {
                if (this.getStack(i).isEmpty()) continue;
                return false;
            }
            return true;
        }

        public ItemStack getStack(int slot) {
            try {
                Object s = this.взять.invoke(this.склад, slot);
                return s instanceof ItemStack ? (ItemStack)s : ItemStack.EMPTY;
            }
            catch (Throwable t) {
                return ItemStack.EMPTY;
            }
        }

        public ItemStack removeStack(int slot, int amount) {
            ItemStack там = this.getStack(slot);
            if (там.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack взял = там.split(amount);
            this.setStack(slot, там);
            return взял;
        }

        public ItemStack removeStack(int slot) {
            return this.removeStack(slot, Integer.MAX_VALUE);
        }

        public void setStack(int slot, ItemStack stack) {
            try {
                this.положить.invoke(this.склад, slot, stack == null ? ItemStack.EMPTY : stack);
                this.сущность.markDirty();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }

        public int getMaxCountPerStack() {
            return 64;
        }

        public boolean isValid(int slot, ItemStack stack) {
            if (this.можно == null) {
                return true;
            }
            try {
                Object r = this.можно.invoke(this.склад, slot, stack);
                return !(r instanceof Boolean) || (Boolean)r != false;
            }
            catch (Throwable t) {
                return true;
            }
        }

        public void markDirty() {
            try {
                this.сущность.markDirty();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }

        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        public void clear() {
            for (int i = 0; i < this.size(); ++i) {
                this.setStack(i, ItemStack.EMPTY);
            }
        }
    }
}

