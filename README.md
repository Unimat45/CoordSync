# CoordSync

CoordSync (formerly CoordonatesPlugin / coordonates-finder) is a Spigot/Paper plugin to share your position and save your important named coordinates.

## What is it ?

This is a minecraft bukkit plugin providing new commands to help easily remember special or important places.

## How to use it ?

Download [CoordSync.jar](https://github.com/Unimat45/CoordSync/releases/latest/download/CoordSync.jar) (always the latest release) and put it into the `plugins/` folder. Works on Spigot/Paper servers from **1.8** up to **26.x**.

To update, replace `plugins/CoordSync.jar` with the new one and restart the server. You can also drop the new `CoordSync.jar` into `plugins/update/`: the server swaps it in on the next restart. `/version CoordSync` shows the installed version.

There is 4 new commands available:

	/coord
Broadcasts the players position to everyone in the server

	/save-coord <label...>
Saves current coordinates and world with specified label. Label can have multiple words and is case-insensitive. Saving over an existing label asks for confirmation: run the same command again within 30 seconds to replace it

	/show-coord
Shows the player's saved coordinates only to the player using the command

	/delete-coord <label...>
Deletes one of the player's saved coordinates

Every command has a permission (`coord.use`, `coord.save`, `coord.show`, `coord.delete`, or `coord.*` for all), given to everyone by default.

Saved coordinates are stored in `plugins/CoordSync/locations.yml`, written after every change. If the file can't be read as YAML, it is moved aside to `locations.yml.broken-<date>` and the plugin starts with no saved coordinates.

### Upgrading from 3.0 or older

The plugin used to be called `coordonates-finder`. Remove the old jar (`coord-plugin-<version>.jar`) and add `CoordSync.jar`: on its first start, CoordSync moves your saved coordinates from `plugins/coordonates-finder/` to `plugins/CoordSync/` automatically. Commands and permissions are unchanged.

## How to build from source ?

There is no direct dependencies apart from bukkit itself, so the build steps are pretty easy. **You only need a JDK (17 or newer) installed**, the Gradle wrapper downloads Gradle for you.

After that, only one command is necessery

	./gradlew build

(on Windows: `gradlew.bat build`)

The jar is built as `build/libs/CoordSync.jar`

`build` also runs `compatCheck`, which compiles the plugin against every supported Spigot API version (see `compatMinecraftVersions` in `build.gradle.kts`). To support a new Minecraft version, add it to that list.

The tests run twice: against the oldest supported API (`test`) and the newest one (`testAgainstLatestApi`), since servers bundle different versions of the YAML library.

## License

Copyright (C) 2023-2026 Unimat45

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [LICENSE](LICENSE) file for details.

Releases up to and including 3.0 were published under the MIT License.