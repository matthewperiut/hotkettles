package com.matthewperiut.hotkettles.neoforge;

import com.matthewperiut.hotkettles.HotKettles;
import com.matthewperiut.hotkettles.block.HotKettleBlocks;
import com.matthewperiut.hotkettles.blockentity.KettleBlockEntity;
import com.matthewperiut.hotkettles.components.HotKettleComponents;
import com.matthewperiut.hotkettles.item.HotKettleItems;
import com.matthewperiut.hotkettles.recipe.PouringRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(HotKettles.MOD_ID)
public class HotKettlesNeoForge {
    public static BlockEntityType<KettleBlockEntity> KETTLE_BLOCK_ENTITY_TYPE;

    public HotKettlesNeoForge(IEventBus modEventBus) {
        modEventBus.addListener(HotKettlesNeoForge::register);
    }

    // common code registers straight into the vanilla registries, so call it while each one is open
    private static void register(RegisterEvent event) {
        var registry = event.getRegistryKey();
        if (registry.equals(Registries.BLOCK)) {
            HotKettleBlocks.init();
        } else if (registry.equals(Registries.ITEM)) {
            HotKettleItems.init();
        } else if (registry.equals(Registries.RECIPE_SERIALIZER)) {
            PouringRecipe.init();
        } else if (registry.equals(Registries.DATA_COMPONENT_TYPE)) {
            HotKettleComponents.init();
        } else if (registry.equals(Registries.BLOCK_ENTITY_TYPE)) {
            KETTLE_BLOCK_ENTITY_TYPE = new BlockEntityType<>(KettleBlockEntity::new, HotKettleBlocks.KETTLE);
            event.register(Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle"), () -> KETTLE_BLOCK_ENTITY_TYPE);
        } else if (registry.equals(Registries.CREATIVE_MODE_TAB)) {
            event.register(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(HotKettles.MOD_ID, "kettle_tab"), () -> CreativeModeTab.builder()
                    .title(Component.translatable("tab.hotkettles.kettle"))
                    .icon(() -> new ItemStack(HotKettleItems.KETTLE))
                    .displayItems((parameters, output) -> HotKettleItems.ALL.forEach(output::accept))
                    .build());
        }
    }
}
