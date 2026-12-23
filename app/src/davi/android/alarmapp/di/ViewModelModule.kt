package davi.android.alarmapp.di

import davi.android.alarmapp.presentation.viewmodel.AddAlarmViewModel
import davi.android.alarmapp.presentation.viewmodel.AlarmRingingViewModel
import davi.android.alarmapp.presentation.viewmodel.AlarmsViewModel
import davi.android.alarmapp.presentation.viewmodel.LanguageViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { AddAlarmViewModel(androidApplication(), get(), get(), get()) }
    viewModel { AlarmRingingViewModel(androidApplication(), get()) }
    viewModel { AlarmsViewModel(androidApplication(), get(), get(), get(), get()) }
    viewModel { LanguageViewModel(get(), get()) }
}