package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.entity.passive.AbstractCowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.util.ActionResult;

public class EmptyMugItem extends BlockItem {
    public EmptyMugItem(Block block, Settings settings) {
        super(block, settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getPlayer() != null && fillFromWater(context.getWorld(), context.getPlayer(), context.getHand())) {
            return ActionResult.SUCCESS;
        }
        BlockEntity e = context.getWorld().getBlockEntity(context.getBlockPos());
        if (e != null) {
            if (e instanceof KettleBlockEntity kettle) {
                ItemStack hand = context.getPlayer().getStackInHand(context.getHand());
                ItemStack item = kettle.takeLiquid(context.getPlayer());
                if (item != null) {
                    hand.setCount(hand.getCount() - 1);
                    if (hand.getCount() == 0) {
                        context.getPlayer().setStackInHand(context.getHand(), item);
                    } else {
                        context.getPlayer().giveItemStack(item);
                    }
                    return ActionResult.CONSUME;
                }
            }
        }
        return super.useOnBlock(context);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        // the new stack has to be handed back, or vanilla puts the used-up mug back over it
        return milkCow(world, user, hand) || fillFromWater(world, user, hand)
                ? ActionResult.SUCCESS.withNewHandStack(user.getStackInHand(hand))
                : super.use(world, user, hand);
    }

    // not useOnEntity: vanilla empties the hand after it once the last mug is used up, eating the milk
    private boolean milkCow(World world, PlayerEntity user, Hand hand) {
        Vec3d eye = user.getEyePos();
        Vec3d reach = eye.add(user.getRotationVec(1.0F).multiply(3));
        if (world.getEntitiesByClass(AbstractCowEntity.class, user.getBoundingBox().expand(4),
                cow -> !cow.isBaby() && cow.getBoundingBox().raycast(eye, reach).isPresent()).isEmpty()) {
            return false;
        }
        user.playSound(SoundEvents.ENTITY_COW_MILK, 1.0F, 1.0F);
        user.setStackInHand(hand, ItemUsage.exchangeStack(user.getStackInHand(hand), user, new ItemStack(HotKettleItems.CUP_OF_MILK.get())));
        return true;
    }

    private boolean fillFromWater(World world, PlayerEntity user, Hand hand) {
        BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).isOf(Fluids.WATER)) {
            return false;
        }
        user.playSound(SoundEvents.ITEM_BOTTLE_FILL, 1.0F, 1.0F);
        user.setStackInHand(hand, ItemUsage.exchangeStack(user.getStackInHand(hand), user, new ItemStack(HotKettleItems.CUP_OF_WATER.get())));
        return true;
    }
}
