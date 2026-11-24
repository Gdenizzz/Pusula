package com.pusula.app.data

import android.content.Context

/** Persistence boundary: the presentation layer never receives Context or SharedPreferences. */
interface UserPreferencesRepository {
    fun loadCart(uid: String?): Map<String, Int>
    fun saveCart(uid: String?, cart: Map<String, Int>)
    fun loadFavorites(uid: String?): Set<String>
    fun saveFavorites(uid: String?, favorites: Set<String>)
    fun loadProductFavorites(uid: String?): Set<String>
    fun saveProductFavorites(uid: String?, favorites: Set<String>)
    fun loadDarkTheme(): Boolean
    fun saveDarkTheme(dark: Boolean)
}

class LocalUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val applicationContext = context.applicationContext
    private fun account(uid: String?) = LocalPreferences(applicationContext, uid)
    override fun loadCart(uid: String?) = account(uid).loadCart()
    override fun saveCart(uid: String?, cart: Map<String, Int>) = account(uid).saveCart(cart)
    override fun loadFavorites(uid: String?) = account(uid).loadFavorites()
    override fun saveFavorites(uid: String?, favorites: Set<String>) = account(uid).saveFavorites(favorites)
    override fun loadProductFavorites(uid: String?) = account(uid).loadProductFavorites()
    override fun saveProductFavorites(uid: String?, favorites: Set<String>) = account(uid).saveProductFavorites(favorites)
    override fun loadDarkTheme() = account(null).loadDarkTheme()
    override fun saveDarkTheme(dark: Boolean) = account(null).saveDarkTheme(dark)
}
