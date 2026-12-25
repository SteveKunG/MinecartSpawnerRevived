package com.stevekung.minecartspawnerrevived.mixin;

import com.stevekung.minecartspawnerrevived.SpawnDataSync;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MinecartSpawner.class)
abstract class MixinMinecartSpawner extends AbstractMinecart
{
    MixinMinecartSpawner()
    {
        super(null, null);
    }

    /**
     * <p>Add experience drops when Spawner Minecart is destroyed by a player. Same as regular spawner block.</p>
     */
    @Override
    public void destroy(ServerLevel serverLevel, DamageSource damageSource)
    {
        super.destroy(serverLevel, damageSource);

        if (damageSource.getEntity() instanceof Player && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS))
        {
            var i = 15 + this.random.nextInt(15) + this.random.nextInt(15);
            ExperienceOrb.award(serverLevel, this.position(), i);
        }
    }

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-65065">MC-65065</a></p>
     *
     * <p>Re-send SpawnData to the clients when the entity data is modified by commands.</p>
     */
    @Override
    public void postDataManipulated()
    {
        super.postDataManipulated();
        SpawnDataSync.sendToTrackingPlayers(MinecartSpawner.class.cast(this));
    }

    /**
     * <p>Fix for <a href="https://bugs.mojang.com/browse/MC-110427">MC-110427</a></p>
     *
     * <p>Fix Spawn Eggs cannot be used on Spawner Minecart to change entity to spawn. Same rules as {@link SpawnEggItem#useOn} on regular spawner block.</p>
     */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location)
    {
        var itemStack = player.getItemInHand(hand);

        if (!(itemStack.getItem() instanceof SpawnEggItem) || !player.mayBuild())
        {
            return super.interact(player, hand, location);
        }

        var entityType = TypedEntityData.getType(itemStack);

        if (entityType == null || !entityType.canSpawn(this.level()))
        {
            return InteractionResult.FAIL;
        }

        if (!(this.level() instanceof ServerLevel serverLevel))
        {
            return InteractionResult.SUCCESS;
        }

        if (!serverLevel.isSpawnerBlockEnabled())
        {
            if (player instanceof ServerPlayer serverPlayer)
            {
                serverPlayer.sendSystemMessage(Component.translatable("advMode.notEnabled.spawner"));
            }
            return InteractionResult.FAIL;
        }

        var thisEntity = MinecartSpawner.class.cast(this);
        var entityData = itemStack.get(DataComponents.ENTITY_DATA);

        if (entityData != null && serverLevel.getServer().getPlayerList().isOp(player.nameAndId()))
        {
            thisEntity.getSpawner().setEntityData(entityData, serverLevel, serverLevel.getRandom(), this.blockPosition());
        }
        else
        {
            thisEntity.getSpawner().setEntityId(entityType, serverLevel, serverLevel.getRandom(), this.blockPosition());
        }

        serverLevel.gameEvent(player, GameEvent.ENTITY_INTERACT, this.blockPosition());
        itemStack.consume(1, player);
        SpawnDataSync.sendToTrackingPlayers(thisEntity);
        return InteractionResult.SUCCESS;
    }
}