package org.polyfrost.polynametag.mixin.client;

//? if >= 1.21.10 && < 26.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.resources.model.AtlasManager;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlameFeatureRenderer.class)
public abstract class Mixin_FlushFlames {
    @Inject(method = "render", at = @At("TAIL"))
    private void polynametag$drawFlamesBeforeNametags(SubmitNodeCollection collection, MultiBufferSource.BufferSource buffers, AtlasManager atlases, CallbackInfo ci) {
        if (PolyNametagConfig.isEnabled() && !collection.getFlameSubmits().isEmpty()) {
            buffers.endBatch(Sheets.cutoutBlockSheet());
        }
    }
}
*///?}
//? if > 1.8.9 && < 1.21.10 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class Mixin_FlushFlames {
    @Shadow
    public abstract Quaternionf cameraOrientation();

    @Shadow
    private void renderFlame(PoseStack poseStack, MultiBufferSource buffers, Entity entity, Quaternionf rotation) {
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void polynametag$drawFlamesBeforeNametag(Entity entity, double x, double y, double z, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci, @Local EntityRenderer<Entity> renderer, @Share("flamesDrawn") LocalBooleanRef flamesDrawn) {
        if (entity.displayFireAnimation() && PolyNametagConfig.isEnabled() && ((EntityRendererInvoker) renderer).polynametag$shouldShowName(entity)) {
            renderFlame(poseStack, buffers, entity, Mth.rotationAroundAxis(Mth.Y_AXIS, cameraOrientation(), new Quaternionf()));
            MultiBufferSource.BufferSource source = buffers instanceof MultiBufferSource.BufferSource bufferSource ? bufferSource : Minecraft.getInstance().renderBuffers().bufferSource();
            source.endBatch(Sheets.cutoutBlockSheet());
            flamesDrawn.set(true);
        }
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderFlame(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;Lorg/joml/Quaternionf;)V"))
    private boolean polynametag$skipDrawnFlames(EntityRenderDispatcher dispatcher, PoseStack poseStack, MultiBufferSource buffers, Entity entity, Quaternionf rotation, @Share("flamesDrawn") LocalBooleanRef flamesDrawn) {
        return !flamesDrawn.get();
    }
}
*///?}
