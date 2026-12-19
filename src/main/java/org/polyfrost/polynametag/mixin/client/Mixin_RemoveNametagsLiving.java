package org.polyfrost.polynametag.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// shouldShowName drops teamless living entities before Mixin_RemoveNametags runs so the hidden HUD check has to be wrapped here
@Mixin(LivingEntityRenderer.class)
public abstract class Mixin_RemoveNametagsLiving<T extends LivingEntity> {
    //? if >= 26.2 {
    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;isHidden()Z"))
    private boolean polynametag$hiddenHudVisibility(boolean hidden, T livingEntity) {
        if (!hidden || !PolyNametagConfig.isEnabled()) return hidden;
        if (livingEntity instanceof ArmorStand) return PolyNametagConfig.isHideArmorStandNametagsInHiddenHud();
        if (livingEntity instanceof Player) return PolyNametagConfig.isHidePlayerNametagsInHiddenHud();
        return PolyNametagConfig.isHideEntityNametagsInHiddenHud();
    }
    //?} else {
    /*@ModifyExpressionValue(
        method = /^? if >=1.21.4 {^/ "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z" /^?} else {^/ /^"shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z" ^//^?}^/,
        //~ if = 1.8.9 'renderNames' -> 'isDisplayGui'
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;renderNames()Z")
    )
    private boolean polynametag$hiddenHudVisibility(boolean renderNames, T livingEntity) {
        if (renderNames || !PolyNametagConfig.isEnabled()) return renderNames;
        if (livingEntity instanceof ArmorStand) return !PolyNametagConfig.isHideArmorStandNametagsInHiddenHud();
        if (livingEntity instanceof Player) return !PolyNametagConfig.isHidePlayerNametagsInHiddenHud();
        return !PolyNametagConfig.isHideEntityNametagsInHiddenHud();
    }
    *///?}
}
