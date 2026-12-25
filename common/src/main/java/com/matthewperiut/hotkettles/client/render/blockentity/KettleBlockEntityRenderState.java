package com.matthewperiut.hotkettles.client.render.blockentity;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

public class KettleBlockEntityRenderState extends BlockEntityRenderState {
    public int liquidHorizontalOffset;
    public int liquidLevel;
    public boolean dirX;

    public KettleBlockEntityRenderState() {
        super();
    }
}