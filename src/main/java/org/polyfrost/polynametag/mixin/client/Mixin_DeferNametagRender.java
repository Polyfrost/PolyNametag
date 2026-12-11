package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.client.NametagDeferral;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityRenderer.class)
public abstract class Mixin_DeferNametagRender {
    @WrapMethod(method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V")
    private void polynametag$deferNametag(Entity entity, String name, double x, double y, double z, int maxDistance, Operation<Void> original) {
        if (!NametagDeferral.shouldDefer()) {
            original.call(entity, name, x, y, z, maxDistance);
            return;
        }

        NametagDeferral.defer(entity, () -> original.call(entity, name, x, y, z, maxDistance));
    }
}
*///?} else {
public abstract class Mixin_DeferNametagRender {
}
//?}
