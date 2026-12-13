package com.nedmah.textlector.ui.format

import kotlin.math.roundToInt

fun formatMinutes(minutes: Float): String {
    val total = minutes.toInt()
    val h = total / 60
    val m = total % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun formatSeconds(seconds: Float): String {
    val tenths = (seconds * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}