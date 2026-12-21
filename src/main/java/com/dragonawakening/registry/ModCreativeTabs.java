package com.dragonawakening.registry;

import com.dragonawakening.DragonAwakening;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DragonAwakening.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DRAGON_TAB =
            CREATIVE_MODE_TABS.register("dragon_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dragonawakening"))
                    .icon(() -> new ItemStack(ModItems.EASTERN_DRAGON_FRUIT.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.EASTERN_DRAGON_FRUIT.get());
                        output.accept(ModItems.WESTERN_DRAGON_FRUIT.get());
                        output.accept(ModItems.DRAGON_FRUIT.get());
                        output.accept(ModItems.EASTERN_LOCATOR.get());
                        output.accept(ModItems.WESTERN_LOCATOR.get());
                        output.accept(ModItems.EASTERN_CORE.get());
                        output.accept(ModItems.WESTERN_CORE.get());
                        output.accept(ModItems.DRAGON_SCALE.get());
                    })
                    .build());
}
