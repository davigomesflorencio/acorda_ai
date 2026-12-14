package davi.android.alarmapp.presentation.screens.alarmDayWeeks

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.selection.selectableGroup
import androidx.wear.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TextToggleButton
import androidx.wear.compose.material3.TextToggleButtonDefaults
import davi.android.alarmapp.R
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.presentation.navigation.RouteSplash
import davi.android.alarmapp.presentation.theme.AlarmAppTheme
import davi.android.alarmapp.presentation.theme.CookieShape
import davi.android.alarmapp.presentation.viewmodel.AddAlarmViewModel

@Composable
fun AlarmDaysWeekScreen(
    addAlarmViewModel: AddAlarmViewModel = viewModel(),
    backStack: SnapshotStateList<Any>
) {
    val state = rememberScalingLazyListState()
    val horizontalPadding = LocalConfiguration.current.screenWidthDp.dp * 0.052f
    val verticalPadding = LocalConfiguration.current.screenHeightDp.dp * 0.16f

    val toggleBtColor = TextToggleButtonDefaults.colors(
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    val toggleBtShapes = TextToggleButtonDefaults.shapes(CookieShape)

    var dayDomingo by addAlarmViewModel.dayDomingo
    var daySegunda by addAlarmViewModel.daySegunda
    var dayTerca by addAlarmViewModel.dayTerca
    var dayQuarta by addAlarmViewModel.dayQuarta
    var dayQuinta by addAlarmViewModel.dayQuinta
    var daySexta by addAlarmViewModel.daySexta
    var daySabado by addAlarmViewModel.daySabado

    val sunString = stringResource(R.string.sun)
    val monString = stringResource(R.string.mon)
    val tueString = stringResource(R.string.tue)
    val wedString = stringResource(R.string.wed)
    val thuString = stringResource(R.string.thu)
    val friString = stringResource(R.string.fri)
    val satString = stringResource(R.string.sat)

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
                    backStack.removeLastOrNull()
                },
                buttonSize = EdgeButtonSize.ExtraSmall,
                colors = ButtonDefaults.filledVariantButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
            ) {
                Text(stringResource(R.string.save))
            }
        })
    { contentPadding ->
        ScalingLazyColumn(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
            autoCentering = null,
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextToggleButton(
                        checked = dayDomingo,
                        onCheckedChange = {
                            dayDomingo = !dayDomingo
                            if (dayDomingo) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_SUN)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_SUN)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            sunString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextToggleButton(
                        checked = daySegunda,
                        onCheckedChange = {
                            daySegunda = !daySegunda
                            if (daySegunda) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_MON)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_MON)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            monString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextToggleButton(
                        checked = dayTerca,
                        onCheckedChange = {
                            dayTerca = !dayTerca
                            if (dayTerca) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_TUE)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_TUE)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            tueString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextToggleButton(
                        checked = dayQuarta,
                        onCheckedChange = {
                            dayQuarta = !dayQuarta
                            if (dayQuarta) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_WED)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_WED)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            wedString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextToggleButton(
                        checked = dayQuinta,
                        onCheckedChange = {
                            dayQuinta = !dayQuinta
                            if (dayQuinta) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_THU)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_THU)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            thuString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextToggleButton(
                        checked = daySexta,
                        onCheckedChange = {
                            daySexta = !daySexta
                            if (daySexta) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_FRI)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_FRI)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            friString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextToggleButton(
                        checked = daySabado,
                        onCheckedChange = {
                            daySabado = !daySabado
                            if (daySabado) {
                                addAlarmViewModel.addToSelectedDays(Constants.DAY_SAT)
                            } else {
                                addAlarmViewModel.removeFromSelectedDays(Constants.DAY_SAT)
                            }
                        },
                        shapes = toggleBtShapes,
                        colors = toggleBtColor
                    ) {
                        Text(
                            satString,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewAlarmDaysWeekScreen() {
    val backStack = remember { mutableStateListOf<Any>(RouteSplash) }
    AlarmAppTheme {
        AlarmDaysWeekScreen(backStack = backStack)
    }
}