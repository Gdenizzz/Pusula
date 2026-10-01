package com.pusula.app.data

import androidx.compose.runtime.*
import com.google.firebase.firestore.*

data class OrderLine(val productId: String, val name: String, val quantity: Int, val priceKurus: Long)
data class Order(val id: String, val ownerUid: String, val customerName: String, val status: String, val lines: List<OrderLine>, val totalKurus: Long, val createdAt: Long)
fun orderLines(cart: Map<String, Int>, products: List<Product>): List<OrderLine> {
    require(cart.size in 1..5) { "Bir siparişe en fazla 5 farklı ürün ekleyebilirsin." }
    return cart.map { (id, quantity) ->
        val product = products.firstOrNull { it.id == id } ?: error("Bir ürün artık mevcut değil.")
        require(product.isOnSale && quantity in 1..product.stock) { "${product.name} için stok yeterli değil." }
        OrderLine(id, product.name, quantity, product.priceKurus)
    }
}
fun orderTotal(lines: List<OrderLine>) = lines.sumOf { Math.multiplyExact(it.priceKurus, it.quantity.toLong()) }

class Orders {
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private var generation = 0
    private var uid = ""
    private var admin = false
    private var pendingId: String? = null
    var list by mutableStateOf<List<Order>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var busy by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var message by mutableStateOf<String?>(null); private set
    fun start(owner: String, isAdmin: Boolean) {
        stop(); uid = owner; admin = isAdmin; loading = true
        val token = generation
        val query: Query = if (isAdmin) db.collection("orders") else db.collection("orders").whereEqualTo("ownerUid", owner)
        listener = query.addSnapshotListener { snapshot, exception ->
            if (token != generation) return@addSnapshotListener
            loading = false
            if (exception != null) { error = "Siparişler alınamadı. Bağlantıyı ve Firestore sipariş kurallarını kontrol et."; return@addSnapshotListener }
            error = null
            list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                val lines = (doc.get("items") as? List<*>)?.mapNotNull { raw ->
                    val line = raw as? Map<*, *> ?: return@mapNotNull null
                    OrderLine(line["productId"] as? String ?: return@mapNotNull null, line["name"] as? String ?: "Ürün", (line["quantity"] as? Number)?.toInt() ?: 0, (line["priceKurus"] as? Number)?.toLong() ?: 0)
                } ?: return@mapNotNull null
                Order(doc.id, doc.getString("ownerUid").orEmpty(), doc.getString("customerName").orEmpty(), doc.getString("status").orEmpty(), lines, doc.getLong("totalKurus") ?: 0, doc.getTimestamp("createdAt")?.toDate()?.time ?: 0)
            }.sortedByDescending { it.createdAt }
        }
    }
    fun stop() { generation++; listener?.remove(); listener = null; list = emptyList(); loading = false; busy = false; error = null; message = null; pendingId = null }
    fun create(cart: Map<String, Int>, products: List<Product>, customerName: String, onSuccess: () -> Unit) {
        if (busy || uid.isBlank()) return
        val lines = try { orderLines(cart, products) } catch (e: Exception) { error = e.message; return }
        busy = true; error = null; message = null
        val token = generation
        val owner = uid
        val ref = db.collection("orders").document(pendingId ?: db.collection("orders").document().id.also { pendingId = it })
        db.runTransaction { tx ->
            if (!tx.get(ref).exists()) {
                val live = lines.map { line -> productFromMap(line.productId, tx.get(db.collection("products").document(line.productId)).data.orEmpty()) ?: error("Bir ürün satıştan kaldırıldı.") }
                val checked = orderLines(cart, live)
                require(checked == lines) { "Ürün fiyatı veya adı değişti. Güncel sepeti kontrol edip tekrar dene." }
                tx.set(ref, mapOf("ownerUid" to owner, "customerName" to customerName, "status" to "pending", "items" to lines.map { mapOf("productId" to it.productId, "name" to it.name, "quantity" to it.quantity, "priceKurus" to it.priceKurus) }, "totalKurus" to orderTotal(lines), "createdAt" to FieldValue.serverTimestamp()))
            }
        }.addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            busy = false
            if (result.isSuccessful) { pendingId = null; message = "Siparişin alındı. Admin onayı bekleniyor."; onSuccess() }
            else error = "Sipariş kaydedilemedi. Güncel fiyat ve stokları kontrol edip yeniden dene."
        }
    }
    fun decide(order: Order, approve: Boolean) {
        if (!admin || busy) return
        busy = true; error = null; message = null
        val token = generation
        db.runTransaction { tx ->
            val ref = db.collection("orders").document(order.id)
            require(tx.get(ref).getString("status") == "pending") { "Sipariş zaten işlendi." }
            val live = if (approve) order.lines.map { line ->
                val productRef = db.collection("products").document(line.productId)
                val product = productFromMap(line.productId, tx.get(productRef).data.orEmpty()) ?: error("Ürün satışta değil.")
                require(product.stock >= line.quantity && product.priceKurus == line.priceKurus) { "Stok veya fiyat değişti." }
                productRef to (product.stock - line.quantity)
            } else emptyList()
            live.forEach { (productRef, stock) -> tx.update(productRef, "stock", stock) }
            tx.update(ref, mapOf("status" to if (approve) "approved" else "rejected", "updatedAt" to FieldValue.serverTimestamp()))
        }.addOnCompleteListener { result ->
            if (token != generation) return@addOnCompleteListener
            busy = false
            if (result.isSuccessful) message = if (approve) "Sipariş onaylandı, stok güncellendi." else "Sipariş reddedildi."
            else error = "İşlem tamamlanamadı. Sipariş durumu, ürün fiyatı veya stok değişmiş olabilir."
        }
    }
}
