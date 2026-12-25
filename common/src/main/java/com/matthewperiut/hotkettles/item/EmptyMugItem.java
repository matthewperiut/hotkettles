package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

public class EmptyMugItem extends BlockItem {
    public EmptyMugItem(Block block, Properties settings) {
        super(block, settings);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && fillFromWater(context.getLevel(), context.getPlayer(), context.getHand())) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity e = context.getLevel().getBlockEntity(context.getClickedPos());
        if (e != null) {
            if (e instanceof KettleBlockEntity kettle) {
                ItemStack hand = context.getPlayer().getItemInHand(context.getHand());
                ItemStack item = kettle.takeLiquid(context.getPlayer());
                if (item != null) {
                    hand.setCount(hand.getCount() - 1);
                    if (hand.getCount() == 0) {
                        context.getPlayer().setItemInHand(context.getHand(), item);
                    } else {
                        context.getPlayer().addItem(item);
                    }
                    return InteractionResult.CONSUME;
                }
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        // the new stack has to be handed back, or vanilla puts the used-up mug back over it
        return milkCow(world, user, hand) || fillFromWater(world, user, hand)
                ? InteractionResult.SUCCESS.heldItemTransformedTo(user.getItemInHand(hand))
                : super.use(world, user, hand);
    }

    // not interactLivingEntity: vanilla empties the hand after it once the last mug is used up, eating the milk
    private boolean milkCow(Level world, Player user, InteractionHand hand) {
        Vec3 eye = user.getEyePosition();
        Vec3 reach = eye.add(user.getViewVector(1.0F).scale(3));
        if (world.getEntitiesOfClass(AbstractCow.class, user.getBoundingBox().inflate(4),
                cow -> !cow.isBaby() && cow.getBoundingBox().clip(eye, reach).isPresent()).isEmpty()) {
            return false;
        }
        user.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
        user.setItemInHand(hand, ItemUtils.createFilledResult(user.getItemInHand(hand), user, new ItemStack(HotKettleItems.CUP_OF_MILK)));
        return true;
    }

    private boolean fillFromWater(Level world, Player user, InteractionHand hand) {
        BlockHitResult hit = getPlayerPOVHitResult(world, user, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).is(Fluids.WATER)) {
            return false;
        }
        user.playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.0F);
        user.setItemInHand(hand, ItemUtils.createFilledResult(user.getItemInHand(hand), user, new ItemStack(HotKettleItems.CUP_OF_WATER)));
        return true;
    }
}
