package net.barribob.boss.render

import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

class LerpedPosRenderer<T : Entity>(val callback: (Vec3) -> Unit) : IRenderer<T> {
    override fun extractRenderTask(entity: T, partialTicks: Float): EntityRenderTask? {
        val t = partialTicks.toDouble()
        callback(Vec3(Mth.lerp(t, entity.xo, entity.x), Mth.lerp(t, entity.yo, entity.y), Mth.lerp(t, entity.zo, entity.z)))
        return null
    }
}
