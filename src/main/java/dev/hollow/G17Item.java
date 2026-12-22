package dev.hollow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
public class G17Item extends Item {
 public G17Item(Settings settings){super(settings);}
 @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
  ItemStack stack=user.getStackInHand(hand);
  if(user.isSneaking()){
   if(stack.getDamage()==0){user.sendMessage(Text.literal("§eМагазин уже полный."),true);return TypedActionResult.success(stack,world.isClient());}
   if(user.getInventory().count(Items.IRON_NUGGET)<12){user.sendMessage(Text.literal("§cНужно 12 железных самородков для перезарядки."),true);return TypedActionResult.fail(stack);}
   if(!world.isClient){user.getInventory().remove(new ItemStack(Items.IRON_NUGGET,12));stack.setDamage(0);world.playSound(null,user.getX(),user.getY(),user.getZ(),SoundEvents.ITEM_CROSSBOW_LOADING_END,SoundCategory.PLAYERS,.8F,1.15F);user.sendMessage(Text.literal("§aG-17 перезаряжен: 12/12"),true);}
   user.swingHand(hand);return TypedActionResult.success(stack,world.isClient());
  }
  if(stack.getDamage()>=12){user.sendMessage(Text.literal("§cПусто! Присядь и нажми ПКМ для перезарядки."),true);return TypedActionResult.fail(stack);}
  user.getItemCooldownManager().set(this,7);user.swingHand(hand);
  if(!world.isClient){
   Vec3d start=user.getCameraPosVec(1.0F),dir=user.getRotationVec(1.0F),end=start.add(dir.multiply(48));
   BlockHitResult bh=world.raycast(new RaycastContext(start,end,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,user));
   Vec3d limit=bh.getType()==BlockHitResult.Type.MISS?end:bh.getPos();double nearest=start.squaredDistanceTo(limit);Entity target=null;
   Box search=user.getBoundingBox().stretch(dir.multiply(48)).expand(1.2);
   for(Entity e:world.getOtherEntities(user,search,x->x.isAlive()&&x.isAttackable())){
    var point=e.getBoundingBox().expand(.25).raycast(start,limit);
    if(point.isPresent()){double d=start.squaredDistanceTo(point.get());if(d<nearest){nearest=d;target=e;}}
   }
   if(target instanceof LivingEntity living)living.damage(world.getDamageSources().playerAttack(user),7.0F);
   world.playSound(null,user.getX(),user.getY(),user.getZ(),SoundEvents.ITEM_CROSSBOW_SHOOT,SoundCategory.PLAYERS,1F,1.45F);
   stack.setDamage(stack.getDamage()+1);user.sendMessage(Text.literal("§7G-17 | "+(12-stack.getDamage())+"/12"),true);
  }
  return TypedActionResult.success(stack,world.isClient());
 }
 @Override public Text getName(ItemStack stack){return Text.literal("G-17");}
}