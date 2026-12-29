package org.polyfrost.polynametag.mixin.client;

//? if >= 26.2 {
import net.minecraft.client.renderer.SubmitNodeCollection;
//?} elif >= 1.21.10 {
/*import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
*///?} else
//import net.minecraft.client.renderer.entity.EntityRenderer;
//? if > 1.8.9
import net.minecraft.network.chat.Component;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >= 26.2 {
@Mixin(SubmitNodeCollection.class)
//?} elif >= 1.21.10 {
/*@Mixin(NameTagFeatureRenderer.Storage.class)
*///?} else
//@Mixin(EntityRenderer.class)
public abstract class Mixin_OverrideTextColor {
    //? if >= 26.2 {
    @ModifyVariable(method = "submitNameTag", at = @At("HEAD"), argsOnly = true)
    //?} elif >= 1.21.10 {
    /*@ModifyVariable(method = "add", at = @At("HEAD"), argsOnly = true)
    *///?} elif > 1.8.9 {
    /*@ModifyVariable(method = "renderNameTag", at = @At("HEAD"), argsOnly = true)
    *///?} else
    //@ModifyVariable(method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V", at = @At("HEAD"), argsOnly = true)
    //~ if = 1.8.9 'Component' -> 'String'
    private Component polynametag$overrideTextColor(Component name) {
        //? if = 1.8.9
        //NametagRenderer.rememberNameColor(name);
        return NametagRenderer.overrideTextColor(name);
    }
}
