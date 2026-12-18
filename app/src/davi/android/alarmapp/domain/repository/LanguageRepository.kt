package davi.android.alarmapp.domain.repository

interface LanguageRepository {
    // Language tag chosen in the app, such as "pt-BR"; empty means the watch language
    fun getLanguage(): String
    fun setLanguage(tag: String)
}
