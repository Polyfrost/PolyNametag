package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.entity.Entity;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class Mixin_ShowPing {
    @ModifyVariable(
        method = "renderNameTag(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;DDDLjava/lang/String;FD)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private String polynametag$showPing(String name, @Local(argsOnly = true) ClientPlayerEntity player) {
        return NametagRenderer.withPing(player, name);
    }

    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;DDDLjava/lang/String;FD)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/entity/Entity;DDDLjava/lang/String;FD)V")
    )
    private void polynametag$pingAbove(PlayerRenderer renderer, Entity entity, double x, double y, double z, String name, float scale, double distanceSq, Operation<Void> original) {
        original.call(renderer, entity, x, y, z, name, scale, distanceSq);
        String ping = NametagRenderer.pingLine(entity);
        if (ping != null) {
            ((EntityRendererInvoker) renderer).polynametag$renderNameTag(entity, ping, x, y + NametagRenderer.pingLineOffset(scale), z, 64);
        }
    }
}
*///?} else {
public abstract class Mixin_ShowPing {
}
//?}
