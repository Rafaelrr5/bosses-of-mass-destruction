package net.barribob.boss.mob.mobs.gauntlet

import com.geckolib.model.GeoModel
import net.barribob.boss.Mod
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.IRendererWithModel
import net.barribob.boss.render.ModelRenderTask
import net.barribob.boss.render.submitModelGeometry
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.ARGB
import net.minecraft.util.Mth

class GauntletEnergyRenderer(val geoModel: GeoModel<GauntletEntity>, val context: EntityRendererProvider.Context) :
    IRendererWithModel<GauntletEntity>, IRenderer<GauntletEntity> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")

    override fun extractRenderTask(entity: GauntletEntity, partialTicks: Float): EntityRenderTask? = null

    override fun extractModelRenderTask(entity: GauntletEntity, partialTicks: Float): ModelRenderTask? {
        val renderAlpha = entity.energyShieldHandler.getRenderAlpha()
        if (renderAlpha == 0f) return null
        val lerpedAlpha = Mth.lerp(partialTicks, renderAlpha - 0.1f, renderAlpha).coerceIn(0f, 1f)
        val color = ARGB.colorFromFloat(lerpedAlpha, 0.8f * lerpedAlpha, 0.2f * lerpedAlpha, 0.2f * lerpedAlpha)
        val offset = (entity.tickCount + partialTicks) * 0.01f
        return ModelRenderTask { pass, collector ->
            submitModelGeometry(pass, collector, RenderTypes.energySwirl(armorTexture, offset, offset),
                light = IBoneLight.fullbright, overlay = OverlayTexture.NO_OVERLAY, color = color,
                shellScaleXZ = 1.1f, shellScaleY = 1.05f)
        }
    }
}
