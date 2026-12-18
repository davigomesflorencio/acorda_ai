package davi.android.alarmapp

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.wear.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Text
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import davi.android.alarmapp.presentation.navigation.AlarmAppNavigation
import davi.android.alarmapp.presentation.theme.AlarmAppTheme
import davi.android.alarmapp.presentation.viewmodel.AddAlarmViewModel
import davi.android.alarmapp.presentation.viewmodel.AlarmsViewModel
import davi.android.alarmapp.presentation.viewmodel.LanguageViewModel
import davi.android.alarmapp.service.AlarmService
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {

    private val addAlarmViewModel: AddAlarmViewModel by inject()
    private val alarmsViewModel: AlarmsViewModel by inject()
    private val languageViewModel: LanguageViewModel by inject()

    private var showPermissionRationaleDialog by mutableStateOf(false)

    private val requestExactAlarmPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!alarmManager.canScheduleExactAlarms()) {
            showExactAlarmPermissionRationale()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        installSplashScreen()
        super.onCreate(savedInstanceState)

        checkAndRequestExactAlarmPermission()

        setContent {
            AlarmAppTheme {
                // timeText is empty to keep the screens as they were before AppScaffold was added.
                AppScaffold(timeText = {}) {
                    AlarmAppNavigation(addAlarmViewModel, alarmsViewModel, languageViewModel)

                    AlertDialog(
                        visible = showPermissionRationaleDialog,
                        onDismissRequest = { showPermissionRationaleDialog = false },
                        title = { Text(stringResource(R.string.permission_alarm_exact_necessary)) },
                        text = { Text(stringResource(R.string.text_dialog_permission_alarm_exact)) },
                        confirmButton = {
                            AlertDialogDefaults.ConfirmButton(
                                onClick = {
                                    showPermissionRationaleDialog = false
                                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = ("package:$packageName").toUri()
                                    }
                                    requestExactAlarmPermissionLauncher.launch(intent)
                                }
                            )
                        },
                        dismissButton = {
                            AlertDialogDefaults.DismissButton(
                                onClick = { showPermissionRationaleDialog = false }
                            )
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        stopService(Intent(this, AlarmService::class.java))
    }

    private fun checkAndRequestExactAlarmPermission() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!alarmManager.canScheduleExactAlarms()) {
            showExactAlarmPermissionRationale()
        }
    }

    private fun showExactAlarmPermissionRationale() {
        showPermissionRationaleDialog = true
    }
}
