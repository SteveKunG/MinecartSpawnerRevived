package com.stevekung.minecartspawnerrevived.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import org.jspecify.annotations.Nullable;

public class SpawnerMinecartRenderState extends MinecartRenderState
{
    @Nullable
    public EntityRenderState displayEntity;
    public float spin;
    public float scale;
}