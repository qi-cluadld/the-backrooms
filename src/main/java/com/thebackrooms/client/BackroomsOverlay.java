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

import com.mojang.blaze3d.systems.RenderSystem;
import com.thebackrooms.world.BackroomsWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The screen starts closing in. There is no status bar — you have to feel it.
 */
@OnlyIn(Dist.CLIENT)
public final class BackroomsOverlay {
    private static int nextAmbient;
    private static int nextShriek;

    public BackroomsOverlay() {
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        BackroomsClientState.tickGlitch();
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || !BackroomsWorld.isInside(minecraft.level)) {
            return;
        }
        if (nextAmbient > 0) {
            nextAmbient--;
        }
        if (nextAmbient <= 0) {
            nextAmbient = 600 + minecraft.level.random.nextInt(900);
            float pitch = 0.45F + minecraft.level.random.nextFloat() * 0.15F;
            minecraft.level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.55F, pitch, false);
        }
        if (nextShriek > 0) {
            nextShriek--;
        }
        if (nextShriek <= 0) {
            nextShriek = 400;
            if (BackroomsClientState.madness() > 0.75F && minecraft.level.random.nextInt(3) == 0) {
                minecraft.level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                        SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.AMBIENT, 0.9F, 0.5F, false);
            }
        }
    }

    /** The Poolrooms' red dusk paints the fog the colour of the sky. */
    @SubscribeEvent
    public void onFogColor(net.minecraftforge.client.event.ViewportEvent.ComputeFogColor event) {
        if (!BackroomsClientState.isRedDusk()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null
                || !minecraft.level.dimension().location().getPath().equals("level_37")) {
            return;
        }
        float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 700.0));
        event.setRed(0.58F + 0.06F * pulse);
        event.setGreen(0.14F + 0.03F * pulse);
        event.setBlue(0.11F + 0.02F * pulse);
    }

    @SubscribeEvent
    public void onOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().id().getPath().equals("vignette")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        GuiGraphics graphics = event.getGuiGraphics();

        drawNoclip(graphics, width, height);

        float madness = BackroomsClientState.madness();
        if (madness < 0.35F) {
            return;
        }
        float strength = Mth.clamp((madness - 0.35F) / 0.65F, 0.0F, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);

        int band = (int) (height * (0.10F + strength * 0.22F));
        int alpha = (int) (200 * strength);
        int pulse = (int) (Math.sin(System.currentTimeMillis() / 240.0) * 12.0 * strength);
        for (int i = 0; i < band; i++) {
            float t = i / (float) band;
            int a = Mth.clamp((int) (alpha * (1.0F - t) * (1.0F - t)) + pulse, 0, 255);
            int color = (a << 24) | 0x000A0806;
            graphics.fill(0, i, width, i + 1, color);
            graphics.fill(0, height - 1 - i, width, height - i, color);
        }
        if (madness > 0.7F) {
            int a = (int) (26 * ((madness - 0.7F) / 0.3F));
            graphics.fill(0, 0, width, height, (a << 24) | 0x009A7A10);
        }
        RenderSystem.disableBlend();
    }

    /**
     * The warning before you are pulled out of the world: the edges go sick yellow,
     * a scan line crawls over everything, and the last few ticks are just flat yellow.
     */
    private void drawNoclip(GuiGraphics graphics, int width, int height) {
        int ticks = BackroomsClientState.glitchTicks();
        if (ticks <= 0) {
            return;
        }
        float progress = Mth.clamp(1.0F - ticks / 70.0F, 0.0F, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);

        int band = (int) (height * (0.05F + 0.25F * progress));
        int alpha = (int) (40 + 170 * progress);
        for (int i = 0; i < band; i++) {
            float t = i / (float) band;
            int a = Mth.clamp((int) (alpha * (1.0F - t)), 0, 255);
            int color = (a << 24) | 0x00A88F2A;
            graphics.fill(0, i, width, i + 1, color);
            graphics.fill(0, height - 1 - i, width, height - i, color);
            graphics.fill(i, 0, i + 1, height, color);
            graphics.fill(width - 1 - i, 0, width - i, height, color);
        }

        int y = (int) ((System.currentTimeMillis() / 9) % height);
        int scan = (int) (30 + 90 * progress);
        graphics.fill(0, y, width, y + 2, (scan << 24) | 0x00E8D77A);
        int y2 = (y + height / 2) % height;
        graphics.fill(0, y2, width, y2 + 1, ((scan / 2) << 24) | 0x00E8D77A);

        if (ticks < 10) {
            int flash = (int) (200 * (1.0F - ticks / 10.0F));
            graphics.fill(0, 0, width, height, (flash << 24) | 0x00B79420);
        }
        RenderSystem.disableBlend();
    }
}
