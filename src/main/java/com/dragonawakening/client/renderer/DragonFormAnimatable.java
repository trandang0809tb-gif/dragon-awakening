package com.dragonawakening.client.renderer;

import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonSkin;
import com.dragonawakening.data.DragonVariant;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DragonFormAnimatable implements GeoAnimatable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private DragonVariant variant = DragonVariant.EASTERN;
    private DragonForm form = DragonForm.FULL;
    private DragonSkin skin = DragonSkin.EASTERN_DEFAULT;
    private String currentAnim = "idle";
    private boolean moving = false;
    private boolean flying = false;
    private boolean armamentActive = false;
    private int armamentStage = 1;

    public void update(DragonVariant variant, DragonForm form, DragonSkin skin,
                       String actionAnim, boolean moving, boolean flying,
                       boolean armamentActive, int armamentStage) {
        this.variant = variant;
        this.form = form;
        this.skin = skin;
        this.currentAnim = actionAnim != null ? actionAnim : "idle";
        this.moving = moving;
        this.flying = flying;
        this.armamentActive = armamentActive;
        this.armamentStage = armamentStage;
    }

    public DragonVariant getVariant() { return variant; }
    public DragonForm getForm() { return form; }
    public DragonSkin getSkin() { return skin; }
    public boolean isArmamentActive() { return armamentActive; }
    public int getArmamentStage() { return armamentStage; }

    private String getAnimPrefix() {
        String prefix = (form == DragonForm.HYBRID) ? "hybrid_" : "";
        return "animation." + prefix + (variant == DragonVariant.WESTERN ? "western_dragon." : "eastern_dragon.");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 4, state -> {
            String p = getAnimPrefix();
            if ("transform".equals(currentAnim)) {
                return state.setAndContinue(RawAnimation.begin().thenPlay(p + "transform"));
            }
            if ("detransform".equals(currentAnim)) {
                return state.setAndContinue(RawAnimation.begin().thenPlay(p + "detransform"));
            }
            if ("beam".equals(currentAnim) || "breath".equals(currentAnim) || "charge_z".equals(currentAnim)) {
                return state.setAndContinue(RawAnimation.begin().thenLoop(p + "breath"));
            }
            if (currentAnim.startsWith("attack_") || currentAnim.startsWith("pincer")) {
                return state.setAndContinue(RawAnimation.begin().thenPlay(p + "attack"));
            }
            if ("soar".equals(currentAnim) || flying) {
                return state.setAndContinue(RawAnimation.begin().thenLoop(p + "fly"));
            }
            if (moving) {
                return state.setAndContinue(RawAnimation.begin().thenLoop(p + "walk"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop(p + "idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return (System.currentTimeMillis() % 1000000L) / 50.0;
    }
}
