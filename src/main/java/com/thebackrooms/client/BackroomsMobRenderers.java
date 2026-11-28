/*
 * The Backrooms - a Minecraft mod about the endless yellow rooms.
 * Copyright (C) 2026 The Backrooms contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.thebackrooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.thebackrooms.TheBackrooms;
import com.thebackrooms.common.entity.Beast;
import com.thebackrooms.common.entity.Crawler;
import com.thebackrooms.common.entity.Deathmoth;
import com.thebackrooms.common.entity.Faceling;
import com.thebackrooms.common.entity.Hound;
import com.thebackrooms.common.entity.ModEntities;
import com.thebackrooms.common.entity.Smiler;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * All mob models and renderers: three custom simple models (smiler, hound, deathmoth)
 * plus vanilla player/spider meshes for the humanoid and crawler mobs.
 */
public final class BackroomsMobRenderers {
    public static final ModelLayerLocation SMILER = layer("smiler");
    public static final ModelLayerLocation HOUND = layer("hound");
    public static final ModelLayerLocation DEATHMOTH = layer("deathmoth");

    private BackroomsMobRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(TheBackrooms.MOD_ID, name), "main");
    }

    public static void registerLayers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SMILER, SmilerModel::createBodyLayer);
        event.registerLayerDefinition(HOUND, HoundModel::createBodyLayer);
        event.registerLayerDefinition(DEATHMOTH, DeathmothModel::createBodyLayer);
    }

    public static void registerRenderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SMILER.get(), SmilerRenderer::new);
        event.registerEntityRenderer(ModEntities.HOUND.get(), HoundRenderer::new);
        event.registerEntityRenderer(ModEntities.DEATHMOTH.get(), DeathmothRenderer::new);
        event.registerEntityRenderer(ModEntities.FACELING.get(), FacelingRenderer::new);
        event.registerEntityRenderer(ModEntities.CRAWLER.get(), CrawlerRenderer::new);
        event.registerEntityRenderer(ModEntities.BEAST.get(), BeastRenderer::new);
        event.registerEntityRenderer(ModEntities.HOWLER.get(), HowlerRenderer::new);
        event.registerEntityRenderer(ModEntities.MEG_OPERATIVE.get(), MegRenderer::new);
        event.registerEntityRenderer(ModEntities.BNTG_TRADER.get(), BntgRenderer::new);
        event.registerEntityRenderer(ModEntities.SKIN_STEALER.get(), SkinStealerRenderer::new);
    }

    private static ResourceLocation tex(String path) {
        return new ResourceLocation(TheBackrooms.MOD_ID, "textures/entity/" + path);
    }

    // ------------------------------------------------------------------ smiler
    public static final class SmilerModel extends EntityModel<Smiler> {
        private final ModelPart face;

        public SmilerModel(ModelPart root) {
            this.face = root.getChild("face");
        }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("face", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-8.0F, -8.0F, -0.5F, 16.0F, 16.0F, 1.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
            return LayerDefinition.create(mesh, 16, 16);
        }

        @Override
        public void setupAnim(Smiler entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            this.face.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            this.face.xRot = headPitch * Mth.DEG_TO_RAD;
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            face.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    private static final class SmilerRenderer extends MobRenderer<Smiler, SmilerModel> {
        SmilerRenderer(EntityRendererProvider.Context context) {
            super(context, new SmilerModel(context.bakeLayer(SMILER)), 0.35F);
        }

        @Override
        public ResourceLocation getTextureLocation(Smiler entity) {
            return tex("smiler.png");
        }
    }

    // ------------------------------------------------------------------ hound
    public static final class HoundModel extends EntityModel<Hound> {
        private final ModelPart head;
        private final ModelPart body;
        private final ModelPart rightHindLeg;
        private final ModelPart leftHindLeg;
        private final ModelPart rightFrontLeg;
        private final ModelPart leftFrontLeg;
        private final ModelPart tail;

        public HoundModel(ModelPart root) {
            this.head = root.getChild("head");
            this.body = root.getChild("body");
            this.rightHindLeg = root.getChild("right_hind_leg");
            this.leftHindLeg = root.getChild("left_hind_leg");
            this.rightFrontLeg = root.getChild("right_front_leg");
            this.leftFrontLeg = root.getChild("left_front_leg");
            this.tail = root.getChild("tail");
        }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 14.0F, 0.0F));
            root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 24).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 12.0F, -8.0F));
            root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                    .texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(-3.5F, 16.0F, 5.0F));
            root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                    .texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(3.5F, 16.0F, 5.0F));
            root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                    .texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(-3.5F, 16.0F, -5.0F));
            root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                    .texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offset(3.5F, 16.0F, -5.0F));
            root.addOrReplaceChild("tail", CubeListBuilder.create()
                    .texOffs(28, 24).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 12.0F, 8.0F));
            return LayerDefinition.create(mesh, 64, 32);
        }

        @Override
        public void setupAnim(Hound entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            this.head.xRot = headPitch * Mth.DEG_TO_RAD;
            this.rightHindLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.leftHindLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            this.rightFrontLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
            this.leftFrontLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.tail.xRot = Mth.cos(ageInTicks * 0.2F) * 0.3F;
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            rightHindLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            leftHindLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            rightFrontLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            leftFrontLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    private static final class HoundRenderer extends MobRenderer<Hound, HoundModel> {
        HoundRenderer(EntityRendererProvider.Context context) {
            super(context, new HoundModel(context.bakeLayer(HOUND)), 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(Hound entity) {
            return tex("hound.png");
        }
    }

    // ------------------------------------------------------------------ deathmoth
    public static final class DeathmothModel extends EntityModel<Deathmoth> {
        private final ModelPart body;
        private final ModelPart leftWing;
        private final ModelPart rightWing;

        public DeathmothModel(ModelPart root) {
            this.body = root.getChild("body");
            this.leftWing = root.getChild("left_wing");
            this.rightWing = root.getChild("right_wing");
        }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 18.0F, 0.0F));
            root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                    .texOffs(0, 16).addBox(0.0F, 0.0F, -4.0F, 10.0F, 1.0F, 9.0F), PartPose.offset(2.0F, 17.0F, 0.0F));
            root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                    .texOffs(0, 16).addBox(-10.0F, 0.0F, -4.0F, 10.0F, 1.0F, 9.0F), PartPose.offset(-2.0F, 17.0F, 0.0F));
            return LayerDefinition.create(mesh, 32, 32);
        }

        @Override
        public void setupAnim(Deathmoth entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            float flap = Mth.cos(ageInTicks * 1.6F) * 0.8F;
            this.leftWing.zRot = -flap;
            this.rightWing.zRot = flap;
            this.body.xRot = Mth.cos(ageInTicks * 0.3F) * 0.1F;
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            leftWing.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            rightWing.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    private static final class DeathmothRenderer extends MobRenderer<Deathmoth, DeathmothModel> {
        DeathmothRenderer(EntityRendererProvider.Context context) {
            super(context, new DeathmothModel(context.bakeLayer(DEATHMOTH)), 0.25F);
        }

        @Override
        public ResourceLocation getTextureLocation(Deathmoth entity) {
            return tex("deathmoth.png");
        }
    }

    // ------------------------------------------------------------------ humanoids
    private static final class FacelingRenderer extends HumanoidMobRenderer<Faceling, PlayerModel<Faceling>> {
        FacelingRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(Faceling entity) {
            return tex("faceling.png");
        }
    }

    private static final class BeastRenderer extends HumanoidMobRenderer<Beast, PlayerModel<Beast>> {
        BeastRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(Beast entity) {
            return tex("beast.png");
        }

        @Override
        public void render(Beast entity, float entityYaw, float partialTicks, PoseStack poseStack,
                           net.minecraft.client.renderer.MultiBufferSource buffers, int packedLight) {
            poseStack.pushPose();
            poseStack.scale(1.35F, 1.35F, 1.35F);
            super.render(entity, entityYaw, partialTicks, poseStack, buffers, packedLight);
            poseStack.popPose();
        }
    }

    private static final class HowlerRenderer extends HumanoidMobRenderer<com.thebackrooms.common.entity.Howler,
            PlayerModel<com.thebackrooms.common.entity.Howler>> {
        HowlerRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(com.thebackrooms.common.entity.Howler entity) {
            return tex("howler.png");
        }
    }

    private static final class MegRenderer extends HumanoidMobRenderer<com.thebackrooms.common.entity.MegOperative,
            PlayerModel<com.thebackrooms.common.entity.MegOperative>> {
        MegRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(com.thebackrooms.common.entity.MegOperative entity) {
            return tex("meg_operative.png");
        }
    }

    private static final class BntgRenderer extends HumanoidMobRenderer<com.thebackrooms.common.entity.BntgTrader,
            PlayerModel<com.thebackrooms.common.entity.BntgTrader>> {
        BntgRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(com.thebackrooms.common.entity.BntgTrader entity) {
            return tex("bntg_trader.png");
        }
    }

    private static final class SkinStealerRenderer extends HumanoidMobRenderer<
            com.thebackrooms.common.entity.SkinStealer,
            PlayerModel<com.thebackrooms.common.entity.SkinStealer>> {
        SkinStealerRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(com.thebackrooms.common.entity.SkinStealer entity) {
            return tex("skin_stealer.png");
        }
    }

    private static final class CrawlerRenderer extends MobRenderer<Crawler, SpiderModel<Crawler>> {
        CrawlerRenderer(EntityRendererProvider.Context context) {
            super(context, new SpiderModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.SPIDER)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(Crawler entity) {
            return tex("crawler.png");
        }
    }

    /** Unused helper kept for symmetry with other model classes. */
    static <T extends Entity> float limbOf(T entity) {
        return entity.tickCount + 0.0F;
    }
}
