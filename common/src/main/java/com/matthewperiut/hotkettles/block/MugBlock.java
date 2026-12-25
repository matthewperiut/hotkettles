package com.matthewperiut.hotkettles.block;

import net.minecraft.util.math.random.Random;
import net.minecraft.world.tick.ScheduledTickView;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;
import net.minecraft.block.Blocks;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.item.MugItem;
import net.minecraft.block.*;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MugBlock extends Block {
    public static final Property<Boolean> HOT = BooleanProperty.of("hot");
    public static final Property<Boolean> UPSIDE_DOWN = BooleanProperty.of("upside_down");

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(UPSIDE_DOWN);
        builder.add(HOT);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        boolean isSneaking = context.getPlayer().isSneaking();
        boolean hot = context.getStack().getDamage() == 1;

        return getDefaultState().with(UPSIDE_DOWN, isSneaking).with(HOT, hot);
    }

    // like TelsDrinks, a mug needs something under it
    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView ticks, BlockPos pos, Direction direction,
                                                  BlockPos neighborPos, BlockState neighborState, Random random) {
        return direction == Direction.DOWN && !canPlaceAt(state, world, pos)
                ? Blocks.AIR.getDefaultState()
                : super.getStateForNeighborUpdate(state, world, ticks, pos, direction, neighborPos, neighborState, random);
    }

    public MugBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(HOT, false).with(UPSIDE_DOWN, true));
    }

    @Override
    protected boolean isTransparent(BlockState state) {
        return true;
    }

    protected static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    /** Several items share one block (cold and hot), so asItem() can't tell them apart. */
    private static Item drinkItem(BlockState state) {
        Block block = state.getBlock();
        boolean hot = state.get(HOT);
        if (block == HotKettleBlocks.APPLE_CIDER.get()) return (hot ? HotKettleItems.HOT_CIDER : HotKettleItems.APPLE_CIDER).get();
        if (block == HotKettleBlocks.BITTER_WATER.get()) return (hot ? HotKettleItems.HOT_COCOA : HotKettleItems.BITTER_WATER).get();
        if (block == HotKettleBlocks.CUP_OF_MILK.get()) return (hot ? HotKettleItems.STEAMED_MILK : HotKettleItems.CUP_OF_MILK).get();
        if (block == HotKettleBlocks.CUP_OF_WATER.get()) return (hot ? HotKettleItems.HOT_WATER : HotKettleItems.CUP_OF_WATER).get();
        return block.asItem();
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!(drinkItem(state) instanceof MugItem mug)) {
            return ActionResult.PASS;
        }
        if (!world.isClient()) {
            mug.drink(new ItemStack(mug), world, player);
            world.setBlockState(pos, HotKettleBlocks.EMPTY_MUG.get().getDefaultState().with(UPSIDE_DOWN, false));
        }
        return ActionResult.SUCCESS;
    }

    @Override
    protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(drinkItem(state));
    }

    @Override
    protected void onStacksDropped(BlockState state, ServerWorld world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        world.spawnEntity(new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(drinkItem(state))));
        super.onStacksDropped(state, world, pos, tool, dropExperience);
    }
}
