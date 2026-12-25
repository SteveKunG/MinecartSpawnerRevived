package com.stevekung.minecartspawnerrevived.gametest;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.Predicate;

/**
 * Runs the same tests on singleplayer and dedicated server, because the client and the server share the same process on singleplayer.
 */
@SuppressWarnings("UnstableApiUsage")
public class SpawnerMinecartGameTest implements FabricClientGameTest
{
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void runTest(ClientGameTestContext context)
    {
        try (var singleplayer = context.worldBuilder().create())
        {
            new Runner("singleplayer", context, singleplayer.getServer(), singleplayer.getConnection()).runAll();
        }

        if (!isEulaAccepted())
        {
            LOGGER.warn("Minecraft EULA is not accepted, skipping dedicated server tests");
            return;
        }

        // The whitelist uses UUID from the client profile, which doesn't match in offline mode when a custom UUID is set
        var properties = new Properties();
        properties.setProperty("white-list", "false");

        try (var server = context.worldBuilder().createServer(properties); var connection = server.connect())
        {
            new Runner("dedicated server", context, server, connection).runAll();
        }
    }

    private static boolean isEulaAccepted()
    {
        try
        {
            return Files.readAllLines(Path.of("eula.txt")).contains("eula=true");
        }
        catch (IOException _)
        {
            return false;
        }
    }

    private record Runner(String side, ClientGameTestContext context, TestServerContext server, TestServerConnection connection)
    {
        private static final String PIG = "{entity:{id:\"minecraft:pig\"}}";
        private static final String COW = "{entity:{id:\"minecraft:cow\"}}";

        void runAll()
        {
            this.connection.waitForChunksDownload();
            this.test("display on load", this::displayOnLoad);
            this.test("display after /data", this::displayAfterDataCommand);
            this.test("display from SpawnPotentials", this::displayFromSpawnPotentials);
            this.test("nested spawner minecart", this::nestedSpawnerMinecart);
            this.test("spawn egg", this::spawnEgg);
            this.test("spawn egg restrictions", this::spawnEggRestrictions);
            this.test("experience", this::experience);
        }

        private void test(String name, Runnable runnable)
        {
            try
            {
                runnable.run();
            }
            catch (Exception e)
            {
                throw new AssertionError("[%s] %s failed".formatted(this.side, name), e);
            }
            this.server.runCommand("kill @e[type=!player]");
            LOGGER.info("[{}] {} passed", this.side, name);
        }

        private void displayOnLoad()
        {
            this.waitForDisplay(this.summon("SpawnData:" + PIG), EntityTypes.PIG);
        }

        private void displayAfterDataCommand()
        {
            var id = this.summon("SpawnData:" + PIG);
            this.waitForDisplay(id, EntityTypes.PIG);
            this.server.runCommand("data merge entity @e[type=spawner_minecart,limit=1] {SpawnData:" + COW + "}");
            this.waitForDisplay(id, EntityTypes.COW);
            this.server.runCommand("data modify entity @e[type=spawner_minecart,limit=1] SpawnData.entity set value {}");
            this.waitForDisplay(id, null);
        }

        private void displayFromSpawnPotentials()
        {
            // MaxNearbyEntities = 0 always starts the next spawn cycle without spawning anything
            var id = this.summon("SpawnData:{entity:{id:\"minecraft:pig\"},custom_spawn_rules:{}},SpawnPotentials:[{weight:1,data:" + COW + "}],Delay:60s,MaxNearbyEntities:0s");
            this.waitForDisplay(id, EntityTypes.PIG);
            this.waitForDisplay(id, EntityTypes.COW);
        }

        /**
         * The inner spawner is a display entity that doesn't exist on the server, it must be displayed from its own data without asking the server.
         */
        private void nestedSpawnerMinecart()
        {
            var id = this.summon("SpawnData:{entity:{id:\"minecraft:spawner_minecart\",SpawnData:" + PIG + "}}");
            this.waitForDisplay(id, EntityTypes.SPAWNER_MINECART);
            this.waitForSpawner(id, spawner -> spawner.getSpawner().displayEntity instanceof MinecartSpawner inner && isDisplaying(inner, EntityTypes.PIG));
        }

        private void spawnEgg()
        {
            var id = this.summon("SpawnData:" + PIG);
            this.waitForDisplay(id, EntityTypes.PIG);
            assertEquals("remaining eggs", 1, this.useEgg(id, GameType.SURVIVAL));
            this.waitForDisplay(id, EntityTypes.COW);
            assertEquals("remaining eggs in creative", 2, this.useEgg(id, GameType.CREATIVE));
        }

        private void spawnEggRestrictions()
        {
            var id = this.summon("SpawnData:" + PIG);
            this.waitForDisplay(id, EntityTypes.PIG);
            assertEquals("remaining eggs in adventure", 2, this.useEgg(id, GameType.ADVENTURE));

            this.setSpawnerBlocksWork(false);
            assertEquals("remaining eggs when spawners are disabled", 2, this.useEgg(id, GameType.SURVIVAL));
            this.setSpawnerBlocksWork(true);

            this.context.waitTicks(10);
            this.waitForDisplay(id, EntityTypes.PIG);
        }

        private void experience()
        {
            for (var i = 0; i < 20; i++)
            {
                var xp = this.destroy(true);

                if (xp < 15 || xp > 43)
                {
                    throw new AssertionError("Expected 15-43 experience but got " + xp);
                }
            }
            assertEquals("experience without player", 0, this.destroy(false));
        }

        private int destroy(boolean byPlayer)
        {
            var id = this.summon("SpawnData:" + PIG);

            return this.server.computeOnServer(server ->
            {
                var level = this.connection.getServerLevel();
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(GameType.SURVIVAL);
                level.getEntity(id).hurtServer(level, byPlayer ? level.damageSources().playerAttack(player) : level.damageSources().generic(), 100.0F);
                var xp = 0;

                // Copy it first, removing entities while iterating will skip some of them
                for (var entity : Lists.newArrayList(level.getAllEntities()))
                {
                    if (entity instanceof ExperienceOrb orb)
                    {
                        // Orbs with the same value are merged into one
                        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
                        orb.saveWithoutId(output);
                        xp += orb.getValue() * output.buildResult().getIntOr("Count", 1);
                        orb.discard();
                    }
                }
                return xp;
            });
        }

        private int useEgg(int id, GameType gameType)
        {
            return this.server.computeOnServer(server ->
            {
                var player = server.getPlayerList().getPlayers().getFirst();
                var spawner = this.connection.getServerLevel().getEntity(id);
                player.setGameMode(gameType);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COW_SPAWN_EGG, 2));
                player.interactOn(spawner, InteractionHand.MAIN_HAND, spawner.position());
                var count = player.getItemInHand(InteractionHand.MAIN_HAND).getCount();
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                return count;
            });
        }

        private void setSpawnerBlocksWork(boolean value)
        {
            this.server.runOnServer(server -> this.connection.getServerLevel().getGameRules().set(GameRules.SPAWNER_BLOCKS_WORK, value, server));
        }

        private int summon(String nbt)
        {
            this.server.runCommand("execute at @p run summon spawner_minecart ~ ~1 ~3 {NoGravity:1b," + nbt + "}");

            return this.server.computeOnServer(_ ->
            {
                for (var entity : this.connection.getServerLevel().getAllEntities())
                {
                    if (entity instanceof MinecartSpawner && !entity.isRemoved())
                    {
                        return entity.getId();
                    }
                }
                throw new AssertionError("Spawner Minecart was not summoned");
            });
        }

        private void waitForDisplay(int id, @Nullable EntityType<?> type)
        {
            this.waitForSpawner(id, spawner -> isDisplaying(spawner, type));
        }

        private void waitForSpawner(int id, Predicate<MinecartSpawner> predicate)
        {
            this.context.waitFor((Minecraft minecraft) -> minecraft.level != null && minecraft.level.getEntity(id) instanceof MinecartSpawner spawner && predicate.test(spawner));
        }

        private static boolean isDisplaying(MinecartSpawner spawner, @Nullable EntityType<?> type)
        {
            // Same call as the renderer
            var entity = spawner.getSpawner().getOrCreateDisplayEntity(spawner.level(), spawner.blockPosition());
            return type == null ? entity == null : entity != null && entity.getType() == type;
        }

        private static void assertEquals(String name, int expected, int actual)
        {
            if (expected != actual)
            {
                throw new AssertionError("Expected %s to be %d but got %d".formatted(name, expected, actual));
            }
        }
    }
}