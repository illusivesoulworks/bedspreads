# Bedspreads

Bedspreads is a mod that allows players to add banner patterns to their beds, kind of like what they can already do with
shields. This is done simply by crafting a bed with the desired banner. The banner pattern will encompass the entire bed,
so the color of the bed doesn't really matter as much as the color of the banner when they're combined.

## Features

### Recipe

![](https://i.postimg.cc/TYrYYjbM/bedshot.png)

The recipe to craft a decorated bed is to simple place a vanilla bed and a banner of any pattern into a crafting grid in
any shape.

In addition, players can separate them again by crafting the decorated bed by itself. This will yield the original banner
used and will leave the original bed used in the crafting grid.

## Downloads

**CurseForge**
- [![](http://cf.way2muchnoise.eu/short_bedspreads_downloads%20on%20Forge.svg)](https://www.curseforge.com/minecraft/mc-mods/bedspreads/files) [![](http://cf.way2muchnoise.eu/versions/bedspreads.svg)](https://www.curseforge.com/minecraft/mc-mods/bedspreads)
- [![](http://cf.way2muchnoise.eu/short_bedspreads-fabric_downloads%20on%20Fabric.svg)](https://www.curseforge.com/minecraft/mc-mods/bedspreads-fabric/files) [![](http://cf.way2muchnoise.eu/versions/bedspreads-fabric.svg)](https://www.curseforge.com/minecraft/mc-mods/bedspreads-fabric)

## Developing

This branch builds Fabric for Minecraft 26.4 with Java 25. Run `./gradlew build` to create the mod jar in `build/libs/`.
Run `./gradlew runGameTest runClientGameTest` for the server and client tests.
The common and Fabric sources compile together. Forge and NeoForge sources remain in the tree but are not built.
The release workflow uses `./gradlew build publishFabric` to publish the Fabric jar and sources to CurseForge and Modrinth.

**Help! I'm getting Mixin crashes when I try to launch in development on Forge!**

Bedspreads uses Mixins to implement its core features. This may cause issues when depending on
Bedspreads for your project inside a development environment since ForgeGradle/MixinGradle do not yet
support this natively like on the Fabric toolchain. As a workaround, please disable the refmaps in
development by setting the `mixin.env.disableRefMap` JVM argument to `true` in your run
configuration.

## Support

Please report all bugs, issues, and feature requests to the
[issue tracker](https://github.com/illusivesoulworks/bedspreads/issues).

For non-technical support and questions, join the developer's [Discord](https://discord.gg/JWgrdwt).

## License

All source code and assets are licensed under LGPL-3.0-or-later.

## Donations

Donations to the developer can be sent through [Ko-fi](https://ko-fi.com/C0C1NL4O).

## Affiliates

[![BisectHosting](https://i.ibb.co/1G4QPdc/bh-illusive.png)](https://bisecthosting.com/illusive)
