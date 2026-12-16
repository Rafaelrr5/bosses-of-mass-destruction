package net.barribob.boss.dev;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dev only (never in the shipped jar): scripted client run for render proof.
 * -Dbomd.dev.script=<file> -Dbomd.dev.out=<dir>. Script lines:
 *   cmd <command> | wait <ticks> | shot <name> | burst <name> <count> <every> | probe | hud off | stop
 * Logs "BOMDDEV ..." lines; ends with "BOMDDEV FIM shots=N".
 */
public final class BossShotsDriver implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("BOMDDEV");
    public static final String SCRIPT = System.getProperty("bomd.dev.script");
    public static final boolean ENABLED = SCRIPT != null && !SCRIPT.equals("none");

    private final List<String> steps = new ArrayList<>();
    private int pc = 0;
    private int waitTicks = 0;
    private boolean created = false;
    private int inWorldTicks = 0;
    private File out;
    private final AtomicInteger shots = new AtomicInteger();
    private final AtomicInteger pending = new AtomicInteger();
    private int stopTicks = -1;
    // burst state
    private String burstName; private int burstLeft, burstEvery, burstIdx, burstWait;

    @Override
    public void onInitializeClient() {
        if (!ENABLED) return;
        try {
            for (String l : Files.readAllLines(new File(SCRIPT).toPath(), StandardCharsets.UTF_8)) {
                l = l.strip();
                if (!l.isEmpty() && !l.startsWith("#")) steps.add(l);
            }
        } catch (Exception e) {
            throw new RuntimeException("BOMDDEV cannot read script " + SCRIPT, e);
        }
        out = new File(System.getProperty("bomd.dev.out", "bomd-dev-shots"));
        out.mkdirs();
        LOG.info("BOMDDEV script {} steps={} out={}", SCRIPT, steps.size(), out.getAbsolutePath());
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        mc.options.pauseOnLostFocus = false;
        Screen screen = mc.gui.screen();
        if (!created && (screen instanceof TitleScreen || screen instanceof AccessibilityOnboardingScreen)) {
            created = true;
            mc.options.onboardAccessibility = false;
            String name = "bomd-dev-" + System.currentTimeMillis();
            LevelSettings s = new LevelSettings(name, GameType.CREATIVE,
                    new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true, WorldDataConfiguration.DEFAULT);
            LOG.info("BOMDDEV creating flat world {}", name);
            mc.createWorldOpenFlows().createFreshLevel(name, s, new WorldOptions(7L, false, false),
                    ra -> ra.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    screen);
            return;
        }
        if (stopTicks >= 0) {
            if (pending.get() == 0 || ++stopTicks > 200) {
                LOG.info("BOMDDEV FIM shots={} pendingWrites={}", shots.get(), pending.get());
                mc.stop();
            }
            return;
        }
        if (mc.player == null || mc.level == null) return;
        if (screen != null) mc.gui.setScreen(null);
        if (inWorldTicks++ == 0) LOG.info("BOMDDEV joined world as {}", mc.player.getName().getString());
        if (inWorldTicks < 60) return; // let chunks arrive
        if (burstLeft > 0) {
            if (burstWait-- > 0) return;
            shot(mc, burstName + "-" + String.format(Locale.ROOT, "%02d", burstIdx++));
            burstLeft--;
            burstWait = burstEvery - 1;
            return;
        }
        if (waitTicks > 0) { waitTicks--; return; }
        if (pc >= steps.size()) { stopTicks = 0; return; }
        String step = steps.get(pc++);
        String[] a = step.split(" ", 2);
        String arg = a.length > 1 ? a[1] : "";
        switch (a[0]) {
            case "cmd" -> { LOG.info("BOMDDEV cmd {}", arg); mc.player.connection.sendCommand(arg); }
            case "wait" -> waitTicks = Integer.parseInt(arg.trim());
            case "shot" -> shot(mc, arg.trim());
            case "burst" -> {
                String[] b = arg.trim().split(" ");
                burstName = b[0]; burstLeft = Integer.parseInt(b[1]); burstEvery = Integer.parseInt(b[2]); burstIdx = 0; burstWait = 0;
            }
            case "probe" -> probe(mc, arg.trim());
            case "hud" -> { if (mc.gui.hud.isHidden() != arg.trim().equals("off")) mc.gui.hud.toggle(); }
            case "log" -> LOG.info("BOMDDEV note {}", arg);
            case "stop" -> stopTicks = 0;
            default -> LOG.warn("BOMDDEV unknown step {}", step);
        }
    }

    /** Server-side truth for every BOMD entity within 96 blocks of the player, logged from the integrated server thread. */
    private void probe(Minecraft mc, String label) {
        IntegratedServer srv = mc.getSingleplayerServer();
        if (srv == null) return;
        int clientCount = 0;
        for (Entity e : mc.level.entitiesForRendering())
            if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("bosses_of_mass_destruction")) clientCount++;
        final int cc = clientCount;
        var pos = mc.player.position();
        srv.execute(() -> {
            ServerLevel lv = srv.overworld();
            List<Entity> es = lv.getEntities((Entity) null, new AABB(pos, pos).inflate(96),
                    e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("bosses_of_mass_destruction"));
            LOG.info("BOMDDEV probe {} server={} client={}", label, es.size(), cc);
            for (Entity e : es) {
                String extra = "";
                if (e instanceof LivingEntity le) extra += String.format(Locale.ROOT, " hp=%.1f/%.1f", le.getHealth(), le.getMaxHealth());
                if (e instanceof Mob m) extra += " noAi=" + m.isNoAi() + " target=" + (m.getTarget() == null ? "-" : m.getTarget().getName().getString());
                LOG.info("BOMDDEV   {} at {} {}", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(),
                        String.format(Locale.ROOT, "%.1f %.1f %.1f", e.getX(), e.getY(), e.getZ()), extra);
            }
        });
    }

    private void shot(Minecraft mc, String name) {
        File f = new File(out, name + ".png");
        pending.incrementAndGet();
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), (NativeImage img) -> {
            try {
                int w = img.getWidth(), h = img.getHeight();
                BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                for (int y = 0; y < h; y++)
                    for (int x = 0; x < w; x++) bi.setRGB(x, y, img.getPixel(x, y));
                img.close();
                Util.ioPool().execute(() -> {
                    try {
                        ImageIO.write(bi, "png", f);
                        shots.incrementAndGet();
                        LOG.info("BOMDDEV shot {} {}x{}", f.getName(), w, h);
                    } catch (Exception e) {
                        LOG.error("BOMDDEV shot write failed {}", f, e);
                    } finally {
                        pending.decrementAndGet();
                    }
                });
            } catch (Throwable t) {
                pending.decrementAndGet();
                LOG.error("BOMDDEV shot failed {}", f, t);
            }
        });
    }
}
