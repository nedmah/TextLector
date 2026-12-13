package com.nedmah.textlector.common.platform.file

// files are read into memory whole; bigger ones crashed low-memory devices with OutOfMemoryError
const val MAX_IMPORT_FILE_BYTES: Long = 64L * 1024 * 1024

private const val BYTES_IN_MB = 1024 * 1024

class FileTooLargeException(sizeBytes: Long) : IllegalStateException(
    "File is too large: ${sizeBytes / BYTES_IN_MB} MB (max ${MAX_IMPORT_FILE_BYTES / BYTES_IN_MB} MB)"
)