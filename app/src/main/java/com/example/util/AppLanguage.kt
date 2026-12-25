package com.example.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val label: String) {
    HINDI("hi", "हिंदी"),
    ENGLISH("en", "English")
}

object AppLanguageStore {
    private const val PREFS_NAME = "tarapur_language_prefs"
    private const val KEY_LANG = "app_language_code"

    private val _currentLanguage = MutableStateFlow(AppLanguage.HINDI)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun init(context: Context) {
        val code = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG, AppLanguage.HINDI.code)
        _currentLanguage.value = if (code == AppLanguage.ENGLISH.code) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINDI
        }
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        _currentLanguage.value = language
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, language.code)
            .apply()
    }

    fun toggle(context: Context) {
        val next = if (_currentLanguage.value == AppLanguage.HINDI) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINDI
        }
        setLanguage(context, next)
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.HINDI }

@Composable
fun tr(hi: String, en: String): String {
    return if (LocalAppLanguage.current == AppLanguage.ENGLISH) en else hi
}

@Composable
fun isEnglishMode(): Boolean = LocalAppLanguage.current == AppLanguage.ENGLISH
