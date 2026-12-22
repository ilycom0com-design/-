package dev.hollow;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
public final class GlockCraft implements ModInitializer {
 public static final String MOD_ID="glockcraft";
 public static final Item G17=Registry.register(Registries.ITEM,Identifier.of(MOD_ID,"g17"),new G17Item(new Item.Settings().maxCount(1).maxDamage(12)));
 @Override public void onInitialize(){ ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries->entries.add(G17)); }
}