/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.МирВокругБори;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Items;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class ОкноБориСервер {
    static final int ЧАСТО = 10;
    static final int МИР = 5;
    private static final Map<UUID, Long> ПОСЛЕДНЕЕ_ОТКРЫТИЕ = new HashMap<UUID, Long>();

    private ОкноБориСервер() {
    }

    public static void register() {
        ОкноБори.ТИП.getClass();
        ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, player, responseSender) -> player.server.execute(() -> ОкноБориСервер.открыть(player)));
        ServerPlayConnectionEvents.DISCONNECT.register((обработчик, сервер) -> ПОСЛЕДНЕЕ_ОТКРЫТИЕ.remove(обработчик.getPlayer().getUuid()));
        ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
    }

    public static BoryaEntity чей(ServerPlayerEntity игрок) {
        BoryaEntity тут = игрок.getServerWorld().getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.мой((PlayerEntity)игрок)).stream().min(Comparator.comparingDouble(arg_0 -> игрок.squaredDistanceTo((Entity)arg_0))).orElse(null);
        if (тут == null && !ДругойМир.верхний((World)игрок.getServerWorld())) {
            for (ServerWorld мир : игрок.server.getWorlds()) {
                if (тут != null || !ДругойМир.верхний((World)мир)) continue;
                тут = мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive() && б.мой((PlayerEntity)игрок)).stream().findFirst().orElse(null);
            }
        }
        return тут;
    }

    static void открыть(ServerPlayerEntity игрок) {
        long сейчас = игрок.server.getTicks();
        Long было = ПОСЛЕДНЕЕ_ОТКРЫТИЕ.get(игрок.getUuid());
        if (было != null && сейчас - было < 20L) {
            return;
        }
        ПОСЛЕДНЕЕ_ОТКРЫТИЕ.put(игрок.getUuid(), сейчас);
        BoryaEntity боря = ОкноБориСервер.чей(игрок);
        if (боря == null) {
            игрок.sendMessage((Text)Text.literal((String)"Бори в этом мире нет"), true);
            return;
        }
        игрок.openHandledScreen((NamedScreenHandlerFactory)new SimpleNamedScreenHandlerFactory((id, твой, кто) -> new ОкноБори(id, твой, боря), (Text)Text.translatable((String)"mcfriend.window.title")));
        ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориСостояние.из(боря));
        ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориФигура.из(боря));
        ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориСущества.из(боря));
        ScreenHandler screenHandler = игрок.currentScreenHandler;
        if (screenHandler instanceof ОкноБори) {
            ОкноБори окно = (ОкноБори)screenHandler;
            ОкноБориСервер.послатьМир(игрок, окно);
        }
    }

    static void послатьМир(ServerPlayerEntity игрок, ОкноБори окно) {
        ОкноБориМир мир = окно.чей() == null ? null : МирВокругБори.что(окно.мир, окно.чей());
        ОкноБориМир окноБориМир = мир;
        if (мир != null) {
            ServerPlayNetworking.send((ServerPlayerEntity)игрок, мир);
        }
    }

    static Set<Integer> вРуках(BoryaEntity боря) {
        HashSet<Integer> заняты = new HashSet<Integer>();
        int правая = МешокБори.своя(боря.getMainHandStack());
        if (правая >= 0 && правая != 35) {
            заняты.add(правая);
        }
        Task дело = боря.tasks().current();
        if (боря.getOffHandStack().isOf(Items.SHIELD) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
            заняты.add(34);
        }
        return заняты;
    }

    static void тик(MinecraftServer сервер) {
        ОкноБори окно;
        ScreenHandler screenHandler;
        for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
            screenHandler = игрок.currentScreenHandler;
            if (!(screenHandler instanceof ОкноБори) || (окно = (ОкноБори)screenHandler).чей() == null) continue;
            ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориФигура.из(окно.чей()));
            ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориСущества.из(окно.чей()));
        }
        if (сервер.getTicks() % 5 == 0) {
            for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
                screenHandler = игрок.currentScreenHandler;
                if (!(screenHandler instanceof ОкноБори)) continue;
                окно = (ОкноБори)screenHandler;
                ОкноБориСервер.послатьМир(игрок, окно);
            }
        }
        if (сервер.getTicks() % 10 != 0) {
            return;
        }
        for (ServerWorld мир : сервер.getWorlds()) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive())) {
                Inventory inventory = боря.bag();
                if (!(inventory instanceof МешокБори)) continue;
                МешокБори мешок = (МешокБори)inventory;
                мешок.прибрать(ОкноБориСервер.вРуках(боря));
            }
        }
        for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
            screenHandler = игрок.currentScreenHandler;
            if (!(screenHandler instanceof ОкноБори) || (окно = (ОкноБори)screenHandler).чей() == null) continue;
            ServerPlayNetworking.send((ServerPlayerEntity)игрок, ОкноБориСостояние.из(окно.чей()));
        }
    }
}

