@file:OptIn(ExperimentalOneConfigUiApi::class)

package org.polyfrost.polynametag.client

import net.minecraft.client.Minecraft
//? if >= 26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.social.EntityPortraitWidget
//?} elif >= 26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.InventoryScreen
*///?} elif > 1.8.9 {
/*import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.InventoryScreen
*///?} else {
/*import net.minecraft.client.gui.screen.inventory.menu.SurvivalInventoryScreen
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import org.lwjgl.opengl.GL11
*///?}
//? if > 1.8.9
import net.minecraft.network.chat.Component
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.ConfigPreview
import org.polyfrost.polynametag.api.NametagStyle
import kotlin.math.min

object NametagPreview : ConfigPreview {
    private const val MAX_SCALE = 3.0F
    private const val MARGIN = 8.0F
    private const val TEXT_HEIGHT = 8.0F

    private const val TEXT_SCALE = 0.025F
    private const val TAG_ABOVE_CENTER = 1.4F
    private const val PLAYER_SHIFT = 0.3F

    @JvmField
    var drawingPlayer = false

    //? if > 1.8.9 {
    override fun render(ctx: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
        drawingPlayer = true
        try {
            drawPlayer(ctx, width, height, mouseX, mouseY)
        } finally {
            drawingPlayer = false
        }
        if (PolyNametagConfig.isEnabled && PolyNametagConfig.isRemoveNametags) return

        val minecraft = Minecraft.getInstance()
        val player = minecraft.player
        val name = player?.displayName?.let { NametagRenderer.ownDisplayName(it, player) }
        val text = NametagRenderer.overrideTextColor(name ?: Component.literal(minecraft.user.name))
        val textWidth = minecraft.font.width(text).toFloat()
        val style = style(textWidth)
        val scale = scale(style, width, height)

        val pose = ctx.pose()
        //? if >= 1.21.6 {
        pose.pushMatrix()
        pose.translate(width / 2.0F, textTop(scale, height))
        pose.scale(scale, scale)
        drawBackground(style) { x0, y0, x1, y1, argb ->
            pose.pushMatrix()
            pose.translate(x0, y0)
            pose.scale(x1 - x0, y1 - y0)
            ctx.fill(0, 0, 1, 1, argb)
            pose.popMatrix()
        }
        pose.translate(-textWidth / 2.0F, style.textY)
        //~ if < 26.1 'ctx.text(' -> 'ctx.drawString('
        ctx.text(minecraft.font, text, 0, 0, style.textColor, style.textShadow)
        pose.popMatrix()
        //?} else {
        /*pose.pushPose()
        pose.translate(width / 2.0F, textTop(scale, height), 50.0F + 2.0F * pixelsPerBlock(height))
        pose.scale(scale, scale, 1.0F)
        drawBackground(style) { x0, y0, x1, y1, argb ->
            pose.pushPose()
            pose.translate(x0, y0, 0.0F)
            pose.scale(x1 - x0, y1 - y0, 1.0F)
            ctx.fill(0, 0, 1, 1, argb)
            pose.popPose()
        }
        pose.translate(-textWidth / 2.0F, style.textY, 0.0F)
        ctx.drawString(minecraft.font, text, 0, 0, style.textColor, style.textShadow)
        pose.popPose()
        *///?}
    }

    private fun drawPlayer(ctx: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int) {
        val player = Minecraft.getInstance().player ?: return
        val scale = pixelsPerBlock(height)
        //? if >= 26.4 {
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(ctx, 0, 0, width, height, scale.toFloat(), PLAYER_SHIFT, player)
        //?} elif >= 26.1 {
        /*InventoryScreen.extractEntityInInventoryFollowsMouse(ctx, 0, 0, width, height, scale, PLAYER_SHIFT, mouseX.toFloat(), mouseY.toFloat(), player)
        *///?} else
        //InventoryScreen.renderEntityInInventoryFollowsMouse(ctx, 0, 0, width, height, scale, PLAYER_SHIFT, mouseX.toFloat(), mouseY.toFloat(), player)
    }
    //?} else {
    /*override fun render(width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
        drawingPlayer = true
        try {
            drawPlayer(width, height, mouseX, mouseY)
        } finally {
            drawingPlayer = false
        }
        if (PolyNametagConfig.isEnabled && PolyNametagConfig.isRemoveNametags) return

        val minecraft = Minecraft.getInstance()
        val text = NametagRenderer.overrideTextColor(minecraft.player?.let { NametagRenderer.ownDisplayName(it.displayName, it).formattedString } ?: minecraft.session.username)
        val font = minecraft.textRenderer
        val textWidth = font.getWidth(text).toFloat()
        val style = style(textWidth)
        val scale = scale(style, width, height)

        GlStateManager.pushMatrix()
        GlStateManager.translatef(width / 2.0F, textTop(scale, height), 0.0F)
        GlStateManager.scalef(scale, scale, 1.0F)
        GlStateManager.disableDepthTest()
        GlStateManager.enableBlend()
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
        GlStateManager.disableTexture()
        drawBackground(style) { x0, y0, x1, y1, argb ->
            fill(x0, y0, x1, y1, argb)
        }
        GlStateManager.enableTexture()
        GlStateManager.translatef(-textWidth / 2.0F, style.textY, 0.0F)
        if (style.textShadow) font.drawWithShadow(text, 0.0F, 0.0F, style.textColor) else font.draw(text, 0, 0, style.textColor)
        GlStateManager.enableDepthTest()
        GlStateManager.popMatrix()
    }

    private fun drawPlayer(width: Int, height: Int, mouseX: Int, mouseY: Int) {
        val player = Minecraft.getInstance().player ?: return
        val scale = pixelsPerBlock(height)
        val feet = height / 2 + (scale * (0.9F + PLAYER_SHIFT)).toInt()
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F)
        GlStateManager.enableDepthTest()
        SurvivalInventoryScreen.renderEntity(width / 2, feet, scale, width / 2.0F - mouseX, height / 2.0F - mouseY, player)
    }

    private fun fill(x0: Float, y0: Float, x1: Float, y1: Float, argb: Int) {
        val red = argb ushr 16 and 0xFF
        val green = argb ushr 8 and 0xFF
        val blue = argb and 0xFF
        val alpha = argb ushr 24
        val tesselator = Tesselator.getInstance()
        val buffer = tesselator.buffer
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR)
        buffer.vertex(x0.toDouble(), y1.toDouble(), 0.0).color(red, green, blue, alpha).nextVertex()
        buffer.vertex(x1.toDouble(), y1.toDouble(), 0.0).color(red, green, blue, alpha).nextVertex()
        buffer.vertex(x1.toDouble(), y0.toDouble(), 0.0).color(red, green, blue, alpha).nextVertex()
        buffer.vertex(x0.toDouble(), y0.toDouble(), 0.0).color(red, green, blue, alpha).nextVertex()
        tesselator.end()
    }
    *///?}

    private fun vanillaBackground(): Int =
        //? if > 1.8.9 {
        Minecraft.getInstance().options.getBackgroundColor(0.25F)
        //?} else
        //NametagRenderer.LEGACY_BACKGROUND

    private fun style(textWidth: Float): NametagStyle =
        NametagRenderer.resolve(-1, false, vanillaBackground(), false, -textWidth / 2.0F, 0.0F, textWidth)

    private fun pixelsPerBlock(height: Int): Int = (height * 0.36F).toInt()

    private fun textTop(scale: Float, height: Int): Float =
        if (Minecraft.getInstance().player == null) (height - TEXT_HEIGHT * scale) / 2.0F
        else height / 2.0F - (TAG_ABOVE_CENTER - PLAYER_SHIFT) * pixelsPerBlock(height)

    private fun scale(style: NametagStyle, width: Int, height: Int): Float {
        val wanted = if (Minecraft.getInstance().player == null) MAX_SCALE else TEXT_SCALE * pixelsPerBlock(height)
        val fit = min(wanted, (width - MARGIN) / (style.backgroundRight - style.backgroundLeft))
        return if (PolyNametagConfig.isEnabled) fit * PolyNametagConfig.scale else fit
    }

    private inline fun drawBackground(
        style: NametagStyle,
        rect: (x0: Float, y0: Float, x1: Float, y1: Float, argb: Int) -> Unit,
    ) {
        if (style.backgroundColor ushr 24 == 0) return
        val rects = NametagRenderer.backgroundRectBuffer()
        for (i in 0 until NametagRenderer.backgroundRects(style) step 4) {
            rect(rects[i], rects[i + 1], rects[i + 2], rects[i + 3], style.backgroundColor)
        }
    }
}
