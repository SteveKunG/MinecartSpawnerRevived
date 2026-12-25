package com.stevekung.minecartspawnerrevived.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.stevekung.minecartspawnerrevived.SpawnDataSync;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.level.Level;

/**
 * Target the anonymous BaseSpawner inside the Spawner Minecart.
 */
@Mixin(targets = "net.minecraft.world.entity.vehicle.minecart.MinecartSpawner$1")
abstract class MixinMinecartSpawnerBaseSpawner
{
    @Shadow
    @Final
    MinecartSpawner this$0;

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-65065">MC-65065</a></p>
     *
     * <p>This event is sent right after the spawner picked the next entity from SpawnPotentials. The regular spawner block syncs it to the client, but Spawner Minecart doesn't.</p>
     */
    @Inject(method = "broadcastEvent", at = @At("TAIL"))
    private void msr$syncNextSpawnData(Level level, BlockPos pos, int id, CallbackInfo info)
    {
        SpawnDataSync.sendToTrackingPlayers(this.this$0);
    }
}