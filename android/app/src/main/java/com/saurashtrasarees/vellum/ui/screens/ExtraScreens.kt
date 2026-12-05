package com.saurashtrasarees.vellum.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.saurashtrasarees.vellum.model.CustomerProfile
import com.saurashtrasarees.vellum.model.SareeCatalog
import com.saurashtrasarees.vellum.ui.MainTab
import com.saurashtrasarees.vellum.ui.VellumViewModel
import com.saurashtrasarees.vellum.ui.theme.*

@Composable
fun CategoriesScreen(vm: VellumViewModel, onNavigateHome: () -> Unit) {
    val fabrics = remember(vm.allCatalogs) {
        vm.allCatalogs
            .groupBy { it.fabric.ifBlank { it.category.ifBlank { "Signature Weaves" } } }
            .entries
            .sortedByDescending { it.value.size }
    }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val cols = if (screenWidth >= 600) 3 else 2

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBg)
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Shop by Fabric & Weave", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                Text("${fabrics.size} curated collections • ${vm.allCatalogs.size} sarees", fontSize = 12.sp, color = MutedStone)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(fabrics) { (fabricName, items) ->
                val sample = items.firstOrNull()
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clickable {
                            vm.selectFabric(fabricName)
                            onNavigateHome()
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = sample?.coverUrl.orEmpty(),
                            contentDescription = fabricName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                                        startY = 120f
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = fabricName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${items.size} Designs • From ₹${items.minOfOrNull { it.retailRate } ?: 499}",
                                color = AntiqueGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistScreen(vm: VellumViewModel, onExplore: () -> Unit) {
    val saved = remember(vm.allCatalogs, vm.wishlistIds) {
        vm.allCatalogs.filter { vm.wishlistIds.contains(it.id) }
    }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val cols = if (screenWidth >= 600) 3 else 2

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBg)
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Saved Wishlist", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    Text("${saved.size} sarees saved", fontSize = 12.sp, color = MutedStone)
                }
            }
        }

        if (saved.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Your Wishlist is Empty", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    Spacer(Modifier.height(4.dp))
                    Text("Tap the heart on any saree to save it here.", fontSize = 13.sp, color = MutedStone)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onExplore,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Explore Sarees")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(saved, key = { it.id }) { cat ->
                    CompactWishlistCard(cat = cat, vm = vm)
                }
            }
        }
    }
}

@Composable
private fun CompactWishlistCard(cat: SareeCatalog, vm: VellumViewModel) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().clickable { vm.openProduct(cat) }
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                AsyncImage(
                    model = cat.coverUrl,
                    contentDescription = cat.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { vm.toggleWishlist(cat.id) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Remove", tint = RoyalMaroon, modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${cat.code} • ${cat.fabric}", fontSize = 11.sp, color = MutedStone, maxLines = 1)
                Text(if (cat.viewTypeLabel == "Drape") "👗 Drape" else "🪡 Weave", fontSize = 10.sp, color = RoyalMaroon)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("₹${cat.retailRate}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = CharcoalText)
                    IconButton(onClick = { vm.addToBag(cat, 0) }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = "Add", tint = RoyalMaroon, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreen(vm: VellumViewModel, onExplore: () -> Unit) {
    val total = vm.cartItems.sumOf { it.rate * it.qty }
    val count = vm.cartItems.sumOf { it.qty }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBg)
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("🛍️ Shopping Bag", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    Text("$count pcs ready for checkout", fontSize = 12.sp, color = MutedStone)
                }
                if (vm.cartItems.isNotEmpty()) {
                    TextButton(onClick = { vm.clearBag() }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalMaroon)
                        Spacer(Modifier.width(4.dp))
                        Text("Clear", color = RoyalMaroon, fontSize = 12.sp)
                    }
                }
            }
        }

        if (vm.cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Your Bag is Empty", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                    Spacer(Modifier.height(4.dp))
                    Text("Add sarees to generate a PDF quote or order on WhatsApp.", fontSize = 13.sp, color = MutedStone)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onExplore,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Browse Sarees")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(vm.cartItems) { idx, item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.imageUrl,
                                contentDescription = item.catalogName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(76.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.catalogName, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("SKU: ${item.sku}", fontSize = 11.sp, color = MutedStone)
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(item.colorHex))
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(item.color, fontSize = 11.sp, color = MutedStone)
                                }
                                Text("₹${item.rate} × ${item.qty} = ₹${item.rate * item.qty}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalMaroon)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { vm.updateBagQty(idx, -1) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                }
                                Text("${item.qty}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp))
                                IconButton(onClick = { vm.updateBagQty(idx, 1) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = Color.White, shadowElevation = 10.dp, border = BorderStroke(1.dp, CardBorder)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total ($count pcs)", fontSize = 14.sp, color = MutedStone)
                        Text("₹$total", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = CharcoalText)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { vm.shareOrderPdf() },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, RoyalMaroon)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = RoyalMaroon, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share PDF", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Button(
                            onClick = { vm.sendBagWhatsApp() },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                        ) {
                            Text("Order WhatsApp", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountScreen(vm: VellumViewModel) {
    var name by remember(vm.customerProfile) { mutableStateOf(vm.customerProfile.name) }
    var firm by remember(vm.customerProfile) { mutableStateOf(vm.customerProfile.firm) }
    var phone by remember(vm.customerProfile) { mutableStateOf(vm.customerProfile.phone) }
    var city by remember(vm.customerProfile) { mutableStateOf(vm.customerProfile.city) }
    var address by remember(vm.customerProfile) { mutableStateOf(vm.customerProfile.address) }
    var activeInfoPage by remember { mutableStateOf<InfoPageType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header + Sync Pill
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = RoyalMaroon)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    text = if (vm.customerProfile.name.isNotBlank()) vm.customerProfile.name else "Welcome to Saurashtra Sarees",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (vm.customerProfile.firm.isNotBlank()) "${vm.customerProfile.firm} • ${vm.customerProfile.city}" else "Register once for fast WhatsApp & PDF orders",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = if (vm.isFirebaseLive) EmeraldGreen else Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (vm.isFirebaseLive) "● Live Firestore Connected" else "● Hybrid Sheet + Offline Cache Active",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Customer Registration / Address Card
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CardBorder),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Customer Registration & Delivery", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = firm, onValueChange = { firm = it }, label = { Text("Boutique / Shop Name (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("WhatsApp Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City & State") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Delivery Address") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        vm.saveCustomerProfile(
                            CustomerProfile(
                                name = name.trim(),
                                firm = firm.trim(),
                                phone = phone.trim(),
                                city = city.trim(),
                                address = address.trim()
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                ) {
                    Text("Save Registration", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Order History
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CardBorder),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Order History (${vm.orderHistory.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                Spacer(Modifier.height(8.dp))
                if (vm.orderHistory.isEmpty()) {
                    Text("No orders placed yet. Your WhatsApp & PDF orders will appear here.", fontSize = 12.sp, color = MutedStone)
                } else {
                    vm.orderHistory.forEach { order ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(order.id, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CharcoalText)
                                Text("${order.date} • ${order.totalQty} pcs • ${order.channel}", fontSize = 11.sp, color = MutedStone)
                            }
                            Text("₹${order.totalAmount}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = EmeraldGreen)
                        }
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Store Pages: About, Contact, Shipping, Privacy
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CardBorder),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ℹ️ Store Information & Support", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { activeInfoPage = InfoPageType.ABOUT }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Text("👑 About Us", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(onClick = { activeInfoPage = InfoPageType.CONTACT }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Text("📞 Contact Us", fontSize = 12.sp, maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { activeInfoPage = InfoPageType.SHIPPING }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Text("🚚 Shipping", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(onClick = { activeInfoPage = InfoPageType.PRIVACY }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Text("🔒 Privacy", fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }

        // Shakti Develops Branding Footer
        StoreFooter(
            onOpenPage = { activeInfoPage = it },
            onWhatsApp = { vm.openSupportWhatsApp() }
        )
    }

    activeInfoPage?.let { page ->
        InfoPageDialog(
            page = page,
            onDismiss = { activeInfoPage = null },
            onWhatsApp = { vm.openSupportWhatsApp() }
        )
    }
}

enum class InfoPageType(val title: String, val emoji: String) {
    ABOUT("About Saurashtra Sarees", "👑"),
    CONTACT("Contact & Support", "📞"),
    SHIPPING("Shipping & Returns", "🚚"),
    PRIVACY("Privacy & Terms", "🔒")
}

@Composable
fun StoreFooter(
    onOpenPage: (InfoPageType) -> Unit,
    onWhatsApp: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF5E0F28), Color(0xFF8B1D40), Color(0xFF6B1432))
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("👑 SAURASHTRA SAREES", color = AntiqueGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, letterSpacing = 1.sp)
            Text(
                "✨ Handpicked Silk, Organza, Georgette & Heritage Sarees",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FooterLinkPill("About") { onOpenPage(InfoPageType.ABOUT) }
                FooterLinkPill("Contact") { onOpenPage(InfoPageType.CONTACT) }
                FooterLinkPill("Shipping") { onOpenPage(InfoPageType.SHIPPING) }
                FooterLinkPill("Privacy") { onOpenPage(InfoPageType.PRIVACY) }
            }
            OutlinedButton(
                onClick = onWhatsApp,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AntiqueGold)
            ) {
                Text("💬 Chat on WhatsApp", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text("Designed & Built by Shakti Develops", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun FooterLinkPill(label: String, onClick: () -> Unit) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun InfoPageDialog(
    page: InfoPageType,
    onDismiss: () -> Unit,
    onWhatsApp: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IvoryBg,
        title = {
            Text("${page.emoji} ${page.title}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalMaroon)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (page) {
                    InfoPageType.ABOUT -> {
                        Text("Saurashtra Sarees brings curated traditional and contemporary Indian sarees directly to your wardrobe — from festive Kanjivaram and Banarasi silks to lightweight daily drapes.", fontSize = 13.sp, color = CharcoalText)
                        Text("Every saree is quality-checked for weave richness, color fastness, and finish before dispatch.", fontSize = 13.sp, color = MutedStone)
                    }
                    InfoPageType.CONTACT -> {
                        Text("📍 Store: A-1001, Rajhans Fabrizo, Magob, Surat, Gujarat", fontSize = 13.sp, color = CharcoalText)
                        Text("📞 Phone / WhatsApp: +91 98794 71039", fontSize = 13.sp, color = CharcoalText)
                        Text("🕒 Support Hours: Mon–Sat, 10:00 AM – 7:30 PM IST", fontSize = 13.sp, color = MutedStone)
                    }
                    InfoPageType.SHIPPING -> {
                        Text("🚚 Fast Dispatch: Orders are packed and dispatched within 24–48 business hours.", fontSize = 13.sp, color = CharcoalText)
                        Text("📦 Pan-India Delivery: 3–6 working days with tracking shared on WhatsApp.", fontSize = 13.sp, color = CharcoalText)
                        Text("🔄 Easy Exchange: 7-day exchange for damaged or incorrect items with unboxing video.", fontSize = 13.sp, color = MutedStone)
                    }
                    InfoPageType.PRIVACY -> {
                        Text("🔒 Your name, phone number, and delivery address are saved locally on your device and used only to process your saree orders and PDF quotes.", fontSize = 13.sp, color = CharcoalText)
                        Text("We never sell or share your personal details with third-party marketers.", fontSize = 13.sp, color = MutedStone)
                    }
                }
            }
        },
        confirmButton = {
            if (page == InfoPageType.CONTACT) {
                Button(onClick = onWhatsApp, colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)) {
                    Text("💬 WhatsApp Us")
                }
            } else {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (page == InfoPageType.CONTACT) {
                TextButton(onClick = onDismiss) { Text("Close", color = MutedStone) }
            }
        }
    )
}
