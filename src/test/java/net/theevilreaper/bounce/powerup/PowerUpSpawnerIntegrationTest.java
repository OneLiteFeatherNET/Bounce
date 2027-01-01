package net.theevilreaper.bounce.powerup;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.testing.Env;
import net.minestom.testing.extension.MicrotusExtension;
import net.theevilreaper.bounce.common.ground.Area;
import net.theevilreaper.bounce.common.ground.GroundArea;
import net.theevilreaper.bounce.common.push.PushData;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MicrotusExtension.class)
class PowerUpSpawnerIntegrationTest {

    private static Area createArea(Instance instance) {
        instance.loadChunk(0, 0).join();
        instance.setBlock(0, 40, 0, Block.GLASS);
        Area area = new GroundArea(new Vec(0, 40, 0), new Vec(0, 40, 0), Block.GLASS, new PushData(List.of()));
        area.calculatePositions(instance);
        return area;
    }

    @Test
    void testSpawnsRelativeToTheGroundOnceTheIntervalElapses(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        PowerUpSpawner spawner = new PowerUpSpawner(createArea(instance), 1.5, 5, 3, new Random(1));

        spawner.tick(instance, 4);
        assertTrue(spawner.getActive().isEmpty(), "No power-up must spawn before the interval elapsed");

        spawner.tick(instance, 5);
        assertEquals(1, spawner.getActive().size());

        PowerUpEntity entity = spawner.getActive().getFirst();
        assertEquals(instance, entity.getInstance());
        assertEquals(new Pos(0.5, 42.5, 0.5), entity.getPosition(), "The power-up must float 1.5 blocks above the top of the ground block");

        env.destroyInstance(instance, true);
    }

    @Test
    void testDoesNotStackPowerUpsOnTheSamePosition(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        PowerUpSpawner spawner = new PowerUpSpawner(createArea(instance), 1.5, 5, 3, new Random(1));

        spawner.tick(instance, 5);
        spawner.tick(instance, 10);

        assertEquals(1, spawner.getActive().size(), "A single ground position must never hold more than one power-up");

        env.destroyInstance(instance, true);
    }

    @Test
    void testRespawnsAfterPickupAndClearRemovesEverything(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        PowerUpSpawner spawner = new PowerUpSpawner(createArea(instance), 1.5, 5, 1, new Random(1));

        spawner.tick(instance, 5);
        PowerUpEntity first = spawner.getActive().getFirst();
        first.remove();

        spawner.tick(instance, 10);
        assertEquals(1, spawner.getActive().size());
        PowerUpEntity second = spawner.getActive().getFirst();
        assertNotSame(first, second, "A removed power-up must free its slot for a new one");

        spawner.clear();
        assertTrue(spawner.getActive().isEmpty());
        assertTrue(second.isRemoved(), "Clearing the spawner must remove the alive power-ups");

        env.destroyInstance(instance, true);
    }

    @Test
    void testDisappearsAfterItsLifetime(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        PowerUpSpawner spawner = new PowerUpSpawner(createArea(instance), 1.5, 5, 1, new Random(1));
        spawner.tick(instance, 5);
        PowerUpEntity entity = spawner.getActive().getFirst();

        for (int i = 0; i < PowerUpSpawner.LIFETIME_TICKS - 5; i++) {
            env.tick();
        }
        assertFalse(entity.isRemoved(), "The power-up must stay until its lifetime is over");

        for (int i = 0; i < 10; i++) {
            env.tick();
        }
        assertTrue(entity.isRemoved(), "The power-up must disappear once its lifetime is over");

        spawner.tick(instance, 10);
        assertEquals(1, spawner.getActive().size(), "An expired power-up must free its slot for a new one");
        assertNotSame(entity, spawner.getActive().getFirst());

        env.destroyInstance(instance, true);
    }

    @Test
    void testOnlyAFewPowerUpsSpawnAboveDeathBlocks(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        instance.loadChunk(0, 0).join();
        // Half of the ground are death blocks, so a purely random position would hit them every second time
        for (int x = 0; x < 10; x++) {
            instance.setBlock(x, 40, 0, x < 5 ? Block.REDSTONE_BLOCK : Block.GLASS);
        }
        Area area = new GroundArea(new Vec(0, 40, 0), new Vec(9, 40, 0), Block.GLASS, new PushData(List.of()));
        area.calculatePositions(instance);
        PowerUpSpawner spawner = new PowerUpSpawner(area, 1.5, 5, 1, new Random(1));

        int aboveDeathBlock = 0;
        for (int i = 0; i < 1000; i++) {
            spawner.tick(instance, 5);
            if (spawner.getActive().getFirst().getPosition().blockX() < 5) aboveDeathBlock++;
            spawner.clear();
        }

        assertEquals(1000 * PowerUpSpawner.DEATH_BLOCK_CHANCE, aboveDeathBlock, 30);

        env.destroyInstance(instance, true);
    }
}
