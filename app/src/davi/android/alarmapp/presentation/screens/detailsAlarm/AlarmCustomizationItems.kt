package davi.android.alarmapp.presentation.screens.detailsAlarm

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SplitSwitchButton
import androidx.wear.compose.material3.SplitSwitchButtonColors
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButtonDefaults
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import davi.android.alarmapp.R

@Composable
fun alarmSplitSwitchColors(): SplitSwitchButtonColors = SwitchButtonDefaults.splitSwitchButtonColors(
    checkedContainerColor = MaterialTheme.colorScheme.secondary,
    uncheckedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
    checkedContentColor = Color.Black,
    uncheckedContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
    checkedSplitContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
    uncheckedSplitContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.2f),
    checkedThumbIconColor = Color.White,
    checkedThumbColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
    checkedSecondaryContentColor = Color.Black,
    uncheckedSecondaryContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
    checkedTrackColor = MaterialTheme.colorScheme.onSecondaryContainer,
    checkedTrackBorderColor = MaterialTheme.colorScheme.onSecondaryContainer,
)

/**
 * Emits the shared alarm customization rows (repeat days, sound, ringtone, vibration, snooze)
 * into a [TransformingLazyColumnScope] so add and edit flows render and transform uniformly.
 */
fun TransformingLazyColumnScope.alarmCustomizationItems(
    transformationSpec: TransformationSpec,
    splitSwitchColors: SplitSwitchButtonColors,
    listDays: List<String>,
    selectedDays: List<String>,
    soundActive: Boolean,
    onSoundChange: (Boolean) -> Unit,
    ringtoneTitle: String?,
    alarmVibrate: Boolean,
    onVibrateChange: (Boolean) -> Unit,
    snoozeActive: Boolean,
    onSnoozeChange: (Boolean) -> Unit,
    onRepeatClick: () -> Unit,
    onRingtoneClick: () -> Unit,
) {
    item {
        Button(
            onClick = onRepeatClick,
            label = {
                Text(
                    stringResource(R.string.repeat),
                    fontSize = 14.sp,
                    color = Color.Black,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            secondaryLabel = {
                if (selectedDays.isEmpty()) {
                    Text(
                        text = stringResource(R.string.off),
                        color = Color.Black,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    DaysOfWeek(
                        days = listDays,
                        selectedDays = selectedDays
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
            transformation = SurfaceTransformation(transformationSpec)
        )
    }
    item {
        SplitSwitchButton(
            label = {
                Text(
                    stringResource(R.string.sound),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            checked = soundActive,
            onCheckedChange = onSoundChange,
            toggleContentDescription = stringResource(R.string.description_switch_button_activate_alarm),
            onContainerClick = {},
            enabled = true,
            colors = splitSwitchColors,
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
            transformation = SurfaceTransformation(transformationSpec)
        )
    }
    item {
        Button(
            onClick = onRingtoneClick,
            label = {
                Text(
                    stringResource(R.string.select_alarm_sound),
                    color = Color.Black,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            secondaryLabel = {
                Text(
                    ringtoneTitle ?: stringResource(R.string.silent_or_none),
                    color = Color.Black,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
            transformation = SurfaceTransformation(transformationSpec)
        )
    }
    item {
        SplitSwitchButton(
            label = {
                Text(
                    stringResource(R.string.vibration),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            checked = alarmVibrate,
            onCheckedChange = onVibrateChange,
            toggleContentDescription = stringResource(R.string.description_switch_button_activate_alarm),
            onContainerClick = {},
            enabled = true,
            colors = splitSwitchColors,
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
            transformation = SurfaceTransformation(transformationSpec)
        )
    }
    item {
        SplitSwitchButton(
            label = {
                Text(
                    stringResource(R.string.snooze),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            secondaryLabel = {
                Text(
                    stringResource(R.string.minutes_3_times),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            checked = snoozeActive,
            onCheckedChange = onSnoozeChange,
            toggleContentDescription = stringResource(R.string.description_switch_button_activate_alarm),
            onContainerClick = {},
            enabled = true,
            colors = splitSwitchColors,
            modifier = Modifier
                .fillMaxWidth()
                .transformedHeight(this, transformationSpec)
                .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
            transformation = SurfaceTransformation(transformationSpec)
        )
    }
}
