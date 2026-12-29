package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class EffectScreen extends Screen {
    private static final String[] TABS = {"Alle", "Tiere", "Action", "Statuen", "Symbole", "Stürme", "Magie", "Ragdoll", "Lustig", "Tiergruppen", "Kreise", "Abwurf"};
    private static final int[] COLORS = {0xFFFFFF, 0x60D050, 0xFF6030, 0xF5C518, 0x40C0FF, 0x40FFC0, 0xC060FF, 0xFF4090, 0xFFE860, 0xE08830, 0x40E0FF, 0xB0B0C0};
    private static final String ANIMALS = " TREX SHARK DRAGON KRAKEN SNAKE WHALE BUTTERFLIES SPIDER CROCODILE EAGLE PHOENIX ";
    private static final String ACTION = " HAMMER ANVIL ROCKET METEOR TORNADO FIRE SHATTER LASER SWORDS VOLCANO PIANO FIST NUKE TRAIN FIREWORKS CONFETTI LIGHTNING ";
    private static int tab, scroll;

    public EffectScreen() { super(Text.literal("§6§l✦ KILL EFFECTS ✦")); }

    private static int group(Effect e) {
        if (ANIMALS.contains(" " + e.name() + " ")) return 1;
        if (ACTION.contains(" " + e.name() + " ")) return 2;
        if (e.name().startsWith("PET_")) return 9;
        if (e.name().startsWith("CIRCLE_")) return 10;
        if (e.name().startsWith("DROP_")) return 11;
        if (e.name().startsWith("RAG_")) return 7;
        if (e.name().startsWith("FUN_") || e == Effect.CATBED || e == Effect.DOGBOWL) return 8;
        return e.isStatue() ? 3 : e.rows != null ? 4 : e.motion >= 0 ? 5 : 6;
    }

    private static List<Effect> list() {
        return Arrays.stream(Effect.values()).filter(e -> tab == 0 || e == Effect.NONE || group(e) == tab).toList();
    }

    private int visible() { return Math.max(1, (height - 80) / 21); }
    private int maxScroll() { return Math.max(0, (list().size() + 2) / 3 - visible()); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 16).build());
    }

    @Override
    protected void init() {
        int left = width / 2 - 120;
        for (int n = 0; n < TABS.length; n++) {
            int which = n;
            button((n == tab ? "§e§l▶ " : "§7") + TABS[n], left - 68, 22 + n * 16, 64, () -> {
                tab = which;
                scroll = 0;
                clearAndInit();
            });
        }
        List<Effect> all = list();
        scroll = Math.min(scroll, maxScroll());
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            Effect e = all.get(i);
            button((e == KillFx.selected ? "§a§l✔ " : "") + e.label, left + (i % 3) * 95, 26 + (i / 3 - scroll) * 21, 92, () -> {
                KillFx.select(e);
                clearAndInit();
            });
        }
        int y = height - 46;
        button("−", left, y, 24, () -> { Times.change(KillFx.selected, -1); clearAndInit(); });
        button("+", left + 162, y, 24, () -> { Times.change(KillFx.selected, 1); clearAndInit(); });
        button("§cAlle löschen", left + 190, y, 92, Effects::clear);
        y = height - 24;
        button("§b▶ Testen", left, y, 92, () -> {
            Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
            Effects.play(KillFx.selected, client.world, client.player.getEntityPos().add(look.multiply(3)),
                    client.player.getYaw() + 180, client.player.getUuid());
            close();
        });
        button("Teilen: " + (Share.enabled ? "§aAn" : "§cAus"), left + 95, y, 92, () -> { Share.toggle(); clearAndInit(); });
        button("Fertig", left + 190, y, 92, this::close);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 120;
        float hue = (System.currentTimeMillis() % 6000) / 6000f;
        int rim = 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
        int x0 = left - 74, x1 = left + 292;
        context.fill(x0 - 2, 0, x1 + 2, height, rim);
        context.fillGradient(x0, 2, x1, height - 2, 0xF0241838, 0xF008080E);
        context.fill(left - 2, 22, left - 1, height - 4, 0x60FFFFFF);
        super.render(context, mouseX, mouseY, delta);
        List<Effect> all = list();
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            int x = left + (i % 3) * 95, y = 26 + (i / 3 - scroll) * 21;
            context.fill(x + 1, y + 1, x + 4, y + 17, 0xFF000000 | COLORS[group(all.get(i))]);
        }
        if (maxScroll() > 0) {
            int h = visible() * 21, bar = Math.max(10, h * visible() / (visible() + maxScroll()));
            int y = 26 + (h - bar) * scroll / maxScroll();
            context.fill(left + 284, y, left + 287, y + bar, 0xFFAAAAAA);
        }
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 9, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("§8" + all.size() + " Effekte"), left + 250, 10, 0xFFFFFFFF);
        int s = Times.get(KillFx.selected);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("§f" + KillFx.selected.label + ": §e"
                + (s == 0 ? "für immer" : s + " s")), left + 93, height - 41, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
