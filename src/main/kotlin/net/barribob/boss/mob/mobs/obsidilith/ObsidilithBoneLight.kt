package net.barribob.boss.mob.mobs.obsidilith

import com.geckolib.cache.model.GeoBone
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.utils.ModColors
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector4f

class ObsidilithBoneLight(private val attack: Byte = 0) : IBoneLight, IRenderer<ObsidilithEntity> {
    override fun captureFor(entity: Entity): IBoneLight = ObsidilithBoneLight((entity as ObsidilithEntity).currentAttack)

    override fun getLightForBone(bone: GeoBone, packedLight: Int): Int =
        if (bone.name() == "middle_runes" && attack > 0) IBoneLight.fullbright else packedLight

    override fun getColorForBone(bone: GeoBone, rgbaColor: Vector4f): Vector4f {
        if (bone.name() != "middle_runes") return rgbaColor
        val color = obsidilithAttackColor(attack, Vec3(0.5, 0.5, 0.5))
        return Vector4f(color.x.toFloat(), color.y.toFloat(), color.z.toFloat(), 1f)
    }

    override fun extractRenderTask(entity: ObsidilithEntity, partialTicks: Float): EntityRenderTask? = null
}

internal fun obsidilithAttackColor(attack: Byte, fallback: Vec3): Vec3 = when (attack) {
    ObsidilithUtils.burstAttackStatus -> ModColors.ORANGE
    ObsidilithUtils.waveAttackStatus -> ModColors.RED
    ObsidilithUtils.spikeAttackStatus -> ModColors.COMET_BLUE
    ObsidilithUtils.anvilAttackStatus -> ModColors.ENDER_PURPLE
    ObsidilithUtils.pillarDefenseStatus -> ModColors.WHITE
    else -> fallback
}
