package org.polyfrost.polynametag.mixin.client;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.lwjgl.opengl.GL33C;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

// RenderPearl's OpenGL copy FBOs default to GL_COLOR_ATTACHMENT0, which makes depth-only blits incomplete on strict OpenGL 3.3 drivers.
@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public abstract class Mixin_DepthCopy264 {
    @Shadow @Final private GlStateManager stateManager;
    @Shadow @Final private int readFbo;
    @Shadow @Final private int drawFbo;

    @WrapOperation(
        method = "copyTextureToTexture",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/backend/opengl/DirectStateAccess;blitFrameBuffers(IIIIIIIIIIII)V"
        )
    )
    private void polynametag$disableColorBuffersForDepthCopy(
        @Coerce Object dsa,
        int source,
        int dest,
        int srcX0,
        int srcY0,
        int srcX1,
        int srcY1,
        int dstX0,
        int dstY0,
        int dstX1,
        int dstY1,
        int mask,
        int filter,
        Operation<Void> original,
        @Local(argsOnly = true, ordinal = 0) GpuTexture srcTexture
    ) {
        if (srcTexture.getFormat().hasColorAspect()) {
            original.call(dsa, source, dest, srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
            return;
        }

        int oldRead = stateManager.getFrameBuffer(GL33C.GL_READ_FRAMEBUFFER);
        int oldDraw = stateManager.getFrameBuffer(GL33C.GL_DRAW_FRAMEBUFFER);
        polynametag$setColorBuffers(readFbo, GL33C.GL_NONE);
        polynametag$setColorBuffers(drawFbo, GL33C.GL_NONE);
        try {
            original.call(dsa, source, dest, srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
        } finally {
            polynametag$setColorBuffers(readFbo, GL33C.GL_COLOR_ATTACHMENT0);
            polynametag$setColorBuffers(drawFbo, GL33C.GL_COLOR_ATTACHMENT0);
            stateManager._glBindFramebuffer(GL33C.GL_READ_FRAMEBUFFER, oldRead);
            stateManager._glBindFramebuffer(GL33C.GL_DRAW_FRAMEBUFFER, oldDraw);
        }
    }

    @Unique
    private void polynametag$setColorBuffers(int fbo, int attachment) {
        stateManager._glBindFramebuffer(GL33C.GL_FRAMEBUFFER, fbo);
        GL33C.glDrawBuffer(attachment);
        GL33C.glReadBuffer(attachment);
    }
}
//?} else {
/*public abstract class Mixin_DepthCopy264 {
}
*///?}
