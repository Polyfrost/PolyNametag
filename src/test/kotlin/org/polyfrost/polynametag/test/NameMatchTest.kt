package org.polyfrost.polynametag.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.polyfrost.polynametag.client.containsName

class NameMatchTest {
    @ParameterizedTest
    @ValueSource(strings = ["Alex", "[MVP] Alex", "Alex's Wolf", "✫Alex✫", "Alex99 and Alex"])
    fun `finds the name between other text`(text: String) {
        assertTrue(text.containsName("Alex"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "Alex99", "MyAlex", "Alex_", "alex", "0123456789ABCDEFAlex"])
    fun `ignores longer and other names`(text: String) {
        assertFalse(text.containsName("Alex"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["Alex-J", "[VIP] Alex-J"])
    fun `finds offline names with other characters`(text: String) {
        assertTrue(text.containsName("Alex-J"))
    }
}
