package com.matthewperiut.hotkettles.block;

import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.item.KettleItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import static com.matthewperiut.hotkettles.components.HotKettleComponents.LIQUID_LEVEL_COMPONENT;

public class KettleBlock extends BaseEntityBlock {
    public static final IntegerProperty KETTLE_TYPE = IntegerProperty.create("kettle_type", 0, 7);

    // Kettles
    // 0: empty
    // 1: poison
    // 2: water
    // 3: milk
    // 4: bitter
    // 5: apple
    // 6: lava
    // 7: elixir

    public KettleBlock(Properties settings) {
        super(settings.lightLevel((state) -> state.getValue(KETTLE_TYPE) == 6 ? 12 : 0));
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(KETTLE_TYPE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(KettleBlock::new);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
        builder.add(KETTLE_TYPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getHorizontalDirection().getClockWise(Direction.Axis.Y).getClockWise(Direction.Axis.Y);
        try {
            if (context.getItemInHand().getItem() instanceof KettleItem kettleItem) {
                return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction).setValue(KETTLE_TYPE, kettleItem.kettle_type);
            }
        } catch (Exception ignored) {

        }
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction).setValue(KETTLE_TYPE, 0);
    }

    protected static final VoxelShape SHAPE = Block.box(3.0, 1.0, 3.0, 13.0, 9.0, 13.0);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KettleBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // With inheriting from BlockWithEntity this defaults to INVISIBLE, so we need to change that!
        return RenderShape.MODEL;
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        int state_type = state.getValue(KETTLE_TYPE);
        for (Item kettle : HotKettleItems.kettles) {
            if (kettle instanceof KettleItem k) {
                if (k.kettle_type == state_type) {
                    ItemStack stack = new ItemStack(k);
                    stack.set(LIQUID_LEVEL_COMPONENT, ((KettleBlockEntity) world.getBlockEntity(pos)).liquidLevel);
                    world.addFreshEntity(new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack));
                }
            }
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack stack = player.getMainHandItem();

        if (stack.getItem() == Items.CACTUS && canFill(world, pos, state, 1)) {
            return fillKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_EMPTY, 1, true);
        }
        if (stack.getItem() == Items.WATER_BUCKET && canFill(world, pos, state, 2)) {
            return fillKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_EMPTY, 2, false);
        }
        if (stack.getItem() == Items.MILK_BUCKET && canFill(world, pos, state, 3)) {
            return fillKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_EMPTY, 3, false);
        }
        if (stack.getItem() == Items.LAVA_BUCKET && canFill(world, pos, state, 6)) {
            return fillKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_EMPTY, 6, false);
        }
        if (stack.getItem() == Items.BUCKET) {
            if (((KettleBlockEntity)world.getBlockEntity(pos)).liquidLevel == 5) {
                if (world.getBlockState(pos).getValue(KETTLE_TYPE) == 2) {
                    return takeKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_FILL, Items.WATER_BUCKET);
                } else if (world.getBlockState(pos).getValue(KETTLE_TYPE) == 3) {
                    return takeKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_FILL, Items.MILK_BUCKET);
                } else if (world.getBlockState(pos).getValue(KETTLE_TYPE) == 6) {
                    return takeKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_FILL, Items.LAVA_BUCKET);
                }
            }

            return takeKettleLiquid(world, pos, player, stack, state, SoundEvents.BUCKET_FILL, Items.BUCKET);
        }
        if (state.getValue(KETTLE_TYPE) == 2) {
            int brewed = stack.getItem() == Items.COCOA_BEANS ? 4
                    : stack.getItem() == Items.APPLE ? 5
                    : stack.getItem() == Items.GOLDEN_APPLE ? 7 : 0;
            if (brewed != 0) {
                return brewKettle(world, pos, player, state, brewed);
            }
        }

        // info
//        if (hand == Hand.MAIN_HAND) {
            if (!world.isClientSide()) {
                if (stack.isEmpty()) {
                    if (state.getValue(KETTLE_TYPE) == 0) {
                        player.sendSystemMessage(Component.nullToEmpty("Use water bucket, milk bucket, lava bucket, or cactus on kettle to fill."));
                    }
                    else if (state.getValue(KETTLE_TYPE) == 2) {
                        player.sendSystemMessage(Component.nullToEmpty("Use cocoa beans, apple, or golden apple on the water kettle to brew new liquid."));
                    }
                    else {
                        if (world.getBlockEntity(pos) instanceof KettleBlockEntity kettle) {
                            if (!kettle.hot()) {
                                player.sendSystemMessage(Component.nullToEmpty("Put fire, lava, or lit furnace under kettle to heat it up."));
                            } else {
                                player.sendSystemMessage(Component.nullToEmpty("Collect liquid with an empty mug."));
                            }
                        }
                    }
                }
            }
//        }


        return super.useWithoutItem(state, world, pos, player, hit);
    }

    private static boolean canFill(Level world, BlockPos pos, BlockState state, int type) {
        int current = state.getValue(KETTLE_TYPE);
        return current == 0 || (current == type && !((KettleBlockEntity) world.getBlockEntity(pos)).isFull());
    }

    /** Brewing changes what is in the kettle, not how much. */
    static InteractionResult brewKettle(Level world, BlockPos pos, Player player, BlockState state, int nextKettleType) {
        if (!world.isClientSide()) {
            player.getMainHandItem().consume(1, player);
            world.setBlockAndUpdate(pos, state.setValue(KETTLE_TYPE, nextKettleType));
            world.playSound((Player)null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            ((KettleBlockEntity)world.getBlockEntity(pos)).setLiquidHorizontalOffset(nextKettleType*2);
        }
        return InteractionResult.SUCCESS;
    }

    static InteractionResult fillKettleLiquid(Level world, BlockPos pos, Player player, ItemStack stack, BlockState state, SoundEvent soundEvent, int nextKettleType, boolean decrement) {
        if (!world.isClientSide()) {
            if (decrement) {
                player.getMainHandItem().shrink(1);
            } else {
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            }
            world.setBlockAndUpdate(pos, state.setValue(KETTLE_TYPE, nextKettleType));
            world.playSound((Player)null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent((Entity)null, GameEvent.FLUID_PLACE, pos);
            ((KettleBlockEntity)world.getBlockEntity(pos)).setLiquidLevel(5);
            ((KettleBlockEntity)world.getBlockEntity(pos)).setLiquidHorizontalOffset(nextKettleType*2);
        }
        return InteractionResult.SUCCESS;
    }

    static InteractionResult takeKettleLiquid(Level world, BlockPos pos, Player player, ItemStack stack, BlockState state, SoundEvent soundEvent, Item replaced) {
        if (!world.isClientSide()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemUtils.createFilledResult(stack, player, new ItemStack(replaced)));
            world.setBlockAndUpdate(pos, state.setValue(KETTLE_TYPE, 0));
            world.playSound((Player)null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent((Entity)null, GameEvent.FLUID_PICKUP, pos);
            ((KettleBlockEntity)world.getBlockEntity(pos)).setLiquidLevel(0);
            ((KettleBlockEntity)world.getBlockEntity(pos)).setLiquidHorizontalOffset(0);

        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        int state_type = state.getValue(KETTLE_TYPE);
        for (Item kettle : HotKettleItems.kettles) {
            if (kettle instanceof KettleItem k) {
                if (k.kettle_type == state_type) {
                    ItemStack stack = new ItemStack(k);
                    stack.set(LIQUID_LEVEL_COMPONENT, ((KettleBlockEntity) world.getBlockEntity(pos)).liquidLevel);
                    return stack;
                }
            }
        }
        return super.getCloneItemStack(world, pos, state, includeData);
    }
}
