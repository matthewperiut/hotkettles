package com.matthewperiut.hotkettles.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** A cake that heals (or hurts) per slice instead of feeding. */
public class HotCakeBlock extends CakeBlock {
    private final int heal;
    private final boolean extinguish;

    public HotCakeBlock(Properties settings, int heal, boolean extinguish) {
        super(settings);
        this.heal = heal;
        this.extinguish = extinguish;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // vanilla would turn a candle + cake into a vanilla candle cake
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (heal > 0 && player.getHealth() >= player.getMaxHealth() && !(extinguish && player.isOnFire())) {
            return InteractionResult.PASS;
        }
        if (world instanceof ServerLevel serverWorld) {
            if (heal > 0) {
                player.heal(heal);
            } else {
                player.hurtServer(serverWorld, world.damageSources().magic(), -heal);
            }
            if (extinguish) {
                player.clearFire();
            }
            int bites = state.getValue(BITES);
            world.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.5F, 1.0F);
            world.gameEvent(player, GameEvent.EAT, pos);
            if (bites < MAX_BITES) {
                world.setBlockAndUpdate(pos, state.setValue(BITES, bites + 1));
            } else {
                world.removeBlock(pos, false);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
