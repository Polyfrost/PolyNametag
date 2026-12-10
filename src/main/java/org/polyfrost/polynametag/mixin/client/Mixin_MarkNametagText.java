package org.polyfrost.polynametag.mixin.client;

//? if >= 26.3 {
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.polyfrost.polynametag.api.NametagStyle;
import org.polyfrost.polynametag.client.NametagStyleHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextFeatureRenderer.Content.Text.class)
public abstract class Mixin_MarkNametagText implements NametagStyleHolder {
    @Unique
    private NametagStyle polynametag$style;

    @Override
    public NametagStyle polynametag$style() {
        return polynametag$style;
    }

    @Override
    public void polynametag$setStyle(NametagStyle style) {
        polynametag$style = style;
    }
}
//?} else {
/*public abstract class Mixin_MarkNametagText {
}
*///?}
