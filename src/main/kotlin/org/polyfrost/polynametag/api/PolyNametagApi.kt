package org.polyfrost.polynametag.api

import net.minecraft.world.entity.Entity
import org.polyfrost.polynametag.client.NametagRenderer
//? if = 1.8.9 {
/*import org.polyfrost.polynametag.client.NametagDeferral
import org.polyfrost.polynametag.client.PolyNametagConfig
*///?}

object PolyNametagApi {
    // a const would be inlined into callers, which have to read the installed API version
    @Suppress("MayBeConstant")
    @JvmField
    val VERSION: Int = 4

    @JvmStatic
    fun style(
        textColor: Int,
        textShadow: Boolean,
        backgroundColor: Int,
        seeThrough: Boolean,
        x: Float,
        y: Float,
        width: Float,
    ): NametagStyle = NametagRenderer.resolve(textColor, textShadow, backgroundColor, seeThrough, x, y, width)

    @JvmStatic
    fun showsOwnNametag(): Boolean = NametagRenderer.showsOwnNametag()

    @JvmStatic
    fun lowersSneakingNametag(entity: Entity): Boolean = NametagRenderer.lowersSneakingNametag(entity)

    @JvmStatic
    fun aboveNameHeight(entity: Entity): Float = NametagRenderer.aboveNameHeight(entity)

    @JvmStatic
    fun yieldBackground(yielded: Boolean) {
        NametagRenderer.backgroundYielded = yielded
    }

    // only 1.8.9 can draw over translucent blocks, other versions always return false
    @Suppress("FunctionOnlyReturningConstant")
    @JvmStatic
    fun drawsOverTranslucent(): Boolean =
        //? if = 1.8.9 {
        /*PolyNametagConfig.isEnabled && !NametagDeferral.shadersActive()
        *///?} else
        false
}
