package de.killfx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class KillFx implements ClientModInitializer {
    public static Effect selected = Effect.GOLD;
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("killfx.txt");
    private final Map<UUID, Long> hits = new HashMap<>();
    private final Set<UUID> dead = new HashSet<>();
    private ClientWorld lastWorld;
    private long ticks;

    @Override
    public void onInitializeClient() {
        try { selected = Effect.valueOf(Files.readString(CONFIG).trim()); } catch (Exception ignored) {}

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killfx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyBinding.Category.create(Identifier.of("killfx", "main"))));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof PlayerEntity) hits.put(entity.getUuid(), ticks);
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new EffectScreen());
            tick(client);
        });
    }

    private void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            hits.clear();
            dead.clear();
            Effects.clear();
        }
        if (client.world == null || client.player == null || client.isPaused()) return;
        ticks++;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player) continue;
            UUID id = p.getUuid();
            // erfasst auch Pfeile und Dreizacke
            DamageSource source = p.getRecentDamageSource();
            if (source != null && source.getAttacker() == client.player && p.hurtTime > 0) hits.put(id, ticks);

            if (p.isDead()) {
                Long last = hits.get(id);
                if (dead.add(id) && last != null && ticks - last <= 100) {
                    Effects.play(selected, client.world, p.getEntityPos(), p.getYaw());
                    hits.remove(id);
                }
            } else {
                dead.remove(id);
            }
        }
        Effects.tick(client.world);
    }

    public static void select(Effect effect) {
        selected = effect;
        try { Files.writeString(CONFIG, effect.name()); } catch (Exception ignored) {}
    }
}
