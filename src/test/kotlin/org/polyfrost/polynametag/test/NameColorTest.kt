package org.polyfrost.polynametag.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.polyfrost.polynametag.client.mostUsedColor

class NameColorTest {
    @ParameterizedTest
    @CsvSource(
        "§c§lR §r§cAlex, FF5555",
        "§9§lB §r§9Alex, 5555FF",
        "§f§lW §r§fAlex, FFFFFF",
        "§8§lS §r§8Alex, 555555",
        "§a[VIP§6+§a] Alex, 55FF55",
        "§6[MVP§c++§6] Alex, FFAA00",
        "§CAlex, FF5555",
        "§cAl§rexander, FFFFFF",
        "Alex, FFFFFF",
        "§c, FFFFFF",
        "Alex§, FFFFFF",
        "'', FFFFFF",
    )
    fun `picks the color of most characters`(text: String, expected: String) {
        assertEquals(expected, "%06X".format(text.mostUsedColor()))
    }
}
