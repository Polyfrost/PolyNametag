package org.polyfrost.polynametag.mixin.client;

//? if = 26.1 || = 26.2 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
//? if = 26.2 {
import org.polyfrost.polynametag.client.NametagRect;
import org.polyfrost.polynametag.client.PolyNametagConfig;
//?} else
//import org.polyfrost.polynametag.client.NametagDeferral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class Mixin_NametagMatrices262 {
    //~ if = 26.1 'LevelRenderer;render' -> 'LevelRenderer;renderLevel'
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;render"))
    private void polynametag$captureMatrices(CallbackInfo ci, @Local(name = "projectionMatrix") Matrix4f projection) {
        //? if = 26.2 {
        NametagRect.begin(projection, PolyNametagConfig.isEnabled() && PolyNametagConfig.isDrawOverTranslucent());
        //?} else
        //NametagDeferral.beginLevel(projection);
    }

    //? if = 26.2 {
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;render", shift = At.Shift.AFTER))
    private void polynametag$endMatrices(CallbackInfo ci) {
        NametagRect.end();
    }
    //?}
}
*///?} else {
public abstract class Mixin_NametagMatrices262 {
}
//?}
