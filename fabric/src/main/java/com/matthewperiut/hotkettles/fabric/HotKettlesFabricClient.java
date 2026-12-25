package com.matthewperiut.hotkettles.fabric;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderState;
import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class HotKettlesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // renderers are a registry since 26.4; the id must match the block entity type's
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle"),
                (BlockEntityRendererProvider<KettleBlockEntity, KettleBlockEntityRenderState>) KettleBlockEntityRenderer::new);
    }
}
