package org.polyfrost.polynametag.client

//? if > 1.8.9 {
//? if < 1.21.10
//import net.minecraft.world.entity.Entity

object EssentialIcon {
    private const val WIDTH = 9.0F

    //? if >= 1.21.10 {
    private val state = runCatching {
        Class.forName("gg.essential.handlers.OnlineIndicator").getField("currentCosmeticsRenderState")
    }.getOrNull()

    private val offset = state?.let { offsetMethod(it.type) }

    @JvmStatic
    fun width(): Float = width { state?.get(null) }
    //?} else {
    /*private val drawingPlayerName = runCatching {
        Class.forName("gg.essential.handlers.OnlineIndicator").getMethod("currentlyDrawingPlayerEntityName")
    }.getOrNull()

    private val offset = drawingPlayerName?.let { offsetMethod(Entity::class.java) }

    @JvmStatic
    fun width(entity: Entity): Float = width { entity.takeIf { drawingPlayerName?.invoke(null) == true } }
    *///?}

    // reflection only returns the raw type, Essential declares the field as ThreadLocal<Boolean>
    @Suppress("UNCHECKED_CAST")
    private val drawingName = runCatching {
        Class.forName("gg.essential.handlers.OnlineIndicator").getField("currentlyDrawingPlayerEntityName").get(null) as ThreadLocal<Boolean>
    }.getOrNull()

    /**
     * Essential puts its icon on every line drawn before it sees the vanilla name call return, including the ping line.
     */
    @JvmStatic
    fun endName() {
        drawingName?.set(false)
        //? if >= 1.21.10
        state?.set(null, null)
    }

    private fun offsetMethod(type: Class<*>) = runCatching {
        Class.forName("gg.essential.cosmetics.IconCosmeticRenderer").getMethod("getNameplateXOffset", type)
    }.getOrNull()

    private val renderer = offset?.let { runCatching { it.declaringClass.getField("INSTANCE").get(null) }.getOrNull() }

    private inline fun width(player: () -> Any?): Float {
        val method = offset ?: return 0.0F
        return runCatching {
            player()?.let { method.invoke(renderer, it) as Float }?.takeIf { it > 0.0F }?.let { WIDTH }
        }.getOrNull() ?: 0.0F
    }
}
//?}
