package com.matthewperiut.hotkettles.neoforge;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderState;
import com.matthewperiut.hotkettles.client.render.blockentity.KettleBlockEntityRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = HotKettles.MOD_ID, value = Dist.CLIENT)
public class HotKettlesClientNeoForge {
    // renderers are a registry since 26.4; the id must match the block entity type's
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle"),
                () -> (BlockEntityRendererProvider<KettleBlockEntity, KettleBlockEntityRenderState>) KettleBlockEntityRenderer::new);
    }
}
