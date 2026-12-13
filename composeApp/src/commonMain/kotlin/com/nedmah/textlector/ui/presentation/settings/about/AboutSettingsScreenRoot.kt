package com.nedmah.textlector.ui.presentation.settings.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.common.platform.util.plainTextClipEntry
import com.nedmah.textlector.domain.model.AppInfo
import com.nedmah.textlector.domain.model.AppLinks
import com.nedmah.textlector.domain.model.RateTarget
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsIconRowInset
import com.nedmah.textlector.ui.presentation.settings.components.SettingsRow
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.about_email_copied
import textlector.composeapp.generated.resources.about_feedback
import textlector.composeapp.generated.resources.about_link_copied
import textlector.composeapp.generated.resources.about_privacy
import textlector.composeapp.generated.resources.about_rate
import textlector.composeapp.generated.resources.about_source_code
import textlector.composeapp.generated.resources.about_source_code_summary
import textlector.composeapp.generated.resources.about_star
import textlector.composeapp.generated.resources.about_tagline
import textlector.composeapp.generated.resources.about_version
import textlector.composeapp.generated.resources.about_version_short
import textlector.composeapp.generated.resources.app_icon
import textlector.composeapp.generated.resources.app_name
import textlector.composeapp.generated.resources.ic_code
import textlector.composeapp.generated.resources.ic_mail
import textlector.composeapp.generated.resources.ic_shield
import textlector.composeapp.generated.resources.ic_star_empty
import textlector.composeapp.generated.resources.settings_category_about

private val AppIconSize = 64.dp
private val AppIconShape = RoundedCornerShape(16.dp)

@Composable
fun AboutSettingsScreenRoot(
    onBack: () -> Unit,
    appInfo: AppInfo = koinInject(),
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var fallbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val emailCopied = stringResource(Res.string.about_email_copied)
    val linkCopied = stringResource(Res.string.about_link_copied)
    val appName = stringResource(Res.string.app_name)


    // no browser or email app: copy the address instead of crashing, and say so
    fun open(uri: String, copyText: String, message: String) {
        runCatching { uriHandler.openUri(uri) }.onFailure {
            scope.launch { clipboard.setClipEntry(plainTextClipEntry(copyText)) }
            fallbackMessage = message
        }
    }

    AboutSettingsScreen(
        appInfo = appInfo,
        fallbackMessage = fallbackMessage,
        onOpenLink = { url -> open(url, copyText = url, message = linkCopied) },
        onWriteEmail = {
            open(feedbackMailto(appName, appInfo), copyText = AppLinks.FEEDBACK_EMAIL, message = emailCopied)
        },
        onBack = onBack,
    )
}

@Composable
private fun AboutSettingsScreen(
    appInfo: AppInfo,
    fallbackMessage: String?,
    onOpenLink: (String) -> Unit,
    onWriteEmail: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsScaffold(title = stringResource(Res.string.settings_category_about), onBack = onBack) {
        AppCard(appInfo)
        SettingsGroup {
            SettingsRow(
                title = stringResource(Res.string.about_source_code),
                summary = stringResource(Res.string.about_source_code_summary),
                icon = painterResource(Res.drawable.ic_code),
                showChevron = false,
                onClick = { onOpenLink(AppLinks.GITHUB) }
            )
            SettingsDivider(startInset = SettingsIconRowInset)
            SettingsRow(
                title = stringResource(Res.string.about_privacy),
                icon = painterResource(Res.drawable.ic_shield),
                showChevron = false,
                onClick = { onOpenLink(AppLinks.PRIVACY_POLICY) }
            )
            appInfo.rateTarget?.let { target ->
                SettingsDivider(startInset = SettingsIconRowInset)
                SettingsRow(
                    title = stringResource(target.title()),
                    icon = painterResource(Res.drawable.ic_star_empty),
                    showChevron = false,
                    onClick = { onOpenLink(target.url()) }
                )
            }
            SettingsDivider(startInset = SettingsIconRowInset)
            SettingsRow(
                title = stringResource(Res.string.about_feedback),
                summary = AppLinks.FEEDBACK_EMAIL,
                icon = painterResource(Res.drawable.ic_mail),
                showChevron = false,
                onClick = onWriteEmail
            )
        }
        fallbackMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AppCard(appInfo: AppInfo) {
    SettingsGroup {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(Res.drawable.app_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(AppIconSize)
                    .clip(AppIconShape)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = versionText(appInfo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun versionText(appInfo: AppInfo): String =
    if (appInfo.buildNumber.isBlank()) stringResource(Res.string.about_version_short, appInfo.versionName)
    else stringResource(Res.string.about_version, appInfo.versionName, appInfo.buildNumber)

private fun RateTarget.title(): StringResource = when (this) {
    is RateTarget.Store -> Res.string.about_rate
    RateTarget.GitHubStar -> Res.string.about_star
}

private fun RateTarget.url(): String = when (this) {
    is RateTarget.Store -> url
    RateTarget.GitHubStar -> AppLinks.GITHUB
}

private fun feedbackMailto(appName: String, appInfo: AppInfo): String {
    val subject = "$appName ${appInfo.versionName} (${appInfo.device})"
    return "mailto:${AppLinks.FEEDBACK_EMAIL}?subject=${subject.percentEncoded()}"
}

// mailto subjects need percent-encoding; device names may contain spaces and non-ASCII characters
private fun String.percentEncoded(): String = buildString {
    this@percentEncoded.encodeToByteArray().forEach { byte ->
        val char = byte.toInt().toChar()
        if (char.isLetterOrDigit() && char.code < 128 || char in "-_.~") {
            append(char)
        } else {
            append('%')
            append((byte.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
        }
    }
}