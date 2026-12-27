package ru.damager.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import ru.damager.DamagerScreenHandler;

public class DamagerScreen extends HandledScreen<DamagerScreenHandler> {
    private ButtonWidget toggleButton;
    private ButtonWidget radiusDownButton;
    private ButtonWidget radiusUpButton;

    public DamagerScreen(DamagerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 230;
        this.backgroundHeight = 150;
    }

    @Override
    protected void init() {
        super.init();

        int left = (this.width - this.backgroundWidth) / 2;
        int top = (this.height - this.backgroundHeight) / 2;

        toggleButton = this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Загрузка..."), button -> clickServerButton(0))
                .dimensions(left + 35, top + 43, 160, 22)
                .build()
        );

        radiusDownButton = this.addDrawableChild(
            ButtonWidget.builder(Text.literal("-"), button -> clickServerButton(1))
                .dimensions(left + 42, top + 94, 42, 22)
                .build()
        );

        radiusUpButton = this.addDrawableChild(
            ButtonWidget.builder(Text.literal("+"), button -> clickServerButton(2))
                .dimensions(left + 146, top + 94, 42, 22)
                .build()
        );

        refreshButtons();
    }

    private void clickServerButton(int buttonId) {
        if (this.client != null && this.client.interactionManager != null) {
            this.client.interactionManager.clickButton(this.handler.syncId, buttonId);
        }
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtons();
    }

    private void refreshButtons() {
        if (toggleButton == null) {
            return;
        }

        toggleButton.setMessage(Text.literal(handler.isActive() ? "Выключить дамагер" : "Включить дамагер"));
        radiusDownButton.active = handler.getRadius() > 2;
        radiusUpButton.active = handler.getRadius() < 12;
    }

    @Override
    protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
        int left = this.x;
        int top = this.y;

        context.fill(left, top, left + backgroundWidth, top + backgroundHeight, 0xEE111827);
        context.fill(left, top, left + backgroundWidth, top + 3, 0xFF38BDF8);
        context.fill(left, top + backgroundHeight - 2, left + backgroundWidth, top + backgroundHeight, 0xFF334155);
        context.fill(left, top, left + 2, top + backgroundHeight, 0xFF334155);
        context.fill(left + backgroundWidth - 2, top, left + backgroundWidth, top + backgroundHeight, 0xFF334155);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            Text.literal("БЛОК ДАМАГЕР"),
            this.backgroundWidth / 2,
            12,
            0xFFFFFF
        );

        String status = handler.isActive() ? "Статус: работает" : "Статус: выключен";
        int statusColor = handler.isActive() ? 0x55FF88 : 0xFF7777;
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            Text.literal(status),
            this.backgroundWidth / 2,
            29,
            statusColor
        );

        context.drawCenteredTextWithShadow(
            this.textRenderer,
            Text.literal("Радиус атаки: " + handler.getRadius() + " блоков"),
            this.backgroundWidth / 2,
            83,
            0xE2E8F0
        );
    }
}
