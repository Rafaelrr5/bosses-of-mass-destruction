package net.barribob.boss.render

import net.minecraft.world.entity.Entity

class CompositeRenderer<T : Entity>(vararg renderers: IRenderer<T>) : IRenderer<T> {
    var rendererList = renderers.toList()

    override fun extractRenderTask(entity: T, partialTicks: Float): EntityRenderTask? {
        val tasks = rendererList.mapNotNull { it.extractRenderTask(entity, partialTicks) }
        if (tasks.isEmpty()) return null
        return EntityRenderTask { matrices, collector, camera, light ->
            tasks.forEach { it.submit(matrices, collector, camera, light) }
        }
    }
}
