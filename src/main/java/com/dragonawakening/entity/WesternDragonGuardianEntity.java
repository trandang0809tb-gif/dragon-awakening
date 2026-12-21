package com.dragonawakening.entity;

import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.registry.ModItems;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WesternDragonGuardianEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.western_dragon.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.western_dragon.walk");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("animation.western_dragon.attack");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.dragonawakening.western_dragon_guardian"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.PROGRESS
    );

    public WesternDragonGuardianEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 140;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.FOLLOW_RANGE, 42.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.12, true));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            if (tickCount % 30 == 0 && level() instanceof ServerLevel sl) {
                sl.sendParticles(ModParticles.MAGMA_EMBER.get(), getX(), getY() + 1.8, getZ(), 4, 0.8, 0.6, 0.8, 0.04);
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide && level() instanceof ServerLevel sl) {
            sl.playSound(null, blockPosition(), ModSounds.DRAGON_ROAR.get(), SoundSource.HOSTILE, 1.5f, 0.72f);
            sl.sendParticles(ModParticles.DRAGON_FIRE.get(), getX(), getY() + 1.5, getZ(), 18, 1.8, 1.4, 1.8, 0.14);

            LivingEntity killer = this.getKillCredit();
            boolean shouldDropFruit = false;

            if (killer instanceof ServerPlayer sp) {
                DragonPlayerData data = ModAttachments.get(sp);
                if (!data.hasDefeatedWesternGuardian()) {
                    data.setDefeatedWesternGuardian(true);
                    shouldDropFruit = true;
                    sp.sendSystemMessage(Component.translatable("message.dragonawakening.guardian_first_clear_western")
                            .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                } else if (sl.random.nextDouble() < DragonConfig.COMMON.guardianRepeatDropChance.get()) {
                    shouldDropFruit = true;
                }
            } else if (sl.random.nextDouble() < DragonConfig.COMMON.guardianRepeatDropChance.get()) {
                shouldDropFruit = true;
            }

            if (shouldDropFruit) {
                spawnAtLocation(new ItemStack(ModItems.WESTERN_DRAGON_FRUIT.get()));
            }
            spawnAtLocation(new ItemStack(ModItems.DRAGON_SCALE.get(), 2 + sl.random.nextInt(4)));
            if (sl.random.nextFloat() < 0.35f) {
                spawnAtLocation(new ItemStack(ModItems.WESTERN_CORE.get()));
            }
        }
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state -> {
            if (this.swinging) {
                return state.setAndContinue(ATTACK_ANIM);
            }
            return state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
