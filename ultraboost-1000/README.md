# UltraBoost 1000

Standalone Minecraft Forge 1.16.5 client mod. It lives in this subdirectory so the existing Nothing_left project is untouched.

## Build
- Java 8
- Forge 1.16.5-36.2.42
- Run `gradlew build` from this directory (with Gradle wrapper added before release, or use an installed Gradle).

## First milestone
- Client config scaffold.
- Optional background music suppression.

## Planned and not yet implemented
- Frustum/occlusion/entity/chunk visibility profiling and safe culling improvements.
- Particle and weather rendering controls.
- Render-thread and allocation profiling.

Important: vanilla Minecraft already performs frustum and chunk visibility checks. The next culling work must avoid duplicating those checks or hiding gameplay-relevant entities. Occlusion culling requires careful testing because incorrect results can make visible objects disappear.
