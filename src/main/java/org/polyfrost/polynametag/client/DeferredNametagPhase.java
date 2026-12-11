package org.polyfrost.polynametag.client;

//? if >= 26.3 {
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;

// Implemented on SubmitNodeCollection: ordered nametag phases for solid and deferred rendering
public interface DeferredNametagPhase {
    FeatureRenderPhase<?> polynametag$solidSeeThroughNametags();

    FeatureRenderPhase<?> polynametag$solidNormalNametags();

    FeatureRenderPhase<?> polynametag$deferredSeeThroughNametags();

    FeatureRenderPhase<?> polynametag$deferredNormalNametags();
}
//?} else {
/*public interface DeferredNametagPhase {
}
*///?}
