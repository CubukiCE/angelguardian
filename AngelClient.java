package dev.angelguardian.client;

import dev.angelguardian.AngelGuardian;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AngelGuardian.MODID, value = Dist.CLIENT)
public final class AngelClient {
    private AngelClient() {
    }

    @SubscribeEvent
    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.add(AngelModel.LAYER, AngelModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AngelGuardian.ANGEL.get(), AngelRenderer::new);
    }
}
