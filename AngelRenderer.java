package dev.angelguardian.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.angelguardian.AngelGuardian;
import dev.angelguardian.entity.AngelEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class AngelRenderer extends EntityRenderer<AngelEntity, AngelRenderState> {
    private static final Identifier TEXTURE = AngelGuardian.id("textures/entity/angel.png");
    /** Максимальный свет: ангел выглядит светящимся даже в темноте. */
    private static final int FULL_BRIGHT = 0xF000F0;

    private final AngelModel model;

    public AngelRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new AngelModel(context.bakeLayer(AngelModel.LAYER));
    }

    @Override
    public AngelRenderState createRenderState() {
        return new AngelRenderState();
    }

    @Override
    public void extractRenderState(AngelEntity angel, AngelRenderState state, float partialTick) {
        super.extractRenderState(angel, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, angel.yRotO, angel.getYRot());
    }

    @Override
    public void submit(AngelRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.2F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(model, state, poseStack, model.renderType(TEXTURE),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        poseStack.popPose();
    }
}
