package org.polyfrost.polynametag.client

//? if > 1.8.9 && < 26.2 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
//? if >= 1.21.8 {
import com.mojang.blaze3d.systems.RenderSystem
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL30
*///?}
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
//? if >= 1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderType
//?} else
/*import net.minecraft.client.renderer.RenderType*/

object NametagDeferral {
    private const val BUFFER_SIZE = 1 shl 16

    private val seeThroughSource by lazy { DeferredSource() }
    private val normalSource by lazy { DeferredSource() }
    private var opaqueDepth: TextureTarget? = null
    private var inLevel = false
    private var pending = false
    private var depthCaptured = false

    @JvmStatic
    fun isActive(): Boolean = inLevel

    @JvmStatic
    fun beginLevel() {
        inLevel = PolyNametagConfig.isEnabled
        pending = false
        depthCaptured = false
    }

    @JvmStatic
    fun endLevel() {
        flush()
        inLevel = false
    }

    @JvmStatic
    fun redirect(original: MultiBufferSource, seeThrough: Boolean): MultiBufferSource {
        if (!inLevel) {
            return original
        }

        pending = true
        return if (seeThrough) seeThroughSource else normalSource
    }

    @JvmStatic
    fun captureOpaqueDepth() {
        if (!pending || depthCaptured) {
            return
        }

        //? if >= 1.21.5 {
        // Fabulous keeps translucents out of main's depth (before 1.21.5 its blit clears it instead)
        if (Minecraft.useShaderTransparency()) {
            return
        }
        //?}

        val main = Minecraft.getInstance().mainRenderTarget
        opaqueDepth = copyDepth(opaqueDepth, main, "PolyNametag Opaque Depth")
        bindMain(main)
        depthCaptured = true
    }

    @JvmStatic
    fun flush() {
        if (!pending) {
            return
        }

        pending = false
        val opaque = opaqueDepth
        if (!depthCaptured || opaque == null) {
            endBatches()
            return
        }

        depthCaptured = false
        //? if >= 1.21.8 {
        val previous = RenderSystem.outputDepthTextureOverride
        RenderSystem.outputDepthTextureOverride = opaque.depthTextureView
        try {
            endBatches()
        } finally {
            RenderSystem.outputDepthTextureOverride = previous
        }
        //?} else {
        /*val main = Minecraft.getInstance().mainRenderTarget
        attachDepth(main, opaque.depthTextureId)
        try {
            endBatches()
        } finally {
            attachDepth(main, main.depthTextureId)
            main.bindWrite(false)
        }
        *///?}
    }

    //? if < 1.21.8 {
    /*private fun attachDepth(main: RenderTarget, texture: Int) {
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, main.frameBufferId)
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, texture, 0)
    }
    *///?}

    private fun endBatches() {
        seeThroughSource.bufferSource.endBatch()
        normalSource.bufferSource.endBatch()
    }

    private fun copyDepth(existing: TextureTarget?, main: RenderTarget, label: String): TextureTarget {
        val target = existing ?: createTarget(label, main.width, main.height)
        if (target.width != main.width || target.height != main.height) {
            //? if >= 1.21.2 {
            target.resize(main.width, main.height)
            //?} else
            /*target.resize(main.width, main.height, Minecraft.ON_OSX)*/
        }
        target.copyDepthFrom(main)
        return target
    }

    private fun createTarget(label: String, width: Int, height: Int): TextureTarget {
        //? if >= 1.21.5 {
        return TextureTarget(label, width, height, true)
        //?} elif >= 1.21.2 {
        /*return TextureTarget(width, height, true)
        *///?} else
        /*return TextureTarget(width, height, true, Minecraft.ON_OSX)*/
    }

    private fun bindMain(main: RenderTarget) {
        //? if < 1.21.5
        //main.bindWrite(false)
    }

    private class DeferredSource : MultiBufferSource {
        private val fixedBuffers = LinkedHashMap<RenderType, ByteBufferBuilder>()
        val bufferSource: MultiBufferSource.BufferSource =
            MultiBufferSource.immediateWithBuffers(fixedBuffers, ByteBufferBuilder(BUFFER_SIZE))

        override fun getBuffer(type: RenderType): VertexConsumer {
            fixedBuffers.computeIfAbsent(type) { ByteBufferBuilder(BUFFER_SIZE) }
            return bufferSource.getBuffer(type)
        }
    }
}
*///?} elif = 1.8.9 {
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
