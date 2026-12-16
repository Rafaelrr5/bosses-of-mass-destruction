package net.barribob.boss.mob

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.constant.dataticket.DataTicket
import com.geckolib.model.GeoModel
import com.geckolib.renderer.base.GeoRenderState
import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.barribob.boss.render.CodeAnimationTask
import net.barribob.boss.render.ITextureProvider
import net.minecraft.resources.Identifier

class GeoModel<T>(
    private val modelLocation: (T) -> Identifier,
    private val textureProvider: ITextureProvider<T>,
    private val animationLocation: Identifier,
    private val codeAnimations: ICodeAnimations<T> = ICodeAnimations { _, _ -> null },
) : GeoModel<T>() where T : GeoAnimatable {
    override fun getModelResource(state: GeoRenderState): Identifier = requireNotNull(state.getGeckolibData(MODEL))
    override fun getTextureResource(state: GeoRenderState): Identifier = requireNotNull(state.getGeckolibData(TEXTURE))
    override fun getAnimationResource(animatable: T): Identifier = animationLocation

    override fun addAdditionalStateData(animatable: T, relatedObject: Any?, state: GeoRenderState) {
        super.addAdditionalStateData(animatable, relatedObject, state)
        state.addGeckolibData(MODEL, modelLocation(animatable))
        state.addGeckolibData(TEXTURE, textureProvider.getTexture(animatable))
        codeAnimations.extract(animatable, state.getPartialTick())?.let {
            state.addGeckolibData(CodeAnimationTask.TICKET, CodeAnimationTask(it))
        }
    }

    companion object {
        private val MODEL = DataTicket.create("bomd:model_resource", Identifier::class.java)
        private val TEXTURE = DataTicket.create("bomd:texture_resource", Identifier::class.java)
    }
}
