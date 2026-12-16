package net.barribob.boss.render

import net.minecraft.world.entity.Entity
import java.util.function.Predicate

class ConditionalRenderer<T : Entity>(private val predicate: Predicate<T>, private val renderer: IRenderer<T>) : IRenderer<T> {
    override fun extractRenderTask(entity: T, partialTicks: Float): EntityRenderTask? =
        if (predicate.test(entity)) renderer.extractRenderTask(entity, partialTicks) else null
}
