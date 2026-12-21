package com.dragonawakening.client.renderer;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.entity.EasternDragonGuardianEntity;
import com.dragonawakening.entity.WesternDragonGuardianEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DragonGuardianRenderers {

    public static class EasternGuardianRenderer extends GeoEntityRenderer<EasternDragonGuardianEntity> {
        public EasternGuardianRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new GeoModel<>() {
                @Override
                public ResourceLocation getModelResource(EasternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "geo/eastern_dragon.geo.json");
                }
                @Override
                public ResourceLocation getTextureResource(EasternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/entity/eastern_default.png");
                }
                @Override
                public ResourceLocation getAnimationResource(EasternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "animations/eastern_dragon.animation.json");
                }
            });
            this.shadowRadius = 1.6f;
        }
    }

    public static class WesternGuardianRenderer extends GeoEntityRenderer<WesternDragonGuardianEntity> {
        public WesternGuardianRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new GeoModel<>() {
                @Override
                public ResourceLocation getModelResource(WesternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "geo/western_dragon.geo.json");
                }
                @Override
                public ResourceLocation getTextureResource(WesternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/entity/western_default.png");
                }
                @Override
                public ResourceLocation getAnimationResource(WesternDragonGuardianEntity e) {
                    return ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "animations/western_dragon.animation.json");
                }
            });
            this.shadowRadius = 1.9f;
        }
    }
}
