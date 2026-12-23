package org.polyfrost.polynametag.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
//? if > 1.8.9 {
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
//?} else {
/*import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.text.Text;
import net.minecraft.world.entity.LivingEntity;
*///?}
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if > 1.8.9 {
@Mixin(EntityRenderer.class)
//?} else
//@Mixin(LivingEntityRenderer.class)
public abstract class Mixin_OwnNickname {
    //? if > 1.8.9 {
    @ModifyExpressionValue(method = /*? if >= 1.21.4 {*/ "getNameTag" /*?} else {*/ /*"render" *//*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDisplayName()Lnet/minecraft/network/chat/Component;"))
    private Component polynametag$ownNickname(Component name, @Local(argsOnly = true) Entity entity) {
        return NametagRenderer.ownDisplayName(name, entity);
    }
    //?} else {
    /*@ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/world/entity/LivingEntity;DDD)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDisplayName()Lnet/minecraft/text/Text;"))
    private Text polynametag$ownNickname(Text name, @Local(argsOnly = true) LivingEntity entity) {
        return NametagRenderer.ownDisplayName(name, entity);
    }
    *///?}
}
