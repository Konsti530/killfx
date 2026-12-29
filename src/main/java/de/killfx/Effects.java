package de.killfx;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

import java.util.*;

/** Alle Effekte sind eigene Würfelmodelle - keine Partikel, keine Minecraft-Figuren. */
public class Effects {
    private record Active(Effect type, Vec3d pos, float yaw, long start, int[] skin) {}
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static Active cur;
    private static final int SKIN = 0xE0A87E, SHIRT = 0x2FA8A8, PANTS = 0x3B3F99;

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> render());
    }

    public static void clear() { ACTIVE.clear(); }

    public static void play(Effect type, ClientWorld world, Vec3d pos, float yaw, UUID victim) {
        if (type == Effect.NONE) return;
        ACTIVE.add(new Active(type, pos, yaw, System.currentTimeMillis(), Skins.get(victim)));
        SoundEvent sound = switch (type) {
            case TREX, DRAGON -> SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
            case HAMMER, ANVIL, GOLD -> SoundEvents.BLOCK_ANVIL_LAND;
            case ICE, SHATTER -> SoundEvents.BLOCK_GLASS_BREAK;
            case METEOR, ROCKET -> SoundEvents.ENTITY_GENERIC_EXPLODE.value();
            default -> SoundEvents.BLOCK_BEACON_ACTIVATE;
        };
        world.playSoundClient(pos.x, pos.y, pos.z, sound, SoundCategory.PLAYERS, 1f, 1f, false);
    }

    private static void render() {
        long now = System.currentTimeMillis();
        ACTIVE.removeIf(a -> now - a.start > 20000);
        for (Active a : ACTIVE) {
            cur = a;
            double t = (now - a.start) / 1000.0;
            boolean stays = switch (a.type) {
                case GOLD, DIAMOND, ICE, GRAVE, EMERALD, RUBY, OBSIDIAN, STONE, RAINBOW, CAGE, ANGEL -> true;
                default -> false;
            };
            draw(a.type, stays ? t : t % 6); // Action-Effekte wiederholen sich
        }
    }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    private static double rnd(int i) { double v = Math.sin(i * 12.9898 + 1.3) * 43758.5453; return v - Math.floor(v); }

    private static Vec3d at(double x, double y, double z) {
        double r = Math.toRadians(cur.yaw), c = Math.cos(r), s = Math.sin(r);
        return cur.pos.add(x * c - z * s, y, x * s + z * c);
    }

    private static int shade(int rgb, double f) {
        int r = (int) (((rgb >> 16) & 255) * f), g = (int) (((rgb >> 8) & 255) * f), b = (int) ((rgb & 255) * f);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        GizmoDrawing.quad(a, b, c, d, DrawStyle.filled(color));
        GizmoDrawing.quad(d, c, b, a, DrawStyle.filled(color));
    }

    /** Quader: Mitte unten (x, y, z), Größe w/h/d. */
    private static void box(double x, double y, double z, double w, double h, double d, int rgb) {
        if (w <= 0 || h <= 0 || d <= 0) return;
        double x0 = x - w / 2, x1 = x + w / 2, y1 = y + h, z0 = z - d / 2, z1 = z + d / 2;
        Vec3d a = at(x0, y, z0), b = at(x1, y, z0), c = at(x1, y, z1), e = at(x0, y, z1);
        Vec3d f = at(x0, y1, z0), g = at(x1, y1, z0), i = at(x1, y1, z1), j = at(x0, y1, z1);
        face(f, g, i, j, rgb, 1.0);
        face(a, b, c, e, rgb, 0.5);
        face(a, b, g, f, rgb, 0.8);
        face(e, c, i, j, rgb, 0.8);
        face(a, e, j, f, rgb, 0.65);
        face(b, c, i, g, rgb, 0.65);
    }

    private static void face(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int rgb, double light) {
        int n = (int) Math.max(1, Math.min(6, a.distanceTo(b) / 0.18));
        int m = (int) Math.max(1, Math.min(6, a.distanceTo(d) / 0.18));
        for (int u = 0; u < n; u++)
            for (int v = 0; v < m; v++) {
                double u0 = (double) u / n, u1 = (u + 1.0) / n, v0 = (double) v / m, v1 = (v + 1.0) / m;
                double noise = 0.82 + 0.18 * rnd(u * 7 + v * 13 + (rgb & 1023));
                quad(a.lerp(b, u0).lerp(d.lerp(c, u0), v0), a.lerp(b, u1).lerp(d.lerp(c, u1), v0),
                        a.lerp(b, u1).lerp(d.lerp(c, u1), v1), a.lerp(b, u0).lerp(d.lerp(c, u0), v1),
                        shade(rgb, light * noise));
            }
    }

    private static double px, py, baseY, pour;
    private static int tint;

    private static void human(double x, double y, double z, double s, double sy, int color) {
        px = 0.059 * s;
        py = px * sy;
        baseY = y;
        tint = color;
        if (s <= 0 || sy <= 0) return;
        part(x - 2 * px, y, z, 4, 12, 4, 0, 16);
        part(x + 2 * px, y, z, 4, 12, 4, 16, 48);
        part(x, y + 12 * py, z, 8, 12, 4, 16, 16);
        part(x - 6 * px, y + 12 * py, z, 4, 12, 4, 40, 16);
        part(x + 6 * px, y + 12 * py, z, 4, 12, 4, 32, 48);
        part(x, y + 24 * py, z, 8, 8, 8, 0, 0);
    }

    private static void part(double cx, double y, double cz, int w, int h, int d, int u, int v) {
        double x0 = cx - w * px / 2, x1 = cx + w * px / 2, z0 = cz - d * px / 2, z1 = cz + d * px / 2, y1 = y + h * py;
        for (int r = 0; r < h; r++) {
            double top = y1 - r * py, low = top - py;
            for (int c = 0; c < w; c++) {
                double a = x0 + c * px, b = x1 - c * px;
                pixel(u + d + c, v + d + r, 1.0, a, top, z1, a + px, top, z1, a + px, low, z1, a, low, z1);
                pixel(u + 2 * d + w + c, v + d + r, 0.8, b, top, z0, b - px, top, z0, b - px, low, z0, b, low, z0);
            }
            for (int c = 0; c < d; c++) {
                double a = z0 + c * px, b = z1 - c * px;
                pixel(u + c, v + d + r, 0.7, x0, top, a, x0, top, a + px, x0, low, a + px, x0, low, a);
                pixel(u + d + w + c, v + d + r, 0.7, x1, top, b, x1, top, b - px, x1, low, b - px, x1, low, b);
            }
        }
        for (int r = 0; r < d; r++)
            for (int c = 0; c < w; c++) {
                double a = x0 + c * px, e = z0 + r * px;
                pixel(u + d + c, v + r, 1.1, a, y1, e, a + px, y1, e, a + px, y1, e + px, a, y1, e + px);
            }
    }

    private static void pixel(int u, int v, double light, double ax, double ay, double az, double bx, double by,
                              double bz, double cx, double cy, double cz, double dx, double dy, double dz) {
        int argb = cur.skin[v * 64 + u];
        // Helmschicht des Skins liegt 32 Pixel weiter rechts
        if (v < 16 && u < 32 && (cur.skin[v * 64 + u + 32] >>> 24) > 128) argb = cur.skin[v * 64 + u + 32];
        int rgb = argb & 0xFFFFFF;
        if (tint >= 0 && (ay - baseY) >= 32 * py * (1 - pour)) {
            double lum = (((rgb >> 16) & 255) * 0.3 + ((rgb >> 8) & 255) * 0.6 + (rgb & 255) * 0.1) / 255.0;
            int m = 0;
            for (int sh = 16; sh >= 0; sh -= 8)
                m |= (int) (Math.min(255, ((tint >> sh) & 255) * (0.35 + lum)) * 0.85
                        + ((rgb >> sh) & 255) * 0.15) << sh;
            rgb = m;
        }
        quad(at(ax, ay, az), at(bx, by, bz), at(cx, cy, cz), at(dx, dy, dz), shade(rgb, Math.min(1, light)));
    }

    /** Statue: Farbe wird über den Spieler gegossen, der Skin bleibt erkennbar. */
    private static void statue(double t, int color) {
        pour = clamp((t - 0.5) / 3);
        double sink = clamp(t - 18.5);
        box(0, -sink, 0, 1.2, 0.2, 1.2, 0x6B6B6B);
        human(0, 0.2 - sink, 0, 1, 1, color);
        pour = 1;
        double top = 0.2 - sink + 1.9;
        if (t < 4) { // Kübel und flüssiger Strahl
            box(0.2, top + 0.9, 0, 0.7, 0.5, 0.7, 0x55555C);
            box(0, top, 0, 0.14, 0.9, 0.14, color);
        }
        for (int i = 0; i < 14; i++) {
            double fall = (t * 0.8 + rnd(i)) % 1;
            if (t < 6) box(rnd(i + 2) * 0.8 - 0.4, top * (1 - fall), 0.16, 0.05, 0.14, 0.05, color);
            double blink = Math.max(0, Math.sin(t * 6 + i * 2)) * 0.1;
            box(rnd(i) * 1.4 - 0.7, rnd(i + 5) * 2.2, rnd(i + 9) * 1.4 - 0.7, blink, blink, blink, 0xFFFFFF);
        }
    }

    /** Wolke aus Würfeln, die vom Punkt wegfliegen und fallen. */
    private static void burst(double y, double t, int n, double speed, double size, int... colors) {
        if (t < 0 || t > 2) return;
        for (int i = 0; i < n; i++) {
            double ang = rnd(i) * 6.283, v = speed * (0.3 + rnd(i + 99));
            double py = y + (rnd(i + 7) * 2) * speed * t - 4 * t * t;
            box(Math.cos(ang) * v * t, Math.max(0, py), Math.sin(ang) * v * t,
                    size, size, size, colors[i % colors.length]);
        }
    }

    private static void draw(Effect type, double t) {
        switch (type) {
            case TREX -> trex(t);
            case SHARK -> {
                double jump = Math.sin(clamp((t - 0.6) / 2) * Math.PI), y = -3.5 + jump * 3.5;
                box(0, 0.02, 0, 3, 0.05, 3, 0x2A6FD6);
                if (t < 1.6) human(0, 0, 0, 1, 1, -1);
                box(0, y, 0.55, 1.1, 2.4, 0.5, 0x6E8093);
                box(0, y, -0.55, 1.1, 2.4, 0.5, 0xD8DEE5);
                box(0, y + 0.6, 1.1, 0.2, 0.8, 0.6, 0x55657A);
                for (int i = -2; i <= 2; i++) {
                    box(i * 0.22, y + 2.4, 0.5, 0.12, 0.3, 0.12, 0xFFFFFF);
                    box(i * 0.22, y + 2.4, -0.5, 0.12, 0.3, 0.12, 0xFFFFFF);
                }
                box(0.56, y + 1.8, -0.1, 0.05, 0.2, 0.2, 0x101010);
                box(-0.56, y + 1.8, -0.1, 0.05, 0.2, 0.2, 0x101010);
            }
            case DRAGON -> {
                double x = -12 + t * 8, grab = clamp((t - 1.5) * 1.5), y = 2.2 + Math.abs(x) * 0.25, flap = Math.sin(t * 9);
                box(x, y, 0, 2, 0.8, 0.9, 0x5B1E8C);
                box(x + 1.4, y + 0.3, 0, 0.8, 0.6, 0.6, 0x6E28A8);
                box(x + 1.75, y + 0.7, 0, 0.1, 0.15, 0.65, 0xFF2BD6);
                for (int i = 1; i <= 5; i++) {
                    box(x - 1 - i * 0.45, y + 0.3 + Math.sin(t * 6 + i) * 0.15, 0, 0.45, 0.35, 0.35, 0x4A1873);
                    box(x, y + 0.5 + flap * i * 0.22, 0.3 + i * 0.45, 1.4 - i * 0.18, 0.1, 0.45, 0x8E44C9);
                    box(x, y + 0.5 + flap * i * 0.22, -0.3 - i * 0.45, 1.4 - i * 0.18, 0.1, 0.45, 0x8E44C9);
                }
                if (t < 1.5) human(0, 0, 0, 1, 1, -1);
                else human(x, y - 1.6 * grab - 0.2, 0, 0.8, 1, -1);
            }
            case KRAKEN -> {
                double up = Math.min(clamp(t), clamp(3.5 - t)), sink = clamp(t - 2) * 2.6;
                box(0, 0.02, 0, 3.4, 0.05, 3.4, 0x10243F);
                for (int k = 0; k < 6; k++)
                    for (int i = 0; i < 9; i++) {
                        double r = 1.4 - (t > 1 ? clamp(t - 1) * i * 0.11 : 0), ang = k * 1.047 + i * 0.12 + Math.sin(t * 4 + k) * 0.15;
                        box(Math.cos(ang) * r, i * 0.3 * up - sink * 0.6, Math.sin(ang) * r,
                                0.4 - i * 0.03, 0.3, 0.4 - i * 0.03, i % 2 == 0 ? 0xB0306A : 0xD84C8A);
                    }
                if (t < 3) human(0, -sink, 0, 1, 1, -1);
            }
            case UFO -> {
                double y = 4.5 + Math.max(0, t - 3) * 14, lift = clamp((t - 1) / 2);
                box(0, y, 0, 3, 0.35, 3, 0x9AA5B1);
                box(0, y + 0.35, 0, 1.4, 0.5, 1.4, 0x6FF0E0);
                for (int i = 0; i < 8; i++) {
                    double ang = i * 0.785 + t * 4;
                    box(Math.cos(ang) * 1.55, y + 0.05, Math.sin(ang) * 1.55, 0.2, 0.2, 0.2, i % 2 == 0 ? 0xFFE040 : 0xFF4060);
                }
                if (t > 0.6 && t < 3)
                    for (int i = 0; i < 10; i++)
                        box(0, (i * 0.45 + t * 2) % 4.5, 0, 1.3, 0.06, 1.3, 0x8CFFB0);
                if (t < 3) human(0, lift * 3.2, 0, 1 - lift * 0.5, 1, -1);
            }
            case GOLD -> statue(t, 0xF5C518);
            case DIAMOND -> statue(t, 0x4EE6E0);
            case EMERALD -> statue(t, 0x17DD62);
            case RUBY -> statue(t, 0xE0115F);
            case OBSIDIAN -> statue(t, 0x4B2A7A);
            case STONE -> statue(t, 0x9A9A9A);
            case RAINBOW -> statue(t, java.awt.Color.HSBtoRGB((float) (t * 0.2), 0.8f, 1f) & 0xFFFFFF);
            case PHOENIX -> {
                double y = 0.5 + t * 0.9, flap = Math.sin(t * 8);
                if (t < 2) human(0, 0, 0, 1, 1, 0xFF6A10);
                box(0, y + 1, -0.6, 0.6, 0.6, 1, 0xFF8C1A);
                box(0, y + 1.5, -0.1, 0.4, 0.4, 0.4, 0xFFD23F);
                for (int i = 1; i <= 7; i++)
                    for (int side = -1; side <= 1; side += 2)
                        box(side * (0.2 + i * 0.3), y + 1.2 + flap * i * 0.18, -0.6, 0.32, 0.12, 1.1 - i * 0.1, i < 3 ? 0xFFD23F : i < 5 ? 0xFF7A18 : 0xD0280F);
                burst(y, t % 2, 30, 1, 0.1, 0xFFD23F, 0xFF4A10);
            }
            case ANGEL -> {
                double y = Math.min(t * 0.35, 3), flap = Math.sin(t * 3) * 0.1;
                human(0, y, 0, 1, 1, -1);
                for (int i = 1; i <= 8; i++)
                    for (int side = -1; side <= 1; side += 2)
                        box(side * (0.2 + i * 0.17), y + 1 + Math.sin(i * 0.4) * 0.5 + flap * i, -0.2, 0.18, 0.8 - i * 0.05, 0.08, 0xF4F8FF);
                for (int i = 0; i < 12; i++)
                    box(Math.cos(i * 0.524) * 0.4, y + 2.15, Math.sin(i * 0.524) * 0.4, 0.14, 0.08, 0.14, 0xFFD94A);
            }
            case DEMON -> {
                double up = clamp(t), down = clamp((t - 2) / 2) * 2.4;
                box(0, 0.01, 0, 2.4, 0.04, 2.4, 0x1A0005);
                human(0, -down, 0, 1, 1, -1);
                for (int k = 0; k < 6; k++) {
                    double ang = k * 1.047, h = up * 1.2 - down * 0.4;
                    double x = Math.cos(ang) * 0.6, z = Math.sin(ang) * 0.6;
                    box(x, h - 1.1, z, 0.18, 1.1, 0.18, 0x8A1020);
                    box(x * 0.8, h, z * 0.8, 0.3, 0.25, 0.3, 0xB0182C);
                    for (int f = -1; f <= 1; f++) box(x * 0.65 + f * 0.1, h + 0.2, z * 0.65, 0.07, 0.25, 0.07, 0x2A0508);
                }
            }
            case SNAKE -> {
                if (t < 4) human(0, 0, 0, 1, 1, -1);
                for (int i = 0; i < 45; i++) {
                    double h = i * 0.045 * clamp(t / 2), ang = i * 0.45 + t * 3;
                    box(Math.cos(ang) * 0.6, h, Math.sin(ang) * 0.6, 0.25, 0.22, 0.25, i % 4 < 2 ? 0x3E8E2E : 0xC9B52A);
                }
                double h = 2 * clamp(t / 2);
                box(0, h, 0.7, 0.45, 0.35, 0.6, 0x3E8E2E);
                box(0, h + 0.1, 1.1, 0.06, 0.03, 0.3, 0xE0203A);
                for (int e = -1; e <= 1; e += 2) box(e * 0.17, h + 0.3, 0.9, 0.1, 0.1, 0.1, 0xFFE030);
            }
            case WHALE -> {
                double k = (t - 2) / 1.6, y = 2.5 - k * k * 6;
                box(0, 0.01, 0, 3.6, 0.04, 3.6, 0x2A6FD6);
                if (t < 2) human(0, 0, 0, 1, 1, -1);
                box(k * 3, y, 0, 3.2, 1.5, 1.8, 0x2F5D8C);
                box(k * 3, y - 0.3, 0, 2.8, 0.4, 1.6, 0xCFE0EE);
                box(k * 3 - 2.1, y + 0.4, 0, 1.1, 0.5, 0.6, 0x2F5D8C);
                box(k * 3 - 2.8, y + 0.6, 0, 0.5, 0.2, 2, 0x25496E);
                box(k * 3 + 1.1, y + 0.9, 0.92, 0.2, 0.2, 0.05, 0x050505);
                burst(0.2, t - 2.8, 60, 2.5, 0.15, 0x6FB8FF, 0xFFFFFF);
            }
            case LASER -> {
                if (t < 3) {
                    human(0, 0, 0, 1, 1, -1);
                    for (int i = 0; i < 6; i++) {
                        double ang = i * 1.047 + t * 3, x = Math.cos(ang) * 2.4, z = Math.sin(ang) * 2.4;
                        box(x, 0.8, z, 0.35, 0.5, 0.35, 0x44444C);
                        if (t > 1) for (int n = 1; n < 12; n++)
                            box(x * (1 - n / 12.0), 1.1, z * (1 - n / 12.0), 0.09, 0.09, 0.09, 0xFF1030);
                    }
                }
                burst(1, t - 3, 90, 2.5, 0.12, 0xFF1030, 0xFFB0B0);
            }
            case SWORDS -> {
                human(0, 0, 0, 1, 1, -1);
                for (int i = 0; i < 8; i++) {
                    double ang = i * 0.785, x = Math.cos(ang) * 0.9, z = Math.sin(ang) * 0.9;
                    double y = Math.max(0, 7 - Math.max(0, t - i * 0.2) * 9);
                    box(x, y, z, 0.16, 1, 0.05, 0xD8E4EC);
                    box(x, y + 1, z, 0.5, 0.1, 0.12, 0xE0B020);
                    box(x, y + 1.1, z, 0.1, 0.35, 0.1, 0x6B4020);
                }
            }
            case BALLOONS -> {
                double y = Math.max(0, t - 1) * 1.2;
                human(0, y, 0, 1, 1, -1);
                int[] colors = {0xFF3050, 0x30A0FF, 0xFFD030, 0x40D060, 0xC050FF};
                for (int i = 0; i < 5; i++) {
                    double x = (i - 2) * 0.45, h = y + 3 + rnd(i) * 0.6;
                    box(x * 0.5, y + 2, 0, 0.03, h - y - 2, 0.03, 0xEEEEEE);
                    box(x, h, 0, 0.45, 0.55, 0.45, colors[i]);
                    box(x - 0.1, h + 0.3, 0.23, 0.1, 0.15, 0.02, 0xFFFFFF);
                }
            }
            case VOLCANO -> {
                for (int i = 0; i < 5; i++) box(0, i * 0.3, 0, 2.6 - i * 0.4, 0.3, 2.6 - i * 0.4, i < 4 ? 0x4A342A : 0xFF5A10);
                human(0, 1.5 + Math.max(0, Math.sin(clamp((t - 1) / 3) * Math.PI)) * 4, 0, 0.8, 1, -1);
                burst(1.5, t - 1, 90, 2.8, 0.2, 0xFF5A10, 0xFFC020, 0x333333);
            }
            case CAGE -> {
                double y = Math.max(0, 6 - t * 8);
                human(0, 0, 0, 1, 1, -1);
                box(0, y + 2.2, 0, 1.6, 0.15, 1.6, 0x3A3A42);
                for (int i = -3; i <= 3; i++)
                    for (int side = -1; side <= 1; side += 2) {
                        box(i * 0.25, y, side * 0.75, 0.07, 2.2, 0.07, 0x8A8F99);
                        box(side * 0.75, y, i * 0.25, 0.07, 2.2, 0.07, 0x8A8F99);
                    }
            }
            case BUTTERFLIES -> {
                if (t < 3) human(0, 0, 0, 1, 1 - clamp(t - 1) * 0.0, -1);
                for (int i = 0; i < 24; i++) {
                    double out = Math.max(0, t - 2) * 0.6, r = 0.6 + rnd(i) * 0.6 + out, ang = i + t * 2;
                    double x = Math.cos(ang) * r, z = Math.sin(ang) * r, y = rnd(i + 3) * 2 + out, w = 0.06 + Math.abs(Math.sin(t * 12 + i)) * 0.1;
                    int col = i % 3 == 0 ? 0xFF8A20 : i % 3 == 1 ? 0x3FA0FF : 0xD060FF;
                    box(x - w / 2, y, z, w, 0.03, 0.18, col);
                    box(x + w / 2, y, z, w, 0.03, 0.18, col);
                    box(x, y, z, 0.03, 0.05, 0.2, 0x181818);
                }
            }
            case CHERRY -> {
                double grow = clamp(t / 2);
                human(0, 0, 0.6, 1, 1, -1);
                box(0, 0, -0.4, 0.4, 2.6 * grow, 0.4, 0x5A3A28);
                for (int i = 0; i < 40; i++)
                    box(rnd(i) * 2.4 - 1.2, 2.3 * grow + rnd(i + 1), rnd(i + 2) * 2 - 1.2, 0.45 * grow, 0.35 * grow, 0.45 * grow, i % 3 == 0 ? 0xFFD1E3 : 0xF59AC2);
                for (int i = 0; i < 30; i++)
                    box(rnd(i + 5) * 3 - 1.5, 3 - (t * 0.7 + rnd(i + 8) * 3) % 3, rnd(i + 6) * 3 - 1.5, 0.1, 0.03, 0.1, 0xFFB7D5);
            }
            case MATRIX -> {
                pour = clamp(t / 2);
                if (t < 4) human(0, 0, 0, 1, 1, 0x20FF60);
                pour = 1;
                for (int i = 0; i < 60; i++) {
                    double h = 4 - (t * (1 + rnd(i)) + rnd(i + 4) * 4) % 4;
                    box(rnd(i + 1) * 2 - 1, h, rnd(i + 2) * 2 - 1, 0.05, 0.22, 0.05, i % 5 == 0 ? 0xD0FFD8 : 0x10C040);
                }
            }
            case PIANO -> {
                double y = Math.max(0.3, 9 - 9 * t * t);
                human(0, 0, 0, 1, Math.max(0.15, Math.min(1, y / 1.9)), -1);
                box(0, y, 0, 1.9, 1, 0.9, 0x141418);
                box(0, y + 0.45, 0.55, 1.8, 0.1, 0.3, 0xF4F4F0);
                for (int i = -5; i <= 5; i++) box(i * 0.16, y + 0.55, 0.5, 0.07, 0.05, 0.18, 0x101010);
                burst(0.3, t - 1, 40, 2.5, 0.15, 0xF4F4F0, 0x141418, 0x8B5A2B);
            }
            case PORTAL -> {
                double go = clamp((t - 1.5) / 1.5);
                for (int i = 0; i < 28; i++) {
                    double ang = i * 0.2244 + t * 2;
                    box(Math.cos(ang) * 0.9, 1.2 + Math.sin(ang) * 1.3, -1, 0.28, 0.28, 0.28, i % 2 == 0 ? 0x30C0FF : 0x8040FF);
                }
                for (int i = 0; i < 30; i++) box(rnd(i) * 1.4 - 0.7, 0.3 + rnd(i + 1) * 1.8 + Math.sin(t * 4 + i) * 0.1, -1.05, 0.2, 0.2, 0.05, 0x1A1050);
                if (go < 1) human(0, go * 0.5, -go, 1 - go * 0.8, 1, -1);
            }
            case ICE -> {
                double melt = clamp((t - 1.2) / 2.8);
                human(0, 0, 0, 1.05 + melt * 0.4, 1 - melt * 0.93, 0x9FDCFF);
                box(0, 0.01, 0, 0.3 + melt * 2.4, 0.06, 0.3 + melt * 2.4, 0x4DA6FF);
                for (int i = 0; i < 14; i++)
                    box(rnd(i) - 0.5, Math.max(0, 2 * (1 - melt) - (t * 1.5 + rnd(i + 3) * 2) % 2), rnd(i + 8) - 0.5,
                            0.07, 0.14, 0.07, 0x7CC4FF);
            }
            case HAMMER -> {
                double hit = clamp((t - 0.7) * 2.5), y = 6 - hit * 5.6;
                human(0, 0, 0, 1 + hit * 0.6, 1 - hit * 0.9, -1);
                if (t < 3) {
                    box(0, y, 0, 2.2, 1.3, 1.4, 0x8A8F99);
                    box(0, y + 1.3, 0, 0.3, 2.6, 0.3, 0x8B5A2B);
                }
                burst(0.2, t - 1.1, 30, 3, 0.18, 0x9C8F7A, 0x6E6456);
            }
            case ANVIL -> {
                double y = Math.max(0.2, 9 - 9 * t * t);
                human(0, 0, 0, 1, Math.max(0.12, Math.min(1, y / 1.9)), -1);
                box(0, y, 0, 0.9, 0.25, 0.6, 0x3A3A40);
                box(0, y + 0.25, 0, 0.4, 0.35, 0.4, 0x2E2E33);
                box(0, y + 0.6, 0, 1.3, 0.4, 0.7, 0x45454C);
                burst(0.1, t - 1, 20, 2.5, 0.14, 0xB0B0B0);
            }
            case ROCKET -> {
                double y = t < 1 ? 0 : (t - 1) * (t - 1) * 5;
                human(0, y, 0, 1, 1, -1);
                box(0, y + 0.6, 0.42, 0.45, 1.1, 0.45, 0xE8E8E8);
                box(0, y + 1.7, 0.42, 0.3, 0.3, 0.3, 0xE03030);
                for (int i = 0; i < 12; i++) {
                    double s = 0.35 - i * 0.025;
                    box(Math.sin(i * 7 + t * 20) * 0.1, y + 0.4 - i * 0.3, 0.42, s, s, s, i < 4 ? 0xFFE040 : i < 8 ? 0xFF7A18 : 0x777777);
                }
                burst(y + 1, t - 2.6, 60, 3, 0.2, 0xFF4060, 0xFFE040, 0x40C0FF);
            }
            case METEOR -> {
                double k = clamp(1 - t / 1.3);
                if (t < 1.3) {
                    human(0, 0, 0, 1, 1, -1);
                    box(k * 8, k * 12, 0, 1.6, 1.6, 1.6, 0x5A3A2A);
                    for (int i = 1; i < 10; i++)
                        box(k * 8 + i * 0.5, k * 12 + i * 0.75, 0, 1.3 - i * 0.12, 1.3 - i * 0.12, 1.3 - i * 0.12, i < 5 ? 0xFFB020 : 0xE0401A);
                }
                burst(0.3, t - 1.3, 90, 4, 0.25, 0xFF7A18, 0x5A3A2A, 0xFFE040);
                if (t > 1.3) box(0, 0.02, 0, 3, 0.05, 3, 0x241610);
            }
            case LIGHTNING -> {
                if (t < 0.8 && (int) (t * 12) % 2 == 0)
                    for (int i = 0; i < 16; i++)
                        box((rnd(i) - 0.5) * 0.9, i * 0.6, (rnd(i + 30) - 0.5) * 0.9, 0.22, 0.65, 0.22, 0xE8F4FF);
                if (t < 3) human(0, 0, 0, 1, 1, t > 0.7 ? 0x1A1A1A : -1);
                burst(1, t - 3, 60, 1.5, 0.12, 0x222222, 0x555555);
            }
            case HOLE -> {
                double s = Math.min(clamp(t), clamp(4 - t));
                box(0, 2.6 - 0.45 * s, 0, 0.9 * s, 0.9 * s, 0.9 * s, 0x050008);
                for (int i = 0; i < 60; i++) {
                    double r = 0.6 + ((rnd(i) * 2.4 - t * 0.9) % 2.4 + 2.4) % 2.4, ang = i + t * 5 / r;
                    box(Math.cos(ang) * r * s, 2.6 + Math.sin(ang) * r * 0.2, Math.sin(ang) * r * s, 0.12, 0.12, 0.12, i % 2 == 0 ? 0x9B30FF : 0xFF8A20);
                }
                double pull = clamp((t - 0.8) / 1.5);
                if (pull < 1) human(0, pull * 2.4, 0, 1 - pull, 1 + pull, -1);
            }
            case TORNADO -> {
                for (int i = 0; i < 70; i++) {
                    double h = i * 0.06, r = 0.3 + h * 0.35, ang = i * 0.9 + t * 9;
                    box(Math.cos(ang) * r, h, Math.sin(ang) * r, 0.25, 0.14, 0.25, i % 3 == 0 ? 0x8A8A8A : 0xD0D0D0);
                }
                human(Math.cos(t * 7) * clamp(t), Math.min(t * 1.6, 9), Math.sin(t * 7) * clamp(t), 0.8, 1, -1);
            }
            case FIRE -> {
                for (int i = 0; i < 90; i++) {
                    double h = (rnd(i) * 3 + t * 3) % 3, s = 0.28 * (1 - h / 3.5), ang = rnd(i + 4) * 6.283;
                    box(Math.cos(ang) * 0.7, h, Math.sin(ang) * 0.7, s, s * 1.6, s, h < 1 ? 0xFFE040 : h < 2 ? 0xFF7A18 : 0xD02810);
                }
                human(0, 0, 0, 1, 1 - clamp((t - 2) / 2) * 0.9, 0x2A1208);
            }
            case GRAVE -> {
                double up = clamp(t / 0.7), y = -1.3 + up * 1.3;
                box(0, y, 0, 1, 1.1, 0.25, 0x85888C);
                box(0, y + 1.1, 0, 0.7, 0.25, 0.25, 0x85888C);
                box(0, y + 0.45, -0.14, 0.5, 0.12, 0.03, 0x303030);
                box(0, y + 0.25, -0.14, 0.12, 0.65, 0.03, 0x303030);
                box(0, 0.01, -0.9, 1, 0.12, 1.5, 0x5A3D26);
                if (t > 1) {
                    double g = t - 1, gy = g * 0.9, x = Math.sin(g * 3) * 0.4;
                    box(x, gy + 0.5, -0.8, 0.6, 0.8, 0.4, 0xEAF6FF);
                    box(x - 0.13, gy + 1, -1.01, 0.1, 0.14, 0.03, 0x101020);
                    box(x + 0.13, gy + 1, -1.01, 0.1, 0.14, 0.03, 0x101020);
                    for (int i = -1; i <= 1; i++) box(x + i * 0.21, gy + 0.25, -0.8, 0.16, 0.25, 0.3, 0xD6E8F5);
                }
            }
            case HEARTS -> {
                String[] shape = {"0110110", "1111111", "1111111", "0111110", "0011100", "0001000"};
                for (int n = 0; n < 6; n++) {
                    double s = n == 0 ? 0.22 : 0.07, y = (n == 0 ? 2 : rnd(n)) + t * 0.5, ang = n * 1.26 + t;
                    double ox = n == 0 ? 0 : Math.cos(ang) * 1.2, oz = n == 0 ? 0 : Math.sin(ang) * 1.2;
                    for (int r = 0; r < 6; r++)
                        for (int c = 0; c < 7; c++)
                            if (shape[r].charAt(c) == '1')
                                box(ox + (c - 3) * s, y + (5 - r) * s, oz, s, s, s, 0xFF2D55);
                }
            }
            case CONFETTI -> {
                for (int w = 0; w < 3; w++)
                    burst(1.2, t - w * 0.6, 80, 2.5, 0.1, 0xFF4060, 0xFFE040, 0x40C0FF, 0x50E070, 0xC060FF);
            }
            case SHATTER -> {
                if (t < 0.8) human(Math.sin(t * 60) * 0.05 * t, 0, 0, 1, 1, -1);
                burst(1, t - 0.8, 110, 3, 0.16, SKIN, SHIRT, PANTS);
            }
            default -> {}
        }
    }

    private static void trex(double t) {
        double walk = clamp(t / 1.3), bite = clamp((t - 1.3) / 0.35), lift = clamp((t - 1.9) / 0.6);
        double sink = clamp((t - 3.5)) * 6;
        double z = 7 - walk * 5.6, bob = walk < 1 ? Math.abs(Math.sin(t * 9)) * 0.15 : 0;
        double y = bob - sink;
        double headY = 2.9 - bite * 2.1 + lift * 2.3, headZ = z - 1.1;
        double open = t < 1.65 ? 0.9 * clamp((t - 0.6) / 0.6) : t < 1.9 ? 0.15 : Math.abs(Math.sin(t * 10)) * 0.3 * clamp(3.2 - t);
        int skin = 0x4E7A32, dark = 0x3B5E26, belly = 0xB9B36A;
        for (int side = -1; side <= 1; side += 2) {
            double step = walk < 1 ? Math.sin(t * 9 + side) * 0.35 : 0;
            box(side * 0.55, y + 0.8, z + 1.3 + step, 0.5, 1.1, 0.8, skin);
            box(side * 0.55, y, z + 1.2 + step, 0.35, 0.9, 0.35, dark);
            box(side * 0.55, y, z + 0.9 + step, 0.45, 0.2, 0.8, dark);
            box(side * 0.6, y + 1.7, z + 0.2, 0.18, 0.18, 0.7, dark);
            // Augen und Zähne
            box(side * 0.52, headY + 0.55, headZ - 0.1, 0.04, 0.2, 0.2, 0xFFD400);
            for (int i = 0; i < 5; i++) {
                box(side * 0.36, headY - 0.2, headZ - 1.3 + i * 0.24, 0.09, 0.22, 0.09, 0xFFFFFF);
                box(side * 0.32, headY - 0.55 - open, headZ - 1.25 + i * 0.24, 0.09, 0.2, 0.09, 0xFFFFFF);
            }
        }
        box(0, y + 1.6, z + 1.2, 1.2, 1.2, 1.7, skin);
        box(0, y + 1.5, z + 1.0, 1.0, 0.3, 1.4, belly);
        for (int i = 0; i < 6; i++)
            box(0, y + 1.8 - i * 0.12, z + 2.3 + i * 0.55, 0.8 - i * 0.11, 0.75 - i * 0.1, 0.6, i % 2 == 0 ? skin : dark);
        for (int i = 1; i <= 4; i++) { // Hals folgt dem Kopf
            double k = i / 5.0;
            box(0, (y + 2.0) * (1 - k) + headY * k, (z + 0.5) * (1 - k) + (headZ + 0.3) * k, 0.8, 0.8, 0.5, skin);
        }
        box(0, headY, headZ, 1.0, 0.85, 1.1, skin);
        box(0, headY, headZ - 0.95, 0.8, 0.55, 0.9, skin);
        box(0, headY - 0.35 - open, headZ - 0.6, 0.75, 0.25, 1.6, belly);
        if (t < 1.65) human(0, 0, 0, 1, 1, -1);
        else if (t < 2.5) human(0, headY - 0.9, headZ - 1.0, 0.6, 1, -1);
    }
}
