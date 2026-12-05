package com.saurashtrasarees.vellum.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.saurashtrasarees.vellum.data.HybridCatalogRepository
import com.saurashtrasarees.vellum.model.CartItem
import com.saurashtrasarees.vellum.model.CustomerProfile
import com.saurashtrasarees.vellum.model.OrderRecord
import com.saurashtrasarees.vellum.model.SareeCatalog
import com.saurashtrasarees.vellum.util.PdfOrderGenerator
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab { HOME, CATEGORIES, WISHLIST, BAG, ACCOUNT }

class VellumViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = HybridCatalogRepository(application)

    var allCatalogs by mutableStateOf<List<SareeCatalog>>(emptyList())
        private set
    var filteredCatalogs by mutableStateOf<List<SareeCatalog>>(emptyList())
        private set
    var isSyncing by mutableStateOf(false)
        private set
    var isFirebaseLive by mutableStateOf(false)
        private set

    var currentTab by mutableStateOf(MainTab.HOME)
    var selectedCatalog by mutableStateOf<SareeCatalog?>(null)

    var searchQuery by mutableStateOf("")
    var selectedViewType by mutableStateOf("all") // all, model, table
    var selectedFabric by mutableStateOf("all")
    var selectedColor by mutableStateOf("all")
    var selectedPriceRange by mutableStateOf("all") // all, under799, 800-1299, above1300
    var sortBy by mutableStateOf("newest")

    var wishlistIds by mutableStateOf<List<String>>(emptyList())
        private set
    var recentlyViewedIds by mutableStateOf<List<String>>(emptyList())
        private set
    var cartItems by mutableStateOf<List<CartItem>>(emptyList())
        private set
    var customerProfile by mutableStateOf(CustomerProfile())
        private set
    var orderHistory by mutableStateOf<List<OrderRecord>>(emptyList())
        private set

    var toastMessage by mutableStateOf<String?>(null)

    init {
        wishlistIds = repo.loadWishlist()
        recentlyViewedIds = repo.loadRecentlyViewed()
        cartItems = repo.loadCart()
        customerProfile = repo.loadCustomerProfile()
        orderHistory = repo.loadOrderHistory()
        isFirebaseLive = repo.isFirebaseReady()
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            allCatalogs = repo.loadBundledCatalogs()
            applyFilters()
            isSyncing = true
            val synced = repo.syncLiveFromGoogleSheet(allCatalogs)
            allCatalogs = synced
            applyFilters()
            isSyncing = false
        }
    }

    fun refreshFromSheet() {
        viewModelScope.launch {
            isSyncing = true
            allCatalogs = repo.syncLiveFromGoogleSheet(allCatalogs)
            applyFilters()
            isSyncing = false
            showToast("Synced ${allCatalogs.size} collections from Google Sheet")
        }
    }

    fun updateSearch(q: String) {
        searchQuery = q
        applyFilters()
    }

    fun selectViewType(v: String) {
        selectedViewType = v
        applyFilters()
    }

    fun selectFabric(f: String) {
        selectedFabric = f
        applyFilters()
    }

    fun selectColor(c: String) {
        selectedColor = c
        applyFilters()
    }

    fun selectPriceRange(p: String) {
        selectedPriceRange = p
        applyFilters()
    }

    fun selectSort(s: String) {
        sortBy = s
        applyFilters()
    }

    fun resetAllFilters() {
        searchQuery = ""
        selectedViewType = "all"
        selectedFabric = "all"
        selectedColor = "all"
        selectedPriceRange = "all"
        sortBy = "newest"
        applyFilters()
    }

    private fun applyFilters() {
        var list = allCatalogs

        if (selectedViewType == "model") {
            list = list.filter { it.shootType.equals("model", true) || it.has2mb }
        } else if (selectedViewType == "table") {
            list = list.filter { !it.shootType.equals("model", true) && !it.has2mb }
        }

        if (selectedFabric != "all") {
            list = list.filter { it.category.contains(selectedFabric, ignoreCase = true) }
        }

        if (selectedPriceRange == "under799") {
            list = list.filter { it.retailRate <= 799 }
        } else if (selectedPriceRange == "800-1299") {
            list = list.filter { it.retailRate in 800..1299 }
        } else if (selectedPriceRange == "above1300") {
            list = list.filter { it.retailRate >= 1300 }
        }

        if (selectedColor != "all") {
            val kws = when (selectedColor) {
                "red" -> listOf("red", "crimson", "ruby", "sindoori", "maroon", "rust", "terracotta")
                "wine" -> listOf("wine", "burgundy", "purple", "violet", "lavender", "mauve", "plum")
                "blue" -> listOf("blue", "navy", "cobalt", "firozi", "sky", "teal", "turquoise", "peacock")
                "green" -> listOf("green", "bottle", "emerald", "mehendi", "olive", "pista", "parrot", "rama")
                "pink" -> listOf("pink", "rani", "magenta", "gajari", "rose", "peach", "coral")
                "yellow" -> listOf("yellow", "gold", "mustard", "haldi", "lemon", "orange", "beige", "chiku", "cream")
                "dark" -> listOf("black", "grey", "gray", "charcoal", "silver", "chocolate")
                else -> listOf(selectedColor)
            }
            list = list.filter { cat ->
                cat.colorways.any { d -> kws.any { k -> d.color.contains(k, ignoreCase = true) } }
            }
        }

        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            list = list.filter {
                it.name.lowercase().contains(q) ||
                    it.code.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.colorways.any { d -> d.color.lowercase().contains(q) }
            }
        }

        filteredCatalogs = when (sortBy) {
            "price-asc" -> list.sortedBy { it.retailRate }
            "price-desc" -> list.sortedByDescending { it.retailRate }
            "name-asc" -> list.sortedBy { it.name }
            else -> list
        }
    }

    fun openProduct(cat: SareeCatalog) {
        selectedCatalog = cat
        recentlyViewedIds = (listOf(cat.id) + recentlyViewedIds.filter { it != cat.id }).take(10)
        repo.saveRecentlyViewed(recentlyViewedIds)
    }

    fun closeProduct() {
        selectedCatalog = null
    }

    fun toggleWishlist(catId: String) {
        wishlistIds = if (wishlistIds.contains(catId)) {
            showToast("Removed from Wishlist")
            wishlistIds - catId
        } else {
            showToast("Saved to Wishlist")
            listOf(catId) + wishlistIds
        }
        repo.saveWishlist(wishlistIds)
    }

    fun addToBag(cat: SareeCatalog, designIndex: Int = 0) {
        val design = cat.colorways.getOrNull(designIndex) ?: cat.designs.firstOrNull()
        val dCode = design?.code ?: "101"
        val sku = "${cat.code}-$dCode"
        val existing = cartItems.indexOfFirst { it.sku == sku }
        cartItems = if (existing >= 0) {
            cartItems.toMutableList().apply {
                this[existing] = this[existing].copy(qty = this[existing].qty + 1)
            }
        } else {
            cartItems + CartItem(
                catalogId = cat.id,
                catalogCode = cat.code,
                catalogName = cat.name,
                designCode = dCode,
                sku = sku,
                color = design?.color ?: "Classic",
                colorHex = design?.colorHex ?: "#8B1D40",
                rate = cat.retailRate,
                imageUrl = design?.heroImageUrl?.ifBlank { cat.coverUrl } ?: cat.coverUrl,
                category = cat.category,
                qty = 1
            )
        }
        repo.saveCart(cartItems)
        showToast("Added ${cat.name} ($dCode) to Bag")
    }

    fun updateBagQty(index: Int, delta: Int) {
        val list = cartItems.toMutableList()
        if (index !in list.indices) return
        val newQty = list[index].qty + delta
        if (newQty <= 0) list.removeAt(index) else list[index] = list[index].copy(qty = newQty)
        cartItems = list
        repo.saveCart(cartItems)
    }

    fun clearBag() {
        cartItems = emptyList()
        repo.saveCart(cartItems)
    }

    fun saveCustomerProfile(profile: CustomerProfile) {
        customerProfile = profile
        repo.saveCustomerProfile(profile)
        showToast("Profile saved")
    }

    fun shareOrderPdf() {
        if (cartItems.isEmpty()) return
        val orderId = "ORD-${System.currentTimeMillis().toString().takeLast(5)}"
        val totalQty = cartItems.sumOf { it.qty }
        val totalAmt = cartItems.sumOf { it.rate * it.qty }
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val record = OrderRecord(
            id = orderId,
            date = dateStr,
            channel = "Order PDF",
            totalQty = totalQty,
            totalAmount = totalAmt,
            itemsSummary = cartItems.take(3).joinToString(", ") { it.catalogName }
        )
        orderHistory = (listOf(record) + orderHistory).take(25)
        repo.saveOrderHistory(orderHistory)
        repo.syncOrderToFirestoreIfReady(record, customerProfile)
        PdfOrderGenerator.generateAndSharePdf(getApplication(), orderId, cartItems, customerProfile)
    }

    fun sendBagWhatsApp() {
        if (cartItems.isEmpty()) return
        val orderId = "ORD-${System.currentTimeMillis().toString().takeLast(5)}"
        val totalQty = cartItems.sumOf { it.qty }
        val totalAmt = cartItems.sumOf { it.rate * it.qty }
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val record = OrderRecord(
            id = orderId,
            date = dateStr,
            channel = "WhatsApp",
            totalQty = totalQty,
            totalAmount = totalAmt,
            itemsSummary = cartItems.take(3).joinToString(", ") { it.catalogName }
        )
        orderHistory = (listOf(record) + orderHistory).take(25)
        repo.saveOrderHistory(orderHistory)
        repo.syncOrderToFirestoreIfReady(record, customerProfile)

        val lines = cartItems.mapIndexed { idx, item ->
            "${idx + 1}. *${item.catalogName}* (${item.sku}) - ${item.color} x ${item.qty} = ₹${item.rate * item.qty}"
        }.joinToString("\n")
        val custName = customerProfile.name.ifBlank { "Buyer" }
        val custCity = customerProfile.city.ifBlank { "Surat" }
        val msg = "Hello Saurashtra Sarees,\nOrder $orderId from *$custName* ($custCity):\n\n$lines\n\n*Total:* $totalQty Sarees | ₹$totalAmt"
        openWhatsApp(msg)
    }

    fun inquireProductWhatsApp(cat: SareeCatalog, designIndex: Int) {
        val d = cat.colorways.getOrNull(designIndex) ?: cat.designs.firstOrNull()
        val code = d?.code ?: "101"
        val color = d?.color ?: "Classic"
        val msg = "Hello Saurashtra Sarees,\nI want to order:\n*${cat.name}* (SKU: ${cat.code})\nDesign: $code ($color)\nPrice: ₹${cat.retailRate}"
        openWhatsApp(msg)
    }

    fun openSupportWhatsApp() {
        openWhatsApp("Hello Saurashtra Sarees, I need help choosing a saree.")
    }

    private fun openWhatsApp(text: String) {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${HybridCatalogRepository.FIRM_PHONE}?text=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        getApplication<Application>().startActivity(intent)
    }

    fun showToast(msg: String) {
        toastMessage = msg
    }

    fun clearToast() {
        toastMessage = null
    }
}
