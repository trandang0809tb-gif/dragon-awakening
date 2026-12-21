package com.dragonawakening.client;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.client.gui.DragonHudOverlay;
import com.dragonawakening.client.gui.DragonSkinScreen;
import com.dragonawakening.client.particle.DragonParticles;
import com.dragonawakening.client.renderer.DragonFormAnimatable;
import com.dragonawakening.client.renderer.DragonFormGeoRenderer;
import com.dragonawakening.client.renderer.DragonGuardianRenderers;
import com.dragonawakening.client.renderer.ProjectileRenderers;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonSkin;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.network.SkillActionPayload;
import com.dragonawakening.registry.ModEntities;
import com.dragonawakening.registry.ModParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = DragonAwakening.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEventHandlers {
    private static DragonFormGeoRenderer DRAGON_RENDERER;
    private static final Map<UUID, DragonFormAnimatable> ANIMATABLES = new ConcurrentHashMap<>();

    private static boolean zHeld = false;
    private static int zCharge = 0;
    private static boolean cHeld = false;
    private static int cCharge = 0;
    private static boolean fHeld = false;
    private static boolean m1Held = false;

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(ClientKeybinds.SKILL_Z);
        event.register(ClientKeybinds.SKILL_X);
        event.register(ClientKeybinds.SKILL_C);
        event.register(ClientKeybinds.SKILL_V);
        event.register(ClientKeybinds.SKILL_F);
        event.register(ClientKeybinds.SORU_R);
        event.register(ClientKeybinds.ARMAMENT_J);
        event.register(ClientKeybinds.OBSERVATION_K);
        event.register(ClientKeybinds.OPEN_SKIN_GUI_G);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HEATWAVE_BEAM.get(), ProjectileRenderers.BeamRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_METEOR.get(), ProjectileRenderers.MeteorRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_SLASH.get(), ProjectileRenderers.SlashRenderer::new);
        event.registerEntityRenderer(ModEntities.AFTERIMAGE.get(), ProjectileRenderers.AfterimageRenderer::new);
        event.registerEntityRenderer(ModEntities.EASTERN_GUARDIAN.get(), DragonGuardianRenderers.EasternGuardianRenderer::new);
        event.registerEntityRenderer(ModEntities.WESTERN_GUARDIAN.get(), DragonGuardianRenderers.WesternGuardianRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.DRAGON_FIRE.get(), s -> new DragonParticles.GlowProvider(s, 0.48f, 16, false));
        event.registerSpriteSet(ModParticles.DRAGON_PLASMA.get(), s -> new DragonParticles.GlowProvider(s, 0.55f, 18, false));
        event.registerSpriteSet(ModParticles.ENERGY_RING.get(), s -> new DragonParticles.GlowProvider(s, 0.95f, 20, true));
        event.registerSpriteSet(ModParticles.MAGMA_EMBER.get(), s -> new DragonParticles.GlowProvider(s, 0.35f, 22, false));
        event.registerSpriteSet(ModParticles.SHOCKWAVE.get(), s -> new DragonParticles.GlowProvider(s, 1.35f, 14, true));
        event.registerSpriteSet(ModParticles.SORU_WIND.get(), s -> new DragonParticles.GlowProvider(s, 0.45f, 12, true));
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "dragon_hud"),
                DragonHudOverlay::render);
    }

    @EventBusSubscriber(modid = DragonAwakening.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ForgeBusEvents {

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;

            // Open Skin & Settings GUI (G)
            while (ClientKeybinds.OPEN_SKIN_GUI_G.consumeClick()) {
                mc.setScreen(new DragonSkinScreen());
            }

            // Instant skills
            while (ClientKeybinds.SKILL_X.consumeClick()) {
                PacketDistributor.sendToServer(new SkillActionPayload(2, 0, 0));
            }
            while (ClientKeybinds.SKILL_V.consumeClick()) {
                PacketDistributor.sendToServer(new SkillActionPayload(4, 0, 0));
            }
            while (ClientKeybinds.SORU_R.consumeClick()) {
                PacketDistributor.sendToServer(new SkillActionPayload(6, 0, 0));
            }
            while (ClientKeybinds.ARMAMENT_J.consumeClick()) {
                PacketDistributor.sendToServer(new SkillActionPayload(7, 0, 0));
            }
            while (ClientKeybinds.OBSERVATION_K.consumeClick()) {
                PacketDistributor.sendToServer(new SkillActionPayload(8, 0, 0));
            }

            // Chargeable Z - Heatwave Cannon
            if (ClientKeybinds.SKILL_Z.isDown()) {
                if (!zHeld) {
                    zHeld = true;
                    zCharge = 0;
                    PacketDistributor.sendToServer(new SkillActionPayload(1, 0, 0));
                } else {
                    zCharge++;
                    if (zCharge % 5 == 0) {
                        PacketDistributor.sendToServer(new SkillActionPayload(1, 1, zCharge));
                    }
                }
            } else if (zHeld) {
                zHeld = false;
                PacketDistributor.sendToServer(new SkillActionPayload(1, 2, zCharge));
                zCharge = 0;
            }

            // Chargeable C - Scorching Downfall
            if (ClientKeybinds.SKILL_C.isDown()) {
                if (!cHeld) {
                    cHeld = true;
                    cCharge = 0;
                    PacketDistributor.sendToServer(new SkillActionPayload(3, 0, 0));
                } else {
                    cCharge++;
                }
            } else if (cHeld) {
                cHeld = false;
                PacketDistributor.sendToServer(new SkillActionPayload(3, 2, cCharge));
                cCharge = 0;
            }

            // Holdable F - Draconic Soar
            if (ClientKeybinds.SKILL_F.isDown()) {
                if (!fHeld) {
                    fHeld = true;
                    PacketDistributor.sendToServer(new SkillActionPayload(5, 0, 0));
                } else if (mc.player.tickCount % 4 == 0) {
                    PacketDistributor.sendToServer(new SkillActionPayload(5, 1, 0));
                }
            } else if (fHeld) {
                fHeld = false;
                PacketDistributor.sendToServer(new SkillActionPayload(5, 2, 0));
            }

            // Holdable / Combo M1 (Left click)
            DragonPlayerData self = ClientDragonCache.getSelf();
            if (self.hasDragon() && mc.options.keyAttack.isDown()) {
                if (!m1Held) {
                    m1Held = true;
                    PacketDistributor.sendToServer(new SkillActionPayload(0, 0, 0));
                } else if (self.getForm() == DragonForm.FULL && mc.player.tickCount % 4 == 0) {
                    PacketDistributor.sendToServer(new SkillActionPayload(0, 1, 0));
                }
            } else if (m1Held) {
                m1Held = false;
                if (self.getForm() == DragonForm.FULL) {
                    PacketDistributor.sendToServer(new SkillActionPayload(0, 2, 0));
                }
            }
        }

        @SubscribeEvent
        public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
            Player player = event.getEntity();
            if (!(player instanceof AbstractClientPlayer clientPlayer)) return;

            Minecraft mc = Minecraft.getInstance();
            DragonVariant variant;
            DragonForm form;
            DragonSkin skin;
            String actionAnim;
            boolean armament;
            int armStage;

            if (mc.player != null && player.getUUID().equals(mc.player.getUUID())) {
                DragonPlayerData self = ClientDragonCache.getSelf();
                if (!self.hasDragon() || self.getForm() == DragonForm.NORMAL) return;
                variant = self.getVariant();
                form = self.getForm();
                skin = self.getActiveSkin();
                actionAnim = self.getActiveActionAnim();
                armament = self.isArmamentActive();
                armStage = self.getArmamentStage();
            } else {
                ClientDragonCache.OtherState other = ClientDragonCache.getOther(player.getUUID());
                if (other == null || other.form() == DragonForm.NORMAL) return;
                variant = other.variant();
                form = other.form();
                skin = other.skin();
                actionAnim = other.actionAnim();
                armament = other.armamentActive();
                armStage = other.armamentStage();
            }

            // Replace vanilla player mesh with GeckoLib Dragon / Hybrid 3D model
            event.setCanceled(true);

            if (DRAGON_RENDERER == null) {
                DRAGON_RENDERER = new DragonFormGeoRenderer();
            }

            DragonFormAnimatable anim = ANIMATABLES.computeIfAbsent(player.getUUID(), k -> new DragonFormAnimatable());
            boolean moving = clientPlayer.getDeltaMovement().horizontalDistanceSqr() > 0.002;
            boolean flying = clientPlayer.getAbilities().flying || !clientPlayer.onGround();
            anim.update(variant, form, skin, actionAnim, moving, flying, armament, armStage);

            PoseStack ps = event.getPoseStack();
            ps.pushPose();
            float yRot = clientPlayer.yBodyRotO + (clientPlayer.yBodyRot - clientPlayer.yBodyRotO) * event.getPartialTick();
            ps.mulPose(Axis.YP.rotationDegrees(180.0f - yRot));

            float scale = (form == DragonForm.FULL)
                    ? (variant == DragonVariant.WESTERN ? 1.55f : 1.45f)
                    : 1.18f;
            ps.scale(scale, scale, scale);

            ResourceLocation tex = DRAGON_RENDERER.getTextureLocation(anim);
            RenderType rt = RenderType.entityCutoutNoCull(tex);
            DRAGON_RENDERER.render(ps, anim, event.getMultiBufferSource(), rt,
                    event.getMultiBufferSource().getBuffer(rt), event.getPackedLight());
            ps.popPose();
        }
    }
}
