package net.barribob.boss.mob.mobs.gauntlet

import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IOverlayOverride
import net.barribob.boss.render.IRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import kotlin.math.sin

class GauntletOverlay : IRenderer<GauntletEntity>, IOverlayOverride {
    private var overlay = OverlayTexture.NO_OVERLAY

    override fun extractRenderTask(entity: GauntletEntity, partialTicks: Float): EntityRenderTask? {
        val deathProgress = if (entity.deathTime == 0) {
            0f
        } else {
            (entity.deathTime + partialTicks) / ServerGauntletDeathHandler.deathAnimationTime
        }
        val flash = sin(deathProgress.toDouble() * 50).toFloat() * 0.1f + deathProgress * 0.9f
        overlay = OverlayTexture.pack(OverlayTexture.u(flash), OverlayTexture.v(entity.hurtTime > 0))
        return null
    }

    override fun getOverlay(): Int = overlay
}
