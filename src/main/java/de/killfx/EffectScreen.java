package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class EffectScreen extends Screen {
    private static final String[] TABS = {"Alle", "Tiere", "Action", "Statuen", "Symbole", "Stürme", "Magie"};
    private static final int[] COLORS = {0xFFFFFF, 0x60D050, 0xFF6030, 0xF5C518, 0x40C0FF, 0x40FFC0, 0xC060FF};
    private static final String ANIMALS = " TREX SHARK DRAGON KRAKEN SNAKE WHALE BUTTERFLIES SPIDER CROCODILE EAGLE PHOENIX ";
    private static final String ACTION = " HAMMER ANVIL ROCKET METEOR TORNADO FIRE SHATTER LASER SWORDS VOLCANO PIANO FIST NUKE TRAIN FIREWORKS CONFETTI LIGHTNING ";
    private static int tab, scroll;

    public EffectScreen() { super(Text.literal("§6§l✦ KILL EFFECTS ✦")); }

    private static int group(Effect e) {
        if (ANIMALS.contains(" " + e.name() + " ")) return 1;
        if (ACTION.contains(" " + e.name() + " ")) return 2;
        return e.isStatue() ? 3 : e.rows != null ? 4 : e.motion >= 0 ? 5 : 6;
    }

    private static List<Effect> list() {
        return Arrays.stream(Effect.values()).filter(e -> tab == 0 || e == Effect.NONE || group(e) == tab).toList();
    }

    private int visible() { return Math.max(1, (height - 98) / 21); }
    private int maxScroll() { return Math.max(0, (list().size() + 2) / 3 - visible()); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    @Override
    protected void init() {
        int left = width / 2 - 160;
        for (int n = 0; n < TABS.length; n++) {
            int which = n;
            button((n == tab ? "§e§l" : "§7") + TABS[n], left + n * 46, 22, 44, () -> {
                tab = which;
                scroll = 0;
                clearAndInit();
            });
        }
        List<Effect> all = list();
        scroll = Math.min(scroll, maxScroll());
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            Effect e = all.get(i);
            button((e == KillFx.selected ? "§a§l✔ " : "") + e.label, left + (i % 3) * 107, 46 + (i / 3 - scroll) * 21, 104, () -> {
                KillFx.select(e);
                clearAndInit();
            });
        }
        int y = height - 46;
        button("−", left, y, 24, () -> { Times.change(KillFx.selected, -1); clearAndInit(); });
        button("+", left + 190, y, 24, () -> { Times.change(KillFx.selected, 1); clearAndInit(); });
        button("§cAlle löschen", left + 220, y, 100, Effects::clear);
        y = height - 24;
        button("Testen", left, y, 104, () -> {
            Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
            Effects.play(KillFx.selected, client.world, client.player.getEntityPos().add(look.multiply(3)),
                    client.player.getYaw() + 180, client.player.getUuid());
            close();
        });
        button("Teilen: " + (Share.enabled ? "§aAn" : "§cAus"), left + 107, y, 104, () -> { Share.toggle(); clearAndInit(); });
        button("Fertig", left + 214, y, 106, this::close);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 160;
        context.fillGradient(left - 8, 2, left + 328, height - 2, 0xE8201830, 0xE8080810);
        context.fill(left - 8, 2, left + 328, 4, 0xFF000000 | COLORS[tab]);
        context.fill(left + tab * 46, 41, left + tab * 46 + 44, 43, 0xFF000000 | COLORS[tab]);
        super.render(context, mouseX, mouseY, delta);
        List<Effect> all = list();
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            int x = left + (i % 3) * 107, y = 46 + (i / 3 - scroll) * 21;
            context.fill(x + 1, y + 1, x + 4, y + 17, 0xFF000000 | COLORS[group(all.get(i))]);
        }
        if (maxScroll() > 0) {
            int h = visible() * 21, bar = Math.max(10, h * visible() / (visible() + maxScroll()));
            int y = 46 + (h - bar) * scroll / maxScroll();
            context.fill(left + 322, y, left + 325, y + bar, 0xFFAAAAAA);
        }
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 9, 0xFFFFFFFF);
        int s = Times.get(KillFx.selected);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("§f" + KillFx.selected.label + ": §e"
                + (s == 0 ? "für immer" : s + " s")), left + 107, height - 41, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
