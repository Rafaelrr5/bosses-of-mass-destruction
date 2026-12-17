# 26.x port: progress tracker

Branch `port/26.x` of the Rafaelrr5 fork. Target: Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.169.4+26.3,
Fabric Language Kotlin 1.14.4 (Kotlin 2.5), GeckoLib 5.5, Cardinal Components API 8.1, Cloth Config 26.3, Java 25.
Not released; no build from this branch is meant for players yet.

## Compile error count (the progress meter)

Every number below is from a real Gradle run (`gradlew :compileKotlin` during the port, `gradlew clean build` at the
end of a phase), counting `e:` lines in the log.

| Step | Main Kotlin errors | Notes |
|---|---|---|
| Untouched 1.21.1 sources on 26.3 | 7,387 | measured without the MultipartEntities dependency |
| Mechanical rename Yarn -> Mojang (classes, imports) | 2,447 | |
| Receiver-typed member renames, passes 1-6 | 2,174 -> 1,735 | |
| MultipartEntities library ported | (library: 122 Java errors -> 0) | |
| Start of the per-folder API port | ~1,700 | 5 parallel scopes: blocks, items/world, mobs A, mobs B, core/effects |
| End of phase 1 (`gradlew clean build`) | **0** | main Kotlin and the Java mixins compile; the mod jar is assembled |
| Unit tests after phase 1 | 30 test errors -> 0 | bad automatic rename of `Assertions.assertEquals`, `Vec3`/`DamageSource`/`Goal.Flag` changes |

Phase 1 closeout: `gradlew clean build` has 0 errors in main Kotlin and in the Java mixins (971 compiler warnings).
After the test pass, `gradlew build` is **BUILD SUCCESSFUL** with 36 of 36 unit tests passing.
Test build note: Gradle 9 needs the JUnit Platform launcher declared, so JUnit moved 5.7.2 -> 5.11.4 (tests only).

## Phase 2 (next)

1. Mixin targets proven at runtime: boot a dedicated server and a client headless with the built jar; read the log for
   mixin apply failures, missing registry entries and network payload registration errors.
2. Gameplay check of each boss (Lich, Obsidilith, Gauntlet, Void Blossom): spawn, attacks, boss bar, drops, structures
   generating in a new world.
3. Review compiler warnings for renames that type-check but call the wrong method (the automatic rename produced
   such cases in the tests; main code may have them too).
4. Bump the mod version and changelog only when a playable build exists (no release before the runtime checks).

## Phase 2 results

Logs live outside the repo in `%LOCALAPPDATA%/hermes/work/bomd-port/phase2/logs/` (PC) and
`~/.hermes/work/bomd26/logs/` (Oracle VM). Every boot runs with a hard timeout and no window.

### Step 1: dedicated server on 26.3 (PC, headless, run `s10`, jar sha256 `c744732a...` built from 74184ab)

Mods: BOMD 1.10.2-26.3 (+ bundled MultipartEntities), Fabric API 0.169.4+26.3, Fabric Language Kotlin 1.14.4+kotlin.2.5.0,
GeckoLib 5.5.7, Cloth Config 26.3.172, Cardinal Components 8.1.0 (base, entity, level). Fabric Loader 0.20.1, Java 25.

- **Done (6.9 s)**, 0 ERROR lines, no mixin apply failures, no registry/codec/recipe/advancement/loot errors
  (the only WARNs are offline mode and "Can't keep up" during the summon burst).
- `/summon` of all 4 bosses and the 6 projectiles/minor mobs: all summoned, all 4 bosses alive after 10 s.
- `/damage 20 generic`: Lich 300 -> 283.6, Obsidilith 300 -> 289 (armor 14), Void Blossom 350 -> 339 (armor 4).
  Nether Gauntlet answers "invulnerable to the given damage type": by design, only its eye hitbox takes damage.
- `/kill` of each boss: Lich drops ancient_anima + bone + diamond + books, Void Blossom drops void_thorn +
  crystal_fruit, XP orbs spawn. Obsidilith/Gauntlet chest drops are checked by the gametests (death sequence).
- All 5 loot tables roll (`/loot spawn`), `/locate structure` finds all 4 structures (Lich tower, Void Blossom
  cavern, Gauntlet arena in the Nether, Obsidilith arena in the End) and `/place structure` generates all 4.
- Probe note: 26.x dedicated servers pause when empty after 60 s; the probe sets `pause-when-empty-seconds=-1`.

## Known risks

- Nothing has run in game yet: a clean compile does not prove mixins apply or that rendering looks right.
- Rendering moved to the 26.3 render-state / submit pipeline and GeckoLib 5; visual parity with 1.21.1 is unverified.

## Phase 2 results (VM)

Oracle VM (aarch64, 2 cores), JDK 25 (`~/.hermes/work/mc-mods/jdk/jdk25`). Every run took the shared build slot
(`/tmp/ruido-gradle.0`) and went through `ruido-wt/area-run.sh`; command per run:
`sh ./gradlew --no-daemon --console=plain [build] runGametest`. From `gt-nomove` on, the slot was taken with a blocking `flock`
on the same lock and slot.sh's demotion (`vm-p2/slot-block.sh`): slot.sh's 5 s poll lost every round to a requeueing
Blender job. Logs and report XMLs:
`~/.hermes/work/bomd26/vm-p2/logs/gt-<tag>.log|.xml`; chain scripts `vm-p2/gt-fix*.sh`.

### Boss gametests: "never acquired the survival target" was a harness bug, not a port bug

Baseline at a009028 (`gt-base`): projectiles_tick pass; lich, obsidilith, gauntlet, void_blossom FAIL
"never acquired the survival target".

Root cause (proved, `gt-diag2`, temporary probe at t=60/200 + a vanilla Husk control in the same harness):
- The 26.x test framework encases every test structure in BARRIER blocks (`TestInstanceBlockEntity.encaseStructure`;
  `skyAccess` only drops the roof). The target player stood at z+18.5, outside the 8x8 structure, so the wall cut
  every line of sight: for all 4 bosses AND the vanilla Husk, `hasLineOfSight=false`,
  `TargetingConditions.forCombat().test=false`, `getNearestPlayer=null`, while everything else was fine
  (player in `level.players()`, SURVIVAL, not invulnerable, difficulty NORMAL, follow range 32-64, dist 14).
  The Husk control failing the same way rules out the boss AI.
- Boss targeting matches upstream: `FindTargetGoal` is the same subclass of the vanilla nearest-attackable goal
  (`ActiveTargetGoal` -> `NearestAttackableTargetGoal`), same arguments; no mis-renamed override found.

Harness fixes (gametest source set only, no main code change):
- a16d8e4: remove the framework's barrier wall from the arena; the Gauntlet (dormant until a player hits its eye,
  same as upstream) is woken and hit through its `eye` multipart hitbox; target check requires the boss to target
  that exact player; permanent `harness_husk_control` test. Result `gt-fix`: all 4 bosses + Husk acquire the target.
- c49a4ce: the framework force-loads only the structure chunk and the GameTest server gives players no simulation
  range, so a boss that chased/teleported into the next chunk froze dead (`deathTime=0`, `entityTicking=false`,
  Lich and Gauntlet in `gt-fix`, `gt-nomove`, `gt-fix2`). A FORCED ticket (radius 5 = entity ticking within 3 chunks)
  around the target stands in for a real player's simulation distance. The Obsidilith's chest appears 75 ticks after
  removal, so loot is polled until the deadline.
- 72047df, b0db95d: loot is searched where the boss died (the Lich teleports 20-35 blocks, once died at y=30, 47 blocks
  away), between kill and removal positions (one Obsidilith fell through the floor after its death blast), counting
  only items dropped since the lethal hit.

Results (7 tests: 4 bosses, `harness_husk_control`, `projectiles_tick`, vanilla `minecraft:always_pass`):
- `gt-fix4` at 72047df: **All 7 required tests passed**. Lich drops ancient_anima, bone, 5 books, diamond;
  Void Blossom crystal_fruit + void_thorn; Obsidilith shulker box `chests/obsidilith` on its pillar; Gauntlet chest
  `chests/gauntlet`. All 4 bosses targeted the player and took player damage (Gauntlet 250 -> 241.2 via the eye).
- Mutation `gt-fix4mut` (lich.json = `{"pools": []}`): **only lich red** ("left no loot 580 ticks after removal"),
  other 6 green; restored with `git checkout`.
- `gt-fix4b` (same commit, rerun): obsidilith red, died at y=46 below the floor -> b0db95d widened the search box.
- Final, `gt-fix5*` at c95a322 (= b0db95d code), one slot hold: `build runGametest` **7/7 pass** (build incl. the 36 unit
  tests green); Lich-loot mutation **only lich red**, restored; two more clean reruns **7/7** and **7/7**.

Still unverified: boss attack behaviour in detail (the tests prove targeting, damage, death sequence and loot, not
that each attack hits or looks right), structures with real players, client rendering, a real client launch.

## Phase 2 client (PC)

Branch `port/26.x-client` (from `port/26.x` a009028). Every client launch on the PC is gated on the owner's game/call
guards (checked before and right before launch, re-checked every 10 s during the run, the game is killed if either
flips), runs with a hard timeout, a hidden window and audio routed to a WAV file. Logs and screenshots live in
`%LOCALAPPDATA%/hermes/work/bomd-port/phase2c/` (PC).

- Dev-only `devdriver` source set (not in the shipped jar: `unzip -l` of the built jar has no devdriver class): a client
  entrypoint that creates a flat creative world and runs a step script (commands, waits, framebuffer screenshots,
  server-side entity probes), plus a mixin that adds `SDL_WINDOW_HIDDEN` to the window flags (26.3 creates its window
  through SDL, not GLFW). Run: `gradlew runDevshots -PdevScript=<file> -PdevOut=<dir>`.
- Restart: rebased onto 48ac0f4; the VM gametest harness is retained unchanged. Dropped superseded 75b2a1f; no gametests rerun.
- Window hiding re-checked against the 26.3 jar with javap: `Window.createWindow` passes flags 0x2020
  (resizable | high pixel density) to `GpuBackend.createWindow(String,int,int,long)`; the devdriver mixin ORs in
  SDL_WINDOW_HIDDEN (0x8). No `SDL_ShowWindow`/`SDL_RaiseWindow` call exists in `Window` or `Minecraft`.
- Restart scope: dev client only. First guard check was busy; no client was launched at this checkpoint.
- PC guard monitor: still waiting on the call guard. No boot log or framebuffer evidence yet. The client is gated again at the Gradle task immediately before it forks the game JVM; each attempt has its own kill-on-close Windows job.
- Final PC restart result: the three-hour budget ended before both guards cleared (`BUDGET: no free launch window remaining`, exit 3). No game JVM started: no boot markers, render exception or render fix. Lich, Obsidilith, Gauntlet and Void Blossom are all unverified on the GPU; no PNGs to copy.
- Follow-up at 616ebe5: forced offline `devdriverClasses build` on the PC, `BUILD SUCCESSFUL in 4m 41s`, 15 tasks executed. JUnit XML: 36 tests, zero failures, errors or skips. No devdriver entries in the production jar. Clean checkout; gametest tree unchanged and no gametests run. Both guards were busy at the final check; this is build proof only.
