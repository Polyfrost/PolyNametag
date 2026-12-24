package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderer.class)
public interface EntityRendererInvoker {
    @Invoker("renderNameTag")
    void polynametag$renderNameTag(Entity entity, String name, double x, double y, double z, int maxDistance);
}
*///?} else {
public interface EntityRendererInvoker {
}
//?}
