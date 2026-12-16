package net.barribob.boss.block

import net.barribob.boss.Mod
import net.barribob.boss.mob.GeoModel
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.ModBlockEntityRenderer
import net.barribob.boss.utils.ModUtils
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap
import net.fabricmc.fabric.api.`object`.builder.v1.block.FabricBlockSettings
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.resources.Identifier

object ModBlocks {
    val obsidilithRune = ObsidilithRuneBlock(FabricBlockSettings.create().mapColor(MapColor.BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val voidBlossom = VoidBlossomBlock(FabricBlockSettings.create().mapColor(MapColor.BLACK).instabreak().noCollision().luminance { 11 }.sound(SoundType.SPORE_BLOSSOM))
    val vineWall = VineWallBlock(FabricBlockSettings.create().mapColor(MapColor.GREEN).sound(SoundType.WOOD).strength(2.0f, 6.0f))
    val obsidilithSummonBlock = ObsidilithSummonBlock(FabricBlockSettings.copy(Blocks.END_PORTAL_FRAME))
    val gauntletBlackstone = GauntletBlackstoneBlock(FabricBlockSettings.create().mapColor(MapColor.BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val sealedBlackstone = Block(FabricBlockSettings.copy(Blocks.BEDROCK))
    val chiseledStoneAltar = ChiseledStoneAltarBlock(
        FabricBlockSettings.copy(Blocks.BEDROCK)
            .luminance { if (it.get(BlockStateProperties.LIT)) 11 else 0 })

    var mobWardEntityType: BlockEntityType<ChunkCacheBlockEntity>? = null
    private val mobWardBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        ChunkCacheBlockEntity(mobWard, mobWardEntityType, pos, state)
    }
    val mobWard: MobWardBlock = MobWardBlock(mobWardBlockEntityFactory, FabricBlockSettings.create().mapColor(MapColor.BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .luminance { 15 }
        .strength(10.0F, 1200.0F))

    var monolithEntityType: BlockEntityType<ChunkCacheBlockEntity>? = null
    private val monolithBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        ChunkCacheBlockEntity(monolithBlock, monolithEntityType, pos, state)
    }
    val monolithBlock: MonolithBlock = MonolithBlock(monolithBlockEntityFactory, FabricBlockSettings.create().mapColor(MapColor.BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .luminance { 4 }
        .strength(10.0F, 1200.0F))

    var levitationBlockEntityType: BlockEntityType<LevitationBlockEntity>? = null
    private val levitationBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        LevitationBlockEntity(levitationBlock, levitationBlockEntityType, pos, state)
    }
    val levitationBlock: LevitationBlock = LevitationBlock(levitationBlockEntityFactory, FabricBlockSettings.create().mapColor(MapColor.BLUE).requiresCorrectToolForDrops()
        .noOcclusion()
        .luminance { 4 }
        .strength(10.0F, 1200.0F))

    var voidBlossomSummonBlockEntityType: BlockEntityType<VoidBlossomSummonBlockEntity>? = null
    private val voidBlossomSummonBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        VoidBlossomSummonBlockEntity(voidBlossomSummonBlockEntityType, pos, state)
    }
    val voidBlossomSummonBlock = VoidBlossomSummonBlock(voidBlossomSummonBlockEntityFactory, FabricBlockSettings.copy(Blocks.BEDROCK))

    var voidLilyBlockEntityType: BlockEntityType<VoidLilyBlockEntity>? = null
    private val voidLilyBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        VoidLilyBlockEntity(voidLilyBlockEntityType, pos, state)
    }
    private val voidLilyBlock = VoidLilyBlock(voidLilyBlockEntityFactory,
        FabricBlockSettings.create().noCollision().randomTicks().instabreak()
            .sound(SoundType.GRASS).luminance { 8 })

    fun init() {
        registerBlockAndItem(Mod.identifier("obsidilith_rune"), obsidilithRune)
        registerBlockAndItem(Mod.identifier("obsidilith_end_frame"), obsidilithSummonBlock)
        registerBlockAndItem(Mod.identifier("gauntlet_blackstone"), gauntletBlackstone)
        registerBlockAndItem(Mod.identifier("sealed_blackstone"), sealedBlackstone)
        registerBlockAndItem(Mod.identifier("chiseled_stone_altar"), chiseledStoneAltar)
        registerBlockAndItem(Mod.identifier("void_blossom"), voidBlossom)
        registerBlockAndItem(Mod.identifier("vine_wall"), vineWall)

        val mobWardId = Mod.identifier("mob_ward")
        val monolithBlockId = Mod.identifier("monolith_block")
        val levitationBlockId = Mod.identifier("levitation_block")
        val voidBlossomBlockId = Mod.identifier("void_blossom_block")
        val voidLilyBlockId = Mod.identifier("void_lily")

        registerBlockAndItem(mobWardId, mobWard, true)
        registerBlockAndItem(monolithBlockId, monolithBlock, true)
        registerBlockAndItem(levitationBlockId, levitationBlock, true)
        registerBlockAndItem(voidBlossomBlockId, voidBlossomSummonBlock, false)
        registerBlockAndItem(voidLilyBlockId, voidLilyBlock, true)
 
        mobWardEntityType = registerBlockEntityType(mobWardId, mobWardBlockEntityFactory, mobWard)
        monolithEntityType = registerBlockEntityType(monolithBlockId, monolithBlockEntityFactory, monolithBlock)
        levitationBlockEntityType = registerBlockEntityType(levitationBlockId, levitationBlockEntityFactory, levitationBlock)
        voidBlossomSummonBlockEntityType = registerBlockEntityType(voidBlossomBlockId, voidBlossomSummonBlockEntityFactory, voidBlossomSummonBlock)
        voidLilyBlockEntityType = registerBlockEntityType(voidLilyBlockId, voidLilyBlockEntityFactory, voidLilyBlock)
    }

    fun clientInit() {
        BlockRenderLayerMap.INSTANCE.putBlock(mobWard, RenderType.cutout())
        BlockRenderLayerMap.INSTANCE.putBlock(voidBlossom, RenderType.cutout())
        BlockRenderLayerMap.INSTANCE.putBlock(vineWall, RenderType.cutout())
        BlockRenderLayerMap.INSTANCE.putBlock(voidLilyBlock, RenderType.cutout())

        BlockEntityRenderers.register(levitationBlockEntityType) {
            ModBlockEntityRenderer(
                GeoModel<LevitationBlockEntity>(
                    { Mod.identifier("geo/levitation_block.geo.json") },
                    { Mod.identifier("textures/block/levitation_block.png") },
                    Mod.identifier("animations/levitation_block.animation.json"),
                )
            ) { _, _ -> IBoneLight.fullbright }
        }
    }
    
    private fun <T : BlockEntity> registerBlockEntityType(identifier: Identifier, factory: FabricBlockEntityTypeBuilder.Factory<T>, block: Block): BlockEntityType<T>{
        return Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            identifier,
            FabricBlockEntityTypeBuilder.create(factory, block).build(null)
        )
    }

    private fun registerBlockAndItem(identifier: Identifier, block: Block, addToItemGroup: Boolean = false) {
        Registry.register(BuiltInRegistries.BLOCK, identifier, block)
        val blockItem = BlockItem(block, Item.Properties())
        Registry.register(BuiltInRegistries.ITEM, identifier, blockItem)
        if (addToItemGroup)
            ModUtils.addItemToGroup(blockItem)   
    }
}