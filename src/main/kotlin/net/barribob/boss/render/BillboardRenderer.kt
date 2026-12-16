package net.barribob.boss.render

import net.barribob.boss.utils.VanillaCopies
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.world.entity.Entity

class BillboardRenderer<T : Entity>(
    dispatcher: EntityRenderDispatcher,
    private val renderLayer: RenderType,
    private val scale: (T) -> Float,
) : IRenderer<T> {
    override fun extractRenderTask(entity: T, partialTicks: Float): EntityRenderTask {
        val size = scale(entity)
        return EntityRenderTask { matrices, collector, camera, light ->
            matrices.pushPose()
            matrices.scale(size, size, size)
            VanillaCopies.renderBillboard(matrices, collector, light, camera, renderLayer)
            matrices.popPose()
        }
    }
}
