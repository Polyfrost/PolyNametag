package org.polyfrost.polynametag.client

/**
 * Whether [name] is in this text, but not as part of a longer name.
 */
internal fun String.containsName(name: String): Boolean {
    if (name.isEmpty()) return false
    var start = indexOf(name)
    while (start >= 0) {
        if (!isNamePart(start - 1) && !isNamePart(start + name.length)) return true
        start = indexOf(name, start + 1)
    }
    return false
}

private fun String.isNamePart(index: Int): Boolean =
    index in indices && this[index].let { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' }
