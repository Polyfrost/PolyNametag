package org.polyfrost.polynametag.client

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager
import dev.rdh.argentum.api.render.entity.NameTagBatching
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.render.platform.GLX
import net.minecraft.world.entity.Entity
import java.util.function.BooleanSupplier

object NametagDeferral {
    private const val FULL_BRIGHT = 15728880
    private const val LIGHT_SPLIT = 65536

    private val queue = ArrayList<Runnable>()
    private var collecting = false
    private var burning = false
    private val cera = FabricLoader.getInstance().isModLoaded("cera")
    private var ceraShaders: BooleanSupplier? = null
    private val argentum = FabricLoader.getInstance().isModLoaded("argentum") &&
        runCatching {
            Class.forName("dev.rdh.argentum.api.render.entity.NameTagBatching", false, NametagDeferral::class.java.classLoader)
        }.isSuccess

    internal fun shadersActive(): Boolean {
        if (!cera) return false
        val shaders = ceraShaders ?: (FabricLoader.getInstance().getObjectShare().get("cera:shaders") as? BooleanSupplier)
            ?.also { ceraShaders = it }
            ?: return false
        return shaders.asBoolean
    }

    @JvmStatic
    fun beginEntities() {
        collecting = PolyNametagConfig.isEnabled && !shadersActive()
        clear()
    }

    @JvmStatic
    fun endEntities() {
        collecting = false
    }

    @JvmStatic
    fun endLevel() {
        collecting = false
        clear()
    }

    @JvmStatic
    fun shouldDefer(): Boolean = collecting

    @JvmStatic
    fun defer(entity: Entity, x: Double, y: Double, z: Double, task: Runnable) {
        val light = if (entity.isOnFire) FULL_BRIGHT else entity.getLightLevel(1.0F)
        val onFire = entity.shouldRenderOnFire()
        val width = entity.width
        burning = burning || onFire
        queue.add(
            Runnable {
                GLX.multiTexCoord2f(GLX.GL_TEXTURE1, (light % LIGHT_SPLIT).toFloat(), (light / LIGHT_SPLIT).toFloat())
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F)
                if (onFire) {
                    FireNametagOffset.draw(x.toFloat(), y.toFloat(), z.toFloat(), width, task)
                } else {
                    task.run()
                }
            }
        )
    }

    @JvmStatic
    fun hasPending(): Boolean = queue.isNotEmpty()

    @JvmStatic
    fun replay() {
        if (burning) FireNametagOffset.captureCamera()
        try {
            if (argentum) NameTagBatching.batch(queue) else queue.forEach(Runnable::run)
        } finally {
            clear()
        }
    }

    private fun clear() {
        queue.clear()
        burning = false
    }
}
*///?}
