package net.barribob.boss.cardinalComponents

import net.barribob.maelstrom.general.event.EventScheduler
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.HolderLookup
import net.minecraft.world.level.Level

class WorldEventScheduler(val world: Level): IWorldEventSchedulerComponent {
    private val eventScheduler = EventScheduler()

    override fun get(): EventScheduler = eventScheduler
    override fun readFromNbt(tag: CompoundTag, registryLookup: HolderLookup.Provider) {
    }

    override fun writeToNbt(tag: CompoundTag, registryLookup: HolderLookup.Provider) {
    }

    override fun serverTick() {
        eventScheduler.updateEvents()
    }

    // No persistence for world event scheduler
    override fun clientTick() {
        eventScheduler.updateEvents()
    }
}