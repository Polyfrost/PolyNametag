package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "gg.essential.cosmetics.IconCosmeticRenderer", remap = false)
public abstract class Mixin_StyleEssentialIcon {
    @ModifyVariable(method = "drawNameTagIconAndVersionConsistentPadding", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int polynametag$untintIcon(int color) {
        return NametagRenderer.iconColor(color);
    }

    @ModifyExpressionValue(method = "drawNameTagIconAndVersionConsistentPadding", at = @At(value = "CONSTANT", args = "floatValue=3.5"), require = 0)
    private float polynametag$iconY(float y) {
        return NametagRenderer.translateY(y);
    }

    @ModifyExpressionValue(
        method = "/^drawVersionConsistentNameplatePadding-/",
        at = {@At(value = "CONSTANT", args = "doubleValue=-1.0"), @At(value = "CONSTANT", args = "doubleValue=9.0")},
        require = 0
    )
    private double polynametag$paddingY(double y) {
        return NametagRenderer.translateY((float) y);
    }
}
//?} else {
/*public abstract class Mixin_StyleEssentialIcon {
}
*///?}
