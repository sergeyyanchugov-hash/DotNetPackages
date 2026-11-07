package com.example.dotnetpackages.ui.localization

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN")
}

sealed class AppStrings {
    abstract val appTitle: String
    abstract val searchPlaceholder: String
    abstract val clearSearch: String
    abstract val nothingFoundTitle: String
    abstract val nothingFoundMessage: (String) -> String
    abstract val resetSearch: String
    abstract val packageDetailsTitle: String
    abstract val back: String
    abstract val home: String
    abstract val errorPrefix: String
    abstract val availableVersions: String
    abstract val dependencies: String
    abstract val returnToMain: String
    abstract val switchThemeLight: String
    abstract val switchThemeDark: String
    abstract val switchLanguage: String
    abstract val packageNotFound: String
    abstract val unknownError: String

    object Russian : AppStrings() {
        override val appTitle = ".NET Пакеты"
        override val searchPlaceholder = "Поиск пакетов..."
        override val clearSearch = "Очистить"
        override val nothingFoundTitle = "Ничего не найдено"
        override val nothingFoundMessage = { query: String -> "По запросу «$query» ничего не найдено" }
        override val resetSearch = "Сбросить поиск"
        override val packageDetailsTitle = "Детали пакета"
        override val back = "Назад"
        override val home = "На главную"
        override val errorPrefix = "Ошибка"
        override val availableVersions = "Доступные версии"
        override val dependencies = "Зависимости"
        override val returnToMain = "Вернуться на главный экран"
        override val switchThemeLight = "Переключить на светлую тему"
        override val switchThemeDark = "Переключить на тёмную тему"
        override val switchLanguage = "Сменить язык"
        override val packageNotFound = "Пакет не найден"
        override val unknownError = "Неизвестная ошибка"
    }

    object English : AppStrings() {
        override val appTitle = ".NET Packages"
        override val searchPlaceholder = "Search packages..."
        override val clearSearch = "Clear"
        override val nothingFoundTitle = "Nothing found"
        override val nothingFoundMessage = { query: String -> "No packages found for \"$query\"" }
        override val resetSearch = "Reset search"
        override val packageDetailsTitle = "Package Details"
        override val back = "Back"
        override val home = "Home"
        override val errorPrefix = "Error"
        override val availableVersions = "Available versions"
        override val dependencies = "Dependencies"
        override val returnToMain = "Return to main screen"
        override val switchThemeLight = "Switch to light theme"
        override val switchThemeDark = "Switch to dark theme"
        override val switchLanguage = "Switch language"
        override val packageNotFound = "Package not found"
        override val unknownError = "Unknown error"
    }

    companion object {
        fun get(language: AppLanguage): AppStrings = when (language) {
            AppLanguage.RU -> Russian
            AppLanguage.EN -> English
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { AppStrings.Russian }
