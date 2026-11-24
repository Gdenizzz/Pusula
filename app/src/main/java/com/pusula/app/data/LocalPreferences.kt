package com.pusula.app.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONObject

/** Local device preferences. Account data will live in Firebase separately. */
class LocalPreferences(context: Context, private val uid: String? = null) {
    private val preferences = context.applicationContext.getSharedPreferences("pusula_preferences", Context.MODE_PRIVATE)

    private val cartKey get() = "cart_${uid ?: "guest"}"
    private val favoritesKey get() = "favorite_camps_${uid ?: "guest"}"
    private val productFavoritesKey get() = "favorite_products_${uid ?: "guest"}"

    fun loadCart(): Map<String, Int> = runCatching {
        val saved = JSONObject(preferences.getString(cartKey, "{}") ?: "{}")
        val quantities = saved.keys().asSequence().associateWith { saved.optInt(it, 0) }
        quantities.filterValues { it > 0 }
    }.getOrDefault(emptyMap())

    fun saveCart(cart: Map<String, Int>) {
        preferences.edit().putString(cartKey, JSONObject(cart.filterValues { it > 0 }).toString()).apply()
    }

    fun loadFavorites(): Set<String> = (preferences.getStringSet(favoritesKey, emptySet()) ?: emptySet()).toSet()
    fun saveFavorites(favorites: Set<String>) { preferences.edit().putStringSet(favoritesKey, favorites.toSet()).apply() }
    fun loadProductFavorites(): Set<String> = (preferences.getStringSet(productFavoritesKey, emptySet()) ?: emptySet()).toSet()
    fun saveProductFavorites(ids: Set<String>) { preferences.edit { putStringSet(productFavoritesKey, ids.toSet()) } }
    fun loadReadOrderNotifications(): Set<String> = (preferences.getStringSet("admin_order_read_${uid ?: "guest"}", emptySet()) ?: emptySet()).toSet()
    fun saveReadOrderNotifications(ids: Set<String>) { preferences.edit().putStringSet("admin_order_read_${uid ?: "guest"}", ids.toSet()).apply() }
    /** Clears only this account on this device; the global theme and other users are preserved. */
    fun clearAccount() {
        if (uid == null) return
        preferences.edit().remove(cartKey).remove(favoritesKey).remove(productFavoritesKey).remove("admin_order_read_$uid").apply()
    }
    fun loadDarkTheme(): Boolean = preferences.getBoolean("dark_theme", false)
    fun saveDarkTheme(dark: Boolean) { preferences.edit().putBoolean("dark_theme", dark).apply() }
}
