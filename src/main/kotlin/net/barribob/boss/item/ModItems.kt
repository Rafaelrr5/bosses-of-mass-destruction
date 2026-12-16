package net.barribob.boss.item

import net.barribob.boss.Mod
import net.barribob.boss.block.BrimstoneNectarItem
import net.barribob.boss.block.structure_repair.GauntletStructureRepair
import net.barribob.boss.block.structure_repair.LichStructureRepair
import net.barribob.boss.block.structure_repair.ObsidilithStructureRepair
import net.barribob.boss.block.structure_repair.VoidBlossomStructureRepair
import net.barribob.boss.utils.ModUtils
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.fabricmc.fabric.api.`object`.builder.v1.client.model.FabricModelPredicateProviderRegistry
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Item
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Rarity

class ModItems {
    var itemGroup: ResourceKey<CreativeModeTab> = ResourceKey.of(Registries.ITEM_GROUP, Mod.identifier("items"))
    val soulStar = SoulStarItem(Item.Properties())
    private val ancientAnima = MaterialItem(Item.Properties().rarity(Rarity.RARE))
    private val blazingEye = MaterialItem(Item.Properties().rarity(Rarity.RARE).fireResistant())
    private val obsidianHeart = MaterialItem(Item.Properties().rarity(Rarity.RARE).fireResistant())
    private val earthdiveSpear = EarthdiveSpear(Item.Properties().fireResistant().durability(250)) // createAttributeModifiers()
    private val voidThorn = MaterialItem(Item.Properties().rarity(Rarity.RARE).fireResistant())
    private val crystalFruitFoodComponent = FoodProperties.Builder().nutrition(4).saturationModifier(1.2f)
        .effect(MobEffectInstance(MobEffects.REGENERATION, 300, 1), 1.0f)
        .effect(MobEffectInstance(MobEffects.INSTANT_HEALTH, 1), 1.0f)
        .effect(MobEffectInstance(MobEffects.RESISTANCE, 600, 0), 1.0f)
        .alwaysEdible().build()
    private val crystalFruit = CrystalFruitItem(Item.Properties().rarity(Rarity.RARE).fireResistant().food(crystalFruitFoodComponent))
    val chargedEnderPearl = ChargedEnderPearlItem(Item.Properties().fireResistant().stacksTo(1))
    private val brimstoneNectar = BrimstoneNectarItem(
        Item.Properties().rarity(Rarity.RARE).fireResistant(), listOf(
        VoidBlossomStructureRepair(), GauntletStructureRepair(), ObsidilithStructureRepair(), LichStructureRepair()
    ))

    fun init() {
        Registry.register(BuiltInRegistries.ITEM_GROUP, itemGroup, FabricItemGroup.builder()
            .icon { ItemStack(soulStar) }
            .displayName(Component.translatable("itemGroup.bosses_of_mass_destruction.items"))
            .build())
        
        registerItem(Mod.identifier("soul_star"), soulStar)
        registerItem(Mod.identifier("ancient_anima"), ancientAnima)
        registerItem(Mod.identifier("blazing_eye"), blazingEye)
        registerItem(Mod.identifier("obsidian_heart"), obsidianHeart)
        registerItem(Mod.identifier("earthdive_spear"), earthdiveSpear)
        registerItem(Mod.identifier("void_thorn"), voidThorn)
        registerItem(Mod.identifier("crystal_fruit"), crystalFruit)
        registerItem(Mod.identifier("charged_ender_pearl"), chargedEnderPearl)
        registerItem(Mod.identifier("brimstone_nectar"), brimstoneNectar)
    }
    
    private fun registerItem(identifier: Identifier, item: Item, addToItemGroup: Boolean = true){
        Registry.register(BuiltInRegistries.ITEM, identifier, item)
        if (addToItemGroup)
            ModUtils.addItemToGroup(item)
    }

    @Environment(EnvType.CLIENT)
    fun clientInit() {
        FabricModelPredicateProviderRegistry.register(
            earthdiveSpear,
            Identifier.of("throwing")
        ) { itemStack, _, livingEntity, _ ->
            if (livingEntity == null) {
                return@register 0.0f
            }
            if (livingEntity.isUsingItem && livingEntity.useItem === itemStack) 1.0f else 0.0f
        }
    }
}