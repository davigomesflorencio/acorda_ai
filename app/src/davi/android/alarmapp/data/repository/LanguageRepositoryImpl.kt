package davi.android.alarmapp.data.repository

import android.app.LocaleManager
import android.os.LocaleList
import davi.android.alarmapp.domain.repository.LanguageRepository

class LanguageRepositoryImpl(private val localeManager: LocaleManager) : LanguageRepository {
    override fun getLanguage(): String = localeManager.applicationLocales.toLanguageTags()

    // Android saves the choice and recreates the open screens in the new language
    override fun setLanguage(tag: String) {
        localeManager.applicationLocales = LocaleList.forLanguageTags(tag)
    }
}
