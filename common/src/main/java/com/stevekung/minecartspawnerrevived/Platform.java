package com.stevekung.minecartspawnerrevived;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class Platform
{
    @ExpectPlatform
    public static boolean canSendToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> type)
    {
        throw new AssertionError();
    }
}