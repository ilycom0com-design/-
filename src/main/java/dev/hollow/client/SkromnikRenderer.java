package dev.hollow.client;

import dev.hollow.SkromnikEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class SkromnikRenderer extends MobEntityRenderer<SkromnikEntity,SkromnikModel> {
    public SkromnikRenderer(EntityRendererFactory.Context ctx) {
        super(ctx,new SkromnikModel(ctx.getPart(SkromnikClient.MODEL_LAYER)),0.55F);
    }
    @Override public Identifier getTexture(SkromnikEntity e) {
        return Identifier.ofVanilla("textures/entity/enderman/enderman.png");
    }
}