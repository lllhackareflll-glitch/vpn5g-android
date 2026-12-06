package com.v2ray.ang.ui.vpn5g

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.enums.Language
import com.v2ray.ang.handler.vpn5g.Vpn5gLanguagePicker

/**
 * First-launch language picker (v1.1.41, item 11a): the user picks
 * the language FIRST; only then does the app open, in that
 * language. The choice is remembered (PREF_LANGUAGE), so this
 * screen shows once. It offers exactly the complete locales
 * ([Vpn5gLanguagePicker.OFFERED_LANGUAGES]) with Persian as the
 * default suggestion.
 *
 * Each language's name is shown in its own language. A language's
 * own name is not a translation, so it is a literal here, not a
 * resource; the title, subtitle, and "recommended" badge are
 * localized resources.
 */
@Composable
fun Vpn5gLanguagePickerScreen(
    onLanguageChosen: (String) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
    ) {
        Text(
            text = stringResource(R.string.vpn5g_language_picker_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.vpn5g_language_picker_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        Vpn5gLanguagePicker.OFFERED_LANGUAGES.forEach { language ->
            val isDefault = language == Vpn5gLanguagePicker.DEFAULT_SUGGESTION
            if (isDefault) {
                Button(
                    onClick = { onLanguageChosen(language.code) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = language.nativeName() + " · " +
                            stringResource(R.string.vpn5g_language_picker_default),
                        fontSize = 18.sp,
                    )
                }
            } else {
                OutlinedButton(
                    onClick = { onLanguageChosen(language.code) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = language.nativeName(), fontSize = 18.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** A language's own name, in that language (not a translation). Pure. */
private fun Language.nativeName(): String = when (this) {
    Language.PERSIAN -> "فارسی"
    Language.ENGLISH -> "English"
    Language.AZERBAIJANI -> "Azərbaycan dili"
    else -> code
}
