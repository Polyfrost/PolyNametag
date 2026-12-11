package org.polyfrost.polynametag.client

//? if > 1.8.9 && < 26.2 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
//? if >= 1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.textures.GpuTexture
import com.mojang.blaze3d.textures.GpuTextureView
import com.mojang.blaze3d.textures.TextureFormat
import net.minecraft.client.renderer.rendertype.RenderType
//?} else {
/*import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.renderer.RenderType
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

object NametagDeferral {
    private const val BUFFER_SIZE = 1 shl 12

    private var seeThroughSource: DeferredSource? = null
    private var normalSource: DeferredSource? = null
    //? if >= 1.21.11 {
    private var opaqueDepth: GpuTexture? = null
    private var opaqueDepthView: GpuTextureView? = null
    //?} else
    //private var opaqueDepth: TextureTarget? = null
    private var inLevel = false
    private var pending = false
    private var depthCaptured = false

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
    fun close() {
        seeThroughSource?.close()
        seeThroughSource = null
        normalSource?.close()
        normalSource = null
        //? if >= 1.21.11 {
        destroyOpaqueDepth()
        NametagRect.clearCache()
        //?} else {
        /*opaqueDepth?.destroyBuffers()
        opaqueDepth = null
        *///?}
    }

    @JvmStatic
    fun redirect(original: MultiBufferSource, seeThrough: Boolean): MultiBufferSource {
        if (!inLevel) {
            return original
        }

        pending = true
        if (seeThrough) {
            return seeThroughSource ?: DeferredSource(trackBounds = false).also { seeThroughSource = it }
        }
        NametagRect.prepareView()
        return normalSource ?: DeferredSource(trackBounds = true).also { normalSource = it }
    }

    @JvmStatic
    fun captureOpaqueDepth() {
        if (!pending || depthCaptured) {
            return
        }

        //? if >= 1.21.11 {
        // Fabulous keeps translucents out of main's depth
        if (Minecraft.useShaderTransparency()) {
            return
        }
        //?}

        val main = Minecraft.getInstance().mainRenderTarget
        if (!NametagRect.compute(main.width, main.height)) {
            return
        }

        copyDepth(main)
        depthCaptured = true
    }

    @JvmStatic
    fun flush() {
        if (!pending) {
            return
        }

        pending = false
        //? if >= 1.21.11 {
        val view = opaqueDepthView
        if (!depthCaptured || view == null) {
            endBatches()
            return
        }

        depthCaptured = false
        val previous = RenderSystem.outputDepthTextureOverride
        RenderSystem.outputDepthTextureOverride = view
        try {
            endBatches()
        } finally {
            RenderSystem.outputDepthTextureOverride = previous
        }
        //?} else {
        /*val opaque = opaqueDepth
        if (!depthCaptured || opaque == null) {
            endBatches()
            return
        }

        depthCaptured = false
        val main = Minecraft.getInstance().mainRenderTarget
        attachDepth(main, opaque.depthTextureId)
        try {
            endBatches()
        } finally {
            attachDepth(main, main.depthTextureId)
            main.bindWrite(false)
        }
        *///?}
    }

    //? if >= 1.21.11 {
    private fun destroyOpaqueDepth() {
        opaqueDepthView?.close()
        opaqueDepthView = null
        opaqueDepth?.close()
        opaqueDepth = null
    }
    //?} else {
    /*private fun attachDepth(main: RenderTarget, texture: Int) {
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, main.frameBufferId)
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, texture, 0)
    }
    *///?}

    private fun endBatches() {
        seeThroughSource?.bufferSource?.endBatch()
        normalSource?.bufferSource?.endBatch()
    }

    private fun copyDepth(main: RenderTarget) {
        //? if >= 1.21.11 {
        var texture = opaqueDepth
        if (texture == null || texture.getWidth(0) != main.width || texture.getHeight(0) != main.height) {
            destroyOpaqueDepth()
            val device = RenderSystem.getDevice()
            texture = device.createTexture(
                { "PolyNametag Opaque Depth" },
                GpuTexture.USAGE_COPY_DST or GpuTexture.USAGE_RENDER_ATTACHMENT,
                TextureFormat.DEPTH32,
                main.width,
                main.height,
                1,
                1
            )
            opaqueDepth = texture
            opaqueDepthView = device.createTextureView(texture)
        }
        NametagRect.copyDepth(main.depthTexture!!, texture)
        //?} else {
        /*val target = opaqueDepth ?: TextureTarget(main.width, main.height, true, Minecraft.ON_OSX).also { opaqueDepth = it }
        if (target.width != main.width || target.height != main.height) {
            target.resize(main.width, main.height, Minecraft.ON_OSX)
        }
        val x0 = NametagRect.x
        val y0 = NametagRect.y
        val x1 = x0 + NametagRect.width
        val y1 = y0 + NametagRect.height
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId)
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target.frameBufferId)
        GlStateManager._disableScissorTest()
        GlStateManager._glBlitFrameBuffer(x0, y0, x1, y1, x0, y0, x1, y1, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST)
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0)
        main.bindWrite(false)
        *///?}
    }

    private class DeferredSource(private val trackBounds: Boolean) : MultiBufferSource {
        private val fixedBuffers = LinkedHashMap<RenderType, ByteBufferBuilder>()
        private val trackers = HashMap<RenderType, TrackingVertexConsumer>()
        private val sharedBuffer = ByteBufferBuilder(0)
        val bufferSource: MultiBufferSource.BufferSource =
            MultiBufferSource.immediateWithBuffers(fixedBuffers, sharedBuffer)

        override fun getBuffer(type: RenderType): VertexConsumer {
            fixedBuffers.computeIfAbsent(type) { ByteBufferBuilder(BUFFER_SIZE) }
            val buffer = bufferSource.getBuffer(type)
            if (!trackBounds) {
                return buffer
            }
            return trackers.computeIfAbsent(type) { TrackingVertexConsumer() }.also { it.delegate = buffer }
        }

        fun close() {
            bufferSource.endBatch()
            fixedBuffers.values.forEach(ByteBufferBuilder::close)
            fixedBuffers.clear()
            trackers.clear()
            sharedBuffer.close()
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
