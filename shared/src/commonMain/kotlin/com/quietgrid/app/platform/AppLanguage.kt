package com.quietgrid.app.platform

interface AppLanguage {
    val pickedInSystemSettings: Boolean get() = false
    fun currentTag(): String
    fun setLanguage(tag: String)
    fun systemLanguageTag(): String
    fun openSystemSettings() {}
}
