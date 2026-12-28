package de.killfx;

import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class Effects {
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static final Random R = new Random();
    private static int nextId = -1_000_000;

    private static class Active {
        Effect type; Vec3d pos; ArmorStandEntity statue; int age;
    }

    public static void clear() { ACTIVE.clear(); }

    public static void play(Effect type, ClientWorld world, Vec3d pos, float yaw) {
        if (type == Effect.NONE) return;
        Active a = new Active();
        a.type = type;
        a.pos = pos;
        switch (type) {
            case GOLD -> {
                a.statue = statue(world, pos, yaw, Items.GOLD_BLOCK, Items.GOLDEN_CHESTPLATE,
                        Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, -1);
                sound(world, pos, SoundEvents.BLOCK_ANVIL_LAND);
            }
            case DIAMOND -> {
                a.statue = statue(world, pos, yaw, Items.DIAMOND_BLOCK, Items.DIAMOND_CHESTPLATE,
                        Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, -1);
                sound(world, pos, SoundEvents.BLOCK_BEACON_ACTIVATE);
            }
            case ICE -> {
                a.statue = statue(world, pos, yaw, Items.BLUE_ICE, Items.LEATHER_CHESTPLATE,
                        Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS, 0x9FDCFF);
                sound(world, pos, SoundEvents.BLOCK_GLASS_BREAK);
            }
            case LIGHTNING -> {
                LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
                bolt.setId(nextId--);
                bolt.refreshPositionAndAngles(pos.x, pos.y, pos.z, 0, 0);
                world.addEntity(bolt);
            }
            case EXPLOSION -> {
                world.addParticleClient(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 1, pos.z, 0, 0, 0);
                sound(world, pos, SoundEvents.ENTITY_GENERIC_EXPLODE.value());
            }
            case TOTEM -> sound(world, pos, SoundEvents.ITEM_TOTEM_USE);
            case BLOOD -> {
                burst(world, new BlockStateParticleEffect(ParticleTypes.BLOCK,
                        Blocks.REDSTONE_BLOCK.getDefaultState()), pos, 150, 0.3);
                sound(world, pos, SoundEvents.BLOCK_SLIME_BLOCK_BREAK);
            }
            case EMERALD -> {
                a.statue = statue(world, pos, yaw, Items.EMERALD_BLOCK, Items.LEATHER_CHESTPLATE,
                        Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS, 0x17DD62);
                sound(world, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME);
            }
            case NETHERITE -> {
                a.statue = statue(world, pos, yaw, Items.NETHERITE_BLOCK, Items.NETHERITE_CHESTPLATE,
                        Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, -1);
                sound(world, pos, SoundEvents.BLOCK_ANVIL_LAND);
            }
            case SONIC -> {
                for (int i = 0; i < 8; i++) particle(world, ParticleTypes.SONIC_BOOM, pos.add(0, i, 0), 0);
                sound(world, pos, SoundEvents.ENTITY_WARDEN_SONIC_BOOM);
            }
            case ANGEL -> sound(world, pos, SoundEvents.BLOCK_BEACON_ACTIVATE);
            default -> {}
        }
        ACTIVE.add(a);
    }

    public static void tick(ClientWorld world) {
        Iterator<Active> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Active a = it.next();
            a.age++;
            Vec3d p = a.pos;
            double angle = a.age * 0.5;
            switch (a.type) {
                case GOLD -> burst(world, ParticleTypes.WAX_ON, p, 2, 0.1);
                case DIAMOND -> burst(world, ParticleTypes.END_ROD, p, 2, 0.05);
                case ICE -> {
                    burst(world, a.age < 40 ? ParticleTypes.SNOWFLAKE : ParticleTypes.SPLASH, p, 6, 0.05);
                    // ab 2 Sekunden versinkt die Figur im Boden: sie "schmilzt"
                    if (a.age > 40 && a.statue != null)
                        a.statue.setPosition(p.x, p.y - (a.age - 40) * 0.025, p.z);
                }
                case FIRE -> {
                    for (int i = 0; i < 8; i++)
                        particle(world, ParticleTypes.FLAME, p.add(Math.cos(angle + i) * 0.7,
                                R.nextDouble() * 3, Math.sin(angle + i) * 0.7), 0.08);
                }
                case SOUL -> particle(world, ParticleTypes.SOUL,
                        p.add(Math.cos(angle) * 0.4, a.age * 0.06, Math.sin(angle) * 0.4), 0.02);
                case HEARTS -> burst(world, ParticleTypes.HEART, p, 2, 0);
                case TOTEM -> { if (a.age < 20) burst(world, ParticleTypes.TOTEM_OF_UNDYING, p, 15, 0.5); }
                case PORTAL -> {
                    for (int i = 0; i < 12; i++) {
                        double r = 2.0 * (1 - a.age / 80.0), t = angle + i * Math.PI / 6;
                        particle(world, ParticleTypes.SQUID_INK,
                                p.add(Math.cos(t) * r, 1, Math.sin(t) * r), 0);
                    }
                }
                case EMERALD -> burst(world, ParticleTypes.HAPPY_VILLAGER, p, 3, 0);
                case NETHERITE -> burst(world, ParticleTypes.LARGE_SMOKE, p, 2, 0.02);
                case BLUEFIRE -> {
                    for (int i = 0; i < 8; i++)
                        particle(world, ParticleTypes.SOUL_FIRE_FLAME, p.add(Math.cos(angle + i) * 0.7,
                                R.nextDouble() * 3, Math.sin(angle + i) * 0.7), 0.08);
                }
                case TORNADO -> {
                    for (int i = 0; i < 16; i++) {
                        double h = i * 0.25, r = 0.3 + h * 0.3, t = angle + i * 0.8;
                        particle(world, ParticleTypes.CLOUD, p.add(Math.cos(t) * r, h, Math.sin(t) * r), 0);
                    }
                }
                case CHERRY -> burst(world, ParticleTypes.CHERRY_LEAVES, p.add(0, 1.5, 0), 4, 0.1);
                case MUSIC -> { if (a.age % 3 == 0) burst(world, ParticleTypes.NOTE, p, 3, 0); }
                case HELIX -> {
                    for (int i = 0; i < 2; i++) {
                        double t = angle + i * Math.PI, h = (a.age % 40) * 0.08;
                        particle(world, ParticleTypes.END_ROD, p.add(Math.cos(t), h, Math.sin(t)), 0);
                    }
                }
                case METEOR -> {
                    if (a.age <= 25) {
                        Vec3d m = p.add((25 - a.age) * 0.3, (25 - a.age) * 0.8, 0);
                        burst(world, ParticleTypes.FLAME, m, 15, 0.03);
                        burst(world, ParticleTypes.LARGE_SMOKE, m, 5, 0.02);
                    }
                    if (a.age == 25) {
                        particle(world, ParticleTypes.EXPLOSION_EMITTER, p, 0);
                        burst(world, ParticleTypes.LAVA, p, 30, 0);
                        sound(world, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value());
                    }
                }
                case RING -> {
                    if (a.age <= 25)
                        for (int i = 0; i < 40; i++) {
                            double t = i * Math.PI / 20, r = a.age * 0.2;
                            particle(world, ParticleTypes.ELECTRIC_SPARK,
                                    p.add(Math.cos(t) * r, 0.2, Math.sin(t) * r), 0);
                        }
                }
                case ANGEL -> {
                    if (a.age % 4 == 0)
                        for (int side = -1; side <= 1; side += 2)
                            for (int i = 1; i <= 10; i++)
                                particle(world, ParticleTypes.END_ROD, p.add(side * i * 0.18,
                                        1.2 + Math.sin(i * 0.3) * 0.9 + a.age * 0.03, 0), 0);
                }
                case RAIN -> {
                    burst(world, ParticleTypes.CLOUD, p.add(0, 2.5, 0), 3, 0);
                    burst(world, ParticleTypes.FALLING_WATER, p.add(0, 0.5, 0), 6, 0);
                }
                default -> {}
            }
            if (a.age >= 80) {
                if (a.statue != null) world.removeEntity(a.statue.getId(), Entity.RemovalReason.DISCARDED);
                it.remove();
            }
        }
    }

    private static ArmorStandEntity statue(ClientWorld world, Vec3d pos, float yaw, Item head,
                                           Item chest, Item legs, Item boots, int color) {
        ArmorStandEntity s = new ArmorStandEntity(world, pos.x, pos.y, pos.z);
        s.setId(nextId--);
        s.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
        s.setBodyYaw(yaw);
        s.setHeadYaw(yaw);
        s.setInvisible(true); // nur die Rüstung ist sichtbar
        s.setNoGravity(true);
        s.equipStack(EquipmentSlot.HEAD, new ItemStack(head));
        s.equipStack(EquipmentSlot.CHEST, dye(chest, color));
        s.equipStack(EquipmentSlot.LEGS, dye(legs, color));
        s.equipStack(EquipmentSlot.FEET, dye(boots, color));
        world.addEntity(s);
        return s;
    }

    private static ItemStack dye(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        if (color >= 0) stack.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(color));
        return stack;
    }

    private static void particle(ClientWorld world, ParticleEffect type, Vec3d p, double up) {
        world.addParticleClient(type, p.x, p.y, p.z, 0, up, 0);
    }

    private static void burst(ClientWorld world, ParticleEffect type, Vec3d p, int count, double speed) {
        for (int i = 0; i < count; i++)
            world.addParticleClient(type, p.x + R.nextGaussian() * 0.3, p.y + R.nextDouble() * 2,
                    p.z + R.nextGaussian() * 0.3, R.nextGaussian() * speed,
                    R.nextDouble() * speed, R.nextGaussian() * speed);
    }

    private static void sound(ClientWorld world, Vec3d p, SoundEvent sound) {
        world.playSoundClient(p.x, p.y, p.z, sound, SoundCategory.PLAYERS, 1f, 1f, false);
    }
}
