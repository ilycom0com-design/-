package dev.hollow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public final class TheHollow implements ModInitializer {
    private static final int WARNING_TICKS = 20 * 30;
    private static final Map<ServerWorld, WorldRun> RUNS = new WeakHashMap<>();

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(TheHollow::tickWorld);
    }

    private static void tickWorld(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;

        WorldRun run = RUNS.computeIfAbsent(world, ignored -> new WorldRun());

        // Start the scenario only after a real player has entered the world.
        if (!run.started) {
            if (world.getPlayers().isEmpty()) return;

            ServerPlayerEntity firstPlayer = world.getPlayers().get(0);
            placeWarningChest(world, firstPlayer);
            run.started = true;

            for (ServerPlayerEntity player : world.getPlayers()) {
                player.sendMessage(Text.literal("§6Ты слышишь тихий шорох где-то неподалёку..."), false);
                player.sendMessage(Text.literal("§eНайди укрытие. У тебя есть 30 секунд."), false);
            }
        }

        if (!run.spawned) {
            run.elapsed++;
            if (run.elapsed == 20 || run.elapsed == 200 || run.elapsed == 400) {
                int seconds = 30 - run.elapsed / 20;
                for (ServerPlayerEntity player : world.getPlayers()) {
                    player.sendMessage(Text.literal("§cДо появления осталось " + seconds + " сек."), true);
                }
            }
            if (run.elapsed >= WARNING_TICKS) {
                spawnHollow(world);
                run.spawned = true;
                for (ServerPlayerEntity player : world.getPlayers()) {
                    player.sendMessage(Text.literal("§4Оно уже здесь."), false);
                }
            }
            return;
        }

        if (run.hollow == null || !run.hollow.isAlive()) return;

        for (var entry : new HashMap<>(run.scareTicks).entrySet()) {
            int ticks = entry.getValue() + 1;
            run.scareTicks.put(entry.getKey(), ticks);
            ServerPlayerEntity victim = world.getServer().getPlayerManager().getPlayer(entry.getKey());
            if (ticks >= 50 && victim != null && victim.isAlive()) {
                victim.damage(victim.getDamageSources().outOfWorld(), 1000.0F);
                run.scareTicks.remove(entry.getKey());
            }
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;
            double distance = run.hollow.squaredDistanceTo(player);
            if (distance < 18.0) {
                run.hollow.setTarget(player);
            }
            if (distance < 2.4 && run.caught.add(player.getUuid())) {
                run.scareTicks.put(player.getUuid(), 0);
                beginScare(player);
            }
        }
    }

    private static void placeWarningChest(ServerWorld world, ServerPlayerEntity player) {
        // Place the chest a couple of blocks in front of the player, not at
        // the world's distant default spawn point.
        BlockPos playerPos = player.getBlockPos();
        Direction facing = player.getHorizontalFacing();
        Direction[] directions = {
                facing,
                facing.rotateYClockwise(),
                facing.rotateYCounterclockwise(),
                facing.getOpposite()
        };

        BlockPos chestPos = null;
        for (Direction direction : directions) {
            BlockPos candidate = playerPos.offset(direction, 2);
            if (world.getBlockState(candidate).isAir()) {
                chestPos = candidate;
                break;
            }
        }

        if (chestPos == null) {
            BlockPos candidate = playerPos.up(2);
            if (world.getBlockState(candidate).isAir()) {
                chestPos = candidate;
            } else {
                chestPos = playerPos.up();
            }
        }

        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 3);
        BlockEntity blockEntity = world.getBlockEntity(chestPos);
        if (blockEntity instanceof ChestBlockEntity chest) {
            ItemStack note = new ItemStack(Items.PAPER);
            note.set(DataComponentTypes.CUSTOM_NAME,
                    Text.literal("§6У тебя есть 30 секунд. Найди укрытие. Не дай ему тебя увидеть.")
                            .styled(style -> style.withItalic(false)));
            chest.setStack(13, note);
            chest.markDirty();
        }
        world.updateNeighbors(chestPos, Blocks.CHEST);
    }

    private static void spawnHollow(ServerWorld world) {
        BlockPos spawn = world.getSpawnPos().add(12, 0, 12);
        HuskEntity hollow = EntityType.HUSK.create(world);
        if (hollow == null) return;
        hollow.refreshPositionAndAngles(spawn, 180.0F, 0.0F);
        hollow.setCustomName(Text.literal("§4The Hollow"));
        hollow.setCustomNameVisible(true);
        hollow.setPersistent();
        hollow.setCanPickUpLoot(false);
        hollow.setHealth(40.0F);
        hollow.setAiDisabled(false);
        world.spawnEntity(hollow);
        for (ServerPlayerEntity player : world.getPlayers()) {
            hollow.setTarget(player);
            break;
        }
        RUNS.get(world).hollow = hollow;
    }

    private static void beginScare(ServerPlayerEntity player) {
        player.sendMessage(Text.literal("§4THE HOLLOW FOUND YOU"), false);
        player.sendMessage(Text.literal("§8Ты больше не можешь убежать..."), false);
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.BLINDNESS, 50, 1, false, false, true));
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOWNESS, 50, 10, false, false, true));
    }

    private static final class WorldRun {
        private boolean started;
        private boolean spawned;
        private int elapsed;
        private HuskEntity hollow;
        private final Map<UUID, Integer> scareTicks = new HashMap<>();
        private final Set<UUID> caught = new HashSet<>();
    }
}
