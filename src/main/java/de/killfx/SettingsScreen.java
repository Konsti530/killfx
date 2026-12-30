package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    public SettingsScreen() { super(Text.literal("§6§lEinstellungen")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        for (int i = 0; i < Config.KEYS.length; i++) {
            int which = i, y = 30 + i * 24;
            button("−", width / 2 + 20, y, 24, () -> { Config.change(which, -1); clearAndInit(); });
            button("+", width / 2 + 100, y, 24, () -> { Config.change(which, 1); clearAndInit(); });
        }
        button("§cEinstellungen zurücksetzen", width / 2 - 155, height - 54, 150, () -> { Config.reset(); clearAndInit(); });
        button("§cZeiten zurücksetzen", width / 2 + 5, height - 54, 150, Times::resetAll);
        button("Geänderte Zeiten", width / 2 - 155, height - 30, 150, () -> client.setScreen(new DurationScreen()));
        button("Zurück", width / 2 + 5, height - 30, 150, () -> client.setScreen(new EffectScreen()));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(width / 2 - 160, 6, width / 2 + 160, height - 4, 0xE0101018);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);
        for (int i = 0; i < Config.KEYS.length; i++) {
            int y = 36 + i * 24;
            context.drawTextWithShadow(textRenderer, Config.LABELS[i], width / 2 - 140, y, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer, "§e" + Config.get(i), width / 2 + 72, y, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
