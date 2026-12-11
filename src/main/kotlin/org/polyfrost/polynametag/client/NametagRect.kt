package org.polyfrost.polynametag.client

//? if > 1.8.9 {
import com.mojang.blaze3d.systems.RenderSystem
//? if >= 26.4 {
import com.mojang.renderpearl.api.textures.GpuTexture
//?} elif >= 26.3 {
/*import com.mojang.renderpearl.api.textures.GpuTexture
import com.mojang.renderpearl.backend.opengl.GlStateManager
import com.mojang.renderpearl.backend.opengl.GlTexture
*///?} elif >= 1.21.11 {
/*import com.mojang.blaze3d.opengl.GlStateManager
import com.mojang.blaze3d.opengl.GlTexture
import com.mojang.blaze3d.textures.GpuTexture
*///?}
//? if >= 1.21.11 && < 26.4 {
/*import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL30
*///?}
//? if >= 26.2
import net.minecraft.client.gui.navigation.ScreenRectangle
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector4f
//? if >= 26.2
import org.polyfrost.polynametag.api.NametagStyle
import kotlin.math.ceil
import kotlin.math.floor

// Screen bounds of the depth-tested nametags, so only that rectangle of opaque depth is copied
object NametagRect {
    private const val PADDING = 4
    private const val NEAR_W = 1.0E-4F
    private const val CORNER_COUNT = 4
    private const val VIEWPORT_LIMIT = 1.01F
    //? if >= 26.2
    private const val BOLD_MARGIN = 1.0F

    private val projection = Matrix4f()
    private val viewProjection = Matrix4f()
    //? if >= 26.2
    private val tagProjection = Matrix4f()
    private val corner = Vector4f()
    private var active = false
    private var fullScreen = false
    private var minX = 0.0F
    private var minY = 0.0F
    private var maxX = 0.0F
    private var maxY = 0.0F
    //? if < 26.2 {
    /*private var quadCount = 0
    private var quadVisible = 0
    private var quadMinX = 0.0F
    private var quadMinY = 0.0F
    private var quadMaxX = 0.0F
    private var quadMaxY = 0.0F
    *///?}
    //? if >= 1.21.11 && < 26.4 {
    /*private var readFbo = 0
    private var drawFbo = 0
    private var readTexture: GpuTexture? = null
    private var drawTexture: GpuTexture? = null
    *///?}

    @JvmStatic
    var x = 0
        private set

    @JvmStatic
    var y = 0
        private set

    @JvmStatic
    var width = 0
        private set

    @JvmStatic
    var height = 0
        private set

    @JvmStatic
    fun isActive(): Boolean = active && !fullScreen

    @JvmStatic
    fun begin(projectionMatrix: Matrix4fc, enabled: Boolean) {
        active = enabled
        fullScreen = false
        minX = Float.MAX_VALUE
        minY = Float.MAX_VALUE
        maxX = -Float.MAX_VALUE
        maxY = -Float.MAX_VALUE
        //? if < 26.2 {
        /*quadCount = 0
        quadVisible = 0
        *///?}
        if (enabled) {
            projection.set(projectionMatrix)
        }
    }

    @JvmStatic
    fun end() {
        active = false
    }

    @JvmStatic
    fun clearCache() {
        //? if >= 1.21.11 && < 26.4 {
        /*if (readFbo != 0) {
            GlStateManager._glDeleteFramebuffers(readFbo)
            readFbo = 0
        }
        if (drawFbo != 0) {
            GlStateManager._glDeleteFramebuffers(drawFbo)
            drawFbo = 0
        }
        readTexture = null
        drawTexture = null
        *///?}
    }

    //? if >= 26.2 {
    @JvmStatic
    fun track(pose: Matrix4fc, style: NametagStyle?, bounds: ScreenRectangle?) {
        if (!active || fullScreen) {
            return
        }

        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = -Float.MAX_VALUE
        var bottom = -Float.MAX_VALUE
        if (bounds != null) {
            left = bounds.left().toFloat()
            top = bounds.top().toFloat()
            // BakedSheetGlyph.right omits boldOffset (up to 1.0)
            right = bounds.right().toFloat() + BOLD_MARGIN
            bottom = bounds.bottom().toFloat()
        }
        if (style != null && style.ownBackground) {
            if (style.backgroundLeft < left) left = style.backgroundLeft
            if (style.backgroundTop < top) top = style.backgroundTop
            if (style.backgroundRight > right) right = style.backgroundRight
            if (style.backgroundBottom > bottom) bottom = style.backgroundBottom
        }
        if (left >= right || top >= bottom) {
            return
        }

        projection.mul(RenderSystem.getModelViewStack(), viewProjection).mul(pose, tagProjection)

        var tagMinX = Float.MAX_VALUE
        var tagMinY = Float.MAX_VALUE
        var tagMaxX = -Float.MAX_VALUE
        var tagMaxY = -Float.MAX_VALUE
        var visibleCorners = 0

        for (i in 0 until CORNER_COUNT) {
            val localX = if ((i and 1) == 0) left else right
            val localY = if ((i and 2) == 0) top else bottom
            tagProjection.transform(corner.set(localX, localY, 0.0F, 1.0F))
            val w = corner.w
            if (w <= NEAR_W) {
                continue
            }
            visibleCorners++
            val ndcX = corner.x / w
            val ndcY = corner.y / w
            if (ndcX < tagMinX) tagMinX = ndcX
            if (ndcX > tagMaxX) tagMaxX = ndcX
            if (ndcY < tagMinY) tagMinY = ndcY
            if (ndcY > tagMaxY) tagMaxY = ndcY
        }

        if (visibleCorners == 0) {
            return
        }
        if (visibleCorners < CORNER_COUNT) {
            // Straddles the camera plane, so projected corners cannot bound the clipped quad
            fullScreen = true
            return
        }
        if (tagMaxX < -VIEWPORT_LIMIT || tagMinX > VIEWPORT_LIMIT || tagMaxY < -VIEWPORT_LIMIT || tagMinY > VIEWPORT_LIMIT) {
            return
        }

        if (tagMinX < minX) minX = tagMinX
        if (tagMaxX > maxX) maxX = tagMaxX
        if (tagMinY < minY) minY = tagMinY
        if (tagMaxY > maxY) maxY = tagMaxY
    }
    //?} else {
    /*@JvmStatic
    fun prepareView() {
        if (!active || fullScreen) {
            return
        }
        flushPendingQuad()
        projection.mul(RenderSystem.getModelViewStack(), viewProjection)
    }

    @JvmStatic
    fun trackVertex(x: Float, y: Float, z: Float) {
        if (!active || fullScreen) {
            return
        }

        if (quadCount == 0) {
            quadMinX = Float.MAX_VALUE
            quadMinY = Float.MAX_VALUE
            quadMaxX = -Float.MAX_VALUE
            quadMaxY = -Float.MAX_VALUE
            quadVisible = 0
        }

        viewProjection.transform(corner.set(x, y, z, 1.0F))
        val w = corner.w
        if (w > NEAR_W) {
            quadVisible++
            val ndcX = corner.x / w
            val ndcY = corner.y / w
            if (ndcX < quadMinX) quadMinX = ndcX
            if (ndcX > quadMaxX) quadMaxX = ndcX
            if (ndcY < quadMinY) quadMinY = ndcY
            if (ndcY > quadMaxY) quadMaxY = ndcY
        }

        quadCount++
        if (quadCount == CORNER_COUNT) {
            flushPendingQuad()
        }
    }

    private fun flushPendingQuad() {
        if (quadCount == 0) {
            return
        }
        val count = quadCount
        val visible = quadVisible
        quadCount = 0
        quadVisible = 0
        if (visible == 0) {
            return
        }
        if (visible < count) {
            // Straddles the camera plane, so projected vertices cannot bound the clipped quad
            fullScreen = true
            return
        }
        if (quadMaxX < -VIEWPORT_LIMIT || quadMinX > VIEWPORT_LIMIT || quadMaxY < -VIEWPORT_LIMIT || quadMinY > VIEWPORT_LIMIT) {
            return
        }
        if (quadMinX < minX) minX = quadMinX
        if (quadMaxX > maxX) maxX = quadMaxX
        if (quadMinY < minY) minY = quadMinY
        if (quadMaxY > maxY) maxY = quadMaxY
    }
    *///?}

    // Rows count from NDC -1, which is texture row 0 on both OpenGL and Vulkan
    @JvmStatic
    fun compute(targetWidth: Int, targetHeight: Int): Boolean {
        //? if < 26.2
        //flushPendingQuad()
        if (fullScreen) {
            x = 0
            y = 0
            width = targetWidth
            height = targetHeight
            return true
        }

        if (minX > maxX) {
            return false
        }

        val x0 = (floor((minX * 0.5F + 0.5F) * targetWidth).toInt() - PADDING).coerceIn(0, targetWidth)
        val x1 = (ceil((maxX * 0.5F + 0.5F) * targetWidth).toInt() + PADDING).coerceIn(0, targetWidth)
        val y0 = (floor((minY * 0.5F + 0.5F) * targetHeight).toInt() - PADDING).coerceIn(0, targetHeight)
        val y1 = (ceil((maxY * 0.5F + 0.5F) * targetHeight).toInt() + PADDING).coerceIn(0, targetHeight)
        if (x0 >= x1 || y0 >= y1) {
            return false
        }

        x = x0
        y = y0
        width = x1 - x0
        height = y1 - y0
        return true
    }

    //? if >= 26.4 {
    // Copies the computed rectangle of depth
    @JvmStatic
    fun copyDepth(source: GpuTexture, target: GpuTexture) {
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source, target, 0, x, y, x, y, width, height)
    }
    //?} elif >= 1.21.11 {
    /*// Copies the computed rectangle of depth
    @JvmStatic
    fun copyDepth(source: GpuTexture, target: GpuTexture) {
        if (source !is GlTexture || target !is GlTexture) {
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source, target, 0, x, y, x, y, width, height)
            return
        }

        // Vanilla's OpenGL copy passes the width and height as the blit's end corner, which breaks offset copies
        val previousRead = GlStateManager.getFrameBuffer(GL30.GL_READ_FRAMEBUFFER)
        val previousDraw = GlStateManager.getFrameBuffer(GL30.GL_DRAW_FRAMEBUFFER)
        if (readFbo == 0) {
            readFbo = createDepthFramebuffer()
            drawFbo = createDepthFramebuffer()
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFbo)
        if (readTexture !== source) {
            readTexture = source
            GlStateManager._glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, source.glId(), 0)
        }
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawFbo)
        if (drawTexture !== target) {
            drawTexture = target
            GlStateManager._glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, target.glId(), 0)
        }
        GlStateManager._disableScissorTest()
        GlStateManager._glBlitFrameBuffer(x, y, x + width, y + height, x, y, x + width, y + height, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST)
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousRead)
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDraw)
    }

    private fun createDepthFramebuffer(): Int {
        val fbo = GlStateManager.glGenFramebuffers()
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo)
        GL11.glDrawBuffer(GL11.GL_NONE)
        GL11.glReadBuffer(GL11.GL_NONE)
        return fbo
    }
    *///?}
}
//?}
