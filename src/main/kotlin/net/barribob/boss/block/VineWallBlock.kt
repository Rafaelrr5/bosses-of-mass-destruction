package net.barribob.boss.block

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.IronBarsBlock
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource

class VineWallBlock(settings: properties()?) : IronBarsBlock(settings) {
    override fun scheduledTick(state: BlockState?, world: ServerLevel, pos: BlockPos, random: RandomSource?) {
        world.destroyBlock(pos, false)
    }
}