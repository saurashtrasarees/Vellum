package com.saurashtrasarees.vellum.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.saurashtrasarees.vellum.R
import com.saurashtrasarees.vellum.model.SareeCatalog
import com.saurashtrasarees.vellum.ui.VellumViewModel
import com.saurashtrasarees.vellum.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: VellumViewModel) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val columns = if (screenWidth >= 600) 3 else 2
    var showFilterSheet by remember { mutableStateOf(false) }
    var activeInfoPage by remember { mutableStateOf<InfoPageType?>(null) }

    val isFiltered = vm.searchQuery.isNotBlank() ||
        vm.selectedViewType != "all" ||
        vm.selectedFabric != "all" ||
        vm.selectedColor != "all" ||
        vm.selectedPriceRange != "all" ||
        vm.sortBy != "newest"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryBg)
    ) {
        // Flipkart/Amazon Style Top App Bar + Search Pill
        Surface(
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_saurashtra),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .width(88.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Saurashtra Sarees",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = CharcoalText
                            )
                            Text(
                                text = "✨ HERITAGE SAREES • ${vm.allCatalogs.size} COLLECTIONS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalMaroon,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                    IconButton(onClick = { vm.refreshFromSheet() }) {
                        if (vm.isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = RoyalMaroon)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Sync Sheet", tint = RoyalMaroon)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Amazon/Flipkart Style Rounded Search Bar + Filter Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = vm.searchQuery,
                        onValueChange = { vm.updateSearch(it) },
                        placeholder = {
                            Text(
                                "Search Kanjivaram, Wine, Banarasi, SKU...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalMaroon) },
                        trailingIcon = {
                            if (vm.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { vm.updateSearch("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFFAF8F5),
                            unfocusedContainerColor = Color(0xFFFAF8F5),
                            focusedBorderColor = RoyalMaroon,
                            unfocusedBorderColor = CardBorder
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = if (isFiltered) RoyalMaroon else MaroonSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isFiltered) RoyalMaroon else CardBorder),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { showFilterSheet = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filters & Sort",
                                tint = if (isFiltered) Color.White else RoyalMaroon
                            )
                        }
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Stories Category Strip
            item(span = { GridItemSpan(columns) }) {
                StoriesStrip(vm)
            }

            // 2. Swipeable Festive Hero Banner
            if (!isFiltered) {
                item(span = { GridItemSpan(columns) }) {
                    FestiveBannerPager(vm)
                }
            }

            // 3. Color-First Quick Filter Chips
            item(span = { GridItemSpan(columns) }) {
                ColorFilterChipsRow(vm)
            }

            // 4. Recently Viewed Sarees Strip
            if (!isFiltered && vm.recentlyViewedIds.isNotEmpty()) {
                val recentCats = vm.recentlyViewedIds.mapNotNull { id -> vm.allCatalogs.find { it.id == id } }
                if (recentCats.isNotEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        RecentlyViewedStrip(recentCats) { vm.openProduct(it) }
                    }
                }
            }

            // 5. Properly Colored Occasion Carousels (Phone + Tablet)
            if (!isFiltered && vm.allCatalogs.isNotEmpty()) {
                val bridal = vm.allCatalogs.filter {
                    it.category.contains("kanjivaram", true) ||
                        it.category.contains("paithani", true) ||
                        it.category.contains("banarasi", true)
                }.take(8)
                val budget = vm.allCatalogs.filter { it.retailRate <= 799 }.take(8)

                if (bridal.isNotEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        OccasionCarouselBox(
                            title = "Wedding & Bridal Edit",
                            badge = "Royal Silk",
                            gradientColors = listOf(MaroonSoft, AmberSoft, Color.White),
                            borderColor = Color(0xFFFBCFE8),
                            badgeBg = RoyalMaroon,
                            items = bridal,
                            onOpen = { vm.openProduct(it) }
                        )
                    }
                }
                if (budget.isNotEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        OccasionCarouselBox(
                            title = "Fast-Moving Under ₹799",
                            badge = "Best Value",
                            gradientColors = listOf(EmeraldSoft, AmberSoft, Color.White),
                            borderColor = Color(0xFFA7F3D0),
                            badgeBg = EmeraldGreen,
                            items = budget,
                            onOpen = { vm.openProduct(it) }
                        )
                    }
                }
            }

            // 6. Section Header + Active Reset
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFiltered) "Matching Sarees (${vm.filteredCatalogs.size})" else "All Saree Collections (${vm.filteredCatalogs.size})",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = CharcoalText
                    )
                    if (isFiltered) {
                        TextButton(onClick = { vm.resetAllFilters() }) {
                            Text("Reset", color = RoyalMaroon, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // 7. Meesho + Amazon Style Clean Product Cards (Price, SKU, Fabric/Drape, View Type ONLY)
            items(vm.filteredCatalogs, key = { it.id }) { cat ->
                SareeProductCard(
                    cat = cat,
                    isWishlisted = vm.wishlistIds.contains(cat.id),
                    onOpen = { vm.openProduct(cat) },
                    onToggleWishlist = { vm.toggleWishlist(cat.id) },
                    onAddBag = { vm.addToBag(cat, 0) },
                    onWhatsApp = { vm.inquireProductWhatsApp(cat, 0) }
                )
            }

            // 8. Branded Store Footer
            item(span = { GridItemSpan(columns) }) {
                StoreFooter(
                    onOpenPage = { activeInfoPage = it },
                    onWhatsApp = { vm.openSupportWhatsApp() }
                )
            }
        }
    }

    if (showFilterSheet) {
        FilterSortBottomSheet(
            vm = vm,
            onDismiss = { showFilterSheet = false }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSortBottomSheet(vm: VellumViewModel, onDismiss: () -> Unit) {
    val fabrics = remember(vm.allCatalogs) {
        listOf("all") + vm.allCatalogs.mapNotNull { it.fabric.takeIf { f -> f.isNotBlank() } }.distinct().take(10)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎨 Filter & Sort Sarees", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = CharcoalText)
                TextButton(onClick = { vm.resetAllFilters() }) {
                    Text("Reset All", color = RoyalMaroon, fontWeight = FontWeight.Bold)
                }
            }

            Text("Sort By", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MutedStone)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "newest" to "✨ Featured",
                    "price_asc" to "💰 Price: Low → High",
                    "price_desc" to "👑 Price: High → Low",
                    "name" to "🔤 Name A–Z"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = vm.sortBy == key,
                        onClick = { vm.selectSort(key) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Text("Price Range", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MutedStone)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "all" to "All Prices",
                    "under799" to "🏷️ Under ₹799",
                    "800-1299" to "🌸 ₹800 – ₹1,299",
                    "above1300" to "👑 ₹1,300+"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = vm.selectedPriceRange == key,
                        onClick = { vm.selectPriceRange(key) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Text("View Type", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MutedStone)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "all" to "All Views",
                    "model" to "👗 Drape",
                    "table" to "🪡 Weave"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = vm.selectedViewType == key,
                        onClick = { vm.selectViewType(key) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Text("Fabric", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MutedStone)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                fabrics.forEach { fab ->
                    FilterChip(
                        selected = vm.selectedFabric.equals(fab, ignoreCase = true),
                        onClick = { vm.selectFabric(fab) },
                        label = { Text(if (fab == "all") "All Fabrics" else fab, fontSize = 12.sp) }
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
            ) {
                Text("Show ${vm.filteredCatalogs.size} Sarees ✨", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StoriesStrip(vm: VellumViewModel) {
    val stories = listOf(
        Triple("All", "✨", { vm.resetAllFilters() }),
        Triple("Drape", "👗", { vm.selectViewType("model") }),
        Triple("Weave", "🪡", { vm.selectViewType("table") }),
        Triple("Kanjivaram", "🪷", { vm.selectFabric("Kanjivaram") }),
        Triple("Banarasi", "👑", { vm.selectFabric("Banarasi") }),
        Triple("Paithani", "🦚", { vm.selectFabric("Paithani") }),
        Triple("Cotton", "🌿", { vm.selectFabric("Cotton") }),
        Triple("Under ₹799", "🏷️", { vm.selectPriceRange("under799") })
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(stories) { (label, emoji, action) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { action() }
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(AmberSoft, MaroonSoft)))
                        .border(1.5.dp, AntiqueGold, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CharcoalText)
            }
        }
    }
}

@Composable
private fun FestiveBannerPager(vm: VellumViewModel) {
    val banners = listOf(
        Triple("BRIDAL EDIT 2026", "Royal Kanjivaram & Paithani", listOf(DarkMaroon, RoyalMaroon, Color(0xFFB45309))),
        Triple("FESTIVE & MEHENDI", "Bottle Greens & Haldi Golds", listOf(Color(0xFF064E3B), EmeraldGreen, Color(0xFFCA8A04))),
        Triple("FAST MOVERS", "Curated Sarees Under ₹799", listOf(CharcoalText, Color(0xFF4C1D95), RoyalMaroon))
    )
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(20.dp))
        ) { page ->
            val (tag, title, colors) = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(colors))
                    .clickable {
                        when (page) {
                            0 -> vm.selectFabric("Kanjivaram")
                            1 -> vm.selectColor("green")
                            else -> vm.selectPriceRange("under799")
                        }
                    }
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Surface(color = WarmAmber, shape = RoundedCornerShape(50)) {
                        Text(
                            tag,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = CharcoalText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        "✨ Handpicked Weaves & Drapes • Tap to Explore →",
                        fontSize = 11.sp,
                        color = Color(0xFFFDE68A)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(banners.size) { i ->
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (pagerState.currentPage == i) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == i) Color.White else Color.White.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
private fun ColorFilterChipsRow(vm: VellumViewModel) {
    val chips = listOf(
        Triple("all", "All Colors", Color(0xFFD4AF37)),
        Triple("red", "Red & Maroon", Color(0xFFC41E3A)),
        Triple("wine", "Wine & Violet", Color(0xFF6B21A8)),
        Triple("blue", "Royal & Navy", Color(0xFF1E3A8A)),
        Triple("green", "Green & Rama", Color(0xFF0F4C30)),
        Triple("pink", "Pink & Rani", Color(0xFFDB2777)),
        Triple("yellow", "Gold & Haldi", Color(0xFFEAB308)),
        Triple("dark", "Black & Grey", Color(0xFF1C1C20))
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(chips) { (key, label, dotColor) ->
            val selected = vm.selectedColor == key
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) AmberSoft else Color.White,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (selected) WarmAmber else CardBorder
                ),
                modifier = Modifier.clickable { vm.selectColor(key) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = CharcoalText
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentlyViewedStrip(items: List<SareeCatalog>, onOpen: (SareeCatalog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Recently Viewed", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CharcoalText)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { "recent_${it.id}" }) { cat ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .width(116.dp)
                        .clickable { onOpen(cat) }
                ) {
                    Column {
                        AsyncImage(
                            model = cat.coverUrl,
                            contentDescription = cat.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.75f)
                        )
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(cat.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("₹${cat.retailRate}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = RoyalMaroon)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OccasionCarouselBox(
    title: String,
    badge: String,
    gradientColors: List<Color>,
    borderColor: Color,
    badgeBg: Color,
    items: List<SareeCatalog>,
    onOpen: (SareeCatalog) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(gradientColors))
            .border(1.5.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black, fontSize = 16.sp, color = CharcoalText)
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { "${title}_${it.id}" }) { cat ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .width(156.dp)
                            .clickable { onOpen(cat) }
                    ) {
                        Column {
                            Box {
                                AsyncImage(
                                    model = cat.coverUrl,
                                    contentDescription = cat.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.75f)
                                )
                                Surface(
                                    color = Color.White.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        cat.viewTypeLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CharcoalText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(9.dp)) {
                                Text(cat.name, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${cat.code} • ${cat.category}", fontSize = 10.sp, color = MutedStone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(3.dp))
                                Text("₹${cat.retailRate}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = RoyalMaroon)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SareeProductCard(
    cat: SareeCatalog,
    isWishlisted: Boolean,
    onOpen: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddBag: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = cat.coverUrl,
                    contentDescription = cat.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                )

                // View Type Pill (Drape / Weave)
                Surface(
                    color = Color.White.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (cat.viewTypeLabel == "Drape") "👗 Drape" else "🪡 Weave",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Wishlist Heart
                Surface(
                    color = Color.White.copy(alpha = 0.92f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(30.dp)
                        .clickable { onToggleWishlist() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) Color(0xFFE11D48) else MutedStone,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Colors Count Pill
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        "${cat.colorways.size} Colors",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = cat.name,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = CharcoalText
                )

                // SKU & Drape/Fabric ONLY
                Text(
                    text = "${cat.code} • ${cat.category}",
                    fontSize = 10.sp,
                    color = MutedStone,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Color Dots Row
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    cat.colorways.take(5).forEach { d ->
                        val cInt = try {
                            android.graphics.Color.parseColor(d.colorHex.ifBlank { "#8B1D40" })
                        } catch (_: Exception) {
                            android.graphics.Color.parseColor("#8B1D40")
                        }
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Color(cInt))
                                .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                        )
                    }
                    if (cat.colorways.size > 5) {
                        Text("+${cat.colorways.size - 5}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MutedStone)
                    }
                }

                HorizontalDivider(color = Color(0xFFF3EFE8), modifier = Modifier.padding(vertical = 2.dp))

                // Price & Quick Actions (NO In Stock, NO Catalog MRP, NO View Details)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${cat.retailRate}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = RoyalMaroon
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WarmAmber),
                            modifier = Modifier.clickable { onAddBag() }
                        ) {
                            Icon(
                                Icons.Default.AddShoppingCart,
                                contentDescription = "Add to Bag",
                                tint = CharcoalText,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreen),
                            modifier = Modifier.clickable { onWhatsApp() }
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = "WhatsApp",
                                tint = EmeraldGreen,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
