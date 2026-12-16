package net.barribob.boss.block

import com.geckolib.model.GeoModel
import com.geckolib.renderer.base.GeoRenderState
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer
import net.barribob.boss.Mod
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.ModBlockEntityRenderer
import net.barribob.boss.utils.ModUtils
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.resources.Identifier

object ModBlocks {
    private val mobWardId = Mod.identifier("mob_ward")
    private val monolithBlockId = Mod.identifier("monolith_block")
    private val levitationBlockId = Mod.identifier("levitation_block")
    private val voidBlossomBlockId = Mod.identifier("void_blossom_block")
    private val voidLilyBlockId = Mod.identifier("void_lily")

    private fun properties(id: Identifier, copy: Block? = null): Properties =
        (if (copy == null) Properties.of() else Properties.ofFullCopy(copy))
            .setId(ResourceKey.create(Registries.BLOCK, id))

    val obsidilithRune = ObsidilithRuneBlock(properties(Mod.identifier("obsidilith_rune")).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val voidBlossom = VoidBlossomBlock(properties(Mod.identifier("void_blossom")).mapColor(MapColor.COLOR_BLACK).instabreak().noCollision().lightLevel { 11 }.sound(SoundType.SPORE_BLOSSOM))
    val vineWall = VineWallBlock(properties(Mod.identifier("vine_wall")).mapColor(MapColor.COLOR_GREEN).sound(SoundType.WOOD).strength(2.0f, 6.0f))
    val obsidilithSummonBlock = ObsidilithSummonBlock(properties(Mod.identifier("obsidilith_end_frame"), Blocks.END_PORTAL_FRAME))
    val gauntletBlackstone = GauntletBlackstoneBlock(properties(Mod.identifier("gauntlet_blackstone")).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0F, 1200.0F))
    val sealedBlackstone = Block(properties(Mod.identifier("sealed_blackstone"), Blocks.BEDROCK))
    val chiseledStoneAltar = ChiseledStoneAltarBlock(
        properties(Mod.identifier("chiseled_stone_altar"), Blocks.BEDROCK)
            .lightLevel { if (it.getValue(BlockStateProperties.LIT)) 11 else 0 })

    lateinit var mobWardEntityType: BlockEntityType<ChunkCacheBlockEntity>
        private set
    private val mobWardBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        ChunkCacheBlockEntity(mobWard, mobWardEntityType, pos, state)
    }
    val mobWard: MobWardBlock = MobWardBlock(mobWardBlockEntityFactory, properties(mobWardId).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 15 }
        .strength(10.0F, 1200.0F))

    lateinit var monolithEntityType: BlockEntityType<ChunkCacheBlockEntity>
        private set
    private val monolithBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        ChunkCacheBlockEntity(monolithBlock, monolithEntityType, pos, state)
    }
    val monolithBlock: MonolithBlock = MonolithBlock(monolithBlockEntityFactory, properties(monolithBlockId).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 4 }
        .strength(10.0F, 1200.0F))

    lateinit var levitationBlockEntityType: BlockEntityType<LevitationBlockEntity>
        private set
    private val levitationBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        LevitationBlockEntity(levitationBlock, levitationBlockEntityType, pos, state)
    }
    val levitationBlock: LevitationBlock = LevitationBlock(levitationBlockEntityFactory, properties(levitationBlockId).mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops()
        .noOcclusion()
        .lightLevel { 4 }
        .strength(10.0F, 1200.0F))

    lateinit var voidBlossomSummonBlockEntityType: BlockEntityType<VoidBlossomSummonBlockEntity>
        private set
    private val voidBlossomSummonBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        VoidBlossomSummonBlockEntity(voidBlossomSummonBlockEntityType, pos, state)
    }
    val voidBlossomSummonBlock = VoidBlossomSummonBlock(voidBlossomSummonBlockEntityFactory, properties(voidBlossomBlockId, Blocks.BEDROCK))

    lateinit var voidLilyBlockEntityType: BlockEntityType<VoidLilyBlockEntity>
        private set
    private val voidLilyBlockEntityFactory = FabricBlockEntityTypeBuilder.Factory { pos, state ->
        VoidLilyBlockEntity(voidLilyBlockEntityType, pos, state)
    }
    private val voidLilyBlock = VoidLilyBlock(voidLilyBlockEntityFactory,
        properties(voidLilyBlockId).noCollision().randomTicks().instabreak()
            .sound(SoundType.GRASS).lightLevel { 8 })

    fun init() {
        registerBlockAndItem(Mod.identifier("obsidilith_rune"), obsidilithRune)
        registerBlockAndItem(Mod.identifier("obsidilith_end_frame"), obsidilithSummonBlock)
        registerBlockAndItem(Mod.identifier("gauntlet_blackstone"), gauntletBlackstone)
        registerBlockAndItem(Mod.identifier("sealed_blackstone"), sealedBlackstone)
        registerBlockAndItem(Mod.identifier("chiseled_stone_altar"), chiseledStoneAltar)
        registerBlockAndItem(Mod.identifier("void_blossom"), voidBlossom)
        registerBlockAndItem(Mod.identifier("vine_wall"), vineWall)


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

    @Environment(EnvType.CLIENT)
    fun clientInit() {
        // Minecraft selects the terrain render layer from each sprite's alpha.
        BlockEntityRenderers.register(levitationBlockEntityType) { context ->
            val model = object : GeoModel<LevitationBlockEntity>() {
                override fun getModelResource(state: GeoRenderState) = levitationBlockId
                override fun getTextureResource(state: GeoRenderState) = Mod.identifier("textures/block/levitation_block.png")
                override fun getAnimationResource(animatable: LevitationBlockEntity) =
                    levitationBlockId
            }
            ModBlockEntityRenderer(context, model) { _, _ -> IBoneLight.fullbright }
        }
    }

    private fun <T : BlockEntity> registerBlockEntityType(identifier: Identifier, factory: FabricBlockEntityTypeBuilder.Factory<T>, block: Block): BlockEntityType<T> {
        return Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            identifier,
            FabricBlockEntityTypeBuilder.create(factory, block).build()
        )
    }

    private fun registerBlockAndItem(identifier: Identifier, block: Block, addToItemGroup: Boolean = false) {
        Registry.register(BuiltInRegistries.BLOCK, identifier, block)
        val itemProperties = Item.Properties().setId(ResourceKey.create(Registries.ITEM, identifier))
            .useBlockDescriptionPrefix()
        val tooltips = when (block) {
            mobWard -> listOf("item.bosses_of_mass_destruction.mob_ward.tooltip")
            monolithBlock -> listOf(
                "item.bosses_of_mass_destruction.monolith_block.tooltip_0",
                "item.bosses_of_mass_destruction.monolith_block.tooltip_1"
            )
            levitationBlock -> listOf("item.bosses_of_mass_destruction.levitation_block.tooltip")
            voidLilyBlock -> listOf("block.bosses_of_mass_destruction.void_lily.tooltip")
            else -> emptyList()
        }
        val blockItem = if (tooltips.isEmpty()) BlockItem(block, itemProperties) else
            object : BlockItem(block, itemProperties) {
                override fun appendHoverText(
                    stack: ItemStack,
                    context: Item.TooltipContext,
                    display: TooltipDisplay,
                    tooltip: Consumer<Component>,
                    flag: TooltipFlag
                ) {
                    super.appendHoverText(stack, context, display, tooltip, flag)
                    tooltips.forEach { tooltip.accept(Component.translatable(it).withStyle(ChatFormatting.DARK_GRAY)) }
                }
            }
        Registry.register(BuiltInRegistries.ITEM, identifier, blockItem)
        if (addToItemGroup) ModUtils.addItemToGroup(blockItem)
    }
}