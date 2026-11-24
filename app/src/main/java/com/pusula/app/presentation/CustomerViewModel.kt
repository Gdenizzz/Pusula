package com.pusula.app.presentation

import androidx.lifecycle.ViewModel
import com.pusula.app.data.Campsite
import com.pusula.app.data.Product
import com.pusula.app.data.UserPreferencesRepository
import com.pusula.app.data.sanitizeCart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CustomerUiState(
    val uid: String? = null,
    val cart: Map<String, Int> = emptyMap(),
    val favorites: Set<String> = emptySet(),
    val productFavorites: Set<String> = emptySet(),
    val dark: Boolean = false
)

/** Account-scoped state and user actions, independent of Android views and Firebase. */
class CustomerViewModel(private val repository: UserPreferencesRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(CustomerUiState(dark = repository.loadDarkTheme()))
    val state: StateFlow<CustomerUiState> = mutableState.asStateFlow()

    fun bindAccount(uid: String?) {
        if (state.value.uid == uid) return
        mutableState.value = state.value.copy(uid = uid,
            cart = if (uid == null) emptyMap() else repository.loadCart(uid).toMap(),
            favorites = if (uid == null) emptySet() else repository.loadFavorites(uid).toSet(),
            productFavorites = if (uid == null) emptySet() else repository.loadProductFavorites(uid).toSet())
    }

    fun changeQuantity(product: Product, requested: Int): Int {
        val current = state.value
        if (current.uid == null) return 0
        val quantity = if (product.isOnSale) requested.coerceIn(0, product.stock.coerceAtLeast(0)) else 0
        val cart = current.cart.toMutableMap().apply {
            if (quantity == 0) remove(product.id) else put(product.id, quantity)
        }.toMap()
        repository.saveCart(current.uid, cart)
        mutableState.value = current.copy(cart = cart)
        return quantity
    }

    fun reconcileCatalog(products: List<Product>, confirmed: Boolean, error: String?) {
        val current = state.value
        if (current.uid == null || !confirmed || error != null) return
        val cart = sanitizeCart(current.cart, products.filter { it.isOnSale })
        if (cart != current.cart) {
            repository.saveCart(current.uid, cart)
            mutableState.value = current.copy(cart = cart)
        }
    }

    // An asynchronous order callback may arrive after logout or an account switch.
    fun clearCartFor(owner: String) {
        repository.saveCart(owner, emptyMap())
        if (state.value.uid == owner) mutableState.value = state.value.copy(cart = emptyMap())
    }

    fun toggleFavorite(camp: Campsite) {
        val current = state.value
        if (current.uid == null) return
        val isFavorite = camp.id in current.favorites || camp.name in current.favorites
        val favorites = if (isFavorite) current.favorites - camp.id - camp.name else current.favorites + camp.id
        repository.saveFavorites(current.uid, favorites)
        mutableState.value = current.copy(favorites = favorites)
    }

    fun toggleProductFavorite(productId: String) {
        val current = state.value
        if (current.uid == null || productId.isBlank()) return
        val selected = if (productId in current.productFavorites) current.productFavorites - productId else current.productFavorites + productId
        repository.saveProductFavorites(current.uid, selected)
        mutableState.value = current.copy(productFavorites = selected)
    }

    fun setDarkTheme(dark: Boolean) {
        repository.saveDarkTheme(dark)
        mutableState.value = state.value.copy(dark = dark)
    }
}
