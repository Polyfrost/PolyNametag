## Unreleased changes
- Added support for Minecraft 26.4-rc-2
- Updated to OneConfig 1.11.1
- Dropped support for Minecraft 1.21.4–1.21.10

## 1.3.0
- Added an API that lets other mods style name tags without patching PolyNametag
- Other mods can now draw a name tag's background themselves, and PolyNametag leaves it to them
- Hidden name tag text now stays hidden
- On 1.8.9, name tags face the camera in front view
- On 1.8.9, name tags no longer flip upside down when another mod also flips them

## 1.2.7
- Hide player nametags in the inventory when nametags are disabled

## 1.2.6
- Updated to OneConfig 1.8.0

## 1.2.5
- fix(legacy/1.21.1): show nametag text through walls when the background is off
- refactor(mixin): call original in wrappers for mod compatibility