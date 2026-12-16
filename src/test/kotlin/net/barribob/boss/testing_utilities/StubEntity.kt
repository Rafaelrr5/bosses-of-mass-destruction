package net.barribob.boss.testing_utilities

import net.barribob.boss.mob.utils.IEntity
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.world.phys.Vec3

class StubEntity(private val velocity: Vec3 = Vec3.ZERO, private val position: Vec3 = Vec3.ZERO) : IEntity {
    override fun getVel(): Vec3 = velocity
    override fun getPos(): Vec3 = position
    override fun getEyePos(): Vec3 = position
    override fun getRotationVector(): Vec3 = VecUtils.unit
    override fun getAge(): Int = 0
    override fun isAlive(): Boolean = true
    override fun target(): IEntity? = null
}