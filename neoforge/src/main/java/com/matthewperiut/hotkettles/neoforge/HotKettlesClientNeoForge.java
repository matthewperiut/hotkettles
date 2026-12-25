package com.matthewperiut.hotkettles.neoforge;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = HotKettles.MOD_ID, value = Dist.CLIENT)
public class HotKettlesClientNeoForge {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HotKettlesNeoForge.KETTLE_BLOCK_ENTITY_TYPE, KettleBlockEntityRenderer::new);
    }
}
