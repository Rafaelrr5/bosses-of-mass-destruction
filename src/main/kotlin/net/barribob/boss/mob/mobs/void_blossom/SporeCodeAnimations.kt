package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.barribob.boss.projectile.SporeBallProjectile
import net.minecraft.util.Mth
import com.geckolib.renderer.base.BoneSnapshots

class SporeCodeAnimations : ICodeAnimations<SporeBallProjectile> {
    override fun extract(animatable: SporeBallProjectile, partialTicks: Float): (BoneSnapshots) -> Unit {
        val pitch = if(animatable.impacted) animatable.xRot else Mth.rotLerp(partialTicks, animatable.xRot - 5, animatable.xRot)

        return { snapshots ->
            snapshots.ifPresent("root1") { it.setRotX(Math.toRadians(pitch.toDouble()).toFloat()) }
        }
    }
}