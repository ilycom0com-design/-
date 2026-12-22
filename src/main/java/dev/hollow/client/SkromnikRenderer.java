package dev.hollow.client;

import dev.hollow.SkromnikEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class SkromnikRenderer extends MobEntityRenderer<SkromnikEntity, SkromnikRenderState, SkromnikModel> {
    public SkromnikRenderer(EntityRendererFactory.Context context) {
        super(context, new SkromnikModel(context.getPart(SkromnikClient.MODEL_LAYER)), 0.55F);
    }

    @Override
    public SkromnikRenderState createRenderState() {
        return new SkromnikRenderState();
    }

    @Override
    public void updateRenderState(SkromnikEntity entity, SkromnikRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.animationTime = entity.age + tickDelta;
    }

    @Override
    public Identifier getTexture(SkromnikRenderState state) {
        return Identifier.ofVanilla("textures/entity/enderman/enderman.png");
    }
}