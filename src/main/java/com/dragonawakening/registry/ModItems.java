package com.dragonawakening.registry;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.item.DragonFruitItem;
import com.dragonawakening.item.DragonLocatorItem;
import com.dragonawakening.item.TypedDragonFruitItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DragonAwakening.MOD_ID);

    public static final DeferredItem<DragonFruitItem> DRAGON_FRUIT = ITEMS.register("dragon_fruit",
            () -> new DragonFruitItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<TypedDragonFruitItem> EASTERN_DRAGON_FRUIT = ITEMS.register("eastern_dragon_fruit",
            () -> new TypedDragonFruitItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), DragonVariant.EASTERN));

    public static final DeferredItem<TypedDragonFruitItem> WESTERN_DRAGON_FRUIT = ITEMS.register("western_dragon_fruit",
            () -> new TypedDragonFruitItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), DragonVariant.WESTERN));

    public static final DeferredItem<DragonLocatorItem> EASTERN_LOCATOR = ITEMS.register("eastern_locator",
            () -> new DragonLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), DragonVariant.EASTERN));

    public static final DeferredItem<DragonLocatorItem> WESTERN_LOCATOR = ITEMS.register("western_locator",
            () -> new DragonLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), DragonVariant.WESTERN));

    public static final DeferredItem<Item> DRAGON_SCALE = ITEMS.register("dragon_scale",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredItem<Item> EASTERN_CORE = ITEMS.register("eastern_core",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<Item> WESTERN_CORE = ITEMS.register("western_core",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
}
