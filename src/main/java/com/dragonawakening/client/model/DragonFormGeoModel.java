package com.dragonawakening.client.model;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.client.renderer.DragonFormAnimatable;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonVariant;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DragonFormGeoModel extends GeoModel<DragonFormAnimatable> {

    @Override
    public ResourceLocation getModelResource(DragonFormAnimatable anim) {
        String file;
        if (anim.getForm() == DragonForm.HYBRID) {
            file = (anim.getVariant() == DragonVariant.WESTERN) ? "hybrid_western.geo.json" : "hybrid_eastern.geo.json";
        } else {
            file = (anim.getVariant() == DragonVariant.WESTERN) ? "western_dragon.geo.json" : "eastern_dragon.geo.json";
        }
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "geo/" + file);
    }

    @Override
    public ResourceLocation getTextureResource(DragonFormAnimatable anim) {
        if (anim.getForm() == DragonForm.HYBRID) {
            String tex = (anim.getVariant() == DragonVariant.WESTERN) ? "hybrid_western.png" : "hybrid_eastern.png";
            return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/entity/" + tex);
        }
        return anim.getSkin().getTextureLocation();
    }

    @Override
    public ResourceLocation getAnimationResource(DragonFormAnimatable anim) {
        String file;
        if (anim.getForm() == DragonForm.HYBRID) {
            file = (anim.getVariant() == DragonVariant.WESTERN) ? "hybrid_western.animation.json" : "hybrid_eastern.animation.json";
        } else {
            file = (anim.getVariant() == DragonVariant.WESTERN) ? "western_dragon.animation.json" : "eastern_dragon.animation.json";
        }
        return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "animations/" + file);
    }
}
