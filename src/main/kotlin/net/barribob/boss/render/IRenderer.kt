package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.world.entity.Entity

fun interface IRenderer<T : Entity> {
    fun extractRenderTask(entity: T, partialTicks: Float): EntityRenderTask?
}

/** Geometry work captured while the source entity is still available. */
fun interface EntityRenderTask {
    fun submit(matrices: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState, light: Int)
}
