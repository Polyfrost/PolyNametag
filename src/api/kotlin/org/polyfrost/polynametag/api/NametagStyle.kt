package org.polyfrost.polynametag.api

/**
 * How PolyNametag draws one line of a name tag with the current settings, from [PolyNametagApi.style].
 *
 * Positions and sizes are in unscaled text pixels in the space of the `x` and `y` passed to [PolyNametagApi.style],
 * with y pointing down. They don't include the user's scale setting. Colors are ARGB.
 */
public class NametagStyle internal constructor(
    /**
     * The color to draw the text with. Hidden text stays hidden, and faint text stays faint. With the background turned
     * off, faint text gets an alpha of up to 128 so that it's still readable. On 1.8.9 and 1.21.1, a requested alpha
     * below 4 means opaque, like in vanilla.
     *
     * On 26.3 and newer, the game draws the background over the text. Faint text there gets brighter the more opaque the
     * background is, except while it's yielded with [PolyNametagApi.yieldBackground].
     */
    public val textColor: Int,
    /**
     * Whether to draw the text with a shadow.
     */
    public val textShadow: Boolean,
    /**
     * The y position of the text, which is the requested one moved by the user's height offset.
     */
    public val textY: Float,
    /**
     * The color to draw the background with. An alpha of 0 means there is no background.
     */
    public val backgroundColor: Int,
    /**
     * Whether PolyNametag replaces vanilla's background with its own shape. On 1.8.9 that is every visible background
     * while the mod is enabled, on newer versions only one with rounded corners or padding.
     */
    public val ownBackground: Boolean,
    /**
     * The left edge of the background, including padding.
     */
    public val backgroundLeft: Float,
    /**
     * The top edge of the background, including padding.
     */
    public val backgroundTop: Float,
    /**
     * The right edge of the background, including padding.
     */
    public val backgroundRight: Float,
    /**
     * The bottom edge of the background, including padding.
     */
    public val backgroundBottom: Float,
    /**
     * The radius of the background's corners, at most half of its shorter side. 0 means square corners, which is always
     * the case without [ownBackground].
     */
    public val cornerRadius: Float,
)
