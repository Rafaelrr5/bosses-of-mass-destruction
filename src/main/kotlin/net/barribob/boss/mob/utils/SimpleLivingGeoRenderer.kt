package net.barribob.boss.mob.utils

import net.barribob.boss.render.*
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.Entity
import net.minecraft.core.BlockPos
import net.minecraft.util.FastColor
import org.joml.Vector4f
import com.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.cache.`object`.GeoBone
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoEntityRenderer

class SimpleLivingGeoRenderer<T>(
    renderManager: EntityRendererProvider.Context?,
    modelProvider: GeoModel<T>,
    private val brightness: IRenderLight<T>? = null,
    private val iBoneLight: IBoneLight? = null,
    private val renderer: IRenderer<T>? = null,
    private val renderWithModel: IRendererWithModel? = null,
    private val overlayOverride: IOverlayOverride? = null,
    private val deathRotation: Boolean = true
    ) : GeoEntityRenderer<T>(renderManager, modelProvider) where T : GeoAnimatable, T : Entity {

    override fun getBlockLight(entity: T, blockPos: BlockPos): Int {
        return brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLight(entity, blockPos)
    }

    override fun renderRecursively(
        poseStack: PoseStack?,
        animatable: T,
        bone: GeoBone,
        renderType: RenderType?,
        bufferSource: MultiBufferSource?,
        buffer: VertexConsumer?,
        isReRender: Boolean,
        partialTick: Float,
        packedLightIn: Int,
        packedOverlay: Int,
        colour: Int
    ) {
        val packedLight = iBoneLight?.getLightForBone(bone, packedLightIn) ?: packedLightIn
        val r = FastColor.ARGB32.getRed(colour)
        val g = FastColor.ARGB32.getGreen(colour)
        val b = FastColor.ARGB32.getBlue(colour)
        val a = FastColor.ARGB32.getAlpha(colour)
        val color = Vector4f(r.toFloat(), g.toFloat(), b.toFloat(), a.toFloat()).mul(1 / 255f)
        val newColor = (iBoneLight?.getColorForBone(bone, color) ?: color).mul(255f)
        super.renderRecursively(
            poseStack,
            animatable,
            bone,
            renderType,
            bufferSource,
            buffer,
            isReRender,
            partialTick,
            packedLight,
            packedOverlay,
            FastColor.ARGB32.color(newColor.w.toInt(), newColor.x.toInt(), newColor.y.toInt(), newColor.z.toInt())
        )
    }

    override fun render(
        entity: T,
        yaw: Float,
        tickDelta: Float,
        matrices: PoseStack,
        vertexConsumers: MultiBufferSource,
        light: Int,
    ) {
        renderer?.render(entity, yaw, tickDelta, matrices, vertexConsumers, light)
        matrices.pushPose()
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light)
        matrices.popPose()
    }

    override fun actuallyRender(
        poseStack: PoseStack,
        animatable: T,
        model: BakedGeoModel,
        renderType: RenderType?,
        bufferSource: MultiBufferSource?,
        buffer: VertexConsumer?,
        isReRender: Boolean,
        partialTick: Float,
        packedLight: Int,
        packedOverlay: Int,
        colour: Int
    ) {
        super.actuallyRender(
            poseStack,
            animatable,
            model,
            renderType,
            bufferSource,
            buffer,
            isReRender,
            partialTick,
            packedLight,
            packedOverlay,
            colour
        )
        val packetOverlay = overlayOverride?.getOverlay() ?: packedOverlay
        renderWithModel?.render(model, partialTick, poseStack, bufferSource, packedLight, packetOverlay, FastColor.ARGB32.getRed(colour).toFloat(), FastColor.ARGB32.getGreen(colour).toFloat(), FastColor.ARGB32.getBlue(colour).toFloat(), FastColor.ARGB32.getAlpha(colour).toFloat())
    }

    override fun getPackedOverlay(animatable: T, u: Float, partialTick: Float): Int {
        return overlayOverride?.getOverlay() ?: super.getPackedOverlay(animatable, u, partialTick)
    }

    override fun getDeathMaxRotation(entityLivingBaseIn: T): Float = if(deathRotation) 90f else 0f
}