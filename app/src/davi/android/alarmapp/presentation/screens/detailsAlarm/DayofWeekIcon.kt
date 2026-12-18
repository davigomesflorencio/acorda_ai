package davi.android.alarmapp.presentation.screens.detailsAlarm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import davi.android.alarmapp.R
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.presentation.theme.PillShape

private val DAY_ICON_MAX_SIZE = 24.dp
private const val DAYS_PER_ROW = 4

// The alarms keep the English day codes; the initials come from the translated names
private val DAY_NAMES = mapOf(
    Constants.DAY_MON to R.string.mon, Constants.DAY_TUE to R.string.tue, Constants.DAY_WED to R.string.wed,
    Constants.DAY_THU to R.string.thu, Constants.DAY_FRI to R.string.fri, Constants.DAY_SAT to R.string.sat,
    Constants.DAY_SUN to R.string.sun
)

@Composable
fun DayOfWeekIcon(
    dayInitial: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f)
    val contentColor = if (isSelected) Color.White else Color.Black

    Box(
        modifier = modifier
            .widthIn(max = DAY_ICON_MAX_SIZE)
            .aspectRatio(1f)
            .background(
                color = backgroundColor,
                shape = PillShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayInitial,
            color = contentColor,
            fontSize = 8.sp, // Adjusted for smaller circle
            fontWeight = FontWeight.Bold, // Make it pop a bit
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun DaysOfWeek(
    days: List<String>,
    selectedDays: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        days.chunked(DAYS_PER_ROW).forEach { rowDays ->
            // Fills the missing cells so every row has the same cell width
            val sideWeight = (DAYS_PER_ROW - rowDays.size) / 2f
            // Fixed height: the buttons measure intrinsic height, which would shrink the last row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DAY_ICON_MAX_SIZE),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (sideWeight > 0f) Spacer(Modifier.weight(sideWeight))
                rowDays.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 1.2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DayOfWeekIcon(
                            dayInitial = (DAY_NAMES[day]?.let { stringResource(it) } ?: day).take(1),
                            isSelected = day in selectedDays
                        )
                    }
                }
                if (sideWeight > 0f) Spacer(Modifier.weight(sideWeight))
            }
        }
    }
}
