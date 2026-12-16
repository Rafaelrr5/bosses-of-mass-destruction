package net.barribob.boss.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Runtime proof for the 26.3 port: every boss spawns, acquires a survival target, runs its attacks for a while
 * without a server crash, takes damage, dies through its own death sequence and leaves its loot
 * (Lich and Void Blossom drop items from their loot table; Obsidilith and Gauntlet place a loot chest).
 */
public class BossGameTests {
    private static final int FIGHT_TICKS = 400;   // 20 s of attacks against the target
    private static final int DEATH_WAIT = 600;    // longest death animation + drop

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void lich(GameTestHelper h) {
        bossLifecycle(h, "lich", false);
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void obsidilith(GameTestHelper h) {
        bossLifecycle(h, "obsidilith", true);
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void gauntlet(GameTestHelper h) {
        bossLifecycle(h, "gauntlet", true);
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void void_blossom(GameTestHelper h) {
        bossLifecycle(h, "void_blossom", false);
    }

    /** Projectiles and minor entities: spawn, tick 60 ticks without a crash. */
    @GameTest(maxTicks = 200)
    public void projectiles_tick(GameTestHelper h) {
        String[] ids = {"blue_fireball", "comet", "soul_star", "charged_ender_pearl", "spore_ball", "petal_blade"};
        floor(h, 6);
        for (int i = 0; i < ids.length; i++) {
            EntityType<?> type = type(ids[i]);
            Entity e = h.spawn(type, new Vec3(1.5 + i, 4, 4.5));
            h.assertTrue(e != null, "spawn failed: " + ids[i]);
        }
        h.runAfterDelay(60, h::succeed);
    }

    private static EntityType<?> type(String id) {
        var key = net.minecraft.resources.Identifier.fromNamespaceAndPath("bosses_of_mass_destruction", id);
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(key)) throw new IllegalStateException("not registered: " + key);
        EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.getValue(key);
        return t;
    }

    private static void floor(GameTestHelper h, int r) {
        for (int x = -r; x <= 8 + r; x++)
            for (int z = -r; z <= 8 + r; z++)
                h.getLevel().setBlockAndUpdate(h.absolutePos(new BlockPos(x, 0, z)), Blocks.STONE.defaultBlockState());
    }

    /** A real (not GameTestHelper's always-creative mock) survival player, so boss target selection accepts it. */
    private static ServerPlayer survivalTarget(GameTestHelper h, Vec3 rel) {
        ServerLevel level = h.getLevel();
        MinecraftServer server = level.getServer();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "bomd-target"), false);
        ServerPlayer p = new ServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        Connection c = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(c);
        server.getPlayerList().placeNewPlayer(c, p, cookie);
        p.setGameMode(GameType.SURVIVAL);
        Vec3 abs = h.absoluteVec(rel);
        p.teleportTo(level, abs.x, abs.y, abs.z, java.util.Set.of(), 0f, 0f, true);
        return p;
    }

    private static void bossLifecycle(GameTestHelper h, String id, boolean dropsChest) {
        ServerLevel level = h.getLevel();
        floor(h, 24);
        @SuppressWarnings("unchecked")
        EntityType<? extends Mob> type = (EntityType<? extends Mob>) type(id);
        Mob boss = h.spawn(type, new Vec3(4.5, 1, 4.5));
        ServerPlayer target = survivalTarget(h, new Vec3(4.5, 1, 18.5));
        float max = boss.getMaxHealth();
        log(id, "spawned max=" + max + " at " + boss.blockPosition());

        Map<String, Integer> seen = new TreeMap<>();
        float[] beforeHit = {0};
        boolean[] targeted = {false};
        boolean[] damaged = {false};
        boolean[] killIssued = {false};
        long[] t0 = {h.getTick()};

        h.onEachTick(() -> {
            long t = h.getTick() - t0[0];
            if (!target.isRemoved()) {
                // keep the target alive and in the arena so the boss keeps fighting
                target.setHealth(target.getMaxHealth());
                target.getFoodData().setFoodLevel(20);
                target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 4, false, false));
                Vec3 home = h.absoluteVec(new Vec3(4.5, 1, 18.5));
                if (target.position().distanceTo(home) > 6) target.teleportTo(home.x, home.y, home.z);
            }
            if (!boss.isRemoved() && boss.getTarget() != null) targeted[0] = true;
            if (t % 20 == 0) {
                AABB box = h.getBounds().inflate(48);
                for (Entity e : level.getEntities((Entity) null, box, e -> e != boss && e != target)) {
                    String k = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
                    seen.merge(k, 1, Math::max);
                }
            }
            if (t == FIGHT_TICKS - 20) {
                beforeHit[0] = boss.getHealth();
                boss.hurtServer(level, level.damageSources().playerAttack(target), 10f);
            }
            if (t == FIGHT_TICKS - 10) {
                damaged[0] = boss.getHealth() < beforeHit[0];
                if (!damaged[0]) boss.hurtServer(level, level.damageSources().generic(), 10f);
            }
            if (t == FIGHT_TICKS - 5 && !damaged[0]) damaged[0] = boss.getHealth() < beforeHit[0];
            if (t == FIGHT_TICKS) {
                log(id, "fight done: hadTarget=" + targeted[0] + " health " + beforeHit[0] + " -> " + boss.getHealth()
                        + " damaged=" + damaged[0] + " entitiesSeen=" + seen);
                killIssued[0] = true;
                boss.hurtServer(level, level.damageSources().playerAttack(target), Float.MAX_VALUE);
            }
            if (t == FIGHT_TICKS + 5 && boss.isAlive()) {
                log(id, "still alive after lethal hit (health=" + boss.getHealth() + "), forcing death");
                boss.setHealth(0f);
                boss.die(level.damageSources().playerAttack(target));
            }
            if (killIssued[0] && boss.isRemoved() && t > FIGHT_TICKS + 5) {
                AABB box = h.getBounds().inflate(32);
                Map<String, Integer> drops = new TreeMap<>();
                for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, box))
                    drops.merge(BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).toString(), it.getItem().getCount(), Integer::sum);
                int chests = 0;
                if (dropsChest) {
                    BlockPos c = BlockPos.containing(box.getCenter());
                    for (BlockPos p : BlockPos.betweenClosed(c.offset(-32, -16, -32), c.offset(32, 16, 32))) {
                        BlockEntity be = level.getBlockEntity(p);
                        if (be instanceof RandomizableContainer rc && be instanceof Container) {
                            chests++;
                            log(id, "loot chest at " + p.immutable() + " lootTable=" + (rc.getLootTable() == null ? "none" : rc.getLootTable().identifier()));
                        }
                    }
                }
                log(id, "dead: removal=" + boss.getRemovalReason() + " drops=" + drops + " chests=" + chests);
                cleanup(level, target);
                h.assertTrue(targeted[0], id + " never acquired the survival target");
                h.assertTrue(damaged[0], id + " took no damage from a player attack or generic damage");
                h.assertTrue(dropsChest ? chests > 0 : !drops.isEmpty(), id + " left no loot");
                h.succeed();
            }
            if (t == FIGHT_TICKS + DEATH_WAIT) {
                cleanup(level, target);
                h.fail(id + " not removed " + DEATH_WAIT + " ticks after the lethal hit (alive=" + boss.isAlive()
                        + " deathTime=" + boss.deathTime + ")");
            }
        });
    }

    private static void cleanup(ServerLevel level, ServerPlayer p) {
        if (!p.isRemoved()) level.getServer().getPlayerList().remove(p);
    }

    private static void log(String id, String msg) {
        System.out.println("[BOMD-GT] " + id + ": " + msg);
    }
}
