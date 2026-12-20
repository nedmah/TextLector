package com.nedmah.textlector.ui.presentation.import_from

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.nedmah.textlector.common.platform.util.FB2_MIME
import com.nedmah.textlector.common.platform.util.displayName
import com.nedmah.textlector.common.platform.util.resolveMimeType

@Composable
actual fun rememberFileLauncher(
    onResult: (uri: String?, mimeType: String, fileName: String?) -> Unit
): (mimeType: String) -> Unit {
    val context = LocalContext.current

    // result may arrive in a new composition or even a recreated Activity,
    // so the type is resolved from the picked file itself, not remembered from the request
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) {
            onResult(null, "", null)
        } else {
            val name = context.displayName(uri)
            onResult(uri.toString(), context.resolveMimeType(uri, name), name)
        }
    }

    return { mimeType ->
        launcher.launch(pickerFilter(mimeType))
    }
}

// most file providers don't know .fb2 and report it as application/octet-stream or xml
// so a strict filter hides FB2 files
private fun pickerFilter(mimeType: String): Array<String> =
    if (mimeType == FB2_MIME) arrayOf("*/*") else arrayOf(mimeType)

