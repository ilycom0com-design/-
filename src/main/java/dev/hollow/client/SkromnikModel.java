package dev.hollow.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

public class SkromnikModel extends EntityModel<SkromnikRenderState> {
    private final ModelPart head, body, leftArm, rightArm, leftLeg, rightLeg;
    public SkromnikModel(ModelPart root) {
        super(root);
        head=root.getChild("head"); body=root.getChild("body");
        leftArm=root.getChild("left_arm"); rightArm=root.getChild("right_arm");
        leftLeg=root.getChild("left_leg"); rightLeg=root.getChild("right_leg");
    }
    public static TexturedModelData getTexturedModelData() {
        ModelData d=new ModelData(); ModelPartData r=d.getRoot();
        r.addChild("head",ModelPartBuilder.create().uv(0,0).cuboid(-4,-9,-3,8,9,6),ModelTransform.pivot(0,1,0));
        r.addChild("body",ModelPartBuilder.create().uv(0,16).cuboid(-4,0,-2.5F,8,17,5),ModelTransform.pivot(0,1,0));
        r.addChild("left_arm",ModelPartBuilder.create().uv(26,16).cuboid(-1.5F,0,-1.5F,3,23,3),ModelTransform.pivot(5.5F,2,0));
        r.addChild("right_arm",ModelPartBuilder.create().uv(26,16).cuboid(-1.5F,0,-1.5F,3,23,3),ModelTransform.pivot(-5.5F,2,0));
        r.addChild("left_leg",ModelPartBuilder.create().uv(40,16).cuboid(-1.5F,0,-1.5F,3,19,3),ModelTransform.pivot(2,18,0));
        r.addChild("right_leg",ModelPartBuilder.create().uv(40,16).cuboid(-1.5F,0,-1.5F,3,19,3),ModelTransform.pivot(-2,18,0));
        return TexturedModelData.of(d,64,64);
    }
    @Override public void setAngles(SkromnikRenderState s) {
        head.yaw=s.yawDegrees*0.017453292F; head.pitch=s.pitch*0.017453292F;
        float swing=MathHelper.sin(s.animationTime*0.65F)*0.8F;
        leftLeg.pitch=swing; rightLeg.pitch=-swing;
        leftArm.pitch=-swing*0.8F-0.2F; rightArm.pitch=swing*0.8F-0.2F;
        body.pitch=0.06F+MathHelper.sin(s.animationTime*0.08F)*0.025F;
        head.roll=MathHelper.sin(s.animationTime*0.12F)*0.04F;
    }
}