package com.stevekung.minecartspawnerrevived.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PlatformImpl
{
    public static boolean canSendToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> type)
    {
        return ServerPlayNetworking.canSend(player, type);
    }
}