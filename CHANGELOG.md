# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Improved performance with many name tags on screen, mainly with the ping, text color override, or a custom background
- Settings that do nothing because PolyNametag is off, Background is off, or Override text color replaces the ping color are grayed out, and so are the own name tag, ping and hidden HUD options while Remove nametags is on

### Fixed

- Fixed your own name tag disappearing next to text that only contains your name as part of a longer one
- Fixed name tags that other mods style with PolyNametag being dimmer than its own on 26.3 and newer with a dark background

## [1.5.3] - 2026-12-24

### Added

- Name tags can show each player's ping, after the name or on its own line above it
- Added an API method that tells other mods how much space the ping line takes above the name

### Changed

- The config page preview shows the ping, and no longer cuts off name tags with a high padding or height offset
- Improved performance when servers draw their own name tags

### Fixed

- Fixed bars at the edges of name tags with Essential when the background is off

## [1.5.2] - 2026-12-24

### Fixed

- Fixed your own name tag missing on servers that hide it without drawing their own (#60)
- Your own name tag now shows your nickname when a server has you nicked

## [1.5.1] - 2026-12-22

### Changed

- Improved name tag performance with Argentum on 1.8.9

### Fixed

- Fixed dim name tags with ImmediatelyFast
- Fixed your own name tag showing when the server hides it

## [1.5.0] - 2026-12-20

### Added

- The config page now shows a live preview
- Added support for Minecraft 26.4.1

### Changed

- Updated to OneConfig 1.12.1

## [1.4.0] - 2026-12-12

### Added

- Added an API method that tells other mods whether name tags draw over translucent blocks

### Changed

- Rounded backgrounds are cheaper to draw, especially on 1.8.9
- Name tags allocate less memory every frame

### Fixed

- On 1.8.9, name tags are no longer hidden behind water, stained glass and other translucent blocks
- On 26.3+, name tag text is no longer washed out over opaque backgrounds (#33)
- The override text color setting works again
- The show in inventory setting now only hides your own name tag and score, not other players' (#23)

## [1.3.1] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [1.3.0] - 2026-11-30

### Added

- Added an API that lets other mods style name tags without patching PolyNametag
- Other mods can now draw a name tag's background themselves, and PolyNametag leaves it to them

### Fixed

- Hidden name tag text now stays hidden
- On 1.8.9, name tags face the camera in front view
- On 1.8.9, name tags no longer flip upside down when another mod also flips them

## [1.2.7] - 2026-11-24

### Changed

- Player nametags are now hidden in the inventory when nametags are disabled

## [1.2.6] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [1.2.5] - 2026-10-30

### Added

- Added a mod icon (#26)

### Changed

- Wrapped calls now always run the original code, for compatibility with other mods

### Fixed

- On 1.8.9 and 1.21.1, nametag text shows through walls again when the background is off (#31)

## [1.2.4] - 2026-10-13

### Fixed

- On 1.8.9, fixed a vanilla bug with mobs ignoring `CustomNameVisible` sent by servers

## [1.2.3] - 2026-10-12

### Fixed

- Fixed nametag shadows z-fighting on 1.8.9

## [1.2.2] - 2026-10-05

### Changed

- Updated to OneConfig 1.2.10

### Fixed

- Fixed see-through nametags on 26.3
- Fixed background options on 1.21.11–26.2

## [1.2.1] - 2026-10-02

### Added

- Added support for Minecraft 1.8.9 on Ornithe

### Changed

- Optimized performance slightly (again)
- Updated to OneConfig 1.2.8

### Fixed

- Fixed own nametag hiding behind armor stands (#27)

## [1.2.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

### Changed

- Optimized performance slightly
- Renamed Text Type to Text Shadow (#24)
- Updated to OneConfig 1.2.0

## [1.1.1] - 2026-07-24

### Changed

- Updated to OneConfig 1.0.7

### Fixed

- On 26.2, fixed keeping nametags visible while the Minecraft HUD is hidden (F1) not fully working

## [1.1.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2

## [1.0.10] - 2025-12-31

### Fixed

- Fixed more Essential compatibility issues

## [1.0.9] - 2024-12-24

### Fixed

- Fixed Essential compatibility properly

## [1.0.8] - 2024-12-03

### Fixed

- Fixed a crash with Essential

## [1.0.7] - 2024-08-07

### Fixed

- Fixed Essential online indicator not rendering when sneaking or being in the wrong tag
- PolyNametag now checks whether NotSoEssential is installed
- Made the background opacity setting more accurate

## [1.0.6] - 2024-06-29

### Changed

- Updated the OneConfig wrapper

### Fixed

- Fixed nametag lighting
- Fixed Essential indicator showing multiple times
- Fixed self nametag not showing in F1

## [1.0.5] - 2024-06-24

### Fixed

- Fixed migration with Patcher

## [1.0.4] - 2024-06-24

### Fixed

- Fixed Essential indicator being drawn on non-player entities

## [1.0.3] - 2024-06-24

### Added

- Added migration for old Patcher versions

### Fixed

- Fixed nametag showing in first person with shaders

## [1.0.2] - 2024-05-09

### Fixed

- Fixed Levelhead nametag rendering
- Fixed nametags rendering in GUIs

## [1.0.1] - 2024-05-05

### Added

- Added padding and rounded corners to the nametag background
- Added the Offset Essential Indicator feature, which centers the nametag when the player has an Essential indicator drawn

### Fixed

- Fixed nametag overlapping issues
- Fixed compatibility issues with Essential and Patcher

## [1.0.0] - 2023-12-24

### Added

- Initial release
