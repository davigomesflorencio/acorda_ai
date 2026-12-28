package davi.android.alarmapp.presentation.screens.alarms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.RevealValue
import androidx.wear.compose.material3.SplitSwitchButton
import androidx.wear.compose.material3.SplitSwitchButtonColors
import androidx.wear.compose.material3.SwipeToReveal
import androidx.wear.compose.material3.SwipeToRevealDefaults
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.material3.rememberRevealState
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Trash
import davi.android.alarmapp.R
import davi.android.alarmapp.domain.model.Alarm
import davi.android.alarmapp.presentation.navigation.RouteEditAlarm
import davi.android.alarmapp.presentation.screens.detailsAlarm.DaysOfWeek
import davi.android.alarmapp.presentation.viewmodel.AlarmsViewModel

@Composable
fun TransformingLazyColumnItemScope.AlarmItem(
    alarmsViewModel: AlarmsViewModel,
    backStack: MutableList<Any>,
    alarm: Alarm,
    customSplitSwitchColors: SplitSwitchButtonColors,
    transformationSpec: TransformationSpec,
    isScrollInProgress: Boolean
) {
    val state = remember { mutableStateOf(false) }
    val revealState = rememberRevealState()

    LaunchedEffect(alarm.disabled) {
        state.value = alarm.disabled
    }

    LaunchedEffect(isScrollInProgress) {
        if (isScrollInProgress && revealState.currentValue != RevealValue.Covered) {
            revealState.animateTo(targetValue = RevealValue.Covered)
        }
    }

    SwipeToReveal(
        revealState = revealState,
        primaryAction = {
            PrimaryActionButton(
                onClick = { alarmsViewModel.deleteAlarm(alarm) },
                icon = {
                    Icon(
                        PhosphorIcons.Regular.Trash,
                        contentDescription = stringResource(R.string.exclude)
                    )
                },
                text = {
                    Text(
                        stringResource(R.string.exclude),
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                modifier = Modifier.height(SwipeToRevealDefaults.LargeActionButtonHeight)
            )
        },
        onSwipePrimaryAction = {},
        undoPrimaryAction = {
            UndoActionButton(
                onClick = {},
                text = {
                    Text(
                        stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding)
            .graphicsLayer {
                with(transformationSpec) {
                    applyContainerTransformation(scrollProgress)
                }
            }
    ) {
        SplitSwitchButton(
            label = {
                Column {
                    Text(
                        stringResource(R.string.alarm_time),
                        fontSize = 12.sp,
                        color = Color.Black,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        alarm.formattedTime(),
                        fontSize = 16.sp,
                        color = Color.Black,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            },
            secondaryLabel = {
                if (alarm.repeatDays.isNotBlank()) {
                    DaysOfWeek(
                        days = alarmsViewModel.listDays,
                        selectedDays = alarm.repeatDays.split(",")
                    )
                }
            },
            checked = state.value,
            onCheckedChange = {
                if (it) {
                    alarmsViewModel.activateAlarm(alarm)
                } else {
                    alarmsViewModel.disable(alarm)
                }
            },
            colors = customSplitSwitchColors,
            toggleContentDescription = stringResource(R.string.description_switch_button_activate_alarm),
            onContainerClick = {
                backStack.add(RouteEditAlarm(alarm))
            },
            enabled = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
