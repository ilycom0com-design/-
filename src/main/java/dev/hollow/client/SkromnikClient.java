package dev.hollow.client;

import dev.hollow.TheHollow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class SkromnikClient implements ClientModInitializer {
    public static final EntityModelLayer MODEL_LAYER=new EntityModelLayer(Identifier.of(TheHollow.MOD_ID,"skromnik"),"main");
    @Override public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(MODEL_LAYER,SkromnikModel::getTexturedModelData);
        EntityRendererRegistry.register(TheHollow.SKROMNIK,SkromnikRenderer::new);
    }
}