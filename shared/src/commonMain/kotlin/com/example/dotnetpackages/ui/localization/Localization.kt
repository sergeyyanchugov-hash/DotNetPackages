package com.example.dotnetpackages.ui.localization

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN")
}

data class AppStrings(
    val appTitle: String,
    val searchPlaceholder: String,
    val clearSearch: String,
    val nothingFoundTitle: String,
    val nothingFoundMessage: (String) -> String,
    val resetSearch: String,
    val packageDetailsTitle: String,
    val back: String,
    val home: String,
    val errorPrefix: String,
    val availableVersions: String,
    val dependencies: String,
    val returnToMain: String,
    val switchThemeLight: String,
    val switchThemeDark: String,
    val switchLanguage: String,
    val packageNotFound: String,
    val unknownError: String
) {
    companion object {
        val Russian = AppStrings(
            appTitle = ".NET Пакеты",
            searchPlaceholder = "Поиск пакетов...",
            clearSearch = "Очистить",
            nothingFoundTitle = "Ничего не найдено",
            nothingFoundMessage = { query -> "По запросу «$query» ничего не найдено" },
            resetSearch = "Сбросить поиск",
            packageDetailsTitle = "Детали пакета",
            back = "Назад",
            home = "На главную",
            errorPrefix = "Ошибка",
            availableVersions = "Доступные версии",
            dependencies = "Зависимости",
            returnToMain = "Вернуться на главный экран",
            switchThemeLight = "Переключить на светлую тему",
            switchThemeDark = "Переключить на тёмную тему",
            switchLanguage = "Сменить язык",
            packageNotFound = "Пакет не найден",
            unknownError = "Неизвестная ошибка"
        )

        val English = AppStrings(
            appTitle = ".NET Packages",
            searchPlaceholder = "Search packages...",
            clearSearch = "Clear",
            nothingFoundTitle = "Nothing found",
            nothingFoundMessage = { query -> "No packages found for \"$query\"" },
            resetSearch = "Reset search",
            packageDetailsTitle = "Package Details",
            back = "Back",
            home = "Home",
            errorPrefix = "Error",
            availableVersions = "Available versions",
            dependencies = "Dependencies",
            returnToMain = "Return to main screen",
            switchThemeLight = "Switch to light theme",
            switchThemeDark = "Switch to dark theme",
            switchLanguage = "Switch language",
            packageNotFound = "Package not found",
            unknownError = "Unknown error"
        )

        fun get(language: AppLanguage): AppStrings = when (language) {
            AppLanguage.RU -> Russian
            AppLanguage.EN -> English
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.Russian }
