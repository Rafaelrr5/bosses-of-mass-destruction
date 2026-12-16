package net.barribob.boss.mixin;

import net.barribob.boss.Mod;
import net.barribob.boss.mob.Entities;
import net.barribob.boss.mob.mobs.lich.LichUtils;
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithUtils;
import net.barribob.boss.mob.mobs.void_blossom.VoidBlossomEntity;
import net.barribob.boss.render.NodeBossBarRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.BossEvent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public abstract class BossBarHudMixin {

    @Shadow
    @Final
    private static Identifier[] BACKGROUND_TEXTURES;
    @Shadow
    @Final
    private static Identifier[] PROGRESS_TEXTURES;
    private static final NodeBossBarRenderer lichBossBarRenderer =
            new NodeBossBarRenderer(Entities.INSTANCE.getLICH().getTranslationKey(),
            LichUtils.INSTANCE.getHpPercentRageModes(),
                    Mod.INSTANCE.identifier("textures/gui/lich_boss_bar_dividers.png"),
                    LichUtils.textureSize);
    @Unique
    private static final NodeBossBarRenderer voidBlossomBarRenderer =
            new NodeBossBarRenderer(Entities.INSTANCE.getVOID_BLOSSOM().getTranslationKey(),
                    VoidBlossomEntity.Companion.getHpMilestones(),
                    Mod.INSTANCE.identifier("textures/gui/void_blossom_boss_bar_dividers.png"),
                    LichUtils.textureSize);

    @Inject(
            method = "renderBossBar*",
            at = @At("HEAD"),
            cancellable = true
    )
    private void renderCustomBossBar(GuiGraphics drawContext, int x, int y, BossEvent bossBar, CallbackInfo ci) {
        lichBossBarRenderer.renderBossBar(BACKGROUND_TEXTURES, PROGRESS_TEXTURES, drawContext, x, y, bossBar, ci);
        voidBlossomBarRenderer.renderBossBar(BACKGROUND_TEXTURES, PROGRESS_TEXTURES, drawContext, x, y, bossBar, ci);
        ObsidilithUtils.INSTANCE.getObsidilithBossBarRenderer().renderBossBar(BACKGROUND_TEXTURES, PROGRESS_TEXTURES, drawContext, x, y, bossBar, ci);
    }
}
