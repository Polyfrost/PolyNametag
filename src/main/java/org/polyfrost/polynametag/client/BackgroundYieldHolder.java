package org.polyfrost.polynametag.client;

public interface BackgroundYieldHolder {
    // Mixin_NametagSubmitYield implements these, the bodies only exist for the class tweaker's injected interface
    default boolean polynametag$backgroundYielded() {
        throw new UnsupportedOperationException();
    }

    default int polynametag$vanillaBackground() {
        throw new UnsupportedOperationException();
    }

    default float polynametag$iconWidth() {
        throw new UnsupportedOperationException();
    }

    default void polynametag$styleBackground() {
        throw new UnsupportedOperationException();
    }
}
