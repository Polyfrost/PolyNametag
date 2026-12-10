package org.polyfrost.polynametag.client;

import org.polyfrost.polynametag.api.NametagStyle;

public interface NametagStyleHolder {
    NametagStyle polynametag$style();

    void polynametag$setStyle(NametagStyle style);
}
