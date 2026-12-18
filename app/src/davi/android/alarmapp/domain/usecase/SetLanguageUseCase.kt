package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.LanguageRepository

class SetLanguageUseCase(private val repository: LanguageRepository) {
    operator fun invoke(tag: String) = repository.setLanguage(tag)
}
