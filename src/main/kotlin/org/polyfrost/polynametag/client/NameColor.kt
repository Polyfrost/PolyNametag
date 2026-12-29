package org.polyfrost.polynametag.client

private const val WHITE = 15
private const val GOLD = 6

/**
 * The RGB color that covers the most characters of this text, going by its color codes. Uncolored text is white, and
 * the first color wins a tie.
 */
internal fun String.mostUsedColor(): Int {
    val counts = IntArray(16)
    var color = WHITE
    var best = WHITE
    var index = 0
    while (index < length) {
        if (this[index] == '§' && index + 1 < length) {
            val code = this[index + 1].lowercaseChar()
            if (code == 'r') color = WHITE else if (code in '0'..'9' || code in 'a'..'f') color = code.digitToInt(16)
            index += 2
            continue
        }
        if (!this[index].isWhitespace()) counts[color]++
        index++
    }
    for (candidate in counts.indices) {
        if (counts[candidate] > counts[best]) best = candidate
    }
    return legacyColor(best)
}

// Vanilla builds its 16 text colors the same way: one bit per channel, and one for brightness
private fun legacyColor(index: Int): Int {
    val bright = (index shr 3 and 1) * 0x55
    val red = (index shr 2 and 1) * 0xAA + bright + if (index == GOLD) 0x55 else 0
    val green = (index shr 1 and 1) * 0xAA + bright
    val blue = (index and 1) * 0xAA + bright
    return (red shl 16) or (green shl 8) or blue
}
