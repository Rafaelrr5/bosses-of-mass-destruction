package net.barribob.boss.mob.mobs.obsidilith

import com.geckolib.model.GeoModel
import net.barribob.boss.Mod
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.IRendererWithModel
import net.barribob.boss.render.ModelRenderTask
import net.barribob.boss.render.submitModelGeometry
import net.barribob.boss.utils.ModColors
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.ARGB
import kotlin.random.Random

class ObsidilithArmorRenderer(val geoModel: GeoModel<ObsidilithEntity>, val context: EntityRendererProvider.Context) :
    IRendererWithModel<ObsidilithEntity>, IRenderer<ObsidilithEntity> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")

    override fun extractRenderTask(entity: ObsidilithEntity, partialTicks: Float): EntityRenderTask? = null

    override fun extractModelRenderTask(entity: ObsidilithEntity, partialTicks: Float): ModelRenderTask? {
        if (!entity.isShielded()) return null
        val color = obsidilithAttackColor(entity.currentAttack, ModColors.WHITE).add(VecUtils.unit).normalize().scale(0.6)
        val tint = ARGB.colorFromFloat(1f, color.x.toFloat(), color.y.toFloat(), color.z.toFloat())
        val offset = (entity.tickCount + partialTicks) * Random.nextFloat()
        return ModelRenderTask { pass, collector ->
            submitModelGeometry(pass, collector, RenderTypes.energySwirl(armorTexture, offset, offset),
                light = IBoneLight.fullbright, overlay = OverlayTexture.NO_OVERLAY, color = tint,
                shellScaleXZ = 1.08f, shellScaleY = 1.05f)
        }
    }
}
