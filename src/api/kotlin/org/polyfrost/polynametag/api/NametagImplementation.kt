package org.polyfrost.polynametag.api

import net.minecraft.world.entity.Entity

// the mod's side of PolyNametagApi, found through META-INF/services
internal interface NametagImplementation {
    fun style(
        textColor: Int,
        textShadow: Boolean,
        backgroundColor: Int,
        seeThrough: Boolean,
        x: Float,
        y: Float,
        width: Float,
    ): NametagStyle

    fun showsOwnNametag(): Boolean

    fun lowersSneakingNametag(entity: Entity): Boolean

    fun aboveNameHeight(entity: Entity): Float

    fun yieldBackground(yielded: Boolean)

    fun drawsOverTranslucent(): Boolean
}
