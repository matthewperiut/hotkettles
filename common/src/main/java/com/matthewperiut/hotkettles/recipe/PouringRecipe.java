package com.matthewperiut.hotkettles.recipe;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.item.KettleItem;
import com.matthewperiut.hotkettles.item.MugItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import dev.architectury.registry.registries.RegistrySupplier;

import java.util.ArrayList;
import java.util.List;

import static com.matthewperiut.hotkettles.components.HotKettleComponents.LIQUID_LEVEL_COMPONENT;

/**
 * Crafting with a partly filled kettle: pour cups into it, or brew a water kettle. The liquid level lives on the
 * item, which JSON recipes can't read. Levels follow the placed kettle: first cup 1, then +2, full at 5.
 */
public class PouringRecipe extends SpecialCraftingRecipe {
    public static final RecipeSerializer<PouringRecipe> SERIALIZER = new SpecialRecipeSerializer<>(PouringRecipe::new);

    public PouringRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    public static void init() {
        HotKettles.MANAGER.get().get(RegistryKeys.RECIPE_SERIALIZER).register(Identifier.of(HotKettles.MOD_ID, "pouring"), () -> SERIALIZER);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        return !result(input).isEmpty();
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return result(input);
    }

    private static ItemStack result(CraftingRecipeInput input) {
        ItemStack kettle = ItemStack.EMPTY;
        List<Item> others = new ArrayList<>();
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof KettleItem)) others.add(stack.getItem());
            else if (kettle.isEmpty()) kettle = stack;
            else return ItemStack.EMPTY;
        }
        if (kettle.isEmpty() || others.isEmpty()) return ItemStack.EMPTY;

        int type = ((KettleItem) kettle.getItem()).kettle_type;
        int level = type == 0 ? 0 : kettle.getOrDefault(LIQUID_LEVEL_COMPONENT.get(), 5);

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
        for (RegistrySupplier<Item> entry : HotKettleItems.kettles) {
            Item item = entry.get();
            if (item instanceof KettleItem k && k.kettle_type == type) {
                ItemStack stack = new ItemStack(item);
                stack.set(LIQUID_LEVEL_COMPONENT.get(), level);
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(CraftingRecipeInput input) {
        DefaultedList<ItemStack> remaining = DefaultedList.ofSize(input.getSize(), ItemStack.EMPTY);
        for (int i = 0; i < input.getSize(); i++) {
            if (input.getStackInSlot(i).getItem() instanceof MugItem) remaining.set(i, new ItemStack(HotKettleItems.EMPTY_MUG.get()));
        }
        return remaining;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
