package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.client.NametagDeferral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class Mixin_DeferLivingNametag {
    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/world/entity/LivingEntity;DDD)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/world/entity/Entity;DDDLjava/lang/String;FD)V")
    )
    private void polynametag$deferLivingNametag(
        LivingEntityRenderer<?> renderer,
        Entity entity,
        double x,
        double y,
        double z,
        String name,
        float scale,
        double squaredDistance,
        Operation<Void> original
    ) {
        if (!NametagDeferral.shouldDefer()) {
            original.call(renderer, entity, x, y, z, name, scale, squaredDistance);
            return;
        }

        NametagDeferral.defer(entity, () -> original.call(renderer, entity, x, y, z, name, scale, squaredDistance));
    }
}
*///?} else {
public abstract class Mixin_DeferLivingNametag {
}
//?}
