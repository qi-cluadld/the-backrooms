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

import com.thebackrooms.client.BackroomsClientState;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Server -> client: reality is about to let go, for this many ticks. */
public record NoclipGlitchMessage(int ticks) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(ticks);
    }

    public static NoclipGlitchMessage decode(FriendlyByteBuf buf) {
        return new NoclipGlitchMessage(buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> BackroomsClientState.setGlitch(ticks)));
        ctx.get().setPacketHandled(true);
    }
}
