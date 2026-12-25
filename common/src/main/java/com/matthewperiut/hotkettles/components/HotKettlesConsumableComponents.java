package com.matthewperiut.hotkettles.components;

import static net.minecraft.world.item.component.Consumables.defaultDrink;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class HotKettlesConsumableComponents {

    public static final Consumable POISON              = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 1)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 5 * 20, 1))).build();
    public static final Consumable CUP_OF_LAVA         = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable CUP_OF_WATER        = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable HOT_WATER           = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable DANDELION_TEA       = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.ABSORPTION, 30 * 20, 0)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 30 * 20, 0))).build();
    public static final Consumable ROSE_TEA            = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.ABSORPTION, 30 * 20, 0)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 30 * 20, 0))).build();
    public static final Consumable FAIRY_TEA           = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.LEVITATION, 2 * 20, 0)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 20, 0)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 20 * 20, 0))).build();
    public static final Consumable APPLE_CIDER         = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 10 * 20, 0))).build();
    public static final Consumable HOT_CIDER           = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 10 * 20, 1))).build();
    public static final Consumable CUP_OF_MILK         = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable STEAMED_MILK        = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 20, 1))).build();
    public static final Consumable BITTER_WATER        = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 45 * 20, 0))).build();
    public static final Consumable HOT_COCOA           = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 90 * 20, 0))).build();
    public static final Consumable HOT_CHOCOLATE       = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 120 * 20, 0))).build();
    public static final Consumable LATTE               = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 90 * 20, 1))).build();
    public static final Consumable MOCHA               = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 90 * 20, 1))).build();
    public static final Consumable PUMPKIN_SPICE_LATTE = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK)
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 90 * 20, 1)))
            /* Status Effect: */                                  .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 90 * 20, 0))).build();
            
    public static final Consumable TOXIC_SLUDGE        = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable ELIXIR              = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();
    public static final Consumable ANGELIC_ELIXIR      = defaultDrink().consumeSeconds(2.0F).sound(SoundEvents.GENERIC_DRINK).build();

    public static void init() {

    }
}
