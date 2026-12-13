package com.nedmah.textlector.data.util

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSFileType
import platform.Foundation.NSFileTypeDirectory
import platform.Foundation.NSNumber

@OptIn(ExperimentalForeignApi::class)
internal fun NSFileManager.directorySize(path : String) : Long {
    val enumerator = enumeratorAtPath(path) ?: return 0L
    var total = 0L
    while (true) {
        val relative = enumerator.nextObject() as? String ?: break
        val attributes = attributesOfItemAtPath("$path/$relative", null) ?: continue
        if (attributes[NSFileType] == NSFileTypeDirectory) continue
        total += when (val size = attributes[NSFileSize]) {
            is NSNumber -> size.longLongValue
            is Number -> size.toLong()
            else -> 0L
        }
    }
    return total
}