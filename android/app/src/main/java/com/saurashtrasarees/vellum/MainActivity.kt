package com.saurashtrasarees.vellum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saurashtrasarees.vellum.ui.MainTab
import com.saurashtrasarees.vellum.ui.VellumViewModel
import com.saurashtrasarees.vellum.ui.screens.*
import com.saurashtrasarees.vellum.ui.theme.CardBorder
import com.saurashtrasarees.vellum.ui.theme.MutedStone
import com.saurashtrasarees.vellum.ui.theme.RoyalMaroon
import com.saurashtrasarees.vellum.ui.theme.VellumTheme

class MainActivity : ComponentActivity() {
    private val vm: VellumViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VellumTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val toast = vm.toastMessage
                LaunchedEffect(toast) {
                    if (toast != null) {
                        snackbarHostState.showSnackbar(toast, duration = SnackbarDuration.Short)
                        vm.clearToast()
                    }
                }

                // Handle system Back cleanly: close PDP first, else return to Home tab
                BackHandler(enabled = vm.selectedCatalog != null || vm.currentTab != MainTab.HOME) {
                    if (vm.selectedCatalog != null) {
                        vm.closeProduct()
                    } else {
                        vm.currentTab = MainTab.HOME
                    }
                }

                val selectedProduct = vm.selectedCatalog
                if (selectedProduct != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ProductDetailScreen(catalog = selectedProduct, vm = vm)
                        SnackbarHost(hostState = snackbarHostState)
                    }
                } else {
                    val bagCount = vm.cartItems.sumOf { it.qty }
                    val wishCount = vm.wishlistIds.size

                    Scaffold(
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = Color.White,
                                tonalElevation = 6.dp
                            ) {
                                val navItems = listOf(
                                    Triple(MainTab.HOME, "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
                                    Triple(MainTab.CATEGORIES, "Explore", Pair(Icons.Filled.Category, Icons.Outlined.Category)),
                                    Triple(MainTab.WISHLIST, "Wishlist", Pair(Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)),
                                    Triple(MainTab.BAG, "Bag", Pair(Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag)),
                                    Triple(MainTab.ACCOUNT, "You", Pair(Icons.Filled.Person, Icons.Outlined.Person))
                                )

                                navItems.forEach { (tab, label, icons) ->
                                    val selected = vm.currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.currentTab = tab },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalMaroon,
                                            selectedTextColor = RoyalMaroon,
                                            unselectedIconColor = MutedStone,
                                            unselectedTextColor = MutedStone,
                                            indicatorColor = RoyalMaroon.copy(alpha = 0.1f)
                                        ),
                                        icon = {
                                            val badgeCount = when (tab) {
                                                MainTab.BAG -> bagCount
                                                MainTab.WISHLIST -> wishCount
                                                else -> 0
                                            }
                                            if (badgeCount > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = RoyalMaroon, contentColor = Color.White) {
                                                            Text(badgeCount.toString(), fontSize = 10.sp)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) icons.first else icons.second,
                                                        contentDescription = label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) icons.first else icons.second,
                                                    contentDescription = label
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (vm.currentTab) {
                                MainTab.HOME -> HomeScreen(vm = vm)
                                MainTab.CATEGORIES -> CategoriesScreen(vm = vm) { vm.currentTab = MainTab.HOME }
                                MainTab.WISHLIST -> WishlistScreen(vm = vm) { vm.currentTab = MainTab.HOME }
                                MainTab.BAG -> CartScreen(vm = vm) { vm.currentTab = MainTab.HOME }
                                MainTab.ACCOUNT -> AccountScreen(vm = vm)
                            }
                        }
                    }
                }
            }
        }
    }
}
