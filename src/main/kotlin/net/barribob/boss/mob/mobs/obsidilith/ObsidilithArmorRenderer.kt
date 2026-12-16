package net.barribob.boss.mob.mobs.obsidilith

import net.barribob.boss.Mod
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.IRendererWithModel
import net.barribob.boss.utils.ModColors
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.util.FastColor
import software.bernie.geckolib.cache.`object`.BakedGeoModel
import software.bernie.geckolib.cache.`object`.GeoCube
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoEntityRenderer
import java.awt.Color
import kotlin.random.Random

class ObsidilithArmorRenderer(val geoModel: GeoModel<ObsidilithEntity>, val context: EntityRendererProvider.Context) : IRendererWithModel, IRenderer<ObsidilithEntity> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")
    private var geoModelProvider: RenderHelper? = null 

    private var energyBuffer: VertexConsumer? = null
    private var entity: ObsidilithEntity? = null
    private var layer: RenderType? = null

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
        val entity = entity ?: return
        val renderType = layer ?: return
        if (entity.isShielded()) {

            val color = when (entity.currentAttack) {
                ObsidilithUtils.burstAttackStatus -> ModColors.ORANGE
                ObsidilithUtils.waveAttackStatus -> ModColors.RED
                ObsidilithUtils.spikeAttackStatus -> ModColors.COMET_BLUE
                ObsidilithUtils.anvilAttackStatus -> ModColors.ENDER_PURPLE
                ObsidilithUtils.pillarDefenseStatus -> ModColors.WHITE
                else -> ModColors.WHITE
            }.add(VecUtils.unit).normalize().multiply(0.6)
            val c = FastColor.ARGB32.colorFromFloat(1.0f, color.x.toFloat(), color.y.toFloat(), color.z.toFloat())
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
                c
            )
        }
    }

    override fun render(
        entity: ObsidilithEntity,
        yaw: Float,
        partialTicks: Float,
        matrices: PoseStack,
        vertexConsumers: MultiBufferSource,
        light: Int
    ) {
        val renderAge: Float = entity.tickCount + partialTicks
        val textureOffset = renderAge * Random.nextFloat()
        if (geoModelProvider == null) 
            geoModelProvider = RenderHelper(entity, geoModel, context)
        this.entity = entity
        layer = RenderType.energySwirl(armorTexture, textureOffset, textureOffset)
    }

    private class RenderHelper(val entity: ObsidilithEntity, parentModel: GeoModel<ObsidilithEntity>, context: EntityRendererProvider.Context) : GeoEntityRenderer<ObsidilithEntity>(context, parentModel) {
        override fun renderCube(matrixStack: PoseStack, cube: GeoCube?, buffer: VertexConsumer?, packedLight: Int, packedOverlay: Int, colour: Int) {
            matrixStack.pushPose()
            matrixStack.scale(1.08f, 1.05f, 1.08f)
            super.renderCube(matrixStack, cube, buffer, IBoneLight.fullbright, packedOverlay, colour)
            matrixStack.popPose()
        }
        
        override fun getAnimatable(): ObsidilithEntity = entity
    }
}