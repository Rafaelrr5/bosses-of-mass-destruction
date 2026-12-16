package net.barribob.boss.projectile

import net.barribob.boss.Mod
import net.barribob.boss.mob.Entities
import net.barribob.boss.projectile.util.ExemptEntities
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.level.Level
import net.minecraft.server.level.ServerLevel

class MagicMissileProjectile : BaseThrownItemEntity {
    private var entityHit: ((LivingEntity) -> Unit)? = null

    constructor(entityType: EntityType<out ThrowableItemProjectile>, world: Level) : super(entityType, world)

    constructor(livingEntity: LivingEntity, world: Level, entityHit: (LivingEntity) -> Unit, exemptEntities: List<EntityType<*>>) : super(
        Entities.MAGIC_MISSILE,
        livingEntity,
        world,
        ExemptEntities(exemptEntities)
    ) {
        this.entityHit = entityHit
    }

    override fun entityHit(entityHitResult: EntityHitResult) {
        val entity = entityHitResult.entity
        val world = level() as? ServerLevel ?: return
        val owner = getOwner()
        if (owner is LivingEntity) {
            entity.hurtServer(
                world,
                world.damageSources().thrown(this, owner),
                owner.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat()
            )
            if (entity is LivingEntity) {
                entityHit?.let { it(entity ) }
            }
        }
        discard()
    }

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        super.onHitBlock(blockHitResult)
        playSound(Mod.sounds.blueFireballLand, 1.0f, 1.0f)
        discard()
    }
}