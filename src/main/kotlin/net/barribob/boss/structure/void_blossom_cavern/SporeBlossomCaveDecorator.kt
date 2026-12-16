package net.barribob.boss.structure.void_blossom_cavern

import com.mojang.datafixers.util.Pair
import net.barribob.boss.structure.util.IStructurePiece
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.core.Holder
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource
import net.minecraft.world.level.WorldGenLevel
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.levelgen.placement.CountPlacement
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement
import net.minecraft.world.level.levelgen.placement.OffsetPlacement
import net.minecraft.world.level.levelgen.placement.InSquarePlacement
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider
import net.minecraft.world.level.levelgen.VerticalAnchor
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature
import net.minecraft.world.level.levelgen.placement.PlacedFeature

class SporeBlossomCaveDecorator(private val bottomOfWorld: Int, private val random: RandomSource) : ICaveDecorator {
    private val sporeBlossomPositions = mutableListOf<BlockPos>()
    private val sporeBlossom = SimpleBlockFeature(SimpleStateProvider(Blocks.SPORE_BLOSSOM.defaultBlockState()))
    private val placedFeature = PlacedFeature(
        Holder.direct(sporeBlossom), listOf(
                CountPlacement.of(25),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(256)),
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                OffsetPlacement.of(Direction.DOWN),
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
            if (boundingBox.isInside(sporePos)) {
                placedFeature.place(world, chunkGenerator, random, sporePos)
            }
        }
    }
}