package net.barribob.boss.block

import net.barribob.boss.mob.Entities
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level

class ObsidilithRuneBlock(settings: Settings) : Block(settings) {
    private fun linkToEntities(world: ServerLevel, pos: BlockPos) {
        world.getEntities(Entities.OBSIDILITH, AABB(pos).expand(15.0, 40.0, 15.0)) { true }.forEach {
            it.addActivePillar(pos)
        }
    }

    override fun scheduledTick(state: BlockState, world: ServerLevel, pos: BlockPos, random: RandomSource) {
        linkToEntities(world, pos)
    }

    override fun onPlace(
        state: BlockState,
        world: Level,
        pos: BlockPos,
        oldState: BlockState,
        notify: Boolean
    ) {
        world.scheduleBlockTick(pos, this, 10)
    }
}