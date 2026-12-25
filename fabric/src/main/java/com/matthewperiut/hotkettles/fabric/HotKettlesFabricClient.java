package com.matthewperiut.hotkettles.fabric;

import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class HotKettlesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(HotKettlesFabric.KETTLE_BLOCK_ENTITY_TYPE, KettleBlockEntityRenderer::new);
    }
}
