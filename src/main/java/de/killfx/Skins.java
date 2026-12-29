package de.killfx;

import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.entity.player.PlayerEntity;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Lädt die Skin-Pixel (64x64, ARGB) jedes gesehenen Spielers. */
public class Skins {
    private static final Map<UUID, int[]> PIXELS = new ConcurrentHashMap<>();
    private static final Set<UUID> ASKED = new HashSet<>();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final int[] FALLBACK = fallback();

    public static int[] get(UUID id) { return PIXELS.getOrDefault(id, FALLBACK); }

    public static void load(PlayerEntity player) {
        UUID id = player.getUuid();
        if (!ASKED.add(id)) return;
        try {
            for (Property p : player.getGameProfile().properties().get("textures")) {
                String json = new String(Base64.getDecoder().decode(p.value()));
                var skin = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures")
                        .getAsJsonObject("SKIN");
                String url = skin.get("url").getAsString();
                boolean slim = skin.has("metadata")
                        && "slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString());
                HTTP.sendAsync(HttpRequest.newBuilder(URI.create(url.replace("http://", "https://"))).build(),
                        HttpResponse.BodyHandlers.ofByteArray()).thenAccept(r -> read(id, r.body(), slim));
            }
        } catch (Exception ignored) {}
    }

    private static void read(UUID id, byte[] png, boolean slim) {
        try (NativeImage img = NativeImage.read(new ByteArrayInputStream(png))) {
            int[] out = new int[4097];
            for (int y = 0; y < Math.min(64, img.getHeight()); y++)
                for (int x = 0; x < 64; x++) out[y * 64 + x] = img.getColorArgb(x, y);
            if (img.getHeight() == 32) // alte Skins: linke Glieder = rechte
                for (int y = 0; y < 16; y++)
                    for (int x = 0; x < 16; x++) {
                        out[(48 + y) * 64 + 16 + x] = out[(16 + y) * 64 + x];
                        out[(48 + y) * 64 + 32 + x] = out[(16 + y) * 64 + 40 + x];
                    }
            out[4096] = slim ? 1 : 0;
            PIXELS.put(id, out);
        } catch (Exception ignored) {}
    }

    private static int[] fallback() {
        int[] s = new int[4097];
        for (int y = 0; y < 64; y++)
            for (int x = 0; x < 64; x++) {
                boolean legs = (y >= 16 && y < 32 && x < 16) || (y >= 48 && x >= 16 && x < 32);
                boolean over = (y >= 32 && y < 48) || (y >= 48 && (x < 16 || x >= 48));
                int c = over ? 0 : y < 16 ? (x >= 32 ? 0 : y < 10 ? 0xFF4A2F1B : 0xFFD9A07A) : legs ? 0xFF3B3F99 : 0xFF2FA8A8;
                if (x >= 8 && x < 16 && y >= 10 && y < 16) c = 0xFFD9A07A;
                if (y == 12 && (x == 10 || x == 13)) c = 0xFF2A2A6A;
                s[y * 64 + x] = c;
            }
        return s;
    }
}
