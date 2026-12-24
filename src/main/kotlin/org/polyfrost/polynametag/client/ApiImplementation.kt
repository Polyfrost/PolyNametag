package org.polyfrost.polynametag.client

import net.minecraft.world.entity.Entity
import org.polyfrost.polynametag.api.NametagImplementation
import org.polyfrost.polynametag.api.NametagStyle

internal class ApiImplementation : NametagImplementation {
    override fun style(
        textColor: Int,
        textShadow: Boolean,
        backgroundColor: Int,
        seeThrough: Boolean,
        x: Float,
        y: Float,
        width: Float,
    ): NametagStyle = NametagRenderer.resolve(textColor, textShadow, backgroundColor, seeThrough, x, y, width)

    override fun showsOwnNametag(): Boolean = NametagRenderer.showsOwnNametag()

    override fun lowersSneakingNametag(entity: Entity): Boolean = NametagRenderer.lowersSneakingNametag(entity)

    override fun aboveNameHeight(entity: Entity): Float = NametagRenderer.aboveNameHeight(entity)

    override fun yieldBackground(yielded: Boolean) {
        NametagRenderer.backgroundYielded = yielded
    }

    // only 1.8.9 can draw over translucent blocks, other versions always return false
    @Suppress("FunctionOnlyReturningConstant")
    override fun drawsOverTranslucent(): Boolean =
        //? if = 1.8.9 {
        /*PolyNametagConfig.isEnabled && !NametagDeferral.shadersActive()
        *///?} else
        false
}
