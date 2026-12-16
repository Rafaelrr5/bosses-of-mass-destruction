package io.github.stuff_stuffs.multipart_entities.mixin.client;

import io.github.stuff_stuffs.multipart_entities.common.util.CompoundOrientedBox;
import io.github.stuff_stuffs.multipart_entities.common.util.OrientedBox;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public class MixinEntityRenderDispatcher {
    @Inject(method = "showHitboxes(Lnet/minecraft/world/entity/Entity;FZ)V", at = @At("RETURN"))
    private void drawOrientedBoxes(final Entity entity, final float tickDelta, final boolean serverSide, final CallbackInfo ci) {
        if (entity.getBoundingBox() instanceof CompoundOrientedBox compound) {
            final Vec3 offset = entity.getPosition(tickDelta).subtract(entity.position());
            for (final OrientedBox box : compound) {
                final Vec3 center = box.getCenter().add(offset);
                final Vec3[] vertices = OrientedBox.getVertices(box.getExtents());
                for (int i = 0; i < vertices.length; i++) {
                    vertices[i] = box.getMatrix().transform(vertices[i]).add(center);
                }
                // Each bit selects one axis endpoint; flipping one bit gives an edge.
                for (int i = 0; i < vertices.length; i++) {
                    for (int axis = 1; axis < vertices.length; axis <<= 1) {
                        if ((i & axis) == 0) {
                            Gizmos.line(vertices[i], vertices[i | axis], 0xFF0000FF);
                        }
                    }
                }
            }
            final GizmoStyle collisionStyle = GizmoStyle.stroke(0xFF00FF00);
            for (final AABB box : compound.toVoxelShape().toAabbs()) {
                Gizmos.cuboid(box.move(offset), collisionStyle);
            }
        }
    }
}
