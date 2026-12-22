package org.polyfrost.polynametag.client;

// Vanilla's text background types without sortOnUpload, because ImmediatelyFast draws sorted types after all text
//? if >= 1.21.11 && < 26.2 {
/*import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.polyfrost.polynametag.mixin.client.RenderTypeInvoker;

public final class NametagRenderTypes {
    public static final RenderType BACKGROUND = RenderTypeInvoker.polynametag$create(
        "polynametag_background",
        RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND).useLightmap().createRenderSetup()
    );

    public static final RenderType BACKGROUND_SEE_THROUGH = RenderTypeInvoker.polynametag$create(
        "polynametag_background_see_through",
        RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND_SEE_THROUGH).useLightmap().createRenderSetup()
    );

    private NametagRenderTypes() {
    }
}
*///?} elif = 1.21.1 {
/*import net.minecraft.client.renderer.RenderType;

public final class NametagRenderTypes {
    public static final RenderType BACKGROUND = copyUnsorted("polynametag_background", RenderType.textBackground());

    public static final RenderType BACKGROUND_SEE_THROUGH = copyUnsorted("polynametag_background_see_through", RenderType.textBackgroundSeeThrough());

    private static RenderType copyUnsorted(String name, RenderType source) {
        return new RenderType(
            name,
            source.format(),
            source.mode(),
            source.bufferSize(),
            source.affectsCrumbling(),
            false,
            source::setupRenderState,
            source::clearRenderState
        ) {
        };
    }

    private NametagRenderTypes() {
    }
}
*///?} else {
public final class NametagRenderTypes {
    private NametagRenderTypes() {
    }
}
//?}
