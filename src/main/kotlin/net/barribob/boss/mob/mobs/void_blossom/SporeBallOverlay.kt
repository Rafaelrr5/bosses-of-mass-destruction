package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IOverlayOverride
import net.barribob.boss.render.IRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import kotlin.math.pow

class SporeBallOverlay : IRenderer<SporeBallProjectile>, IOverlayOverride {
    private var overlay = OverlayTexture.NO_OVERLAY

    override fun extractRenderTask(entity: SporeBallProjectile, partialTicks: Float): EntityRenderTask? {
        val deathProgress = if (!entity.impacted || entity.isRemoved) {
            0f
        } else {
            (entity.impactedTicks + partialTicks) / SporeBallProjectile.explosionDelay
        }
        overlay = OverlayTexture.pack(OverlayTexture.u(deathProgress.pow(2f)), OverlayTexture.v(false))
        return null
    }

    override fun getOverlay(): Int = overlay
}
