package org.polyfrost.polynametag.client

//? if > 1.8.9 && < 26.2 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
//? if >= 1.21.5
import com.mojang.blaze3d.systems.RenderSystem
//? if < 1.21.8 {
/*import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL30
*///?}
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
//? if < 1.21.11
//import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3f
//? if >= 1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderType
//?} else
/*import net.minecraft.client.renderer.RenderType*/

object NametagDeferral {
    private const val BUFFER_SIZE = 1 shl 12

    private val seeThroughSource by lazy { DeferredSource(trackBounds = false) }
    private val normalSource by lazy { DeferredSource(trackBounds = true) }
    private var opaqueDepth: TextureTarget? = null
    private var inLevel = false
    private var pending = false
    private var depthCaptured = false

    @JvmStatic
    fun isActive(): Boolean = inLevel

    @JvmStatic
    fun beginLevel(projection: Matrix4fc) {
        inLevel = PolyNametagConfig.isEnabled && PolyNametagConfig.isDrawOverTranslucent
        pending = false
        depthCaptured = false
        NametagRect.begin(projection, inLevel)
    }

    @JvmStatic
    fun endLevel() {
        flush()
        inLevel = false
        NametagRect.end()
    }

    @JvmStatic
    fun redirect(original: MultiBufferSource, seeThrough: Boolean): MultiBufferSource {
        if (!inLevel) {
            return original
        }

        pending = true
        if (!seeThrough) {
            NametagRect.prepareView()
        }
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
        if (!NametagRect.compute(main.width, main.height)) {
            return
        }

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
        //? if >= 1.21.5 {
        NametagRect.copyDepth(main.depthTexture!!, target.depthTexture!!)
        //?} else {
        /*val x0 = NametagRect.x
        val y0 = NametagRect.y
        val x1 = x0 + NametagRect.width
        val y1 = y0 + NametagRect.height
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId)
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target.frameBufferId)
        GlStateManager._disableScissorTest()
        GlStateManager._glBlitFrameBuffer(x0, y0, x1, y1, x0, y0, x1, y1, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST)
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0)
        *///?}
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

    private class DeferredSource(private val trackBounds: Boolean) : MultiBufferSource {
        private val fixedBuffers = LinkedHashMap<RenderType, ByteBufferBuilder>()
        private val trackers = HashMap<RenderType, TrackingVertexConsumer>()
        val bufferSource: MultiBufferSource.BufferSource =
            MultiBufferSource.immediateWithBuffers(fixedBuffers, ByteBufferBuilder(0))

        override fun getBuffer(type: RenderType): VertexConsumer {
            fixedBuffers.computeIfAbsent(type) { ByteBufferBuilder(BUFFER_SIZE) }
            val buffer = bufferSource.getBuffer(type)
            if (!trackBounds) {
                return buffer
            }
            return trackers.computeIfAbsent(type) { TrackingVertexConsumer() }.also { it.delegate = buffer }
        }
    }

    private class TrackingVertexConsumer : VertexConsumer {
        lateinit var delegate: VertexConsumer
        private val pos = Vector3f()

        override fun addVertex(x: Float, y: Float, z: Float): VertexConsumer {
            NametagRect.trackVertex(x, y, z)
            delegate.addVertex(x, y, z)
            return this
        }

        //~ if < 1.21.11 'pose: Matrix4fc' -> 'pose: Matrix4f'
        override fun addVertex(pose: Matrix4fc, x: Float, y: Float, z: Float): VertexConsumer {
            pose.transformPosition(x, y, z, pos)
            NametagRect.trackVertex(pos.x, pos.y, pos.z)
            delegate.addVertex(pos.x, pos.y, pos.z)
            return this
        }

        override fun setColor(r: Int, g: Int, b: Int, a: Int): VertexConsumer {
            delegate.setColor(r, g, b, a)
            return this
        }

        override fun setColor(color: Int): VertexConsumer {
            delegate.setColor(color)
            return this
        }

        override fun setUv(u: Float, v: Float): VertexConsumer {
            delegate.setUv(u, v)
            return this
        }

        override fun setUv1(u: Int, v: Int): VertexConsumer {
            delegate.setUv1(u, v)
            return this
        }

        override fun setUv2(u: Int, v: Int): VertexConsumer {
            delegate.setUv2(u, v)
            return this
        }

        override fun setNormal(x: Float, y: Float, z: Float): VertexConsumer {
            delegate.setNormal(x, y, z)
            return this
        }

        //? if >= 1.21.11 {
        override fun setLineWidth(width: Float): VertexConsumer {
            delegate.setLineWidth(width)
            return this
        }
        //?}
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
