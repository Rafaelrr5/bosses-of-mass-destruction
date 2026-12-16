package net.barribob.boss.mob.spawn

import net.barribob.maelstrom.general.random.IRandom
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.world.phys.Vec3
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class TestRangedSpawnPosition {
    @Test
    fun positionChosenCloserThanMaxRange() {
        val spawnPosition = RangedSpawnPosition(Vec3.ZERO, 1.0, 2.0, StubRandom({ VecUtils.yAxis.multiply(3.0) }, { .0 }))

        Assertions.assertValueEqual(2.0, spawnPosition.getPos().distanceTo(Vec3.ZERO))
    }

    @Test
    fun positionChosenFartherThanMinRange() {
        val spawnPosition = RangedSpawnPosition(Vec3.ZERO, 1.0, 2.0, StubRandom({ VecUtils.yAxis.multiply(0.5) }, { .0 }))

        Assertions.assertValueEqual(1.0, spawnPosition.getPos().distanceTo(Vec3.ZERO))
    }

    @Test
    fun positionChosenWithinRangeDoesNotGetAffected() {
        val spawnPosition = RangedSpawnPosition(Vec3.ZERO, 1.0, 2.0, StubRandom({ VecUtils.yAxis.multiply(1.5) }, { .0 }))

        Assertions.assertValueEqual(1.5, spawnPosition.getPos().distanceTo(Vec3.ZERO))
    }

    private class StubRandom(
        val randomVec: () -> Vec3,
        val randomDouble: () -> Double
    ) : IRandom {
        override fun getDouble(): Double = randomDouble()
        override fun getVector(): Vec3 = randomVec()
    }
}