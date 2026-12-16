package net.barribob.boss.mob.mobs.gauntlet

import net.barribob.boss.Mod
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IRenderer
import net.barribob.boss.utils.ModColors
import net.barribob.boss.utils.VanillaCopies
import net.barribob.maelstrom.static_utilities.MathUtils
import net.minecraft.client.renderer.rendertype.RenderTypes

class GauntletLaserRenderer : IRenderer<GauntletEntity> {
    private val layer = RenderTypes.entityCutout(Mod.identifier("textures/entity/gauntlet_beam.png"))

    override fun extractRenderTask(entity: GauntletEntity, partialTicks: Float): EntityRenderTask? {
        if (!entity.laserHandler.shouldRenderLaser()) return null
        val (target, previousTarget) = entity.laserHandler.getLaserRenderPos()
        val eyeHeight = entity.eyeHeight
        val origin = VanillaCopies.fromLerpedPosition(entity, eyeHeight.toDouble(), partialTicks)
        val beamEnd = MathUtils.lerpVec(partialTicks, previousTarget, target)
        val time = entity.level().gameTime.toFloat() + partialTicks
        val alternateCap = entity.tickCount % 2 == 0
        return EntityRenderTask { matrices, collector, _, _ ->
            VanillaCopies.renderBeam(origin, eyeHeight, beamEnd, time, alternateCap, ModColors.LASER_RED, matrices, collector, layer)
        }
    }
}
