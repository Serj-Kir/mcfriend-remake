/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;

public final class КомандыEn {
    private static final Map<String, String> СЛОВА = Map.ofEntries(Map.entry("боря", "borya"), Map.entry("навыки", "skills"), Map.entry("строй", "build"), Map.entry("баг", "bugreport"), Map.entry("отметка", "mark"), Map.entry("показать_навыки", "showskills"), Map.entry("ии", "ai"), Map.entry("очнись", "wake"), Map.entry("вопрос", "ask"), Map.entry("моб", "mob"), Map.entry("шлем", "helmet"), Map.entry("дома", "home"), Map.entry("верни", "return"), Map.entry("стоп", "stop"), Map.entry("бой", "fight"), Map.entry("уровень", "level"), Map.entry("шахта", "mine"), Map.entry("опыт", "xp"), Map.entry("сброс", "reset"), Map.entry("сад", "garden"), Map.entry("садовничество", "gardening"), Map.entry("стадо", "herd"), Map.entry("животноводство", "husbandry"), Map.entry("дружба", "friendship"), Map.entry("стройка", "build"), Map.entry("строительство", "building"), Map.entry("дом", "house"), Map.entry("торг", "trade"), Map.entry("ферма", "farm"), Map.entry("фарма", "farm"), Map.entry("ферму", "farm"), Map.entry("адрес", "url"), Map.entry("ключ", "key"), Map.entry("модель", "model"), Map.entry("проверь", "test"));

    private КомандыEn() {
    }

    public static <S> void зеркала(CommandDispatcher<S> dispatcher) {
        ArrayList корни = new ArrayList(dispatcher.getRoot().getChildren());
        for (CommandNode<S> корень : (Iterable<CommandNode<S>>)корни) {
            LiteralCommandNode лит;
            Object en;
            if (!(корень instanceof LiteralCommandNode) || (en = СЛОВА.get((лит = (LiteralCommandNode)корень).getLiteral())) == null) continue;
            if (dispatcher.getRoot().getChild((String)en) != null && !((String)en).equals("borya")) {
                en = "borya_" + (String)en;
            }
            if (dispatcher.getRoot().getChild((String)en) != null) continue;
            dispatcher.register(КомандыEn.литерал(лит, (String)en));
        }
    }

    private static <S> LiteralArgumentBuilder<S> литерал(LiteralCommandNode<S> узел, String имя) {
        LiteralArgumentBuilder<S> b = LiteralArgumentBuilder.<S>literal((String)имя).requires(узел.getRequirement()).executes(узел.getCommand());
        if (узел.getRedirect() != null) {
            b.forward(узел.getRedirect(), узел.getRedirectModifier(), узел.isFork());
        }
        КомандыEn.дети(узел, b);
        return b;
    }

    private static <S, T extends ArgumentBuilder<S, T>> void дети(CommandNode<S> узел, ArgumentBuilder<S, T> b) {
        HashSet<String> было = new HashSet<String>();
        for (CommandNode ребёнок : узел.getChildren()) {
            if (ребёнок instanceof LiteralCommandNode) {
                LiteralCommandNode лит = (LiteralCommandNode)ребёнок;
                String en = СЛОВА.getOrDefault(лит.getLiteral(), лит.getLiteral());
                if (!было.add(en)) continue;
                b.then(КомандыEn.литерал(лит, en));
                continue;
            }
            if (!(ребёнок instanceof ArgumentCommandNode)) continue;
            ArgumentCommandNode арг = (ArgumentCommandNode)ребёнок;
            b.then(КомандыEn.аргумент(арг));
        }
    }

    private static <S> ArgumentBuilder<S, ?> аргумент(ArgumentCommandNode<S, ?> узел) {
        RequiredArgumentBuilder b = узел.createBuilder();
        КомандыEn.дети(узел, b);
        return b;
    }
}

