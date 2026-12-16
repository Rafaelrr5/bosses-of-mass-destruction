package net.barribob.boss.block

import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext

class LevitationBlock(private val factory: FabricBlockEntityTypeBuilder.Factory<LevitationBlockEntity>, settings: Properties) : BaseEntityBlock(settings) {
    override fun getShape(
        state: BlockState,
        world: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape = Shapes.or(bottomShape, tableShape)

    private val bottomShape = box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0)
    private val tableShape = box(2.0, 2.0, 2.0, 14.0, 14.0, 14.0)
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity = factory.create(pos, state)
    override fun getRenderShape(state: BlockState): RenderShape = RenderShape.MODEL

    override fun <T : BlockEntity> getTicker(
        world: Level,
        state: BlockState,
        type: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        return createTickerHelper(type, ModBlocks.levitationBlockEntityType, LevitationBlockEntity::tick)
    }
}