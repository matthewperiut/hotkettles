package com.matthewperiut.hotkettles.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.piston.PistonBehavior;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.function.Function;

import static com.matthewperiut.hotkettles.HotKettles.MANAGER;
import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;

public class HotKettleBlocks {
    public static final Registrar<Block> BLOCKS = MANAGER.get().get(RegistryKeys.BLOCK);

    public static final RegistrySupplier<Block> KETTLE = register("kettle", KettleBlock::new, small());
    public static final RegistrySupplier<Block> EMPTY_MUG = mug("empty_mug", 0);
    public static final RegistrySupplier<Block> APPLE_CIDER = mug("apple_cider", 0);
    public static final RegistrySupplier<Block> ELIXIR = mug("elixir", 0);
    public static final RegistrySupplier<Block> ANGELIC_ELIXIR = mug("angelic_elixir", 0);
    public static final RegistrySupplier<Block> BITTER_WATER = mug("bitter_water", 0);
    public static final RegistrySupplier<Block> CUP_OF_MILK = mug("cup_of_milk", 0);
    public static final RegistrySupplier<Block> POISON = mug("poison", 0);
    public static final RegistrySupplier<Block> TOXIC_SLUDGE = mug("toxic_sludge", 0);
    public static final RegistrySupplier<Block> CUP_OF_WATER = mug("cup_of_water", 0);
    public static final RegistrySupplier<Block> CUP_OF_LAVA = mug("cup_of_lava", 12);
    public static final RegistrySupplier<Block> DANDELION_TEA = mug("dandelion_tea", 0);
    public static final RegistrySupplier<Block> ROSE_TEA = mug("rose_tea", 0);
    public static final RegistrySupplier<Block> FAIRY_TEA = mug("fairy_tea", 12);
    public static final RegistrySupplier<Block> HOT_CHOCOLATE = mug("hot_chocolate", 0);
    public static final RegistrySupplier<Block> LATTE = mug("latte", 0);
    public static final RegistrySupplier<Block> MOCHA = mug("mocha", 0);
    public static final RegistrySupplier<Block> PUMPKIN_SPICE_LATTE = mug("pumpkin_spice_latte", 0);

    public static final RegistrySupplier<Block> APPLE_CAKE = cake("apple_cake", 4, false);
    public static final RegistrySupplier<Block> CHOCOLATE_CAKE = cake("chocolate_cake", 5, false);
    public static final RegistrySupplier<Block> GOLDEN_CAKE = cake("golden_cake", 6, true);
    public static final RegistrySupplier<Block> POISON_CAKE = cake("poison_cake", -3, false);

    private static AbstractBlock.Settings small() {
        return AbstractBlock.Settings.create().strength(0.5F).resistance(0.5F);
    }

    private static RegistrySupplier<Block> mug(String name, int light) {
        AbstractBlock.Settings mug = small().pistonBehavior(PistonBehavior.DESTROY);
        return register(name, MugBlock::new, light > 0 ? mug.luminance(state -> light) : mug);
    }

    private static RegistrySupplier<Block> cake(String name, int heal, boolean extinguish) {
        return register(name, settings -> new HotCakeBlock(settings, heal, extinguish), AbstractBlock.Settings.copy(Blocks.CAKE));
    }

    private static RegistrySupplier<Block> register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        return BLOCKS.register(id, () -> factory.apply(settings.registryKey(RegistryKey.of(RegistryKeys.BLOCK, id))));
    }

    public static void init() {

    }
}
