package net.barribob.boss.render

import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.Entity
import net.minecraft.resources.Identifier
import net.minecraft.core.BlockPos

class SimpleEntityRenderer<T : Entity>(
    renderManager: EntityRendererProvider.Context,
    private val renderer: IRenderer<T>,
    private val textureProvider: ITextureProvider<T>,
    private val brightness: IRenderLight<T>? = null,
) : EntityRenderer<T>(renderManager) {
    override fun render(
        entity: T,
        yaw: Float,
        tickDelta: Float,
        matrices: PoseStack,
        vertexConsumers: MultiBufferSource,
        light: Int,
    ) {
        renderer.render(entity, yaw, tickDelta, matrices, vertexConsumers, light)
        super.submit(entity, yaw, tickDelta, matrices, vertexConsumers, light)
    }

    override fun getTexture(entity: T): Identifier = textureProvider.getTexture(entity)

    override fun getBlockLight(entity: T, blockPos: BlockPos): Int =
        brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLightLevel(entity, blockPos)
}