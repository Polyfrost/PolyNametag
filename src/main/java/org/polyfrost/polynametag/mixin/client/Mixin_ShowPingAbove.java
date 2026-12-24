package org.polyfrost.polynametag.mixin.client;

//? if >= 26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.polynametag.client.EssentialIcon;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class Mixin_ShowPingAbove {
    //? if >= 26.2 {
    @AllowInjector.OriginalCall(reason = "Draws the ping line as a second name tag, which other mods should see too")
    @WrapOperation(
            method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitNameTag(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/Vec3;ILnet/minecraft/network/chat/Component;ZILnet/minecraft/client/renderer/state/level/CameraRenderState;)V", ordinal = 1)
    )
    private void polynametag$pingAbove(SubmitNodeCollector collector, PoseStack poseStack, Vec3 attachment, int yOffset, Component name, boolean seeThrough, int light, CameraRenderState camera, Operation<Void> original, EntityRenderState state) {
        original.call(collector, poseStack, attachment, yOffset, name, seeThrough, light, camera);
        Component ping = NametagRenderer.pingLine(state instanceof AvatarRenderState avatar ? avatar.id : -1);
        if (ping != null) {
            EssentialIcon.endName();
            poseStack.pushPose();
            NametagRenderer.moveToPingLine(poseStack, camera.orientation);
            original.call(collector, poseStack, attachment, yOffset, ping, seeThrough, light, camera);
            poseStack.popPose();
        }
    }
    //?} else {
    /*@AllowInjector.OriginalCall(reason = "Draws the ping line as a second name tag, which other mods should see too")
    @WrapOperation(
        method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitNameTag(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/Vec3;ILnet/minecraft/network/chat/Component;ZIDLnet/minecraft/client/renderer/state/level/CameraRenderState;)V", ordinal = 1)
    )
    private void polynametag$pingAbove(SubmitNodeCollector collector, PoseStack poseStack, Vec3 attachment, int yOffset, Component name, boolean seeThrough, int light, double distanceSq, CameraRenderState camera, Operation<Void> original, EntityRenderState state) {
        original.call(collector, poseStack, attachment, yOffset, name, seeThrough, light, distanceSq, camera);
        Component ping = NametagRenderer.pingLine(state instanceof AvatarRenderState avatar ? avatar.id : -1);
        if (ping != null) {
            EssentialIcon.endName();
            poseStack.pushPose();
            NametagRenderer.moveToPingLine(poseStack, camera.orientation);
            original.call(collector, poseStack, attachment, yOffset, ping, seeThrough, light, distanceSq, camera);
            poseStack.popPose();
        }
    }
    *///?}
}
//?}
