package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9 && < 26.2 {
/*//? if < 26.1
//import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
//? if < 26.1
//import org.joml.Matrix4f;
import org.polyfrost.polynametag.client.NametagDeferral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >= 1.21.11
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class Mixin_DeferNametags {

    // 26.1 begins from GameRenderer, which holds the bobbed projection
    //? if < 26.1 {
    /^@Inject(method = "renderLevel", at = @At("HEAD"))
    private void polynametag$beginLevel(CallbackInfo ci, @Local(argsOnly = true, ordinal = 1) Matrix4f projection) {
        NametagDeferral.beginLevel(projection);
    }
    ^///?}

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void polynametag$endLevel(CallbackInfo ci) {
        NametagDeferral.endLevel();
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void polynametag$close(CallbackInfo ci) {
        NametagDeferral.close();
    }

    //? if >= 1.21.11 {
    @Inject(
        //~ if < 26.1 'lambda$addMainPass$0' -> 'method_62214'
        method = "lambda$addMainPass$0",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V"),
        slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;TRANSLUCENT:Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;"))
    )
    private void polynametag$captureOpaqueDepth(CallbackInfo ci) {
        NametagDeferral.captureOpaqueDepth();
    }

    @Inject(
        //~ if < 26.1 'lambda$addLateDebugPass$0' -> 'method_75413'
        method = "lambda$addLateDebugPass$0",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFog(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", shift = At.Shift.AFTER)
    )
    private void polynametag$drawNametags(CallbackInfo ci) {
        NametagDeferral.flush();
    }
    //?} else {
    /^@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;translucent()Lnet/minecraft/client/renderer/RenderType;"))
    private void polynametag$captureOpaqueDepth(CallbackInfo ci) {
        NametagDeferral.captureOpaqueDepth();
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderDebug(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/Camera;)V"))
    private void polynametag$drawNametags(CallbackInfo ci) {
        NametagDeferral.flush();
    }
    ^///?}
}
*///?} elif = 1.8.9 {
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
