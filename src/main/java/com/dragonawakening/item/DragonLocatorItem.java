package com.dragonawakening.item;

import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.world.DragonStructureGenerator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Survival guide / locator map item that points players toward the nearest
 * Eastern Dragon Shrine (Overworld Jungle) or Western Dragon Nest (Nether).
 */
public class DragonLocatorItem extends Item {
    private final DragonVariant variant;

    public DragonLocatorItem(Properties properties, DragonVariant variant) {
        super(properties);
        this.variant = variant;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            boolean wantNether = (variant == DragonVariant.WESTERN);
            boolean inNether = sl.dimension().equals(Level.NETHER);

            if (wantNether && !inNether) {
                player.sendSystemMessage(Component.translatable("message.dragonawakening.locator_need_nether")
                        .withStyle(ChatFormatting.RED));
                return InteractionResultHolder.fail(stack);
            }
            if (!wantNether && inNether) {
                player.sendSystemMessage(Component.translatable("message.dragonawakening.locator_need_overworld")
                        .withStyle(ChatFormatting.AQUA));
                return InteractionResultHolder.fail(stack);
            }

            BlockPos found = DragonStructureGenerator.findNearestStructure(sl, player.blockPosition(), variant);
            if (found != null) {
                int dist = (int) Math.sqrt(player.blockPosition().distSqr(found));
                player.sendSystemMessage(Component.translatable(
                        wantNether ? "message.dragonawakening.locator_nest" : "message.dragonawakening.locator_shrine",
                        found.getX(), found.getY(), found.getZ(), dist
                ).withStyle(wantNether ? ChatFormatting.GOLD : ChatFormatting.AQUA));
            } else {
                player.sendSystemMessage(Component.translatable(
                        wantNether ? "message.dragonawakening.locator_hint_nether" : "message.dragonawakening.locator_hint_jungle"
                ).withStyle(ChatFormatting.YELLOW));
            }

            sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.15f);
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (variant == DragonVariant.EASTERN) {
            tooltip.add(Component.translatable("tooltip.dragonawakening.eastern_locator").withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.dragonawakening.western_locator").withStyle(ChatFormatting.RED));
        }
    }
}
