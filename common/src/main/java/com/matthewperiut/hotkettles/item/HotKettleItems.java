package com.matthewperiut.hotkettles.item;

import com.matthewperiut.hotkettles.block.HotKettleBlocks;
import com.matthewperiut.hotkettles.components.HotKettleFoodComponents;
import com.matthewperiut.hotkettles.components.HotKettlesConsumableComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.block.Block;

import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;

public class HotKettleItems {
    public static final List<Item> ALL = new ArrayList<>();
    public static final List<Item> kettles = new ArrayList<>();

    // registration order is the creative tab order
    public static final Item KETTLE = kettle("kettle", 0);
    public static final Item APPLE_KETTLE = kettle("apple_kettle", 5);
    public static final Item ELIXIR_KETTLE = kettle("elixir_kettle", 7);
    public static final Item BITTER_KETTLE = kettle("bitter_kettle", 4);
    public static final Item MILK_KETTLE = kettle("milk_kettle", 3);
    public static final Item POISON_KETTLE = kettle("poison_kettle", 1);
    public static final Item WATER_KETTLE = kettle("water_kettle", 2);
    public static final Item LAVA_KETTLE = kettle("lava_kettle", 6);

    public static final Item APPLE_CAKE = register("apple_cake", s -> new BlockItem(HotKettleBlocks.APPLE_CAKE, s.stacksTo(1).useBlockDescriptionPrefix()));
    public static final Item CHOCOLATE_CAKE = register("chocolate_cake", s -> new BlockItem(HotKettleBlocks.CHOCOLATE_CAKE, s.stacksTo(1).useBlockDescriptionPrefix()));
    public static final Item GOLDEN_CAKE = register("golden_cake", s -> new BlockItem(HotKettleBlocks.GOLDEN_CAKE, s.stacksTo(1).useBlockDescriptionPrefix()));
    public static final Item POISON_CAKE = register("poison_cake", s -> new BlockItem(HotKettleBlocks.POISON_CAKE, s.stacksTo(1).useBlockDescriptionPrefix()));

    public static final Item CLAY_MUG = register("clay_mug", Item::new);
    public static final Item EMPTY_MUG = register("empty_mug", s -> new EmptyMugItem(HotKettleBlocks.EMPTY_MUG, s.useBlockDescriptionPrefix()));

    public static final Item APPLE_CIDER = drink("apple_cider", HotKettleBlocks.APPLE_CIDER, HotKettlesConsumableComponents.APPLE_CIDER);
    public static final Item HOT_CIDER = hotDrink("hot_cider", HotKettleBlocks.APPLE_CIDER, HotKettlesConsumableComponents.HOT_CIDER, "block.hotkettles.apple_cider_hot");
    public static final Item ELIXIR = drink("elixir", HotKettleBlocks.ELIXIR, HotKettlesConsumableComponents.ELIXIR);
    public static final Item ANGELIC_ELIXIR = drink("angelic_elixir", HotKettleBlocks.ANGELIC_ELIXIR, HotKettlesConsumableComponents.ANGELIC_ELIXIR);
    public static final Item BITTER_WATER = drink("bitter_water", HotKettleBlocks.BITTER_WATER, HotKettlesConsumableComponents.BITTER_WATER);
    public static final Item HOT_COCOA = hotDrink("hot_cocoa", HotKettleBlocks.BITTER_WATER, HotKettlesConsumableComponents.HOT_COCOA, "block.hotkettles.bitter_water_hot");
    public static final Item CUP_OF_MILK = drink("cup_of_milk", HotKettleBlocks.CUP_OF_MILK, HotKettlesConsumableComponents.CUP_OF_MILK);
    public static final Item STEAMED_MILK = hotDrink("steamed_milk", HotKettleBlocks.CUP_OF_MILK, HotKettlesConsumableComponents.STEAMED_MILK, "block.hotkettles.cup_of_milk_hot");
    public static final Item POISON = drink("poison", HotKettleBlocks.POISON, HotKettlesConsumableComponents.POISON);
    public static final Item TOXIC_SLUDGE = drink("toxic_sludge", HotKettleBlocks.TOXIC_SLUDGE, HotKettlesConsumableComponents.TOXIC_SLUDGE);
    public static final Item CUP_OF_WATER = drink("cup_of_water", HotKettleBlocks.CUP_OF_WATER, HotKettlesConsumableComponents.CUP_OF_WATER);
    public static final Item HOT_WATER = hotDrink("hot_water", HotKettleBlocks.CUP_OF_WATER, HotKettlesConsumableComponents.HOT_WATER, "block.hotkettles.cup_of_water_hot");
    public static final Item CUP_OF_LAVA = drink("cup_of_lava", HotKettleBlocks.CUP_OF_LAVA, HotKettlesConsumableComponents.CUP_OF_LAVA);
    public static final Item DANDELION_TEA = drink("dandelion_tea", HotKettleBlocks.DANDELION_TEA, HotKettlesConsumableComponents.DANDELION_TEA);
    public static final Item ROSE_TEA = drink("rose_tea", HotKettleBlocks.ROSE_TEA, HotKettlesConsumableComponents.ROSE_TEA);
    public static final Item FAIRY_TEA = drink("fairy_tea", HotKettleBlocks.FAIRY_TEA, HotKettlesConsumableComponents.FAIRY_TEA);
    public static final Item HOT_CHOCOLATE = drink("hot_chocolate", HotKettleBlocks.HOT_CHOCOLATE, HotKettlesConsumableComponents.HOT_CHOCOLATE);
    public static final Item LATTE = drink("latte", HotKettleBlocks.LATTE, HotKettlesConsumableComponents.LATTE);
    public static final Item MOCHA = drink("mocha", HotKettleBlocks.MOCHA, HotKettlesConsumableComponents.MOCHA);
    public static final Item PUMPKIN_SPICE_LATTE = drink("pumpkin_spice_latte", HotKettleBlocks.PUMPKIN_SPICE_LATTE, HotKettlesConsumableComponents.PUMPKIN_SPICE_LATTE);

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        Item item = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
        ALL.add(item);
        return item;
    }

    private static Item kettle(String name, int type) {
        return register(name, s -> new KettleItem(HotKettleBlocks.KETTLE, s, type));
    }

    private static Item drink(String name, Block block, Consumable consumable) {
        return register(name, s -> new MugItem(block, s.food(HotKettleFoodComponents.ALWAYS_CONSUMABLE, consumable).useBlockDescriptionPrefix()));
    }

    private static Item hotDrink(String name, Block block, Consumable consumable, String translationKey) {
        return register(name, s -> new MugItem(block, s.food(HotKettleFoodComponents.ALWAYS_CONSUMABLE, consumable).overrideDescription(translationKey), true));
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
