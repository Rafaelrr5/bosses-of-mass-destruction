package net.barribob.boss.render

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoBlockRenderer
import com.geckolib.renderer.base.RenderPassInfo
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.entity.BlockEntity

class ModBlockEntityRenderer<T>(
    context: BlockEntityRendererProvider.Context,
    modelProvider: GeoModel<T>,
    private val iBoneLight: IBoneLight? = null,
) : GeoBlockRenderer<T, BlockEntityRenderState>(context, modelProvider) where T : BlockEntity, T : GeoAnimatable {
    override fun getRenderType(state: BlockEntityRenderState, texture: Identifier): RenderType =
        RenderTypes.entityCutout(texture)

    override fun submitRenderTasks(
        info: RenderPassInfo<BlockEntityRenderState>, collector: OrderedSubmitNodeCollector, renderType: RenderType?,
    ) {
        val boneLight = iBoneLight
        if (renderType == null || boneLight == null || info.model().isMissingno) {
            super.submitRenderTasks(info, collector, renderType)
        } else {
            submitModelGeometry(info, collector, renderType, boneLight)
        }
    }
}
