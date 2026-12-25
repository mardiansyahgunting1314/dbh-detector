package com.treemonitoring.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SocialDistance
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.treemonitoring.BuildConfig
import com.treemonitoring.R

private const val AUTHOR_PAGE = "https://github.com/mardiansyahgunting1314"

/** Shown once, on the first start. */
@Composable
fun IntroScreen(onStart: () -> Unit) = Scaffold(
    bottomBar = {
        Box(Modifier.fillMaxWidth().safeBottom().padding(16.dp), contentAlignment = Alignment.Center) {
            Button(onStart, Modifier.widthIn(max = 480.dp).fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.next), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
) { padding ->
    Page(Modifier.padding(padding)) {
        LanguageButtons()
        Text(stringResource(R.string.intro_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.intro_text), style = MaterialTheme.typography.bodyLarge)
        Steps()
        Facts()
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val noBrowser = stringResource(R.string.no_browser)
    Scaffold(topBar = { TitleBar(stringResource(R.string.about), onBack) }) { padding ->
        Page(Modifier.padding(padding)) {
            Heading(R.string.language)
            LanguageButtons()
            Heading(R.string.how_title)
            Steps()
            Heading(R.string.accuracy_title)
            Text(stringResource(R.string.accuracy_text), style = MaterialTheme.typography.bodyLarge)
            Heading(R.string.app_name)
            Facts()
            Text(stringResource(R.string.made_by), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AUTHOR_PAGE)))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show()
                }
            }) { Text(AUTHOR_PAGE.removePrefix("https://")) }
            Text(
                stringResource(R.string.version, BuildConfig.VERSION_NAME) + " · " + stringResource(R.string.license),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(stringResource(R.string.libraries), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** A scrolling column that does not stretch over a tablet. */
@Composable
private fun Page(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) =
    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content
        )
    }

@Composable
private fun Heading(text: Int) = Text(stringResource(text), style = MaterialTheme.typography.titleLarge)

@Composable
private fun Steps() {
    IconLine(Icons.Filled.SocialDistance, "1. " + stringResource(R.string.step_stand))
    IconLine(Icons.Filled.StayCurrentPortrait, "2. " + stringResource(R.string.step_height))
    IconLine(Icons.Filled.PhotoCamera, "3. " + stringResource(R.string.step_aim))
    Text(stringResource(R.string.one_metre), style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun Facts() {
    IconLine(Icons.Filled.CloudOff, stringResource(R.string.fact_offline))
    IconLine(Icons.Filled.PhoneAndroid, stringResource(R.string.fact_no_login))
    IconLine(Icons.Filled.Code, stringResource(R.string.fact_open))
}
