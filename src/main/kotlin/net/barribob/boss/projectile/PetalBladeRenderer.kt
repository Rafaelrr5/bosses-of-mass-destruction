package net.barribob.boss.projectile

import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.utils.VanillaCopies
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import com.mojang.math.Axis


class PetalBladeRenderer(
    dispatcher: EntityRenderDispatcher,
    private val renderLayer: RenderType,
) : IRenderer<PetalBladeProjectile> {
    override fun extractRenderTask(entity: PetalBladeProjectile, partialTicks: Float): EntityRenderTask {
        val rotation = Axis.ZP.rotationDegrees(-entity.entityData.get(PetalBladeProjectile.renderRotation))
        return EntityRenderTask { matrices, collector, camera, light ->
            matrices.pushPose()
            matrices.scale(0.5f, 0.5f, 0.5f)
            VanillaCopies.renderBillboard(matrices, collector, light, camera, renderLayer, rotation)
            matrices.popPose()
        }
    }
}
