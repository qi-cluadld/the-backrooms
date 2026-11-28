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

import com.thebackrooms.TheBackrooms;
import com.thebackrooms.common.entity.Wanderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** The eyes are always lit, even where there is no light. */
@OnlyIn(Dist.CLIENT)
public class GlowingEyesLayer extends RenderLayer<Wanderer, PlayerModel<Wanderer>> {
    private static final ResourceLocation EYES =
            new ResourceLocation(TheBackrooms.MOD_ID, "textures/entity/wanderer_eyes.png");

    public GlowingEyesLayer(RenderLayerParent<Wanderer, PlayerModel<Wanderer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Wanderer entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.eyes(EYES));
        getParentModel().head.render(poseStack, consumer, 15728880, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
    }
}
