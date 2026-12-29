/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.nodes.built.Built;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.BedCarry;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.Готовит;
import net.donila.friend.task.ГрустьОКирке;
import net.donila.friend.task.ДелаетВещи;
import net.donila.friend.task.ДержитРыбу;
import net.donila.friend.task.ДержитЦенное;
import net.donila.friend.task.Добывает;
import net.donila.friend.task.ДобычаПоЗаказу;
import net.donila.friend.task.Дозор;
import net.donila.friend.task.ДомойПешком;
import net.donila.friend.task.Животноводство;
import net.donila.friend.task.ЗаПодарком;
import net.donila.friend.task.ЗаСаженцами;
import net.donila.friend.task.Замурован;
import net.donila.friend.task.Земледелие;
import net.donila.friend.task.ИграетСКристаллами;
import net.donila.friend.task.Инструмент;
import net.donila.friend.task.КБлоку;
import net.donila.friend.task.КопаетКамень;
import net.donila.friend.task.ЛутаетДанж;
import net.donila.friend.task.Маршрут;
import net.donila.friend.task.НоваяКирка;
import net.donila.friend.task.ОтдаётРуду;
import net.donila.friend.task.Оффлайн;
import net.donila.friend.task.ПодбираетРуду;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.ПоказываетРуду;
import net.donila.friend.task.Получил;
import net.donila.friend.task.ПослеСна;
import net.donila.friend.task.Прислушивается;
import net.donila.friend.task.ПроситКусочек;
import net.donila.friend.task.ПроситсяВШахту;
import net.donila.friend.task.ПроситсяДнём;
import net.donila.friend.task.ПроситсяНочью;
import net.donila.friend.task.Разглядывает;
import net.donila.friend.task.Разгрузиться;
import net.donila.friend.task.Разгрузка;
import net.donila.friend.task.Разобрать;
import net.donila.friend.task.РудаВСундук;
import net.donila.friend.task.РудуТебе;
import net.donila.friend.task.Рыбалка;
import net.donila.friend.task.СажаетРощу;
import net.donila.friend.task.СаженцыВСундук;
import net.donila.friend.task.СамВШахту;
import net.donila.friend.task.Скука;
import net.donila.friend.task.Строит;
import net.donila.friend.task.Тушится;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Уступает;
import net.donila.friend.task.УчитсяКопать;
import net.donila.friend.task.Цветок;
import net.donila.friend.task.Ягоды;

public final class TaskRegistry {
    private static final Set<String> ВЫКЛЮЧЕНЫ = Set.of("Поесть");

    private TaskRegistry() {
    }

    public static List<Task> all() {
        ArrayList<Task> tasks = new ArrayList<Task>(List.of(new Fallen(), new Faint(), new Тушится(), new Fight(), new Foe(), new Замурован(), new Разгрузиться(), new ДомойПешком(), new УчитсяКопать(), new ГрустьОКирке(), new НоваяКирка(), new РудуТебе(), new ПослеСна(), new Уступает(), new Цветок(), new ПоказываетРуду(), new ПодбираетРуду(), new Добывает(), new Прислушивается(), new ОтдаётРуду(), new Разглядывает(), new ИграетСКристаллами(), new Ягоды(), new ДержитРыбу(), new ЗаПодарком(), new Получил(), new Вернуть(), new Инструмент(), new ДержитЦенное(), new Поесть(), new Готовит(), new Земледелие(), new Животноводство(), new Рыбалка(), new Дозор(), new Маршрут(), new Строит(), new ДобычаПоЗаказу(), new ПроситКусочек(), new ПроситсяВШахту(), new ПроситсяДнём(), new ПроситсяНочью(), new Follow(), new КБлоку(), new ЛутаетДанж(), new Boom(), new Ashore(), new Fear(), new Sleep(), new Pickup(), new BedCarry(), new Grumble(), new Tell(), new Hide(), new Wood(), new СамВШахту(), new Afar(), new Разобрать(), new Разгрузка(), new РудаВСундук(), new ЗаСаженцами(), new СажаетРощу(), new СаженцыВСундук(), new КопаетКамень(), new Блоки(), new ДелаетВещи(), new Скука(), new Оффлайн(), new HomeIdle(), new УВхода(), new NothingToDo()));
        for (Task нарисованное : Built.all()) {
            if (ВЫКЛЮЧЕНЫ.contains(нарисованное.name())) continue;
            tasks.add(нарисованное);
        }
        return tasks;
    }
}

