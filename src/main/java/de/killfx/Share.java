package de.killfx;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Tauscht Kill-Effekte über den öffentlichen Dienst ntfy.sh aus. */
public class Share {
    private static final Path FLAG = FabricLoader.getInstance().getConfigDir().resolve("killfx-share.txt");
    public static boolean enabled = Files.exists(FLAG);
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static CompletableFuture<?> listener;
    private static String topic;

    public static void toggle() {
        enabled = !enabled;
        try {
            if (enabled) Files.writeString(FLAG, "an");
            else Files.deleteIfExists(FLAG);
        } catch (Exception ignored) {}
    }

    /** Verbindet sich passend zum aktuellen Server, bei Abbruch neu. */
    public static void update(MinecraftClient client) {
        String wanted = null;
        if (enabled && client.world != null && client.getCurrentServerEntry() != null)
            wanted = topicFor(client.getCurrentServerEntry().address);
        if (wanted != null && wanted.equals(topic) && listener != null && !listener.isDone()) return;
        if (listener != null) listener.cancel(true);
        listener = null;
        topic = wanted;
        if (wanted == null) return;
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://ntfy.sh/" + wanted + "/json")).build();
        final String from = wanted;
        listener = HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                .thenAccept(r -> r.body().forEach(line -> receive(client, from, line)));
        }

    public static void send(UUID killer, UUID victim, Effect effect) {
        if (topic == null || effect == Effect.NONE) return;
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://ntfy.sh/" + topic))
                .header("Cache", "no")
                .POST(HttpRequest.BodyPublishers.ofString(killer + ";" + victim + ";" + effect.name()))
                .build();
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.discarding());
    }

    private static void receive(MinecraftClient client, String from, String line) {
        try {
            JsonObject json = JsonParser.parseString(line).getAsJsonObject();
            if (!json.get("event").getAsString().equals("message")) return;
            String[] part = json.get("message").getAsString().split(";");
            UUID killer = UUID.fromString(part[0]);
            UUID victim = UUID.fromString(part[1]);
            Effect effect = Effect.valueOf(part[2]);
            client.execute(() -> {
                if (from.equals(topic)) KillFx.remote(client, killer, victim, effect);
            });
        } catch (Exception ignored) {}
    }

    private static String topicFor(String address) {
        try {
            String a = address.toLowerCase().replaceAll(":25565$", "");
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(a.getBytes(StandardCharsets.UTF_8));
            return "killfx-" + HexFormat.of().formatHex(hash, 0, 10);
        } catch (Exception e) {
            return null;
        }
    }
}
