package org.polyfrost.polynametag.test

//? if > 1.8.9 {
import net.minecraft.network.chat.Component
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.polyfrost.polynametag.client.ComponentMemo

class ComponentMemoTest {
    private val memo = ComponentMemo<String>(HashMap())

    private fun get(variant: Int) = memo.get("name", variant) { Component.empty().append("text") }

    @Test
    fun `returns the same object until the variant changes`() {
        val first = get(1)
        assertSame(first, get(1))
        assertNotSame(first, get(2))
    }

    @Test
    fun `rebuilds text that another mod appended to`() {
        val first = get(1)
        first.siblings.add(Component.literal("icon"))
        assertNotSame(first, get(1))
    }
}
//?}
