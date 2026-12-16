package net.barribob.boss.mob.utils.animation

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.renderer.base.BoneSnapshots

fun interface ICodeAnimations<T> where T : GeoAnimatable {
    fun extract(animatable: T, partialTicks: Float): ((BoneSnapshots) -> Unit)?
}
