package dev.hollow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class G17Item extends Item {
    public G17Item(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (user.isSneaking()) {
            if (stack.getDamage() == 0) {
                user.sendMessage(Text.literal("§eМагазин уже полный."), true);
                return ActionResult.SUCCESS;
            }
            if (user.getInventory().count(Items.IRON_NUGGET) < 12) {
                user.sendMessage(Text.literal("§cНужно 12 железных самородков для перезарядки."), true);
                return ActionResult.FAIL;
            }
            if (!world.isClient) {
                int remaining = 12;
                for (int i = 0; i < user.getInventory().size() && remaining > 0; i++) {
                    ItemStack ammo = user.getInventory().getStack(i);
                    if (ammo.isOf(Items.IRON_NUGGET)) {
                        int take = Math.min(remaining, ammo.getCount());
                        ammo.decrement(take);
                        remaining -= take;
                    }
                }
                stack.setDamage(0);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ITEM_CROSSBOW_LOADING_END, SoundCategory.PLAYERS, 0.8F, 1.15F);
                user.sendMessage(Text.literal("§aG-17 перезаряжен: 12/12"), true);
            }
            user.swingHand(hand);
            return ActionResult.SUCCESS;
        }

        if (stack.getDamage() >= 12) {
            user.sendMessage(Text.literal("§cПусто! Присядь и нажми ПКМ для перезарядки."), true);
            return ActionResult.FAIL;
        }

        user.getItemCooldownManager().set(Identifier.of(GlockCraft.MOD_ID, "g17"), 7);
        user.swingHand(hand);

        if (world instanceof ServerWorld serverWorld) {
            Vec3d start = user.getCameraPosVec(1.0F);
            Vec3d direction = user.getRotationVec(1.0F);
            Vec3d end = start.add(direction.multiply(48.0));
            BlockHitResult blockHit = world.raycast(new RaycastContext(start, end,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
            Vec3d limit = blockHit.getType() == BlockHitResult.Type.MISS ? end : blockHit.getPos();
            double nearest = start.squaredDistanceTo(limit);
            Entity target = null;
            Box search = user.getBoundingBox().stretch(direction.multiply(48.0)).expand(1.2);
            for (Entity entity : world.getOtherEntities(user, search, e -> e.isAlive() && e.isAttackable())) {
                var point = entity.getBoundingBox().expand(0.25).raycast(start, limit);
                if (point.isPresent()) {
                    double distance = start.squaredDistanceTo(point.get());
                    if (distance < nearest) {
                        nearest = distance;
                        target = entity;
                    }
                }
            }
            if (target instanceof LivingEntity living) {
                living.damage(serverWorld, world.getDamageSources().playerAttack(user), 7.0F);
            }
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.45F);
            stack.setDamage(stack.getDamage() + 1);
            user.sendMessage(Text.literal("§7G-17 | " + (12 - stack.getDamage()) + "/12"), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("G-17");
    }
}