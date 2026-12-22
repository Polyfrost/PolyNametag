package org.polyfrost.polynametag.mixin.client;

//? if >= 26.3 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.polyfrost.polynametag.api.NametagStyle;
import org.polyfrost.polynametag.client.EssentialIcon;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.renderer.SubmitNodeCollection")
public abstract class Mixin_WrapNametagRender {
    @Unique
    private static final String POLYNAMETAG$TEXT_INIT = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V";

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE", target = POLYNAMETAG$TEXT_INIT), index = 1)
    private static float polynametag$textY(float y) {
        return NametagRenderer.translateY(y);
    }

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE", target = POLYNAMETAG$TEXT_INIT), index = 3)
    private static boolean polynametag$textShadow(boolean dropShadow, @Local(name = "displayMode", argsOnly = true) Font.DisplayMode displayMode) {
        return displayMode == Font.DisplayMode.SEE_THROUGH ? dropShadow : NametagRenderer.textShadow(dropShadow);
    }

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE", target = POLYNAMETAG$TEXT_INIT), index = 4)
    private static int polynametag$textColor(int color) {
        return NametagRenderer.textColor(NametagRenderer.textColorOverBackground(color));
    }

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE", target = POLYNAMETAG$TEXT_INIT), index = 5)
    private static int polynametag$backgroundColor(int backgroundColor) {
        return NametagRenderer.vanillaBackgroundColor(backgroundColor);
    }

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE", target = POLYNAMETAG$TEXT_INIT), index = 2)
    private static FormattedCharSequence polynametag$markText(
        FormattedCharSequence text,
        @Local(name = "x", argsOnly = true) float x,
        @Local(name = "y", argsOnly = true) float y,
        @Local(name = "color", argsOnly = true) int color,
        @Local(name = "backgroundColor", argsOnly = true) int backgroundColor,
        @Local(name = "displayMode", argsOnly = true) Font.DisplayMode displayMode
    ) {
        if (NametagRenderer.getBackgroundYielded()) {
            return text;
        }
        NametagStyle style = NametagRenderer.ownBackgroundStyle(NametagRenderer.textColorOverBackground(color), backgroundColor, displayMode == Font.DisplayMode.SEE_THROUGH, x, y, EssentialIcon.width());
        return style == null ? text : NametagRenderer.markNametagText(text, style);
    }
}
//?} elif = 26.2 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.polyfrost.polynametag.client.BackgroundYieldHolder;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer")
public abstract class Mixin_WrapNametagRender {
    @Unique
    private static final String POLYNAMETAG$PREPARE_TEXT = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;";

    @ModifyExpressionValue(method = "buildGroup", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;"))
    private Object polynametag$styleSubmitBackground(Object submit) {
        ((BackgroundYieldHolder) submit).polynametag$styleBackground();
        return submit;
    }

    @ModifyArg(method = "prepareText", at = @At(value = "INVOKE", target = POLYNAMETAG$PREPARE_TEXT), index = 2)
    private static float polynametag$textY(float y) {
        return NametagRenderer.translateY(y);
    }

    @ModifyArg(method = "prepareText", at = @At(value = "INVOKE", target = POLYNAMETAG$PREPARE_TEXT), index = 3)
    private static int polynametag$textColor(int color) {
        return NametagRenderer.textColor(color);
    }

    @ModifyArg(method = "prepareText", at = @At(value = "INVOKE", target = POLYNAMETAG$PREPARE_TEXT), index = 4)
    private static boolean polynametag$textShadow(boolean dropShadow) {
        return NametagRenderer.textShadow(dropShadow);
    }

    @ModifyArg(method = "prepareText", at = @At(value = "INVOKE", target = POLYNAMETAG$PREPARE_TEXT), index = 6)
    private static int polynametag$backgroundColor(int backgroundColor) {
        return NametagRenderer.vanillaBackgroundColor(backgroundColor);
    }
}
*///?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
//? if >= 1.21.10 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.polyfrost.polynametag.client.BackgroundYieldHolder;
//?} else {
/^import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.client.EssentialIcon;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
^///?}
//~ if < 1.21.11 'rendertype.RenderType' -> 'RenderType'
import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 1.21.11
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
//~ if < 26.1 'Matrix4fc' -> 'Matrix4f'
import org.joml.Matrix4fc;
import org.polyfrost.polynametag.api.NametagStyle;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 1.21.10 {
@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer")
//?} else {
/^// must stay above Essential (1000), so its icon gets our background, and below PolyPlus (1100), which needs the vanilla one
@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer", priority = 1050)
^///?}
public abstract class Mixin_WrapNametagRender {
    //? if >= 1.21.10 {
    //~ if < 26.1 'renderTranslucent' -> 'render'
    @ModifyExpressionValue(method = "renderTranslucent", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;", ordinal = 0))
    private Object polynametag$styleSeeThroughBackground(Object submit, @Local(argsOnly = true) MultiBufferSource.BufferSource bufferSource) {
        polynametag$styleBackground((SubmitNodeStorage.NameTagSubmit) submit, bufferSource, true);
        return submit;
    }

    //~ if < 26.1 'renderTranslucent' -> 'render'
    @ModifyExpressionValue(method = "renderTranslucent", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;", ordinal = 1))
    private Object polynametag$styleNormalBackground(Object submit, @Local(argsOnly = true) MultiBufferSource.BufferSource bufferSource) {
        polynametag$styleBackground((SubmitNodeStorage.NameTagSubmit) submit, bufferSource, false);
        return submit;
    }

    @Unique
    private static void polynametag$styleBackground(SubmitNodeStorage.NameTagSubmit submit, MultiBufferSource bufferSource, boolean seeThrough) {
        BackgroundYieldHolder holder = (BackgroundYieldHolder) (Object) submit;
        holder.polynametag$styleBackground();
        if (!holder.polynametag$backgroundYielded()) {
            NametagStyle style = NametagRenderer.ownBackgroundStyle(submit.color(), holder.polynametag$vanillaBackground(), seeThrough, submit.x(), submit.y(), holder.polynametag$iconWidth());
            polynametag$drawBackground(style, submit.pose(), bufferSource, seeThrough, submit.lightCoords());
        }
    }
    //?}

    @Unique
    private static void polynametag$drawBackground(
        NametagStyle style,
        //~ if < 26.1 'Matrix4fc' -> 'Matrix4f'
        Matrix4fc matrix,
        MultiBufferSource bufferSource,
        boolean seeThrough,
        int packedLightCoords
    ) {
        if (style == null) {
            return;
        }
        RenderType type;
        //~ if < 1.21.11 'RenderTypes' -> 'RenderType'
        type = seeThrough ? RenderTypes.textBackgroundSeeThrough() : RenderTypes.textBackground();
        VertexConsumer consumer = bufferSource.getBuffer(type);

        int argb = style.getBackgroundColor();
        float[] vertices = NametagRenderer.backgroundQuadBuffer();
        int count = NametagRenderer.backgroundQuads(style);
        for (int i = 0; i < count; i += 2) {
            consumer.addVertex(matrix, vertices[i], vertices[i + 1], NametagRenderer.BACKGROUND_DEPTH)
                .setColor(argb)
                .setLight(packedLightCoords);
        }
    }

    //? if < 1.21.10 {
    /^// PolyPlus replays the score line's draw while Essential is drawing the name, so the icon is looked up here
    @Inject(method = "renderNameTag", at = @At("HEAD"))
    private void polynametag$captureIcon(
        Entity entity,
        Component name,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLightCoords,
        float partialTick,
        CallbackInfo ci,
        @Share("iconWidth") LocalFloatRef iconWidth
    ) {
        iconWidth.set(EssentialIcon.width(entity));
    }
    ^///?}

    // PolyPlus wraps the same call on 1.21.1, so it has to see it before it is styled
    @WrapOperation(
        //? if >= 26.1 {
        method = "renderTranslucent",
        //?} elif >= 1.21.10 {
        /^method = "render",
        ^///?} else
        //method = "renderNameTag",
        at = @At(
            value = "INVOKE",
			//~ if < 26.1 'Matrix4fc' -> 'Matrix4f'
			//~ if < 1.21.8 ')V' -> ')I'
            target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4fc;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)V"
        )
    )
    //~ if < 1.21.8 'void' -> 'int'
    private void wrapNametagRender(
        Font font,
        Component text,
        float x,
        float y,
        int color,
        boolean shadow,
		//~ if < 26.1 'Matrix4fc' -> 'Matrix4f'
        Matrix4fc matrix,
        MultiBufferSource bufferSource,
        Font.DisplayMode displayMode,
        int backgroundColor,
        int packedLightCoords,
        //~ if < 1.21.8 'Void' -> 'Integer'
        Operation<Void> original
        //? if < 1.21.10
        //, @Share("iconWidth") LocalFloatRef iconWidth
    ) {
        //? if < 1.21.10 {
        /^if (!NametagRenderer.getBackgroundYielded()) {
            boolean seeThrough = displayMode == Font.DisplayMode.SEE_THROUGH;
            NametagStyle style = NametagRenderer.ownBackgroundStyle(color, backgroundColor, seeThrough, x, y, iconWidth.get());
            polynametag$drawBackground(style, matrix, bufferSource, seeThrough, packedLightCoords);
        }
        ^///?}
        //~ if < 1.21.8 'original.call(' -> 'return original.call('
        original.call(
            font,
            text,
            x,
            NametagRenderer.translateY(y),
            //? if >= 1.21.10 {
            NametagRenderer.textColor(color),
            //?} else
            //color,
            NametagRenderer.textShadow(shadow),
            matrix,
            bufferSource,
            displayMode,
            NametagRenderer.vanillaBackgroundColor(backgroundColor),
            packedLightCoords
        );
    }
}
*///?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.world.entity.Entity;
import org.polyfrost.polynametag.api.NametagStyle;
import org.polyfrost.polynametag.client.NametagRenderer;
import org.polyfrost.polynametag.client.PolyNametagConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer")
public abstract class Mixin_WrapNametagRender {
    // PolyPlus wraps the same call, so it has to see it before it is styled
    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I",
            ordinal = 0
        )
    )
    private int wrapNametagRender(TextRenderer font, String str, int x, int y, int color, Operation<Integer> original) {
        if (!PolyNametagConfig.isEnabled()) {
            return original.call(font, str, x, y, color);
        }
        NametagStyle style = NametagRenderer.resolve(color, false, NametagRenderer.LEGACY_BACKGROUND, true, x, y, -2.0F * x);
        return polynametag$drawStyled(font, str, x, y, style, original, false);
    }

    @WrapOperation(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I",
            ordinal = 1
        )
    )
    private int wrapOpaqueNametagRender(TextRenderer font, String str, int x, int y, int color, Operation<Integer> original) {
        if (!PolyNametagConfig.isEnabled()) {
            return original.call(font, str, x, y, color);
        }
        NametagStyle style = NametagRenderer.resolve(color, false, 0, false, x, y, -2.0F * x);
        return polynametag$drawStyled(font, str, x, y, style, original, true);
    }

    @Unique
    private static int polynametag$drawStyled(
        TextRenderer font,
        String str,
        int x,
        int y,
        NametagStyle style,
        Operation<Integer> original,
        boolean writesDepth
    ) {
        float dy = style.getTextY() - y;
        boolean moved = dy != 0.0F;
        if (moved) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, dy, 0.0F);
        }
        try {
            int textColor = style.getTextColor();
            if (style.getTextShadow()) {
                if (writesDepth) GlStateManager.depthMask(false);
                GlStateManager.enableAlphaTest();
                TextRendererInvoker invoker = (TextRendererInvoker) font;
                invoker.polynametag$reset();
                invoker.polynametag$drawLayer(str, x + 1.0F, y + 1.0F, textColor, true);
                if (writesDepth) GlStateManager.depthMask(true);
            }
            return original.call(font, str, x, y, textColor);
        } finally {
            if (moved) GlStateManager.popMatrix();
        }
    }

    @ModifyExpressionValue(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;cameraPitch:F")
    )
    private float polynametag$faceCamera(float pitch) {
        return NametagRenderer.cameraPitch(pitch);
    }

    @Unique
    private static final float POLYNAMETAG$SNEAK_OFFSET = 9.374999F;

    @Inject(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/platform/GlStateManager;disableLighting()V",
            shift = At.Shift.AFTER
        )
    )
    private void polynametag$lowerSneakingNametag(Entity entity, String name, double x, double y, double z, int maxDistance, CallbackInfo ci) {
        if (NametagRenderer.lowersSneakingNametag(entity)) {
            GlStateManager.translatef(0.0F, POLYNAMETAG$SNEAK_OFFSET, 0.0F);
        }
    }

    @WrapWithCondition(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/platform/GlStateManager;disableDepthTest()V"
        )
    )
    private boolean polynametag$occludeSneakingNametag(@Local(argsOnly = true) Entity entity) {
        return !NametagRenderer.lowersSneakingNametag(entity);
    }

    @WrapWithCondition(
        method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;DDDI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I",
            ordinal = 1
        )
    )
    private boolean polynametag$skipOpaqueSneakingPass(TextRenderer font, String str, int textX, int textY, int color, @Local(argsOnly = true) Entity entity) {
        return !NametagRenderer.lowersSneakingNametag(entity);
    }
}
*///?}
