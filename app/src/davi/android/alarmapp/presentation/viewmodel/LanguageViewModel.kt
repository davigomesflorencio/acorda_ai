package davi.android.alarmapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import davi.android.alarmapp.domain.usecase.GetLanguageUseCase
import davi.android.alarmapp.domain.usecase.SetLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageViewModel(
    getLanguageUseCase: GetLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
) : ViewModel() {

    private val _language = MutableStateFlow(getLanguageUseCase())
    val language: StateFlow<String> = _language.asStateFlow()

    fun select(tag: String) {
        if (tag == _language.value) return
        setLanguageUseCase(tag)
        _language.value = tag
    }
}
