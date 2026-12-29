package org.polyfrost.polynametag.client

//? if > 1.8.9 {
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component

/**
 * Keeps built text between frames. The same object has to come back for its width and glyphs to be reused.
 * Like the visual order vanilla keeps in a component, results last until the language changes.
 */
internal class ComponentMemo<K : Any>(private val results: MutableMap<K, Result>) {
    private var language: Language? = null

    fun get(key: K, variant: Int, build: () -> Component): Component {
        val current = Language.getInstance()
        if (language !== current || results.size >= LIMIT) {
            results.clear()
            language = current
        }
        val known = results[key]
        // another mod may have appended to the result, which would otherwise add up every frame
        if (known != null && known.variant == variant && known.component.siblings.size == known.siblings) return known.component
        return build().also { results[key] = Result(it, variant, it.siblings.size) }
    }

    class Result(val component: Component, val variant: Int, val siblings: Int)

    private companion object {
        const val LIMIT = 1024
    }
}
//?}
