package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class EffectScreen extends Screen {
    private static final String[] TABS = {"Alle", "Tiere", "Action", "Statuen", "Symbole", "Stürme", "Magie", "Ragdoll", "Lustig", "Tiergruppen", "Kreise", "Abwurf",
            "Brunnen", "Kristalle", "Planeten", "Schockwellen", "Pflanzen", "Strahlen", "Mauern", "Auflösen", "Geschosse", "Bänder", "Wolken", "Stapel", "Versinken", "Verformen", "Klone", "Ketten", "Aufblasen", "Kanonen", "Karussell", "Musik", "Kombis"};
    private static final int[] COLORS = {0xFFFFFF, 0x60D050, 0xFF6030, 0xF5C518, 0x40C0FF, 0x40FFC0, 0xC060FF, 0xFF4090, 0xFFE860, 0xE08830, 0x40E0FF, 0xB0B0C0,
            0x30A0FF, 0xA040E0, 0x8070FF, 0xFF8030, 0x50D050, 0xFFF080, 0xC09060, 0xD0D0E0, 0xFF5050, 0xFF70C0,
            0x90B0D0, 0xD0A060, 0x806040, 0xC080FF, 0x60E0A0, 0x909098, 0xFF9090, 0xA05030, 0xFFB040, 0x40FFFF, 0xFF80FF};
    private static final String ANIMALS = " TREX SHARK DRAGON KRAKEN SNAKE WHALE BUTTERFLIES SPIDER CROCODILE EAGLE PHOENIX ";
    private static final String ACTION = " HAMMER ANVIL ROCKET METEOR TORNADO FIRE SHATTER LASER SWORDS VOLCANO PIANO FIST NUKE TRAIN FIREWORKS CONFETTI LIGHTNING ";
    private static int tab, scroll, catScroll;
    private static boolean picking, onlyFavorites;
    private static String query = "";

    public EffectScreen() { super(Text.literal("§6§l✦ KILL EFFECTS ✦")); }

    private static int group(Effect e) {
        if (ANIMALS.contains(" " + e.name() + " ")) return 1;
        if (ACTION.contains(" " + e.name() + " ")) return 2;
        if (e.name().startsWith("MIX_")) return 32;
        if (e == Effect.BLOBFISH || e == Effect.CRAB || e == Effect.LLAMA || e == Effect.FISHING || e == Effect.WEBBED) return 1;
        if (e == Effect.COINFALL || e == Effect.BANANARAIN) return 8;
        if ((e.ordinal() >= Effect.SPORES.ordinal() && e.ordinal() <= Effect.COLLAR.ordinal())) return 8;
        if (e == Effect.TRASH || e == Effect.CARPET || e == Effect.LITTER || e == Effect.GOODBOY) return 8;
        if (e == Effect.TOAST || e == Effect.SANDWORM || e == Effect.BANANA) return 8;
        if (e.name().startsWith("Y")) return 22 + e.name().charAt(1) - '0';
        if (e.name().startsWith("X")) return 12 + e.name().charAt(1) - '0';
        if (e.name().startsWith("PET_")) return 9;
        if (e.name().startsWith("CIRCLE_")) return 10;
        if (e.name().startsWith("DROP_")) return 11;
        if (e.name().startsWith("RAG_")) return 7;
        if (e.name().startsWith("FUN_") || e == Effect.CATBED || e == Effect.DOGBOWL) return 8;
        return e.isStatue() ? 3 : e.rows != null ? 4 : e.motion >= 0 ? 5 : 6;
    }

    private static List<Effect> list() {
        String q = query.toLowerCase(Locale.ROOT).trim();
        return Arrays.stream(Effect.values()).filter(e -> {
            if (onlyFavorites && !Favorites.SET.contains(e)) return false;
            // Secrets nur mit dem ganzen Suchwort (oder wenn schon als Favorit gemerkt)
            if (query.equals("SECRET") || query.equals("Banana_Konsti530")) return query.equals(e.secret());
            if (e.secret() != null && !(onlyFavorites && q.isEmpty())) return false;
            if (!q.isEmpty()) return e.label.toLowerCase(Locale.ROOT).contains(q); // Suche über alle Kategorien
            return onlyFavorites || tab == 0 || e == Effect.NONE || group(e) == tab;
        }).toList();
    }

    private int visible() { return Math.max(1, (height - 102) / 21); }
    private int catRows() { return Math.max(1, (height - 28) / 16); }
    private int maxScroll() { return Math.max(0, (list().size() + 2) / 3 - visible()); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 16).build());
    }

    @Override
    protected void init() {
        int left = width / 2 - 120;
        for (int n = catScroll; n < Math.min(TABS.length, catScroll + catRows()); n++) {
            int which = n;
            button((n == tab ? "§e§l▶ " : "§7") + TABS[n], left - 68, 22 + (n - catScroll) * 16, 64, () -> {
                tab = which;
                scroll = 0;
                clearAndInit();
            });
        }
        List<Effect> all = list();
        scroll = Math.min(scroll, maxScroll());
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            Effect e = all.get(i);
            String mark = picking ? (Pool.CHOSEN.contains(e) ? "§a[✔] " : "§7[ ] ") : e == KillFx.selected ? "§a§l✔ " : "";
            button(mark + e.label, left + (i % 3) * 95, 26 + (i / 3 - scroll) * 21, 76, () -> {
                if (!picking) KillFx.select(e);
                else if (e != Effect.NONE && !Pool.CHOSEN.remove(e)) Pool.CHOSEN.add(e);
                clearAndInit();
            });
        }
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible()) * 3); i++) {
            Effect e = all.get(i);
            button(Favorites.SET.contains(e) ? "§e★" : "§7☆", left + (i % 3) * 95 + 77, 26 + (i / 3 - scroll) * 21, 15, () -> {
                Favorites.toggle(e);
                clearAndInit();
            });
        }
        TextFieldWidget search = new TextFieldWidget(textRenderer, left, 4, 178, 15, Text.literal("Suche"));
        search.setText(query);
        search.setPlaceholder(Text.literal("§8Suchen..."));
        search.setChangedListener(text -> {
            query = text;
            scroll = 0;
            clearAndInit();
        });
        addDrawableChild(search);
        setFocused(search);
        button(onlyFavorites ? "§e§l★ Favoriten" : "§7☆ Favoriten", left + 184, 4, 98, () -> {
            onlyFavorites = !onlyFavorites;
            scroll = 0;
            clearAndInit();
        });
        String[] modes = {"§cAus", "§aAlle", "§eAuswahl"};
        button("Zufall: " + modes[Pool.mode], left, height - 68, 140, () -> {
            Pool.mode = (Pool.mode + 1) % 3;
            picking = false;
            Pool.save();
            clearAndInit();
        });
        if (Pool.mode == 2)
            button(picking ? "§a✔ Speichern & zurück" : "Effekte auswählen", left + 143, height - 68, 139, () -> {
                picking = !picking;
                Pool.save();
                clearAndInit();
            });
        button("Optionen", left - 68, 4, 64, () -> client.setScreen(new SettingsScreen()));
        int y = height - 46;
        button("−", left, y, 24, () -> { Times.change(KillFx.selected, -1); clearAndInit(); });
        button("+", left + 162, y, 24, () -> { Times.change(KillFx.selected, 1); clearAndInit(); });
        button("§cAlle löschen", left + 190, y, 92, Effects::clear);
        y = height - 24;
        button("§b▶ Testen", left, y, 92, () -> {
            Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
            Effects.play(Pool.next(), client.world, client.player.getEntityPos().add(look.multiply(3)),
                    client.player.getYaw() + 180, client.player.getUuid());
            close();
        });
        button("Teilen: " + (Share.enabled ? "§aAn" : "§cAus"), left + 95, y, 92, () -> { Share.toggle(); clearAndInit(); });
        button("Fertig", left + 190, y, 92, this::close);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int step = -(int) Math.signum(vertical);
        if (mouseX < width / 2 - 122) catScroll = Math.max(0, Math.min(Math.max(0, TABS.length - catRows()), catScroll + step));
        else scroll = Math.max(0, Math.min(maxScroll(), scroll + step));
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
        int s = Times.get(KillFx.selected);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("§f" + KillFx.selected.label + ": §e"
                + (s == 0 ? "für immer" : s + " s")), left + 93, height - 41, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void removed() {
        picking = false;
        Pool.save();
    }
}
