package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.minecraft.util.Mth
import com.geckolib.renderer.base.BoneSnapshots

class VoidBlossomCodeAnimations : ICodeAnimations<VoidBlossomEntity> {
    override fun extract(animatable: VoidBlossomEntity, partialTicks: Float): (BoneSnapshots) -> Unit {
        val bodyYaw = Mth.rotLerp(partialTicks, animatable.yBodyRotO, animatable.yBodyRot)

        return { snapshots ->
            snapshots.ifPresent("Leaves") { it.setRotY(Math.toRadians(bodyYaw.toDouble()).toFloat()) }
            snapshots.ifPresent("Thorns") { it.setRotY(Math.toRadians(bodyYaw.toDouble()).toFloat()) }
            snapshots.ifPresent("Roots") { it.setRotY(Math.toRadians(bodyYaw.toDouble()).toFloat()) }
        }
    }
}