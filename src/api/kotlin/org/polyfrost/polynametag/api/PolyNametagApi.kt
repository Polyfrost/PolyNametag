package org.polyfrost.polynametag.api

import net.minecraft.world.entity.Entity
import java.util.ServiceLoader

/**
 * Lets other mods draw name tags that match PolyNametag's settings.
 *
 * It works from any client entrypoint on, even if PolyNametag's own hasn't run yet, but the saved settings may not be
 * loaded at that point. Call the functions on the render thread. They read the current settings, so ask again for every
 * frame instead of keeping the result.
 */
public object PolyNametagApi {
    /**
     * The version of the installed API, which goes up whenever something is added. Check it before you use anything
     * newer than version 2: [drawsOverTranslucent] needs 3 and [aboveNameHeight] needs 4.
     */
    // a const would be inlined into callers, which have to read the installed API version
    @Suppress("MayBeConstant")
    @JvmField
    public val VERSION: Int = 4

    // not set by the entrypoint, because other mods' entrypoints can run first
    private val implementation: NametagImplementation =
        ServiceLoader.load(NametagImplementation::class.java, PolyNametagApi::class.java.classLoader).first()

    /**
     * Applies the user's settings to a line of name tag text. With the mod disabled, the result is vanilla's look.
     *
     * Allocates only the returned object, so it can run for every name tag in every frame.
     *
     * @param textColor the ARGB color vanilla would draw the text with
     * @param textShadow whether the text would have a shadow without PolyNametag
     * @param backgroundColor the ARGB color vanilla would draw the background with, 0 for no background
     * @param seeThrough whether this is the pass that is visible through blocks. Only matters on 26.3 and newer, where
     * that pass keeps [textShadow].
     * @param x the left edge of the text in text pixels. Vanilla centers the text, so it's minus half of [width],
     * which 1.8.9 rounds to a whole number.
     * @param y the top edge of the text in text pixels, 0 for nearly every name tag in vanilla
     * @param width the width of the text in text pixels
     */
    @JvmStatic
    public fun style(
        textColor: Int,
        textShadow: Boolean,
        backgroundColor: Int,
        seeThrough: Boolean,
        x: Float,
        y: Float,
        width: Float,
    ): NametagStyle = implementation.style(textColor, textShadow, backgroundColor, seeThrough, x, y, width)

    /**
     * Whether the user wants to see their own name tag. It can still be missing, for example because the server draws
     * its own or because all name tags are turned off.
     */
    @JvmStatic
    public fun showsOwnNametag(): Boolean = implementation.showsOwnNametag()

    /**
     * Whether the name tag of [entity] is lowered because it's sneaking. PolyNametag then draws it 9.375 text pixels
     * further down and hides it behind blocks.
     *
     * Only happens on 1.8.9, newer versions always return false.
     */
    @JvmStatic
    public fun lowersSneakingNametag(entity: Entity): Boolean = implementation.lowersSneakingNametag(entity)

    /**
     * How much further up something above the name tag of [entity] has to go to leave room for the ping line, in text
     * pixels with the user's scale setting applied. Multiply it by vanilla's name tag scale to get blocks: 0.025, or
     * 0.02666667 on 1.8.9.
     *
     * 0 if there is no ping line above the name: the setting is off, the ping is shown after the name, or [entity] isn't
     * in the player list. This doesn't check whether the name tag itself is visible.
     */
    @JvmStatic
    public fun aboveNameHeight(entity: Entity): Float = implementation.aboveNameHeight(entity)

    /**
     * While [yielded] is true, PolyNametag leaves its own background out of name tags, so that the caller can draw one.
     * Text is still styled.
     *
     * This applies to every name tag that is drawn or submitted for rendering in the meantime, so set it back to false
     * right after yours. What is drawn without your background depends on the version:
     * - On 1.8.9, vanilla's unstyled background.
     * - On newer versions, nothing if [NametagStyle.ownBackground] is true, or else the plain background as usual.
     *
     * On 1.8.9, what counts is the moment a name tag is really drawn. While [drawsOverTranslucent] is true, that is after
     * all entities have been rendered.
     */
    @JvmStatic
    public fun yieldBackground(yielded: Boolean) {
        implementation.yieldBackground(yielded)
    }

    /**
     * Whether PolyNametag draws name tags after water, stained glass, and other translucent blocks, so that they stay
     * visible through them. It doesn't while Cera renders with shaders.
     *
     * Only happens on 1.8.9, newer versions always return false.
     */
    @JvmStatic
    public fun drawsOverTranslucent(): Boolean = implementation.drawsOverTranslucent()
}
