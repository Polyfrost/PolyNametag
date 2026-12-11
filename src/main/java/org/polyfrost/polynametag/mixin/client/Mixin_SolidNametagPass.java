package org.polyfrost.polynametag.mixin.client;

//? if >= 26.3 {
//? if >= 26.4
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Objects;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import org.polyfrost.polynametag.client.DeferredNametagPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Executes PolyNametag's ordered solid nametag phases after all solid geometry so see-through backgrounds precede bright text.
@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
public abstract class Mixin_SolidNametagPass {
    @Shadow private FeatureFrameContext context;
    @Shadow private SubmitNodeStorage submitNodeStorage;

    @Shadow
    private void executePhase(FeatureRenderPhase<?> phase, FeatureFrameContext context, RenderPass renderPass) {
        throw new AssertionError();
    }

    @Inject(method = "executeSolid", at = @At("TAIL"))
    private void polynametag$executeSolidNametags(RenderPass renderPass, CallbackInfo ci) {
        //? if >= 26.4 {
        // World frames run solid nametags in LevelRenderer after blitSky so improved fog does not overwrite backgrounds against the sky.
        if (RenderSystem.isRenderingLevel) {
            return;
        }
        //?}
        FeatureFrameContext frameContext = Objects.requireNonNull(context);
        SubmitNodeStorage storage = Objects.requireNonNull(submitNodeStorage);
        for (SubmitNodeCollection collection : storage.getSubmitsPerOrder().values()) {
            executePhase(((DeferredNametagPhase) collection).polynametag$solidSeeThroughNametags(), frameContext, renderPass);
        }
        for (SubmitNodeCollection collection : storage.getSubmitsPerOrder().values()) {
            executePhase(((DeferredNametagPhase) collection).polynametag$solidNormalNametags(), frameContext, renderPass);
        }
    }
}
//?} else {
/*public abstract class Mixin_SolidNametagPass {
}
*///?}
