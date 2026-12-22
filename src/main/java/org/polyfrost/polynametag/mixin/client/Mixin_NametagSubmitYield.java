package org.polyfrost.polynametag.mixin.client;

//? if >= 1.21.10 && < 26.3 {
/*import org.polyfrost.polynametag.client.BackgroundYieldHolder;
import org.polyfrost.polynametag.client.EssentialIcon;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.2
@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer$Submit")
//? if < 26.2
//@Mixin(targets = "net.minecraft.client.renderer.SubmitNodeStorage$NameTagSubmit")
public abstract class Mixin_NametagSubmitYield implements BackgroundYieldHolder {
    @Shadow
    @Final
    @Mutable
    private int backgroundColor;

    @Unique
    private boolean polynametag$backgroundYielded;

    @Unique
    private int polynametag$vanillaBackground;

    @Unique
    private float polynametag$iconWidth;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void polynametag$captureYield(CallbackInfo ci) {
        polynametag$backgroundYielded = NametagRenderer.getBackgroundYielded();
        polynametag$vanillaBackground = backgroundColor;
        polynametag$iconWidth = EssentialIcon.width();
    }

    @Override
    public boolean polynametag$backgroundYielded() {
        return polynametag$backgroundYielded;
    }

    @Override
    public int polynametag$vanillaBackground() {
        return polynametag$vanillaBackground;
    }

    @Override
    public float polynametag$iconWidth() {
        return polynametag$iconWidth;
    }

    @Override
    public void polynametag$styleBackground() {
        backgroundColor = NametagRenderer.vanillaBackgroundColor(polynametag$vanillaBackground);
    }
}
*///?} else {
public abstract class Mixin_NametagSubmitYield {
}
//?}
