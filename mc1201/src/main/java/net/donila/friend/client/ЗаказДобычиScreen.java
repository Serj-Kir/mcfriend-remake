/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.entity.ЗаказДобычиМеню;
import net.donila.friend.net.ЗаказДобычиПакет;
import net.donila.friend.talk.Язык;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.font.TextRenderer;
import net.donila.friend.client.Draw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
public final class ЗаказДобычиScreen
extends HandledScreen<ЗаказДобычиМеню> {
    private static final int ШИРИНА = 176;
    private static final int ВЫСОТА = 190;
    private TextFieldWidget блокПоле;
    private TextFieldWidget число;
    private String изСлота = "";

    public ЗаказДобычиScreen(ЗаказДобычиМеню меню, PlayerInventory твой, Text title) {
        super(меню, твой, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 190;
        this.playerInventoryTitleY = 96;
    }

    public void init() {
        super.init();
        this.блокПоле = new TextFieldWidget(this.textRenderer, this.x + 8, this.y + 20, 64, 16, (Text)Text.literal((String)Язык.т("блок")));
        this.блокПоле.setMaxLength(48);
        this.блокПоле.setText("stone");
        this.addDrawableChild(this.блокПоле);
        this.число = new TextFieldWidget(this.textRenderer, this.x + 8, this.y + 45, 60, 16, (Text)Text.literal((String)Язык.т("количество")));
        this.число.setMaxLength(4);
        this.число.setText("64");
        this.addDrawableChild(this.число);
        this.изСлота = "";
    }

    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(this.x, this.y, this.x + 176, this.y + 190, -938471408);
        context.drawBorder(this.x, this.y, 176, 190, -4681664);
        Identifier слот = new Identifier("minecraft", (String)"container/slot");
        for (Slot с : ((ЗаказДобычиМеню)this.handler).slots) {
            Draw.спрайт(context, слот, this.x + с.x - 1, this.y + с.y - 1, 18, 18);
        }
        context.drawTextWithShadow(this.textRenderer, (Text)Text.literal((String)Язык.т("Образец")), this.x + 128, this.y + 24, 0xAAAAAA);
        ЗаказДобычиScreen.кнопка(context, this.textRenderer, this.x + 8, this.y + 70, 72, Язык.т("Начать"), mouseX, mouseY);
        ЗаказДобычиScreen.кнопка(context, this.textRenderer, this.x + 92, this.y + 70, 72, Язык.т("Отмена"), mouseX, mouseY);
    }

    private static void кнопка(DrawContext context, TextRenderer шрифт, int x, int y, int ш, String текст, int мышьX, int мышьY) {
        boolean над = мышьX >= x && мышьX < x + ш && мышьY >= y && мышьY < y + 20;
        context.fill(x, y, x + ш, y + 20, над ? -10859992 : -12963808);
        context.drawBorder(x, y, ш, 20, -4681664);
        context.drawCenteredTextWithShadow(шрифт, (Text)Text.literal((String)текст), x + ш / 2, y + 6, над ? 0xFFFFA0 : 0xFFFFFF);
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (((ЗаказДобычиМеню)this.handler).естьОбразец() && !((ЗаказДобычиМеню)this.handler).блок().equals(this.изСлота)) {
            this.изСлота = ((ЗаказДобычиМеню)this.handler).блок();
            this.блокПоле.setText(this.изСлота);
        }
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer, (Text)Text.literal((String)Язык.т("Блок: имя или образец в слот")), this.x + 8, this.y + 7, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, (Text)Text.literal((String)Язык.т("Штук (1-128), радиус 48")), this.x + 8, this.y + 38, 0xAAAAAA);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int kx = this.x + 8;
        int ky = this.y + 70;
        int kx2 = this.x + 92;
        if (mouseX >= (double)kx && mouseX < (double)(kx + 72) && mouseY >= (double)ky && mouseY < (double)(ky + 20)) {
            int n;
            String блок;
            String string = блок = ((ЗаказДобычиМеню)this.handler).естьОбразец() ? ((ЗаказДобычиМеню)this.handler).блок() : this.блокПоле.getText().trim();
            if (блок.isEmpty()) {
                блок = "stone";
            }
            try {
                n = Integer.parseInt(this.число.getText().trim());
            }
            catch (NumberFormatException fault) {
                n = 64;
            }
            ClientPlayNetworking.send(new ЗаказДобычиПакет(блок, Math.max(1, Math.min(128, n)), false));
            this.close();
            return true;
        }
        if (mouseX >= (double)kx2 && mouseX < (double)(kx2 + 72) && mouseY >= (double)ky && mouseY < (double)(ky + 20)) {
            ClientPlayNetworking.send(new ЗаказДобычиПакет("", 0, true));
            this.close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        for (TextFieldWidget поле : new TextFieldWidget[]{this.блокПоле, this.число}) {
            if (поле == null || !поле.isFocused()) continue;
            поле.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean shouldPause() {
        return false;
    }
}

