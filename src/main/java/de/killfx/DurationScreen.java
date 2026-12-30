package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.*;

/** Zeigt alle Effekte mit umgestellter Dauer. */
public class DurationScreen extends Screen {
    private int scroll;

    public DurationScreen() { super(Text.literal("§6§lGeänderte Zeiten")); }

    private int rows() { return Math.max(1, (height - 70) / 20); }

    private static String text(int s) { return s == 0 ? "für immer" : s + " s"; }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    @Override
    protected void init() {
        List<Effect> list = Times.changed();
        scroll = Math.max(0, Math.min(scroll, list.size() - rows()));
        for (int i = scroll; i < Math.min(list.size(), scroll + rows()); i++) {
            Effect e = list.get(i);
            button("↺", width / 2 + 135, 30 + (i - scroll) * 20, 20, () -> { Times.reset(e); clearAndInit(); });
        }
        button("§cAlle Zeiten zurücksetzen", width / 2 - 155, height - 28, 170, () -> { Times.resetAll(); clearAndInit(); });
        button("Zurück", width / 2 + 25, height - 28, 130, () -> client.setScreen(new SettingsScreen()));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(width / 2 - 165, 4, width / 2 + 165, height - 4, 0xE0101018);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        List<Effect> list = Times.changed();
        if (list.isEmpty())
            context.drawCenteredTextWithShadow(textRenderer, "§7Du hast keine Zeit umgestellt.", width / 2, 60, 0xFFFFFFFF);
        for (int i = scroll; i < Math.min(list.size(), scroll + rows()); i++) {
            Effect e = list.get(i);
            // Namen noch nicht gefundener Secrets nicht verraten
            String name = e.secret() == null ? e.label : "???";
            context.drawTextWithShadow(textRenderer, name + ": §e" + text(Times.get(e)) + " §7(Standard: "
                    + text(Times.standard(e)) + ")", width / 2 - 155, 35 + (i - scroll) * 20, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
