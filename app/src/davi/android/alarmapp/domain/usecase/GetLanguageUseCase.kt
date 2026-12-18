package davi.android.alarmapp.domain.usecase

import davi.android.alarmapp.domain.repository.LanguageRepository

class GetLanguageUseCase(private val repository: LanguageRepository) {
    operator fun invoke(): String = repository.getLanguage()
}
