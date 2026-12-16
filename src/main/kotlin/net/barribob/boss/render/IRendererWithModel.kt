package net.barribob.boss.render

import net.minecraft.client.renderer.MultiBufferSource
import com.mojang.blaze3d.vertex.PoseStack
import software.bernie.geckolib.cache.`object`.BakedGeoModel

interface IRendererWithModel {
    fun render(
        model: BakedGeoModel,
        partialTicks: Float,
        matrixStackIn: PoseStack,
        renderTypeBuffer: MultiBufferSource?,
        packedLightIn: Int,
        packedOverlayIn: Int,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float
    )
}