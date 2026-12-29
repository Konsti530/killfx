package de.killfx;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.*;
import java.util.*;

public class Favorites {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx-favorites.txt");
    public static final Set<Effect> SET = EnumSet.noneOf(Effect.class);

    static {
        try {
            for (String line : Files.readAllLines(FILE))
                try { SET.add(Effect.valueOf(line)); } catch (IllegalArgumentException ignored) {}
        } catch (Exception ignored) {}
    }

    public static void toggle(Effect e) {
        if (!SET.remove(e)) SET.add(e);
        try { Files.write(FILE, SET.stream().map(Effect::name).toList()); } catch (Exception ignored) {}
    }
}
