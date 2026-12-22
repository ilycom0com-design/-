package dev.hollow;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SkromnikEntity extends PathAwareEntity {
    private int screamCooldown = 80;
    private int breakCooldown = 0;

    public SkromnikEntity(EntityType<? extends SkromnikEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 18;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.7, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 1.2));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 32.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (screamCooldown-- <= 0) {
            getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM,
                    SoundCategory.HOSTILE, 2.0F, 0.55F);
            screamCooldown = 20 * (6 + random.nextInt(8));
        }
        if (breakCooldown-- <= 0) {
            breakCooldown = 7;
            BlockPos front = getBlockPos().offset(getMovementDirection());
            for (int y = 0; y < 2; y++) {
                BlockPos pos = front.up(y);
                BlockState state = getWorld().getBlockState(pos);
                if (getWorld() instanceof ServerWorld server && getWorld().getBlockEntity(pos) == null
                        && isBreakable(state)) {
                    server.breakBlock(pos, true, this);
                    break;
                }
            }
        }
    }

    private boolean isBreakable(BlockState s) {
        return s.isOf(Blocks.LEAVES) || s.isOf(Blocks.OAK_LOG) || s.isOf(Blocks.SPRUCE_LOG)
                || s.isOf(Blocks.BIRCH_LOG) || s.isOf(Blocks.DARK_OAK_LOG)
                || s.isOf(Blocks.JUNGLE_LOG) || s.isOf(Blocks.ACACIA_LOG)
                || s.isOf(Blocks.MANGROVE_LOG) || s.isOf(Blocks.CHERRY_LOG)
                || s.isOf(Blocks.DIRT) || s.isOf(Blocks.GRASS_BLOCK)
                || s.isOf(Blocks.COARSE_DIRT) || s.isOf(Blocks.ROOTED_DIRT) || s.isOf(Blocks.MUD);
    }
}