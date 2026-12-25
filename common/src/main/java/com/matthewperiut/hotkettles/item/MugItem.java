package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.block.KettleBlock;
import com.matthewperiut.hotkettles.block.MugBlock;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

public class MugItem extends BlockItem {

    public MugItem(Block block, Settings settings) {
        super(block, settings);
    }

    boolean hot = false;
    public MugItem(Block block, Settings settings, boolean hot) {
        super(block, settings);
        this.hot = hot;
    }

    public ActionResult place(ItemPlacementContext context) {
        ActionResult result = super.place(context);
        if (result.isAccepted()) {
            if (hot) {
                context.getWorld().setBlockState(
                        context.getBlockPos(),
                        context.getWorld().getBlockState(context.getBlockPos()).with(MugBlock.HOT, true)
                );
            }
        }
        return result;
    }

    // drinks are foods here, which would make vanilla chew them
    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public SoundEvent getDrinkSound() {
        return SoundEvents.ENTITY_GENERIC_DRINK;
    }

    @Override
    public SoundEvent getEatSound() {
        return SoundEvents.ENTITY_GENERIC_DRINK;
    }

    @Override
    public String getTranslationKey() {
        return hot ? super.getTranslationKey() + "_hot" : super.getTranslationKey();
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return getTranslationKey();
    }

    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        drink(stack, world, user);

        if (stack.isEmpty()) {
            return new ItemStack(HotKettleItems.EMPTY_MUG.get());
        } else {
            if (user instanceof PlayerEntity && !((PlayerEntity)user).getAbilities().creativeMode) {
                ItemStack itemStack = new ItemStack(HotKettleItems.EMPTY_MUG.get());
                PlayerEntity playerEntity = (PlayerEntity)user;
                if (!playerEntity.getInventory().insertStack(itemStack)) {
                    playerEntity.dropItem(itemStack, false);
                }
            }

            return stack;
        }
    }

    /** Everything drinking does, whether from the hand or from a placed mug. */
    public void drink(ItemStack stack, World world, LivingEntity user) {
        super.finishUsing(stack, world, user); // consumable: sound, stats, advancements, status effects
        if (world.isClient) {
            return;
        }
        if (this == HotKettleItems.CUP_OF_LAVA.get()) {
            user.setOnFireFromLava();
        } else if (this == HotKettleItems.CUP_OF_MILK.get()) {
            user.clearStatusEffects();
            user.fallDistance = Math.max(0, user.fallDistance - 1);
        } else if (this == HotKettleItems.STEAMED_MILK.get()) {
            user.clearStatusEffects();
            user.heal(1);
            user.fallDistance = Math.max(0, user.fallDistance - 2);
        } else if (this == HotKettleItems.FAIRY_TEA.get()) {
            user.extinguish();
            user.setAir(Math.min(user.getMaxAir(), user.getAir() + 30));
        } else if (this == HotKettleItems.ELIXIR.get()) {
            user.heal(14);
        } else if (this == HotKettleItems.ANGELIC_ELIXIR.get()) {
            user.heal(15);
            user.extinguish();
            user.setAir(user.getMaxAir());
            user.fallDistance = 0;
        } else if (this == HotKettleItems.TOXIC_SLUDGE.get()) {
            user.damage(world.getDamageSources().magic(), 7);
        }
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
            if (context.getWorld().getBlockEntity(context.getBlockPos()) instanceof KettleBlockEntity kettle) {
                if (!kettle.isFull()) {
                    Item i = context.getPlayer().getStackInHand(context.getHand()).getItem();
                    // 0: empty
                    // 1: poison
                    // 2: water
                    // 3: milk
                    // 4: bitter
                    // 5: apple
                    // 6: lava

                    if (i.equals(HotKettleItems.HOT_CIDER.get())) {
                        i = HotKettleItems.APPLE_CIDER.get();
                    } else if (i.equals(HotKettleItems.STEAMED_MILK.get())) {
                        i = HotKettleItems.CUP_OF_MILK.get();
                    } else if (i.equals(HotKettleItems.HOT_COCOA.get())) {
                        i = HotKettleItems.BITTER_WATER.get();
                    } else if (i.equals(HotKettleItems.HOT_WATER.get())) {
                        i = HotKettleItems.CUP_OF_WATER.get();
                    }

                    int pouring = i == HotKettleItems.POISON.get() ? 1
                            : i == HotKettleItems.CUP_OF_WATER.get() ? 2
                            : i == HotKettleItems.CUP_OF_MILK.get() ? 3
                            : i == HotKettleItems.BITTER_WATER.get() ? 4
                            : i == HotKettleItems.APPLE_CIDER.get() ? 5
                            : i == HotKettleItems.CUP_OF_LAVA.get() ? 6
                            : i == HotKettleItems.ELIXIR.get() ? 7 : 0;

                    boolean success = false;
                    BlockState kettleBlockState = context.getWorld().getBlockState(context.getBlockPos());

                    if (pouring != 0 && kettleBlockState.get(KettleBlock.KETTLE_TYPE) == 0) {
                        context.getWorld().setBlockState(context.getBlockPos(), kettleBlockState.with(KettleBlock.KETTLE_TYPE, pouring));
                        kettle = (KettleBlockEntity) context.getWorld().getBlockEntity(context.getBlockPos());
                        kettle.setLiquidLevel(1);
                        kettle.setLiquidHorizontalOffset(pouring * 2);
                        success = true;
                    } else if (pouring != 0 && kettleBlockState.get(KettleBlock.KETTLE_TYPE) == pouring) {
                        kettle.addLiquid();
                        success = true;
                    }

                    if (success) {
                        int count = context.getPlayer().getStackInHand(context.getHand()).getCount();
                        if (count == 1) {
                            context.getPlayer().setStackInHand(context.getHand(), new ItemStack(HotKettleItems.EMPTY_MUG.get()));
                        } else {
                            context.getPlayer().getStackInHand(context.getHand()).setCount(count - 1);
                            context.getPlayer().giveItemStack(new ItemStack(HotKettleItems.EMPTY_MUG.get()));
                        }

                        return ActionResult.SUCCESS;
                    }
                }
            }

        return super.useOnBlock(context);
    }
}
