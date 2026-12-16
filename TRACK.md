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

## Known risks

- Nothing has run in game yet: a clean compile does not prove mixins apply or that rendering looks right.
- Rendering moved to the 26.3 render-state / submit pipeline and GeckoLib 5; visual parity with 1.21.1 is unverified.
