package net.barribob.boss.mob.mobs.void_blossom

import com.geckolib.cache.model.GeoBone
import net.barribob.boss.render.EntityRenderTask
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IRenderer
import net.barribob.maelstrom.static_utilities.MathUtils
import net.minecraft.world.entity.Entity
import org.joml.Vector4f

class VoidBlossomBoneLight : IBoneLight, IRenderer<VoidBlossomEntity> {
    private var colorMultiplier = 1f

    override fun getLightForBone(bone: GeoBone, packedLight: Int): Int {
        val name = bone.name()
        return if (name.contains("Spike") || name.contains("Thorn") || name.contains("FlowerCenter")) {
            IBoneLight.fullbright
        } else {
            packedLight
        }
    }

    override fun captureFor(entity: Entity): IBoneLight {
        val multiplier = colorMultiplier
        return object : IBoneLight {
            override fun getLightForBone(bone: GeoBone, packedLight: Int) =
                this@VoidBlossomBoneLight.getLightForBone(bone, packedLight)

            override fun getColorForBone(bone: GeoBone, rgbaColor: Vector4f): Vector4f =
                Vector4f(rgbaColor).mul(multiplier)
        }
    }

    override fun extractRenderTask(entity: VoidBlossomEntity, partialTicks: Float): EntityRenderTask? {
        colorMultiplier = if (entity.isDeadOrDying) {
            val deathProgress = MathUtils.ratioLerp(entity.deathTime.toFloat(), 0.5f, LightBlockRemover.deathMaxAge, partialTicks)
            1f - deathProgress * 0.5f
        } else {
            1f
        }
        return null
    }
}
