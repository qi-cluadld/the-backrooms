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
import com.thebackrooms.common.entity.ModEntities;
import com.thebackrooms.common.entity.Wanderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WandererRenderer extends HumanoidMobRenderer<Wanderer, PlayerModel<Wanderer>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheBackrooms.MOD_ID, "textures/entity/wanderer.png");

    public WandererRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new GlowingEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Wanderer entity) {
        return TEXTURE;
    }

    @Override
    public boolean shouldShowName(Wanderer entity) {
        return false;
    }
}
