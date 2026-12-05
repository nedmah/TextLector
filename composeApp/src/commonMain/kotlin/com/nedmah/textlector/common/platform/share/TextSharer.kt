package com.nedmah.textlector.common.platform.share

import androidx.compose.runtime.Composable

@Composable
expect fun rememberTextSharer(): ((String) -> Unit)?