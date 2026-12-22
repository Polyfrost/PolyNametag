package org.polyfrost.polynametag.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if > 1.8.9 {
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//?}
import net.minecraft.client.renderer.entity.EntityRenderer;
//? if >= 1.21.10
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? if >= 1.21.4
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//? if >= 1.21.10
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
//? if >= 1.21.10
import org.jspecify.annotations.Nullable;
//? if >= 1.21.4
import org.objectweb.asm.Opcodes;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class Mixin_ShowInInventory /*? if >= 1.21.4 {*/ <S extends EntityRenderState> /*?}*/ {
    //? if >= 1.21.10 {
    //? if >= 26.1 {
    @ModifyExpressionValue(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = {
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;nameTag:Lnet/minecraft/network/chat/Component;", opcode = Opcodes.GETFIELD),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;scoreText:Lnet/minecraft/network/chat/Component;", opcode = Opcodes.GETFIELD)
    })
    //?} else
    //@ModifyExpressionValue(method = "submitNameTag", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;nameTag:Lnet/minecraft/network/chat/Component;", opcode = Opcodes.GETFIELD))
    private @Nullable Component polynametag$hideNametagInInventory(@Nullable Component value, S instance) {
        Entity player = NametagRenderer.currentPlayer();
        if (instance instanceof AvatarRenderState avatar &&
                player != null && avatar.id == player.getId() &&
                PolyNametagConfig.isEnabled() &&
                !PolyNametagConfig.isShowInInventory() &&
                NametagRenderer.isInventoryScreenOpen()) {
            return null;
        }
        return value;
    }
    //?} elif > 1.8.9 {
    /*@ModifyExpressionValue(method = "renderNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"))
    private double polynametag$hideNametagInInventory(double value, Entity entity) {
        if (entity.equals(NametagRenderer.currentPlayer()) &&
                PolyNametagConfig.isEnabled() &&
                !PolyNametagConfig.isShowInInventory() &&
                NametagRenderer.isInventoryScreenOpen()) {
            return Integer.MAX_VALUE;
        }
        return value;
    }
    *///?} else {
    /*@ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;squaredDistanceTo(Lnet/minecraft/world/entity/Entity;)D"))
    private double polynametag$hideNametagInInventory(double value, Entity instance) {
        if (instance.equals(NametagRenderer.currentPlayer()) &&
                PolyNametagConfig.isEnabled() &&
                !PolyNametagConfig.isShowInInventory() &&
                NametagRenderer.isInventoryScreenOpen()) {
            return Integer.MAX_VALUE;
        }
        return value;
    }
    *///?}
}
