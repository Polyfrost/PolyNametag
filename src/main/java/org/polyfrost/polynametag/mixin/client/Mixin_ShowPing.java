package org.polyfrost.polynametag.mixin.client;

//? if >= 1.21.11 {
//? if < 26.1 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
*///?}
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? if < 26.1 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.world.entity.Avatar;
//? if < 26.1 {
/*import net.minecraft.world.phys.Vec3;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.polynametag.client.EssentialIcon;
*///?}
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class Mixin_ShowPing {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void polynametag$showPing(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        state.nameTag = NametagRenderer.withPing(avatar, state.nameTag);
    }

    //? if < 26.1 {
    /*@AllowInjector.OriginalCall(reason = "Draws the ping line as a second name tag, which other mods should see too")
    @WrapOperation(
        method = "submitNameTag(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitNameTag(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/Vec3;ILnet/minecraft/network/chat/Component;ZIDLnet/minecraft/client/renderer/state/CameraRenderState;)V", ordinal = 1)
    )
    private void polynametag$pingAbove(SubmitNodeCollector collector, PoseStack poseStack, Vec3 attachment, int yOffset, Component name, boolean seeThrough, int light, double distanceSq, CameraRenderState camera, Operation<Void> original, AvatarRenderState state) {
        original.call(collector, poseStack, attachment, yOffset, name, seeThrough, light, distanceSq, camera);
        Component ping = NametagRenderer.pingLine(state.id);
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
//?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.polynametag.client.EssentialIcon;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class Mixin_ShowPing {
    @ModifyVariable(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private @Nullable Component polynametag$showPing(Component name, @Local(argsOnly = true) AbstractClientPlayer player) {
        return NametagRenderer.withPing(player, name);
    }

    @AllowInjector.OriginalCall(reason = "Draws the ping line as a second name tag, which other mods should see too")
    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V", ordinal = 1)
    )
    private void polynametag$pingAbove(PlayerRenderer renderer, Entity entity, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick, Operation<Void> original) {
        original.call(renderer, entity, name, poseStack, buffers, light, partialTick);
        Component ping = NametagRenderer.pingLine(entity);
        if (ping != null) {
            EssentialIcon.endName();
            poseStack.pushPose();
            NametagRenderer.moveToPingLine(poseStack, Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            original.call(renderer, entity, ping, poseStack, buffers, light, partialTick);
            poseStack.popPose();
        }
    }
}
*///?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class Mixin_ShowPing {
    @ModifyVariable(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;DDDLjava/lang/String;FD)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private String polynametag$showPing(String name, @Local(argsOnly = true) AbstractClientPlayer player) {
        return NametagRenderer.withPing(player, name);
    }

    // raw, because the renderer only takes players, but another mod may pass a different entity to the wrapped call
    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;DDDLjava/lang/String;FD)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/world/entity/Entity;DDDLjava/lang/String;FD)V")
    )
    private void polynametag$pingAbove(PlayerRenderer renderer, Entity entity, double x, double y, double z, String name, float scale, double distanceSq, Operation<Void> original) {
        original.call(renderer, entity, x, y, z, name, scale, distanceSq);
        String ping = NametagRenderer.pingLine(entity);
        if (ping != null) {
            ((EntityRenderer) renderer).renderNameTag(entity, ping, x, y + NametagRenderer.pingLineOffset(scale), z, 64);
        }
    }
}
*///?}
