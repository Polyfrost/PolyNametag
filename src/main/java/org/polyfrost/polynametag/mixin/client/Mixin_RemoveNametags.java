package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if > 1.8.9 && <= 1.21.8 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
*///?} elif > 1.21.8 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
//? if >= 26.1
import net.minecraft.client.renderer.state.level.CameraRenderState;
//? if >= 1.21.10 && < 26.1
//import net.minecraft.client.renderer.state.CameraRenderState;
//? if >= 26.1 {
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
//?}
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
*///?}
//? if >= 1.21.10 && < 26.1 {
/*import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.client.NametagRenderer;
*///?}
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if = 1.8.9 {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

@Mixin(EntityRenderer.class)
public abstract class Mixin_RemoveNametags {
    //? if >= 1.21.4 {
    @Unique
    private boolean polynametag$shouldRenderNametag(EntityRenderState state) {
        if (!PolyNametagConfig.isEnabled()) return true;
        if (PolyNametagConfig.isRemoveNametags()) return false;
        //? if >= 1.21.10 && < 26.1 {
        /*Entity player = NametagRenderer.currentPlayer();
        if (!PolyNametagConfig.isShowInInventory() && player != null && state instanceof AvatarRenderState avatar && avatar.id == player.getId() && NametagRenderer.isInventoryScreenOpen()) return false;
        *///?}
        if (/*? if >= 26.2 {*/ Minecraft.getInstance().gui.hud.isHidden() /*?} else {*/ /*!Minecraft.renderNames() *//*?}*/) {
            if (state instanceof ArmorStandRenderState) return !PolyNametagConfig.isHideArmorStandNametagsInHiddenHud();
            if (state instanceof AvatarRenderState) return !PolyNametagConfig.isHidePlayerNametagsInHiddenHud();
            return !PolyNametagConfig.isHideEntityNametagsInHiddenHud();
        }
        return true;
    }
    //?} else {
    /*@Unique
    private boolean polynametag$shouldRenderNametag(Entity entity) {
        if (!PolyNametagConfig.isEnabled()) return true;
        if (PolyNametagConfig.isRemoveNametags()) return false;
        if (!Minecraft.renderNames()) {
            if (entity instanceof ArmorStand) return !PolyNametagConfig.isHideArmorStandNametagsInHiddenHud();
            if (entity instanceof Player) return !PolyNametagConfig.isHidePlayerNametagsInHiddenHud();
            return !PolyNametagConfig.isHideEntityNametagsInHiddenHud();
        }
        return true;
    }
    *///?}

    //? if >= 26.2 {
    @WrapWithCondition(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitNameTag(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/Vec3;ILnet/minecraft/network/chat/Component;ZILnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private boolean polynametag$removeNametag(SubmitNodeCollector instance, PoseStack poseStack, Vec3 vec3, int yOffset, Component component, boolean seeThrough, int packedLight, CameraRenderState cameraRenderState, EntityRenderState state) {
        return polynametag$shouldRenderNametag(state);
    }
    //?} elif >= 26.1 {
    /*@WrapWithCondition(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitNameTag(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/Vec3;ILnet/minecraft/network/chat/Component;ZIDLnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private boolean polynametag$removeNametag(SubmitNodeCollector instance, PoseStack poseStack, Vec3 vec3, int yOffset, Component component, boolean seeThrough, int packedLight, double distanceToCameraSq, CameraRenderState cameraRenderState, EntityRenderState state) {
        return polynametag$shouldRenderNametag(state);
    }
    *///?} elif >= 1.21.10 {
    /*@WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
    private boolean polynametag$removeNametag(EntityRenderer<?, ?> instance, EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        return polynametag$shouldRenderNametag(state);
    }
    *///?} elif > 1.8.9 {
    /*@WrapWithCondition(method = "renderNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"))
    private boolean polynametag$removeNametagInt(Font instance, Component component, float x, float y, int color, boolean shadow, Matrix4f matrix4f, MultiBufferSource multiBufferSource, Font.DisplayMode displayMode, int backgroundColor, int packedLight, Entity entity) {
        return polynametag$shouldRenderNametag(entity);
    }
    *///?} else {
    /*@Inject(method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V", at = @At("HEAD"), cancellable = true)
    private void polynametag$removeNametag(Entity entity, String name, double dx, double dy, double dz, int distance, CallbackInfo ci) {
        if (!polynametag$shouldRenderNametag(entity)) ci.cancel();
    }
    *///?}
}
