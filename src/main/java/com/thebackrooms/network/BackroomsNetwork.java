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

package com.thebackrooms.network;

import com.thebackrooms.TheBackrooms;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class BackroomsNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(TheBackrooms.MOD_ID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private BackroomsNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(SanitySyncMessage.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SanitySyncMessage::encode)
                .decoder(SanitySyncMessage::decode)
                .consumerMainThread(SanitySyncMessage::handle)
                .add();
        CHANNEL.messageBuilder(PoolroomsEventMessage.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PoolroomsEventMessage::encode)
                .decoder(PoolroomsEventMessage::decode)
                .consumerMainThread(PoolroomsEventMessage::handle)
                .add();
        CHANNEL.messageBuilder(NoclipGlitchMessage.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(NoclipGlitchMessage::encode)
                .decoder(NoclipGlitchMessage::decode)
                .consumerMainThread(NoclipGlitchMessage::handle)
                .add();
    }
}
