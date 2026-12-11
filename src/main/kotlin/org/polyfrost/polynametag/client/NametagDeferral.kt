package org.polyfrost.polynametag.client

//? if = 1.8.9 {
/*import dev.rdh.argentum.api.render.entity.NameTagBatching
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.render.platform.GLX
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.world.entity.Entity

object NametagDeferral {
    private const val FULL_BRIGHT = 15728880
    private const val LIGHT_SPLIT = 65536

    private val queue = ArrayList<Runnable>()
    private var collecting = false
    private val argentum = FabricLoader.getInstance().isModLoaded("argentum") &&
        runCatching {
            Class.forName("dev.rdh.argentum.api.render.entity.NameTagBatching", false, NametagDeferral::class.java.classLoader)
        }.isSuccess

    @JvmStatic
    fun beginEntities() {
        collecting = PolyNametagConfig.isEnabled
        queue.clear()
    }

    @JvmStatic
    fun endEntities() {
        collecting = false
    }

    @JvmStatic
    fun endLevel() {
        collecting = false
        queue.clear()
    }

    @JvmStatic
    fun shouldDefer(): Boolean = collecting

    @JvmStatic
    fun defer(entity: Entity, task: Runnable) {
        val light = if (entity.isOnFire) FULL_BRIGHT else entity.getLightLevel(1.0F)
        queue.add(
            Runnable {
                GLX.multiTexCoord2f(GLX.GL_TEXTURE1, (light % LIGHT_SPLIT).toFloat(), (light / LIGHT_SPLIT).toFloat())
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F)
                task.run()
            }
        )
    }

    @JvmStatic
    fun hasPending(): Boolean = queue.isNotEmpty()

    @JvmStatic
    fun replay() {
        try {
            if (argentum) NameTagBatching.batch(queue) else queue.forEach(Runnable::run)
        } finally {
            queue.clear()
        }
    }
}
*///?}
