package net.barribob.boss.render

import com.geckolib.cache.model.GeoBone
import com.geckolib.cache.model.cuboid.CuboidGeoBone
import com.geckolib.renderer.base.RenderPassInfo
import com.geckolib.util.RenderUtil
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.util.ARGB
import org.joml.Vector4f

/** Submits a posed GeckoLib model with optional per-bone colors, lights, and cube scale. */
fun submitModelGeometry(
    info: RenderPassInfo<*>,
    collector: OrderedSubmitNodeCollector,
    renderType: RenderType,
    boneLight: IBoneLight? = null,
    light: Int = info.packedLight(),
    overlay: Int = info.packedOverlay(),
    color: Int = info.renderColor(),
    shellScaleXZ: Float = 1f,
    shellScaleY: Float = 1f,
) {
    val stack = info.poseStack()
    collector.submitCustomGeometry(stack, renderType) { pose, buffer ->
        stack.pushPose()
        try {
            stack.last().set(pose)
            info.renderPosed {
                if (boneLight == null && shellScaleXZ == 1f && shellScaleY == 1f) {
                    info.model().render(info, buffer, light, overlay, color)
                } else {
                    fun drawBone(bone: GeoBone, incomingLight: Int, incomingColor: Int) {
                        stack.pushPose()
                        try {
                            RenderUtil.prepMatrixForBoneAndUpdateListeners(stack, bone, info)
                            val packedLight = boneLight?.getLightForBone(bone, incomingLight) ?: incomingLight
                            val packedColor = if (boneLight == null) incomingColor else {
                                val rgba = Vector4f(
                                    ARGB.red(incomingColor) / 255f, ARGB.green(incomingColor) / 255f,
                                    ARGB.blue(incomingColor) / 255f, ARGB.alpha(incomingColor) / 255f,
                                )
                                val tint = boneLight.getColorForBone(bone, rgba)
                                ARGB.colorFromFloat(tint.w, tint.x, tint.y, tint.z)
                            }
                            if (shellScaleXZ == 1f && shellScaleY == 1f) {
                                bone.render(info, stack, buffer, packedLight, overlay, packedColor)
                            } else if (bone is CuboidGeoBone && bone.frameSnapshot?.isHidden != true) {
                                bone.cubes.forEach { cube ->
                                    stack.pushPose()
                                    try {
                                        stack.scale(shellScaleXZ, shellScaleY, shellScaleXZ)
                                        cube.render(stack, buffer, packedLight, overlay, packedColor)
                                    } finally {
                                        stack.popPose()
                                    }
                                }
                            }
                            if (bone.frameSnapshot?.areChildrenHidden() != true) {
                                bone.children().forEach { drawBone(it, packedLight, packedColor) }
                            }
                        } finally {
                            stack.popPose()
                        }
                    }
                    info.model().topLevelBones().forEach { drawBone(it, light, color) }
                }
            }
        } finally {
            stack.popPose()
        }
    }
}
