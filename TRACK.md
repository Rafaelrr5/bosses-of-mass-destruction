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
