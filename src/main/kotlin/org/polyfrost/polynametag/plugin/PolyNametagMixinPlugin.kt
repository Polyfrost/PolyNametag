package org.polyfrost.polynametag.plugin

import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo

class PolyNametagMixinPlugin : IMixinConfigPlugin {
    override fun getMixins(): List<String> = buildList {
        //? if >= 26.3 {
        add("client.Mixin_RenderBackgroundShape")
        add("client.Mixin_WrapNametagRender")
        add("client.Mixin_SeeThroughNametagOrder")
        add("client.Mixin_SolidNametagPass")
        add("client.Mixin_NametagPass262")
        add("client.Mixin_NametagMatrices262")
        add("client.PreparedFrameAccessor262")
        //? if >= 26.4
        add("client.Mixin_DepthCopy264")
        //?}

        //? if = 26.2 {
        /*add("client.Mixin_NametagSubmitYield")
        add("client.Mixin_RenderBackgroundShape")
        add("client.Mixin_WrapNametagRender")
        add("client.Mixin_NametagPass262")
        add("client.Mixin_NametagMatrices262")
        add("client.PreparedFrameAccessor262")
        *///?}

        //? if < 26.2 {
        /*add("client.Mixin_WrapNametagRender")
        *///?}

        //? if > 1.8.9 && < 26.2 {
        /*add("client.Mixin_DeferNametags")
        *///?}

        //? if >= 1.21.10 && < 26.2 {
        /*add("client.Mixin_NametagSubmitYield")
        *///?}

        //? if = 26.1 {
        /*add("client.Mixin_NametagMatrices262")
        *///?}

        //? if = 1.8.9 {
        /*add("client.Mixin_RenderBackgroundShape")
        add("client.Mixin_FixSneakingNametag")
        add("client.Mixin_RespectCustomNameVisible")
        add("client.TextRendererInvoker")
        add("client.Mixin_DeferNametags")
        add("client.Mixin_DeferNametagRender")
        *///?}
    }

    override fun shouldApplyMixin(targetClassName: String?, mixinClassName: String?): Boolean = true

    override fun getRefMapperConfig(): String? = null

    override fun onLoad(mixinPackage: String?) {
    }

    override fun acceptTargets(myTargets: Set<String?>?, otherTargets: Set<String?>?) {
    }

    override fun preApply(targetClassName: String?, targetClass: ClassNode?, mixinClassName: String?, mixinInfo: IMixinInfo?) {
    }

    override fun postApply(targetClassName: String?, targetClass: ClassNode?, mixinClassName: String?, mixinInfo: IMixinInfo?) {
    }
}
