package net.barribob.boss.mob.mobs.gauntlet

import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IRenderer
import net.barribob.maelstrom.static_utilities.MathUtils
import net.barribob.maelstrom.static_utilities.eyePos

class LaserParticleRenderer: IRenderer<GauntletEntity> {
    override fun extractRenderTask(entity: GauntletEntity, partialTicks: Float): EntityRenderTask? {
        if (entity.laserHandler.shouldRenderLaser()) {
            val beamPos = entity.laserHandler.getLaserRenderPos()
            val lerpedPos = MathUtils.lerpVec(partialTicks, beamPos.second, beamPos.first)
            val beamVel = MathUtils.unNormedDirection(beamPos.second, beamPos.first).normalize().scale(0.1)
            val laserDir = MathUtils.unNormedDirection(entity.eyePos(), lerpedPos)
            entity.laserHandler.laserChargeParticles.build(entity.eyePos().add(laserDir.scale(entity.random.nextDouble())), beamVel)
        }
        return null
    }
}