/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.List;
import java.util.Objects;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Отметка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

@Environment(value=EnvType.CLIENT)
public final class MarkScreen
extends Screen {
    private static final int ШИРИНА = 360;
    private static final int ВЫСОТА = 80;
    private final int номер;
    private EditBoxWidget поле;
    private String набрано = "";

    private MarkScreen(int номер) {
        super((Text)Text.translatable((String)"mcfriend.mark.title"));
        this.номер = номер;
    }

    public static void открыть(MinecraftClient игра) {
        int номер = Отметка.следующая();
        McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", номер, String.valueOf(игра.getCurrentFps()));
        IntegratedServer сервер = игра.getServer();
        if (сервер != null) {
            сервер.execute(() -> Отметка.снимок((MinecraftServer)сервер, номер));
        }
        игра.setScreen((Screen)new MarkScreen(номер));
    }

    protected void init() {
        if (this.поле != null) {
            this.набрано = this.поле.getText();
        }
        int ширина = Math.min(360, this.width - 40);
        int слева = (this.width - ширина) / 2;
        int сверху = this.height / 2 - 40;
        this.поле = EditBoxWidget.builder().x(слева).y(сверху).placeholder(Text.empty()).build(this.textRenderer, ширина, 80, this.title);
        this.поле.setMaxLength(2000);
        this.поле.setText(this.набрано);
        this.addDrawableChild(this.поле);
        this.setInitialFocus(this.поле);
        this.addDrawableChild(ButtonWidget.builder((Text)Text.translatable((String)"mcfriend.mark.save"), кнопка -> this.close()).dimensions(this.width / 2 - 60, сверху + 80 + 8, 120, 20).build());
    }

    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        int keyCode = input.key();
        if (!(keyCode != 257 && keyCode != 335 || net.donila.friend.compat.ClientCompat.hasShiftDown())) {
            this.close();
            return true;
        }
        return super.keyPressed(input);
    }

    public void close() {
        Отметка.текст(this.номер, this.поле.getText());
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage((Text)Text.translatable((String)"mcfriend.mark.saved", (Object[])new Object[]{this.номер}), false);
        }
        super.close();
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int сверху = this.поле.getY();
        List<OrderedText> строки = this.textRenderer.wrapLines((StringVisitable)Text.translatable((String)"mcfriend.mark.hint"), Math.min(360, this.width - 40));
        int n = строки.size();
        Objects.requireNonNull(this.textRenderer);
        int где = сверху - 8 - n * (9 + 1);
        int n2 = this.width / 2;
        Objects.requireNonNull(this.textRenderer);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, n2, где - 9 - 6, 0xFFFFFF);
        for (OrderedText строка : строки) {
            context.drawCenteredTextWithShadow(this.textRenderer, строка, this.width / 2, где, 0xC0C0C0);
            Objects.requireNonNull(this.textRenderer);
            где += 9 + 1;
        }
    }
}

