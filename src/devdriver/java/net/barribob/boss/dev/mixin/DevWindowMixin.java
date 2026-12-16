package net.barribob.boss.dev.mixin;

import com.mojang.blaze3d.platform.Window;
import net.barribob.boss.dev.BossShotsDriver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Dev only: 26.x creates its window through SDL; add SDL_WINDOW_HIDDEN so a scripted run never shows a window. */
@Mixin(Window.class)
abstract class DevWindowMixin {
    private static final long SDL_WINDOW_HIDDEN = 0x8L;

    @ModifyArg(method = "createWindow", at = @At(value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/device/GpuBackend;createWindow(Ljava/lang/String;IIJ)J"), index = 3)
    private long bomddev$hidden(long flags) {
        return BossShotsDriver.ENABLED ? flags | SDL_WINDOW_HIDDEN : flags;
    }
}
