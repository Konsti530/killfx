package de.killfx;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.*;
import java.util.*;

/** Zufallsmodus: 0 aus, 1 alle Effekte, 2 nur ausgewählte. */
public class Pool {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx-random.txt");
    private static final Random R = new Random();
    public static final Set<Effect> CHOSEN = EnumSet.noneOf(Effect.class);
    public static int mode;

    static {
        try {
            for (String line : Files.readAllLines(FILE)) {
                if (line.startsWith("mode=")) mode = Integer.parseInt(line.substring(5));
                else try { CHOSEN.add(Effect.valueOf(line)); } catch (IllegalArgumentException ignored) {}
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        List<String> out = new ArrayList<>();
        out.add("mode=" + mode);
        CHOSEN.forEach(e -> out.add(e.name()));
        try { Files.write(FILE, out); } catch (Exception ignored) {}
    }

    /** Effekt für den nächsten Kill. */
    public static Effect next() {
        if (mode == 0 || (mode == 2 && CHOSEN.isEmpty())) return KillFx.selected;
        List<Effect> from = new ArrayList<>(mode == 2 ? CHOSEN : Arrays.asList(Effect.values()));
        from.remove(Effect.NONE);
        if (mode == 1) from.removeIf(e -> e.secret() != null);
        return from.get(R.nextInt(from.size()));
    }
}
