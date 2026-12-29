package org.polyfrost.polynametag.client

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
//? if > 1.8.9 {
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import net.minecraft.util.Unit
import org.joml.Quaternionfc
import org.joml.Vector3f
import java.util.Optional
//?}
//? if >= 26.3 {
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink
//?}
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
//? if > 1.8.9 {
import net.minecraft.world.entity.Display
import net.minecraft.world.scores.Team
//?} else {
/*import net.minecraft.client.gui.screen.game.inventory.PlayerInventoryScreen
import net.minecraft.scoreboard.team.AbstractTeam as Team
import net.minecraft.text.LiteralText
*///?}
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.scores.PlayerTeam
import org.polyfrost.polynametag.api.NametagStyle
import java.lang.ref.WeakReference
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
//? if = 1.8.9
//import kotlin.math.roundToInt
import kotlin.math.sin

object NametagRenderer {
    //? if = 1.8.9
    //private const val FRONT_PERSPECTIVE = 2
    private const val CORNER_SEGMENTS = 8

    private const val ARC_POINTS = CORNER_SEGMENTS + 1

    private const val MAX_QUAD_FLOATS = (CORNER_SEGMENTS * 2 + 1) * 8

    private const val HEAD_SEARCH_RADIUS = 0.75
    private const val HEAD_SEARCH_TOP = 1.25

    private const val SEE_THROUGH_TEXT_ALPHA = 0x80

    private const val VISIBLE_TEXT_ALPHA = 26

    private const val PREVIEW_PING = 42

    private val USERNAME = Regex("[A-Za-z0-9_]{1,16}")

    //? if >= 1.21.8 {
    private const val OPAQUE_TEXT_ALPHA_BELOW = 0
    //?} else
    //private const val OPAQUE_TEXT_ALPHA_BELOW = 4

    // Swapped for a reset because color codes also clear bold and italic
    private val COLOR_CODE = Regex("§[0-9a-fA-F]")

    //? if = 1.8.9
    //private val PING_SUFFIX = Regex(" ?§[0-9a-f]\\d+ ms$")

    const val BACKGROUND_DEPTH = -0.01F

    const val LEGACY_BACKGROUND = 0x40000000

    const val LEGACY_SEE_THROUGH_TEXT = 0x20FFFFFF

    @JvmStatic
    var backgroundYielded: Boolean = false

    /**
     * The RGB color of the name being drawn. Only set on 1.8.9.
     */
    @JvmStatic
    var nameColor: Int? = null
        private set

    // cos at each band edge and sin at each band midpoint of a quarter arc, for the band decomposition
    private val BAND_COS = FloatArray(ARC_POINTS)
    private val BAND_SIN = FloatArray(CORNER_SEGMENTS)

    private val quadScratch = FloatArray(MAX_QUAD_FLOATS)
    private val rectScratch = FloatArray((CORNER_SEGMENTS * 2 + 1) * 4)

    init {
        for (s in 0..CORNER_SEGMENTS) {
            BAND_COS[s] = cos(Math.PI * 0.5 * s / CORNER_SEGMENTS).toFloat()
        }
        for (s in 0 until CORNER_SEGMENTS) {
            BAND_SIN[s] = sin(Math.PI * 0.5 * (s + 0.5) / CORNER_SEGMENTS).toFloat()
        }
    }

    private fun backgroundRadius(x0: Float, x1: Float, y0: Float, y1: Float): Float = if (PolyNametagConfig.rounded) {
        min(PolyNametagConfig.cornerRadius, min((x1 - x0) / 2.0F, (y1 - y0) / 2.0F))
    } else {
        0.0F
    }

    private fun useCustomBackground(): Boolean {
        if (!PolyNametagConfig.isEnabled || !PolyNametagConfig.background) {
            return false
        }
        return PolyNametagConfig.rounded || PolyNametagConfig.paddingX > 0.0F || PolyNametagConfig.paddingY > 0.0F
    }

    @JvmStatic
    @JvmOverloads
    fun resolve(
        color: Int,
        shadow: Boolean,
        vanillaBackground: Int,
        seeThrough: Boolean,
        x: Float,
        y: Float,
        width: Float,
        iconWidth: Float = 0.0F,
        nameColor: Int? = null,
    ): NametagStyle {
        val textY = translateY(y)
        val background = backgroundColor(vanillaBackground, nameColor)
        //? if = 1.8.9 {
        /*val ownBackground = PolyNametagConfig.isEnabled && (background ushr 24) != 0
        val drawnBackground = background
        *///?} else {
        val ownBackground = useCustomBackground() && (background ushr 24) != 0
        val drawnBackground = if (ownBackground) PolyNametagConfig.backgroundColor.argb else background
        //?}
        //? if >= 26.3 {
        val drawnShadow = if (seeThrough) shadow else textShadow(shadow)
        //?} else
        //val drawnShadow = textShadow(shadow)

        val paddingX = if (ownBackground) PolyNametagConfig.paddingX else 0.0F
        val paddingY = if (ownBackground) PolyNametagConfig.paddingY else 0.0F
        val coversIcon = ownBackground && iconWidth > 0.0F
        val left = x - 1.0F - paddingX - if (coversIcon) iconWidth else 0.0F
        val top = (if (coversIcon) min(textY, 0.0F) else textY) - 1.0F - paddingY
        //? if = 1.8.9 {
        /*val right = if (ownBackground) x + width + paddingX else 1.0F - x
        val bottom = if (ownBackground) textY + 9.0F + paddingY else textY + 8.0F
        *///?} else {
        val right = x + width + paddingX
        val bottom = (if (coversIcon) max(textY, 0.0F) else textY) + 9.0F + paddingY
        //?}

        return NametagStyle(
            textColor = textColor(color),
            textShadow = drawnShadow,
            textY = textY,
            backgroundColor = drawnBackground,
            ownBackground = ownBackground,
            backgroundLeft = left,
            backgroundTop = top,
            backgroundRight = right,
            backgroundBottom = bottom,
            cornerRadius = if (ownBackground) backgroundRadius(left, right, top, bottom) else 0.0F,
        )
    }

    @JvmStatic
    fun showsOwnNametag(): Boolean = PolyNametagConfig.isEnabled && PolyNametagConfig.isShowOwnNametag

    // only 1.8.9 lowers sneaking nametags, other versions ignore the entity and return false
    @Suppress("FunctionOnlyReturningConstant", "UnusedParameter")
    @JvmStatic
    fun lowersSneakingNametag(entity: Entity): Boolean =
        //? if = 1.8.9 {
        /*PolyNametagConfig.isEnabled && entity.isSneaking
        *///?} else
        false

    @JvmStatic
    fun cameraPitch(pitch: Float): Float {
        //? if = 1.8.9 {
        /*val dispatcher = Minecraft.getInstance().entityRenderDispatcher
        if (!PolyNametagConfig.isEnabled || dispatcher.options?.perspective != FRONT_PERSPECTIVE) return pitch
        val cached = dispatcher.cameraPitch
        if (pitch != cached && pitch != -cached) return pitch
        val actual = dispatcher.camera?.xRot ?: 0f
        if (pitch == 0f || actual == 0f) return if (pitch == cached) -pitch else pitch
        return if ((pitch > 0f) == (actual > 0f)) -pitch else pitch
        *///?} else
        return pitch
    }

    @JvmStatic
    fun backgroundQuadBuffer(): FloatArray = quadScratch

    @JvmStatic
    fun backgroundQuads(style: NametagStyle): Int {
        val x0 = style.backgroundLeft
        val x1 = style.backgroundRight
        val y0 = style.backgroundTop
        val y1 = style.backgroundBottom

        val radius = style.cornerRadius

        val out = quadScratch

        if (radius <= 0.0F) {
            out[0] = x0
            out[1] = y1
            out[2] = x1
            out[3] = y1
            out[4] = x1
            out[5] = y0
            out[6] = x0
            out[7] = y0
            return 8
        }

        // Mirrored top and bottom strips between neighbouring arc points, then the middle rect
        var o = 0
        for (k in 0 until CORNER_SEGMENTS) {
            val inner = radius - radius * BAND_COS[CORNER_SEGMENTS - k]
            val outer = radius - radius * BAND_COS[CORNER_SEGMENTS - k - 1]
            val innerInset = radius - radius * BAND_COS[k]
            val outerInset = radius - radius * BAND_COS[k + 1]
            o = strip(out, o, y0 + inner, innerInset, y0 + outer, outerInset, x0, x1)
            o = strip(out, o, y1 - outer, outerInset, y1 - inner, innerInset, x0, x1)
        }
        out[o++] = x0
        out[o++] = y1 - radius
        out[o++] = x1
        out[o++] = y1 - radius
        out[o++] = x1
        out[o++] = y0 + radius
        out[o++] = x0
        out[o++] = y0 + radius
        return o
    }

    // Same corner order as the plain rect, so it isn't culled
    private fun strip(out: FloatArray, start: Int, lowY: Float, lowInset: Float, highY: Float, highInset: Float, x0: Float, x1: Float): Int {
        var o = start
        out[o++] = x0 + lowInset
        out[o++] = lowY
        out[o++] = x1 - lowInset
        out[o++] = lowY
        out[o++] = x1 - highInset
        out[o++] = highY
        out[o++] = x0 + highInset
        out[o++] = highY
        return o
    }

    @JvmStatic
    fun backgroundRectBuffer(): FloatArray = rectScratch

    // 26.3 builds text backgrounds from Font.prepareBackground, which only produces axis-aligned
    // rects, so rounded corners are approximated by horizontal bands. Writes x0/y0/x1/y1 per rect.
    @JvmStatic
    fun backgroundRects(style: NametagStyle): Int {
        val x0 = style.backgroundLeft
        val x1 = style.backgroundRight
        val y0 = style.backgroundTop
        val y1 = style.backgroundBottom

        val radius = style.cornerRadius
        val out = rectScratch

        if (radius <= 0.0F) {
            out[0] = x0
            out[1] = y0
            out[2] = x1
            out[3] = y1
            return 4
        }

        var o = 0
        out[o++] = x0
        out[o++] = y0 + radius
        out[o++] = x1
        out[o++] = y1 - radius
        for (i in 0 until CORNER_SEGMENTS) {
            val top = radius - radius * BAND_COS[i]
            val bottom = radius - radius * BAND_COS[i + 1]
            val inset = radius - radius * BAND_SIN[i]
            out[o++] = x0 + inset
            out[o++] = y0 + top
            out[o++] = x1 - inset
            out[o++] = y0 + bottom
            out[o++] = x0 + inset
            out[o++] = y1 - bottom
            out[o++] = x1 - inset
            out[o++] = y1 - top
        }
        return o
    }

    @JvmStatic
    fun textColor(original: Int): Int {
        if (!PolyNametagConfig.isEnabled) {
            return original
        }

        val color = PolyNametagConfig.textColor.argb
        //~ if < 26.3 'alphaOverBackground(original ushr 24)' -> 'original ushr 24'
        val originalAlpha = alphaOverBackground(original ushr 24)
        if (originalAlpha in OPAQUE_TEXT_ALPHA_BELOW until VISIBLE_TEXT_ALPHA) {
            return color.withAlpha(originalAlpha)
        }
        return if (originalAlpha in 1..254) {
            // Older versions draw see-through text too faintly to read without the background behind it
            val maxAlpha = if (PolyNametagConfig.background) {
                originalAlpha
            } else {
                originalAlpha.coerceAtLeast(SEE_THROUGH_TEXT_ALPHA)
            }
            color.withAlpha((color ushr 24).coerceAtMost(maxAlpha))
        } else {
            color
        }
    }

    //? if >= 26.3 {
    // Use vanilla's 26.3+ text opacity formula to account for the background being drawn over text
    private fun alphaOverBackground(original: Int): Int {
        if (!PolyNametagConfig.background || backgroundYielded || original < VISIBLE_TEXT_ALPHA) {
            return original
        }
        val backgroundAlpha = (PolyNametagConfig.backgroundColor.argb ushr 24) / 255.0F
        val textAlpha = ((backgroundAlpha + 0.75F) * 0.5F * 255.0F).toInt()
        return original.coerceAtLeast(textAlpha)
    }
    //?}

    //? if > 1.8.9 {
    @JvmStatic
    fun overrideTextColor(original: Component): Component {
        if (!PolyNametagConfig.isEnabled || !PolyNametagConfig.overrideTextColor) {
            return original
        }
        val result = Component.empty()
        //~ if < 26.4 'visitWithoutResult' -> 'visit'
        original.visitWithoutResult(
            FormattedText.StyledContentConsumer<Unit> { style, text ->
                result.append(Component.literal(COLOR_CODE.replace(text, "§r")).setStyle(style.withColor(null as TextColor?)))
                Optional.empty()
            },
            Style.EMPTY
        )
        return result
    }
    //?} else {
    /*// Must see the name before overrideTextColor removes its colors
    @JvmStatic
    fun rememberNameColor(text: String) {
        if (!PolyNametagConfig.teamColorBackground) return
        val name = if (showsPing()) PING_SUFFIX.replace(text, "") else text
        // The ping line is drawn right after its name and keeps the name's color
        if (name.isNotEmpty()) nameColor = name.mostUsedColor()
    }

    @JvmStatic
    fun overrideTextColor(original: String): String {
        if (!PolyNametagConfig.isEnabled || !PolyNametagConfig.overrideTextColor) {
            return original
        }
        return COLOR_CODE.replace(original, "§r")
    }
    *///?}

    //? if > 1.8.9 {
    @JvmStatic
    fun withPing(player: Entity, name: Component?): Component? {
        if (pingAbove()) return name
        val ping = ping(player) ?: return name
        return name?.let { appendPing(it, ping) }
    }

    @JvmStatic
    fun pingLine(player: Entity?): Component? {
        if (player == null || !pingAbove()) return null
        val ping = ping(player) ?: return null
        return pingText(ping)
    }

    @JvmStatic
    fun pingLine(entityId: Int): Component? =
        if (PolyNametagConfig.isShowPing && pingAbove()) pingLine(Minecraft.getInstance().level?.getEntity(entityId)) else null

    private fun appendPing(name: Component, ping: Int): Component = Component.empty().append(name).append(" ").append(pingText(ping))

    private fun pingText(ping: Int): Component = Component.literal("$ping ms").withStyle(pingColor(ping))

    // Follows the camera's up axis, since a world-space offset flattens when looking up or down and the lines overlap
    @JvmStatic
    fun moveToPingLine(poseStack: PoseStack, cameraOrientation: Quaternionfc) {
        val offset = cameraOrientation.transform(Vector3f(0.0F, pingLineOffset(0.025F), 0.0F))
        poseStack.translate(offset.x, offset.y, offset.z)
    }
    //?} else {
    /*@JvmStatic
    fun withPing(player: Entity, name: String): String {
        if (pingAbove()) return name
        val ping = ping(player) ?: return name
        return appendPing(name, ping)
    }

    @JvmStatic
    fun pingLine(player: Entity): String? {
        if (!pingAbove()) return null
        val ping = ping(player) ?: return null
        return pingText(ping)
    }

    private fun appendPing(name: String, ping: Int): String = "$name ${pingText(ping)}"

    private fun pingText(ping: Int): String = "${pingColor(ping)}$ping ms"
    *///?}

    /**
     * The name, then the ping line if it goes above. Uses a sample ping outside of a world.
     */
    //~ if = 1.8.9 'Component' -> 'String'
    fun previewLines(player: Entity?, name: Component): List<Component> {
        if (!showsPing()) return listOf(name)
        val ping = player?.let { ping(it) } ?: PREVIEW_PING
        return if (pingAbove()) listOf(name, pingText(ping)) else listOf(appendPing(name, ping))
    }

    @JvmStatic
    fun pingLineOffset(lineScale: Float): Float =
        pingLineGap() * lineScale * if (PolyNametagConfig.isEnabled) PolyNametagConfig.scale else 1.0F

    fun pingLineGap(): Float {
        val paddingY = if (PolyNametagConfig.isEnabled && (backgroundColor(vanillaBackground(), nameColor) ushr 24) != 0) PolyNametagConfig.paddingY else 0.0F
        return 9.0F * 1.15F + 2.0F * paddingY
    }

    @JvmStatic
    fun aboveNameHeight(entity: Entity): Float = if (showsPingAbove() && listedPing(entity) >= 0) pingLineOffset(1.0F) else 0.0F

    fun showsPingAbove(): Boolean = showsPing() && pingAbove()

    private fun pingAbove(): Boolean = PolyNametagConfig.pingPosition == 1

    private fun showsPing(): Boolean = PolyNametagConfig.isEnabled && PolyNametagConfig.isShowPing && !PolyNametagConfig.isRemoveNametags

    private fun ping(player: Entity): Int? = if (showsPing()) listedPing(player).takeIf { it >= 0 } else null

    //~ if = 1.8.9 'latency' -> 'ping'
    private fun listedPing(player: Entity): Int = Minecraft.getInstance().connection?.getPlayerInfo(player.uuid)?.latency ?: -1

    private fun pingColor(ping: Int): ChatFormatting = if (PolyNametagConfig.pingColor > 0) {
        ChatFormatting.values()[PolyNametagConfig.pingColor - 1]
    } else when {
        ping < 50 -> ChatFormatting.GREEN
        ping < 100 -> ChatFormatting.DARK_GREEN
        ping < 150 -> ChatFormatting.YELLOW
        ping < 250 -> ChatFormatting.GOLD
        else -> ChatFormatting.RED
    }

    //? if >= 26.3 {
    // 26.3 renders nametags through TextFeatureRenderer, which is shared with signs, text displays and map
    // labels, so nametag text is wrapped on submission to stay identifiable once it reaches the renderer
    private class NametagText(
        private val delegate: FormattedCharSequence,
        val style: NametagStyle,
    ) : FormattedCharSequence {
        override fun accept(sink: FormattedCharSink): Boolean = delegate.accept(sink)
    }

    @JvmStatic
    fun markNametagText(text: FormattedCharSequence, style: NametagStyle): FormattedCharSequence = NametagText(text, style)

    @JvmStatic
    fun nametagStyle(text: FormattedCharSequence): NametagStyle? = (text as? NametagText)?.style
    //?}

    //? if > 1.8.9 {
    private fun ownsBackground(background: Int): Boolean = useCustomBackground() && (background ushr 24) != 0

    @JvmStatic
    fun vanillaBackgroundColor(vanillaBackground: Int): Int {
        val background = backgroundColor(vanillaBackground)
        return if (ownsBackground(background)) 0 else background
    }

    @JvmStatic
    fun ownBackgroundStyle(color: Int, vanillaBackground: Int, seeThrough: Boolean, x: Float, y: Float, iconWidth: Float): NametagStyle? {
        if (!ownsBackground(backgroundColor(vanillaBackground))) {
            return null
        }
        return resolve(color, false, vanillaBackground, seeThrough, x, y, -2.0F * x, iconWidth)
    }
    //?}

    fun vanillaBackground(): Int =
        //? if > 1.8.9 {
        Minecraft.getInstance().options.getBackgroundColor(0.25F)
        //?} else
        //LEGACY_BACKGROUND

    private fun backgroundColor(original: Int, nameColor: Int? = null): Int {
        if (!PolyNametagConfig.isEnabled) {
            return original
        }

        if (!PolyNametagConfig.background || original == 0) {
            return 0
        }

        val color = configuredBackground(nameColor)
        val originalAlpha = original ushr 24
        return if (originalAlpha in 1..32) {
            color.withAlpha((color ushr 24).coerceAtMost(originalAlpha))
        } else {
            color
        }
    }

    // only 1.8.9 has the team color setting, other versions ignore the name color
    @Suppress("UnusedParameter")
    private fun configuredBackground(nameColor: Int?): Int {
        //? if = 1.8.9 {
        /*if (PolyNametagConfig.teamColorBackground && nameColor != null) {
            return nameColor.withAlpha((PolyNametagConfig.teamColorOpacity * 2.55F).roundToInt())
        }
        *///?}
        return PolyNametagConfig.backgroundColor.argb
    }

    @JvmStatic
    fun translateY(original: Float): Float {
        if (!PolyNametagConfig.isEnabled) {
            return original
        }

        return original - PolyNametagConfig.heightOffset
    }

    @JvmStatic
    fun textShadow(original: Boolean): Boolean {
        if (!PolyNametagConfig.isEnabled) {
            return original
        }

        return PolyNametagConfig.textType != 0
    }

    @JvmStatic
    fun currentPlayer(): Entity? = Minecraft.getInstance().player

    // compares identity because entities are equal by ID, which another mod's fake player can share
    @JvmStatic
    fun isCurrentPlayer(entity: Entity): Boolean = entity === Minecraft.getInstance().player

    /**
     * The local player keeps the account name while a server has them nicked. Only their player list entry has the
     * nickname. Names that aren't valid usernames are skipped, since servers use those to sort the player list.
     */
    private fun ownNickname(): String? {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return null
        val listed = minecraft.connection?.getPlayerInfo(player.uuid)?.profile?.name
        //~ if = 1.8.9 'player.scoreboardName' -> 'player.name'
        return listed?.takeIf { it != player.scoreboardName && USERNAME.matches(it) }
    }

    private fun ownTeam(player: LivingEntity) =
        //? if > 1.8.9 {
        ownNickname()?.let { player.level().scoreboard.getPlayersTeam(it) } ?: player.team
        //?} else
        //ownNickname()?.let { player.world.scoreboard.getTeamOfMember(it) } ?: player.team

    @JvmStatic
    fun ownDisplayName(original: Component, entity: Entity): Component {
        if (!PolyNametagConfig.isEnabled || entity !== currentPlayer()) return original
        val nickname = ownNickname() ?: return original
        val team = ownTeam(entity as LivingEntity)
        //? if > 1.8.9 {
        return PlayerTeam.formatNameForTeam(team, Component.literal(nickname))
        //?} else
        //return LiteralText(PlayerTeam.getMemberDisplayName(team, nickname))
    }

    /**
     * Vanilla skips the team check for the local player, and Mixin_EnableSelfNametag overrides its passenger check.
     * Servers that draw custom nametags hide the vanilla one through those same signals, but some send them without drawing
     * a replacement. The signals only decide whether the replacement has to contain the player's name.
     */
    @JvmStatic
    fun serverHidesOwnNametag(player: LivingEntity): Boolean {
        val team = ownTeam(player)
        val vanillaHidden = if (team == null) {
            //~ if = 1.8.9 'player.isVehicle' -> 'player.rider != null'
            player.isVehicle
        } else {
            val visibility = team.nameTagVisibility
            visibility == Team.Visibility.NEVER || visibility == Team.Visibility.HIDE_FOR_OWN_TEAM
        }
        return hasServerNametag(player, vanillaHidden)
    }

    private var searchedEntity = WeakReference<Entity>(null)
    private var searchedTick = 0
    private var searchedAnyText = false
    private var serverNametag = false

    /**
     * With [anyText], every text near the head counts, since servers may show a nickname or styled letters.
     * Searches once per tick because this runs every frame, so the result can be up to one tick old.
     */
    @JvmStatic
    fun hasServerNametag(entity: Entity, anyText: Boolean): Boolean {
        val tick = entity.tickCount
        if (searchedEntity.get() !== entity) {
            searchedEntity = WeakReference(entity)
        } else if (searchedTick == tick && searchedAnyText == anyText) {
            return serverNametag
        }
        searchedTick = tick
        searchedAnyText = anyText
        serverNametag = findServerNametag(entity, anyText)
        return serverNametag
    }

    private fun findServerNametag(entity: Entity, anyText: Boolean): Boolean {
        //~ if = 1.8.9 'entity.level()' -> 'entity.world'
        val level = entity.level()
        val box = AABB(
            entity.x - HEAD_SEARCH_RADIUS,
            //~ if = 1.8.9 'bbHeight' -> 'height'
            entity.y + entity.bbHeight * 0.5,
            entity.z - HEAD_SEARCH_RADIUS,
            entity.x + HEAD_SEARCH_RADIUS,
            //~ if = 1.8.9 'bbHeight' -> 'height'
            entity.y + entity.bbHeight + HEAD_SEARCH_TOP,
            entity.z + HEAD_SEARCH_RADIUS
        )
        //~ if = 1.8.9 'entity.scoreboardName' -> 'entity.name'
        val name = entity.scoreboardName
        val nickname = if (entity === currentPlayer()) ownNickname() else null
        return level.getEntities(entity, box) {
            val text = if (it !== entity) ChatFormatting.stripFormatting(nametagText(it)) else null
            //~ if = 1.8.9 'it.vehicle' -> 'it?.vehicle'
            val vehicle = it.vehicle
            if (text == null) false
            // Text riding another player is that player's nametag
            else if (anyText) text.isNotBlank() && (vehicle === entity || vehicle !is Player)
            else text.containsName(name) || nickname != null && text.containsName(nickname)
        }.isNotEmpty()
    }

    private fun nametagText(entity: Entity?): String? = when (entity) {
        //? if > 1.8.9
        is Display.TextDisplay -> entity.textRenderState()?.text()?.string

        //~ if = 1.8.9 'entity.customName?.string' -> 'entity.customName'
        is ArmorStand -> if (entity.isCustomNameVisible) entity.customName?.string else null

        else -> null
    }

    @JvmStatic
    fun isInventoryScreenOpen(): Boolean {
        val screen = /*? if >= 26.2 {*/ Minecraft.getInstance().gui.screen() /*?} else {*/ /*Minecraft.getInstance().screen *//*?}*/
        //? if > 1.8.9 {
        return screen is InventoryScreen || screen is CreativeModeInventoryScreen
        //?} else
        //return screen is PlayerInventoryScreen
    }

    private fun Int.withAlpha(alpha: Int): Int = (this and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
