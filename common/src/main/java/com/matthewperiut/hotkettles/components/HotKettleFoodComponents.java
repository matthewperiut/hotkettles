package com.matthewperiut.hotkettles.components;

import net.minecraft.world.food.FoodProperties;

public class HotKettleFoodComponents {

    public static final FoodProperties ALWAYS_CONSUMABLE = (new FoodProperties.Builder()).nutrition(0).saturationModifier(1.F).alwaysEdible().build();

    public static void init() {

    }
}
