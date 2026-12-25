package com.matthewperiut.hotkettles.client.render.blockentity;

import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;

public class KettleBlockEntityRenderState extends BlockEntityRenderState {
    public int liquidHorizontalOffset;
    public int liquidLevel;
    public boolean dirX;

    public KettleBlockEntityRenderState() {
        super();
    }
}