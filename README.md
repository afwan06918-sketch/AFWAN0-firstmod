# Double Hit (Fabric, Minecraft 1.21.11)

Press **P** to toggle. While ON, one left-click on a mob/player sends two hits.
Change the delay between the hits with DELAY_TICKS in DoubleHitClient.java (1 tick = 50 ms).
Rebind the toggle key in Options > Controls > Key Binds > "Double Hit".

## Build
1. JDK 21.
2. Copy the exact versions for 1.21.11 from https://fabricmc.net/develop into gradle.properties / build.gradle.
3. `gradle wrapper`, then `./gradlew build`.
4. Jar is in build/libs/. Put it in .minecraft/mods with Fabric API.

Written without being able to compile it; send build errors and they can be fixed.
Many multiplayer servers treat this as cheating. Use it in singleplayer or where it is allowed.
