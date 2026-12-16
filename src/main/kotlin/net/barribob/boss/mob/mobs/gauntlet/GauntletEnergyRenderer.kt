package net.barribob.boss.mob.mobs.gauntlet

import net.barribob.boss.Mod
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.IRendererWithModel
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.cache.`object`.GeoCube
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoEntityRenderer

class GauntletEnergyRenderer(val geoModel: GeoModel<GauntletEntity>,  val context: EntityRendererProvider.Context) : IRendererWithModel,
    IRenderer<GauntletEntity> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")
    private var geoModelProvider: RenderHelper? = null 

    private var energyBuffer: VertexConsumer? = null
    private var gauntletEntity: GauntletEntity? = null
    private var layer: RenderType? = null

    override fun render(
        entity: GauntletEntity,
        yaw: Float,
        partialTicks: Float,
        matrices: PoseStack,
        vertexConsumers: MultiBufferSource,
        light: Int
    ) {
        val renderAge: Float = entity.tickCount + partialTicks
        val textureOffset = renderAge * 0.01f
        if (geoModelProvider == null)
            geoModelProvider = RenderHelper(entity, geoModel, context)
        gauntletEntity = entity
        layer = RenderType.energySwirl(armorTexture, textureOffset, textureOffset)
    }

    override fun render(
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
    ) {
        energyBuffer = renderTypeBuffer?.getBuffer(layer)
        val buffer = energyBuffer ?: return
        val entity = gauntletEntity ?: return
        val renderType = layer ?: return
        val renderAlpha = entity.energyShieldHandler.getRenderAlpha()
        if(renderAlpha == 0f) return
        val lerpedAlpha = Mth.lerp(partialTicks, renderAlpha - 0.1f, renderAlpha)
        val color = FastColor.ARGB32.colorFromFloat(
            lerpedAlpha,
            0.8f * lerpedAlpha,
            0.2f * lerpedAlpha,
            0.2f * lerpedAlpha)
        geoModelProvider?.actuallyRender(
            matrixStackIn,
            entity,
            model,
            renderType,
            renderTypeBuffer,
            buffer,
            false,
            partialTicks,
            packedLightIn,
            OverlayTexture.DEFAULT_UV,
            color
        )
    }

    private class RenderHelper(val gauntletEntity: GauntletEntity, parentModel: GeoModel<GauntletEntity>, context: EntityRendererProvider.Context) : GeoEntityRenderer<GauntletEntity>(context, parentModel) {
        override fun renderCube(matrixStack: PoseStack, cube: GeoCube?, buffer: VertexConsumer?, packedLight: Int, packedOverlay: Int, colour: Int) {
            matrixStack.pushPose()
            matrixStack.scale(1.1f, 1.05f, 1.1f)
            super.renderCube(matrixStack, cube, buffer, IBoneLight.fullbright, packedOverlay, colour)
            matrixStack.popPose()
        }

    override fun getAnimatable(): GauntletEntity = gauntletEntity
    }
}