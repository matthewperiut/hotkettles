package com.matthewperiut.hotkettles.fabric;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.block.HotKettleBlocks;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.matthewperiut.hotkettles.components.HotKettleComponents;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.recipe.PouringRecipe;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class HotKettlesFabric implements ModInitializer {
    public static BlockEntityType<KettleBlockEntity> KETTLE_BLOCK_ENTITY_TYPE;

    @Override
    public void onInitialize() {
        HotKettleComponents.init();
        HotKettleBlocks.init();
        HotKettleItems.init();
        PouringRecipe.init();
        KETTLE_BLOCK_ENTITY_TYPE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle"),
                FabricBlockEntityTypeBuilder.create(KettleBlockEntity::new, HotKettleBlocks.KETTLE).build());
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle_tab"),
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("tab.hotkettles.kettle"))
                        .icon(() -> new ItemStack(HotKettleItems.KETTLE))
                        .displayItems((parameters, output) -> HotKettleItems.ALL.forEach(output::accept))
                        .build());
    }
}
