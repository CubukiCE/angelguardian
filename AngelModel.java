package dev.angelguardian.client;

import dev.angelguardian.AngelGuardian;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class AngelModel extends EntityModel<AngelRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AngelGuardian.id("angel"), "main");

    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public AngelModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.leftWing = body.getChild("left_wing");
        this.rightWing = body.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, -3.0F, 0.0F, 5, 4, 1),
                PartPose.offset(2.0F, 0.0F, 3.0F));
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-5.0F, -3.0F, 0.0F, 5, 4, 1),
                PartPose.offset(-2.0F, 0.0F, 3.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(AngelRenderState state) {
        super.setupAnim(state);
        float time = state.ageInTicks;
        body.y += Mth.sin(time * 0.12F) * 1.2F;
        body.zRot = Mth.sin(time * 0.07F) * 0.08F;
        float flap = Mth.sin(time * 0.7F) * 0.6F;
        leftWing.yRot = -0.3F + flap;
        rightWing.yRot = 0.3F - flap;
    }
}
