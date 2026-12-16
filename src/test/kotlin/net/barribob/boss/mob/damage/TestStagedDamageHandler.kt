package net.barribob.boss.mob.damage

import net.barribob.boss.mob.utils.IEntityStats
import net.minecraft.SharedConstants
import net.minecraft.core.Holder
import net.minecraft.server.Bootstrap
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class TestStagedDamageHandler {
    companion object {
        // Since 26.x a DamageSource needs a DamageType holder, and DamageType touches the built-in registries.
        @JvmStatic
        @BeforeAll
        fun bootstrapMinecraft() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun whenThresholdCrossed_CallsCallback() {
        var called = false
        val beforeStats = StubEntityStats(1f, 0.8f)
        val afterStats = StubEntityStats(1f, 0.7f)
        val damageHandler = StagedDamageHandler(listOf(0.0f, 0.75f, 1.0f)) { called = true }

        val damageSource = DamageSource(Holder.direct(DamageType("test", 0.0f)))
        damageHandler.beforeDamage(beforeStats, damageSource, 0f)
        damageHandler.afterDamage(afterStats, damageSource, 0f, true)

        Assertions.assertTrue(called)
    }

    @Test
    fun whenThresholdNotCrossed_NoCall() {
        var called = false
        val beforeStats = StubEntityStats(1f, 0.8f)
        val afterStats = StubEntityStats(1f, 0.7f)
        val damageHandler = StagedDamageHandler(listOf(0.0f, 0.6f, 1.0f)) { called = true }

        val damageSource = DamageSource(Holder.direct(DamageType("test", 0.0f)))
        damageHandler.beforeDamage(beforeStats, damageSource, 0f)
        damageHandler.afterDamage(afterStats, damageSource, 0f, true)

        Assertions.assertFalse(called)
    }

    class StubEntityStats(private val max_health: Float, private val health: Float) : IEntityStats {
        override fun getMaxHealth(): Float = max_health
        override fun getHealth(): Float = health
    }
}