package com.dragonawakening.item;

import com.dragonawakening.client.renderer.DragonFruitItemRenderer;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.network.OpenSelectionGuiPayload;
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
import net.neoforged.neoforge.network.PacketDistributor;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class DragonFruitItem extends Item implements GeoItem {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.dragon_fruit.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DragonFruitItem(Properties properties) {
        super(properties);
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
            data.setHasDragon(true);
            data.setEasternUnlocked(true);
            data.setWesternUnlocked(true);
            if (data.getOrangeFury() < 40.0f) {
                data.setOrangeFury(40.0f);
            }
            data.setEnergy(100.0f);

            level.playSound(null, player.blockPosition(), ModSounds.DRAGON_TRANSFORM.get(),
                    SoundSource.PLAYERS, 1.0f, 1.0f);

            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ModParticles.DRAGON_FIRE.get(),
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        18, 0.5, 0.6, 0.5, 0.08);
                sl.sendParticles(ModParticles.ENERGY_RING.get(),
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        6, 0.4, 0.3, 0.4, 0.02);
            }

            player.sendSystemMessage(Component.translatable("message.dragonawakening.fruit_consumed")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

            PacketDistributor.sendToPlayer(player, new OpenSelectionGuiPayload());

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.dragonawakening.dragon_fruit.line1")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.dragonawakening.dragon_fruit.line2")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.dragonawakening.dragon_fruit.line3")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
