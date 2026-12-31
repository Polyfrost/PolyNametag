package org.polyfrost.polynametag.client

import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.polynametag.PolyNametagConstants

object PolyNametagConfig :
    Config("nametag.json", "/assets/polynametag/polynametag_dark.svg", PolyNametagConstants.NAME, Category.QOL) {
    @JvmStatic
    @Switch(title = "polynametag.config.enabled")
    var isEnabled = true

    @JvmStatic
    @Switch(title = "polynametag.config.remove_nametags", description = "polynametag.config.remove_nametags.description")
    var isRemoveNametags = false

    @JvmStatic
    @Slider(title = "polynametag.config.height_offset", min = -10F, max = 10F, step = 0.25F, description = "polynametag.config.height_offset.description")
    var heightOffset = 0.0F
        get() = field.coerceIn(-10F, 10F)

    @JvmStatic
    @Slider(title = "polynametag.config.scale", min = 0.0F, max = 1.0F, step = 0.05F, description = "polynametag.config.scale.description")
    var scale = 1.0F
        get() = field.coerceIn(0.0F, 1.0F)

    @Dropdown(
        title = "polynametag.config.text_shadow",
        options = ["polynametag.config.text_shadow.option.no_shadow", "polynametag.config.text_shadow.option.shadow"],
        description = "polynametag.config.text_shadow.description"
    )
    var textType = 0
        get() = field.coerceIn(0, 1)

    @JvmStatic
    @Switch(title = "polynametag.config.show_own_nametag", description = "polynametag.config.show_own_nametag.description")
    var isShowOwnNametag = true

    @JvmStatic
    @Switch(title = "polynametag.config.show_ping", description = "polynametag.config.show_ping.description")
    var isShowPing = false

    @Dropdown(title = "polynametag.config.ping_position", options = ["polynametag.config.ping_position.option.after_name", "polynametag.config.ping_position.option.above_name"], description = "polynametag.config.ping_position.description")
    var pingPosition = 0
        get() = field.coerceIn(0, 1)

    @Dropdown(
        title = "polynametag.config.ping_color",
        options = [
            "polynametag.config.ping_color.option.by_latency",
            "polynametag.config.ping_color.option.black",
            "polynametag.config.ping_color.option.dark_blue",
            "polynametag.config.ping_color.option.dark_green",
            "polynametag.config.ping_color.option.dark_aqua",
            "polynametag.config.ping_color.option.dark_red",
            "polynametag.config.ping_color.option.dark_purple",
            "polynametag.config.ping_color.option.gold",
            "polynametag.config.ping_color.option.gray",
            "polynametag.config.ping_color.option.dark_gray",
            "polynametag.config.ping_color.option.blue",
            "polynametag.config.ping_color.option.green",
            "polynametag.config.ping_color.option.aqua",
            "polynametag.config.ping_color.option.red",
            "polynametag.config.ping_color.option.light_purple",
            "polynametag.config.ping_color.option.yellow",
            "polynametag.config.ping_color.option.white",
        ],
        description = "polynametag.config.ping_color.description"
    )
    var pingColor = 0
        get() = field.coerceIn(0, 16)

    @JvmStatic
    @Switch(title = "polynametag.config.show_in_inventory")
    var isShowInInventory = false

    @JvmStatic
    @Switch(title = "polynametag.config.hide_entity_nametags_when_hud_hidden", description = "polynametag.config.hide_entity_nametags_when_hud_hidden.description")
    var isHideEntityNametagsInHiddenHud = true

    @JvmStatic
    @Switch(title = "polynametag.config.hide_player_nametags_when_hud_hidden", description = "polynametag.config.hide_player_nametags_when_hud_hidden.description")
    var isHidePlayerNametagsInHiddenHud = true

    @JvmStatic
    @Switch(title = "polynametag.config.hide_armor_stand_nametags_when_hud_hidden", description = "polynametag.config.hide_armor_stand_nametags_when_hud_hidden.description")
    var isHideArmorStandNametagsInHiddenHud = true

    @Switch(title = "polynametag.config.background", description = "polynametag.config.background.description")
    var background = true

    @Color(title = "polynametag.config.background_color", description = "polynametag.config.background_color.description")
    var backgroundColor = PolyColor(0x3F000000)

    @Color(title = "polynametag.config.text_color", description = "polynametag.config.text_color.description")
    var textColor = PolyColor(0xFFFFFFFF.toInt())

    @Switch(title = "polynametag.config.override_text_color", description = "polynametag.config.override_text_color.description")
    var overrideTextColor = false

    @Switch(title = "polynametag.config.rounded_corners", description = "polynametag.config.rounded_corners.description")
    var rounded = false

    @Slider(title = "polynametag.config.corner_radius", min = 0.0F, max = 10.0F, description = "polynametag.config.corner_radius.description", step = 1f)
    var cornerRadius = 3.0F
        get() = field.coerceIn(0.0F, 10.0F)

    @Slider(title = "polynametag.config.padding_x", min = 0.0F, max = 10.0F, description = "polynametag.config.padding_x.description", step = 1f)
    var paddingX = 0.0F
        get() = field.coerceIn(0.0F, 10.0F)

    @Slider(title = "polynametag.config.padding_y", min = 0.0F, max = 10.0F, description = "polynametag.config.padding_y.description", step = 1f)
    var paddingY = 0.0F
        get() = field.coerceIn(0.0F, 10.0F)

    override fun onInitialized(tree: Tree) {
        tree.addMetadata("preview", NametagPreview)
    }

//    private var hasMigratedPatcher = false

    init {
        addDependency("backgroundColor", "background")
//        addDependency("background", "Patcher's Disable Nametag Boxes. Please turn it off to use this feature.") {
//            if (PolyNametagClient.isPatcher && PatcherConfig.disableNametagBoxes) {
//                Property.Display.DISABLED
//            } else {
//                Property.Display.SHOWN
//            }
//        }
//        addDependency("isShowOwnNametag", "Patcher's Show Own Nametag. Please turn it off to use this feature.") {
//            if (PolyNametagClient.isPatcher && PatcherConfig.showOwnNametag) {
//                Property.Display.DISABLED
//            } else {
//                Property.Display.SHOWN
//            }
//        }
        addDependency("isShowInInventory", "isShowOwnNametag")
        addDependency("pingPosition", "isShowPing")
        addDependency("pingColor", "isShowPing")

        addDependency("rounded", "background")
        addDependency("cornerRadius", "rounded")
        addDependency("paddingX", "background")
        addDependency("paddingY", "background")

//        if (!hasMigratedPatcher) {
//            try {
//                Class.forName("club.sk1er.patcher.config.OldPatcherConfig")
//                var didAnything = false
//                if (OldPatcherConfig.shadowedNametagText) {
//                    textType = 1
//                    didAnything = true
//                }
//                if (OldPatcherConfig.disableNametagBoxes) {
//                    background = false
//                    didAnything = true
//                }
//                if (OldPatcherConfig.showOwnNametag) {
//                    isShowOwnNametag = true
//                    didAnything = true
//                }
//
//                hasMigratedPatcher = true
//                save()
//
//                if (didAnything) {
//                    Notifications.enqueue(
//                        Notifications.Type.Info,
//                        "PolyNametag",
//                        "Migrated Patcher settings replaced by PolyNametag. Please check PolyNametag's settings to make sure they are correct."
//                    )
//                }
//            } catch (_: ClassNotFoundException) {
//
//            }
//        }
    }
}
