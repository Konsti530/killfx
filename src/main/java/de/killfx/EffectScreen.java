package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class EffectScreen extends Screen {
    public EffectScreen() { super(Text.literal("Kill-Effekt wählen")); }

    private int scroll;
    private static int tab;
    private static final String[] TABS = {"Alle", "Tiere", "Statuen", "Action", "Magie"};
    private static final String[] IN_TAB = {"",
            " TREX SHARK DRAGON KRAKEN SNAKE WHALE BUTTERFLIES SPIDER CROCODILE EAGLE PHOENIX ",
            " GOLD DIAMOND ICE EMERALD RUBY OBSIDIAN STONE RAINBOW GRAVE CAGE ",
            " HAMMER ANVIL ROCKET METEOR TORNADO FIRE SHATTER LASER SWORDS VOLCANO PIANO FIST NUKE TRAIN FIREWORKS CONFETTI "};

    private static java.util.List<Effect> list() {
        return java.util.Arrays.stream(Effect.values()).filter(e -> {
            String key = " " + e.name() + " ";
            if (tab == 0 || e == Effect.NONE) return true;
            if (tab < 4) return IN_TAB[tab].contains(key);
            return !(IN_TAB[1] + IN_TAB[2] + IN_TAB[3]).contains(key);
        }).toList();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int visible = Math.max(1, (height - 94) / 21);
        int max = Math.max(0, (list().size() + 2) / 3 - visible);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        clearAndInit();
        return true;
    }

    @Override
    protected void init() {
        for (int n = 0; n < TABS.length; n++) {
            int which = n;
            addDrawableChild(ButtonWidget.builder(Text.literal((n == tab ? "§e§l" : "§7") + TABS[n]), b -> {
                tab = which;
                scroll = 0;
                clearAndInit();
            }).dimensions(width / 2 - 156 + n * 63, 22, 60, 18).build());
        }
        var all = list();
        int visible = Math.max(1, (height - 94) / 21);
        for (int i = scroll * 3; i < Math.min(all.size(), (scroll + visible) * 3); i++) {
            Effect e = all.get(i);
            String label = (e == KillFx.selected ? "§a✔ " : "") + e.label;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                KillFx.select(e);
                clearAndInit();
            }).dimensions(width / 2 - 156 + (i % 3) * 106, 44 + (i / 3 - scroll) * 21, 100, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Teilen: " + (Share.enabled ? "An" : "Aus")), b -> {
            Share.toggle();
            clearAndInit();
        }).dimensions(width / 2 - 75, height - 48, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Testen"), b -> {
            Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
            Effects.play(KillFx.selected, client.world, client.player.getEntityPos().add(look.multiply(3)),
                    client.player.getYaw() + 180, client.player.getUuid());
            close();
        }).dimensions(width / 2 - 155, height - 26, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
                .dimensions(width / 2 + 5, height - 26, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(width / 2 - 164, 4, width / 2 + 164, height - 2, 0xD0101018);
        context.fill(width / 2 - 164, 4, width / 2 + 164, 6, 0xFFE0A020);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("§7Aktiv: §a" + KillFx.selected.label), width / 2, height - 60, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
