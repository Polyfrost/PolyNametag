package org.polyfrost.polynametag.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobRenderer.class)
public abstract class Mixin_RespectCustomNameVisible {
    @ModifyExpressionValue(method = "shouldRenderNameTag(Lnet/minecraft/world/entity/Mob;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;shouldShowNameTag()Z"))
    private boolean polynametag$respectCustomNameVisible(boolean original, Mob mob) {
        return original || (PolyNametagConfig.isEnabled() && mob.isCustomNameVisible());
    }
}
*///?}
