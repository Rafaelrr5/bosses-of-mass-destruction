package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.EntityRenderTask
import kotlin.math.pow

class SporeBallSizeRenderer : IRenderer<SporeBallProjectile> {
    override fun extractRenderTask(entity: SporeBallProjectile, partialTicks: Float): EntityRenderTask {
        val deathProgress: Float = if (!entity.impacted || entity.isRemoved) {
            0f
        } else {
            ((entity.impactedTicks + partialTicks) / SporeBallProjectile.explosionDelay) * 0.5f
        }
        val scaledDeathProgress = deathProgress.pow(2f) + 1
        return EntityRenderTask { matrices, _, _, _ ->
            matrices.scale(scaledDeathProgress, scaledDeathProgress, scaledDeathProgress)
        }
    }
}