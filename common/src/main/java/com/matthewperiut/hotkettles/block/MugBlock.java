package com.matthewperiut.hotkettles.block;

import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.item.MugItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MugBlock extends Block {
    public static final Property<Boolean> HOT = BooleanProperty.create("hot");
    public static final Property<Boolean> UPSIDE_DOWN = BooleanProperty.create("upside_down");

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UPSIDE_DOWN);
        builder.add(HOT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean isSneaking = context.getPlayer().isShiftKeyDown();
        boolean hot = context.getItemInHand().getDamageValue() == 1;

        return defaultBlockState().setValue(UPSIDE_DOWN, isSneaking).setValue(HOT, hot);
    }

    public MugBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(HOT, false).setValue(UPSIDE_DOWN, true));
    }

    // like TelsDrinks, a mug needs something under it
    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return canSupportCenter(world, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return direction == Direction.DOWN && !canSurvive(state, world, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, world, ticks, pos, direction, neighbourPos, neighbourState, random);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Several items share one block (cold and hot), so asItem() can't tell them apart. */
    private static Item drinkItem(BlockState state) {
        Block block = state.getBlock();
        boolean hot = state.getValue(HOT);
        if (block == HotKettleBlocks.APPLE_CIDER) return (hot ? HotKettleItems.HOT_CIDER : HotKettleItems.APPLE_CIDER);
        if (block == HotKettleBlocks.BITTER_WATER) return (hot ? HotKettleItems.HOT_COCOA : HotKettleItems.BITTER_WATER);
        if (block == HotKettleBlocks.CUP_OF_MILK) return (hot ? HotKettleItems.STEAMED_MILK : HotKettleItems.CUP_OF_MILK);
        if (block == HotKettleBlocks.CUP_OF_WATER) return (hot ? HotKettleItems.HOT_WATER : HotKettleItems.CUP_OF_WATER);
        return block.asItem();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(drinkItem(state) instanceof MugItem mug)) {
            return InteractionResult.PASS;
        }
        if (!world.isClientSide()) {
            mug.drink(new ItemStack(mug), world, player);
            world.setBlockAndUpdate(pos, HotKettleBlocks.EMPTY_MUG.defaultBlockState().setValue(UPSIDE_DOWN, false));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(drinkItem(state));
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean dropExperience, net.minecraft.world.entity.Entity breaker) {
        world.addFreshEntity(new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(drinkItem(state))));
        super.spawnAfterBreak(state, world, pos, tool, dropExperience, breaker);
    }
}
