/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.ЦепочкиУзлов;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public final class BranchPoints {
    private static final Map<String, Long> ОПОВЕЩЕНО = new HashMap<String, Long>();
    private static final long ОПОВЕЩАТЬ_НЕ_ЧАЩЕ = 1200L;

    private BranchPoints() {
    }

    public static String название(String ветка) {
        return switch (ветка) {
            case "garden" -> "Садовничество";
            case "herd" -> "Животноводство";
            case "friend" -> "Дружба";
            case "build" -> "Строительство";
            default -> "Боря";
        };
    }

    public static boolean своя(String ветка) {
        return "garden".equals(ветка) || "herd".equals(ветка) || "friend".equals(ветка) || "build".equals(ветка);
    }

    public static int очки(String ветка) {
        WorldSkills п = WorldSkills.get();
        return switch (ветка) {
            case "garden" -> Math.max(0, п.очкиСада);
            case "herd" -> Math.max(0, п.очкиСтада);
            case "friend" -> Math.max(0, п.очкиДружбы);
            case "build" -> Math.max(0, п.очкиСтройки);
            default -> 0;
        };
    }

    public static int заработано(String ветка) {
        if (!BranchPoints.своя(ветка)) {
            return 0;
        }
        int куплено = 0;
        for (String ключ : WorldSkills.get().открытые) {
            if (!ключ.startsWith(ветка + ".") || "build".equals(ветка) && "build.oak_log".equals(ключ)) continue;
            ++куплено;
        }
        return BranchPoints.очки(ветка) + куплено;
    }

    public static boolean всёКуплено(String ветка) {
        int куплено = 0;
        for (String ключ : WorldSkills.get().открытые) {
            if (!ключ.startsWith(ветка + ".")) continue;
            ++куплено;
        }
        return куплено >= 5;
    }

    public static void подрезать(String ветка) {
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden": {
                п.очкиСада = 0;
                break;
            }
            case "herd": {
                п.очкиСтада = 0;
                break;
            }
            case "friend": {
                п.очкиДружбы = 0;
                break;
            }
            case "build": {
                п.очкиСтройки = 0;
                break;
            }
            default: {
                return;
            }
        }
        п.изменено();
    }

    public static void заработать(String ветка, int сколько) {
        if (сколько <= 0 || !BranchPoints.своя(ветка)) {
            return;
        }
        if (BranchPoints.всёКуплено(ветка)) {
            BranchPoints.подрезать(ветка);
            return;
        }
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden": {
                п.очкиСада += сколько;
                break;
            }
            case "herd": {
                п.очкиСтада += сколько;
                break;
            }
            case "friend": {
                п.очкиДружбы += сколько;
                break;
            }
            case "build": {
                п.очкиСтройки += сколько;
                break;
            }
            default: {
                return;
            }
        }
        п.изменено();
    }

    public static void заработать(BoryaEntity who, String ветка, int сколько) {
        int было = BranchPoints.очки(ветка);
        BranchPoints.заработать(ветка, сколько);
        if (who == null || BranchPoints.очки(ветка) <= было) {
            return;
        }
        BranchPoints.оповестить(who, ветка);
    }

    private static void оповестить(BoryaEntity who, String ветка) {
        World world = who.getWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        long сейчас = мир.getTime();
        Long было = ОПОВЕЩЕНО.get(ветка);
        if (было != null && сейчас - было < 1200L) {
            return;
        }
        if (мир.getPlayers().stream().noneMatch(игрок -> (double)игрок.distanceTo((Entity)who) <= 32.0)) {
            return;
        }
        ОПОВЕЩЕНО.put(ветка, сейчас);
        String имя = BranchPoints.название(ветка);
        мир.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 24, 0.5, 0.8, 0.5, 0.05);
        McFriend.LOGGER.info("Боря: новое очко ветки «{}», неистрачено {}", имя, BranchPoints.очки(ветка));
        for (PlayerEntity игрок2 : мир.getPlayers()) {
            if (!((double)игрок2.distanceTo((Entity)who) <= 32.0)) continue;
            игрок2.sendMessage((Text)Text.translatable((String)"mcfriend.branch.point", (Object[])new Object[]{имя}), true);
            игрок2.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9f, 1.1f);
            игрок2.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.PLAYERS, 0.7f, 1.2f);
            игрок2.sendMessage((Text)Text.translatable((String)"mcfriend.branch.point_chat", (Object[])new Object[]{имя, Text.keybind((String)"key.mcfriend.skills")}).formatted(Formatting.GREEN), false);
        }
    }

    public static boolean доступен(String ветка, String id) {
        return BranchPoints.своя(ветка) && !OpenSkills.открыт(ветка, id);
    }

    public static boolean доступен(String ветка, String id, String предыдущий) {
        return BranchPoints.доступен(ветка, id) && ЦепочкиУзлов.можноКупить(ветка, id);
    }

    public static synchronized boolean взять(String ветка, String id) {
        return BranchPoints.взять(ветка, id, null);
    }

    public static synchronized boolean взять(String ветка, String id, String предыдущий) {
        if (!BranchPoints.доступен(ветка, id, предыдущий) || BranchPoints.очки(ветка) <= 0) {
            return false;
        }
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden": {
                --п.очкиСада;
                break;
            }
            case "herd": {
                --п.очкиСтада;
                break;
            }
            case "friend": {
                --п.очкиДружбы;
                break;
            }
            case "build": {
                --п.очкиСтройки;
                break;
            }
            default: {
                return false;
            }
        }
        OpenSkills.открыть(ветка, id);
        SkillTiers.повысить(ветка);
        п.изменено();
        McFriend.LOGGER.info("Боря: прокачка {}.{} взята за очко этой ветки", ветка, id);
        WorldSkills.наСервер("branch.take", ветка, id, предыдущий);
        return true;
    }
}

