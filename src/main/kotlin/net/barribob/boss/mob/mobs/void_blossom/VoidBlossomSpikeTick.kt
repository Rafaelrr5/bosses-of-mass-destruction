package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.mob.utils.IEntityTick
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.AABB
import kotlin.math.pow

class VoidBlossomSpikeTick(private val entity: VoidBlossomEntity) : IEntityTick<ServerLevel>{
    override fun tick(world: ServerLevel) {
        val spikeHitbox = AABB(entity.pos, entity.pos).inflate(3.0, 3.0, 3.0).offset(0.0, 1.5, 0.0)
        val targets = world.getEntitiesOfClass(LivingEntity::class.java, spikeHitbox) { it != entity }
        for(target in targets) {
            val damage = entity.getAttributeValue(Attributes.GENERIC_ATTACK_DAMAGE).toFloat()
            if(target.pos.squaredDistanceTo(entity.pos) < 3.0.pow(2)) {
                target.hurtClient(entity.world.damageSources.thorns(entity), damage)
            }
        }
    }
}