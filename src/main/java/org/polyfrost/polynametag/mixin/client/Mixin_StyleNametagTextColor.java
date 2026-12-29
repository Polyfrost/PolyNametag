package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9 && < 1.21.10 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer", priority = 900)
public abstract class Mixin_StyleNametagTextColor {
    @WrapOperation(
        method = "renderNameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"
        )
    )
    private int polynametag$inline$styleTextColor(
        Font font,
        Component text,
        float x,
        float y,
        int color,
        boolean shadow,
        Matrix4f matrix,
        MultiBufferSource bufferSource,
        Font.DisplayMode displayMode,
        int backgroundColor,
        int packedLightCoords,
        Operation<Integer> original
    ) {
        // Polydium only inlines the call if every argument is a plain parameter
        color = NametagRenderer.textColor(color);
        return original.call(font, text, x, y, color, shadow, matrix, bufferSource, displayMode, backgroundColor, packedLightCoords);
    }
}
*///?}
