package com.nedmah.textlector.common.platform.share

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

/**
 * Singleton, holds the latest shared item until the import screen takes it.
 */
class IncomingShares {
    private val _pending = MutableStateFlow<SharedContent?>(null)
    val pending: StateFlow<SharedContent?> = _pending.asStateFlow()

    fun offer(content: SharedContent) {
        _pending.value = content
    }

    fun consume(): SharedContent? = _pending.getAndUpdate { null }
}