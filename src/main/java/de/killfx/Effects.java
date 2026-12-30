package de.killfx;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.*;

/** Alle Effekte sind eigene Würfelmodelle - keine Partikel, keine Minecraft-Figuren. */
public class Effects {
    private record Active(Effect type, Vec3d pos, float yaw, long start, int[] skin) {}
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static Active cur;
    private static final int SKIN = 0xE0A87E, SHIRT = 0x2FA8A8, PANTS = 0x3B3F99;

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Effects::render);
    }

    public static void clear() { ACTIVE.clear(); DOLLS.clear(); MESHES.clear(); }

    public static void play(Effect type, ClientWorld world, Vec3d pos, float yaw, UUID victim) {
        if (type == Effect.NONE) return;
        while (ACTIVE.size() >= Config.get(1)) ACTIVE.remove(0);
        ACTIVE.add(new Active(type, pos, yaw, System.currentTimeMillis(), Skins.get(victim)));
        String own = switch (type) {
            case TREX, DRAGON, CROCODILE -> "roar";
            case NUKE, METEOR, ROCKET, FIREWORKS, VOLCANO, TRAIN, FIST -> "boom";
            case LIGHTNING -> "thunder";
            case SHARK, WHALE, KRAKEN -> "splash";
            case FUN_CAT, CATBED -> "meow";
            case FUN_DOG -> "woof";
            case DOGBOWL -> "crunch";
            default -> type.name().startsWith("DROP_") ? "boom" : type.name().startsWith("CIRCLE_") ? "chime" : type.name().startsWith("RAG_") || type.motion >= 0 ? "whoosh" : "chime";
        };
        if (type == Effect.TOAST) own = "bonk";
        if (type == Effect.PLANE) own = "boom";
        if (type == Effect.BLOBFISH) own = "splash";
        if (type == Effect.COINFALL) own = "boom";
        if (type == Effect.BANANARAIN) own = "boing";
        if (type == Effect.FART) own = "trombone";
        if (type == Effect.COLLAR) own = "chime";
        if (type == Effect.SANDWORM) own = "roar";
        if (type == Effect.BANANA) own = "boing";
        if (type.name().startsWith("Y9_"))
            own = new String[]{"airhorn", "trombone", "fanfare", "arcade", "drumroll", "boing", "bonk", "tada", "suspense"}[type.motion];
        SoundEvent sound = type == Effect.ANVIL || type == Effect.HAMMER
                ? SoundEvents.BLOCK_ANVIL_LAND : SoundEvent.of(Identifier.of("killfx", own));
        world.playSoundClient(pos.x, pos.y, pos.z, sound, SoundCategory.PLAYERS, Config.get(4) / 100f, 1f, false);
    }

    private static final Identifier WHITE = Identifier.of("killfx", "textures/white.png");
    private static WorldRenderContext ctx;
    private static Vec3d camera, ro, rx, ry, rz;
    private static double yaw;
    private static final class Mesh { float[] xyz = new float[3072]; int[] color = new int[1024], light = new int[1024]; int n; long built; }
    private static final Map<Active, Mesh> MESHES = new IdentityHashMap<>();
    private static Mesh mesh;
    private static boolean hideHuman;
    private static int detail;
    private static int worldLight;
    private static boolean skinPass;
    private static double dissolve, drift;
    private static int dust;

    private static void render(WorldRenderContext context) {
        ctx = context;
        camera = context.worldState().cameraRenderState.pos;
        long now = System.currentTimeMillis();
        ACTIVE.removeIf(a -> now - a.start > life(a.type) * 1000);
        MESHES.keySet().removeIf(k -> ACTIVE.stream().noneMatch(x -> x == k));
        for (Active a : ACTIVE) {
            cur = a;
            yaw = a.yaw;
            dissolve = 0;
            double far = camera.distanceTo(a.pos);
            if (far > Config.get(0)) continue;
            detail = Math.max(1, (far < 10 ? 10 : far < 24 ? 5 : 2) * Config.get(2) / 3);
            var world = MinecraftClient.getInstance().world;
            worldLight = world == null ? 0xF000F0
                    : WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(a.pos.add(0, 1, 0)));
            ry = null;
            pour = 1;
            double t = (now - a.start) / 1000.0;
            time = t;
            remaining = life(a.type) - t;
            alpha = (int) (255 * Math.max(0.02, Math.min(1, remaining)));
            Mesh cached = MESHES.computeIfAbsent(a, key -> new Mesh());
            if (now - cached.built >= 33) {
                cached.built = now;
                cached.n = 0;
                mesh = cached;
                draw(a.type, t);
            }
            replay(cached);
        }
    }

    private static int alpha = 255;

    private static double time, remaining;

    private static double life(Effect type) {
        int s = Times.get(type);
        return s == 0 ? Double.MAX_VALUE : s;
    }

    private static double clamp(double v) { // weich anfahren und abbremsen
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }
    private static double rnd(int i) { double v = Math.sin(i * 12.9898 + 1.3) * 43758.5453; return v - Math.floor(v); }

    private static Vec3d at(double x, double y, double z) {
        double r = Math.toRadians(yaw), c = Math.cos(r), s = Math.sin(r);
        return cur.pos.add(x * c - z * s, y, x * s + z * c);
    }

    private static int shade(int rgb, double f) {
        int r = (int) (((rgb >> 16) & 255) * f), g = (int) (((rgb >> 8) & 255) * f), b = (int) ((rgb & 255) * f);
        return alpha << 24 | r << 16 | g << 8 | b;
    }

    private static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        Mesh m = mesh;
        if (m.n + 4 > m.color.length) {
            m.xyz = Arrays.copyOf(m.xyz, m.xyz.length * 2);
            m.color = Arrays.copyOf(m.color, m.color.length * 2);
            m.light = Arrays.copyOf(m.light, m.light.length * 2);
        }
        int light = skinPass || !glows() ? worldLight : 0xF000F0;
        for (Vec3d p : new Vec3d[]{a, b, c, d}) {
            m.xyz[m.n * 3] = (float) (p.x - cur.pos.x);
            m.xyz[m.n * 3 + 1] = (float) (p.y - cur.pos.y);
            m.xyz[m.n * 3 + 2] = (float) (p.z - cur.pos.z);
            m.color[m.n] = color;
            m.light[m.n++] = light;
        }
    }

    private static void replay(Mesh m) {
        VertexConsumer buffer = ctx.consumers().getBuffer(alpha >= 255
                ? RenderLayers.entityCutoutNoCull(WHITE) : RenderLayers.entityTranslucent(WHITE));
        MatrixStack.Entry entry = ctx.matrices().peek();
        float ox = (float) (cur.pos.x - camera.x), oy = (float) (cur.pos.y - camera.y), oz = (float) (cur.pos.z - camera.z);
        for (int i = 0; i < m.n; i++)
            buffer.vertex(entry, m.xyz[i * 3] + ox, m.xyz[i * 3 + 1] + oy, m.xyz[i * 3 + 2] + oz)
                    .color(m.color[i] & 0xFFFFFF | alpha << 24).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV)
                    .light(m.light[i]).normal(entry, 0, 1, 0);
    }

    private static boolean glows() {
        return switch (cur.type) {
            case LIGHTNING, LASER, SUNBEAM, NUKE, FIREWORKS, METEOR, FIRE -> true;
            default -> cur.type.motion >= 0 && !cur.type.name().startsWith("PET_");
        };
    }

    /** Quader: Mitte unten (x, y, z), Größe w/h/d. */
    private static void box(double x, double y, double z, double w, double h, double d, int rgb) {
        if (w <= 0 || h <= 0 || d <= 0) return;
        double x0 = x - w / 2, x1 = x + w / 2, y1 = y + h, z0 = z - d / 2, z1 = z + d / 2;
        Vec3d a = rig(x0, y, z0), b = rig(x1, y, z0), c = rig(x1, y, z1), e = rig(x0, y, z1);
        Vec3d f = rig(x0, y1, z0), g = rig(x1, y1, z0), i = rig(x1, y1, z1), j = rig(x0, y1, z1);
        // unsichtbare Rückseiten gar nicht erst berechnen
        double r = Math.toRadians(yaw), dx = camera.x - cur.pos.x, dz = camera.z - cur.pos.z;
        double lx = dx * Math.cos(r) + dz * Math.sin(r), ly = camera.y - cur.pos.y, lz = dz * Math.cos(r) - dx * Math.sin(r);
        boolean all = ry != null;
        if (all || ly > y1) face(f, g, i, j, rgb, 1.0);
        if (all || ly < y) face(a, b, c, e, rgb, 0.5);
        if (all || lz < z0) face(a, b, g, f, rgb, 0.8);
        if (all || lz > z1) face(e, c, i, j, rgb, 0.8);
        if (all || lx < x0) face(a, e, j, f, rgb, 0.65);
        if (all || lx > x1) face(b, c, i, g, rgb, 0.65);
    }

    private static void face(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int rgb, double light) {
        int min = detail >= 5 ? 2 : 1;
        int n = (int) Math.max(min, Math.min(detail, a.distanceTo(b) / 0.125));
        int m = (int) Math.max(min, Math.min(detail, a.distanceTo(d) / 0.125));
        for (int u = 0; u < n; u++)
            for (int v = 0; v < m; v++) {
                double u0 = (double) u / n, u1 = (u + 1.0) / n, v0 = (double) v / m, v1 = (v + 1.0) / m;
                double grain = rnd(u * 7 + v * 13 + (rgb & 1023)), patch = rnd(u / 2 * 31 + v / 2 * 17 + (rgb >> 8 & 511));
                double shine = m > 1 ? (double) v / (m - 1) : 0.5;
                int tone = grain > 0.5 ? mix(rgb, 0xFFF2C0, (grain - 0.5) * 0.25) : mix(rgb, 0x201040, (0.5 - grain) * 0.3);
                double pick = rnd(u * 53 + v * 91 + (rgb >> 3 & 255));
                if (pick > 0.82) tone = mix(tone, (rgb >> 8 | rgb << 16) & 0xFFFFFF, 0.14); // Farbtupfer
                else if (pick < 0.14) tone = mix(tone, 0xFFFFFF, 0.18);
                double noise = 0.8 + 0.09 * patch + 0.16 * shine;
                if (n > 2 && m > 2) {
                    if (u == 0 || v == 0) noise *= 0.82;
                    else if (u == n - 1 || v == m - 1) tone = mix(tone, 0xFFFFFF, 0.14);
                }
                quad(a.lerp(b, u0).lerp(d.lerp(c, u0), v0), a.lerp(b, u1).lerp(d.lerp(c, u1), v0),
                        a.lerp(b, u1).lerp(d.lerp(c, u1), v1), a.lerp(b, u0).lerp(d.lerp(c, u0), v1),
                        shade(tone, Math.min(1, light * noise)));
            }
    }

    private static double px, py, baseY, pour = 1;
    private static int tint;

    private static void human(double x, double y, double z, double s, double sy, int color) {
        if (hideHuman) return;
        px = 0.059 * s;
        py = px * sy;
        baseY = y;
        tint = color;
        if (s <= 0 || sy <= 0) return;
        limb(x - 2 * px, y, z, 4, 12, 4, 0, 16, 0, 32);
        limb(x + 2 * px, y, z, 4, 12, 4, 16, 48, 0, 48);
        limb(x, y + 12 * py, z, 8, 12, 4, 16, 16, 16, 32);
        limb(x - (4 + arm() / 2.0) * px, y + 12 * py, z, arm(), 12, 4, 40, 16, 40, 32);
        limb(x + (4 + arm() / 2.0) * px, y + 12 * py, z, arm(), 12, 4, 32, 48, 48, 48);
        limb(x, y + 24 * py, z, 8, 8, 8, 0, 0, 32, 0);
    }

    private static void limb(double x, double y, double z, int w, int h, int d, int u, int v, int ou, int ov) {
        part(x, y, z, w, h, d, u, v, 0);
        part(x, y, z, w, h, d, ou, ov, 0.3 * px);
    }

    private static boolean overlay;

    private static void part(double cx, double y, double cz, int w, int h, int d, int u, int v, double g) {
        overlay = g > 0;
        double x0 = cx - w * px / 2 - g, x1 = cx + w * px / 2 + g, z0 = cz - d * px / 2 - g, z1 = cz + d * px / 2 + g;
        double y1 = y + h * py + g, pw = (x1 - x0) / w, ph = (y1 - y + g) / h, pd = (z1 - z0) / d;
        for (int r = 0; r < h; r++) {
            double top = y1 - r * ph, low = top - ph;
            for (int c = 0; c < w; c++) {
                double a = x0 + c * pw, b = x1 - c * pw;
                pixel(u + d + c, v + d + r, 0.85, a, top, z1, a + pw, top, z1, a + pw, low, z1, a, low, z1);
                pixel(u + 2 * d + w + c, v + d + r, 0.75, b, top, z0, b - pw, top, z0, b - pw, low, z0, b, low, z0);
            }
            for (int c = 0; c < d; c++) {
                double a = z0 + c * pd, b = z1 - c * pd;
                pixel(u + c, v + d + r, 0.65, x0, top, a, x0, top, a + pd, x0, low, a + pd, x0, low, a);
                pixel(u + d + w + c, v + d + r, 0.65, x1, top, b, x1, top, b - pd, x1, low, b - pd, x1, low, b);
            }
        }
        for (int r = 0; r < d; r++)
            for (int c = 0; c < w; c++) {
                double a = x0 + c * pw, e = z0 + r * pd;
                pixel(u + d + c, v + r, 1.0, a, y1, e, a + pw, y1, e, a + pw, y1, e + pd, a, y1, e + pd);
                double low = y - g;
                pixel(u + d + w + c, v + r, 0.5, a, low, e, a + pw, low, e, a + pw, low, e + pd, a, low, e + pd);
            }
    }

    private static void pixel(int u, int v, double light, double ax, double ay, double az, double bx, double by,
                              double bz, double cx, double cy, double cz, double dx, double dy, double dz) {
        int argb = cur.skin[v * 64 + u];
        if (overlay && (argb >>> 24) < 128) return;
        int rgb = argb & 0xFFFFFF;
        if (dissolve > 0) {
            double seed = rnd((int) (ax * 97 + ay * 131 + az * 57) + u * 7 + v * 13), gone = dissolve * 1.6 - seed;
            if (gone > 0) {
                if (gone > 0.6) return;
                double mx = Math.cos(seed * 40) * gone, mz = Math.sin(seed * 40) * gone, up = gone * gone * 4 * drift;
                ax += mx; bx += mx; cx += mx; dx += mx;
                az += mz; bz += mz; cz += mz; dz += mz;
                ay += up; by += up; cy += up; dy += up;
                rgb = mix(rgb, dust, Math.min(1, gone * 3));
            }
        }
        double edge = pour * 35 * py - rnd(u * 31 + v * 7) * 3 * py, h = ay - baseY;
        if (tint >= 0 && h <= edge) {
            double lum = (((rgb >> 16) & 255) * 0.3 + ((rgb >> 8) & 255) * 0.6 + (rgb & 255) * 0.1) / 255.0;
            int m = 0;
            for (int sh = 16; sh >= 0; sh -= 8)
                m |= (int) (Math.min(255, ((tint >> sh) & 255) * (0.35 + lum)) * 0.85
                        + ((rgb >> sh) & 255) * 0.15) << sh;
            rgb = switch (cur.type) {
                case LAVA -> rnd(u * 3 + v * 5 + (int) (time * 3)) > 0.82 ? 0xFFC020 : m;
                case CANDY -> ((u + v) / 2) % 2 == 0 ? mix(m, 0xFFFFFF, 0.75) : m;
                case GALAXY -> rnd(u * 13 + v * 29) > 0.92 ? 0xFFFFFF : mix(m, 0x8030C0, rnd(u / 3 + v / 3 * 9) * 0.6);
                case WOOD -> v % 3 == 0 ? mix(m, 0x3A200C, 0.45) : m;
                case NEON -> mix(m, 0xFFFFFF, 0.3 + 0.3 * Math.sin(time * 4 + v));
                default -> m;
            };
            if (Math.abs((u + v) * 0.012 + h * 0.3 - (time * 0.7) % 3) < 0.06) rgb = mix(rgb, 0xFFFFFF, 0.6);
            if (pour < 1 && h > edge - 1.5 * py) rgb = mix(rgb, 0xFFFFFF, 0.55); // leuchtende Kante
        }
        skinPass = true;
        quad(rig(ax, ay, az), rig(bx, by, bz), rig(cx, cy, cz), rig(dx, dy, dz), shade(rgb, Math.min(1, light)));
        skinPass = false;
    }

    private static int mix(int a, int b, double f) {
        int m = 0;
        for (int sh = 16; sh >= 0; sh -= 8)
            m |= (int) (((a >> sh) & 255) * (1 - f) + ((b >> sh) & 255) * f) << sh;
        return m;
    }

    /** Midas-Verwandlung: der Spieler wird von unten nach oben zum Material. */
    private static void statue(double t, int color) {
        pour = clamp((t - 0.3) / 4);
        human(0, 0, 0, 1, 1, color);
        double front = pour * 1.9;
        pour = 1;
        for (int i = 0; i < 20; i++) {
            double blink = Math.max(0, Math.sin(t * 5 + i * 2)) * 0.07, a = i * 2.4 + t;
            double y = t < 4.3 ? front + rnd(i) * 0.3 - 0.15 : rnd(i + 5) * 2;
            box(Math.cos(a) * 0.55, y, Math.sin(a) * 0.4, blink, blink, blink, mix(color, 0xFFFFFF, 0.7));
        }
    }

    /** Symbole und Stürme. */
    private static void extra(Effect e, double t) {
        if (e.rows != null) {
            String[] rows = e.rows.split(",");
            human(0, 0, 0, 1, 1, t > 1 ? e.color : -1);
            double grow = clamp(t), turn = Math.cos(t * 2.5);
            for (int n = 0; n < 5; n++) {
                double s = (n == 0 ? 0.2 : 0.05) * grow, a = n * 1.571 + t * 2;
                double ox = n == 0 ? 0 : Math.cos(a) * 1.3, oz = n == 0 ? 0 : Math.sin(a) * 1.3;
                double oy = n == 0 ? 2.2 + grow * 0.5 + Math.sin(t * 2) * 0.1 : 0.9 + Math.sin(a * 2) * 0.3;
                for (int r = 0; r < 7; r++) {
                    int bits = Integer.parseInt(rows[r], 16);
                    for (int c = 0; c < 7; c++)
                        if ((bits & (64 >> c)) != 0)
                            box(ox + (c - 3) * s * turn, oy + (6 - r) * s, oz + (c - 3) * s * Math.sin(t * 2.5),
                                    s, s, s, r < 2 ? mix(e.color, 0xFFFFFF, 0.35) : r > 4 ? mix(e.color, 0, 0.25) : e.color);
                }
            }
            burst(3, t - 1, 30, 1.5, 0.08, e.color, 0xFFFFFF);
        } else if (e.motion >= 0) {
            human(0, 0, 0, 1, 1, -1);
            double grow = clamp(t / 1.5);
            for (int i = 0; i < 90; i++) {
                double a = rnd(i) * 6.283, r = 0.4 + rnd(i + 1) * 1.6, p = (t * 0.35 + rnd(i + 2)) % 1;
                double x = Math.cos(a) * r, z = Math.sin(a) * r, y;
                if (e.motion == 0) y = 4 * (1 - p);
                else if (e.motion == 1) y = 4 * p;
                else if (e.motion == 2) { y = p * 3; x = Math.cos(a + t * 4) * r; z = Math.sin(a + t * 4) * r; }
                else if (e.motion == 3) {
                    double w = a + t * (2 + rnd(i + 3) * 2), tilt = (i % 3) * 1.047;
                    x = Math.cos(w) * 1.2; z = Math.sin(w) * 1.2 * Math.cos(tilt); y = 1.1 + Math.sin(w) * 1.2 * Math.sin(tilt);
                } else { x *= 2 * (1 - p); z *= 2 * (1 - p); y = 1.1 + (rnd(i + 3) - 0.5) * 3 * (1 - p); }
                double s = (0.06 + rnd(i + 4) * 0.1) * grow;
                box(x, y, z, s, s, s, i % 2 == 0 ? e.color : e.color2);
                if (e.motion == 0 || e.motion == 1) box(x, y + (e.motion == 0 ? s : -s), z, s * 0.5, s, s * 0.5, mix(e.color, 0xFFFFFF, 0.5));
            }
        }
    }

    private static void burst(double y, double t, int n, double speed, double size, int... colors) {
        if (t < 0) return;
        var me = net.minecraft.client.MinecraftClient.getInstance().player;
        for (int i = 0; i < n * Config.get(3) / 100; i++) {
            double ang = rnd(i) * 6.283, v = speed * (0.3 + rnd(i + 99)), up = rnd(i + 7) * 2 * speed;
            double land = (up + Math.sqrt(up * up + 16 * Math.max(0, y))) / 8, tc = Math.min(t, land);
            double x = Math.cos(ang) * v * tc, z = Math.sin(ang) * v * tc;
            double h = Math.max(0, y + up * tc - 4 * tc * tc), s = size * clamp(remaining);
            if (t > land && me != null) {
                Vec3d w = at(x, 0, z);
                double dx = w.x - me.getX(), dz = w.z - me.getZ(), dist = Math.sqrt(dx * dx + dz * dz);
                if (dist < 0.9 && dist > 0.01 && Math.abs(w.y - me.getY()) < 1) {
                    double r = Math.toRadians(cur.yaw), f = (0.9 - dist) / dist;
                    x += (dx * Math.cos(r) + dz * Math.sin(r)) * f;
                    z += (dz * Math.cos(r) - dx * Math.sin(r)) * f;
                }
            }
            box(x, h, z, s, s, s, colors[i % colors.length]);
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
                burst(y, t - 1.5, 30, 1, 0.1, 0xFFD23F, 0xFF4A10);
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
                if (t < 3.8) {
                box(k * 3, y, 0, 3.2, 1.5, 1.8, 0x2F5D8C);
                box(k * 3, y - 0.3, 0, 2.8, 0.4, 1.6, 0xCFE0EE);
                box(k * 3 - 2.1, y + 0.4, 0, 1.1, 0.5, 0.6, 0x2F5D8C);
                box(k * 3 - 2.8, y + 0.6, 0, 0.5, 0.2, 2, 0x25496E);
                box(k * 3 + 1.1, y + 0.9, 0.92, 0.2, 0.2, 0.05, 0x050505);
                }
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
                burst(1, t - 0.8, 110, 3, 0.16, skin(10, 12), skin(22, 24), skin(6, 24), skin(10, 10));
            }
            case SPIDER -> {
                double drop = clamp(t / 1.5), y = 7 - drop * 4.8 + clamp(t - 3) * 8;
                human(0, clamp(t - 3) * 8, 0, 1, 1, -1);
                box(0, y + 0.4, 0, 0.05, 8, 0.05, 0xEEEEEE);
                box(0, y, -0.7, 1.1, 0.8, 1.2, 0x1B1420);
                box(0, y + 0.8, -0.7, 0.3, 0.05, 0.6, 0xD01828);
                box(0, y, 0.2, 0.7, 0.55, 0.6, 0x241A2A);
                for (int i = -2; i <= 2; i++) box(i * 0.12, y + 0.3, 0.52, 0.07, 0.07, 0.04, 0xFF2030);
                for (int side = -1; side <= 1; side += 2)
                    for (int l = 0; l < 4; l++) {
                        double z = 0.3 - l * 0.35, w = Math.sin(t * 10 + l) * 0.12;
                        box(side * 0.7, y + 0.6 + w, z, 0.6, 0.12, 0.12, 0x1B1420);
                        box(side * 1.05, y - 0.4 + w, z, 0.12, 1.1, 0.12, 0x2E2236);
                    }
                if (t > 1.5) for (int i = 0; i < 8; i++) box(0, 0.2 + i * 0.22 + clamp(t - 3) * 8, 0, 0.75, 0.04, 0.45, 0xF2F2F2);
            }
            case CROCODILE -> {
                double up = Math.min(clamp((t - 0.5) * 2), clamp(4 - t)), snap = clamp((t - 2) * 5), y = -2 + up * 2;
                box(0, 0.01, 0, 3.6, 0.04, 3.6, 0x2E6B5A);
                human(0, -clamp(t - 2.5) * 2.5, 0, 1, 1, -1);
                for (int side = -1; side <= 1; side += 2) {
                    double x = side * (1.1 - snap * 0.65);
                    box(x, y, 0, 0.35, 1.5, 1, 0x3F6B2A);
                    for (int i = -2; i <= 2; i++) box(x - side * 0.23, y + 0.9 + (i & 1) * 0.15, i * 0.2, 0.14, 0.1, 0.1, 0xFFFFF0);
                    box(x, y + 1.5, -0.3, 0.3, 0.25, 0.3, 0x2C4C1E);
                    box(x + side * 0.16, y + 1.57, -0.3, 0.04, 0.1, 0.1, 0xFFC800);
                }
                burst(0.2, t - 2.1, 50, 2, 0.12, 0x7FD0C0, 0xFFFFFF);
            }
            case EAGLE -> {
                double x = -10 + t * 5, grab = Math.max(0, t - 2), y = 2.3 + Math.abs(x) * 0.4, flap = Math.sin(t * 9);
                human(Math.max(0, x), Math.max(0, y - 2.3), 0, 1, 1, -1);
                box(x, y, 0, 1.3, 0.6, 0.6, 0x5A3A1E);
                box(x + 0.8, y + 0.3, 0, 0.45, 0.45, 0.45, 0xF4F1E8);
                box(x + 1.15, y + 0.35, 0, 0.3, 0.18, 0.18, 0xF2B010);
                box(x - 0.9, y + 0.1, 0, 0.6, 0.15, 0.9, 0xF4F1E8);
                for (int i = 1; i <= 6; i++)
                    for (int side = -1; side <= 1; side += 2)
                        box(x - i * 0.06, y + 0.4 + flap * i * 0.2, side * (0.2 + i * 0.3), 0.9 - i * 0.08, 0.09, 0.32, i > 4 ? 0x2E1D0E : 0x6B4626);
                for (int side = -1; side <= 1; side += 2) box(x, y - 0.4, side * 0.2, 0.12, 0.4, 0.12, 0xF2B010);
            }
            case FIST -> {
                double hit = clamp((t - 0.8) * 4), y = 7 - hit * 6.7 + clamp(t - 3) * 9;
                human(0, 0, 0, 1 + hit * 0.5, 1 - hit * 0.88, -1);
                box(0, y, 0, 1.8, 1.3, 1.5, 0xD9A07A);
                for (int i = 0; i < 4; i++) box(-0.67 + i * 0.45, y - 0.1, 0.8, 0.4, 0.9, 0.35, 0xC98F69);
                box(1.05, y + 0.1, 0.2, 0.4, 0.8, 0.9, 0xC98F69);
                box(0, y + 1.3, 0, 1.3, 0.5, 1.1, 0x2A2A38);
                box(0, y + 1.8, 0, 1.4, 4, 1.2, 0x3A3A55);
                burst(0.2, t - 1.05, 60, 3, 0.2, 0x9C8F7A, 0x6E6456);
            }
            case NUKE -> {
                if (t < 0.8) human(0, 0, 0, 1, 1, -1);
                if (t < 1) box(0, 8 - t * 9, 0, 0.5, 1.1, 0.5, 0x3C4438);
                double g = clamp((t - 1) / 2);
                if (t > 1) {
                    for (int i = 0; i < 40; i++) {
                        double a = i * 2.4, r = (0.5 + rnd(i) * 1.6) * g;
                        box(Math.cos(a) * r, 3.4 * g + rnd(i + 1) * g - 0.3, Math.sin(a) * r, 0.8 * g, 0.6 * g, 0.8 * g, i % 3 == 0 ? 0xFFD23F : i % 3 == 1 ? 0xFF6A10 : 0x55504C);
                    }
                    for (int i = 0; i < 8; i++) box(0, i * 0.4 * g, 0, 0.7, 0.45 * g, 0.7, i % 2 == 0 ? 0xC85018 : 0x6A625C);
                    for (int i = 0; i < 36; i++) box(Math.cos(i * 0.1745) * g * 4, 0, Math.sin(i * 0.1745) * g * 4, 0.3, 0.2, 0.3, 0xD8C8A8);
                }
                burst(0.5, t - 1, 50, 4, 0.18, 0x3A3028, 0xFF7A18);
            }
            case TRAIN -> {
                double x = -14 + t * 9;
                if (t < 1.55) human(0, 0, 0, 1, 1, -1);
                for (int i = -10; i <= 10; i++) box(i * 0.6, 0, 0, 0.2, 0.08, 1.5, 0x5A3D26);
                for (int side = -1; side <= 1; side += 2) box(0, 0.08, side * 0.5, 12.6, 0.08, 0.1, 0x9AA0A8);
                box(x, 0.45, 0, 2.6, 0.9, 1.1, 0xB0202A);
                box(x - 0.8, 1.35, 0, 1, 0.9, 1.1, 0x7A141C);
                box(x - 0.8, 1.6, 0.57, 0.6, 0.45, 0.03, 0x9FE0FF);
                box(x + 0.8, 1.35, 0, 0.35, 0.7, 0.35, 0x222228);
                box(x + 1.32, 0.9, 0, 0.08, 0.3, 0.3, 0xFFF2A0);
                for (int i = -1; i <= 1; i++)
                    for (int side = -1; side <= 1; side += 2) box(x + i * 0.85, 0.15, side * 0.55, 0.6, 0.6, 0.15, 0x18181C);
                for (int i = 0; i < 7; i++) box(x + 0.8 - i * 0.6, 2.1 + i * 0.25, 0, 0.3 + i * 0.1, 0.3 + i * 0.1, 0.3 + i * 0.1, 0xC8C8C8);
                burst(1, t - 1.55, 90, 3.5, 0.16, skin(10, 12), skin(22, 24), skin(6, 24), skin(10, 10));
            }
            case SUNBEAM -> {
                double w = Math.min(clamp(t), clamp(4 - t)) * 1.3;
                human(0, clamp((t - 1) / 3) * 3, 0, 1, 1, t > 1.5 ? 0xFFF0A0 : -1);
                for (int i = 0; i < 14; i++) box(0, i * 0.8, 0, w * (i % 2 == 0 ? 1 : 0.9), 0.06, w, 0xFFE860);
                for (int i = 0; i < 24; i++) {
                    double a = i * 0.262 + t * 2;
                    box(Math.cos(a) * w, (i * 0.3 + t * 3) % 8, Math.sin(a) * w, 0.1, 0.7, 0.1, 0xFFFFD8);
                }
                burst(3.5, t - 4, 70, 1.5, 0.1, 0xFFE860, 0xFFFFFF);
            }
            case TREASURE -> {
                double open = clamp((t - 1) * 2);
                if (t < 1) human(0, 0, 0, 1 - t * 0.6, 1, 0xF5C518);
                box(0, 0, 0, 1.2, 0.6, 0.8, 0x7A4A22);
                box(0, 0.6 + open * 0.5, -open * 0.45, 1.25, 0.35, 0.85 - open * 0.55, 0x8B5A2B);
                for (int i = -1; i <= 1; i++) box(i * 0.45, 0, 0.41, 0.1, 0.62, 0.04, 0xF5C518);
                box(0, 0.35, 0.44, 0.18, 0.22, 0.04, 0xFFE070);
                burst(0.7, t - 1.2, 90, 1.6, 0.13, 0xF5C518, 0xFFE070, 0x4EE6E0, 0xE0115F);
            }
            case FIREWORKS -> {
                if (t < 1) human(0, t * t * 6, 0, 1, 1, -1);
                int[] cs = {0xFF4060, 0x40C0FF, 0x60FF70, 0xFFD030, 0xD060FF};
                for (int k = 0; k < 5; k++) {
                    double a = t - 1 - k * 0.6, cx = (rnd(k) - 0.5) * 5, cy = 5 + rnd(k + 2) * 2, cz = (rnd(k + 4) - 0.5) * 5;
                    if (a < 0 || a > 1.8) continue;
                    for (int i = 0; i < 60; i++) {
                        double yy = 1 - 2 * (i + 0.5) / 60, r = Math.sqrt(1 - yy * yy), an = i * 2.39996, d = Math.sqrt(a) * 2, s = 0.13 * (1 - a / 1.8);
                        box(cx + Math.cos(an) * r * d, cy + yy * d - a * a * 0.6, cz + Math.sin(an) * r * d, s, s, s, cs[k]);
                    }
                }
            }
            case CATBED -> catbed(t);
            case DOGBOWL -> dogbowl(t);
            default -> {
                if (type.ordinal() >= Effect.BLOBFISH.ordinal() && type.ordinal() <= Effect.BANANARAIN.ordinal()) story(type, t);
                else if (type.name().startsWith("MIX_")) {
                    Effect[] mains = {Effect.TOAST, Effect.SANDWORM, Effect.BANANA, Effect.TREX, Effect.UFO, Effect.GOLD, Effect.FIST, Effect.SHARK, Effect.DRAGON, Effect.ANGEL,
                            Effect.SPORES, Effect.ROLLBALL, Effect.SUGAR, Effect.HORSE, Effect.BOXED, Effect.CAPTURE, Effect.KENNEL, Effect.LAUGH, Effect.PLANE, Effect.FART};
                    Effect[] auras = {Effect.X3_0, Effect.GOLDRAIN, Effect.CIRCLE_FIRE, Effect.CIRCLE_FROST, Effect.STARFALL, Effect.PETALS, Effect.TORNADO, Effect.CONFETTI, Effect.HEARTS};
                    String[] part = type.name().split("_");
                    draw(mains[Integer.parseInt(part[1])], t);
                    hideHuman = true;
                    draw(auras[Integer.parseInt(part[2])], t);
                    hideHuman = false;
                } else if (type.ordinal() >= Effect.SPORES.ordinal() && type.ordinal() <= Effect.COLLAR.ordinal()) idea(type, t);
                else if (type == Effect.TRASH) trash(t);
                else if (type == Effect.CARPET) carpet(t);
                else if (type == Effect.LITTER) litter(t);
                else if (type == Effect.GOODBOY) goodboy(t);
                else if (type == Effect.TOAST) toast(t);
                else if (type == Effect.SANDWORM) sandworm(t);
                else if (type == Effect.BANANA) banana(t);
                else if (type.name().startsWith("Y")) show(type.name().charAt(1) - '0', type, t);
                else if (type.name().startsWith("X")) family(type.name().charAt(1) - '0', type, t);
                else if (type.name().startsWith("PET_")) pet(type, t);
                else if (type.name().startsWith("CIRCLE_")) circle(type, t);
                else if (type.name().startsWith("DROP_")) drop(type, t);
                else if (type.name().startsWith("RAG_")) ragdoll(t, type.ordinal() - Effect.RAG_FALL.ordinal());
                else if (type.name().startsWith("FUN_")) fun(t, type.ordinal() - Effect.FUN_CAT.ordinal());
                else if (type.isStatue()) statue(t, type.color);
                else extra(type, t);
            }
        }
    }

    /** Lokaler Punkt, bei Bedarf in ein gedrehtes Körperteil umgerechnet. */
    private static Vec3d rig(double x, double y, double z) {
        if (ry == null) return at(x, y, z);
        Vec3d p = ro.add(rx.multiply(x)).add(ry.multiply(y)).add(rz.multiply(z));
        return at(p.x, p.y, p.z);
    }

    private static void frame(Vec3d origin, Vec3d up) {
        ro = origin;
        ry = up.normalize();
        Vec3d side = new Vec3d(1, 0, 0);
        if (Math.abs(ry.x) > 0.95) side = new Vec3d(0, 0, 1);
        rx = side.subtract(ry.multiply(side.dotProduct(ry))).normalize();
        rz = rx.crossProduct(ry);
    }

    // ---- Ragdoll: 7 Punkte, mit Stäben verbunden ----
    private static final class Doll { Vec3d[] p, old; int steps; }
    private static final Map<Active, Doll> DOLLS = new IdentityHashMap<>();
    private static final Vec3d[] POSE = {new Vec3d(0, 1.89, 0), new Vec3d(0, 1.42, 0), new Vec3d(0, 0.71, 0),
            new Vec3d(-0.4, 0.75, 0), new Vec3d(0.4, 0.75, 0), new Vec3d(-0.13, 0, 0), new Vec3d(0.13, 0, 0)};
    private static final int[][] STICKS = {{0, 1}, {1, 2}, {0, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}};
    // je Art: vx, vy, vz oben, vz unten, Drehung, Schwerkraft, Sprungkraft
    private static final double[][] KICK = {{0, 0, 1.5, 0, 0, 12, 0}, {0, 2, -4, -1, 0, 12, 0}, {0, 10, 0, 0, 1, 9, 0},
            {0, 4, 0, 0, 6, 12, 0}, {0, 0, -1, -7, 0, 12, 0}, {0, 8, -7, -5, 0, 12, 0}, {0, -3, 4, -1, 0, 30, 0.4},
            {0.3, 2.5, 0.2, -0.2, 0.6, 0.4, 0}, {0, 7, 5, -3, 0, 12, 0}, {1, 6, -1, -1, 1, 12, 0.85}};

    private static void ragdoll(double t, int kind) {
        double[] k = KICK[kind];
        double dt = 1.0 / 60;
        Doll d = DOLLS.get(cur);
        if (d == null) {
            d = new Doll();
            d.p = POSE.clone();
            d.old = new Vec3d[7];
            for (int i = 0; i < 7; i++) {
                double high = POSE[i].y / 1.89;
                Vec3d v = new Vec3d(k[0] - k[4] * POSE[i].z, k[1] + k[4] * POSE[i].x * 2, k[2] * high + k[3] * (1 - high));
                d.old[i] = POSE[i].subtract(v.multiply(dt));
            }
            DOLLS.put(cur, d);
        }
        while (d.steps < Math.min(t, 8) * 60) {
            d.steps++;
            push(d, kind, d.steps * dt);
            for (int i = 0; i < 7; i++) {
                Vec3d now = d.p[i], next = now.add(now.subtract(d.old[i]).multiply(0.995)).add(0, -k[5] * dt * dt, 0);
                d.old[i] = now;
                d.p[i] = next;
            }
            for (int round = 0; round < 6; round++)
                for (int[] s : STICKS) {
                    Vec3d gap = d.p[s[1]].subtract(d.p[s[0]]);
                    double len = gap.length(), want = POSE[s[0]].distanceTo(POSE[s[1]]);
                    if (len < 1e-4) continue;
                    Vec3d fix = gap.multiply((len - want) / len * 0.5);
                    d.p[s[0]] = d.p[s[0]].add(fix);
                    d.p[s[1]] = d.p[s[1]].subtract(fix);
                }
            for (int i = 0; i < 7; i++) {
                Vec3d p = d.p[i];
                if (p.y >= 0.12) continue;
                Vec3d move = p.subtract(d.old[i]);
                d.p[i] = new Vec3d(p.x, 0.12, p.z);
                d.old[i] = new Vec3d(p.x - move.x * 0.7, 0.12 + move.y * k[6], p.z - move.z * 0.7);
            }
        }
        px = py = 0.059;
        baseY = 0;
        tint = -1;
        bone(d.p[2], d.p[1], 8, 12, 4, 16, 16, 16, 32);
        bone(d.p[1], d.p[0], 8, 8, 8, 0, 0, 32, 0);
        bone(d.p[3], d.p[1], arm(), 12, 4, 40, 16, 40, 32);
        bone(d.p[4], d.p[1], arm(), 12, 4, 32, 48, 48, 48);
        bone(d.p[5], d.p[2], 4, 12, 4, 0, 16, 0, 32);
        bone(d.p[6], d.p[2], 4, 12, 4, 16, 48, 0, 48);
        ry = null;
        ragProps(d, kind, t);
    }

    /** Eigene Kräfte pro Ragdoll; "old" verschieben ändert die Geschwindigkeit. */
    private static void push(Doll d, int kind, double s) {
        for (int i = 0; i < 7; i++) {
            Vec3d p = d.p[i], f = Vec3d.ZERO;
            if (kind == 1 && s > 0.7 && s < 0.75 && i < 3) f = new Vec3d(0, 0.02, -0.09);
            if (kind == 2 && s < 3 && i == 0) f = new Vec3d(Math.sin(s * 3) * 0.001, 0.014, 0);
            if (kind == 3 && s < 3.5) f = new Vec3d(-p.z * 0.004 - p.x * 0.002, p.y < 2.5 ? 0.0045 : 0, p.x * 0.004 - p.z * 0.002);
            if (kind == 4 && s > 0.6 && s < 0.66 && i > 4) f = new Vec3d(0, 0.05, 0.08);
            if (kind == 8 && s < 4) {
                Vec3d goal = POSE[i].add(Math.sin(s * 5 + i) * 0.25, 0.3 + Math.abs(Math.sin(s * 5 + i * 2)) * (i > 2 ? 0.5 : 0.1), 0);
                if (i == 0 || i > 2) f = goal.subtract(p).multiply(0.006);
            }
            d.old[i] = d.old[i].subtract(f);
        }
    }

    private static void ragProps(Doll d, int kind, double t) {
        Vec3d head = d.p[0];
        if (kind == 1 && t < 1.4) {
            double z = t < 0.7 ? 3 - t * 4 : (t - 0.7) * 4;
            box(0, 0.95, z, 0.7, 0.6, 0.6, 0xD01828);
            box(0.3, 1.05, z - 0.1, 0.25, 0.3, 0.4, 0xB01020);
            box(0, 1.05, z + 0.45, 0.4, 0.4, 0.3, 0xF4F4F0);
        }
        if (kind == 2) {
            if (t < 3) {
                box(head.x, head.y + 0.4, head.z, 0.03, 0.9, 0.03, 0xEEEEEE);
                box(head.x, head.y + 1.3, head.z, 0.9, 1.1, 0.9, 0xF03050);
                box(head.x - 0.2, head.y + 1.9, head.z + 0.46, 0.18, 0.3, 0.02, 0xFFC0C8);
            } else burst(head.y + 1.5, t - 3, 40, 1.5, 0.1, 0xF03050, 0xFFC0C8);
        }
        if (kind == 3 && t < 4)
            for (int i = 0; i < 40; i++) {
                double h = i * 0.08, a = i * 0.8 + t * 10, r = 0.5 + h * 0.3;
                box(Math.cos(a) * r, h, Math.sin(a) * r, 0.2, 0.08, 0.2, i % 2 == 0 ? 0xD8E0E8 : 0x9098A8);
            }
        if (kind == 4) {
            double z = 0.1 - clamp(t - 0.6) * 3;
            box(0, 0, z, 0.45, 0.07, 0.15, 0xFFE030);
            box(0.2, 0, z + 0.14, 0.12, 0.06, 0.25, 0xF0C818);
            box(-0.2, 0, z - 0.14, 0.12, 0.06, 0.25, 0xF0C818);
        }
        if (kind == 5) {
            double swing = clamp(t * 4);
            box(0, 0, 0.9, 1, 0.4, 0.5, 0x6A4420);
            for (int i = 0; i < 10; i++) box(0, 0.3 + i * 0.18 * swing, 0.9 - i * 0.18 * (1 - swing), 0.18, 0.2, 0.18, 0x9A6B38);
        }
        if (kind == 6 && t < 2) {
            double y = Math.max(0.25, 5 - t * 14) + clamp(t - 1) * 5;
            for (int i = -3; i <= 3; i++) {
                box(i * 0.28, y, 0, 0.07, 0.08, 1.9, 0x30B050);
                box(0, y, i * 0.28, 1.9, 0.08, 0.07, 0x30B050);
            }
            box(0, y, -2, 0.18, 0.12, 2.2, 0xE0C030);
        }
        if (kind == 8 && t < 4)
            for (int i : new int[]{0, 3, 4, 5, 6}) box(d.p[i].x, d.p[i].y, d.p[i].z, 0.02, 4.5 - d.p[i].y, 0.02, 0xF0F0F0);
        if (kind == 8 && t < 4) {
            box(0, 4.5, 0, 1.3, 0.12, 0.15, 0x8B5A2B);
            box(0, 4.5, 0, 0.15, 0.12, 0.9, 0x8B5A2B);
        }
    }

    private static void bone(Vec3d from, Vec3d to, int w, int h, int d, int u, int v, int ou, int ov) {
        frame(from, to.subtract(from));
        limb(0, 0, 0, w, h, d, u, v, ou, ov);
    }

    // ---- Pixelschrift, immer zur Kamera gedreht ----
    private static final Map<Character, String> FONT = new HashMap<>();
    static {
        String[] g = {"A eh vh h", "B uh uh u", "C fg gg f", "E vg ug v", "F vg ug g", "G fg nh f", "H hh vh h",
                "I e4 44 e", "K hi oi h", "M hr lh h", "N hp lj h", "O eh hh e", "P uh ug g", "Q eh li d",
                "R uh ui h", "U hh hh e", "W hh lr h", "D uh hh u", "Z v2 48 v", "L gg gg v", "T v4 44 4", "Y ha 44 4"};
        for (String s : g) FONT.put(s.charAt(0), s.substring(2).replace(" ", ""));
    }

    private static void word(String text, double y, int rgb) {
        double keep = yaw;
        yaw = Math.toDegrees(Math.atan2(-(camera.x - cur.pos.x), camera.z - cur.pos.z));
        double s = 0.07, x = -(text.length() * 6 - 1) * s / 2;
        for (char ch : text.toCharArray()) {
            String rows = FONT.get(ch);
            if (rows != null)
                for (int r = 0; r < 5; r++)
                    for (int c = 0; c < 5; c++)
                        if ((Character.digit(rows.charAt(r), 32) & (16 >> c)) != 0)
                            box(x + c * s, y + (4 - r) * s, 0, s, s, s, rgb);
            x += 6 * s;
        }
        yaw = keep;
    }

    private static void fun(double t, int kind) {
        human(0, 0, 0, 1, 1, kind == 5 ? 0x50C040 : kind == 4 ? 0xFF9AB0 : -1);
        String[] words = {"MEOW", "WUFF WUFF", "HOPP", "MUH", "OINK", "QUAK", "QUAK", "BOCK BOCK", "HEHE", "WOW", "HONK", "COOL", "PARTY", "ZZZ"};
        int[] ear = {0xE8A050, 0x8B5A2B, 0xF0F0F0, 0x6B4A30, 0xFF9AB0, 0x50C040, 0xFFD020, 0xE02020, 0xC01018, 0xFFFFFF};
        double pop = clamp(t * 3), wag = Math.sin(t * 6) * 0.03, top = 1.89;
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 0.17;
            if (kind == 0) for (int i = 0; i < 4; i++) {
                box(x + wag, top + i * 0.06, 0, (0.2 - i * 0.05) * pop, 0.06 * pop, 0.1, ear[0]);
                if (i < 2) box(x + wag, top + i * 0.06, 0.06, (0.1 - i * 0.05) * pop, 0.06, 0.02, 0xFF9AB0);
            }
            else if (kind == 1) {
                box(side * 0.3, top - 0.08, 0, 0.12 * pop, 0.1, 0.2, ear[1]);
                box(side * 0.36 + wag, top - 0.45, 0, 0.09 * pop, 0.42 * pop, 0.2, 0x6E4520);
            }
            else if (kind == 2) { box(x + wag * 3, top, 0, 0.14, 0.6 * pop, 0.08, ear[2]); box(x + wag * 3, top + 0.05, 0.05, 0.06, 0.45 * pop, 0.02, 0xFF9AB0); }
            else if (kind == 3 || kind == 8) { box(side * 0.26, top, 0, 0.1, 0.16 * pop, 0.1, kind == 3 ? 0xEDE4D0 : ear[8]); box(side * 0.32, top + 0.14, 0, 0.07, 0.14 * pop, 0.07, kind == 3 ? 0xEDE4D0 : ear[8]); }
            else if (kind == 4) box(x, top, 0, 0.16, 0.14 * pop, 0.08, ear[4]);
            else if (kind == 5) { box(x, top, 0.15, 0.18, 0.18 * pop, 0.16, 0xF0FFF0); box(x, top + 0.05, 0.24, 0.07, 0.07, 0.03, 0x101010); }
        }
        if (kind == 4) box(0, 1.52, 0.27, 0.2, 0.13, 0.08, 0xF0708A);
        if (kind == 6 || kind == 7) box(0, 1.52, 0.33, 0.24, 0.09, 0.22, 0xFF9010);
        if (kind == 7) for (int i = -1; i <= 1; i++) box(0, top, i * 0.12, 0.07, 0.16 - Math.abs(i) * 0.05, 0.1, 0xE02020);
        if (kind == 9) for (int i = 0; i < 7; i++) box(0, top + i * 0.07, 0.15 + i * 0.02, 0.11 - i * 0.012, 0.07, 0.11 - i * 0.012, i % 2 == 0 ? 0xFFF4C0 : 0xFF90E0);
        if (kind == 10) { box(0, 1.57, 0.28, 0.14, 0.14, 0.12, 0xE01020); for (int i = -3; i <= 3; i++) box(i * 0.11, top - 0.05 + rnd(i + 9) * 0.1, 0, 0.18, 0.18, 0.4, i % 2 == 0 ? 0xFF8020 : 0x30C050); }
        if (kind == 11) { double y = 1.62 + (1 - pop) * 1.5; box(0, y + 0.06, 0.27, 0.52, 0.04, 0.03, 0x101014); for (int s = -1; s <= 1; s += 2) box(s * 0.13, y - 0.02, 0.28, 0.18, 0.11, 0.03, 0x181830); }
        if (kind == 12) { for (int i = 0; i < 8; i++) box(0, top + i * 0.07, 0, 0.32 - i * 0.04, 0.07, 0.32 - i * 0.04, i % 2 == 0 ? 0xFF3080 : 0x30C0FF); burst(2.4, t - 0.3, 60, 1.5, 0.07, 0xFF4060, 0xFFE040, 0x40C0FF); }
        word(words[kind], 2.55 + Math.sin(t * 4) * 0.08 + (kind == 13 ? (t % 2) * 0.3 : 0), kind == 8 ? 0xFF3030 : 0xFFF0A0);
    }

    private static void cat(double x, double y, double z, double t, int fur) {
        double hop = Math.abs(Math.sin(t * 7)) * 0.05;
        for (int i = -1; i <= 1; i += 2)
            for (int j = -1; j <= 1; j += 2) box(x + i * 0.1, y, z + j * 0.16, 0.08, 0.18 + hop, 0.08, fur);
        box(x, y + 0.16 + hop, z, 0.3, 0.26, 0.52, fur);
        box(x, y + 0.34 + hop, z + 0.34, 0.32, 0.28, 0.26, fur);
        for (int i = -1; i <= 1; i += 2) {
            box(x + i * 0.11, y + 0.62 + hop, z + 0.34, 0.08, 0.11, 0.07, fur);
            box(x + i * 0.08, y + 0.48 + hop, z + 0.48, 0.05, 0.07, 0.02, 0x40E060);
        }
        for (int i = 0; i < 5; i++) box(x + Math.sin(t * 3 + i * 0.5) * 0.05 * i, y + 0.35 + i * 0.09, z - 0.3 - i * 0.03, 0.07, 0.1, 0.07, fur);
    }

    private static void catbed(double t) {
        double go = clamp(t / 2), lay = clamp((t - 1) * 1.5);
        for (int i = 0; i < 28; i++) {
            double a = i * 0.2244;
            box(Math.cos(a) * 1.25, 0, Math.sin(a) * 1.25, 0.34, 0.32 + 0.04 * (i % 2), 0.34, 0xB0406A);
        }
        box(0, 0, 0, 2.1, 0.14, 2.1, 0xF4C8D8);
        frame(new Vec3d(0, 0.3 * lay, 0.95 * lay), new Vec3d(0, 1 - lay, -lay));
        human(0, 0, 0, 1, 1, -1);
        double collar = 1.38 + (1 - clamp(t - 2.5)) * 1.2;
        for (int i = 0; i < 12; i++) box(Math.cos(i * 0.524) * 0.26, collar, Math.sin(i * 0.524) * 0.18, 0.13, 0.08, 0.13, 0xD01830);
        double swing = Math.sin(t * 9) * 0.04;
        box(swing, collar - 0.14, 0.24, 0.15, 0.14, 0.1, 0xF5C518);
        box(swing, collar - 0.14, 0.3, 0.09, 0.03, 0.02, 0x503800);
        ry = null;
        int[] fur = {0xE89040, 0x404048, 0xF0F0F0};
        for (int i = 0; i < 3; i++) {
            double a = i * 2.094 + 0.5 + t * 0.5 * (1 - clamp(t - 3)), r = 3 - go * 1.25;
            cat(Math.cos(a) * r, 0, Math.sin(a) * r, t * (t < 3 ? 1 : 0.3), fur[i]);
        }
        if (t > 3) word("MEOW", 1.6 + Math.sin(t * 3) * 0.1, 0xFFF0A0);
    }

    private static void dogbowl(double t) {
        double down = clamp(t), eat = t > 1 ? Math.abs(Math.sin(t * 6)) * 0.18 : 0;
        px = py = 0.059;
        tint = -1;
        baseY = 0;
        frame(new Vec3d(0, 0.72 - 0.0 * down, -0.55), new Vec3d(0, 1 - down, down));
        limb(0, 0, 0, 8, 12, 4, 16, 16, 16, 32);
        ry = null;
        for (int s = -1; s <= 1; s += 2) {
            limb(s * 0.13, 0, -0.55, 4, 12, 4, s < 0 ? 0 : 16, s < 0 ? 16 : 48, 0, s < 0 ? 32 : 48);
            limb(s * 0.36, 0, 0.1, arm(), 12, 4, s < 0 ? 40 : 32, s < 0 ? 16 : 48, s < 0 ? 40 : 48, s < 0 ? 32 : 48);
        }
        limb(0, 1.3 - down * 0.85 - eat, 0.35, 8, 8, 8, 0, 0, 32, 0);
        for (int i = 0; i < 20; i++) box(Math.cos(i * 0.314) * 0.42, 0, 0.75 + Math.sin(i * 0.314) * 0.42, 0.15, 0.2, 0.15, 0xD02828);
        box(0, 0, 0.75, 0.75, 0.08, 0.75, 0x901818);
        for (int i = 0; i < 26; i++) box(rnd(i) * 0.55 - 0.27, 0.07 + rnd(i + 2) * 0.08, 0.5 + rnd(i + 5) * 0.5, 0.11, 0.09, 0.11, i % 2 == 0 ? 0x8A5A28 : 0x6A3E18);
        if (t > 1) { burst(0.3, (t - 1) % 1.2, 6, 0.6, 0.05, 0x8A5A28); word("WUFF", 2 + eat, 0xFFF0A0); }
    }

    private static int arm() { return cur.skin[4096] == 1 ? 3 : 4; }
    private static int skin(int u, int v) { return cur.skin[v * 64 + u] & 0xFFFFFF; }

    /** Ein Tier: ears 0 spitz, 1 rund, 2 lang, 3 Vogel. */
    private static void animal(double x, double z, double step, int fur, int second, int ears) {
        double hop = Math.abs(Math.sin(step)) * 0.12;
        for (int i = -1; i <= 1; i += 2)
            for (int j = -1; j <= 1; j += 2) {
                if (ears == 3 && j < 0) continue;
                box(x + i * 0.13, 0, z + j * 0.2 + Math.sin(step + i * j) * 0.07, 0.1, 0.26 + hop, 0.1, second);
            }
        box(x, 0.24 + hop, z, 0.4, 0.34, 0.62, fur);
        box(x, 0.24 + hop, z + 0.05, 0.3, 0.1, 0.5, second);
        box(x, 0.46 + hop, z + 0.42, 0.42, 0.38, 0.34, fur);
        box(x, 0.48 + hop, z + 0.63, 0.2, 0.14, 0.12, ears == 3 ? 0xFF9A10 : second);
        for (int i = -1; i <= 1; i += 2) {
            box(x + i * 0.11, 0.66 + hop, z + 0.6, 0.07, 0.08, 0.02, 0x101014);
            box(x + i * 0.12, 0.69 + hop, z + 0.615, 0.025, 0.025, 0.01, 0xFFFFFF);
            if (ears == 0) { box(x + i * 0.14, 0.84 + hop, z + 0.4, 0.12, 0.1, 0.08, fur); box(x + i * 0.15, 0.94 + hop, z + 0.4, 0.06, 0.08, 0.07, second); }
            if (ears == 1) box(x + i * 0.19, 0.8 + hop, z + 0.4, 0.15, 0.15, 0.08, second);
            if (ears == 2) box(x + i * 0.1, 0.84 + hop, z + 0.38, 0.09, 0.38, 0.07, fur);
            if (ears == 3) box(x + i * (0.26 + Math.abs(Math.sin(step)) * 0.1), 0.34 + hop, z, 0.1, 0.22, 0.42, second);
        }
        box(x, 0.45 + hop + Math.sin(step) * 0.05, z - 0.42, 0.12, 0.12, 0.3, ears == 3 ? second : fur);
    }

    private static void pet(Effect e, double t) {
        human(0, 0, 0, 1, 1, -1);
        double near = clamp(t / 2.5), move = t < 2.5 ? t * 12 : t * 4;
        for (int i = 0; i < 4; i++) {
            double a = i * 1.571 + t * 0.6, r = 4 - near * 2.7;
            double keep = yaw;
            Vec3d spot = at(Math.cos(a) * r, 0, Math.sin(a) * r);
            // Tier schaut zum Spieler
            Vec3d back = cur.pos;
            yaw = Math.toDegrees(Math.atan2(spot.x - back.x, back.z - spot.z));
            animal(0, -r, move + i, e.color, e.color2, e.motion);
            yaw = keep;
        }
        if (t > 2.5) burst(2, (t - 2.5) % 1.5, 8, 0.7, 0.07, 0xFF4070, 0xFFB0C8);
    }

    private static void circle(Effect e, double t) {
        double grow = clamp(t), lift = clamp((t - 1) / 2);
        human(0, lift * 0.7 + Math.sin(t * 2) * 0.08 * lift, 0, 1, 1, t > 2.5 ? e.color : -1);
        for (int ring = 0; ring < 2; ring++) {
            int n = 48 - ring * 16;
            for (int i = 0; i < n; i++) {
                double a = i * 6.283 / n + t * (ring == 0 ? 1 : -1.5), r = (1.8 - ring * 0.6) * grow;
                box(Math.cos(a) * r, 0.01, Math.sin(a) * r, 0.12, 0.04, 0.12, ring == 0 ? e.color : e.color2);
            }
        }
        for (int i = 0; i < 8; i++) {
            double a = i * 0.785 + t * 0.5, h = clamp(t - 0.5 - i * 0.12) * (1 + (e.motion % 3) * 0.5);
            double x = Math.cos(a) * 1.5, z = Math.sin(a) * 1.5, w = 0.1 + (e.motion % 4) * 0.04;
            box(x, 0, z, w, h, w, e.color2);
            double s = 0.22 * clamp(t - 1.5);
            box(x, h + 0.15 + Math.sin(t * 4 + i) * 0.08, z, s, s, s, e.color);
        }
        for (int i = 0; i < 50; i++) {
            double p = (t * 0.5 + rnd(i)) % 1, a = rnd(i + 1) * 6.283 + t * (e.motion % 5), r = 1.4 * (1 - p * 0.6);
            double s = 0.07 * (1 - p) * grow;
            box(Math.cos(a) * r, p * 3, Math.sin(a) * r, s, s, s, mix(e.color, 0xFFFFFF, p));
        }
    }

    private static void drop(Effect e, double t) {
        String[] rows = e.rows.split(",");
        double fall = Math.min(1, t / 0.9), y = 8 * (1 - fall * fall);
        double squash = t < 0.8 ? 1 : Math.max(0.12, y / 1.9);
        if (t > 3) squash = 0.12 + 0.88 * clamp((t - 3) * 2);
        human(0, 0, 0, 1 + (1 - squash) * 0.4, Math.min(1, squash), -1);
        double up = clamp((t - 3) / 2) * 7, s = 0.3;
        for (int r = 0; r < 7; r++) {
            int bits = Integer.parseInt(rows[r], 16);
            for (int c = 0; c < 7; c++)
                if ((bits & (64 >> c)) != 0)
                    box((c - 3) * s, y + up + 0.25 + (6 - r) * s, 0, s, s, 0.55,
                            r < 2 ? mix(e.color, 0xFFFFFF, 0.3) : r > 4 ? mix(e.color, 0, 0.3) : e.color);
        }
        for (int i = 0; i < 32; i++) {
            double a = i * 0.196, r = clamp((t - 0.9) * 1.5) * 2.6, w = 0.25 * clamp(2 - t);
            if (t > 0.9) box(Math.cos(a) * r, 0, Math.sin(a) * r, w, w * 0.6, w, 0xD8C8A8);
        }
        burst(0.3, t - 0.9, 50, 3, 0.16, e.color, 0x8A7A68, 0x5A5048);
    }

    /** 10 neue Animationen, je 9 Varianten (k). */
    private static void family(int f, Effect e, double t) {
        int k = e.motion, c = e.color, c2 = e.color2;
        double grow = clamp(t / 1.5);
        if (f == 7) { // Auflösen: die Skin-Pixel selbst zerfallen
            dissolve = clamp((t - 0.8) / 4);
            drift = k % 3 == 0 ? 1 : k % 3 == 1 ? -0.3 : 0.2;
            dust = c;
        }
        human(0, f == 2 ? clamp(t / 2) * 0.8 : 0, 0, 1, 1, f == 6 || f == 7 || t < 2 ? -1 : c);
        dissolve = 0;
        switch (f) {
            case 0 -> { // Brunnen
                int jets = 3 + k % 4;
                for (int j = 0; j < jets; j++)
                    for (int i = 0; i < 18; i++) {
                        double p = (t * 0.8 + i / 18.0) % 1, a = j * 6.283 / jets + (k > 4 ? t : 0), r = 1.6 - p * (k % 2 == 0 ? 1.5 : -0.6);
                        double s = (0.2 - p * 0.1) * grow;
                        box(Math.cos(a) * r, Math.sin(p * 3.14) * (1.5 + k * 0.2), Math.sin(a) * r, s, s, s, mix(c, c2, p));
                    }
            }
            case 1 -> { // Kristalle brechen aus dem Boden
                for (int i = 0; i < 8 + k; i++) {
                    double a = i * 2.4, r = 0.55 + rnd(i + k) * 1.1, h = (0.5 + rnd(i * 3 + k) * 1.6) * clamp(t * 2 - i * 0.15);
                    double x = Math.cos(a) * r, z = Math.sin(a) * r;
                    for (int n = 0; n < 4; n++) box(x + n * 0.03 * Math.cos(a), h * n / 4, z + n * 0.03 * Math.sin(a), 0.3 - n * 0.065, h / 4, 0.3 - n * 0.065, mix(c, c2, n / 3.0));
                }
            }
            case 2 -> { // Planeten
                for (int i = 0; i < 2 + k % 4; i++) {
                    double a = t * (2.2 - i * 0.3) + i * 2, r = 1 + i * 0.35, s = (0.3 + rnd(i + k) * 0.2) * grow;
                    double x = Math.cos(a) * r, z = Math.sin(a) * r, y = 1.3 + Math.sin(a) * (k - 4) * 0.12;
                    box(x, y, z, s, s, s, i % 2 == 0 ? c : c2);
                    box(x, y + s * 0.3, z, s * 1.25, s * 0.4, s * 0.7, i % 2 == 0 ? c : c2);
                    for (int n = 1; n < 8; n++) box(Math.cos(a - n * 0.16) * r, y + s / 2, Math.sin(a - n * 0.16) * r, 0.07, 0.07, 0.07, mix(c2, 0xFFFFFF, n / 8.0));
                }
            }
            case 3 -> { // Schockwellen
                for (int w = 0; w < 1 + k % 3; w++) {
                    double p = t - w * 0.5, r = p * (2 + k * 0.2);
                    if (p < 0 || p > 1.8) continue;
                    for (int i = 0; i < 44; i++) {
                        double a = i * 6.283 / 44, s = 0.28 * (1 - p / 1.8);
                        box(Math.cos(a) * r, k > 5 ? 1 + Math.sin(a * 4) * 0.4 : 0, Math.sin(a) * r, s, s * (1 + k % 2 * 3), s, w % 2 == 0 ? c : c2);
                    }
                }
                burst(1, t - 0.2, 30 + k * 4, 2.5, 0.12, c, c2, 0xFFFFFF);
            }
            case 4 -> { // Pflanzen ranken hoch
                for (int v = 0; v < 2 + k % 3; v++)
                    for (int i = 0; i < 30 * grow; i++) {
                        double a = i * 0.4 + v * 6.283 / (2 + k % 3), h = i * 0.07, r = 0.55 - (k > 4 ? i * 0.006 : 0);
                        box(Math.cos(a) * r, h, Math.sin(a) * r, 0.1, 0.12, 0.1, mix(0x1E6A20, 0x60C840, rnd(i)));
                        if (i % 5 == k % 5) {
                            double s = 0.12 + 0.1 * clamp(t - 1.5);
                            box(Math.cos(a) * (r + 0.14), h, Math.sin(a) * (r + 0.14), s, s, s, c);
                            box(Math.cos(a) * (r + 0.24), h + 0.04, Math.sin(a) * (r + 0.24), s * 0.4, s * 0.4, s * 0.4, c2);
                        }
                    }
                burst(2.5, t - 2.5, 40, 1.2, 0.09, c, c2);
            }
            case 5 -> { // Strahlen aus dem Himmel
                for (int b = 0; b < 1 + k % 5; b++) {
                    double a = b * 6.283 / (1 + k % 5) + t * (k > 4 ? 2 : 0.4), r = k % 5 == 0 ? 0 : 1.4 - clamp(t - 2) * 1.4;
                    double w = Math.min(clamp(t * 2 - b * 0.3), clamp(5 - t)) * (k % 5 == 0 ? 0.9 : 0.25);
                    double x = Math.cos(a) * r, z = Math.sin(a) * r;
                    box(x, 0, z, w * 0.45, 9, w * 0.45, mix(c, 0xFFFFFF, 0.7));
                    for (int i = 0; i < 12; i++) box(x, (i * 0.75 + t * 3) % 9, z, w, 0.18, w, i % 2 == 0 ? c : c2);
                }
            }
            case 6 -> { // Mauern bauen sich auf und zerfallen
                int layers = 3 + k % 3;
                if (t < 3.5)
                    for (int i = 0; i < 16 * layers; i++) {
                        double a = (i % 16) * 0.3927 + (i / 16) * (k > 4 ? 0.2 : 0), drop = clamp(t * 2.5 - i * 0.03);
                        box(Math.cos(a) * 1.1, (i / 16) * 0.4 + (1 - drop) * 5, Math.sin(a) * 1.1, 0.4, 0.38, 0.4, mix(c, c2, rnd(i + k)));
                    }
                burst(1, t - 3.5, 90, 2.5, 0.25, c, c2);
            }
            case 7 -> burst(1.2, t - 2, 25, 1, 0.06, c, c2);
            case 8 -> { // Geschosse von allen Seiten
                for (int i = 0; i < 10 + k; i++) {
                    double p = clamp(t * 1.3 - i * 0.18), a = i * 2.4, r = 6 * (1 - p) + 0.35, h = 0.4 + rnd(i) * 1.3 + (k % 3 == 0 ? (1 - p) * 4 : 0);
                    if (t * 1.3 < i * 0.18) continue;
                    double x = Math.cos(a) * r, z = Math.sin(a) * r, s = 0.14 + (k % 4) * 0.04;
                    box(x, h, z, s, s, s, c);
                    for (int n = 1; n < 4 && p < 1; n++) box(x * (1 + n * 0.09), h, z * (1 + n * 0.09), s - n * 0.03, s - n * 0.03, s - n * 0.03, c2);
                }
                burst(1, t - 2.5, 40, 2, 0.1, c, c2);
            }
            default -> { // Bänder
                for (int b = 0; b < 1 + k % 3; b++)
                    for (int i = 0; i < 50; i++) {
                        double a = i * 0.25 + t * (3 + k * 0.3) + b * 2.1, h = i * 0.05 * grow, r = 0.8 + (k > 5 ? Math.sin(i * 0.3 + t * 2) * 0.3 : 0);
                        box(Math.cos(a) * r, h + (k % 2) * Math.sin(a * 2) * 0.2, Math.sin(a) * r, 0.14, 0.06 + i * 0.002, 0.14, mix(c, c2, i / 50.0));
                    }
            }
        }
    }

    private static void story(Effect e, double t) {
        switch (e) {
            case BLOBFISH -> {
                double out = clamp((t - 0.6) / 1.2), change = clamp((t - 2.2) / 1.2), go = clamp((t - 3.6) / 1.2);
                for (int i = 0; i < 60; i++) box(rnd(i) * 2.4 - 1.2, 0.01 + Math.sin(t * 3 + i) * 0.02, -3 + rnd(i + 1) * 2.4 - 1.2, 0.45, 0.05, 0.45, i % 3 == 0 ? 0x60B8F0 : 0x2A78C8);
                double z = -3 + out * 1.6 + go * 1.4, y = Math.sin(out * 3.14) * 2 + Math.sin(go * 3.14) * 3;
                double w = 0.8 + change * 2, h = 0.6 + change * (go >= 1 ? 0.7 : 1);
                int skin = mix(0x7890A0, 0xF0A8B0, change);
                human(0, 0, 0, go >= 1 ? 1.4 : 1, go >= 1 ? 0.08 : 1, -1);
                box(0, y, z, w, h * 0.6, w, skin);
                box(0, y + h * 0.6, z, w * 0.8, h * 0.4, w * 0.8, skin);
                if (change < 0.5) { box(0, y + h * 0.3, z - w * 0.7, 0.2, 0.5, 0.5, skin); box(0, y + h, z, 0.1, 0.25, 0.5, skin); }
                for (int s = -1; s <= 1; s += 2) box(s * w * 0.25, y + h * 0.62, z + w * 0.42, w * 0.14, w * 0.14, 0.08, 0x101018);
                box(0, y + h * 0.5 - change * 0.3, z + w * 0.5, w * 0.22, 0.12 + change * 0.4, w * 0.2 * change + 0.08, 0xE08890);
                box(0, y + h * 0.2, z + w * 0.5, w * 0.55, 0.07, 0.05, 0x804048);
                burst(0.3, t - 0.7, 40, 2, 0.12, 0x60B8F0, 0xFFFFFF);
                burst(0.3, t - 4.8, 40, 2.5, 0.14, 0xF0A8B0, 0xC8B890);
            }
            case CRAB -> {
                double walk = clamp(t / 1.5), lift = clamp((t - 1.8) / 1.2), close = clamp((t - 3.3) * 2);
                double cx = 4 - walk * 2.4;
                box(cx, 0.6, 0, 1.3, 0.8, 1.5, 0xE04820);
                box(cx, 1.4, 0, 1, 0.25, 1.2, 0xF06030);
                for (int s = -1; s <= 1; s += 2) {
                    box(cx - 0.4, 1.6, s * 0.3, 0.09, 0.45, 0.09, 0xE04820);
                    box(cx - 0.4, 2, s * 0.3, 0.22, 0.22, 0.22, 0x101010);
                    for (int i = 0; i < 3; i++) box(cx - 0.3 + i * 0.4, 0, s * (1 + Math.sin(t * 9 + i) * 0.08), 0.14, 0.75, 0.14, 0xB83818);
                    box(cx - 1, 0.9 + lift * 0.3, s * 0.8, 0.7, 0.3, 0.3, 0xE04820);
                    box(cx - 1.45, 0.8 + lift * 0.3, s * 0.7, 0.4, 0.45, 0.45, 0xF06030);
                }
                box(-0.6, 0, 0, 1.7, 0.35, 1.7, 0xD89838);
                box(-0.6, 0.35, 0, 1.85, 0.14, 1.85, 0x50B830);
                box(-0.6, 0.49, 0, 1.6, 0.22, 1.6, 0x6A3818);
                double bun = 3.6 - close * 2.6;
                box(-0.6, bun, 0, 1.7, 0.4, 1.7, 0xE0A040);
                box(-0.6, bun + 0.4, 0, 1.3, 0.2, 1.3, 0xE8AC48);
                for (int i = 0; i < 20; i++) box(-1.2 + rnd(i) * 1.2, bun + 0.6, rnd(i + 1) * 1.2 - 0.6, 0.08, 0.04, 0.12, 0xFFF0C0);
                human(-0.6 * lift, Math.sin(lift * 3.14) * 1.5 + lift * 0.45, 0, 1 - lift * 0.45, 1 - close * 0.6, -1);
            }
            case LLAMA -> {
                double z = 3.4, hit = clamp((t - 3.5) * 2);
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sz = -1; sz <= 1; sz += 2) box(sx * 0.28, 0, z + sz * 0.45, 0.2, 0.9, 0.2, 0xD8C8A0);
                box(0, 0.9, z + 0.1, 0.85, 0.7, 1.35, 0xF0E4C8);
                box(0, 1.3, z - 0.5, 0.4, 1.2, 0.4, 0xF0E4C8);
                box(0, 2.3, z - 0.75, 0.48, 0.45, 0.75, 0xE8D8B8);
                for (int s = -1; s <= 1; s += 2) { box(s * 0.16, 2.75, z - 0.55, 0.12, 0.4, 0.12, 0xD8C8A0); box(s * 0.25, 2.55, z - 0.9, 0.04, 0.1, 0.1, 0x101010); }
                box(0, 1, z + 0.1, 0.88, 0.3, 0.7, 0xB02838);
                frame(new Vec3d(0, 0.2 * hit, -0.9 * hit), new Vec3d(0, 1 - hit, -hit));
                human(0, 0, 0, 1, 1, -1);
                ry = null;
                for (int i = 0; i < 7; i++) {
                    double p = t * 1.8 - i * 0.7;
                    if (p > 0 && p < 1) box(Math.sin(i) * 0.15, 2.4 - p * 0.7 + Math.sin(p * 3.14) * 0.5, (z - 1.2) * (1 - p) + 0.2, 0.22, 0.2, 0.22, 0xD8F4FF);
                    if (p >= 1) box(rnd(i) * 0.4 - 0.2, (0.9 + rnd(i + 1) * 0.9) * (1 - hit), 0.18 - hit, 0.2, 0.16, 0.06, 0xC8ECFF);
                }
                if (t > 1 && t < 3.5) word("PTUI", 3.4, 0xD8F4FF);
            }
            case FISHING -> {
                double hook = clamp(t / 1.2), pull = clamp((t - 2) / 2);
                double y = pull * 6, z = pull * 3.5, sway = Math.sin(t * 6) * 0.25 * pull;
                human(sway, y, z, 1, 1, -1);
                double hy = 6 - hook * 4.4 + y, hz = z - 0.22;
                box(sway, hy, hz, 0.08, 0.3, 0.08, 0xB0B8C0);
                box(sway + 0.1, hy, hz, 0.2, 0.07, 0.07, 0xB0B8C0);
                for (int i = 0; i < 16; i++) {
                    double k = i / 16.0;
                    box(sway * (1 - k), hy + 0.3 + k * (8.5 - hy), hz + k * (5 - hz), 0.025, 0.3, 0.025, 0xF4F4F4);
                }
                for (int i = 0; i < 14; i++) box(0, 6 + i * 0.2, 5 + i * 0.14, 0.14, 0.22, 0.14, i < 4 ? 0x303038 : 0x9A6B38);
                if (t > 1.3 && t < 3) word("ZAPPEL", 3 + y, 0xFFF0A0);
            }
            case WEBBED -> {
                double wrap = clamp((t - 0.8) / 2.5), rise = clamp((t - 3.5) / 2) * 1.8;
                human(0, rise, 0, 1, 1, -1);
                for (int i = 0; i < 130 * wrap; i++) {
                    double a = i * 0.57, h = i * 0.0155, r = 0.52 + rnd(i) * 0.05 - (h > 1.45 ? 0.14 : 0);
                    box(Math.cos(a) * r, rise + h, Math.sin(a) * r * 0.65, 0.2, 0.05 + rnd(i + 1) * 0.05, 0.2, i % 5 == 0 ? 0xC8D0D8 : 0xF4F6F8);
                }
                double a = t * 4, x = Math.cos(a) * 0.9, sz = Math.sin(a) * 0.9, sy = wrap < 1 ? wrap * 1.8 : 2.4 + rise;
                double sx = wrap < 1 ? x : 0, z = wrap < 1 ? sz : 0;
                box(sx, sy, z, 0.55, 0.4, 0.55, 0x201828);
                box(sx, sy + 0.12, z + 0.34, 0.3, 0.25, 0.25, 0x2C2036);
                for (int s = -1; s <= 1; s += 2) {
                    box(sx + s * 0.08, sy + 0.25, z + 0.47, 0.07, 0.07, 0.03, 0xFF2030);
                    for (int l = 0; l < 4; l++) box(sx + s * 0.45, sy + 0.05 + Math.sin(t * 12 + l) * 0.06, z - 0.24 + l * 0.16, 0.45, 0.07, 0.07, 0x181020);
                }
                if (rise > 0) box(0, rise + 1.9, 0, 0.04, 6, 0.04, 0xFFFFFF);
            }
            case COINFALL -> {
                double y = Math.max(0.3, 9 - t * t * 8.5), spin = t < 1.1 ? Math.cos(t * 9) : 1;
                if (t < 1.1) {
                    human(0, 0, 0, 1, Math.max(0.3, Math.min(1, y / 1.9)), -1);
                    for (int i = -6; i <= 6; i++)
                        for (int j = -6; j <= 6; j++) {
                            int d = i * i + j * j;
                            if (d > 38) continue;
                            boolean rim = d > 26, sign = (i == 0 && Math.abs(j) < 5) || (Math.abs(j) == 3 && Math.abs(i) < 3);
                            box(i * 0.19 * spin, y + 1.2 + j * 0.19, 0, 0.19, 0.19, rim ? 0.4 : 0.3, rim ? 0xC89010 : sign ? 0xFFF0A0 : 0xF5C518);
                        }
                }
                burst(1, t - 1.1, 70, 4, 0.2, skin(10, 12), skin(22, 24), skin(6, 24), 0xFF7A18);
                burst(1.5, t - 1.1, 60, 3, 0.14, 0xF5C518, 0xFFF0A0, 0xC89010);
                if (t > 1.1 && t < 2.5) word("BOOM", 3, 0xFFC400);
            }
            default -> { // Bananenflut
                double pile = clamp((t - 0.8) / 3);
                human(0, 0, 0, 1, 1, -1);
                double hop = Math.abs(Math.sin(t * 9)) * 0.1;
                for (int i = 0; i < 11; i++) box(Math.pow(i / 10.0 - 0.5, 2) * 1.4 + 2.4, 0.3 + hop + i * 0.17, 0, 0.55 - Math.abs(i - 5) * 0.05, 0.18, 0.5, i == 0 || i == 10 ? 0x5A3A10 : 0xFFE030);
                for (int s = -1; s <= 1; s += 2) {
                    box(2.4 + s * 0.12, 1.55 + hop, 0.27, 0.14, 0.18, 0.04, 0xFFFFFF);
                    box(2.4 + s * 0.12, 1.57 + hop, 0.3, 0.06, 0.08, 0.02, 0x101010);
                    box(2.4 + s * 0.2, 0, 0, 0.1, 0.35, 0.1, 0x202020);
                }
                for (int i = 0; i < 110; i++) {
                    double start = i * 0.028, p = clamp((t - start) * 1.3), a = rnd(i) * 6.283, r = rnd(i + 1) * (1.5 - (i / 110.0));
                    if (t < start) continue;
                    double tx = Math.cos(a) * r, tz = Math.sin(a) * r, ty = (i / 110.0) * 1.9 * (1 - r / 2);
                    double x = 2.2 + (tx - 2.2) * p, by = 1.4 + (ty - 1.4) * p + Math.sin(p * 3.14) * 2.2, z = tz * p;
                    box(x, by, z, 0.34, 0.11, 0.13, i % 2 == 0 ? 0xFFE030 : 0xF0C810);
                    box(x + 0.19, by + 0.06, z, 0.09, 0.09, 0.09, 0x6A4A10);
                }
                if (pile > 0.8) word("BANANA", 3, 0xFFE030);
            }
        }
    }

    private static void collar(double y, double z) {
        for (int i = 0; i < 14; i++) box(Math.cos(i * 0.449) * 0.27, y, z + Math.sin(i * 0.449) * 0.18, 0.12, 0.08, 0.12, i % 2 == 0 ? 0xD01830 : 0xA81028);
        box(0, y - 0.14, z + 0.24, 0.15, 0.14, 0.1, 0xF5C518);
        box(0, y - 0.14, z + 0.3, 0.09, 0.03, 0.02, 0x503800);
    }

    private static void ball(double x, double y, double z, double r, double spin, int top, int bottom) {
        for (int i = -4; i <= 4; i++)
            for (int j = 0; j < 14; j++) {
                double lat = i * 0.35, a = j * 0.4488, w = Math.cos(lat) * r;
                double s = r * 0.34;
                box(x + Math.cos(a + spin) * w, y + Math.sin(lat) * r - s / 2, z + Math.sin(a + spin) * w, s, s, s,
                        i == 0 ? 0x18181C : i > 0 ? (j % 7 == 0 ? mix(top, 0xFFFFFF, 0.5) : top) : bottom);
            }
    }

    private static void idea(Effect e, double t) {
        switch (e) {
            case SPORES -> {
                double g = clamp((t - 0.5) / 2);
                human(0, 0, 0, 1, 1, t > 2 ? 0xB8A890 : -1);
                box(0, 1.6, 0, 0.3 * g, 1.4 * g, 0.3 * g, 0xF0E8D0);
                for (int l = 0; l < 4; l++) box(0, 1.6 + 1.4 * g + l * 0.2 * g, 0, (2 - l * 0.45) * g, 0.22 * g, (2 - l * 0.45) * g, l % 2 == 0 ? 0xD82828 : 0xC01C20);
                for (int i = 0; i < 9; i++) box(Math.cos(i * 0.7) * 0.75 * g, 1.6 + 1.62 * g, Math.sin(i * 0.7) * 0.75 * g, 0.24 * g, 0.06, 0.24 * g, 0xFFF8E8);
                for (int i = 0; i < 70 && t > 2; i++) {
                    double p = (t * 0.3 + rnd(i)) % 1, a = rnd(i + 1) * 6.283, r = 0.3 + p * 2;
                    box(Math.cos(a) * r, 3 - p * 2.6, Math.sin(a) * r, 0.07, 0.07, 0.07, i % 2 == 0 ? 0xB0F060 : 0xE8FFA0);
                }
            }
            case ROLLBALL -> {
                double z = 8 - t * 5.5;
                human(0, 0, 0, z < 0.5 ? 1.35 : 1, z < 0.5 ? 0.08 : 1, -1);
                if (t < 3.5) ball(0, 1.2, z, 1.2, t * 4, 0xE83030, 0xF4F4F4);
                burst(0.3, t - 1.4, 30, 2.5, 0.12, 0xC8B890, 0xFFFFFF);
            }
            case SUGAR -> {
                double tip = clamp((t - 0.7) / 0.8), pile = clamp((t - 1.2) / 2);
                human(0, 0, 0, 1, 1, -1);
                double bx = 1.8 - tip * 1.2;
                box(bx, 3.4, 0, 1.1, 1.5 - tip * 0.3, 0.8, 0xF4F0E8);
                box(bx, 3.8, 0.41, 0.9, 0.4, 0.03, 0x3070D0);
                word("ZUCKER", 5.2, 0xFFFFFF);
                for (int i = 0; i < 90 && tip > 0 && t < 3.5; i++) {
                    double p = (t * 1.6 + rnd(i)) % 1;
                    box(rnd(i + 1) * 0.7 - 0.35 + (1 - p) * 0.3, 3.4 * (1 - p), rnd(i + 2) * 0.7 - 0.35, 0.09, 0.09, 0.09, i % 4 == 0 ? 0xD8E8FF : 0xFFFFFF);
                }
                for (int l = 0; l < 10; l++) {
                    double w = (2.4 - l * 0.2) * Math.min(1, pile * 1.5);
                    if (pile * 11 > l) box(0, l * 0.22, 0, w, 0.22, w, l % 2 == 0 ? 0xFFFFFF : 0xECF0F8);
                }
            }
            case HORSE -> {
                double buck = t > 1.5 && t < 3 ? Math.abs(Math.sin(t * 8)) * 0.6 : 0, run = clamp((t - 3) / 2) * 9;
                double fly = Math.max(0, t - 2.4);
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sz = -1; sz <= 1; sz += 2) box(sx * 0.3, sz < 0 ? buck * 1.2 : 0, run + sz * 0.6, 0.22, 0.9, 0.22, 0x5A3418);
                box(0, 0.85 + buck * 0.6, run, 0.85, 0.75, 1.7, 0x8A5228);
                for (int i = 0; i < 4; i++) box(0, 1.35 + buck + i * 0.22, run + 0.8 + i * 0.1, 0.4, 0.3, 0.4, 0x8A5228);
                box(0, 2.15 + buck, run + 1.4, 0.45, 0.4, 0.75, 0x9A6030);
                for (int i = 0; i < 7; i++) box(0, 1.6 + buck + i * 0.14, run + 0.65 + i * 0.09, 0.12, 0.22, 0.2, 0x2A1808);
                box(0, 0.8 + buck * 0.6, run - 1, 0.18, 0.7, 0.2, 0x2A1808);
                if (fly == 0) human(0, 0.95 + buck, run - 0.2, 0.8, 1, -1);
                else human(0, Math.max(0, 1.6 + fly * 5 - fly * fly * 5), -fly * 3, 0.8, fly > 1.2 ? 0.2 : 1, -1);
                if (t > 3) word("HIHIII", 3.2, 0xFFF0A0);
            }
            case BOXED -> {
                double shrink = clamp((t - 1.8) / 2.5), w = 1.8 - shrink * 1.4, h = 2.6 - shrink * 2.2;
                human(0, 0, 0, Math.min(1, w), Math.min(1, h / 2), -1);
                for (int s = -1; s <= 1; s += 2)
                    for (int i = 0; i < 4; i++)
                        for (int j = 0; j < 5; j++) {
                            if (t * 14 < i + j * 4) continue;
                            double o = -w / 2 + (i + 0.5) * w / 4;
                            int c = (i + j) % 2 == 0 ? 0xB8864A : 0xA87438;
                            if (j != 3 || i == 0 || i == 3) { box(o, j * h / 5, s * w / 2, w / 4.3, h / 5.4, 0.12, c); box(s * w / 2, j * h / 5, o, 0.12, h / 5.4, w / 4.3, c); }
                        }
                if (t > 1) box(0, h, 0, w, 0.14, w, 0x8A5A28);
                burst(0.3, t - 4.3, 60, 2.5, 0.18, 0xB8864A, 0x8A5A28);
            }
            case CAPTURE -> {
                double pull = clamp((t - 1) / 0.7), shake = t > 2.2 && t < 4 ? Math.sin(t * 14) * 0.15 * ((int) (t * 2) % 2) : 0;
                if (pull < 1) human(0, pull * 0.2, pull * 1.4, 1 - pull, 1, t > 1 ? 0xFF4060 : -1);
                double fly = clamp(t), y = t < 1.8 ? 1.2 + Math.sin(fly * 3.14) : Math.max(0.45, 1.2 - (t - 1.8) * 3);
                ball(shake, y, 1.6 + (1 - fly) * 4, 0.45, 0, 0x7030C0, 0xF4F4F4);
                box(shake, y - 0.1, 1.1 + (1 - fly) * 4, 0.2, 0.2, 0.06, t > 4 ? 0x40FF60 : 0xFFFFFF);
                burst(0.8, t - 4.1, 40, 1.5, 0.08, 0xFFE860, 0xC060FF);
            }
            case KENNEL -> {
                double go = clamp(t / 2), eat = t > 2 ? Math.abs(Math.sin(t * 6)) * 0.12 : 0, z = 2.5 - go * 2.5;
                for (int i = -5; i <= 5; i++) {
                    box(i * 0.24, 0, -1.2, 0.07, 1.5, 0.07, 0x9098A0);
                    box(-1.2, 0, i * 0.24, 0.07, 1.5, 0.07, 0x9098A0);
                    box(1.2, 0, i * 0.24, 0.07, 1.5, 0.07, 0x9098A0);
                }
                box(0, 1.5, 0, 2.5, 0.1, 2.5, 0x606870);
                frame(new Vec3d(0, 0.6, z + 0.35), new Vec3d(0, 0.15, -1));
                human(0, -0.9, 0, 0.75, 1, -1);
                ry = null;
                box(0, 0, -0.85, 0.6, 0.18, 0.5, 0x3070D0);
                for (int i = 0; i < 14; i++) box(rnd(i) * 0.4 - 0.2, 0.18, -0.85 + rnd(i + 3) * 0.3 - 0.15, 0.09, 0.07 + eat * 0.3, 0.09, i % 2 == 0 ? 0x9A6030 : 0x7A4018);
                if (t > 2.5) word("MIAU", 2 + eat, 0xFFF0A0);
            }
            case LAUGH -> {
                double fall = clamp((t - 3.5) * 2), shake = Math.sin(t * 28) * 0.06 * (1 - fall);
                frame(new Vec3d(shake, 0.2 * fall, 0.9 * fall), new Vec3d(shake * 2, 1 - fall, -fall));
                human(0, 0, 0, 1, 1, t > 2 ? 0xFF6050 : -1);
                ry = null;
                for (int i = 0; i < 6; i++) if (t > i * 0.5 && t < 4) {
                    double keep = yaw;
                    yaw += i * 60;
                    word(i % 2 == 0 ? "HAHA" : "HIHI", 1.6 + (t * 0.8 + i * 0.4) % 2, 0xFFE040);
                    yaw = keep;
                }
                for (int i = 0; i < 24 && t < 3.5; i++) {
                    double p = (t * 1.5 + rnd(i)) % 1, s = i % 2 == 0 ? 1 : -1;
                    box(s * (0.2 + p), 1.65 + Math.sin(p * 3.14) * 0.4, 0.3, 0.07, 0.1, 0.07, 0x60B0FF);
                }
            }
            case PLANE -> {
                double x = -14 + t * 9, y = Math.max(1, 1 + (1.55 - t) * 3);
                if (t < 1.55) {
                    human(0, 0, 0, 1, 1, -1);
                    for (int i = 0; i < 12; i++) box(x - 1.6 + i * 0.3, y, 0, 0.32, 0.6, 0.6, i % 3 == 0 ? 0xD8DEE8 : 0xF4F6FA);
                    box(x, y + 0.2, 0, 0.8, 0.12, 4.2, 0x3878D0);
                    box(x - 1.5, y + 0.5, 0, 0.45, 0.8, 0.12, 0xE03030);
                    box(x - 1.5, y + 0.4, 0, 0.4, 0.1, 1.5, 0x3878D0);
                    box(x + 1.9, y + 0.05, 0, 0.1, 0.5, 0.9, 0x303848);
                }
                burst(1, t - 1.55, 110, 4, 0.2, 0xF4F6FA, 0x3878D0, 0xFF7A18, 0xFFE040, 0x555555);
            }
            case FART -> {
                double f = Math.max(0, t - 1.2);
                if (f < 2.5) human(0, f * 7 - f * f, f * 14, 1, 1, t > 1 ? 0x90C040 : -1);
                for (int i = 0; i < 50 && f > 0; i++) {
                    double g = clamp(f * 1.5), s = (0.2 + rnd(i) * 0.35) * g * clamp(5 - t);
                    box((rnd(i + 1) - 0.5) * 2.5 * g, 0.2 + rnd(i + 2) * 1.8 * g + f * 0.15, -(rnd(i + 3) * 1.6 * g), s, s, s, i % 3 == 0 ? 0xC0D050 : i % 3 == 1 ? 0x80A030 : 0xA8C040);
                }
                if (t > 1.2 && t < 3.5) word("PFFFT", 2.8, 0xC0FF40);
            }
            case WINDOW -> {
                double melt = clamp((t - 0.8) / 1.5), build = clamp((t - 2.5) / 1.5);
                if (melt < 1) human(0, 0, 0, 1 + melt * 0.5, 1 - melt * 0.92, 0xA8E8FF);
                box(0, 0, 0, 0.5 + melt * 1.5 * (1 - build), 0.06, 0.5 + melt * 1.5 * (1 - build), 0x90D8F8);
                for (int i = 0; i < 8; i++)
                    for (int j = 0; j < 10; j++) {
                        if (build * 80 <= j * 8 + i) continue;
                        double x = (i - 3.5) * 0.24, y = 0.2 + j * 0.24;
                        boolean bar = i == 0 || i == 7 || j == 0 || j == 9 || j == 5;
                        box(x, y, 0, bar ? 0.24 : 0.22, bar ? 0.24 : 0.22, bar ? 0.16 : 0.05,
                                bar ? 0x8A5A30 : (i + j + (int) (t * 4)) % 7 == 0 ? 0xFFFFFF : mix(0x90D8F8, 0x5098D0, j / 10.0));
                    }
            }
            default -> { // Halsband anlegen
                double on = clamp((t - 0.8) / 1.5);
                human(0, 0, 0, 1, 1, -1);
                collar(1.38 + (1 - on) * 1.3, 0);
                if (t < 2.5) for (int s = -1; s <= 1; s += 2) box(s * 0.38, 1.3 + (1 - on) * 1.3, 0.15, 0.2, 0.2, 0.25, 0xE0A87E);
                if (t > 2.5) word("KLING", 2.4 + Math.sin(t * 8) * 0.05, 0xFFE860);
            }
        }
    }

    private static void trash(double t) {
        double jump = clamp((t - 0.8) / 1.2), lid = clamp((t - 2.3) * 3);
        if (t < 2.5) human(0, Math.sin(jump * 3.14) * 2.4 - clamp((t - 1.5) * 1.5) * 0.9, jump * 1.6, 1 - jump * 0.35, 1, -1);
        for (int i = 0; i < 20; i++) {
            double a = i * 0.314;
            box(Math.cos(a) * 0.75, 0, 1.6 + Math.sin(a) * 0.75, 0.22, 1.35, 0.22, i % 2 == 0 ? 0x70808C : 0x8A9AA6);
            box(Math.cos(a) * 0.8, 1.35, 1.6 + Math.sin(a) * 0.8, 0.27, 0.1, 0.27, 0xB0BEC8);
        }
        double y = 3.5 - lid * 2.05;
        box(0, y, 1.6, 1.8, 0.16, 1.8, 0x8A9AA6);
        box(0, y + 0.16, 1.6, 0.4, 0.18, 0.2, 0x506068);
        for (int i = 0; i < 12; i++) box(rnd(i) * 2.4 - 1.2, 0, 1.6 + rnd(i + 2) * 2 - 1.6, 0.17, 0.12, 0.17, i % 3 == 0 ? 0xF4F0E0 : i % 3 == 1 ? 0xE8C020 : 0x50A040);
        burst(1.5, t - 2.4, 25, 1.5, 0.12, 0xF4F0E0, 0x8A9AA6);
    }

    private static void carpet(double t) {
        double lay = clamp(t), roll = clamp((t - 1.3) / 2), r = 0.25 + roll * 0.3, x = -2 + roll * 2;
        frame(new Vec3d(0, 0.25 + 0.1 * lay, 0.95 * lay), new Vec3d(0, 1 - lay, -lay));
        human(0, 0, 0, 1, 1, -1);
        ry = null;
        for (int i = 0; i < 12; i++) // flacher Teppich
            for (int j = 0; j < 9; j++) {
                double px0 = -1.6 + i * 0.28;
                if (px0 < x) continue;
                boolean edge = j == 0 || j == 8;
                box(px0, 0, -1.1 + j * 0.27, 0.28, 0.07, 0.27, edge ? 0xE8C060 : (i + j) % 3 == 0 ? 0x2A4A90 : (i * j) % 5 == 0 ? 0xE8D8A8 : 0xA02830);
            }
        for (int n = 0; n < 16 && roll > 0; n++) {
            double a = n * 0.3927 + roll * 9;
            if (Math.sin(a) * r + r < 0) continue;
            box(x + Math.cos(a) * r, r + Math.sin(a) * r - 0.1, 0, 0.22, 0.2, 2.45, n % 3 == 0 ? 0x2A4A90 : n % 3 == 1 ? 0xE8C060 : 0xA02830);
        }
        if (t > 3.5) word("MMMPF", 1.7, 0xFFF0A0);
    }

    private static void litter(double t) {
        double in = clamp(t / 1.2);
        for (int s = -1; s <= 1; s += 2) {
            box(s * 0.95, 0, 0, 0.14, 0.45, 2, 0x3888D0);
            box(0, 0, s * 0.95, 2, 0.45, 0.14, 0x3078C0);
        }
        for (int i = 0; i < 120; i++) box(rnd(i) * 1.7 - 0.85, 0.02 + rnd(i + 1) * 0.1, rnd(i + 2) * 1.7 - 0.85, 0.16, 0.08, 0.16, i % 3 == 0 ? 0xC8B890 : 0xE0D4B0);
        double squat = t > 1.4 && t < 4 ? 0.7 : 1, y = Math.sin(in * 3.14) * 1.2 + 0.15;
        human(0, y, -1.8 + in * 1.8, 1, squat, -1);
        for (int i = 0; i < 12; i++) box(Math.cos(i * 0.524) * 0.26, y + 1.38 * squat, -1.8 + in * 1.8 + Math.sin(i * 0.524) * 0.18, 0.13, 0.08, 0.13, 0xD01830);
        box(0, y + 1.24 * squat, -1.56 + in * 1.8, 0.15, 0.14, 0.1, 0xF5C518);
        if (t > 2.6) {
            double pop = clamp((t - 2.6) * 3);
            for (int i = 0; i < 4; i++) box(0, 0.12 + i * 0.13 * pop, -0.55, (0.45 - i * 0.1) * pop, 0.14 * pop, (0.45 - i * 0.1) * pop, i % 2 == 0 ? 0x6A4018 : 0x7A4C20);
            for (int i = 0; i < 3; i++) box(Math.sin(t * 4 + i * 2) * 0.3, 0.7 + (t * 0.5 + i * 0.3) % 1, -0.55, 0.06, 0.18, 0.06, 0x90C040);
        }
        if (t > 4) word("MEOW", 2.3, 0xFFF0A0);
    }

    private static void goodboy(double t) {
        double sit = clamp(t);
        human(0, -0.35 * sit, 0, 1, 1, -1);
        for (int s = -1; s <= 1; s += 2) {
            box(s * 0.3, 1.81 - 0.35 * sit, 0, 0.12, 0.1, 0.2, 0x8B5A2B);
            box(s * 0.36, 1.44 - 0.35 * sit, 0, 0.09, 0.42, 0.2, 0x6E4520);
        }
        double pat = Math.abs(Math.sin(t * 6)) * 0.2;
        if (t > 1) { // streichelnde Hand
            box(0, 1.7 + pat, 0, 0.5, 0.18, 0.55, 0xE0A87E);
            for (int i = 0; i < 4; i++) box(-0.18 + i * 0.12, 1.66 + pat, 0.36, 0.1, 0.12, 0.22, 0xD09870);
            box(0, 1.88 + pat, -0.1, 0.34, 1.2, 0.34, 0x3060A0);
            word("GOOD BOY", 3.4, 0xFFE860);
        }
        double f = clamp((t - 2.5) * 2);
        box(0, 2.5 * (1 - f), 0.7, 0.6 * f, 0.13, 0.13, 0xF4F0E0);
        for (int s = -1; s <= 1; s += 2) box(s * 0.33 * f, 2.5 * (1 - f) - 0.06, 0.7, 0.16 * f, 0.26 * f, 0.18, 0xF4F0E0);
        burst(2, t - 3, 40, 1.5, 0.09, 0xFF4070, 0xFFE860);
    }

    private static void toast(double t) {
        double fall = Math.min(1, t / 0.8), y = 8 * (1 - fall * fall), up = clamp((t - 3.5) / 1.5) * 8;
        double flat = t < 0.6 ? 1 : t < 3.5 ? Math.max(0.08, y / 1.9) : 0.08 + 0.92 * clamp((t - 4) * 2);
        human(0, 0, 0, 1 + (1 - flat) * 0.4, Math.min(1, flat), -1);
        double b = y + 0.18 + up;
        box(0, b, 0, 2, 0.45, 1.9, 0xF2CE80);
        for (int s = -1; s <= 1; s += 2) {
            box(s * 1.04, b - 0.02, 0, 0.12, 0.5, 1.95, 0x9A5A20);
            box(0, b - 0.02, s * 0.99, 2.15, 0.5, 0.12, 0x8A4A18);
            box(s * 0.35, b + 0.45, 0.2, 0.18, 0.04, 0.24, 0x2A1808);
            box(s * 0.36, b + 0.5, 0.22, 0.06, 0.02, 0.08, 0xFFFFFF);
        }
        box(0, b + 0.45, -0.35, 0.6, 0.04, 0.14, 0x5A2A10);
        for (int i = 0; i < 40; i++) box(rnd(i) * 1.7 - 0.85, b + 0.44, rnd(i + 3) * 1.6 - 0.8, 0.11, 0.03, 0.11, i % 2 == 0 ? 0xD89C48 : 0xFFE0A0);
        box(0.3, b + 0.47, 0.5, 0.5, 0.12, 0.35, 0xFFF080);
        burst(0.3, t - 0.8, 60, 3, 0.11, 0xF2CE80, 0x9A5A20, 0xD89C48);
    }

    private static void sandworm(double t) {
        double rise = clamp((t - 1) / 1.2), dive = clamp((t - 3.6) / 1.8), h = 5 * rise * (1 - dive);
        for (int i = 0; i < 90; i++) { // bebender Sand
            double a = rnd(i) * 6.283, r = rnd(i + 1) * 3, shake = t < 1.6 ? Math.abs(Math.sin(t * 25 + i)) * 0.12 : 0;
            box(Math.cos(a) * r, shake, Math.sin(a) * r, 0.35, 0.05 + rnd(i + 2) * 0.08, 0.35, i % 3 == 0 ? 0xC8A060 : 0xE0BC78);
        }
        if (t < 2.3) human(0, rise * 2.5, 0, 1, 1, -1);
        double mouth = 1.5 - 0.9 * clamp((t - 2.2) * 2);
        for (int ring = 0; ring < h / 0.35; ring++) {
            double y = ring * 0.35, r = 1.25 + Math.sin(ring * 0.8) * 0.08, sway = Math.sin(t * 2 + ring * 0.2) * ring * 0.012;
            for (int i = 0; i < 16; i++) {
                double a = i * 0.3927;
                box(sway + Math.cos(a) * r, y, Math.sin(a) * r, 0.5, 0.33, 0.5, ring % 3 == 0 ? 0x7A5230 : mix(0xA87848, 0xC89868, rnd(i + ring * 16)));
            }
        }
        if (h > 0.5)
            for (int i = 0; i < 16; i++) {
                double a = i * 0.3927, sway = Math.sin(t * 2 + h * 0.57) * h * 0.034;
                for (int n = 0; n < 4; n++)
                    box(sway + Math.cos(a) * (mouth - n * 0.13), h + n * 0.3 * (mouth - 0.4), Math.sin(a) * (mouth - n * 0.13), 0.4 - n * 0.09, 0.35, 0.4 - n * 0.09, n < 2 ? 0x8A5A38 : 0x6A2820);
                box(sway + Math.cos(a) * (mouth - 0.45), h + 0.1, Math.sin(a) * (mouth - 0.45), 0.09, 0.5, 0.09, 0xF4EAD0);
            }
        burst(0.3, t - 1, 80, 3, 0.18, 0xE0BC78, 0xC8A060);
        burst(0.3, t - 4.6, 60, 2, 0.16, 0xE0BC78, 0xC8A060);
    }

    private static void banana(double t) {
        double run = clamp(t / 1.6), z = 7 - run * 6, kick = clamp((t - 1.6) * 5) * (1 - clamp((t - 2.1) * 3));
        double step = t < 1.6 ? Math.sin(t * 16) : 0, hop = Math.abs(step) * 0.12, dance = t > 2.6 ? Math.abs(Math.sin(t * 7)) * 0.25 : 0;
        double f = Math.max(0, t - 1.75);
        if (f < 3) human(0, f * 6 - f * f * 2.2, -f * 7, 1, 1, -1);
        for (int s = -1; s <= 1; s += 2) {
            double reach = s > 0 ? kick * 0.8 : 0;
            box(s * 0.2, reach * 0.6, z + s * step * 0.3 - reach, 0.12, 0.6, 0.12, 0x202020);
            box(s * 0.2, reach * 0.6, z + s * step * 0.3 - reach - 0.12, 0.2, 0.12, 0.42, 0xE02828);
            box(s * 0.55, 1.35 + hop + dance, z, 0.4, 0.09, 0.09, 0x202020);
            box(s * 0.8, 1.35 + hop + dance + s * step * 0.2, z, 0.18, 0.2, 0.18, 0xF8F8F8);
        }
        for (int i = 0; i < 14; i++) {
            double k = i / 13.0, w = 0.25 + Math.sin(k * 3.14) * 0.45, bend = Math.pow(k - 0.5, 2) * 1.4;
            int c = i == 0 || i == 13 ? 0x5A3A10 : mix(0xF0C000, 0xFFF060, Math.sin(k * 3.14));
            box(0, 0.55 + hop + dance + i * 0.15, z + bend - 0.15, w, 0.16, w * 0.85, c);
        }
        double face = z - 0.55 + 0.02, y = 1.75 + hop + dance;
        for (int s = -1; s <= 1; s += 2) {
            box(s * 0.13, y, face, 0.16, 0.2, 0.04, 0xFFFFFF);
            box(s * 0.11, y + 0.04, face - 0.03, 0.07, 0.09, 0.02, 0x101010);
        }
        box(0, y - 0.25, face, 0.28, t > 1.9 ? 0.14 : 0.05, 0.04, 0x601010);
        if (t > 2.3) word("EZ EZ", 3 + dance, 0xFFF040);
        if (t > 3.5) word("EZ KILL", 3.55 + dance, 0xFF5050);
        burst(1, t - 1.75, 25, 2, 0.1, 0xFFF040, 0xFFFFFF);
    }

    /** 10 weitere Animationen mit je 9 Varianten. */
    private static void show(int f, Effect e, double t) {
        int k = e.motion, c = e.color, c2 = e.color2;
        double g = clamp(t / 1.2);
        switch (f) {
            case 0 -> { // Wolke regnet auf den Spieler
                human(0, 0, 0, 1, 1, t > 2.5 ? c : -1);
                for (int i = 0; i < 18; i++) box(rnd(i) * 2 - 1, 3.2 + rnd(i + 1) * 0.5, rnd(i + 2) * 1.4 - 0.7, 0.7 * g, 0.4 * g, 0.7 * g, mix(c2, 0xFFFFFF, rnd(i) * 0.5));
                for (int i = 0; i < 20 + k * 4; i++) {
                    double p = (t * (0.8 + k * 0.1) + rnd(i)) % 1, s = 0.05 + (k % 3) * 0.04;
                    box(rnd(i + 3) * 1.6 - 0.8, 3.2 * (1 - p), rnd(i + 4) * 1.2 - 0.6, s, s * (1 + k % 2 * 3), s, c);
                }
            }
            case 1 -> { // Stapel wächst auf dem Kopf
                human(0, 0, 0, 1, 1, -1);
                double sway = Math.sin(t * 3) * 0.02;
                for (int i = 0; i < 6 + k; i++) {
                    double in = clamp(t * 3 - i * 0.4);
                    if (in > 0 && t < 4) box(sway * i * i, 1.92 + i * 0.26 + (1 - in) * 4, 0, 0.7 - (k % 3) * 0.1 - i % 2 * 0.15, 0.25, 0.7 - (k % 3) * 0.1, i % 2 == 0 ? c : c2);
                }
                burst(2.5, t - 4, 70, 2, 0.2, c, c2);
            }
            case 2 -> { // Versinken in einer Pfütze
                double sink = clamp((t - 0.8) / 3) * 2.2, r = 0.6 + g * (1 + (k % 3) * 0.3);
                for (int i = 0; i < 30; i++) box(Math.cos(i * 0.209) * r, 0, Math.sin(i * 0.209) * r, 0.3, 0.08 + Math.sin(t * 5 + i) * 0.03, 0.3, c);
                box(0, 0, 0, r * 1.5, 0.05, r * 1.5, mix(c, 0, 0.3));
                human(Math.sin(t * 9) * 0.05 * (k % 2), -sink, 0, 1, 1, -1);
                for (int i = 0; i < 6 + k; i++) {
                    double p = (t + rnd(i)) % 1, s = 0.2 * Math.sin(p * 3.14);
                    box(rnd(i + 1) * r - r / 2, p * 0.5, rnd(i + 2) * r - r / 2, s, s, s, c2);
                }
            }
            case 3 -> { // Verformen
                double p = clamp((t - 0.5) / 2), back = clamp((t - 3.5) / 1), m = p * (1 - back);
                double s = 1, sy = 1, y = 0, keep = yaw;
                if (k % 3 == 0) sy = 1 + m * (1 + k * 0.2);
                if (k % 3 == 1) s = 1 + m * (0.5 + k * 0.1);
                if (k % 3 == 2) s = 1 - m * 0.8;
                if (k >= 3) yaw += t * t * 60 * (k - 2);
                if (k >= 6) y = m * 1.5;
                human(0, y, 0, s, sy, -1);
                yaw = keep;
                for (int i = 0; i < 24; i++) box(Math.cos(i + t * 4) * 1.2, i * 0.1, Math.sin(i + t * 4) * 1.2, 0.09 * m, 0.09 * m, 0.09 * m, i % 2 == 0 ? c : c2);
            }
            case 4 -> { // tanzende Mini-Klone
                int n = 3 + k % 5;
                for (int i = 0; i < n; i++) {
                    double a = i * 6.283 / n + t * (k % 2 == 0 ? 1 : -1.5), r = g * 1.6;
                    double jump = Math.abs(Math.sin(t * (4 + k % 3) + i * (k > 4 ? 1 : 0))) * 0.5;
                    human(Math.cos(a) * r, jump, Math.sin(a) * r, 0.45, 1, k > 6 ? c : -1);
                }
                if (t < 1) human(0, 0, 0, 1 - g, 1, -1);
                burst(1, t - 0.8, 40, 2, 0.1, c, c2);
            }
            case 5 -> { // Ketten wickeln ein
                human(0, t > 2.5 ? clamp(t - 2.5) * (k % 3) * 0.6 : 0, 0, 1, 1, -1);
                for (int i = 0; i < Math.min(80, t * 40); i++) {
                    double a = i * (0.35 + k * 0.02), h = i * 0.022, wide = i % 2;
                    box(Math.cos(a) * 0.55, h, Math.sin(a) * 0.55, 0.09 + wide * 0.08, 0.08 + (1 - wide) * 0.08, 0.09 + wide * 0.08, i % 2 == 0 ? c : mix(c, 0, 0.35));
                }
                box(0, 1, 0.6, 0.3 * g, 0.3 * g, 0.12, c2);
                burst(1, t - 4.2, 50, 2.5, 0.12, c);
            }
            case 6 -> { // Aufblasen und platzen
                double blow = clamp(t / 3);
                if (t < 3) {
                    human(Math.sin(t * 30) * 0.04 * blow, blow * (k % 3) * 0.7, 0, 1 + blow * (0.4 + k * 0.05), 1, -1);
                    for (int i = 0; i < 3 + k; i++) box(Math.cos(i * 2.4) * (0.8 + blow), 1 + rnd(i), Math.sin(i * 2.4) * (0.8 + blow), 0.1, 0.1, 0.1, c2);
                }
                burst(1.5, t - 3, 110, 3.5, 0.13, c, c2, 0xFFFFFF, skin(10, 12));
                if (t > 3 && t < 4.5) word("BOOM", 2.6, c);
            }
            case 7 -> { // Kanonen schießen von allen Seiten
                human(0, 0, 0, 1, 1, -1);
                int n = 2 + k % 4;
                for (int i = 0; i < n; i++) {
                    double a = i * 6.283 / n, x = Math.cos(a) * 2.6, z = Math.sin(a) * 2.6, p = (t * 1.2 + i * 0.25) % 1;
                    box(x, 0.3, z, 0.6, 0.6, 0.6, 0x34343C);
                    box(x * 0.86, 0.75, z * 0.86, 0.35, 0.35, 0.35, 0x50505A);
                    for (int s = -1; s <= 1; s += 2) box(x + s * 0.35 * Math.sin(a), 0, z - s * 0.35 * Math.cos(a), 0.2, 0.45, 0.2, 0x6A4420);
                    if (t < 4) box(x * (1 - p), 0.9 + Math.sin(p * 3.14) * (k % 3) * 0.6, z * (1 - p), 0.22, 0.22, 0.22, i % 2 == 0 ? c : c2);
                }
                burst(1, (t - 0.8) % 1.2, 15, 1.5, 0.09, c, c2);
            }
            case 8 -> { // Karussell
                double lift = clamp((t - 1) / 1.5) * 1.2, keep = yaw;
                yaw += t * 90;
                human(0, lift, 0, 1, 1, -1);
                yaw = keep;
                box(0, 0, 0, 2.8 * g, 0.15, 2.8 * g, c2);
                box(0, 3.2 + lift, 0, 2.6 * g, 0.2, 2.6 * g, c);
                for (int i = 0; i < 4 + k % 4; i++) {
                    double a = i * 6.283 / (4 + k % 4) + t * (1.5 + k * 0.2), x = Math.cos(a) * 1.2, z = Math.sin(a) * 1.2;
                    double y = 0.8 + Math.sin(t * 3 + i * 2) * 0.35;
                    box(x, 0.15, z, 0.07, 3.05 + lift, 0.07, 0xF5C518);
                    box(x, y, z, 0.35, 0.3, 0.5, i % 2 == 0 ? c : 0xFFFFFF);
                    box(x, y + 0.3, z + 0.18, 0.22, 0.25, 0.22, i % 2 == 0 ? c : 0xFFFFFF);
                }
            }
            default -> { // Musik und Memes
                double beat = Math.abs(Math.sin(t * 7));
                human(0, beat * 0.3, 0, 1, 1 - (1 - beat) * 0.1, -1);
                for (int i = 0; i < 10; i++) {
                    double x = -2.25 + i * 0.5, h = 0.2 + Math.abs(Math.sin(t * (5 + i % 3) + i * 1.7)) * 1.4 * g;
                    box(x, 0, -1.2, 0.35, h, 0.35, mix(c, c2, i / 9.0));
                }
                for (int i = 0; i < 8; i++) {
                    double p = (t * 0.6 + i / 8.0) % 1, x = Math.sin(i * 2.4 + t) * 1.3, z = Math.cos(i * 2.4) * 0.8, y = 0.8 + p * 2.2;
                    box(x, y, z, 0.18, 0.14, 0.1, c);
                    box(x + 0.07, y + 0.1, z, 0.04, 0.4, 0.04, c);
                    box(x + 0.15, y + 0.42, z, 0.18, 0.07, 0.04, c2);
                }
                String[] words = {"OOOH", "OH NO", "GG", "GG EZ", "UIUIUI", "BOING", "BONK", "WOW", "HMMM"};
                word(words[k], 2.7 + beat * 0.15, c);
            }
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
