package net.barribob.boss.render

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.constant.DataTickets
import com.geckolib.constant.dataticket.DataTicket
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoEntityRenderer
import com.geckolib.renderer.base.BoneSnapshots
import com.geckolib.renderer.base.GeoRenderState
import com.geckolib.renderer.base.RenderPassInfo
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity

class SimpleLivingGeoRenderer<T>(
    renderManager: EntityRendererProvider.Context,
    modelProvider: GeoModel<T>,
    private val brightness: IRenderLight<T>? = null,
    private val iBoneLight: IBoneLight? = null,
    private val renderer: IRenderer<T>? = null,
    private val renderWithModel: IRendererWithModel<T>? = null,
    private val overlayOverride: IOverlayOverride? = null,
    private val deathRotation: Boolean = true,
    private val ignoreFrustum: Boolean = false,
) : GeoEntityRenderer<T, EntityRenderState>(renderManager, modelProvider) where T : Entity, T : GeoAnimatable {
    override fun getBlockLightLevel(entity: T, blockPos: BlockPos): Int =
        brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLightLevel(entity, blockPos)

    override fun affectedByCulling(entity: T): Boolean = !ignoreFrustum && super.affectedByCulling(entity)

    override fun addRenderData(entity: T, relatedObject: Void?, state: EntityRenderState, partialTicks: Float) {
        super.addRenderData(entity, relatedObject, state, partialTicks)
        renderer?.extractRenderTask(entity, partialTicks)?.let { state.addGeckolibData(entityTask, it) }
        renderWithModel?.extractModelRenderTask(entity, partialTicks)?.let { state.addGeckolibData(modelTask, it) }
        iBoneLight?.captureFor(entity)?.let { state.addGeckolibData(boneLight, it) }
        overlayOverride?.let { state.addGeckolibData(DataTickets.PACKED_OVERLAY, it.getOverlay()) }
    }

    override fun submit(state: EntityRenderState, matrices: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
        state.getGeckolibData(entityTask)?.submit(matrices, collector, camera, state.lightCoords)
        super.submit(state, matrices, collector, camera)
    }

    override fun adjustModelBonesForRender(info: RenderPassInfo<EntityRenderState>, snapshots: BoneSnapshots) {
        super.adjustModelBonesForRender(info, snapshots)
        info.getGeckolibData(CodeAnimationTask.TICKET)?.update(snapshots)
    }

    override fun submitRenderTasks(info: RenderPassInfo<EntityRenderState>, collector: OrderedSubmitNodeCollector, renderType: RenderType?) {
        val capturedLight = info.getGeckolibData(boneLight)
        if (renderType == null || capturedLight == null || info.model().isMissingno) {
            super.submitRenderTasks(info, collector, renderType)
        } else {
            submitModelGeometry(info, collector, renderType, capturedLight)
        }
        info.getGeckolibData(modelTask)?.submit(info, collector)
    }

    override fun getDeathMaxRotation(state: GeoRenderState): Float = if (deathRotation) super.getDeathMaxRotation(state) else 0f

    companion object {
        private val entityTask = DataTicket.create("bomd:entity_task", EntityRenderTask::class.java)
        private val modelTask = DataTicket.create("bomd:model_task", ModelRenderTask::class.java)
        private val boneLight = DataTicket.create("bomd:bone_light", IBoneLight::class.java)
    }
}

/** A per-frame model bone update, captured while the animatable is available. */
class CodeAnimationTask(val update: (BoneSnapshots) -> Unit) {
    companion object {
        val TICKET = DataTicket.create("bomd:code_animation", CodeAnimationTask::class.java)
    }
}
