package com.matthewperiut.hotkettles.blockentity;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.block.KettleBlock;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class KettleBlockEntity extends BlockEntity {
    public boolean dirX = false;
    public int liquidHorizontalOffset = 0;
    public int liquidLevel = 0;

    public boolean isFull() {
        return liquidLevel == 5;
    }

    public void addLiquid() {
        if (liquidLevel == 0) {
            setLiquidLevel(liquidLevel + 1);
        } else {
            setLiquidLevel(liquidLevel + 2);
        }
        if (liquidLevel > 5) {
            setLiquidLevel(5);
        }
    }

    public boolean hot() {
        Block block = getLevel().getBlockState(worldPosition.below()).getBlock();

        return block == Blocks.LAVA || block == Blocks.LAVA_CAULDRON || block == Blocks.FIRE
                || block == Blocks.SOUL_FIRE || block == Blocks.TORCH || block == Blocks.SOUL_TORCH
                || (block == Blocks.FURNACE && getLevel().getBlockState(worldPosition.below()).getValue(BlockStateProperties.LIT))
                || (block == Blocks.BLAST_FURNACE && getLevel().getBlockState(worldPosition.below()).getValue(BlockStateProperties.LIT))
                || (block == Blocks.CAMPFIRE && getLevel().getBlockState(worldPosition.below()).getValue(BlockStateProperties.LIT))
                || (block == Blocks.SOUL_CAMPFIRE && getLevel().getBlockState(worldPosition.below()).getValue(BlockStateProperties.LIT));
    }

    public ItemStack takeLiquid(Player player) {

        if (liquidLevel > 0) {
            if (liquidLevel - 2 < 0) {
                setLiquidLevel(0);
            } else {
                setLiquidLevel(liquidLevel - 2);
            }
        } else {
            return null;
        }

        // 0: empty
        // 1: poison
        // 2: water
        // 3: milk
        // 4: bitter
        // 5: apple
        // 6: lava
        // 7: elixir
        int type = liquidHorizontalOffset / 2;

        if (liquidLevel <= 0) {
            setLiquidLevel(0);
            setLiquidHorizontalOffset(0);
            level.setBlockAndUpdate(worldPosition, level.getBlockState(worldPosition).setValue(KettleBlock.KETTLE_TYPE, 0));
        }

        switch (type) {
            case 0:
                return null;
            case 1:
                return new ItemStack(HotKettleItems.POISON);
            case 2:
                if (hot()) {
                    return new ItemStack(HotKettleItems.HOT_WATER);
                } else {
                    player.sendOverlayMessage(Component.nullToEmpty("You can make this drink hot by putting lava, torch, or lit furnace underneath kettle"));
                    return new ItemStack(HotKettleItems.CUP_OF_WATER);
                }
            case 3:
                if (hot()) {
                    return new ItemStack(HotKettleItems.STEAMED_MILK);
                } else {
                    player.sendOverlayMessage(Component.nullToEmpty("You can make this drink hot by putting lava, torch, or lit furnace underneath kettle"));
                    return new ItemStack(HotKettleItems.CUP_OF_MILK);
                }
            case 4:
                if (hot()) {
                    return new ItemStack(HotKettleItems.HOT_COCOA);
                } else {
                    player.sendOverlayMessage(Component.nullToEmpty("You can make this drink hot by putting lava, torch, or lit furnace underneath kettle"));
                    return new ItemStack(HotKettleItems.BITTER_WATER);
                }
            case 5:
                if (hot()) {
                    return new ItemStack(HotKettleItems.HOT_CIDER);
                } else {
                    player.sendOverlayMessage(Component.nullToEmpty("You can make this drink hot by putting lava, torch, or lit furnace underneath kettle"));
                    return new ItemStack(HotKettleItems.APPLE_CIDER);
                }
            case 6:
                return new ItemStack(HotKettleItems.CUP_OF_LAVA);
            case 7:
                return new ItemStack(HotKettleItems.ELIXIR);
        }

        return null;
    }

    public KettleBlockEntity(BlockPos pos, BlockState state) {
        super(BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle")), pos, state);
        Direction dir = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        if (dir == Direction.EAST || dir == Direction.WEST) {
            dirX = true;
        }
        liquidHorizontalOffset = (state.getValue(KettleBlock.KETTLE_TYPE) * 2);
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        liquidLevel = view.getIntOr("LiquidLevel", 0);
        liquidHorizontalOffset = view.getIntOr("LiquidHorizontalOffset", 0);
        dirX = view.getBooleanOr("DirX", false);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.putInt("LiquidLevel", liquidLevel);
        view.putInt("LiquidHorizontalOffset", liquidHorizontalOffset);
        view.putBoolean("DirX", dirX);
    }


    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithFullMetadata(registries);
    }

    public void setLiquidLevel(int level) {
        if (this.liquidLevel != level) {
            this.liquidLevel = level;
            setChanged();
            if (this.level != null) {
                this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    public void setLiquidHorizontalOffset(int offset) {
        if (this.liquidHorizontalOffset != offset) {
            this.liquidHorizontalOffset = offset;
            setChanged();
            if (this.level != null) {
                this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
