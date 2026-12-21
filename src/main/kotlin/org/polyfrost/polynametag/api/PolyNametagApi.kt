package org.polyfrost.polynametag.api

import net.minecraft.world.entity.Entity
import org.polyfrost.polynametag.client.NametagRenderer
//? if = 1.8.9 {
/*import org.polyfrost.polynametag.client.NametagDeferral
import org.polyfrost.polynametag.client.PolyNametagConfig
*///?}

object PolyNametagApi {
    @JvmField
    //? if = 1.8.9 {
    /*val VERSION: Int = 4
    *///?} else {
    val VERSION: Int = 3
    //?}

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

    //? if = 1.8.9 {
    /*@JvmStatic
    fun aboveNameHeight(entity: Entity): Float = NametagRenderer.aboveNameHeight(entity)
    *///?}

    @JvmStatic
    fun yieldBackground(yielded: Boolean) {
        NametagRenderer.backgroundYielded = yielded
    }

    @JvmStatic
    fun drawsOverTranslucent(): Boolean =
        //? if = 1.8.9 {
        /*PolyNametagConfig.isEnabled && !NametagDeferral.shadersActive()
        *///?} else
        false
}
