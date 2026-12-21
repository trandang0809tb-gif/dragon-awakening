package com.dragonawakening.client.renderer;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.entity.DragonAfterimageEntity;
import com.dragonawakening.entity.DragonBeamProjectile;
import com.dragonawakening.entity.DragonMeteorProjectile;
import com.dragonawakening.entity.DragonSlashEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class ProjectileRenderers {
    private static final ResourceLocation BEAM_TEX = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/particle/dragon_fire.png");
    private static final ResourceLocation PLASMA_TEX = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/particle/dragon_plasma.png");
    private static final ResourceLocation METEOR_TEX = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/particle/magma_ember.png");
    private static final ResourceLocation SORU_TEX = ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "textures/particle/soru_wind.png");

    private static void renderBillboardQuad(PoseStack poseStack, VertexConsumer vc, float size, int r, int g, int b, int a) {
        Matrix4f mat = poseStack.last().pose();
        vc.addVertex(mat, -size, -size, 0).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
        vc.addVertex(mat, size, -size, 0).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
        vc.addVertex(mat, size, size, 0).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
        vc.addVertex(mat, -size, size, 0).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
    }

    public static class BeamRenderer extends EntityRenderer<DragonBeamProjectile> {
        public BeamRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

        @Override
        public void render(DragonBeamProjectile entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
            ps.pushPose();
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            float s = 0.85f * entity.getScale();
            ResourceLocation tex = entity.isPurpleCharged() ? PLASMA_TEX : BEAM_TEX;
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(tex));
            if (entity.isPurpleCharged()) {
                renderBillboardQuad(ps, vc, s, 210, 90, 255, 235);
            } else {
                renderBillboardQuad(ps, vc, s, 255, 165, 45, 240);
            }
            ps.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(DragonBeamProjectile entity) {
            return entity.isPurpleCharged() ? PLASMA_TEX : BEAM_TEX;
        }
    }

    public static class MeteorRenderer extends EntityRenderer<DragonMeteorProjectile> {
        public MeteorRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

        @Override
        public void render(DragonMeteorProjectile entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
            ps.pushPose();
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            float s = 1.15f * entity.getSize();
            ResourceLocation tex = entity.isPlasma() ? PLASMA_TEX : METEOR_TEX;
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(tex));
            renderBillboardQuad(ps, vc, s, 255, entity.isPlasma() ? 100 : 120, entity.isPlasma() ? 255 : 40, 245);
            ps.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(DragonMeteorProjectile entity) {
            return entity.isPlasma() ? PLASMA_TEX : METEOR_TEX;
        }
    }

    public static class SlashRenderer extends EntityRenderer<DragonSlashEntity> {
        public SlashRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

        @Override
        public void render(DragonSlashEntity entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
            ps.pushPose();
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            ps.mulPose(Axis.ZP.rotationDegrees(entity.getTilt()));
            ps.scale(2.2f, 0.45f, 1.0f);
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(PLASMA_TEX));
            renderBillboardQuad(ps, vc, 0.9f, 255, 110, 40, 235);
            ps.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(DragonSlashEntity entity) {
            return PLASMA_TEX;
        }
    }

    public static class AfterimageRenderer extends EntityRenderer<DragonAfterimageEntity> {
        public AfterimageRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

        @Override
        public void render(DragonAfterimageEntity entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
            ps.pushPose();
            ps.translate(0, 0.9, 0);
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            int a = (int) (entity.getAlpha() * 165);
            if (a > 4) {
                VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(SORU_TEX));
                renderBillboardQuad(ps, vc, 0.75f, 190, 235, 255, a);
            }
            ps.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(DragonAfterimageEntity entity) {
            return SORU_TEX;
        }
    }
}
