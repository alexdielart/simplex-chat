package chat.simplex.common.views.usersettings

import SectionBottomSpacer
import SectionDividerSpaced
import SectionView
import itemHPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import dev.icerock.moko.resources.compose.stringResource
import dev.icerock.moko.resources.compose.painterResource
import chat.simplex.common.BuildConfigCommon
import chat.simplex.common.model.ChatModel
import chat.simplex.common.model.CoreVersionInfo
import chat.simplex.common.platform.ColumnWithScrollBar
import chat.simplex.common.platform.appPlatform
import chat.simplex.common.platform.chatModel
import chat.simplex.common.ui.theme.DEFAULT_PADDING_HALF
import chat.simplex.common.views.helpers.AppBarTitle
import chat.simplex.common.views.helpers.ModalManager
import chat.simplex.common.views.usersettings.networkAndServers.NetworkAndServersView
import chat.simplex.res.MR

@Composable
fun VersionInfoView(
  showSettingsModal: (@Composable (ChatModel) -> Unit) -> (() -> Unit),
  withAuth: (title: String, desc: String, block: () -> Unit) -> Unit,
) {
  var serviceTaps by remember { mutableStateOf(0) }
  val serviceUnlocked = serviceTaps >= 15

  val versionInfo = remember {
    mutableStateOf<CoreVersionInfo?>(null)
  }

  LaunchedEffect(Unit) {
    if (!appPlatform.isAndroid) {
      versionInfo.value = chatModel.controller.apiGetVersion()
    }
  }

  ColumnWithScrollBar {
    AppBarTitle(stringResource(MR.strings.app_version_title))

    SectionView {
      Column(
        Modifier.padding(
          horizontal = itemHPadding,
          vertical = DEFAULT_PADDING_HALF
        )
      ) {
        if (appPlatform.isAndroid) {
          Text(
            String.format(
              stringResource(MR.strings.app_version_name),
              BuildConfigCommon.ANDROID_VERSION_NAME
            ),
            modifier = Modifier.clickable {
              if (serviceTaps < 15) {
                serviceTaps += 1
              }
            }
          )

          Text(String.format(
            stringResource(MR.strings.app_version_code),
            BuildConfigCommon.ANDROID_VERSION_CODE
          ))
        } else {
          Text(String.format(
            stringResource(MR.strings.app_version_name),
            BuildConfigCommon.DESKTOP_VERSION_NAME
          ))

          Text(String.format(
            stringResource(MR.strings.app_version_code),
            BuildConfigCommon.DESKTOP_VERSION_CODE
          ))
        }

        if (!appPlatform.isAndroid) {
          versionInfo.value?.let { info ->
            Text(String.format(
              stringResource(MR.strings.core_version),
              info.version
            ))

            val simplexmqCommit =
              if (info.simplexmqCommit.length >= 7)
                info.simplexmqCommit.substring(0, 7)
              else
                info.simplexmqCommit

            Text(String.format(
              stringResource(MR.strings.core_simplexmq_version),
              info.simplexmqVersion,
              simplexmqCommit
            ))
          }
        }
      }
    }

    if (appPlatform.isAndroid && serviceUnlocked) {
      SectionDividerSpaced()

      SectionView {
        SettingsActionItem(
          painterResource(MR.images.ic_wifi_tethering),
          stringResource(MR.strings.network_and_servers),
          {
            ModalManager.start.showCustomModal { close ->
              NetworkAndServersView(close)
            }
          },
          disabled = chatModel.chatRunning.value != true
        )
      }
    }

    if (!appPlatform.isAndroid || serviceUnlocked) {
      SectionDividerSpaced()
      AdvancedSettingsAppSection(showSettingsModal, withAuth)
    }

    SectionBottomSpacer()
  }
}
