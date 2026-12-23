package davi.android.alarmapp.presentation.screens.ringtone

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.fill.Play
import com.adamglin.phosphoricons.fill.Stop
import com.adamglin.phosphoricons.regular.MusicNote
import davi.android.alarmapp.R
import davi.android.alarmapp.presentation.navigation.RouteRingtonePicker
import davi.android.alarmapp.presentation.viewmodel.AddAlarmViewModel

@Composable
fun RingtoneSettingsScreen(
    viewModel: AddAlarmViewModel,
    backStack: SnapshotStateList<Any>
) {
    val state = rememberScalingLazyListState()
    val horizontalPadding = LocalConfiguration.current.screenWidthDp.dp * 0.052f
    val verticalPadding = LocalConfiguration.current.screenHeightDp.dp * 0.16f
    val selectedRingtoneUri by viewModel.ringtoneUri.collectAsState()
    val ringtoneTitle by viewModel.ringtoneTitle
    var isPlayingPreview by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPreview()
        }
    }

    ScreenScaffold(
        scrollState = state,
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding),
        edgeButton = {
            EdgeButton(
                modifier = Modifier.scrollable(
                    state,
                    orientation = Orientation.Vertical,
                    reverseDirection = true,
                    overscrollEffect = rememberOverscrollEffect()
                ),
                onClick = {
                    viewModel.stopPreview()
                    isPlayingPreview = false
                    backStack.removeLastOrNull()
                },
                buttonSize = EdgeButtonSize.Small,
                colors = ButtonDefaults.filledVariantButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
            ) {
                Text(
                    stringResource(R.string.select),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    ) { contentPadding ->
        ScalingLazyColumn(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
            autoCentering = null,
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = stringResource(R.string.alarm_ringtone),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            item {
                Text(
                    text = ringtoneTitle ?: stringResource(R.string.silent_or_none),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            viewModel.stopPreview()
                            isPlayingPreview = false
                            backStack.add(RouteRingtonePicker)
                        },
                        modifier = Modifier.fillMaxWidth(.7f),
                        colors = ButtonDefaults.filledVariantButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = PhosphorIcons.Regular.MusicNote,
                                contentDescription = stringResource(R.string.description_change_sound),
                                tint = Color.Black
                            )
                            Text(
                                stringResource(R.string.selected_ringtone),
                                color = Color.Black,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(2.dp))
                    if (selectedRingtoneUri != null) {
                        IconButton(
                            onClick = {
                                if (isPlayingPreview) {
                                    viewModel.stopPreview()
                                    isPlayingPreview = false
                                } else {
                                    viewModel.playPreview(selectedRingtoneUri)
                                    isPlayingPreview = true
                                }
                            },
                            enabled = selectedRingtoneUri != null,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            if (isPlayingPreview) {
                                Icon(
                                    imageVector = PhosphorIcons.Fill.Stop,
                                    contentDescription = stringResource(R.string.description_stop_preview),
                                    tint = Color.Black
                                )
                            } else {
                                Icon(
                                    imageVector = PhosphorIcons.Fill.Play,
                                    contentDescription = stringResource(R.string.description_play_preview),
                                    tint = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
