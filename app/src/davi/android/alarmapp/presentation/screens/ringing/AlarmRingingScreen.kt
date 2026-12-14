package davi.android.alarmapp.presentation.screens.ringing

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonColors
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import davi.android.alarmapp.R
import davi.android.alarmapp.presentation.theme.AlarmAppTheme
import davi.android.alarmapp.presentation.theme.CookieShape

@Composable
fun AlarmRingingScreen(
    label: String,
    time: String,
    canSnooze: Boolean,
    onSnooze: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 36.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = time,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.displayLarge,
            maxLines = 1
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (canSnooze) {
                AlarmButton(
                    icon = R.drawable.ic_baseline_snooze_24,
                    text = stringResource(R.string.snooze),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(),
                    onClick = onSnooze
                )
            }
            AlarmButton(
                icon = R.drawable.ic_baseline_stop_24,
                text = stringResource(R.string.stop),
                colors = IconButtonDefaults.filledIconButtonColors(),
                onClick = onStop
            )
        }
    }
}

@Composable
private fun AlarmButton(@DrawableRes icon: Int, text: String, colors: IconButtonColors, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(68.dp),
        shapes = IconButtonDefaults.shapes(CookieShape),
        colors = colors
    ) {
        Icon(painterResource(icon), contentDescription = text, modifier = Modifier.size(32.dp))
    }
}

@Preview(device = "id:wearos_small_round", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewAlarmRingingScreen() {
    AlarmAppTheme {
        AlarmRingingScreen(label = "Work", time = "08:05", canSnooze = true, onSnooze = {}, onStop = {})
    }
}
