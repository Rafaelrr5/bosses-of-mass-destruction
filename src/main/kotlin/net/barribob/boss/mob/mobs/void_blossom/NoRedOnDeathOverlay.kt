package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IOverlayOverride
import net.barribob.boss.render.IRenderer
import net.minecraft.client.renderer.texture.OverlayTexture

class NoRedOnDeathOverlay : IRenderer<VoidBlossomEntity>, IOverlayOverride {
    private var overlay = OverlayTexture.NO_OVERLAY

    override fun extractRenderTask(entity: VoidBlossomEntity, partialTicks: Float): EntityRenderTask? {
        overlay = OverlayTexture.pack(OverlayTexture.u(0f), OverlayTexture.v(entity.hurtTime > 0 && !entity.isDeadOrDying))
        return null
    }

    override fun getOverlay(): Int = overlay
}
