package net.barribob.boss.mob.spawn

import net.barribob.maelstrom.general.io.ILogger
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.util.ProblemReporter
import net.minecraft.world.level.storage.TagValueInput
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level

class CompoundTagEntityProvider(private val tag: CompoundTag, val world: Level, private val logger: ILogger): IEntityProvider {
    override fun getEntity(): Entity? {
        val input = TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), tag)
        val entity = EntityType.loadEntityRecursive(input, world, EntitySpawnReason.MOB_SUMMONED) { it }

        if(entity == null) {
            logger.warn("Failed to create entity from tag: $tag")
            return null
        }

        return entity
    }

}