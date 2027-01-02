package org.polyfrost.polynametag.mixin.client;

//? if > 1.8.9 && < 1.21.10 {
/*import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderer.class)
public interface EntityRendererInvoker {
    @Invoker("shouldShowName")
    boolean polynametag$shouldShowName(Entity entity);
}
*///?}
