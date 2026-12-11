package org.polyfrost.polynametag.mixin.client;

//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import org.polyfrost.polynametag.client.DeferredNametagPhase;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// 26.3 draws the see-through layer, which holds the background, after everything else, so the background covers the text.
// With PolyNametag's background on, route see-through and normal parts into separate phases executed in order after solid geometry.
// With drawing over translucent blocks on, both parts go to separate deferred phases drawn in order after translucent terrain.
@Mixin(SubmitNodeCollection.class)
public abstract class Mixin_SeeThroughNametagOrder implements DeferredNametagPhase {
    @Unique private final TranslucentFeatureRenderPhase polynametag$solidSeeThrough = new TranslucentFeatureRenderPhase();
    @Unique private final SimpleFeatureRenderPhase polynametag$solidNormal = new SimpleFeatureRenderPhase();
    @Unique private final TranslucentFeatureRenderPhase polynametag$deferredSeeThrough = new TranslucentFeatureRenderPhase();
    @Unique private final TranslucentFeatureRenderPhase polynametag$deferredNormal = new TranslucentFeatureRenderPhase();
    @Unique private List<FeatureRenderPhase<?>> polynametag$allPhases;

    @Shadow
    private static boolean canRenderAsSolid(TextFeatureRenderer.Content content) {
        throw new AssertionError();
    }

    @Override
    public FeatureRenderPhase<?> polynametag$solidSeeThroughNametags() {
        return polynametag$solidSeeThrough;
    }

    @Override
    public FeatureRenderPhase<?> polynametag$solidNormalNametags() {
        return polynametag$solidNormal;
    }

    @Override
    public FeatureRenderPhase<?> polynametag$deferredSeeThroughNametags() {
        return polynametag$deferredSeeThrough;
    }

    @Override
    public FeatureRenderPhase<?> polynametag$deferredNormalNametags() {
        return polynametag$deferredNormal;
    }

    @WrapMethod(method = "allPhases")
    private List<FeatureRenderPhase<?>> polynametag$addNametagPhases(Operation<List<FeatureRenderPhase<?>>> original) {
        if (polynametag$allPhases == null) {
            List<FeatureRenderPhase<?>> phases = new ArrayList<>(original.call());
            phases.add(polynametag$solidSeeThrough);
            phases.add(polynametag$solidNormal);
            phases.add(polynametag$deferredSeeThrough);
            phases.add(polynametag$deferredNormal);
            polynametag$allPhases = phases;
        }

        return polynametag$allPhases;
    }

    @WrapOperation(
        method = "submitNameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;submitNameTagPart(Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Submit;)V",
            ordinal = 0
        )
    )
    private void polynametag$routeNormalPart(SubmitNodeCollection collection, TextFeatureRenderer.Submit part, Operation<Void> original) {
        if (polynametag$deferring()) {
            polynametag$deferredNormal.submit(part);
            return;
        }
        if (polynametag$backgroundFirst() && canRenderAsSolid(part.content())) {
            polynametag$solidNormal.submit(part);
            return;
        }

        original.call(collection, part);
    }

    @WrapOperation(
        method = "submitNameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;submitNameTagPart(Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Submit;)V",
            ordinal = 1
        )
    )
    private void polynametag$deferSneakingTag(SubmitNodeCollection collection, TextFeatureRenderer.Submit part, Operation<Void> original) {
        if (polynametag$deferring()) {
            polynametag$deferredNormal.submit(part);
            return;
        }

        original.call(collection, part);
    }

    @WrapOperation(
        method = "submitNameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/TranslucentSubmit;)V"
        )
    )
    private void polynametag$routeSeeThroughPart(TranslucentFeatureRenderPhase phase, TranslucentSubmit seeThrough, Operation<Void> original) {
        if (polynametag$deferring()) {
            polynametag$deferredSeeThrough.submit(seeThrough);
            return;
        }
        if (polynametag$backgroundFirst()) {
            polynametag$solidSeeThrough.submit(seeThrough);
            return;
        }

        original.call(phase, seeThrough);
    }

    @Unique
    private static boolean polynametag$deferring() {
        return RenderSystem.isRenderingLevel && PolyNametagConfig.isEnabled() && PolyNametagConfig.isDrawOverTranslucent();
    }

    @Unique
    private static boolean polynametag$backgroundFirst() {
        return PolyNametagConfig.isEnabled() && PolyNametagConfig.INSTANCE.getBackground();
    }
}
//?} else {
/*public abstract class Mixin_SeeThroughNametagOrder {
}
*///?}
