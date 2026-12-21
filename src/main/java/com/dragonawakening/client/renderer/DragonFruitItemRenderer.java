package com.dragonawakening.client.renderer;

import com.dragonawakening.client.model.DragonFruitItemModel;
import com.dragonawakening.item.DragonFruitItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class DragonFruitItemRenderer extends GeoItemRenderer<DragonFruitItem> {
    public DragonFruitItemRenderer() {
        super(new DragonFruitItemModel());
    }
}
