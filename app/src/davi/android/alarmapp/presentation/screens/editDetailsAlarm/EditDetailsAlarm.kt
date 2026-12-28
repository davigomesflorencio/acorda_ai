package davi.android.alarmapp.presentation.screens.editDetailsAlarm

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import davi.android.alarmapp.R
import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.presentation.navigation.AlarmDaysWeekScreen
import davi.android.alarmapp.presentation.navigation.RouteEditDetailsAlarm
import davi.android.alarmapp.presentation.navigation.RouteRingtone
import davi.android.alarmapp.presentation.screens.detailsAlarm.alarmCustomizationItems
import davi.android.alarmapp.presentation.screens.detailsAlarm.alarmSplitSwitchColors
import davi.android.alarmapp.presentation.viewmodel.AddAlarmViewModel
import kotlinx.coroutines.launch

@Composable
fun EditDetailsAlarm(
    addAlarmViewModel: AddAlarmViewModel,
    backStack: SnapshotStateList<Any>,
    alarm: Alarm
) {
    val scope = rememberCoroutineScope()
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    var soundActive by remember { mutableStateOf(alarm.soundActive) }
    var alarmVibrate by remember { mutableStateOf(alarm.vibration) }
    var snoozeActive by remember { mutableStateOf(alarm.snoozeActive) }

    val ringtoneTitle by addAlarmViewModel.ringtoneTitle
    val splitSwitchColors = alarmSplitSwitchColors()

    ScreenScaffold(
        scrollState = columnState,
        edgeButton = {
            EdgeButton(
                modifier = Modifier.scrollable(
                    columnState,
                    orientation = Orientation.Vertical,
                    reverseDirection = true,
                    overscrollEffect = rememberOverscrollEffect()
                ),
                onClick = {
                    addAlarmViewModel.addVibration.value = alarmVibrate
                    addAlarmViewModel.addSound.value = soundActive
                    addAlarmViewModel.addSnooze.value = snoozeActive
                    scope.launch {
                        addAlarmViewModel.updateAlarm(alarm)
                    }
                    backStack.remove(RouteEditDetailsAlarm(alarm))
                    backStack.removeLastOrNull()
                },
                buttonSize = EdgeButtonSize.Small,
                colors = ButtonDefaults.filledVariantButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                enabled = true
            ) {
                Text(
                    stringResource(R.string.save),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    ) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding
                        ),
                    transformation = SurfaceTransformation(transformationSpec)
                ) {
                    Text(
                        text = stringResource(R.string.customize_alarm),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            item {
                Text(
                    text = "${addAlarmViewModel.hour.intValue.toString().padStart(2, '0')}:${addAlarmViewModel.minute.intValue.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(ListHeaderDefaults.minimumBottomListContentPadding)
                        .graphicsLayer {
                            with(transformationSpec) {
                                applyContentTransformation(scrollProgress)
                            }
                        }
                )
            }
            alarmCustomizationItems(
                transformationSpec = transformationSpec,
                splitSwitchColors = splitSwitchColors,
                listDays = addAlarmViewModel.listDays,
                selectedDays = addAlarmViewModel.days,
                soundActive = soundActive,
                onSoundChange = { soundActive = it },
                ringtoneTitle = ringtoneTitle,
                alarmVibrate = alarmVibrate,
                onVibrateChange = { alarmVibrate = it },
                snoozeActive = snoozeActive,
                onSnoozeChange = { snoozeActive = it },
                onRepeatClick = { backStack.add(AlarmDaysWeekScreen) },
                onRingtoneClick = { backStack.add(RouteRingtone) }
            )
        }
    }
}
