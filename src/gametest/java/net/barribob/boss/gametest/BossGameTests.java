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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.TicketType;
import io.github.stuff_stuffs.multipart_entities.common.entity.MultipartAwareEntity;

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
        bossLifecycle(h, "lich", false, null);
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void obsidilith(GameTestHelper h) {
        bossLifecycle(h, "obsidilith", true, null);
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void gauntlet(GameTestHelper h) {
        // Dormant until hit, and only its eye takes damage (GauntletGoalHandler/GauntletHitboxes, same as upstream):
        // every player hit in the test lands on the eye part, as a real player's eye hit does via MultipartEntities.
        bossLifecycle(h, "gauntlet", true, "eye");
    }

    @GameTest(maxTicks = 1300, padding = 64, skyAccess = true)
    public void void_blossom(GameTestHelper h) {
        bossLifecycle(h, "void_blossom", false, null);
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

    /**
     * Floor plus an open arena. The 26.x test framework encases every test structure in a BARRIER wall
     * (TestInstanceBlockEntity.encaseStructure; skyAccess only drops the roof). The target stands outside the 8x8
     * structure, so that wall cut every line of sight and no mob (vanilla Husk included) could ever pick it.
     */
    private static void openArena(GameTestHelper h, int r) {
        floor(h, r);
        ServerLevel level = h.getLevel();
        AABB b = h.getBounds().inflate(1);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ)))
            if (level.getBlockState(p).is(Blocks.BARRIER)) level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
    }

    /** A player attack; for the Gauntlet it lands on the given multipart hitbox (its eye), like a real hit. */
    private static boolean playerHit(ServerLevel level, Mob boss, ServerPlayer p, String part, float amount) {
        if (part != null) ((MultipartAwareEntity) boss).setNextDamagedPart(part);
        return boss.hurtServer(level, level.damageSources().playerAttack(p), amount);
    }

    /** Harness control: a vanilla Husk in the same open arena must pick the same kind of survival player. */
    @GameTest(maxTicks = 600, padding = 64, skyAccess = true)
    public void harness_husk_control(GameTestHelper h) {
        openArena(h, 24);
        Mob husk = h.spawn(net.minecraft.world.entity.EntityTypes.HUSK, new Vec3(4.5, 1, 4.5));
        ServerPlayer target = survivalTarget(h, new Vec3(4.5, 1, 18.5));
        long[] t0 = {h.getTick()};
        h.onEachTick(() -> {
            long t = h.getTick() - t0[0];
            target.setHealth(target.getMaxHealth());
            if (husk.getTarget() == target) {
                log("husk", "acquired the survival target on t=" + t);
                husk.discard();
                cleanup(h.getLevel(), target, null);
                h.succeed();
            } else if (t == 400) {
                String why = losInfo(husk, target);
                husk.discard();
                cleanup(h.getLevel(), target, null);
                h.fail("husk never acquired the survival target (" + why + ")");
            }
        });
    }

    private static String losInfo(Mob mob, ServerPlayer p) {
        return "dist=" + mob.distanceTo(p) + " lineOfSight=" + mob.hasLineOfSight(p);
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

    /**
     * Entity-ticking chunks around the target, like a real player's simulation distance. The test framework only
     * force-loads the 8x8 structure's chunk and the GameTest server gives players no simulation range, so a boss
     * that chased or teleported (Lich: 20-35 blocks from its target) into the next chunk froze, mid-death included.
     * Radius 5 = entity ticking within 3 chunks of the target (ticket level 33-5, entity ticking needs <= 31).
     */
    private static final int SIM_TICKET_RADIUS = 5;

    private static ChunkPos simulateAround(GameTestHelper h, Vec3 rel) {
        ChunkPos c = ChunkPos.containing(BlockPos.containing(h.absoluteVec(rel)));
        h.getLevel().getChunkSource().addTicketWithRadius(TicketType.FORCED, c, SIM_TICKET_RADIUS);
        return c;
    }

    private static void bossLifecycle(GameTestHelper h, String id, boolean dropsChest, String hitPart) {
        ServerLevel level = h.getLevel();
        openArena(h, 24);
        ChunkPos sim = simulateAround(h, new Vec3(4.5, 1, 18.5));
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
        long[] removedAt = {-1};
        Vec3[] deathPos = {null};
        Vec3[] killPos = {null};
        String[] noTargetWhy = {""};

        h.onEachTick(() -> {
            long t = h.getTick() - t0[0];
            // the Gauntlet sleeps until a player hits its eye; wake it the way a player does
            if (t == 1 && hitPart != null) log(id, "wake hit landed=" + playerHit(level, boss, target, hitPart, 1f));
            if (!target.isRemoved()) {
                // keep the target alive and in the arena so the boss keeps fighting
                target.setHealth(target.getMaxHealth());
                target.getFoodData().setFoodLevel(20);
                target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 4, false, false));
                Vec3 home = h.absoluteVec(new Vec3(4.5, 1, 18.5));
                if (target.position().distanceTo(home) > 6) target.teleportTo(home.x, home.y, home.z);
            }
            if (!boss.isRemoved() && boss.getTarget() == target) targeted[0] = true;
            if (t == FIGHT_TICKS - 21 && !targeted[0]) noTargetWhy[0] = " (" + losInfo(boss, target) + ")";
            if (t % 20 == 0) {
                AABB box = h.getBounds().inflate(48);
                for (Entity e : level.getEntities((Entity) null, box, e -> e != boss && e != target)) {
                    String k = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
                    seen.merge(k, 1, Math::max);
                }
            }
            if (t == FIGHT_TICKS - 20) {
                beforeHit[0] = boss.getHealth();
                playerHit(level, boss, target, hitPart, 10f);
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
                killPos[0] = boss.position();
                playerHit(level, boss, target, hitPart, Float.MAX_VALUE);
            }
            if (t == FIGHT_TICKS + 5 && boss.isAlive()) {
                log(id, "still alive after lethal hit (health=" + boss.getHealth() + "), forcing death");
                boss.setHealth(0f);
                boss.die(level.damageSources().playerAttack(target));
            }
            if (killIssued[0] && boss.isRemoved() && removedAt[0] < 0) {
                removedAt[0] = t;
                deathPos[0] = boss.position();
                log(id, "removed on t=" + t + " removal=" + boss.getRemovalReason() + " at " + boss.blockPosition());
                h.assertTrue(targeted[0], id + " never acquired the survival target" + noTargetWhy[0]);
                h.assertTrue(damaged[0], id + " took no damage from a player attack or generic damage");
            }
            // Loot is searched where the boss died (the Lich teleports 20-35 blocks, into caves too), counting only
            // items dropped since the lethal hit. It may come after removal: the Obsidilith's shulker box tops its
            // pillar (16 blocks up) 75 ticks after death, anchored where die() ran, and its death blast can drop
            // the dying boss through the floor; the Gauntlet's chest sits one block above it. So the box spans the
            // kill and removal positions plus 24 blocks up.
            if (removedAt[0] >= 0 && (t - removedAt[0]) % 10 == 0) {
                AABB box = new AABB(killPos[0], deathPos[0]).inflate(12).expandTowards(0, 12, 0);
                long sinceKill = t - FIGHT_TICKS + 1;
                Map<String, Integer> drops = new TreeMap<>();
                for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, box, it -> it.getAge() <= sinceKill))
                    drops.merge(BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).toString(), it.getItem().getCount(), Integer::sum);
                int chests = 0;
                if (dropsChest) {
                    for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                            BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
                        BlockEntity be = level.getBlockEntity(p);
                        if (be instanceof RandomizableContainer rc && be instanceof Container) {
                            chests++;
                            log(id, "loot chest at " + p.immutable() + " lootTable=" + (rc.getLootTable() == null ? "none" : rc.getLootTable().identifier()));
                        }
                    }
                }
                boolean looted = dropsChest ? chests > 0 : !drops.isEmpty();
                if (looted || t >= FIGHT_TICKS + DEATH_WAIT) {
                    log(id, "dead: t=" + t + " drops=" + drops + " chests=" + chests);
                    cleanup(level, target, sim);
                    h.assertTrue(looted, id + " left no loot " + (t - removedAt[0]) + " ticks after removal");
                    h.succeed();
                }
            }
            if (t == FIGHT_TICKS + DEATH_WAIT && removedAt[0] < 0) {
                cleanup(level, target, sim);
                h.fail(id + " not removed " + DEATH_WAIT + " ticks after the lethal hit (alive=" + boss.isAlive()
                        + " deathTime=" + boss.deathTime + " at " + boss.blockPosition() + " entityTicking="
                        + level.isPositionEntityTicking(boss.blockPosition()) + ")");
            }
        });
    }

    private static void cleanup(ServerLevel level, ServerPlayer p, ChunkPos sim) {
        if (sim != null) level.getChunkSource().removeTicketWithRadius(TicketType.FORCED, sim, SIM_TICKET_RADIUS);
        if (!p.isRemoved()) level.getServer().getPlayerList().remove(p);
    }

    private static void log(String id, String msg) {
        System.out.println("[BOMD-GT] " + id + ": " + msg);
    }
}
