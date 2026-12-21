package com.dragonawakening.client.model;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.item.DragonFruitItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DragonFruitItemModel extends GeoModel<DragonFruitItem> {
    @Override
    public ResourceLocation getModelResource(DragonFruitItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "geo/dragon_fruit.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(DragonFruitItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/item/dragon_fruit.png");
    }

    @Override
    public ResourceLocation getAnimationResource(DragonFruitItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "animations/dragon_fruit.animation.json");
    }
}
