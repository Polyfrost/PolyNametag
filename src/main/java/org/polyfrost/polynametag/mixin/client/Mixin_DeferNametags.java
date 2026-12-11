package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import org.polyfrost.polynametag.client.NametagDeferral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class Mixin_DeferNametags {
    @Shadow
    public abstract void enableLightMap();

    @Shadow
    public abstract void disableLightMap();

    @Inject(method = "render(IFJ)V", at = @At("HEAD"))
    private void polynametag$beginLevel(CallbackInfo ci) {
        NametagDeferral.beginLevel();
    }

    @Inject(method = "render(IFJ)V", at = @At("RETURN"))
    private void polynametag$endLevel(CallbackInfo ci) {
        NametagDeferral.endLevel();
    }

    @Inject(
        method = "render(IFJ)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;disableFog()V", ordinal = 0),
        slice = @Slice(from = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=translucent"))
    )
    private void polynametag$drawNametags(CallbackInfo ci) {
        if (!NametagDeferral.hasPending()) {
            return;
        }

        enableLightMap();
        NametagDeferral.replay();
        disableLightMap();
        GlStateManager.disableLighting();
    }
}
*///?} else {
public abstract class Mixin_DeferNametags {
}
//?}
