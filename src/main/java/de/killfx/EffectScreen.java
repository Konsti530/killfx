package de.killfx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class EffectScreen extends Screen {
    public EffectScreen() { super(Text.literal("Kill-Effekt wählen")); }

    private int scroll;

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int visible = Math.max(1, (height - 80) / 21);
        int max = Math.max(0, (Effect.values().length + 2) / 3 - visible);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        clearAndInit();
        return true;
    }

    @Override
    protected void init() {
        Effect[] all = Effect.values();
        int visible = Math.max(1, (height - 80) / 21);
        for (int i = scroll * 3; i < Math.min(all.length, (scroll + visible) * 3); i++) {
            Effect e = all[i];
            String label = (e == KillFx.selected ? "§a✔ " : "") + e.label;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                KillFx.select(e);
                clearAndInit();
            }).dimensions(width / 2 - 156 + (i % 3) * 106, 24 + (i / 3 - scroll) * 21, 100, 20).build());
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
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
