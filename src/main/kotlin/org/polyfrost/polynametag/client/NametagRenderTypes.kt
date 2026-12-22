package org.polyfrost.polynametag.client

//? if >= 1.21.11 && < 26.2 {
/*import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType

// Vanilla's text background types without sortOnUpload, because ImmediatelyFast draws sorted types after all text
object NametagRenderTypes {
    @JvmField
    val BACKGROUND: RenderType = RenderType.create(
        "polynametag_background",
        RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND).useLightmap().createRenderSetup()
    )

    @JvmField
    val BACKGROUND_SEE_THROUGH: RenderType = RenderType.create(
        "polynametag_background_see_through",
        RenderSetup.builder(RenderPipelines.TEXT_BACKGROUND_SEE_THROUGH).useLightmap().createRenderSetup()
    )
}
*///?} elif = 1.21.1 {
/*import net.minecraft.client.renderer.RenderType

// Vanilla's text background types without sortOnUpload, because ImmediatelyFast draws sorted types after all text
object NametagRenderTypes {
    @JvmField
    val BACKGROUND: RenderType = copyUnsorted("polynametag_background", RenderType.textBackground())

    @JvmField
    val BACKGROUND_SEE_THROUGH: RenderType = copyUnsorted("polynametag_background_see_through", RenderType.textBackgroundSeeThrough())

    private fun copyUnsorted(name: String, source: RenderType): RenderType = object : RenderType(
        name,
        source.format(),
        source.mode(),
        source.bufferSize(),
        source.affectsCrumbling(),
        false,
        source::setupRenderState,
        source::clearRenderState
    ) {}
}
*///?}
