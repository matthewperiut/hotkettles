package com.matthewperiut.hotkettles.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/** A cake that heals (or hurts) per slice instead of feeding. */
public class HotCakeBlock extends CakeBlock {
    private final int heal;
    private final boolean extinguish;

    public HotCakeBlock(Settings settings, int heal, boolean extinguish) {
        super(settings);
        this.heal = heal;
        this.extinguish = extinguish;
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        // vanilla would turn a candle + cake into a vanilla candle cake
        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (heal > 0 && player.getHealth() >= player.getMaxHealth() && !(extinguish && player.isOnFire())) {
            return ActionResult.PASS;
        }
        if (world instanceof ServerWorld serverWorld) {
            if (heal > 0) {
                player.heal(heal);
            } else {
                player.damage(serverWorld, world.getDamageSources().magic(), -heal);
            }
            if (extinguish) {
                player.extinguish();
            }
            int bites = state.get(BITES);
            world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.PLAYERS, 0.5F, 1.0F);
            world.emitGameEvent(player, GameEvent.EAT, pos);
            if (bites < MAX_BITES) {
                world.setBlockState(pos, state.with(BITES, bites + 1));
            } else {
                world.removeBlock(pos, false);
            }
        }
        return ActionResult.SUCCESS;
    }
}
