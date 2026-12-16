package net.barribob.boss.render

import org.joml.Vector4f
import com.geckolib.cache.model.GeoBone
import net.minecraft.world.entity.Entity

fun interface IBoneLight {
    fun getLightForBone(bone: GeoBone, packedLight: Int): Int
    fun getColorForBone(bone: GeoBone, rgbaColor: Vector4f): Vector4f = rgbaColor

    fun captureFor(entity: Entity): IBoneLight = this

    companion object {
        const val fullbright: Int = 15728880
    }
}