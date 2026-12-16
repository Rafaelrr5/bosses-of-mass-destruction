package net.barribob.boss.mob.mobs.lich

import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IRenderer
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.clock.ClockNetworkState

class EternalNightRenderer : IRenderer<LichEntity> {
    override fun extractRenderTask(entity: LichEntity, partialTicks: Float): EntityRenderTask? {
        val world = entity.level() as? ClientLevel ?: return null
        if (entity.shouldSetToNighttime && world.getEntity(entity.id) != null) {
            world.dimensionType().defaultClock().ifPresent { clock ->
                val manager = world.clockManager()
                val current = manager.getInstance(clock)
                val nighttime = LichUtils.timeToNighttime(current.totalTicks())
                if (current.totalTicks() != nighttime) {
                    manager.handleUpdates(world.gameTime, mapOf(clock to ClockNetworkState(nighttime, current.partialTick(), current.rate())))
                }
            }
        }
        return null
    }
}
