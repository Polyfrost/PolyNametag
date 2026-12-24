package org.polyfrost.polynametag.client

// Mixin_NametagSubmitYield implements these, the bodies only exist for the class tweaker's injected interface
interface BackgroundYieldHolder {
    fun `polynametag$backgroundYielded`(): Boolean = throw UnsupportedOperationException()

    fun `polynametag$vanillaBackground`(): Int = throw UnsupportedOperationException()

    fun `polynametag$iconWidth`(): Float = throw UnsupportedOperationException()

    fun `polynametag$styleBackground`(): Unit = throw UnsupportedOperationException()
}
