package com.pusula.app.presentation

import com.pusula.app.data.*
import org.junit.Assert.*
import org.junit.Test

class CustomerViewModelTest {
    private class MemoryPreferences : UserPreferencesRepository {
        val carts = mutableMapOf<String?, Map<String, Int>>()
        val favorites = mutableMapOf<String?, Set<String>>()
        val productFavorites = mutableMapOf<String?, Set<String>>()
        var dark = false
        override fun loadCart(uid: String?) = carts[uid].orEmpty()
        override fun saveCart(uid: String?, cart: Map<String, Int>) { carts[uid] = cart.toMap() }
        override fun loadFavorites(uid: String?) = favorites[uid].orEmpty()
        override fun saveFavorites(uid: String?, favorites: Set<String>) { this.favorites[uid] = favorites.toSet() }
        override fun loadProductFavorites(uid: String?) = productFavorites[uid].orEmpty()
        override fun saveProductFavorites(uid: String?, favorites: Set<String>) { productFavorites[uid] = favorites.toSet() }
        override fun loadDarkTheme() = dark
        override fun saveDarkTheme(dark: Boolean) { this.dark = dark }
    }
    private val product = DemoCatalog.products.first().copy(stock = 3)
    private val camp = Campsite("Göl Kampı", "Bolu", "", "", "", "", "Göl", "", id = "osm/12")

    @Test fun accountSwitchAndLogoutKeepLocalDataSeparate() {
        val repository = MemoryPreferences()
        val vm = CustomerViewModel(repository)
        vm.bindAccount("alice"); vm.changeQuantity(product, 2); vm.toggleFavorite(camp)
        vm.bindAccount("bob")
        assertTrue(vm.state.value.cart.isEmpty()); assertTrue(vm.state.value.favorites.isEmpty())
        vm.changeQuantity(product, 1)
        vm.bindAccount(null)
        assertTrue(vm.state.value.cart.isEmpty()); assertTrue(vm.state.value.favorites.isEmpty())
        vm.bindAccount("alice")
        assertEquals(mapOf(product.id to 2), vm.state.value.cart)
        assertEquals(setOf(camp.id), vm.state.value.favorites)
        assertEquals(mapOf(product.id to 1), repository.carts["bob"])
    }

    @Test fun guestsCannotChangeCartOrFavorites() {
        val repository = MemoryPreferences(); val vm = CustomerViewModel(repository)
        vm.changeQuantity(product, 2); vm.toggleFavorite(camp)
        assertTrue(vm.state.value.cart.isEmpty()); assertTrue(vm.state.value.favorites.isEmpty())
        assertTrue(repository.carts.isEmpty()); assertTrue(repository.favorites.isEmpty())
    }

    @Test fun quantitiesAreClampedAndHiddenProductsCannotBeAdded() {
        val vm = CustomerViewModel(MemoryPreferences()); vm.bindAccount("alice")
        assertEquals(3, vm.changeQuantity(product, 99))
        assertEquals(0, vm.changeQuantity(product, -1)); assertTrue(vm.state.value.cart.isEmpty())
        assertEquals(0, vm.changeQuantity(product.copy(isOnSale = false), 1))
        assertEquals(0, vm.changeQuantity(product.copy(stock = 0), 1))
    }

    @Test fun onlyConfirmedSuccessfulCatalogCanRemoveOrClampSavedItems() {
        val repository = MemoryPreferences()
        repository.carts["alice"] = mapOf(product.id to 9, "removed" to 2)
        val vm = CustomerViewModel(repository); vm.bindAccount("alice")
        vm.reconcileCatalog(emptyList(), false, null)
        vm.reconcileCatalog(emptyList(), true, "network failure")
        assertEquals(2, vm.state.value.cart.size)
        vm.reconcileCatalog(listOf(product), true, null)
        assertEquals(mapOf(product.id to 3), vm.state.value.cart)
        assertEquals(vm.state.value.cart, repository.carts["alice"])
    }

    @Test fun oldOrderCallbackNeverClearsNewAccountsCart() {
        val repository = MemoryPreferences(); val vm = CustomerViewModel(repository)
        vm.bindAccount("alice"); vm.changeQuantity(product, 2)
        vm.bindAccount("bob"); vm.changeQuantity(product, 1)
        vm.clearCartFor("alice")
        assertTrue(repository.carts["alice"].orEmpty().isEmpty())
        assertEquals(mapOf(product.id to 1), vm.state.value.cart)
        assertEquals(vm.state.value.cart, repository.carts["bob"])
    }

    @Test fun legacyFavoriteNamesCanBeRemovedWithoutDuplicateIds() {
        val repository = MemoryPreferences(); repository.favorites["alice"] = setOf(camp.id, camp.name)
        val vm = CustomerViewModel(repository); vm.bindAccount("alice")
        vm.toggleFavorite(camp); assertTrue(vm.state.value.favorites.isEmpty())
        vm.toggleFavorite(camp); assertEquals(setOf(camp.id), vm.state.value.favorites)
    }

    @Test fun persistedThemeIsSharedAndSurvivesViewModelRecreation() {
        val repository = MemoryPreferences(); val vm = CustomerViewModel(repository)
        vm.setDarkTheme(true); vm.bindAccount("alice"); vm.bindAccount("bob")
        assertTrue(vm.state.value.dark)
        assertTrue(CustomerViewModel(repository).state.value.dark)
    }

    @Test fun rebindingSameAccountDoesNotDiscardCurrentState() {
        val repository = MemoryPreferences(); val vm = CustomerViewModel(repository)
        vm.bindAccount("alice"); vm.changeQuantity(product, 2)
        repository.carts["alice"] = emptyMap()
        vm.bindAccount("alice")
        assertEquals(mapOf(product.id to 2), vm.state.value.cart)
    }

    @Test fun productFavoritesAreIndependentFromCampFavoritesAndCart() {
        val storage = MemoryPreferences(); val vm = CustomerViewModel(storage); vm.bindAccount("alice")
        vm.toggleFavorite(camp); vm.changeQuantity(product, 1); vm.toggleProductFavorite(product.id)
        assertEquals(setOf(product.id), vm.state.value.productFavorites)
        assertEquals(setOf(camp.id), vm.state.value.favorites)
        assertEquals(mapOf(product.id to 1), vm.state.value.cart)
        vm.toggleProductFavorite(product.id)
        assertTrue(vm.state.value.productFavorites.isEmpty()); assertEquals(setOf(camp.id), vm.state.value.favorites)
    }

    @Test fun productFavoritesAreRestoredAndIsolatedAcrossAccountsAndLogout() {
        val storage = MemoryPreferences(); val vm = CustomerViewModel(storage); vm.bindAccount("alice")
        vm.toggleProductFavorite(product.id); vm.bindAccount("bob")
        assertTrue(vm.state.value.productFavorites.isEmpty())
        vm.toggleProductFavorite("another-product"); vm.bindAccount(null)
        assertTrue(vm.state.value.productFavorites.isEmpty())
        vm.bindAccount("alice"); assertEquals(setOf(product.id), vm.state.value.productFavorites)
        val reopened = CustomerViewModel(storage); reopened.bindAccount("bob")
        assertEquals(setOf("another-product"), reopened.state.value.productFavorites)
    }

    @Test fun guestsAndBlankIdsCannotSaveProductFavorites() {
        val storage = MemoryPreferences(); val vm = CustomerViewModel(storage)
        vm.toggleProductFavorite(product.id); assertTrue(storage.productFavorites.isEmpty())
        vm.bindAccount("alice"); vm.toggleProductFavorite(" ")
        assertTrue(vm.state.value.productFavorites.isEmpty()); assertTrue(storage.productFavorites.isEmpty())
    }

    @Test fun catalogFailuresAndRemovedProductsDoNotEraseSavedFavorites() {
        val vm = CustomerViewModel(MemoryPreferences()); vm.bindAccount("alice"); vm.toggleProductFavorite(product.id)
        vm.reconcileCatalog(emptyList(), false, "offline")
        vm.reconcileCatalog(emptyList(), true, null)
        assertEquals(setOf(product.id), vm.state.value.productFavorites)
    }
}
