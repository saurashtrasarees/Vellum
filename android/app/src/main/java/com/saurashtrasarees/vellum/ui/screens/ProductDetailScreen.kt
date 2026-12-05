package com.saurashtrasarees.vellum.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.saurashtrasarees.vellum.model.SareeCatalog
import com.saurashtrasarees.vellum.ui.VellumViewModel
import com.saurashtrasarees.vellum.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(catalog: SareeCatalog, vm: VellumViewModel) {
    val context = LocalContext.current
    val colorways = remember(catalog.id) {
        catalog.colorways.ifEmpty { catalog.designs }
    }
    var selectedDesignIdx by remember(catalog.id) { mutableIntStateOf(0) }
    val activeDesign = colorways.getOrNull(selectedDesignIdx)
    val gallery = remember(catalog.id, selectedDesignIdx) {
        val urls = activeDesign?.galleryUrls.orEmpty().ifEmpty {
            listOfNotNull(catalog.coverUrl.takeIf { it.isNotBlank() })
        }
        urls.ifEmpty { listOf("") }
    }

    val pagerState = rememberPagerState(pageCount = { gallery.size })
    LaunchedEffect(selectedDesignIdx) {
        pagerState.scrollToPage(0)
    }

    var zoomImageUrl by remember { mutableStateOf<String?>(null) }
    var isFitMode by remember { mutableStateOf(true) }
    var activeInfoPage by remember { mutableStateOf<InfoPageType?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val isFav = vm.wishlistIds.contains(catalog.id)
    val sku = if (activeDesign != null) "${catalog.code}-${activeDesign.code}" else catalog.code
    val relatedSarees = remember(catalog.id, vm.allCatalogs) {
        vm.allCatalogs.filter {
            it.id != catalog.id && (it.fabric.equals(catalog.fabric, true) || it.category.equals(catalog.category, true))
        }.ifEmpty {
            vm.allCatalogs.filter { it.id != catalog.id }
        }.take(10)
    }

    Scaffold(
        containerColor = IvoryBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = { vm.closeProduct() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CharcoalText)
                    }
                },
                title = {
                    Column {
                        Text(
                            text = catalog.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "SKU: $sku • ${if (catalog.viewTypeLabel == "Drape") "👗 Drape" else "🪡 Weave"}",
                            fontSize = 11.sp,
                            color = MutedStone
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { vm.toggleWishlist(catalog.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFav) RoyalMaroon else CharcoalText
                        )
                    }
                    IconButton(onClick = {
                        val shareText = buildString {
                            appendLine("*${catalog.name}*")
                            appendLine("SKU: $sku | Price: ₹${catalog.retailRate}")
                            appendLine("Fabric: ${catalog.fabric} | View: ${catalog.viewTypeLabel}")
                            if (activeDesign != null) appendLine("Shade: ${activeDesign.color}")
                            val img = gallery.firstOrNull().orEmpty()
                            if (img.isNotBlank()) appendLine("Photo: $img")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Saree"))
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = CharcoalText)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { vm.addToBag(catalog, selectedDesignIdx) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon)
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Bag", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Button(
                        onClick = { vm.inquireProductWhatsApp(catalog, selectedDesignIdx) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("WhatsApp Order", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Swipeable 3:4 Image Pager with Fit / Fill Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(Color(0xFFF6F2EA))
            ) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    val url = gallery[page]
                    AsyncImage(
                        model = url,
                        contentDescription = catalog.name,
                        contentScale = if (isFitMode) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { if (url.isNotBlank()) zoomImageUrl = url }
                    )
                }

                // View badge
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        text = if (catalog.viewTypeLabel == "Drape") "👗 Drape" else "🪡 Weave",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Fit / Fill toggle pill (bottom-start)
                Surface(
                    color = RoyalMaroon.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clickable { isFitMode = !isFitMode }
                ) {
                    Text(
                        text = if (isFitMode) "📐 Fit View" else "🖼️ Fill View",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Zoom hint + Page indicator
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable {
                            val currentUrl = gallery.getOrNull(pagerState.currentPage).orEmpty()
                            if (currentUrl.isNotBlank()) zoomImageUrl = currentUrl
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tap to Zoom", color = Color.White, fontSize = 11.sp)
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${gallery.size}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Title, Price & SKU Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    text = catalog.category.ifBlank { catalog.fabric },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalMaroon,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = catalog.name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "₹${catalog.retailRate}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CharcoalText
                    )
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "✨ Handpicked Quality",
                            color = EmeraldGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "SKU: $sku  •  Fabric: ${catalog.fabric.ifBlank { "Pure Weave" }}  •  View: ${catalog.viewTypeLabel}",
                    fontSize = 12.sp,
                    color = MutedStone
                )
            }

            // Colorway Mini-Thumbnail Swatches
            if (colorways.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(vertical = 14.dp)
                ) {
                    Text(
                        text = "Shade: ${activeDesign?.color ?: "Standard"} (${colorways.size} Colors)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(colorways) { idx, design ->
                            val isSelected = idx == selectedDesignIdx
                            val swatchColor = parseHexColor(design.colorHex)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { selectedDesignIdx = idx }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) RoyalMaroon else CardBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                ) {
                                    AsyncImage(
                                        model = design.heroImageUrl.ifBlank { catalog.coverUrl },
                                        contentDescription = design.color,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.5.dp, Color.White, CircleShape)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = design.color,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) RoyalMaroon else MutedStone,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Trust Strip
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TrustPill("✨ Pure Weave")
                TrustPill("🚚 Fast Dispatch")
                TrustPill("💖 Quality Checked")
            }

            // Tabbed Details: Specs / Styling / Care
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                val tabs = listOf("Specifications", "Styling & Story", "Wash & Origin")
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = RoyalMaroon
                ) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                when (selectedTab) {
                    0 -> {
                        SpecRow("Fabric", catalog.fabric)
                        SpecRow("Work / Weave", catalog.work)
                        SpecRow("Border", catalog.border)
                        SpecRow("Pallu", catalog.pallu)
                        SpecRow("Blouse", catalog.blouse)
                        SpecRow("Length", catalog.sareeLengthTotal.ifBlank { catalog.length })
                        SpecRow("Approx Weight", catalog.weightApprox)
                    }
                    1 -> {
                        SpecRow("Ideal Occasion", catalog.idealOccasion)
                        SpecRow("Jewelry Tip", catalog.jewelryTip)
                        if (catalog.editorialStory.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = catalog.editorialStory,
                                fontSize = 13.sp,
                                color = CharcoalText,
                                lineHeight = 19.sp
                            )
                        }
                    }
                    else -> {
                        SpecRow("Wash Care", catalog.washCare.ifBlank { "Dry Clean Recommended" })
                        SpecRow("Origin", catalog.origin.ifBlank { "Surat Textile Hub" })
                        SpecRow("Dispatch", catalog.status.ifBlank { "Ready to dispatch" })
                    }
                }
            }
            // Related Sarees Carousel
            if (relatedSarees.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(vertical = 14.dp)
                ) {
                    Text(
                        text = "✨ You May Also Like",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(relatedSarees) { _, rel ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                colors = CardDefaults.cardColors(containerColor = IvoryBg),
                                modifier = Modifier
                                    .width(140.dp)
                                    .clickable { vm.openProduct(rel) }
                            ) {
                                Column {
                                    AsyncImage(
                                        model = rel.coverUrl,
                                        contentDescription = rel.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(3f / 4f)
                                    )
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(rel.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${rel.code} • ${rel.fabric}", fontSize = 10.sp, color = MutedStone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("₹${rel.retailRate}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = RoyalMaroon)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StoreFooter(
                onOpenPage = { activeInfoPage = it },
                onWhatsApp = { vm.openSupportWhatsApp() }
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    activeInfoPage?.let { page ->
        InfoPageDialog(
            page = page,
            onDismiss = { activeInfoPage = null },
            onWhatsApp = { vm.openSupportWhatsApp() }
        )
    }

    // Pinch-to-Zoom Lightbox Modal
    zoomImageUrl?.let { url ->
        Dialog(
            onDismissRequest = { zoomImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                scale = if (scale > 1.5f) 1f else 2.5f
                                offset = Offset.Zero
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            offset = if (newScale > 1f) offset + pan else Offset.Zero
                        }
                    }
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = "Zoomed Saree",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
                IconButton(
                    onClick = { zoomImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun TrustPill(label: String) {
    Surface(
        color = MaroonSoft,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkMaroon,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = MutedStone, modifier = Modifier.weight(0.4f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = CharcoalText, modifier = Modifier.weight(0.6f))
    }
    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
}

fun parseHexColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex.ifBlank { "#8B1D40" }))
    } catch (_: Exception) {
        RoyalMaroon
    }
}
