package net.barribob.boss.mob.utils

import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

interface INbtHandler {
    fun toTag(tag: ValueOutput)
    fun fromTag(tag: ValueInput)
}