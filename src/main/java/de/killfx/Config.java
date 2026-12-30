package de.killfx;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Einstellungen gegen Lags und für den Ton. */
public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx-settings.properties");
    private static final Properties P = new Properties();
    public static final String[] KEYS = {"distance", "max", "detail", "debris", "volume"};
    public static final String[] LABELS = {"Sichtweite (Blöcke)", "Effekte gleichzeitig", "Detailstufe", "Trümmer (%)", "Lautstärke (%)"};
    private static final int[][] STEPS = {{16, 24, 32, 48, 64, 80, 128}, {1, 3, 5, 10, 15, 25, 40}, {1, 2, 3},
            {0, 25, 50, 75, 100}, {0, 25, 50, 75, 100}};
    private static final int[] DEFAULTS = {64, 15, 3, 100, 100};

    static {
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); } catch (IOException ignored) {}
    }

    public static int get(int i) {
        try { return Integer.parseInt(P.getProperty(KEYS[i])); }
        catch (NumberFormatException e) { return DEFAULTS[i]; }
    }

    public static void reset() {
        P.clear();
        try { Files.deleteIfExists(FILE); } catch (IOException ignored) {}
    }

    public static void change(int i, int dir) {
        int pos = 0;
        while (pos < STEPS[i].length - 1 && STEPS[i][pos] < get(i)) pos++;
        P.setProperty(KEYS[i], String.valueOf(STEPS[i][Math.max(0, Math.min(STEPS[i].length - 1, pos + dir))]));
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Kill Effects"); } catch (IOException ignored) {}
    }
}
