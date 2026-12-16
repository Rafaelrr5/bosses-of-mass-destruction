package net.barribob.boss.mob.ai.valid_direction

import net.minecraft.world.phys.Vec3
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class TestValidDirectionOr {
    @Test
    fun validDirection_WhenSomeTrue_IsTrue() {
        val list = listOf(IValidDirection { true }, IValidDirection { false })
        val and = createValidDirection(list)

        Assertions.assertTrue(and.isValidDirection(Vec3.ZERO))
    }

    @Test
    fun validDirection_WhenAllFalse_IsFalse() {
        val list = listOf(IValidDirection { false }, IValidDirection { false })
        val and = createValidDirection(list)

        Assertions.assertFalse(and.isValidDirection(Vec3.ZERO))
    }

    private fun createValidDirection(list: List<IValidDirection>): ValidDirectionOr {
        return ValidDirectionOr(list)
    }
}