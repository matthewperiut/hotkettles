package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import static com.matthewperiut.hotkettles.block.KettleBlock.KETTLE_TYPE;
import static com.matthewperiut.hotkettles.components.HotKettleComponents.LIQUID_LEVEL_COMPONENT;

public class KettleItem extends BlockItem {
    public int kettle_type = 0;

    public KettleItem(Block block, Properties settings, int kettle_type) {
        super(block, settings.stacksTo(1));
        this.kettle_type = kettle_type;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("block." + BuiltInRegistries.ITEM.getKey(this).toString().replace(":", "."));
    }

    // hacky but it'll do
    // seemingly place's item placement context is wrong, giving air for getStack.
    public static int liquidLevel = -1;

    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        Integer liquidLevelValue = context.getItemInHand().get(LIQUID_LEVEL_COMPONENT);
        if (liquidLevelValue != null) {
            liquidLevel = liquidLevelValue;
        } else {
            liquidLevel = -1;
        }
        return super.updatePlacementContext(context);
    }


    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        if (result == InteractionResult.SUCCESS) {

            if (liquidLevel > -1) {
                ((KettleBlockEntity) context.getLevel().getBlockEntity(context.getClickedPos())).setLiquidLevel(liquidLevel);
            } else {
                if (context.getLevel().getBlockState(context.getClickedPos()).getValue(KETTLE_TYPE) == 0) {
                    ((KettleBlockEntity) context.getLevel().getBlockEntity(context.getClickedPos())).setLiquidLevel(0);
                } else {
                    ((KettleBlockEntity) context.getLevel().getBlockEntity(context.getClickedPos())).setLiquidLevel(5);
                }
            }
        }

        return result;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        Integer liquidLevel = stack.get(LIQUID_LEVEL_COMPONENT);
        if (liquidLevel != null) {
            return (int) (liquidLevel * 2.6f);
        }
        return 13;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x00FF00; // your color
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        Integer liquidLevel = stack.get(LIQUID_LEVEL_COMPONENT);
        return kettle_type != 0 && liquidLevel != null && liquidLevel != 5;
    }
}
