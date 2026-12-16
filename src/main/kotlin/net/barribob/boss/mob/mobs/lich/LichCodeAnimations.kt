package net.barribob.boss.mob.mobs.lich

import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.barribob.maelstrom.static_utilities.MathUtils
import net.minecraft.util.Mth
import com.geckolib.renderer.base.BoneSnapshots

class LichCodeAnimations : ICodeAnimations<LichEntity> {
    override fun extract(animatable: LichEntity, partialTicks: Float): (BoneSnapshots) -> Unit {
        val bodyYaw = Mth.rotLerp(partialTicks, animatable.yBodyRotO, animatable.yBodyRot)
        val headYaw = Mth.rotLerp(partialTicks, animatable.yHeadRotO, animatable.yHeadRot)

        val headPitch = Mth.lerp(partialTicks, animatable.xRotO, animatable.xRot)

        val velocity = MathUtils.lerpVec(partialTicks, animatable.velocityHistory.get(1), animatable.velocityHistory.get())

        val neutralPoseDegree = 30
        val maxDegreeVariation = 15
        val bodyPitch = (MathUtils.directionToPitch(velocity) * (maxDegreeVariation / 90.0)) + neutralPoseDegree

        val yaw = headYaw - bodyYaw
        val adjustedHeadPitch = headPitch - bodyPitch

        return { snapshots ->
            snapshots.ifPresent("code_root") { it.setRotX(-Math.toRadians(bodyPitch).toFloat()) }
            snapshots.ifPresent("headBase") { it.setRotX(-Math.toRadians(adjustedHeadPitch).toFloat()) }
            snapshots.ifPresent("headBase") { it.setRotY(Math.toRadians(yaw.toDouble()).toFloat()) }
        }
    }
}