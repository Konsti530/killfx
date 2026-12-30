package de.killfx;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Dauer pro Effekt in Sekunden, 0 = für immer. */
public class Times {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx-times.properties");
    private static final Properties P = new Properties();
    private static final int[] STEPS = {5, 8, 10, 15, 20, 30, 45, 60, 80, 120, 300, 600, 0};

    static {
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); } catch (IOException ignored) {}
    }

    public static int get(Effect e) {
        try { return Integer.parseInt(P.getProperty(e.name())); }
        catch (NumberFormatException x) { return standard(e); }
    }

    public static int standard(Effect e) { return e.isStatue() || e == Effect.GRAVE || e == Effect.CAGE ? 30 : 8; }

    public static java.util.List<Effect> changed() {
        return java.util.Arrays.stream(Effect.values()).filter(e -> get(e) != standard(e)).toList();
    }

    public static void reset(Effect e) { P.remove(e.name()); save(); }

    public static void resetAll() { P.clear(); save(); }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Kill Effects"); } catch (IOException ignored) {}
    }

    public static void change(Effect e, int dir) {
        int now = get(e), i = 0;
        while (i < STEPS.length - 1 && STEPS[i] != now) i++;
        P.setProperty(e.name(), String.valueOf(STEPS[Math.max(0, Math.min(STEPS.length - 1, i + dir))]));
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Kill Effects"); } catch (IOException ignored) {}
    }
}
