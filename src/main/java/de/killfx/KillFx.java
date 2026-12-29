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
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.math.Vec3d;
import java.util.regex.Pattern;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class KillFx implements ClientModInitializer {
    public static Effect selected = Effect.GOLD;
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("killfx.txt");
    private static final Map<UUID, Seen> SEEN = new HashMap<>();
    private static final Map<UUID, Long> PLAYED = new HashMap<>();
    private static long ticks;
    private final Map<UUID, Long> hits = new HashMap<>();
    private final Map<UUID, Long> pending = new HashMap<>();
    private final Map<UUID, Boolean> verdict = new HashMap<>();
    private final Set<UUID> dead = new HashSet<>();
    private ClientWorld lastWorld;
    private Vec3d trapPos;
    private long trapTime;

    private record Seen(String name, Vec3d pos, float yaw, long time) {}

    @Override
    public void onInitializeClient() {
        Effects.init();
        try { selected = Effect.valueOf(Files.readString(CONFIG).trim()); } catch (Exception ignored) {}

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killfx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyBinding.Category.create(Identifier.of("killfx", "main"))));

        // Nahkampf (auch Streitkolben) und das Zünden von End-Kristallen
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                if (entity instanceof PlayerEntity) hits.put(entity.getUuid(), ticks);
                if (entity instanceof EndCrystalEntity) trap(entity.getEntityPos());
            }
            return ActionResult.PASS;
        });
        // TNT, TNT-Loren, Kristalle und Seelenanker, die ich selbst benutze
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (world.isClient() && (stack.isOf(Items.TNT_MINECART) || stack.isOf(Items.TNT)
                    || stack.isOf(Items.END_CRYSTAL) || stack.isOf(Items.FLINT_AND_STEEL)
                    || world.getBlockState(hit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)))
                trap(hit.getPos());
            return ActionResult.PASS;
        });
        // Todesnachricht: sagt am zuverlässigsten, wer getötet hat
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) deathMessage(MinecraftClient.getInstance(), message);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new EffectScreen());
            tick(client);
        });
    }

    private boolean recent(UUID id) {
        Long last = hits.get(id);
        return last != null && ticks - last <= 40;
    }

    private boolean nearTrap(Vec3d pos) {
        return trapPos != null && ticks - trapTime < 200 && pos.distanceTo(trapPos) < 10;
    }

    private void trap(Vec3d pos) {
        trapPos = pos;
        trapTime = ticks;
    }

    private void deathMessage(MinecraftClient client, Text message) {
        if (client.player == null || !(message.getContent() instanceof TranslatableTextContent t)
                || !t.getKey().startsWith("death.") || t.getArgs().length < 2) return;
        String victim = text(t.getArgs()[0]);
        String killer = text(t.getArgs()[1]);
        boolean mine = has(killer, client.player.getName().getString());
        // nur ein Veto, wenn wirklich ein anderer Spieler genannt wird
        boolean other = !mine && SEEN.values().stream().anyMatch(s -> has(killer, s.name()));
        if (!mine && !other) return;
        SEEN.forEach((id, s) -> {
            if (!id.equals(client.player.getUuid()) && has(victim, s.name())) {
                verdict.put(id, mine);
                if (!pending.containsKey(id) && !dead.contains(id)) pending.put(id, ticks + 3);
            }
        });
    }

    private static String text(Object o) {
        return o instanceof Text t ? t.getString() : String.valueOf(o);
    }

    private static boolean has(String text, String name) {
        return text.matches("(?s)(.*[^A-Za-z0-9_])?" + Pattern.quote(name) + "([^A-Za-z0-9_].*)?");
    }

    private void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            hits.clear();
            dead.clear();
            pending.clear();
            verdict.clear();
            SEEN.clear();
            PLAYED.clear();
            Effects.clear();
        }
        if (ticks % 100 == 0) Share.update(client);
        ticks++;
        if (client.world == null || client.player == null || client.isPaused()) return;
        Set<UUID> present = new HashSet<>();
        for (PlayerEntity p : client.world.getPlayers()) {
            UUID id = p.getUuid();
            present.add(id);
            Skins.load(p);
            Seen before = SEEN.put(id, new Seen(p.getName().getString(), p.getEntityPos(), p.getYaw(), ticks));
            if (p == client.player) continue;
            DamageSource source = p.getRecentDamageSource();
            if (source != null && p.hurtTime > 0) {
                if (source.getAttacker() == client.player) hits.put(id, ticks);
                else if (source.getAttacker() instanceof PlayerEntity) hits.remove(id);
                else if (source.isIn(DamageTypeTags.IS_EXPLOSION) && nearTrap(p.getEntityPos()))
                    hits.put(id, ticks);
            }
            // sofort wegteleportiert (Respawn) oder Zuschauer
            if (before != null && recent(id) && (p.isSpectator() || before.pos().distanceTo(p.getEntityPos()) > 16)) {
                SEEN.put(id, before = new Seen(before.name(), before.pos(), before.yaw(), ticks));
                pending.putIfAbsent(id, ticks + 3);
            }
            if (!p.isDead()) dead.remove(id);
            else if (dead.add(id)) pending.putIfAbsent(id, ticks + 3);
        }
        // direkt nach dem Treffer verschwunden (z. B. Bot verlässt beim Tod)
        SEEN.forEach((id, s) -> {
            if (present.contains(id) || s.time() != ticks - 1) return;
            boolean trapped = nearTrap(s.pos());
            if (recent(id) || trapped) {
                if (trapped) hits.put(id, ticks);
                pending.putIfAbsent(id, ticks + 3);
            }
            dead.remove(id);
        });
        // kurz warten, damit die Todesnachricht ankommen kann
        for (Iterator<Map.Entry<UUID, Long>> it = pending.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, Long> e = it.next();
            if (ticks < e.getValue()) continue;
            UUID id = e.getKey();
            it.remove();
            Boolean said = verdict.remove(id);
            Long last = hits.remove(id);
            boolean mine = said != null ? said : last != null && ticks - last <= 100;
            if (mine) {
                Effect effect = Pool.next();
                if (play(client, id, effect)) Share.send(client.player.getUuid(), id, effect);
            }
        }
    }

    private static boolean play(MinecraftClient client, UUID victim, Effect effect) {
        Seen s = SEEN.get(victim);
        if (s == null || ticks - s.time() > 40 || ticks - PLAYED.getOrDefault(victim, -100L) < 40) return false;
        PLAYED.put(victim, ticks);
        Effects.play(effect, client.world, s.pos(), s.yaw(), victim);
        return true;
    }

    /** Effekt eines anderen Mod-Nutzers. */
    static void remote(MinecraftClient client, UUID killer, UUID victim, Effect effect) {
        if (client.world == null || client.player == null || killer.equals(client.player.getUuid())) return;
        if (client.getNetworkHandler().getPlayerListEntry(killer) != null) play(client, victim, effect);
    }

    public static void select(Effect effect) {
        selected = effect;
        try { Files.writeString(CONFIG, effect.name()); } catch (Exception ignored) {}
    }
}
