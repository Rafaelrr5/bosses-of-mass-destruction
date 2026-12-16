package net.barribob.boss.render

import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.Identifier
import net.minecraft.util.FastColor
import org.joml.Vector4f
import com.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.cache.`object`.GeoBone
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoBlockRenderer

class ModBlockEntityRenderer<T>(
    modelProvider: GeoModel<T>?,
    private val iBoneLight: IBoneLight? = null,
) : GeoBlockRenderer<T>(
    modelProvider
) where T : BlockEntity, T : GeoAnimatable {
    override fun getRenderType(animatable: T, texture: Identifier?, bufferSource: MultiBufferSource?, partialTick: Float): RenderType {
        return RenderType.entityCutoutNoCull(model.getTextureResource(animatable))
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
        packedLight: Int,
        packedOverlay: Int,
        colour: Int
    ) {
        val packedLight = iBoneLight?.getLightForBone(bone, packedLight) ?: packedLight
        val r = FastColor.ARGB32.getRed(colour)
        val g = FastColor.ARGB32.getGreen(colour)
        val b = FastColor.ARGB32.getBlue(colour)
        val a = FastColor.ARGB32.getAlpha(colour)
        val color = Vector4f(r.toFloat(), g.toFloat(), b.toFloat(), a.toFloat())
        val newColor = iBoneLight?.getColorForBone(bone, color) ?: color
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
}