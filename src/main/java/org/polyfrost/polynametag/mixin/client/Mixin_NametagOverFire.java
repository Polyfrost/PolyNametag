package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
//? if >= 1.21.10 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}
import org.polyfrost.polynametag.client.FireNametagOffset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class Mixin_NametagOverFire {
    //? if >= 1.21.10 {
    //? if >= 26.1 {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    //?} else {
    /*@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
    *///?}
    private void polynametag$drawOverFire(EntityRenderer<?, ?> instance, EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, Operation<Void> original) {
        if (!state.displayFireAnimation) {
            original.call(instance, state, poseStack, collector, camera);
            return;
        }

        poseStack.pushPose();
        FireNametagOffset.apply(poseStack.last().pose(), state.boundingBoxWidth, camera.orientation);
        original.call(instance, state, poseStack, collector, camera);
        poseStack.popPose();
    }
    //?} else {
    /*@Shadow
    @Final
    protected EntityRenderDispatcher entityRenderDispatcher;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"))
    private void polynametag$drawOverFire(EntityRenderer<?> instance, Entity entity, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick, Operation<Void> original) {
        if (!entity.displayFireAnimation()) {
            original.call(instance, entity, name, poseStack, buffers, light, partialTick);
            return;
        }

        poseStack.pushPose();
        FireNametagOffset.apply(poseStack.last().pose(), entity.getBbWidth(), entityRenderDispatcher.cameraOrientation());
        original.call(instance, entity, name, poseStack, buffers, light, partialTick);
        poseStack.popPose();
    }
    *///?}
}
//?}
