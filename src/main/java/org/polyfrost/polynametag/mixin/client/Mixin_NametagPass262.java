package org.polyfrost.polynametag.mixin.client;

//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
//? if >= 26.4
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
//? if >= 26.4 {
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPassLayouts;
//?}
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
//? if >= 26.4 {
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
//?}
import org.polyfrost.polynametag.client.DeferredNametagPhase;
import org.polyfrost.polynametag.client.NametagRect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >= 26.4
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Draws the deferred nametags after translucent terrain, depth-tested against a copy of the opaque depth.
// Classic transparency draws translucents in the same render pass as solids, so that pass is split for the copy.
@Mixin(LevelRenderer.class)
public abstract class Mixin_NametagPass262 {
    @Shadow @Final private GameRenderer gameRenderer;
    //? if >= 26.4
    @Shadow @Final private LevelTargetBundle targets;

    @Unique private TextureTarget polynametag$opaqueDepth;
    @Unique private ChunkSectionsToRender polynametag$heldChunks;
    //? if >= 26.4 {
    @Unique private ChunkSectionsToRender.@Nullable ImprovedFogTextures polynametag$heldFogTextures;
    @Unique private boolean polynametag$heldWaterMask;
    //?}
    @Unique private boolean polynametag$depthCopied;

    @Shadow
    private void executeClassicTransparency(
        ChunkSectionsToRender chunks,
        //? if >= 26.4
        ChunkSectionsToRender.@Nullable ImprovedFogTextures fogTextures,
        FeatureRenderDispatcher.PreparedFrame featureFrame,
        RenderPass renderPass/*? if >= 26.4 {*/,
        boolean hasWaterMask/*?}*/
    ) {
        throw new AssertionError();
    }

    //? if >= 26.4 {
    @Inject(
        method = "lambda$addMainPass$0",
        at = @At(value = "JUMP", opcode = Opcodes.IFNE, ordinal = 0),
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;blitSky(Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;)V"))
    )
    private void polynametag$drawSolidNametags(CallbackInfo ci, @Local(argsOnly = true) FeatureRenderDispatcher.PreparedFrame featureFrame, @Local(name = "renderPass") RenderPass renderPass) {
        polynametag$executeNametags(featureFrame, renderPass, false);
    }
    //?}

    @WrapOperation(
        method = "lambda$addMainPass$0",
        at = @At(
            value = "INVOKE",
            //? if >= 26.4 {
            target = "Lnet/minecraft/client/renderer/LevelRenderer;executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;Z)V"
            //?} else
            //target = "Lnet/minecraft/client/renderer/LevelRenderer;executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V"
        )
    )
    private void polynametag$holdClassicTransparency(
        LevelRenderer renderer,
        ChunkSectionsToRender chunks,
        //? if >= 26.4
        ChunkSectionsToRender.@Nullable ImprovedFogTextures fogTextures,
        FeatureRenderDispatcher.PreparedFrame featureFrame,
        RenderPass renderPass,
        //? if >= 26.4
        boolean hasWaterMask,
        Operation<Void> original
    ) {
        if (polynametag$hasDeferred(featureFrame)) {
            RenderTarget mainTarget = gameRenderer.mainRenderTarget();
            if (NametagRect.compute(mainTarget.width, mainTarget.height)) {
                polynametag$heldChunks = chunks;
                //? if >= 26.4 {
                polynametag$heldFogTextures = fogTextures;
                polynametag$heldWaterMask = hasWaterMask;
                //?}
                return;
            }
        }

        original.call(
            renderer,
            chunks,
            //? if >= 26.4
            fogTextures,
            featureFrame,
            renderPass/*? if >= 26.4 {*/,
            hasWaterMask/*?}*/
        );
    }

    @WrapOperation(
        method = "lambda$addMainPass$0",
        at = @At(
            value = "INVOKE",
            //~ if < 26.4 'Z)V' -> ')V'
            target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOit(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Z)V"
        )
    )
    private void polynametag$copyBeforeOit(
        LevelRenderer renderer,
        ChunkSectionsToRender chunks,
        FeatureRenderDispatcher.PreparedFrame featureFrame,
        //? if >= 26.4
        boolean hasWaterMask,
        Operation<Void> original
    ) {
        if (polynametag$hasDeferred(featureFrame)) {
            RenderTarget mainTarget = gameRenderer.mainRenderTarget();
            if (NametagRect.compute(mainTarget.width, mainTarget.height)) {
                polynametag$copyOpaqueDepth(mainTarget);
            }
        }

        original.call(renderer, chunks, featureFrame/*? if >= 26.4 {*/, hasWaterMask/*?}*/);
    }

    @Inject(
        method = "lambda$addMainPass$0",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V")
    )
    private void polynametag$drawDeferredNametags(CallbackInfo ci, @Local(argsOnly = true) FeatureRenderDispatcher.PreparedFrame featureFrame) {
        RenderTarget mainTarget = gameRenderer.mainRenderTarget();
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        ChunkSectionsToRender chunks = polynametag$heldChunks;
        if (chunks != null) {
            polynametag$heldChunks = null;
            polynametag$copyOpaqueDepth(mainTarget);
            try (RenderPass renderPass = encoder.createRenderPass(() -> "Translucent", /*? if >= 26.4 {*/ RenderPassLayouts.COLOR_DEPTH, /*?}*/ mainTarget.getColorTextureView(), Optional.empty(), mainTarget.getDepthTextureView(), OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(renderPass);
                //? if >= 26.4 {
                renderPass.setUniform("WaterMaskSampler", targets.waterMask.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                executeClassicTransparency(chunks, polynametag$heldFogTextures, featureFrame, renderPass, polynametag$heldWaterMask);
                polynametag$heldFogTextures = null;
                //?} else
                //executeClassicTransparency(chunks, featureFrame, renderPass);
            }
        }

        boolean copied = polynametag$depthCopied;
        polynametag$depthCopied = false;
        if (!polynametag$hasDeferred(featureFrame)) {
            return;
        }

        try (RenderPass renderPass = encoder.createRenderPass(() -> "PolyNametag nametags", /*? if >= 26.4 {*/ RenderPassLayouts.COLOR_DEPTH, /*?}*/ mainTarget.getColorTextureView(), Optional.empty(), copied ? polynametag$opaqueDepth.getDepthTextureView() : mainTarget.getDepthTextureView(), OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(renderPass);
            polynametag$executeNametags(featureFrame, renderPass, true);
        }
    }

    @Unique
    private static void polynametag$executeNametags(FeatureRenderDispatcher.PreparedFrame featureFrame, RenderPass renderPass, boolean deferred) {
        PreparedFrameAccessor262 accessor = (PreparedFrameAccessor262) (Object) featureFrame;
        FeatureFrameContext context = accessor.polynametag$getContext();
        for (SubmitNodeCollection collection : accessor.polynametag$getSubmitNodeStorage().getSubmitsPerOrder().values()) {
            DeferredNametagPhase phases = (DeferredNametagPhase) collection;
            accessor.polynametag$executePhase(deferred ? phases.polynametag$deferredSeeThroughNametags() : phases.polynametag$solidSeeThroughNametags(), context, renderPass);
        }
        for (SubmitNodeCollection collection : accessor.polynametag$getSubmitNodeStorage().getSubmitsPerOrder().values()) {
            DeferredNametagPhase phases = (DeferredNametagPhase) collection;
            accessor.polynametag$executePhase(deferred ? phases.polynametag$deferredNormalNametags() : phases.polynametag$solidNormalNametags(), context, renderPass);
        }
    }

    @Unique
    private void polynametag$copyOpaqueDepth(RenderTarget mainTarget) {
        if (polynametag$opaqueDepth == null) {
            polynametag$opaqueDepth = new TextureTarget("PolyNametag Opaque Depth", mainTarget.width, mainTarget.height, null, GpuFormat.D32_FLOAT);
        } else if (polynametag$opaqueDepth.width != mainTarget.width || polynametag$opaqueDepth.height != mainTarget.height) {
            polynametag$opaqueDepth.resize(mainTarget.width, mainTarget.height);
        }
        NametagRect.copyDepth(mainTarget.getDepthTexture(), polynametag$opaqueDepth.getDepthTexture());
        polynametag$depthCopied = true;
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void polynametag$closeOpaqueDepth(CallbackInfo ci) {
        if (polynametag$opaqueDepth != null) {
            polynametag$opaqueDepth.destroyBuffers();
            polynametag$opaqueDepth = null;
        }
        NametagRect.clearCache();
    }

    @Unique
    private static boolean polynametag$hasDeferred(FeatureRenderDispatcher.PreparedFrame featureFrame) {
        PreparedFrameAccessor262 accessor = (PreparedFrameAccessor262) (Object) featureFrame;
        Map<FeatureRenderPhase<?>, List<?>> groups = accessor.polynametag$getGroupsByPhase();
        for (SubmitNodeCollection collection : accessor.polynametag$getSubmitNodeStorage().getSubmitsPerOrder().values()) {
            DeferredNametagPhase phases = (DeferredNametagPhase) collection;
            List<?> seeThrough = groups.get(phases.polynametag$deferredSeeThroughNametags());
            if (seeThrough != null && !seeThrough.isEmpty()) {
                return true;
            }
            List<?> normal = groups.get(phases.polynametag$deferredNormalNametags());
            if (normal != null && !normal.isEmpty()) {
                return true;
            }
        }

        return false;
    }
}
//?} elif = 26.2 {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import org.polyfrost.polynametag.client.NametagRect;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class Mixin_NametagPass262 {
    @Shadow @Final private LevelTargetBundle targets;
    @Shadow @Final private GameRenderer gameRenderer;

    @Unique private GpuTexture polynametag$opaqueDepth;
    @Unique private GpuTextureView polynametag$opaqueDepthView;
    @Unique private boolean polynametag$captureDepth;
    @Unique private boolean polynametag$depthCaptured;

    @Inject(
        method = "lambda$addMainPass$0",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid()V", shift = At.Shift.AFTER)
    )
    private void polynametag$captureOpaqueDepth(CallbackInfo ci) {
        // Fabulous keeps translucents out of main's depth, so no copy is needed
        if (!polynametag$captureDepth || targets.translucent != null) {
            return;
        }

        RenderTarget main = gameRenderer.mainRenderTarget();
        if (!NametagRect.compute(main.width, main.height)) {
            return;
        }

        if (polynametag$opaqueDepth == null || polynametag$opaqueDepth.getWidth(0) != main.width || polynametag$opaqueDepth.getHeight(0) != main.height) {
            polynametag$destroyOpaqueDepth();
            GpuDevice device = RenderSystem.getDevice();
            polynametag$opaqueDepth = device.createTexture(
                () -> "PolyNametag Opaque Depth",
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_RENDER_ATTACHMENT,
                GpuFormat.D32_FLOAT,
                main.width,
                main.height,
                1,
                1
            );
            polynametag$opaqueDepthView = device.createTextureView(polynametag$opaqueDepth);
        }
        NametagRect.copyDepth(main.getDepthTexture(), polynametag$opaqueDepth);
        polynametag$depthCaptured = true;
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void polynametag$closeOpaqueDepth(CallbackInfo ci) {
        polynametag$destroyOpaqueDepth();
        NametagRect.clearCache();
    }

    @Unique
    private void polynametag$destroyOpaqueDepth() {
        if (polynametag$opaqueDepthView != null) {
            polynametag$opaqueDepthView.close();
            polynametag$opaqueDepthView = null;
        }
        if (polynametag$opaqueDepth != null) {
            polynametag$opaqueDepth.close();
            polynametag$opaqueDepth = null;
        }
    }

    @Inject(method = "addAlwaysOnTopPass", at = @At("HEAD"))
    private void polynametag$addNametagPass(FrameGraphBuilder frame, FeatureRenderDispatcher.PreparedFrame featureFrame, GpuBufferSlice fog, CallbackInfo ci) {
        polynametag$captureDepth = false;
        if (!PolyNametagConfig.isEnabled() || !PolyNametagConfig.isDrawOverTranslucent()) {
            return;
        }

        PreparedFrameAccessor262 accessor = (PreparedFrameAccessor262) (Object) featureFrame;
        Map<FeatureRenderPhase<?>, Object> groups = accessor.polynametag$getGroupsByPhase();
        Map<FeatureRenderPhase<?>, Object> deferred = new LinkedHashMap<>();
        for (SubmitNodeCollection collection : accessor.polynametag$getSubmitNodeStorage().getSubmitsPerOrder().values()) {
            polynametag$defer(groups, deferred, collection.seeThroughNameTags);
            polynametag$defer(groups, deferred, collection.nameTags);
        }
        if (deferred.isEmpty()) {
            return;
        }

        polynametag$captureDepth = true;
        FramePass pass = frame.addPass("polynametag_nametags");
        targets.main = pass.readsAndWrites(targets.main);
        ResourceHandle<RenderTarget> mainTarget = targets.main;
        pass.executes(() -> {
            groups.putAll(deferred);
            RenderSystem.setShaderFog(fog);
            RenderTarget main = mainTarget.get();
            GpuTextureView previousColor = RenderSystem.outputColorTextureOverride;
            GpuTextureView previousDepth = RenderSystem.outputDepthTextureOverride;
            RenderSystem.outputColorTextureOverride = main.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = polynametag$depthCaptured ? polynametag$opaqueDepthView : main.getDepthTextureView();
            polynametag$depthCaptured = false;
            try {
                FeatureFrameContext context = accessor.polynametag$getContext();
                for (FeatureRenderPhase<?> phase : deferred.keySet()) {
                    accessor.polynametag$executePhase(phase, context);
                }
            } finally {
                RenderSystem.outputColorTextureOverride = previousColor;
                RenderSystem.outputDepthTextureOverride = previousDepth;
            }
        });
    }

    @Unique
    private static void polynametag$defer(Map<FeatureRenderPhase<?>, Object> groups, Map<FeatureRenderPhase<?>, Object> deferred, FeatureRenderPhase<?> phase) {
        Object group = groups.remove(phase);
        if (group != null) {
            deferred.put(phase, group);
        }
    }
}
*///?} else {
/*public abstract class Mixin_NametagPass262 {
}
*///?}
