# MinecartSpawnerRevived
Reviving Minecart Spawner with bug fixes and small improvements!

Support with Minecraft 1.20.x-26.x for Fabric/NeoForge

Download on [Modrinth](https://modrinth.com/mod/minecart-spawner-revived)/[CurseForge](https://curseforge.com/minecraft/mc-mods/minecart-spawner-revived)

### List of bug fixes
- Send a request `SpawnData` packet to the server when an entity is created on the client side.
- Re-added mob renderer for the Spawner Minecart.
    - Resolves [MC-65065](https://bugs.mojang.com/browse/MC-65065).
- Fix Spawner Minecart spawner particles position. [MC-66894](https://bugs.mojang.com/browse/MC-66894).
- Fix Spawn Eggs cannot be used on Spawner Minecart to change entity to spawn. [MC-110427](https://bugs.mojang.com/browse/MC-110427).
- Add experience orb drop when Spawner Minecart is destroyed by a player. Same as regular spawner block. No bug reported yet.

### Installation
Make sure to install on both client and server side for a better result!
- Install Fabric Loader (with [Fabric API](https://modrinth.com/mod/fabric-api)) or NeoForge
- Copy mod into `mods` folder