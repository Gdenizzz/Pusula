package com.pusula.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges

/** Reads the shared product catalog; admin writes are additionally enforced by server rules. */
class ProductCatalog {
    private val db = FirebaseFirestore.getInstance()
    private var productListener: ListenerRegistration? = null
    private var adminListener: ListenerRegistration? = null
    private var allProductListener: ListenerRegistration? = null
    var allProducts by mutableStateOf<List<Product>>(emptyList())
        private set
    var adminLoading by mutableStateOf(false)
        private set
    var adminError by mutableStateOf<String?>(null)
        private set
    var writing by mutableStateOf(false)
        private set
    var writeMessage by mutableStateOf<String?>(null)
        private set
    private var generation = 0
    var products by mutableStateOf<List<Product>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var confirmed by mutableStateOf(false)
        private set
    var roleConfirmed by mutableStateOf(false); private set
    var roleError by mutableStateOf<String?>(null); private set
    var isAdmin by mutableStateOf(false)
        private set
    var seeding by mutableStateOf(false)
        private set
    var seedMessage by mutableStateOf<String?>(null)
        private set

    fun start(uid: String) {
        stop()
        loading = true; products = emptyList(); error = null; confirmed = false
        val token = generation
        adminListener = db.collection("admins").document(uid).addSnapshotListener(MetadataChanges.INCLUDE) { document, roleFailure ->
            if (token != generation) return@addSnapshotListener
            if (roleFailure != null) { roleError = "Hesap yetkisi doğrulanamadı. Bağlantını kontrol edip yeniden dene."; roleConfirmed = false; return@addSnapshotListener }
            if (document == null || document.metadata.isFromCache) return@addSnapshotListener
            isAdmin = document.getBoolean("enabled") == true
            roleConfirmed = true; roleError = null
            if (isAdmin && allProductListener == null) listenToAllProducts(token)
            if (!isAdmin) { allProductListener?.remove(); allProductListener = null; allProducts = emptyList() }
        }
        productListener = db.collection("products").whereEqualTo("isOnSale", true)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, exception ->
                if (token != generation) return@addSnapshotListener
                if (exception != null) {
                    loading = false
                    error = if (exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
                        "Ürünlere erişilemiyor. Firestore veritabanı ve erişim kuralları henüz hazır olmayabilir."
                    else "Ürünler alınamadı. Bağlantını kontrol edip yeniden dene."
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val parsed = snapshot.documents.mapNotNull { productFromMap(it.id, it.data.orEmpty()) }
                products = parsed.sortedBy { it.name }
                confirmed = !snapshot.metadata.isFromCache
                loading = snapshot.metadata.isFromCache && parsed.isEmpty()
                error = if (parsed.size != snapshot.size()) "Bazı ürün kayıtları geçersiz olduğu için gösterilemiyor." else null
            }
    }
    fun stop() {
        generation++
        products = emptyList(); confirmed = false; loading = false; error = null
        productListener?.remove(); adminListener?.remove(); allProductListener?.remove()
        productListener = null; adminListener = null; allProductListener = null
        allProducts = emptyList(); adminError = null; adminLoading = false; writing = false; writeMessage = null
        isAdmin = false; roleConfirmed = false; roleError = null; seeding = false; seedMessage = null
    }
    private fun listenToAllProducts(token: Int) {
        adminLoading = true; adminError = null
        allProductListener = db.collection("products").addSnapshotListener { snapshot, exception ->
            if (token != generation || !isAdmin) return@addSnapshotListener
            adminLoading = false
            if (exception != null) { adminError = "Admin ürünleri yüklenemedi. Bağlantı ve yetkini kontrol et."; return@addSnapshotListener }
            if (snapshot == null) return@addSnapshotListener
            allProducts = snapshot.documents.mapNotNull { productFromMap(it.id, it.data.orEmpty(), includeHidden = true) }.sortedBy { it.name }
            adminError = if (allProducts.size != snapshot.size()) "Bazı ürünlerin alanları geçersiz olduğu için listelenemiyor." else null
        }
    }
    fun clearWriteMessage() { writeMessage = null }
    private fun beginWrite(): Boolean {
        if (!isAdmin || writing || seeding) return false
        writing = true; writeMessage = null
        return true
    }
    fun saveProduct(existing: Product?, name: String, category: String, description: String, price: String, stock: String, onSale: Boolean, imageUrl: String, onSuccess: () -> Unit) {
        if (!beginWrite()) return
        val priceKurus = parsePriceKurus(price)
        val quantity = parseStock(stock)
        val validation = when {
            name.trim().isEmpty() || name.trim().length > 100 -> "Ürün adı 1–100 karakter olmalı."
            category !in listOf("Barınma", "Mutfak", "Ekipman") -> "Bir ürün kategorisi seç."
            description.trim().isEmpty() || description.trim().length > 2000 -> "Açıklama 1–2000 karakter olmalı."
            priceKurus == null -> "Geçerli bir fiyat gir. Örnek: 349,90"
            imageUrl.isNotBlank() && photoUrl(imageUrl) == null -> "Doğrudan fotoğrafa ait geçerli bir HTTPS bağlantısı gir."
            quantity == null -> "Stok, 0 ile 1.000.000 arasında tam sayı olmalı."
            else -> null
        }
        if (validation != null) { writing = false; writeMessage = validation; return }
        val fields = mapOf<String, Any>("name" to name.trim(), "category" to category,
            "description" to description.trim(), "priceKurus" to priceKurus!!,
            "stock" to quantity!!, "isOnSale" to onSale, "symbol" to (existing?.symbol ?: "⛺"), "imageUrls" to (photoUrl(imageUrl)?.let { listOf(it) } ?: emptyList<String>()))
        val reference = if (existing == null) db.collection("products").document() else db.collection("products").document(existing.id)
        val task = if (existing == null) reference.set(fields) else reference.update(fields)
        val token = generation
        task.addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            writing = false
            writeMessage = if (result.isSuccessful) "Ürün kaydedildi." else "Ürün kaydedilemedi. İnternet bağlantını ve admin yetkini kontrol et."
            if (result.isSuccessful) onSuccess()
        }
    }
    fun setOnSale(product: Product) {
        if (!beginWrite()) return
        val token = generation
        db.collection("products").document(product.id).update("isOnSale", !product.isOnSale).addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            writing = false
            writeMessage = if (result.isSuccessful) "Satış durumu güncellendi." else "Satış durumu güncellenemedi. Bağlantı ve yetkini kontrol et."
        }
    }
    fun deleteProduct(product: Product, onSuccess: () -> Unit) {
        if (!beginWrite()) return
        val token = generation
        db.collection("products").document(product.id).delete().addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            writing = false
            writeMessage = if (result.isSuccessful) "Ürün silindi." else "Ürün silinemedi. Bağlantı ve yetkini kontrol et."
            if (result.isSuccessful) onSuccess()
        }
    }
    fun seedProducts(products: List<Product> = DemoCatalog.products, onSuccess: () -> Unit = {}) {
        if (!isAdmin || seeding || writing) return
        seeding = true; seedMessage = null
        val token = generation
        // Read all records before writes. Existing admin-edited products are never overwritten.
        db.runTransaction { transaction ->
            val missing = products.filter { product ->
                !transaction.get(db.collection("products").document(product.id)).exists()
            }
            missing.forEach { product ->
                transaction.set(db.collection("products").document(product.id), mapOf(
                    "name" to product.name, "category" to product.category,
                    "description" to product.description, "priceKurus" to product.priceKurus,
                    "stock" to product.stock, "symbol" to product.symbol,
                    "isOnSale" to true, "imageUrls" to emptyList<String>()
                ))
            }
            missing.size
        }.addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            seeding = false
            seedMessage = if (result.isSuccessful) "${result.result} örnek ürün veritabanına eklendi. Mevcut ürünler korundu."
                else "Ürünler eklenemedi. Admin yetkisini, erişim kurallarını ve bağlantını kontrol et."
            if (result.isSuccessful) { android.util.Log.i("PusulaCatalog", "Katalog: ${result.result} yeni ürün kaydedildi"); onSuccess() }
        }
    }
}
