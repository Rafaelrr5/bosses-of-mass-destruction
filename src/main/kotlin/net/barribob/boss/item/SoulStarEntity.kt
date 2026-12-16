package net.barribob.boss.item

import net.barribob.boss.Mod
import net.barribob.boss.cardinalComponents.ModComponents
import net.barribob.boss.mob.Entities
import net.barribob.boss.mob.mobs.lich.LichUtils
import net.barribob.boss.particle.ClientParticleBuilder
import net.barribob.boss.particle.Particles
import net.barribob.maelstrom.general.event.Event
import net.barribob.maelstrom.static_utilities.RandomUtils
import net.barribob.maelstrom.static_utilities.VecUtils
import net.barribob.maelstrom.static_utilities.rotateVector
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.projectile.EyeOfEnder
import net.minecraft.world.entity.projectile.ItemSupplier

/**
 * Sourced from [EyeOfEnder]
 */
class SoulStarEntity(entityType: EntityType<out SoulStarEntity>, world: Level) :
    Entity(entityType, world), ItemSupplier {
    private var targetX = 0.0
    private var targetY = 0.0
    private var targetZ = 0.0

    constructor(world: Level, x: Double, y: Double, z: Double) : this(Entities.SOUL_STAR, world) {
        absSnapTo(x, y, z)
    }

    fun setItem(stack: ItemStack) {
        if (stack.isEmpty) {
            this.getEntityData().set(ITEM, ItemStack(Mod.items.soulStar));
        } else {
            this.getEntityData().set(ITEM, stack.copyWithCount(1));
        }
    }

    private fun getTrackedItem(): ItemStack = getEntityData().get(ITEM)

    override fun getItem(): ItemStack {
        val itemStack = getTrackedItem()
        return if (itemStack.isEmpty) ItemStack(Mod.items.soulStar) else itemStack
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        builder.define(ITEM, ItemStack.EMPTY)
    }

    @Environment(EnvType.CLIENT)
    override fun shouldRenderAtSqrDistance(distance: Double): Boolean {
        var d = this.boundingBox.size * 4.0
        if (java.lang.Double.isNaN(d)) {
            d = 4.0
        }
        d *= 64.0
        return distance < d * d
    }

    /**
     * @param pos the block the eye of ender is drawn towards
     */
    fun initTargetPos(pos: BlockPos) {
        val d = pos.x.toDouble()
        val e = pos.z.toDouble()
        val f = d - this.x
        val g = e - this.z
        val h = sqrt(f * f + g * g)
        targetX = this.x + f / h * 12.0
        targetZ = this.z + g / h * 12.0
        targetY = this.y + 8.0
    }

    @Environment(EnvType.CLIENT)
    override fun lerpMotion(movement: Vec3) {
        val x = movement.x
        val y = movement.y
        val z = movement.z
        this.setDeltaMovement(movement)
        if (xRotO == 0.0f && yRotO == 0.0f) {
            val f = sqrt(x * x + z * z)
            yRot = (Mth.atan2(x, z) * 57.2957763671875).toFloat()
            xRot = (Mth.atan2(y, f) * 57.2957763671875).toFloat()
            yRotO = yRot
            xRotO = xRot
        }
    }

    override fun tick() {
        if(level().isClientSide && tickCount == 1) {
            val rotationOffset = random.nextDouble() * 360
            ModComponents.getWorldEventScheduler(level())
                .addEvent(Event({ true }, { spawnTrailParticles(rotationOffset) }, { isRemoved }))
        }

        super.tick()
        var vec3d = deltaMovement
        val d = this.x + vec3d.x
        val e = this.y + vec3d.y
        val f = this.z + vec3d.z
        val g = vec3d.horizontalDistance()
        xRot = updateRotation(
            xRotO, (Mth.atan2(
                vec3d.y,
                g
            ) * 57.2957763671875).toFloat()
        )
        yRot = updateRotation(
            yRotO,
            (Mth.atan2(vec3d.x, vec3d.z) * 57.2957763671875).toFloat()
        )
        if (!level().isClientSide) {
            val xd = targetX - d
            val zd = targetZ - f
            val distance = sqrt(xd * xd + zd * zd).toFloat()
            val k = Mth.atan2(zd, xd).toFloat()
            var l = Mth.lerp(0.0025, g, distance.toDouble())
            var m = vec3d.y
            if (distance < 1.0f) {
                l *= 0.8
                m *= 0.8

                playSound(Mod.sounds.soulStar, 1.0f, 1.0f)
                discard()
                level().addFreshEntity(ItemEntity(level(), this.x, this.y, this.z, this.item))
            }
            val n = if (this.y < targetY) 1 else -1
            vec3d = Vec3(
                cos(k.toDouble()) * l, m + (n.toDouble() - m) * 0.014999999664723873, sin(
                    k.toDouble()
                ) * l
            )
            deltaMovement = vec3d

            absSnapTo(d, e, f)
        } else {
            setPos(d, e, f)
        }

        spawnParticles(d, vec3d, e, f)
    }

    private val particleBuilder = ClientParticleBuilder(Particles.SPARKLES)
        .color(LichUtils.blueColorFade)
        .age{RandomUtils.range(80, 100)}
        .colorVariation(0.3)
        .scale { 0.05f - (it * 0.025f) }
        .brightness(Particles.FULL_BRIGHT)

    private fun spawnTrailParticles(rotationOffset: Double) {
        val look = deltaMovement
        val cross = look.cross(VecUtils.yAxis).normalize()
        val rotatedOffset = cross.rotateVector(look, rotationOffset + tickCount * 30.0).scale(0.25)
        val particlePos = position().add(rotatedOffset)
        particleBuilder.build(particlePos, deltaMovement.scale(0.1))
    }

    private fun spawnParticles(d: Double, vec3d: Vec3, e: Double, f: Double) {
        if (this.isInWater) {
            for (p in 0..3) {
                level().addParticle(
                    ParticleTypes.BUBBLE,
                    d - vec3d.x * 0.25,
                    e - vec3d.y * 0.25,
                    f - vec3d.z * 0.25,
                    vec3d.x,
                    vec3d.y,
                    vec3d.z
                )
            }
        }
    }

    override fun addAdditionalSaveData(output: ValueOutput) {
        output.store("Item", ItemStack.CODEC, item)
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        setItem(input.read("Item", ItemStack.CODEC).orElseGet { ItemStack(Mod.items.soulStar) })
    }

    override fun hurtServer(world: ServerLevel, source: DamageSource, damage: Float) = false

    override fun getLightLevelDependentMagicValue(): Float = 1.0f
    override fun isAttackable(): Boolean = false

    /**
     * [Projectile.updateRotation]
     */
    private fun updateRotation(f: Float, g: Float): Float {
        var f1 = f
        while (g - f1 < -180.0f) {
            f1 -= 360.0f
        }
        while (g - f1 >= 180.0f) {
            f1 += 360.0f
        }
        return Mth.lerp(0.2f, f1, g)
    }

    companion object {
        private val ITEM: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(SoulStarEntity::class.java, EntityDataSerializers.ITEM_STACK)
    }
}