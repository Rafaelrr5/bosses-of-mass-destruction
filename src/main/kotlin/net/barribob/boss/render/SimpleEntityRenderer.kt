package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.core.BlockPos
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.Entity

class SimpleEntityRenderer<T : Entity>(
    renderManager: EntityRendererProvider.Context,
    private val renderer: IRenderer<T>,
    private val textureProvider: ITextureProvider<T>,
    private val brightness: IRenderLight<T>? = null,
) : EntityRenderer<T, SimpleEntityRenderer.State>(renderManager) {
    class State : EntityRenderState() {
        var task: EntityRenderTask? = null
    }

    override fun createRenderState(): State = State()

    override fun extractRenderState(entity: T, state: State, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.task = renderer.extractRenderTask(entity, partialTicks)
    }

    override fun submit(state: State, matrices: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
        state.task?.submit(matrices, collector, camera, state.lightCoords)
        super.submit(state, matrices, collector, camera)
    }

    fun getTexture(entity: T): Identifier = textureProvider.getTexture(entity)

    override fun getBlockLightLevel(entity: T, blockPos: BlockPos): Int =
        brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLightLevel(entity, blockPos)
}
