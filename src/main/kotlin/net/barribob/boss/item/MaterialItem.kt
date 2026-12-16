package net.barribob.boss.item

import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting

class MaterialItem(settings: Settings?) : Item(settings) {
    override fun appendTooltip(
        stack: ItemStack?,
        context: TooltipContext?,
        tooltip: MutableList<Component>,
        type: TooltipFlag?
    ) {
        tooltip.add(Component.translatable("item.bosses_of_mass_destruction.crafting_material.tooltip").withStyle(ChatFormatting.DARK_GRAY))
    }
}