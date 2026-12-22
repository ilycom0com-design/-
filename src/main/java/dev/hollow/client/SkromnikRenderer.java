package dev.hollow.client;

import dev.hollow.SkromnikEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class SkromnikRenderer extends MobEntityRenderer<SkromnikEntity, LivingEntityRenderState, SkromnikModel> {
    public SkromnikRenderer(EntityRendererFactory.Context ctx) {
        super(ctx,new SkromnikModel(ctx.getPart(SkromnikClient.MODEL_LAYER)),0.55F);
    }
    @Override public LivingEntityRenderState createRenderState() {
        return new SkromnikRenderState();
    }
    @Override public void updateRenderState(SkromnikEntity entity, LivingEntityRenderState state, float tickDelta) {
        super.updateRenderState(entity,state,tickDelta);
        ((SkromnikRenderState)state).animationTime=entity.age+tickDelta;
    }
    @Override public Identifier getTexture(SkromnikEntity entity) {
        return Identifier.ofVanilla("textures/entity/enderman/enderman.png");
    }
}