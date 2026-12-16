package net.barribob.boss.block

import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.FlowerBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.effect.MobEffects
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level

class VoidLilyBlock(
    private val factory: FabricBlockEntityTypeBuilder.Factory<VoidLilyBlockEntity>,
    settings: Properties
) : FlowerBlock(MobEffects.GLOWING, 0f, settings), EntityBlock {
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity = factory.create(pos, state)
    override fun <T : BlockEntity> getTicker(
        world: Level,
        state: BlockState,
        type: BlockEntityType<T>
    ): BlockEntityTicker<T> = BlockEntityTicker { tickerWorld, pos, tickerState, blockEntity ->
        if (blockEntity is VoidLilyBlockEntity) VoidLilyBlockEntity.tick(
            tickerWorld,
            pos,
            tickerState,
            blockEntity
        )
    }

}