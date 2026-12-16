package net.barribob.boss.render

import com.geckolib.renderer.base.RenderPassInfo
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.minecraft.world.entity.Entity

fun interface IRendererWithModel<T : Entity> {
    fun extractModelRenderTask(entity: T, partialTicks: Float): ModelRenderTask?
}

fun interface ModelRenderTask {
    fun submit(info: RenderPassInfo<*>, collector: OrderedSubmitNodeCollector)
}
