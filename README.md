UAS GTNH HexaCord
=================

This repository is maintained by `UAS-technical-server` as a GTNH 1.7.10
compatibility fork of [SimplyRin/HexaCord](https://github.com/SimplyRin/HexaCord).
It is based on upstream commit `5071f659` and is intended only for the
dedicated GTNH 1.7.10 proxy. It is not a general-purpose replacement for
Velocity or current BungeeCord.

## GTNH compatibility changes

- Decode and emit Hodgepodge's trailing four-byte dimension ID on Minecraft
  1.7.10 `JoinGame` packets.
- Pass through NEB's negative clientbound `PLAY` packet ID `-26` without
  treating it as a vanilla packet.
- Handle the 1.7.10 Forge handshake acknowledgement sequence used by GTNH.
- Avoid a null property array in legacy forwarding setup.
- Clear the old GTNH world with intermediate `Respawn` packets, then wait for
  the client to echo a private `KeepAlive` before starting the target
  backend's FML handshake. This prevents GT `BlockMatcher` world-load handlers
  from racing with FML's block/item registry remap.
- Populate the legacy player-list removal packet with the disconnecting
  player's username/display name, avoiding a 1.7.10 encoder NPE that could
  disconnect every player on the backend.
- Rewrite embedded player entity IDs in both directions in 1.7.10 Forge custom
  payloads after a switch, so mods such as Adventure Backpack apply state to
  the client's actual player entity and serverbound mod packets identify the
  backend player, without per-mod whitelists. Forge control (`FML*`,
  `REGISTER`, `UNREGISTER`) and vanilla/proxy control (`MC|*`, `BungeeCord`)
  channels are excluded.
- Build against the published `com.mojang:brigadier:1.0.18` artifact instead
  of the retired `net.md-5:brigadier:1.0.16-SNAPSHOT`.

The proxy keeps the legacy BungeeCord server-switch behaviour: it sends
`Respawn` packets rather than a second `JoinGame` to an already-running
1.7.10 client, and rewrites entity IDs while moving between backends.

## Build

JDK 21 and Maven 3.8 or newer are recommended. The produced classes target
Java 8 bytecode.

```powershell
$env:JAVA_HOME = '<path-to-jdk-21>'
mvn test
mvn -DskipTests package
```

The shaded proxy is written to `bootstrap/target/BungeeCord.jar`.

## Upstream

[HexagonMC/BungeeCord](https://github.com/HexagonMC/BungeeCord) and
[SimplyRin/HexaCord](https://github.com/SimplyRin/HexaCord) provide the
original README and release conventions. The historical upstream text is
kept below.

---

BungeeCord for 1.7/1.8/1.9/1.10/1.11/1.12/1.13/1.14/1.15/1.16/1.17/1.18/1.19/1.20
==========
[![Build Status](https://ci.simplyrin.net/job/HexaCord/badge/icon?style=flat-square)](https://ci.simplyrin.net/job/HexaCord)

This is a fork of md_5's BungeeCord  
https://www.spigotmc.org/threads/1-8-1-9-bungeecord.392/

This version reimplements Minecraft 1.7.10 and basic 1.7.10 Forge support.

Since release 134+, SpongePls is no longer needed when using Sponge-servers within your network!

IMPORTANT: We WON'T fix any 1.7 bugs. 
This fork is designed for keeping your old servers in your network, until your modpacks are available for more recent mc versions.
Most of them are, so get rid of 1.7 fast and move to newer modpacks asap.

PLEASE: Only use this fork if really needed.(1.7 legacy servers.) If you dont need 1.7 or Sponge support, grab original BungeeCord. Link is above.


### Security warning

As your Minecraft servers have to run without authentication (online-mode=false) for BungeeCord to work, this poses a new security risk. Users may connect to your servers directly, under any username they wish to use. The kick "If you wish to use IP forwarding, please enable it in your BungeeCord config as well!" does not protect your Spigot servers.

To combat this, you need to restrict access to these servers for example with a firewall (please see [firewall guide](https://www.spigotmc.org/wiki/firewall-guide/)).


This version is maintained by https://hexagonmc.eu

### Releases can be downloaded here: [Releases](https://github.com/SimplyRin/HexaCord/releases)
```
Modules are automatically downloaded from the releases page.
```

(c) 2012-2023 SpigotMC Pty. Ltd.
