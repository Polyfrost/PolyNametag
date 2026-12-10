package org.polyfrost.polynametag.mixin.client;

//? if >= 26.2 {
import net.minecraft.client.renderer.SubmitNodeCollection;
//?} elif >= 1.21.10 {
/*import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
*///?} else {
/*import net.minecraft.client.renderer.entity.EntityRenderer;
*///?}
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//? if >= 26.2 {
@Mixin(SubmitNodeCollection.class)
//?} elif >= 1.21.10 {
/*@Mixin(NameTagFeatureRenderer.Storage.class)
*///?} else {
/*@Mixin(EntityRenderer.class)
*///?}
public abstract class Mixin_ApplyScaling {
    //? if >= 26.2 {
    @Unique
    private static final String METHOD = "submitNameTag";
    //?} elif >= 1.21.10 {
    /*@Unique
    private static final String METHOD = "add";
    *///?} elif > 1.8.9 {
    /*@Unique
    private static final String METHOD = "renderNameTag";
    *///?} else {
    /*@Unique
    private static final String METHOD = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V";
    *///?}

    //? if > 1.8.9 {
    @Unique
    private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";
    //?} else {
    /*@Unique
    private static final String SCALE = "Lnet/minecraft/client/render/platform/GlStateManager;scalef(FFF)V";
    *///?}

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 0)
    private float polynametag$scaleX(float x) {
        return polynametag$scale(x);
    }

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 1)
    private float polynametag$scaleY(float y) {
        return polynametag$scale(y);
    }

    @ModifyArg(method = METHOD, at = @At(value = "INVOKE", target = SCALE), index = 2)
    private float polynametag$scaleZ(float z) {
        return polynametag$scale(z);
    }

    @Unique
    private static float polynametag$scale(float value) {
        return PolyNametagConfig.isEnabled() ? value * PolyNametagConfig.getScale() : value;
    }
}
