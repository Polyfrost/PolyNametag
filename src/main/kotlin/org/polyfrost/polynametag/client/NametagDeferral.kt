package org.polyfrost.polynametag.client

//? if = 1.8.9 {
/*import dev.rdh.argentum.api.render.entity.NameTagBatching
import net.fabricmc.loader.api.FabricLoader

object NametagDeferral {
    private val queue = ArrayList<Runnable>()
    private var inLevel = false
    private var replaying = false
    private val argentum = FabricLoader.getInstance().isModLoaded("argentum") &&
        runCatching {
            Class.forName("dev.rdh.argentum.api.render.entity.NameTagBatching", false, NametagDeferral::class.java.classLoader)
        }.isSuccess

    @JvmStatic
    fun beginLevel() {
        inLevel = PolyNametagConfig.isEnabled
        queue.clear()
    }

    @JvmStatic
    fun endLevel() {
        inLevel = false
        queue.clear()
    }

    @JvmStatic
    fun shouldDefer(): Boolean = inLevel && !replaying

    @JvmStatic
    fun defer(task: Runnable) {
        queue.add(task)
    }

    @JvmStatic
    fun hasPending(): Boolean = queue.isNotEmpty()

    @JvmStatic
    fun replay() {
        replaying = true
        try {
            if (argentum) NameTagBatching.batch(queue) else queue.forEach(Runnable::run)
        } finally {
            queue.clear()
            replaying = false
        }
    }
}
*///?}
