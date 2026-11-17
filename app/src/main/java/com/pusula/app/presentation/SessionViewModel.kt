package com.pusula.app.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pusula.app.auth.AuthController
import com.pusula.app.data.Orders
import com.pusula.app.data.ProductCatalog
import kotlinx.coroutines.launch

/** Owns the existing data controllers for the lifetime of the Activity's ViewModelStore. */
class SessionViewModel : ViewModel() {
    val auth = AuthController()
    val catalog = ProductCatalog()
    val orders = Orders()
    private var catalogOwner by mutableStateOf<String?>(null)

    fun catalogBelongsTo(uid: String?) = uid != null && catalogOwner == uid

    init {
        auth.start()
        viewModelScope.launch {
            snapshotFlow { auth.account?.uid?.takeIf { auth.canUseApp } }.collect { uid ->
                catalogOwner = null
                orders.stop()
                catalog.stop()
                if (uid != null) {
                    catalogOwner = uid
                    catalog.start(uid)
                }
            }
        }
        viewModelScope.launch {
            snapshotFlow {
                val uid = auth.account?.uid
                if (uid != null && uid == catalogOwner && auth.canUseApp && catalog.roleConfirmed)
                    uid to catalog.isAdmin else null
            }.collect { access ->
                orders.stop()
                access?.let { (uid, isAdmin) -> orders.start(uid, isAdmin) }
            }
        }
    }

    override fun onCleared() {
        orders.stop()
        catalog.stop()
        auth.stop()
        super.onCleared()
    }
}
