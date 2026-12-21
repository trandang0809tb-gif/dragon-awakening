package com.dragonawakening.item;

import com.dragonawakening.client.renderer.DragonFruitItemRenderer;
import com.dragonawakening.combat.DragonTransformationManager;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.network.ModNetworking;
import com.dragonawakening.registry.ModParticles;
import com.dragonawakening.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/**
 * Distinct Survival-obtainable Dragon Fruit items:
 * - eastern_dragon_fruit -> unlocks & activates Eastern Dragon ONLY
 * - western_dragon_fruit -> unlocks & activates Western Dragon ONLY
 */
public class TypedDragonFruitItem extends Item implements GeoItem {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.dragon_fruit.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final DragonVariant targetVariant;

    public TypedDragonFruitItem(Properties properties, DragonVariant targetVariant) {
        super(properties);
        this.targetVariant = targetVariant;
    }

    public DragonVariant getTargetVariant() {
        return targetVariant;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private DragonFruitItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new DragonFruitItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle_controller", 0, state ->
                state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!level.isClientSide && living instanceof ServerPlayer player) {
            DragonPlayerData data = ModAttachments.get(player);

            // Safely exit active transformation before switching systems
            if (data.getForm() != DragonForm.NORMAL) {
                DragonTransformationManager.detransform(player, true);
            }

            // Switch cleanly to target variant (never holds both active at once)
            data.setHasDragon(true);
            data.setVariant(targetVariant);
            if (targetVariant == DragonVariant.EASTERN) {
                data.setEasternUnlocked(true);
            } else {
                data.setWesternUnlocked(true);
            }

            // Reset cooldowns & active combat states cleanly for the new system
            data.setCdZ(0);
            data.setCdX(0);
            data.setCdC(0);
            data.setCdV(0);
            data.setCdF(0);
            data.setM1Combo(0);
            data.setHoldingPrimary(false);
            data.setHoldingSoar(false);
            data.setRedFury(0.0f);
            data.setOrangeFury(Math.max(40.0f, data.getOrangeFury()));
            data.setEnergy(100.0f);

            level.playSound(null, player.blockPosition(), ModSounds.DRAGON_TRANSFORM.get(),
                    SoundSource.PLAYERS, 1.15f, targetVariant == DragonVariant.EASTERN ? 1.05f : 0.85f);

            if (level instanceof ServerLevel sl) {
                sl.sendParticles(targetVariant == DragonVariant.EASTERN
                                ? ModParticles.ENERGY_RING.get() : ModParticles.DRAGON_FIRE.get(),
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        16, 0.5, 0.6, 0.5, 0.08);
            }

            player.sendSystemMessage(Component.translatable(
                    targetVariant == DragonVariant.EASTERN
                            ? "message.dragonawakening.ate_eastern"
                            : "message.dragonawakening.ate_western"
            ).withStyle(targetVariant == DragonVariant.EASTERN ? ChatFormatting.AQUA : ChatFormatting.GREEN, ChatFormatting.BOLD));

            ModNetworking.syncAll(player);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (targetVariant == DragonVariant.EASTERN) {
            tooltip.add(Component.translatable("tooltip.dragonawakening.eastern_fruit.line1").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.dragonawakening.eastern_fruit.line2").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.dragonawakening.western_fruit.line1").withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.dragonawakening.western_fruit.line2").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.dragonawakening.switch_warning").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
    }
}
