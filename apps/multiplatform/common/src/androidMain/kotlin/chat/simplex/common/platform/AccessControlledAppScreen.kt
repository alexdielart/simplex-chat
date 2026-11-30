package chat.simplex.common.platform

import androidx.compose.foundation.layout.*
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import chat.simplex.common.helpers.saveAppLocale
import chat.simplex.res.MR
import dev.icerock.moko.resources.compose.stringResource
import java.util.Locale
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.AppScreen
import chat.simplex.common.model.ChatController.appPrefs
import chat.simplex.common.ui.theme.SimpleXTheme
import chat.simplex.common.views.helpers.DefaultProgressView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AccessControlledAppScreen() {
  val accessState = AccessManager.uiState.collectAsState().value

  when (accessState) {
    AccessUiState.ACTIVE -> AppScreen()

    AccessUiState.CHECKING -> {
      AccessGateSurface {
        DefaultProgressView(stringResource(MR.strings.uitp_access_checking))
      }
    }

    AccessUiState.DISABLED -> {
      ActivationScreen(
        title = stringResource(MR.strings.uitp_access_disabled_title),
        description = stringResource(MR.strings.uitp_access_disabled_description)
      )
    }

    AccessUiState.PENDING -> {
      ActivationScreen(
        title = stringResource(MR.strings.uitp_access_pending_title),
        description = stringResource(MR.strings.uitp_access_pending_description)
      )
    }

    AccessUiState.UNAVAILABLE -> {
      AccessUnavailableScreen()
    }
  }
}

@Composable
private fun ActivationScreen(
  title: String,
  description: String
) {
  val installationId = appPrefs.installationId.get().orEmpty()
  val clipboard = LocalClipboardManager.current
  var copied by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  AccessGateSurface {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.h5,
        textAlign = TextAlign.Center
      )

      Spacer(Modifier.height(12.dp))

      Text(
        text = description,
        textAlign = TextAlign.Center
      )

      Spacer(Modifier.height(32.dp))

      Text(
        text = stringResource(MR.strings.uitp_access_installation_id),
        style = MaterialTheme.typography.subtitle1
      )

      Spacer(Modifier.height(8.dp))

      SelectionContainer {
        Text(
          text = installationId,
          fontFamily = FontFamily.Monospace,
          fontSize = 14.sp,
          textAlign = TextAlign.Center
        )
      }

      Spacer(Modifier.height(12.dp))

      OutlinedButton(
        onClick = {
          if (installationId.isNotEmpty()) {
            clipboard.setText(AnnotatedString(installationId))
            copied = true

            scope.launch {
              delay(2_000)
              copied = false
            }
          }
        },
        enabled = installationId.isNotEmpty()
      ) {
        Text(if (copied) "✓ " + stringResource(MR.strings.uitp_number_copied) else stringResource(MR.strings.copy_verb))
      }

      Spacer(Modifier.height(24.dp))

      Button(
        onClick = { AccessManager.retry() }
      ) {
        Text(stringResource(MR.strings.uitp_access_check_activation))
      }
    }
  }
}

@Composable
private fun AccessUnavailableScreen() {
  AccessGateSurface {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = stringResource(MR.strings.uitp_access_unavailable_title),
        style = MaterialTheme.typography.h5,
        textAlign = TextAlign.Center
      )

      Spacer(Modifier.height(12.dp))

      Text(
        text = stringResource(MR.strings.uitp_access_unavailable_description),
        textAlign = TextAlign.Center
      )

      Spacer(Modifier.height(24.dp))

      Button(
        onClick = { AccessManager.retry() }
      ) {
        Text(stringResource(MR.strings.retry_verb))
      }
    }
  }
}

@Composable
private fun AccessLanguageSelector() {
  val context = LocalContext.current
  var expanded by remember { mutableStateOf(false) }

  val languages = linkedMapOf(
    "en" to "English",
    "ru" to "Русский",
    "es" to "Español",
    "fr" to "Français"
  )

  val currentCode =
    appPrefs.appLanguage.get() ?: Locale.getDefault().language

  val currentName = languages[currentCode] ?: "English"

  Box {
    TextButton(onClick = { expanded = true }) {
      Text("🌐 $currentName ▾")
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false }
    ) {
      languages.forEach { (code, name) ->
        DropdownMenuItem(
          onClick = {
            expanded = false
            val activity = context as? Activity

            if (activity != null) {
              activity.saveAppLocale(
                appPrefs.appLanguage,
                code
              )
            }
          }
        ) {
          Text(
            if (currentCode == code) "✓ $name" else name
          )
        }
      }
    }
  }
}

@Composable
private fun AccessGateSurface(
  content: @Composable () -> Unit
) {
  SimpleXTheme {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colors.background,
      contentColor = MaterialTheme.colors.onBackground
    ) {
      Column(
        Modifier
          .fillMaxSize()
          .systemBarsPadding()
      ) {
        Row(
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.End
        ) {
          AccessLanguageSelector()
        }

        Box(
          Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
          content()
        }
      }
    }
  }
}