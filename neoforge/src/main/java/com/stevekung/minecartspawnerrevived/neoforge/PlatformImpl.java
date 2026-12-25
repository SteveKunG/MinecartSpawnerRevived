package com.stevekung.minecartspawnerrevived.neoforge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PlatformImpl
{
    public static boolean canSendToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> type)
    {
        return player.connection.hasChannel(type);
    }
}