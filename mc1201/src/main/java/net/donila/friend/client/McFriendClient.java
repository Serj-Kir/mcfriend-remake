/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.donila.friend.client.BedPawRenderer;
import net.donila.friend.client.BoryaBagScreen;
import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.BoxRenderer;
import net.donila.friend.client.BubbleHud;
import net.donila.friend.client.Bubbles;
import net.donila.friend.client.ChiselRenderer;
import net.donila.friend.client.EyesDebugRenderer;
import net.donila.friend.client.FaceLayer;
import net.donila.friend.client.FrameMeter;
import net.donila.friend.client.FriendRenderer;
import net.donila.friend.client.MarkScreen;
import net.donila.friend.client.PathDebugRenderer;
import net.donila.friend.client.PeeperRenderer;
import net.donila.friend.client.PlacedRenderer;
import net.donila.friend.client.RescueMarkerHud;
import net.donila.friend.client.RouteDebugRenderer;
import net.donila.friend.client.Tracer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.client.WalkerWatch;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.client.ВерстакПризрак;
import net.donila.friend.client.ЗаказДобычиScreen;
import net.donila.friend.client.КамераПовтора;
import net.donila.friend.client.КомандыКлиента;
import net.donila.friend.client.МирЗагруженКлиент;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.ЗаказДобычиМеню;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.НавыкиСеть;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.КомандыEn;
import net.donila.friend.talk.Язык;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

@Environment(value=EnvType.CLIENT)
public class McFriendClient
implements ClientModInitializer {
    private static KeyBinding toggleEyes;
    private static KeyBinding togglePaths;
    private static KeyBinding toggleRoute;
    private static KeyBinding togglePlaced;
    private static KeyBinding openSkills;
    private static KeyBinding openWheel;
    private static KeyBinding openMark;
    private static KeyBinding lowGraphicsKey;
    private static KeyBinding revealSkillsKey;

    public static void показатьНавыки(MinecraftClient client) {
        FightProgress.показатьСтупень(Math.max(1, Math.min(5, FightProgress.ступень())));
        MineProgress.показатьСтупень(Math.max(1, Math.min(5, MineProgress.ступень())));
        for (String ветка : new String[]{"borya", "garden", "herd", "friend", "build"}) {
            SkillTiers.показать(ветка, Math.max(1, Math.min(5, SkillTiers.ступень(ветка))));
        }
        System.out.println("[Боря] Окно навыков синхронизировано с открытыми ступенями");
        if (client.player != null) {
            client.player.sendMessage((Text)Text.literal((String)Язык.т("Показаны только уже открытые навыки (/показать_навыки)")), false);
        }
    }

    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options != null) {
                Язык.установить(client.options.language);
                if (Lines.нужноПеречитать()) {
                    Lines.load();
                }
            }
        });
        EntityRendererRegistry.register(ModEntities.FRIEND, FriendRenderer::new);
        EntityRendererRegistry.register(ModEntities.WALKER, WalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.BORYA, BoryaRenderer::new);
        HandledScreens.register(BoryaBag.ТИП, BoryaBagScreen::new);
        HandledScreens.register(ЗаказДобычиМеню.ТИП, ЗаказДобычиScreen::new);
        EntityRendererRegistry.register(Peepers.PEEPER, PeeperRenderer::new);
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            toggleEyes = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.toggle_eyes", InputUtil.Type.KEYSYM, 295, "category.mcfriend"));
            togglePaths = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.toggle_paths", InputUtil.Type.KEYSYM, 296, "category.mcfriend"));
            toggleRoute = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.toggle_route", InputUtil.Type.KEYSYM, 297, "category.mcfriend"));
            togglePlaced = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.toggle_placed", InputUtil.Type.KEYSYM, 298, "category.mcfriend"));
        }
        SkillsScreen.клавиша = openSkills = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.skills", InputUtil.Type.KEYSYM, 75, "category.mcfriend"));
        WheelScreen.клавиша = openWheel = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.wheel", InputUtil.Type.KEYSYM, 82, "category.mcfriend"));
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            try {
                Class.forName("net.donila.friend.client.ПроверкаКлиент").getMethod("register", new Class[0]).invoke(null, new Object[0]);
            }
            catch (LinkageError | ReflectiveOperationException throwable) {
                // empty catch block
            }
        }
        КомандыКлиента.register();
        openMark = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.mark", InputUtil.Type.KEYSYM, 66, "category.mcfriend"));
        lowGraphicsKey = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.low_graphics", InputUtil.Type.KEYSYM, 71, "category.mcfriend"));
        revealSkillsKey = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.reveal_skills", InputUtil.Type.KEYSYM, 80, "category.mcfriend"));
        ОкноБориКлиент.register();
        ClientPlayNetworking.registerGlobalReceiver(НавыкиСеть.Зеркало.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> WorldSkills.принятьЗеркало(payload.тег())));
        WorldSkills.ОТПРАВКА = (что, арг) -> {
            if (ClientPlayNetworking.canSend(НавыкиСеть.Действие.TYPE)) {
                ClientPlayNetworking.send(new НавыкиСеть.Действие((String)что, (List<String>)арг));
            }
        };
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(WorldSkills::сброситьЗеркало));
        BoryaEntity.КРАДЁТСЯ_КЛИЕНТ = () -> {
            MinecraftClient мк = MinecraftClient.getInstance();
            return мк.player != null && мк.player.isSneaking();
        };
        ClientPlayNetworking.registerGlobalReceiver(ОкноШахты.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> {
            SkillsScreen.шахтуСразу = true;
        }));
        ClientPlayNetworking.registerGlobalReceiver(WheelShow.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> {
            if (MinecraftClient.getInstance().currentScreen == null) {
                MinecraftClient.getInstance().setScreen((Screen)new WheelScreen((WheelShow)payload));
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(PathReport.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> PathDebugRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(RouteReport.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> RouteDebugRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(ChiselMode.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> ChiselRenderer.showing(payload.on())));
        ClientPlayNetworking.registerGlobalReceiver(TraceMode.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> Tracer.set(MinecraftClient.getInstance(), payload.on())));
        ClientPlayNetworking.registerGlobalReceiver(BoxReport.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> BoxRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(PlacedMarks.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(BoryaBeds.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> BedPawRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(ВерстакПоказ.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> ВерстакПризрак.показ(payload.on(), payload.печка())));
        ClientPlayNetworking.registerGlobalReceiver(HomeZones.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> PlacedRenderer.accept(payload)));
        ClientPlayNetworking.registerGlobalReceiver(HoldKeys.TYPE, (payload, player, responseSender) -> MinecraftClient.getInstance().execute(() -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.options.forwardKey.setPressed(payload.forward());
            client.options.sprintKey.setPressed(payload.sprint());
            client.options.jumpKey.setPressed(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SkillsScreen.шахтуСразу = false;
            PathDebugRenderer.forget();
            RouteDebugRenderer.forget();
            BoxRenderer.forget();
            PlacedRenderer.forget();
            BedPawRenderer.forget();
            ВерстакПризрак.forget();
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
            client.options.jumpKey.setPressed(false);
        });
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> команды.register((LiteralArgumentBuilder)ClientCommandManager.literal((String)"показать_навыки").executes(с -> {
            McFriendClient.показатьНавыки(MinecraftClient.getInstance());
            return 1;
        })));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (revealSkillsKey != null && revealSkillsKey.wasPressed()) {
                McFriendClient.показатьНавыки(client);
            }
            if (lowGraphicsKey != null && lowGraphicsKey.wasPressed()) {
                Settings s = Settings.get();
                s.lowGraphics = !s.lowGraphics;
                s.save();
                if (client.player != null) {
                    client.player.sendMessage((Text)Text.literal((String)(s.lowGraphics ? Язык.т("Лёгкая графика: ВКЛ") : Язык.т("Лёгкая графика: ВЫКЛ"))), false);
                }
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(Bubbles::слушать);
        ClientTickEvents.END_CLIENT_TICK.register(МирЗагруженКлиент::тик);
        КамераПовтора.init();
        HudRenderCallback.EVENT.register((холст, доля) -> BubbleHud.draw(холст));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientPlayerEntity clientPlayerEntity;
            if (client.player != null) {
                if (client.getServer() != null) {
                    WorldSkills.держать(client.player.getUuid());
                } else {
                    WorldSkills.держатьЗеркало();
                }
            }
            WalkerWatch.tick(client);
            Tracer.tick(client);
            boolean можно = SkillsScreen.можноОткрыть(client);
            while (openSkills.wasPressed()) {
                if (!можно || client.currentScreen != null) continue;
                client.setScreen((Screen)new SkillsScreen());
            }
            if (client.currentScreen == null && client.player != null) {
                MineProgress.вИгре();
            }
            if (SkillsScreen.шахтуСразу && client.player != null) {
                if (client.currentScreen == null) {
                    client.setScreen((Screen)new SkillsScreen());
                } else {
                    Screen patt0$temp = client.currentScreen;
                    if (patt0$temp instanceof SkillsScreen) {
                        SkillsScreen главный = (SkillsScreen)patt0$temp;
                        главный.шахтуЕслиМожно();
                    }
                }
            }
            while (openMark.wasPressed()) {
                if (client.currentScreen != null || client.player == null) continue;
                MarkScreen.открыть(client);
            }
            boolean колесоМожно = WheelScreen.можноОткрыть(client);
            while (openWheel.wasPressed()) {
                BlockHitResult блок;
                if (!колесоМожно || client.currentScreen != null || client.player == null) continue;
                HitResult patt0$temp = client.crosshairTarget;
                long смотрю = patt0$temp instanceof BlockHitResult && (блок = (BlockHitResult)patt0$temp).getType() == HitResult.Type.BLOCK ? блок.getBlockPos().asLong() : Long.MIN_VALUE;
                ClientPlayNetworking.send(new WheelAsk(смотрю));
            }
            while (togglePlaced != null && togglePlaced.wasPressed()) {
                int режим = PlacedRenderer.toggle();
                if (client.player == null) continue;
                clientPlayerEntity = client.player;
                clientPlayerEntity.sendMessage((Text)Text.literal((String)(switch (режим) {
                    case 1 -> Язык.т("[дом] поставленное игроком");
                    case 2 -> Язык.т("[дом] примерная зона");
                    default -> Язык.т("[дом] скрыто");
                })), true);
            }
            PlacedRenderer.tick(client);
            while (toggleRoute != null && toggleRoute.wasPressed()) {
                int mode = RouteDebugRenderer.cycle();
                FaceLayer.lasers(mode != 0);
                if (client.player == null) continue;
                clientPlayerEntity = client.player;
                clientPlayerEntity.sendMessage((Text)Text.literal((String)(switch (mode) {
                    case 1 -> Язык.т("[маршрут] плитки");
                    case 2 -> Язык.т("[маршрут] плитки с номерами");
                    default -> Язык.т("[маршрут] выключено");
                })), true);
            }
            while (togglePaths != null && togglePaths.wasPressed()) {
                PathDebugRenderer.toggle();
                if (client.player == null) continue;
                client.player.sendMessage((Text)Text.literal((String)(PathDebugRenderer.isEnabled() ? Язык.т("[маршруты] показ включён") : Язык.т("[маршруты] показ выключен"))), true);
            }
            while (toggleEyes != null && toggleEyes.wasPressed()) {
                EyesDebugRenderer.toggle();
                if (client.player == null) continue;
                client.player.sendMessage((Text)Text.literal((String)(EyesDebugRenderer.isEnabled() ? Язык.т("[глаза] показ фильтров включён") : Язык.т("[глаза] показ фильтров выключен"))), true);
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(FrameMeter::frame);
        WorldRenderEvents.AFTER_ENTITIES.register(ChiselRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(EyesDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(PathDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(BoxRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(RouteDebugRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(PlacedRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(BedPawRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(ВерстакПризрак::render);
        RescueMarkerHud.register();
        ClientCommandRegistrationCallback.EVENT.register((команды, среда) -> КомандыEn.зеркала(команды));
    }
}

