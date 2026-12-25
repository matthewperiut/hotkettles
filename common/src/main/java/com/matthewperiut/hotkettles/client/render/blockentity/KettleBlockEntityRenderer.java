package com.matthewperiut.hotkettles.client.render.blockentity;

import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class KettleBlockEntityRenderer implements BlockEntityRenderer<KettleBlockEntity, KettleBlockEntityRenderState> {
    // Custom texture identifier
    private static final Identifier LIQUIDS_TEXTURE = Identifier.fromNamespaceAndPath("hotkettles", "textures/blockentity/liquids.png");

    private static final float Z_FIGHT_OFFSET = 0.001F;

    public KettleBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public KettleBlockEntityRenderState createRenderState() {
        return new KettleBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(KettleBlockEntity kettleBlockEntity, KettleBlockEntityRenderState renderState, float tickDelta, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(kettleBlockEntity, renderState, tickDelta, cameraPos, crumblingOverlay);

        // Transfer data from block entity to render state
        renderState.liquidHorizontalOffset = kettleBlockEntity.liquidHorizontalOffset;
        renderState.liquidLevel = kettleBlockEntity.liquidLevel;
        renderState.dirX = kettleBlockEntity.dirX;
    }

    @Override
    public void submit(KettleBlockEntityRenderState renderState, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraRenderState) {
        matrices.pushPose();

        // Translate to the block's position
        matrices.translate(0, 1, 0);

        float uv_x_offset = renderState.liquidHorizontalOffset;
        int uv_y_offset = renderState.liquidLevel;

        float TEXTURE_WIDTH = 2;
        float TEXTURE_HEIGHT = 5;

        float u = uv_x_offset;
        int v = uv_y_offset;
        queue.submitCustomGeometry(matrices, RenderTypes.entityCutout(LIQUIDS_TEXTURE), (pose, consumer) ->
                renderLiquidQuads(pose, consumer, renderState, u, v, TEXTURE_WIDTH, TEXTURE_HEIGHT));

        matrices.popPose();
    }

    private void renderLiquidQuads(PoseStack.Pose entry, VertexConsumer vertexConsumer, KettleBlockEntityRenderState renderState,
                                   float uv_x_offset, int uv_y_offset, float texWidth, float texHeight) {
        int light = renderState.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        if (renderState.dirX) {
            // X-direction liquid faces - First face
            drawQuad(vertexConsumer, entry, light, overlay,
                    1 - (3 / 16.f) + Z_FIGHT_OFFSET, -(13 / 16.f), 0.4375F,
                    1 - (3 / 16.f) + Z_FIGHT_OFFSET, -(8 / 16.f), 0.4375F,
                    1 - (3 / 16.f) + Z_FIGHT_OFFSET, -(8 / 16.f), 0.5625F,
                    1 - (3 / 16.f) + Z_FIGHT_OFFSET, -(13 / 16.f), 0.5625F,
                    uv_x_offset / 64.F, (texHeight + uv_y_offset) / 32.F,
                    uv_x_offset / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, (texHeight + uv_y_offset) / 32.F
            );

            // X-direction liquid faces - Second face
            drawQuad(vertexConsumer, entry, light, overlay,
                    (3 / 16.f) - Z_FIGHT_OFFSET, -(13 / 16.f), 0.5625F,
                    (3 / 16.f) - Z_FIGHT_OFFSET, -(8 / 16.f), 0.5625F,
                    (3 / 16.f) - Z_FIGHT_OFFSET, -(8 / 16.f), 0.4375F,
                    (3 / 16.f) - Z_FIGHT_OFFSET, -(13 / 16.f), 0.4375F,
                    uv_x_offset / 64.F, (texHeight + uv_y_offset) / 32.F,
                    uv_x_offset / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, (texHeight + uv_y_offset) / 32.F
            );
        } else {
            // Z-direction liquid faces - First face
            drawQuad(vertexConsumer, entry, light, overlay,
                    0.4375F, -(13 / 16.f), (3 / 16.f) - Z_FIGHT_OFFSET,
                    0.4375F, -(8 / 16.f), (3 / 16.f) - Z_FIGHT_OFFSET,
                    0.5625F, -(8 / 16.f), (3 / 16.f) - Z_FIGHT_OFFSET,
                    0.5625F, -(13 / 16.f), (3 / 16.f) - Z_FIGHT_OFFSET,
                    uv_x_offset / 64.F, (texHeight + uv_y_offset) / 32.F,
                    uv_x_offset / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, (texHeight + uv_y_offset) / 32.F
            );

            // Z-direction liquid faces - Second face
            drawQuad(vertexConsumer, entry, light, overlay,
                    0.5625F, -(13 / 16.f), 1 - (3 / 16.f) + Z_FIGHT_OFFSET,
                    0.5625F, -(8 / 16.f), 1 - (3 / 16.f) + Z_FIGHT_OFFSET,
                    0.4375F, -(8 / 16.f), 1 - (3 / 16.f) + Z_FIGHT_OFFSET,
                    0.4375F, -(13 / 16.f), 1 - (3 / 16.f) + Z_FIGHT_OFFSET,
                    uv_x_offset / 64.F, (texHeight + uv_y_offset) / 32.F,
                    uv_x_offset / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, uv_y_offset / 32.F,
                    (texWidth + uv_x_offset) / 64.F, (texHeight + uv_y_offset) / 32.F
            );
        }
    }

    private void drawQuad(VertexConsumer vertexConsumer, PoseStack.Pose entry,
                          int light, int overlay,
                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float x3, float y3, float z3,
                          float x4, float y4, float z4,
                          float u1, float v1,
                          float u2, float v2,
                          float u3, float v3,
                          float u4, float v4) {

        // Draw the quad vertices using the correct method signatures
        vertexConsumer.addVertex(entry, x1, y1, z1)
                .setColor(255, 255, 255, 255)
                .setUv(u1, v1)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(entry, 0.0f, 0.0f, 1.0f);

        vertexConsumer.addVertex(entry, x2, y2, z2)
                .setColor(255, 255, 255, 255)
                .setUv(u2, v2)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(entry, 0.0f, 0.0f, 1.0f);

        vertexConsumer.addVertex(entry, x3, y3, z3)
                .setColor(255, 255, 255, 255)
                .setUv(u3, v3)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(entry, 0.0f, 0.0f, 1.0f);

        vertexConsumer.addVertex(entry, x4, y4, z4)
                .setColor(255, 255, 255, 255)
                .setUv(u4, v4)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(entry, 0.0f, 0.0f, 1.0f);
    }
}