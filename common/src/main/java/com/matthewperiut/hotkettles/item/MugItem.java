package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.block.KettleBlock;
import com.matthewperiut.hotkettles.block.MugBlock;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MugItem extends BlockItem {

    public MugItem(Block block, Properties settings) {
        super(block, settings);
    }

    boolean hot = false;
    public MugItem(Block block, Properties settings, boolean hot) {
        super(block, settings);
        this.hot = hot;
    }

    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        if (result == InteractionResult.SUCCESS) {
            if (hot) {
                context.getLevel().setBlockAndUpdate(
                        context.getClickedPos(),
                        context.getLevel().getBlockState(context.getClickedPos()).setValue(MugBlock.HOT, true)
                );
            }
        }
        return result;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        drink(stack, world, user);

        if (stack.isEmpty()) {
            return new ItemStack(HotKettleItems.EMPTY_MUG);
        } else {
            if (user instanceof Player && !((Player)user).getAbilities().instabuild) {
                ItemStack itemStack = new ItemStack(HotKettleItems.EMPTY_MUG);
                Player playerEntity = (Player)user;
                if (!playerEntity.getInventory().add(itemStack)) {
                    playerEntity.drop(itemStack, false, net.minecraft.util.Prediction.PREDICTED);
                }
            }

            return stack;
        }
    }

    /** Everything drinking does, whether from the hand or from a placed mug. */
    public void drink(ItemStack stack, Level world, LivingEntity user) {
        super.finishUsingItem(stack, world, user); // consumable: sound, stats, advancements, status effects
        if (!(world instanceof ServerLevel serverWorld)) {
            return;
        }
        if (this == HotKettleItems.CUP_OF_LAVA) {
            user.lavaHurt();
        } else if (this == HotKettleItems.CUP_OF_MILK) {
            user.removeAllEffects();
            user.fallDistance = Math.max(0, user.fallDistance - 1);
        } else if (this == HotKettleItems.STEAMED_MILK) {
            user.removeAllEffects();
            user.heal(1);
            user.fallDistance = Math.max(0, user.fallDistance - 2);
        } else if (this == HotKettleItems.FAIRY_TEA) {
            user.clearFire();
            user.setAirSupply(Math.min(user.getMaxAirSupply(), user.getAirSupply() + 30));
        } else if (this == HotKettleItems.ELIXIR) {
            user.heal(14);
        } else if (this == HotKettleItems.ANGELIC_ELIXIR) {
            user.heal(15);
            user.clearFire();
            user.setAirSupply(user.getMaxAirSupply());
            user.fallDistance = 0;
        } else if (this == HotKettleItems.TOXIC_SLUDGE) {
            user.hurtServer(serverWorld, world.damageSources().magic(), 7);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
            if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof KettleBlockEntity kettle) {
                if (!kettle.isFull()) {
                    Item i = context.getPlayer().getItemInHand(context.getHand()).getItem();
                    // 0: empty
                    // 1: poison
                    // 2: water
                    // 3: milk
                    // 4: bitter
                    // 5: apple
                    // 6: lava

                    if (i.equals(HotKettleItems.HOT_CIDER)) {
                        i = HotKettleItems.APPLE_CIDER;
                    } else if (i.equals(HotKettleItems.STEAMED_MILK)) {
                        i = HotKettleItems.CUP_OF_MILK;
                    } else if (i.equals(HotKettleItems.HOT_COCOA)) {
                        i = HotKettleItems.BITTER_WATER;
                    } else if (i.equals(HotKettleItems.HOT_WATER)) {
                        i = HotKettleItems.CUP_OF_WATER;
                    }

                    int pouring = i == HotKettleItems.POISON ? 1
                            : i == HotKettleItems.CUP_OF_WATER ? 2
                            : i == HotKettleItems.CUP_OF_MILK ? 3
                            : i == HotKettleItems.BITTER_WATER ? 4
                            : i == HotKettleItems.APPLE_CIDER ? 5
                            : i == HotKettleItems.CUP_OF_LAVA ? 6
                            : i == HotKettleItems.ELIXIR ? 7 : 0;

                    boolean success = false;
                    BlockState kettleBlockState = context.getLevel().getBlockState(context.getClickedPos());

                    if (pouring != 0 && kettleBlockState.getValue(KettleBlock.KETTLE_TYPE) == 0) {
                        context.getLevel().setBlockAndUpdate(context.getClickedPos(), kettleBlockState.setValue(KettleBlock.KETTLE_TYPE, pouring));
                        kettle = (KettleBlockEntity) context.getLevel().getBlockEntity(context.getClickedPos());
                        kettle.setLiquidLevel(1);
                        kettle.setLiquidHorizontalOffset(pouring * 2);
                        success = true;
                    } else if (pouring != 0 && kettleBlockState.getValue(KettleBlock.KETTLE_TYPE) == pouring) {
                        kettle.addLiquid();
                        success = true;
                    }

                    if (success) {
                        int count = context.getPlayer().getItemInHand(context.getHand()).getCount();
                        if (count == 1) {
                            context.getPlayer().setItemInHand(context.getHand(), new ItemStack(HotKettleItems.EMPTY_MUG));
                        } else {
                            context.getPlayer().getItemInHand(context.getHand()).setCount(count - 1);
                            context.getPlayer().addItem(new ItemStack(HotKettleItems.EMPTY_MUG));
                        }

                        return InteractionResult.SUCCESS;
                    }
                }
            }

        return super.useOn(context);
    }
}
