package net.barribob.boss.projectile.comet

import com.geckolib.renderer.base.BoneSnapshots
import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.minecraft.util.Mth

class CometCodeAnimations : ICodeAnimations<CometProjectile> {
    override fun extract(animatable: CometProjectile, partialTicks: Float): (BoneSnapshots) -> Unit {
        val pitch = animatable.xRot
        val rotation = Math.toRadians(Mth.rotLerp(partialTicks, pitch - 5f, pitch).toDouble()).toFloat()
        return { snapshots -> snapshots.ifPresent("root1") { it.setRotX(rotation) } }
    }
}
