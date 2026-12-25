package com.matthewperiut.hotkettles.block;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;

public class HotKettleBlocks {

    public static final Block KETTLE = register("kettle", KettleBlock::new, small());
    public static final Block EMPTY_MUG = mug("empty_mug", 0);
    public static final Block APPLE_CIDER = mug("apple_cider", 0);
    public static final Block ELIXIR = mug("elixir", 0);
    public static final Block ANGELIC_ELIXIR = mug("angelic_elixir", 0);
    public static final Block BITTER_WATER = mug("bitter_water", 0);
    public static final Block CUP_OF_MILK = mug("cup_of_milk", 0);
    public static final Block POISON = mug("poison", 0);
    public static final Block TOXIC_SLUDGE = mug("toxic_sludge", 0);
    public static final Block CUP_OF_WATER = mug("cup_of_water", 0);
    public static final Block CUP_OF_LAVA = mug("cup_of_lava", 12);
    public static final Block DANDELION_TEA = mug("dandelion_tea", 0);
    public static final Block ROSE_TEA = mug("rose_tea", 0);
    public static final Block FAIRY_TEA = mug("fairy_tea", 12);
    public static final Block HOT_CHOCOLATE = mug("hot_chocolate", 0);
    public static final Block LATTE = mug("latte", 0);
    public static final Block MOCHA = mug("mocha", 0);
    public static final Block PUMPKIN_SPICE_LATTE = mug("pumpkin_spice_latte", 0);

    public static final Block APPLE_CAKE = cake("apple_cake", 4, false);
    public static final Block CHOCOLATE_CAKE = cake("chocolate_cake", 5, false);
    public static final Block GOLDEN_CAKE = cake("golden_cake", 6, true);
    public static final Block POISON_CAKE = cake("poison_cake", -3, false);

    private static BlockBehaviour.Properties small() {
        return BlockBehaviour.Properties.of().strength(0.5F).explosionResistance(0.5F);
    }

    private static Block mug(String name, int light) {
        BlockBehaviour.Properties mug = small().pushReaction(PushReaction.DESTROY);
        return register(name, MugBlock::new, light > 0 ? mug.lightLevel(state -> light) : mug);
    }

    private static Block cake(String name, int heal, boolean extinguish) {
        return register(name, settings -> new HotCakeBlock(settings, heal, extinguish), BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE));
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        return Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(settings.setId(ResourceKey.create(Registries.BLOCK, id))));
    }

    public static void init() {

    }
}
