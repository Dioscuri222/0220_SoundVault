package com.example.proj_soundvault.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proj_soundvault.data.remote.RetrofitClient
import com.example.proj_soundvault.data.repository.ListingRepository
import com.example.proj_soundvault.data.repository.OfferRepository
import com.example.proj_soundvault.data.repository.WishlistRepository
import com.example.proj_soundvault.ui.components.SoundVaultTab
import com.example.proj_soundvault.ui.screen.CreateEditListingScreen
import com.example.proj_soundvault.ui.screen.HomeCatalogScreen
import com.example.proj_soundvault.ui.screen.ItemDetailScreen
import com.example.proj_soundvault.ui.screen.MyOffersScreen
import com.example.proj_soundvault.ui.screen.ProfileScreen
import com.example.proj_soundvault.ui.screen.ReceiptHistoryScreen
import com.example.proj_soundvault.ui.screen.WishlistScreen
import com.example.proj_soundvault.ui.screen.auth.LoginScreen
import com.example.proj_soundvault.ui.screen.auth.RegisterScreen
import com.example.proj_soundvault.ui.screen.brand.BrandCatalogScreen
import com.example.proj_soundvault.ui.viewmodel.AuthViewModel
import com.example.proj_soundvault.ui.viewmodel.BrandViewModel
import com.example.proj_soundvault.ui.viewmodel.ListingViewModel
import com.example.proj_soundvault.ui.viewmodel.OfferViewModel
import com.example.proj_soundvault.ui.viewmodel.WishlistViewModel

@Composable
fun SoundVaultNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    brandViewModel: BrandViewModel = viewModel()
) {
    val context = LocalContext.current
    val session by authViewModel.sessionState.collectAsState()

    val listingRepository = remember {
        ListingRepository(RetrofitClient.getApiService(context))
    }
    val listingViewModel: ListingViewModel = viewModel(
        factory = ListingViewModel.Factory(listingRepository)
    )

    val offerRepository = remember {
        OfferRepository(RetrofitClient.getApiService(context))
    }
    val offerViewModel: OfferViewModel = viewModel(
        factory = OfferViewModel.Factory(offerRepository)
    )

    val wishlistRepository = remember {
        WishlistRepository(RetrofitClient.getApiService(context))
    }
    val wishlistViewModel: WishlistViewModel = viewModel(
        factory = WishlistViewModel.Factory(wishlistRepository)
    )
    val wishlistUiState by wishlistViewModel.uiState.collectAsState()

    val brandUiState by brandViewModel.uiState.collectAsState()
    val brands = brandUiState.brands

    val navigateToTab: (SoundVaultTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(SoundVaultTab.CATALOG.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Arahkan otomatis saat status login / logout / refresh gagal berubah
    LaunchedEffect(session.isLoggedIn) {
        if (session.isLoggedIn) {
            listingViewModel.loadListings()
            brandViewModel.loadBrands()
            wishlistViewModel.loadWishlists()
            navController.navigate(SoundVaultTab.CATALOG.route) {
                popUpTo(0) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (session.isLoggedIn) SoundVaultTab.CATALOG.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.BrandCatalog.route) {
            BrandCatalogScreen(
                isAdmin = session.isAdmin,
                userName = session.namaLengkap,
                onLogout = { authViewModel.logout() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(SoundVaultTab.CATALOG.route) {
            HomeCatalogScreen(
                listingViewModel = listingViewModel,
                brands = brands,
                userName = session.namaLengkap,
                userRole = if (session.isAdmin) "ADMIN" else "USER",
                wishlistedItemIds = wishlistUiState.wishlistedItemIds,
                onItemClick = { itemId -> navController.navigate("item_detail/$itemId") },
                onCreateClick = { navController.navigate("create_listing") },
                onMyOffersClick = { navigateToTab(SoundVaultTab.OFFERS) },
                onLogout = { authViewModel.logout() },
                onWishlistClick = { item -> wishlistViewModel.toggleWishlist(item.idItem) },
                onTabSelected = navigateToTab
            )
        }

        composable(SoundVaultTab.OFFERS.route) {
            MyOffersScreen(
                offerViewModel = offerViewModel,
                onNavigateBack = { navigateToTab(SoundVaultTab.CATALOG) },
                onOfferAccepted = { listingViewModel.loadListings() },
                onOpenReceipts = { navController.navigate(Screen.ReceiptHistory.route) },
                onTabSelected = navigateToTab
            )
        }

        composable(SoundVaultTab.WISHLIST.route) {
            WishlistScreen(
                wishlistViewModel = wishlistViewModel,
                onItemClick = { itemId -> navController.navigate("item_detail/$itemId") },
                onTabSelected = navigateToTab
            )
        }

        composable(SoundVaultTab.PROFILE.route) {
            ProfileScreen(
                userName = session.namaLengkap,
                userEmail = session.email,
                userRole = if (session.isAdmin) "ADMIN" else "USER",
                onOpenBrands = { navController.navigate(Screen.BrandCatalog.route) },
                onOpenOffers = { navigateToTab(SoundVaultTab.OFFERS) },
                onOpenReceipts = { navController.navigate(Screen.ReceiptHistory.route) },
                onLogout = { authViewModel.logout() },
                onTabSelected = navigateToTab
            )
        }

        composable(Screen.ReceiptHistory.route) {
            ReceiptHistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "item_detail/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
            ItemDetailScreen(
                itemId = itemId,
                currentUserId = session.idUser,
                currentUserRole = if (session.isAdmin) "ADMIN" else "USER",
                listingViewModel = listingViewModel,
                offerViewModel = offerViewModel,
                isWishlisted = itemId in wishlistUiState.wishlistedItemIds,
                onToggleWishlist = { wishlistViewModel.toggleWishlist(itemId) },
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate("edit_listing/$id") },
                onNavigateToMyOffers = { navigateToTab(SoundVaultTab.OFFERS) }
            )
        }

        composable("create_listing") {
            CreateEditListingScreen(
                editItemId = null,
                brands = brands,
                listingViewModel = listingViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "edit_listing/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
            CreateEditListingScreen(
                editItemId = itemId,
                brands = brands,
                listingViewModel = listingViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
