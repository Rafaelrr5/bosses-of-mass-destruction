package net.barribob.boss.mob.mobs.gauntlet

import com.geckolib.renderer.base.BoneSnapshots
import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.minecraft.util.Mth

class GauntletCodeAnimations : ICodeAnimations<GauntletEntity> {
    override fun extract(animatable: GauntletEntity, partialTicks: Float): (BoneSnapshots) -> Unit {
        val headPitch = Mth.lerp(partialTicks, animatable.xRotO, animatable.xRot)
        val radians = -Math.toRadians(headPitch.toDouble()).toFloat()
        return { bones -> bones.ifPresent("codeRoot") { it.setRotX(radians) } }
    }
}
