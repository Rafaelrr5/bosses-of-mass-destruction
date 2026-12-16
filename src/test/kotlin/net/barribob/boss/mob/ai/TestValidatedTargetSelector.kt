package net.barribob.boss.mob.ai

import net.barribob.boss.mob.utils.IEntity
import net.barribob.boss.testing_utilities.StubEntity
import net.barribob.maelstrom.general.random.IRandom
import net.barribob.maelstrom.static_utilities.RandomUtils
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.world.phys.Vec3
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class TestValidatedTargetSelector {

    @Test
    fun getTarget_AdjustsTarget_WhenValid() {
        val targetSelector = createTargetSelector(StubEntity(), { true }, { RandomUtils.randVec() }, { 1.0 })

        val target = targetSelector.getTarget()
        val target2 = targetSelector.getTarget()

        Assertions.assertNotEquals(target, target2)
    }

    @Test
    fun getTarget_Reverses_WhenInvalid() {
        val direction = VecUtils.xAxis
        val targetSelector = createTargetSelector(StubEntity(), { false }, { direction }, { 1.0 })

        val target = targetSelector.getTarget()
        val expected = direction.negate()
        val error = 0.0001

        assertAll(
            { assertValueEqual(expected.x, target.x, error) },
            { assertValueEqual(expected.y, target.y, error) },
            { assertValueEqual(expected.z, target.z, error) })
    }

    @Test
    fun getTarget_AdjustsForPosition() {
        val targetSelector =
            createTargetSelector(StubEntity(position = VecUtils.unit), { true }, { VecUtils.xAxis }, { 0.0 })

        val target = targetSelector.getTarget()
        val expected = Vec3(2.0, 1.0, 1.0)
        val error = 0.0001

        assertAll(
            { assertValueEqual(expected.x, target.x, error) },
            { assertValueEqual(expected.y, target.y, error) },
            { assertValueEqual(expected.z, target.z, error) })
    }

    private fun createTargetSelector(
        entity: IEntity,
        validator: (Vec3) -> Boolean,
        randomVec: () -> Vec3,
        randomDouble: () -> Double
    ) = ValidatedTargetSelector(entity, validator, StubRandom(randomVec, randomDouble))

    private class StubRandom(
        val randomVec: () -> Vec3,
        val randomDouble: () -> Double
    ) : IRandom {
        override fun getDouble(): Double = randomDouble()
        override fun getVector(): Vec3 = randomVec()
    }
}