## 1.5.3
- Name tags can show each player's ping, after the name or on its own line above it
- The config page preview shows the ping, and no longer cuts off name tags with a high padding or height offset
- Fixed bars at the edges of name tags with Essential when the background is off
- Improved performance when servers draw their own name tags
- Added an API method that tells other mods how much space the ping line takes above the name

## 1.5.2
- Fixed your own name tag missing on servers that hide it without drawing their own
- Your own name tag now shows your nickname when a server has you nicked

## 1.5.1
- Fixed dim name tags with ImmediatelyFast
- Fixed your own name tag showing when the server hides it
- Improved name tag performance with Argentum on 1.8.9

## 1.5.0
- The config page now shows a live preview
- Added support for Minecraft 26.4.1
- Updated to OneConfig 1.12.1

## 1.4.0
- On 1.8.9, name tags are no longer hidden behind water, stained glass and other translucent blocks
- Added an API method that tells other mods whether name tags draw over translucent blocks
- On 26.3+, name tag text is no longer washed out over opaque backgrounds
- Rounded backgrounds are cheaper to draw, especially on 1.8.9
- The override text color setting works again
- The show in inventory setting now only hides your own name tag and score, not other players'
- Name tags allocate less memory every frame

## 1.3.1
- Added support for Minecraft 26.4
- Updated to OneConfig 1.11.2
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
