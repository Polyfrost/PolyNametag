package org.polyfrost.polynametag.client;

public interface BackgroundYieldHolder {
    // Mixin_NametagSubmitYield implements it, this body only exists for the class tweaker's injected interface
    default boolean polynametag$backgroundYielded() {
        throw new UnsupportedOperationException();
    }
}
