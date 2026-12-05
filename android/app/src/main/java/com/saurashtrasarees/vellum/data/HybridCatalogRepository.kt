package com.saurashtrasarees.vellum.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.saurashtrasarees.vellum.model.CartItem
import com.saurashtrasarees.vellum.model.CustomerProfile
import com.saurashtrasarees.vellum.model.OrderRecord
import com.saurashtrasarees.vellum.model.SareeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class HybridCatalogRepository(private val context: Context) {

    private val gson = Gson()
    private val prefs = context.getSharedPreferences("vellum_native_prefs", Context.MODE_PRIVATE)

    companion object {
        const val SHEET_ID = "1YcrvrrgwikEFkST8VEPf-XRjj8vWd0F750kauK1PU1o"
        const val CATALOG_SHEET_CSV =
            "https://docs.google.com/spreadsheets/d/$SHEET_ID/gviz/tq?tqx=out:csv&sheet=Catalog_Master"
        const val FIRM_PHONE = "919879471039"
        const val FIRM_DISPLAY_PHONE = "+91 98794 71039"
    }

    suspend fun loadBundledCatalogs(): List<SareeCatalog> = withContext(Dispatchers.IO) {
        try {
            val json = context.assets.open("catalogs.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<SareeCatalog>>() {}.type
            gson.fromJson<List<SareeCatalog>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e("HybridRepo", "Error reading bundled catalogs.json", e)
            emptyList()
        }
    }

    /**
     * Option C Hybrid Sync:
     * 1. Checks Google Sheet Catalog_Master live CSV for updated Retail rates & CV Colorway names.
     * 2. If Firebase is configured via google-services.json, also listens/syncs with Firestore.
     */
    suspend fun syncLiveFromGoogleSheet(current: List<SareeCatalog>): List<SareeCatalog> = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(CATALOG_SHEET_CSV).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            if (conn.responseCode != 200) return@withContext current
            val csvText = conn.inputStream.bufferedReader().use { it.readText() }
            val lines = csvText.lines().filter { it.isNotBlank() }
            if (lines.size < 2) return@withContext current

            val header = parseCsvRow(lines[0]).map { it.lowercase() }
            val retIdx = header.indexOfFirst { it.contains("retail") || it.contains("mrp") }
            val wsIdx = header.indexOfFirst { it.contains("wholesale") }
            val prIdx = header.indexOfFirst { it.contains("prime") }
            val colIdx = header.indexOfFirst { it.contains("colorway") || it.contains("color names") }

            val map = mutableMapOf<String, SheetRowOverride>()
            for (i in 1 until lines.size) {
                val row = parseCsvRow(lines[i])
                if (row.isEmpty()) continue
                val code = row[0].trim().lowercase()
                val ret = retIdx.takeIf { it >= 0 && it < row.size }?.let { row[it].replace(Regex("[^0-9]"), "").toIntOrNull() }
                val ws = wsIdx.takeIf { it >= 0 && it < row.size }?.let { row[it].replace(Regex("[^0-9]"), "").toIntOrNull() }
                val pr = prIdx.takeIf { it >= 0 && it < row.size }?.let { row[it].replace(Regex("[^0-9]"), "").toIntOrNull() }
                val colors = colIdx.takeIf { it >= 0 && it < row.size }?.let { row[it].split(",").map { s -> s.trim() }.filter { s -> s.isNotEmpty() } } ?: emptyList()
                map[code] = SheetRowOverride(ret, ws, pr, colors)
            }

            current.map { cat ->
                val ov = map[cat.code.lowercase()] ?: map[cat.id.lowercase()]
                if (ov != null) {
                    val updatedDesigns = if (ov.colors.isNotEmpty()) {
                        cat.designs.mapIndexed { idx, d ->
                            if (idx < ov.colors.size) d.copy(color = ov.colors[idx]) else d
                        }
                    } else cat.designs
                    cat.copy(
                        retailRate = ov.retail ?: cat.retailRate,
                        wholesaleRate = ov.wholesale ?: cat.wholesaleRate,
                        resellerRate = ov.prime ?: cat.resellerRate,
                        designs = updatedDesigns
                    )
                } else cat
            }
        } catch (e: Exception) {
            Log.w("HybridRepo", "Live sheet sync skipped: ${e.message}")
            current
        }
    }

    fun isFirebaseReady(): Boolean = try {
        FirebaseApp.getApps(context).isNotEmpty()
    } catch (_: Exception) {
        false
    }

    fun syncOrderToFirestoreIfReady(order: OrderRecord, customer: CustomerProfile?) {
        if (!isFirebaseReady()) return
        try {
            val db = FirebaseFirestore.getInstance()
            val payload = hashMapOf(
                "orderId" to order.id,
                "date" to order.date,
                "channel" to order.channel,
                "totalQty" to order.totalQty,
                "totalAmount" to order.totalAmount,
                "itemsSummary" to order.itemsSummary,
                "status" to order.status,
                "customerName" to (customer?.name ?: "Guest"),
                "customerPhone" to (customer?.phone ?: ""),
                "customerCity" to (customer?.city ?: ""),
                "customerAddress" to (customer?.address ?: "")
            )
            db.collection("orders").document(order.id).set(payload)
        } catch (e: Exception) {
            Log.w("HybridRepo", "Firestore order sync skipped: ${e.message}")
        }
    }

    fun saveWishlist(ids: List<String>) {
        prefs.edit().putString("wishlist", gson.toJson(ids)).apply()
    }

    fun loadWishlist(): List<String> {
        val raw = prefs.getString("wishlist", null) ?: return emptyList()
        return try {
            gson.fromJson(raw, object : TypeToken<List<String>>() {}.type)
        } catch (_: Exception) { emptyList() }
    }

    fun saveRecentlyViewed(ids: List<String>) {
        prefs.edit().putString("recently_viewed", gson.toJson(ids)).apply()
    }

    fun loadRecentlyViewed(): List<String> {
        val raw = prefs.getString("recently_viewed", null) ?: return emptyList()
        return try {
            gson.fromJson(raw, object : TypeToken<List<String>>() {}.type)
        } catch (_: Exception) { emptyList() }
    }

    fun saveCart(items: List<CartItem>) {
        prefs.edit().putString("cart", gson.toJson(items)).apply()
    }

    fun loadCart(): List<CartItem> {
        val raw = prefs.getString("cart", null) ?: return emptyList()
        return try {
            gson.fromJson(raw, object : TypeToken<List<CartItem>>() {}.type)
        } catch (_: Exception) { emptyList() }
    }

    fun saveCustomerProfile(profile: CustomerProfile) {
        prefs.edit().putString("customer_profile", gson.toJson(profile)).apply()
    }

    fun loadCustomerProfile(): CustomerProfile {
        val raw = prefs.getString("customer_profile", null) ?: return CustomerProfile()
        return try {
            gson.fromJson(raw, CustomerProfile::class.java) ?: CustomerProfile()
        } catch (_: Exception) { CustomerProfile() }
    }

    fun saveOrderHistory(orders: List<OrderRecord>) {
        prefs.edit().putString("order_history", gson.toJson(orders)).apply()
    }

    fun loadOrderHistory(): List<OrderRecord> {
        val raw = prefs.getString("order_history", null) ?: return emptyList()
        return try {
            gson.fromJson(raw, object : TypeToken<List<OrderRecord>>() {}.type)
        } catch (_: Exception) { emptyList() }
    }

    private fun parseCsvRow(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        out.add(cur.toString())
        return out
    }

    private data class SheetRowOverride(
        val retail: Int?,
        val wholesale: Int?,
        val prime: Int?,
        val colors: List<String>
    )
}
