package net.barribob.boss.structure.void_blossom_cavern

import com.mojang.datafixers.util.Pair
import net.barribob.boss.structure.util.IStructurePiece
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.core.Holder
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.util.RandomSource
import net.minecraft.world.level.WorldGenLevel
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.levelgen.placement.CountPlacement
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement
import net.minecraft.world.level.levelgen.placement.InSquarePlacement
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider
import net.minecraft.data.worldgen.placement.PlacementUtils
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration
import net.minecraft.world.level.levelgen.placement.PlacedFeature

class SporeBlossomCaveDecorator(private val bottomOfWorld: Int, private val random: RandomSource) : ICaveDecorator {
    private val sporeBlossomPositions = mutableListOf<BlockPos>()
    private val sporeBlossom = ConfiguredFeature(Feature.SIMPLE_BLOCK, SimpleBlockConfiguration(SimpleStateProvider.of(Blocks.SPORE_BLOSSOM)))
    private val placedFeature = PlacedFeature(
        Holder.of(sporeBlossom), listOf(
                CountPlacement.of(25),
                InSquarePlacement.of(),
                PlacementUtils.BOTTOM_TO_120_RANGE,
                EnvironmentScanPlacement.of(Direction.UP, BlockPredicate.solid(), BlockPredicate.IS_AIR, 12),
                RandomOffsetPlacement.vertical(ConstantInt.create(-1)),
            ))
    override fun onBlockPlaced(pos: BlockPos, block: Block) {
        if (pos.y > 20 + bottomOfWorld && random.nextInt(20) == 0 && block != Blocks.AIR) {
            sporeBlossomPositions.add(pos)
        }
    }

    override fun generate(
        world: WorldGenLevel,
        chunkGenerator: ChunkGenerator,
        random: RandomSource,
        boundingBox: BoundingBox,
        pos: BlockPos,
        structurePiece: IStructurePiece
    ) {
        val spacedSporeBlossomPositions =
            sporeBlossomPositions.groupBy { Pair(it.x shr 3, it.z shr 3) }.map { it.value.first() }
        for (sporePos in spacedSporeBlossomPositions) {
            if (boundingBox.contains(sporePos)) {
                placedFeature.placeWithBiomeCheck(world, chunkGenerator, random, sporePos)
            }
        }
    }
}