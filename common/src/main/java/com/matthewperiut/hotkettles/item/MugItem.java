package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.block.KettleBlock;
import com.matthewperiut.hotkettles.block.MugBlock;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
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

import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;

public class MugItem extends BlockItem {
    // not registered: a direct sound event is enough, sounds.json supplies the file
    public static final SoundEvent DRINK_SOUND = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "drink"));

    /** The KettleBlock.KETTLE_TYPE this cup pours, or 0 if it can't be poured. */
    public static int kettleType(Item i) {
        return i == HotKettleItems.POISON ? 1
                : i == HotKettleItems.CUP_OF_WATER || i == HotKettleItems.HOT_WATER ? 2
                : i == HotKettleItems.CUP_OF_MILK || i == HotKettleItems.STEAMED_MILK ? 3
                : i == HotKettleItems.BITTER_WATER || i == HotKettleItems.HOT_COCOA ? 4
                : i == HotKettleItems.APPLE_CIDER || i == HotKettleItems.HOT_CIDER ? 5
                : i == HotKettleItems.CUP_OF_LAVA ? 6
                : i == HotKettleItems.ELIXIR ? 7 : 0;
    }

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
        world.playSound(null, user.getX(), user.getY(), user.getZ(), DRINK_SOUND, SoundSource.PLAYERS, 1.0F, 1.0F);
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
                    int pouring = kettleType(i);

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
