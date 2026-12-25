package com.matthewperiut.hotkettles.components;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;

public class HotKettleComponents {
    public static final DataComponentType<Integer> LIQUID_LEVEL_COMPONENT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "liquid_level"),
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0, 5)).networkSynchronized(ByteBufCodecs.INT).build());

    public static void init() {
    }
}
