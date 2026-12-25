package com.matthewperiut.hotkettles.recipe;

import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.item.KettleItem;
import com.matthewperiut.hotkettles.item.MugItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

import static com.matthewperiut.hotkettles.HotKettles.MOD_ID;
import static com.matthewperiut.hotkettles.components.HotKettleComponents.LIQUID_LEVEL_COMPONENT;

/**
 * Crafting with a partly filled kettle: pour cups into it, or brew a water kettle. The liquid level lives on the
 * item, which JSON recipes can't read. Levels follow the placed kettle: first cup 1, then +2, full at 5.
 */
public class PouringRecipe extends CustomRecipe {
    public static final PouringRecipe INSTANCE = new PouringRecipe();
    public static final RecipeSerializer<PouringRecipe> SERIALIZER =
            new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    public static void init() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(MOD_ID, "pouring"), SERIALIZER);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack kettle = ItemStack.EMPTY;
        List<Item> others = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof KettleItem)) others.add(stack.getItem());
            else if (kettle.isEmpty()) kettle = stack;
            else return ItemStack.EMPTY;
        }
        if (kettle.isEmpty() || others.isEmpty()) return ItemStack.EMPTY;

        int type = ((KettleItem) kettle.getItem()).kettle_type;
        int level = type == 0 ? 0 : kettle.getOrDefault(LIQUID_LEVEL_COMPONENT, 5);

        int brewed = others.get(0) == Items.APPLE ? 5 : others.get(0) == Items.GOLDEN_APPLE ? 7 : others.get(0) == Items.COCOA_BEANS ? 4 : 0;
        if (brewed != 0) {
            return type == 2 && level > 0 && others.size() == 1 ? kettle(brewed, level) : ItemStack.EMPTY;
        }

        for (Item cup : others) {
            int liquid = MugItem.kettleType(cup);
            if (liquid == 0 || (type != 0 && type != liquid) || level >= 5) return ItemStack.EMPTY;
            type = liquid;
            level = level == 0 ? 1 : Math.min(5, level + 2);
        }
        return kettle(type, level);
    }

    private static ItemStack kettle(int type, int level) {
        for (Item item : HotKettleItems.kettles) {
            if (item instanceof KettleItem k && k.kettle_type == type) {
                ItemStack stack = new ItemStack(item);
                stack.set(LIQUID_LEVEL_COMPONENT, level);
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).getItem() instanceof MugItem) remaining.set(i, new ItemStack(HotKettleItems.EMPTY_MUG));
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<PouringRecipe> getSerializer() {
        return SERIALIZER;
    }
}
