package org.polyfrost.polynametag.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.polyfrost.polynametag.client.NametagPreview;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class Mixin_EnableSelfNametag<T extends LivingEntity> {
    @ModifyReturnValue(method = /*? if >=1.21.4 {*/ "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z" /*?} else {*/ /*"shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z" *//*?}*/, at = @At("RETURN"))
    private boolean polynametag$enableSelfNametag(boolean original, T livingEntity) {
        if (NametagPreview.drawingPlayer) {
            return false;
        }
        if (NametagRenderer.showsOwnNametag() && NametagRenderer.isCurrentPlayer(livingEntity)) {
            return !(livingEntity instanceof Player player && player.isInvisible() && player.isInvisibleTo(player))
                    && !NametagRenderer.serverHidesOwnNametag(livingEntity);
        } else {
            return original;
        }
    }
}
