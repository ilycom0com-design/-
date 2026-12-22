package dev.hollow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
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
    public static final String MOD_ID = "the_hollow";
    public static final EntityType<SkromnikEntity> SKROMNIK = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of(MOD_ID, "skromnik"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SkromnikEntity::new)
                    .dimensions(net.minecraft.entity.EntityDimensions.fixed(0.8F, 3.0F))
                    .trackRangeBlocks(96).trackedUpdateRate(2).build(RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "skromnik"))));
    private static final int HIDE_TIME_TICKS = 30 * 20;
    private static final Map<ServerWorld, WorldRun> RUNS = new WeakHashMap<>();

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(SKROMNIK, SkromnikEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 60.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.52)
                .add(EntityAttributes.ATTACK_DAMAGE, 12.0)
                .add(EntityAttributes.FOLLOW_RANGE, 96.0));
        ServerTickEvents.END_WORLD_TICK.register(TheHollow::tickWorld);
    }

    private static void tickWorld(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;

        WorldRun run = RUNS.computeIfAbsent(world, ignored -> new WorldRun());

        if (!run.started) {
            if (world.getPlayers().isEmpty()) return;

            ServerPlayerEntity player = world.getPlayers().get(0);
            placeNotebookChest(world, player);
            run.started = true;

            for (ServerPlayerEntity online : world.getPlayers()) {
                online.sendMessage(Text.literal("§6Рядом появился сундук. Внутри лежит записка."), false);
                online.sendMessage(Text.literal("§eУ тебя есть 30 секунд, чтобы спрятаться."), false);
            }
        }

        if (!run.hollowSpawned) {
            run.elapsed++;
            if (run.elapsed == 20 || run.elapsed == 200 || run.elapsed == 400) {
                int secondsLeft = 30 - run.elapsed / 20;
                for (ServerPlayerEntity player : world.getPlayers()) {
                    player.sendMessage(Text.literal("§eОсталось " + secondsLeft + " секунд..."), true);
                }
            }

            if (run.elapsed >= HIDE_TIME_TICKS) {
                spawnSearcher(world, run);
                run.hollowSpawned = run.hollow != null;
                for (ServerPlayerEntity player : world.getPlayers()) {
                    player.sendMessage(Text.literal("§4Время вышло. Кто-то начал тебя искать."), false);
                }
            }
            return;
        }

        if (run.hollow == null || !run.hollow.isAlive()) return;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;

            double distance = run.hollow.squaredDistanceTo(player);
            // The mob starts searching nearby players after the 30-second grace period.
            if (distance < 48.0 * 48.0) {
                run.hollow.setTarget(player);
            }

            if (distance < 2.4 && run.caught.add(player.getUuid())) {
                beginScare(player);
            }
        }
    }

    private static void placeNotebookChest(ServerWorld world, ServerPlayerEntity player) {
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
            if (world.getBlockState(candidate).isAir()
                    && world.getBlockState(candidate.down()).isSolidBlock(world, candidate.down())) {
                chestPos = candidate;
                break;
            }
        }

        if (chestPos == null) chestPos = playerPos.up();
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 3);

        BlockEntity blockEntity = world.getBlockEntity(chestPos);
        if (blockEntity instanceof ChestBlockEntity chest) {
            ItemStack notebook = new ItemStack(Items.BOOK);
            notebook.set(DataComponentTypes.CUSTOM_NAME,
                    Text.literal("§6Блокнот").styled(style -> style.withItalic(false)));
            chest.setStack(13, notebook);
            chest.markDirty();
        }
        world.updateNeighbors(chestPos, Blocks.CHEST);
    }

    private static void spawnSearcher(ServerWorld world, WorldRun run) {
        ServerPlayerEntity target = null;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isSpectator() && !player.isCreative()) {
                target = player;
                break;
            }
        }
        if (target == null) return;

        Direction away = target.getHorizontalFacing().getOpposite();
        BlockPos spawnPos = target.getBlockPos().offset(away, 18);
        // Keep the spawn position on the player's current surface level.
        while (spawnPos.getY() > world.getBottomY()
                && world.getBlockState(spawnPos).isAir()
                && world.getBlockState(spawnPos.down()).isAir()) {
            spawnPos = spawnPos.down();
        }
        while (!world.getBlockState(spawnPos).isAir()
                && spawnPos.getY() < world.getBottomY() + 300) {
            spawnPos = spawnPos.up();
        }

        SkromnikEntity hollow = SKROMNIK.create(world, SpawnReason.EVENT);
        if (hollow == null) return;
        hollow.refreshPositionAndAngles(spawnPos, 180.0F, 0.0F);
        hollow.setCustomName(Text.literal("§4The Hollow"));
        hollow.setCustomNameVisible(true);
        hollow.setPersistent();
        hollow.setCanPickUpLoot(false);
        hollow.setHealth(40.0F);
        world.spawnEntity(hollow);
        hollow.setTarget(target);
        run.hollow = hollow;
    }

    private static void beginScare(ServerPlayerEntity player) {
        player.sendMessage(Text.literal("§4THE HOLLOW FOUND YOU"), false);
        player.sendMessage(Text.literal("§8Тебя нашли."), false);
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.BLINDNESS, 50, 1, false, false, true));
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOWNESS, 50, 10, false, false, true));
    }

    private static final class WorldRun {
        private boolean started;
        private boolean hollowSpawned;
        private int elapsed;
        private SkromnikEntity hollow;
        private final Set<UUID> caught = new HashSet<>();
    }
}
