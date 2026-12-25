package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.block.HotKettleBlocks;
import com.matthewperiut.hotkettles.components.HotKettleFoodComponents;
import com.matthewperiut.hotkettles.components.HotKettlesConsumableComponents;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.block.Block;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.function.Function;

import static com.matthewperiut.hotkettles.HotKettles.MANAGER;
import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;
import static com.matthewperiut.hotkettles.item.HotKettleItemGroups.*;

public class HotKettleItems {
    public static final Registrar<Item> ITEMS = MANAGER.get().get(Registries.ITEM);

    // registration order is the creative tab order
    public static final RegistrySupplier<Item> KETTLE = kettle("kettle", 0);
    public static final RegistrySupplier<Item> APPLE_KETTLE = kettle("apple_kettle", 5);
    public static final RegistrySupplier<Item> ELIXIR_KETTLE = kettle("elixir_kettle", 7);
    public static final RegistrySupplier<Item> BITTER_KETTLE = kettle("bitter_kettle", 4);
    public static final RegistrySupplier<Item> MILK_KETTLE = kettle("milk_kettle", 3);
    public static final RegistrySupplier<Item> POISON_KETTLE = kettle("poison_kettle", 1);
    public static final RegistrySupplier<Item> WATER_KETTLE = kettle("water_kettle", 2);
    public static final RegistrySupplier<Item> LAVA_KETTLE = kettle("lava_kettle", 6);

    public static final RegistrySupplier<Item> APPLE_CAKE = register("apple_cake", s -> new BlockItem(HotKettleBlocks.APPLE_CAKE.get(), s.maxCount(1).useBlockPrefixedTranslationKey()));
    public static final RegistrySupplier<Item> CHOCOLATE_CAKE = register("chocolate_cake", s -> new BlockItem(HotKettleBlocks.CHOCOLATE_CAKE.get(), s.maxCount(1).useBlockPrefixedTranslationKey()));
    public static final RegistrySupplier<Item> GOLDEN_CAKE = register("golden_cake", s -> new BlockItem(HotKettleBlocks.GOLDEN_CAKE.get(), s.maxCount(1).useBlockPrefixedTranslationKey()));
    public static final RegistrySupplier<Item> POISON_CAKE = register("poison_cake", s -> new BlockItem(HotKettleBlocks.POISON_CAKE.get(), s.maxCount(1).useBlockPrefixedTranslationKey()));

    public static final RegistrySupplier<Item> CLAY_MUG = register("clay_mug", Item::new);
    public static final RegistrySupplier<Item> EMPTY_MUG = register("empty_mug", s -> new EmptyMugItem(HotKettleBlocks.EMPTY_MUG.get(), s.useBlockPrefixedTranslationKey()));

    public static final RegistrySupplier<Item> APPLE_CIDER = drink("apple_cider", HotKettleBlocks.APPLE_CIDER, HotKettlesConsumableComponents.APPLE_CIDER);
    public static final RegistrySupplier<Item> HOT_CIDER = hotDrink("hot_cider", HotKettleBlocks.APPLE_CIDER, HotKettlesConsumableComponents.HOT_CIDER, "block.hotkettles.apple_cider_hot");
    public static final RegistrySupplier<Item> ELIXIR = drink("elixir", HotKettleBlocks.ELIXIR, HotKettlesConsumableComponents.ELIXIR);
    public static final RegistrySupplier<Item> ANGELIC_ELIXIR = drink("angelic_elixir", HotKettleBlocks.ANGELIC_ELIXIR, HotKettlesConsumableComponents.ANGELIC_ELIXIR);
    public static final RegistrySupplier<Item> BITTER_WATER = drink("bitter_water", HotKettleBlocks.BITTER_WATER, HotKettlesConsumableComponents.BITTER_WATER);
    public static final RegistrySupplier<Item> HOT_COCOA = hotDrink("hot_cocoa", HotKettleBlocks.BITTER_WATER, HotKettlesConsumableComponents.HOT_COCOA, "block.hotkettles.bitter_water_hot");
    public static final RegistrySupplier<Item> CUP_OF_MILK = drink("cup_of_milk", HotKettleBlocks.CUP_OF_MILK, HotKettlesConsumableComponents.CUP_OF_MILK);
    public static final RegistrySupplier<Item> STEAMED_MILK = hotDrink("steamed_milk", HotKettleBlocks.CUP_OF_MILK, HotKettlesConsumableComponents.STEAMED_MILK, "block.hotkettles.cup_of_milk_hot");
    public static final RegistrySupplier<Item> POISON = drink("poison", HotKettleBlocks.POISON, HotKettlesConsumableComponents.POISON);
    public static final RegistrySupplier<Item> TOXIC_SLUDGE = drink("toxic_sludge", HotKettleBlocks.TOXIC_SLUDGE, HotKettlesConsumableComponents.TOXIC_SLUDGE);
    public static final RegistrySupplier<Item> CUP_OF_WATER = drink("cup_of_water", HotKettleBlocks.CUP_OF_WATER, HotKettlesConsumableComponents.CUP_OF_WATER);
    public static final RegistrySupplier<Item> HOT_WATER = hotDrink("hot_water", HotKettleBlocks.CUP_OF_WATER, HotKettlesConsumableComponents.HOT_WATER, "block.hotkettles.cup_of_water_hot");
    public static final RegistrySupplier<Item> CUP_OF_LAVA = drink("cup_of_lava", HotKettleBlocks.CUP_OF_LAVA, HotKettlesConsumableComponents.CUP_OF_LAVA);
    public static final RegistrySupplier<Item> DANDELION_TEA = drink("dandelion_tea", HotKettleBlocks.DANDELION_TEA, HotKettlesConsumableComponents.DANDELION_TEA);
    public static final RegistrySupplier<Item> ROSE_TEA = drink("rose_tea", HotKettleBlocks.ROSE_TEA, HotKettlesConsumableComponents.ROSE_TEA);
    public static final RegistrySupplier<Item> FAIRY_TEA = drink("fairy_tea", HotKettleBlocks.FAIRY_TEA, HotKettlesConsumableComponents.FAIRY_TEA);
    public static final RegistrySupplier<Item> HOT_CHOCOLATE = drink("hot_chocolate", HotKettleBlocks.HOT_CHOCOLATE, HotKettlesConsumableComponents.HOT_CHOCOLATE);
    public static final RegistrySupplier<Item> LATTE = drink("latte", HotKettleBlocks.LATTE, HotKettlesConsumableComponents.LATTE);
    public static final RegistrySupplier<Item> MOCHA = drink("mocha", HotKettleBlocks.MOCHA, HotKettlesConsumableComponents.MOCHA);
    public static final RegistrySupplier<Item> PUMPKIN_SPICE_LATTE = drink("pumpkin_spice_latte", HotKettleBlocks.PUMPKIN_SPICE_LATTE, HotKettlesConsumableComponents.PUMPKIN_SPICE_LATTE);

    public static ArrayList<RegistrySupplier<Item>> kettles = new ArrayList<>();

    private static RegistrySupplier<Item> register(String name, Function<Item.Settings, Item> factory) {
        Identifier id = Identifier.of(MOD_ID, name);
        return ITEMS.register(id, () -> factory.apply(new Item.Settings().arch$tab(KETTLE_TAB).registryKey(RegistryKey.of(RegistryKeys.ITEM, id))));
    }

    private static RegistrySupplier<Item> kettle(String name, int type) {
        return register(name, s -> new KettleItem(HotKettleBlocks.KETTLE.get(), s, type));
    }

    private static RegistrySupplier<Item> drink(String name, RegistrySupplier<Block> block, ConsumableComponent consumable) {
        return register(name, s -> new MugItem(block.get(), s.food(HotKettleFoodComponents.ALWAYS_CONSUMABLE, consumable).useBlockPrefixedTranslationKey()));
    }

    private static RegistrySupplier<Item> hotDrink(String name, RegistrySupplier<Block> block, ConsumableComponent consumable, String translationKey) {
        return register(name, s -> new MugItem(block.get(), s.food(HotKettleFoodComponents.ALWAYS_CONSUMABLE, consumable).translationKey(translationKey), true));
    }

    public static void init() {
        kettles.add(KETTLE);
        kettles.add(APPLE_KETTLE);
        kettles.add(ELIXIR_KETTLE);
        kettles.add(BITTER_KETTLE);
        kettles.add(MILK_KETTLE);
        kettles.add(POISON_KETTLE);
        kettles.add(WATER_KETTLE);
        kettles.add(LAVA_KETTLE);
    }
}
