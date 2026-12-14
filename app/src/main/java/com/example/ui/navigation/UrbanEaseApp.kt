package com.example.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.BookingStatus
import com.example.data.CategoryIconKey
import com.example.data.DarkThemeMode
import com.example.data.HomeServiceItem
import com.example.data.LegalPolicyType
import com.example.data.UrbanEaseRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.AnimatedAiLauncherButton
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.LaunchSplashScreen
import com.example.ui.components.SubpageTopBar
import com.example.ui.components.UrbanEaseAiChatSheet
import com.example.ui.components.UrbanEaseLogoMark
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AllServicesScreen
import com.example.ui.screens.BookingConfirmationScreen
import com.example.ui.screens.BookingDetailsScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.CategoryManagerScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalPolicyScreen
import com.example.ui.screens.MyAccountScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.ServiceDetailsScreen
import com.example.ui.screens.ServiceListingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.UrbanEaseTheme
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.UrbanEaseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object Route {
  const val HOME = "home"
  const val AUTH = "auth"
  const val ALL_SERVICES = "all_services"
  const val CATEGORY_DETAIL = "category_detail/{categoryId}"
  const val SERVICE_LISTING = "service_listing"
  const val SERVICE_DETAILS = "service_details/{serviceId}"
  const val SEARCH_RESULTS = "search_results"
  const val CART = "cart"
  const val CHECKOUT = "checkout"
  const val BOOKING_CONFIRMATION = "booking_confirmation"
  const val ACCOUNT = "account"
  const val BOOKINGS = "bookings"
  const val BOOKING_DETAILS = "booking_details/{bookingId}"
  const val OFFERS = "offers"
  const val ABOUT_US = "about_us"
  const val CONTACT_US = "contact_us"
  const val HELP_SUPPORT = "help_support"
  const val FAQ = "faq"
  const val LEGAL = "legal/{policyType}"
  const val CATEGORY_MANAGER = "category_manager"
  const val ADMIN_PANEL = "admin_panel"
  const val SETTINGS = "settings"

  fun categoryDetail(categoryId: String): String = "category_detail/$categoryId"
  fun serviceDetails(serviceId: String): String = "service_details/$serviceId"
  fun bookingDetails(bookingId: String): String = "booking_details/$bookingId"
  fun legal(policyType: LegalPolicyType): String = "legal/${policyType.name}"
}

private data class TopTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val topTabs =
  listOf(
    TopTab(Route.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab(Route.ALL_SERVICES, "Services", Icons.Filled.Category, Icons.Outlined.Category),
    TopTab(Route.BOOKINGS, "Bookings", Icons.Filled.EventNote, Icons.Outlined.EventNote),
    TopTab(Route.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person),
  )

@Composable
fun AppContent() {
  val auth = Firebase.auth
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  val viewModel: UrbanEaseViewModel =
    viewModel(
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            UrbanEaseViewModel(UrbanEaseRepository(db))
          }
        },
    )

  LaunchedEffect(currentUser?.uid, currentUser?.email) {
    viewModel.setAuthenticatedUser(currentUser)
  }

  var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
  val storefrontConfig by viewModel.storefrontConfigState.collectAsStateWithLifecycle()

  Crossfade(
    targetState = showLaunchSplash,
    animationSpec = tween(durationMillis = 350),
    label = "launch_splash_transition",
  ) { showingSplash ->
    if (showingSplash) {
      UrbanEaseTheme(
        themeMode = DarkThemeMode.LIGHT,
        primaryColorHex = storefrontConfig.primaryColorHex,
      ) {
        LaunchSplashScreen(onFinished = { showLaunchSplash = false })
      }
    } else {
      UrbanEaseShell(
        viewModel = viewModel,
        isSignedIn = currentUser != null,
        currentUserEmail = currentUser?.email,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UrbanEaseShell(
  viewModel: UrbanEaseViewModel,
  isSignedIn: Boolean,
  currentUserEmail: String?,
) {
  val storeConfig by viewModel.storefrontConfigState.collectAsStateWithLifecycle()
  val offers by viewModel.offersState.collectAsStateWithLifecycle()
  val faqs by viewModel.faqsState.collectAsStateWithLifecycle()
  val publishedPages by viewModel.publishedInfoPagesState.collectAsStateWithLifecycle()

  val adminAuthState by viewModel.adminAuthState.collectAsStateWithLifecycle()
  val adminPasscodeError by viewModel.adminPasscodeError.collectAsStateWithLifecycle()
  val adminCategories by viewModel.adminCategoriesState.collectAsStateWithLifecycle()
  val adminServices by viewModel.adminServicesState.collectAsStateWithLifecycle()
  val adminOffers by viewModel.adminOffersState.collectAsStateWithLifecycle()
  val adminPages by viewModel.adminPagesState.collectAsStateWithLifecycle()
  val adminBookings by viewModel.adminBookingsState.collectAsStateWithLifecycle()
  val adminInquiries by viewModel.adminInquiriesState.collectAsStateWithLifecycle()
  val adminCustomers by viewModel.adminCustomersState.collectAsStateWithLifecycle()

  val profileState by viewModel.profileState.collectAsStateWithLifecycle()
  val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
  val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
  val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
  val inquiriesState by viewModel.inquiriesState.collectAsStateWithLifecycle()
  val guestCity by viewModel.guestCity.collectAsStateWithLifecycle()
  val preferredDate by viewModel.preferredDate.collectAsStateWithLifecycle()
  val preferredTimeSlot by viewModel.preferredTimeSlot.collectAsStateWithLifecycle()
  val pendingPostLoginRoute by viewModel.pendingPostLoginRoute.collectAsStateWithLifecycle()
  val pendingAuthMessage by viewModel.pendingAuthMessage.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedGroup by viewModel.selectedGroup.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
  val recentlyViewedIds by viewModel.recentlyViewedIds.collectAsStateWithLifecycle()
  val lastConfirmedBookings by viewModel.lastConfirmedBookings.collectAsStateWithLifecycle()
  val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()

  val profile = (profileState as? UiState.Success)?.data
  val city = if (isSignedIn) (profile?.city ?: guestCity) else guestCity
  val themeMode =
    if (isSignedIn) (profile?.themeModeEnum ?: storeConfig.defaultThemeModeEnum)
    else storeConfig.defaultThemeModeEnum
  val cartCount = cartItems.sumOf { it.quantity }
  val priceSummary =
    remember(cartItems, appliedCoupon, storeConfig.taxPercent) {
      viewModel.computeCartSummary(cartItems, appliedCoupon, storeConfig.taxPercent)
    }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var showCityPicker by remember { mutableStateOf(false) }
  var showAiChatSheet by rememberSaveable { mutableStateOf(false) }
  var suppressAutoSignIn by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.feedbackEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  LaunchedEffect(isSignedIn, pendingPostLoginRoute, currentRoute) {
    if (isSignedIn) {
      val target = pendingPostLoginRoute
      if (target != null) {
        viewModel.clearPendingPostLoginNavigation()
        navController.navigate(target) {
          popUpTo(Route.AUTH) { inclusive = true }
          launchSingleTop = true
        }
      } else if (currentRoute == Route.AUTH) {
        navController.popBackStack()
      }
    }
  }

  fun navigateTopTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun requireAuthAndNavigate(targetRoute: String?, reason: String) {
    if (isSignedIn) {
      if (targetRoute != null) {
        navController.navigate(targetRoute) { launchSingleTop = true }
      }
    } else {
      viewModel.setPendingPostLoginNavigation(targetRoute, reason)
      navController.navigate(Route.AUTH) { launchSingleTop = true }
    }
  }

  fun bookServiceNow(
    service: HomeServiceItem,
    categoryName: String,
    iconKey: CategoryIconKey,
    packageName: String = "Standard Service",
    unitPrice: Long = service.priceAmount,
  ) {
    viewModel.addToCart(service, categoryName, iconKey, packageName, unitPrice)
    requireAuthAndNavigate(
      targetRoute = Route.CHECKOUT,
      reason = "Sign in or sign up to order ${service.title} ($preferredDate • $preferredTimeSlot).",
    )
  }

  fun scheduleAndOrderService(
    service: HomeServiceItem,
    categoryName: String,
    iconKey: CategoryIconKey,
    date: String,
    timeSlot: String,
  ) {
    viewModel.setSchedulePreference(date, timeSlot)
    viewModel.addToCart(service, categoryName, iconKey)
    requireAuthAndNavigate(
      targetRoute = Route.CHECKOUT,
      reason = "Sign in or sign up to schedule ${service.title} for $date ($timeSlot).",
    )
  }

  fun subpageTitleFor(route: String?): String? =
    when (route) {
      Route.CATEGORY_DETAIL -> "Category Services"
      Route.SERVICE_LISTING -> "Service Listing"
      Route.SERVICE_DETAILS -> "Service Details"
      Route.SEARCH_RESULTS -> "Search Services"
      Route.CART -> "Your Cart"
      Route.CHECKOUT -> "Checkout"
      Route.BOOKING_CONFIRMATION -> "Booking Confirmation"
      Route.BOOKING_DETAILS -> "Booking Details"
      Route.OFFERS -> "Offers & Coupons"
      Route.ABOUT_US -> "About Us"
      Route.CONTACT_US -> "Contact Us"
      Route.HELP_SUPPORT -> "Help & Support"
      Route.FAQ -> "FAQ"
      Route.LEGAL -> "Policy & Legal"
      Route.ADMIN_PANEL -> "Admin Panel"
      else -> null
    }

  UrbanEaseTheme(
    themeMode = themeMode,
    primaryColorHex = storeConfig.primaryColorHex,
  ) {
    ModalNavigationDrawer(
      drawerState = drawerState,
      drawerContent = {
        ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Column(modifier = Modifier.padding(20.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                UrbanEaseLogoMark(size = 34.dp, cornerRadius = 8.dp)
                Column {
                  Text(text = storeConfig.brandName, style = MaterialTheme.typography.titleLarge)
                  Text(
                    text = storeConfig.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))
            DrawerItem("Home", Icons.Outlined.Home, currentRoute == Route.HOME) {
              scope.launch { drawerState.close() }
              navigateTopTab(Route.HOME)
            }
            DrawerItem("All Services", Icons.Outlined.Category, currentRoute == Route.ALL_SERVICES) {
              scope.launch { drawerState.close() }
              navigateTopTab(Route.ALL_SERVICES)
            }
            DrawerItem("Service Listing", Icons.Rounded.HomeRepairService, currentRoute == Route.SERVICE_LISTING) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.SERVICE_LISTING) { launchSingleTop = true }
            }
            DrawerItem("Offers & Coupons", Icons.Rounded.LocalOffer, currentRoute == Route.OFFERS) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.OFFERS) { launchSingleTop = true }
            }
            DrawerItem("Manage Categories", Icons.Rounded.Tune, currentRoute == Route.CATEGORY_MANAGER) {
              scope.launch { drawerState.close() }
              requireAuthAndNavigate(Route.CATEGORY_MANAGER, "Sign in to manage categories & pricing.")
            }
            DrawerItem("My Bookings", Icons.Outlined.EventNote, currentRoute == Route.BOOKINGS) {
              scope.launch { drawerState.close() }
              navigateTopTab(Route.BOOKINGS)
            }
            DrawerItem("My Account", Icons.Outlined.Person, currentRoute == Route.ACCOUNT) {
              scope.launch { drawerState.close() }
              navigateTopTab(Route.ACCOUNT)
            }
            DrawerItem("About Us", Icons.Rounded.Info, currentRoute == Route.ABOUT_US) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.ABOUT_US) { launchSingleTop = true }
            }
            DrawerItem("Help & Support", Icons.AutoMirrored.Rounded.HelpOutline, currentRoute == Route.HELP_SUPPORT) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.HELP_SUPPORT) { launchSingleTop = true }
            }
            DrawerItem("FAQ", Icons.Rounded.QuestionAnswer, currentRoute == Route.FAQ) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.FAQ) { launchSingleTop = true }
            }
            DrawerItem("Contact Us", Icons.Rounded.SupportAgent, currentRoute == Route.CONTACT_US) {
              scope.launch { drawerState.close() }
              navController.navigate(Route.CONTACT_US) { launchSingleTop = true }
            }
            DrawerItem("Settings", Icons.Rounded.Settings, currentRoute == Route.SETTINGS) {
              scope.launch { drawerState.close() }
              requireAuthAndNavigate(Route.SETTINGS, "Sign in to manage your profile & settings.")
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (isSignedIn) {
              DrawerItem("Sign Out", Icons.AutoMirrored.Rounded.Logout, false) {
                scope.launch { drawerState.close() }
                signOut(credentialManager, scope)
              }
            } else {
              DrawerItem("Sign In / Sign Up", Icons.AutoMirrored.Rounded.Login, currentRoute == Route.AUTH) {
                scope.launch { drawerState.close() }
                requireAuthAndNavigate(null, "Sign in or create an account to book and track services.")
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
          }
        }
      },
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val showFullCityInHeader = maxWidth >= 430.dp
        val isTopLevel =
          currentRoute in setOf(Route.HOME, Route.ALL_SERVICES, Route.BOOKINGS, Route.ACCOUNT)
        val subTitle = subpageTitleFor(currentRoute)

        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          floatingActionButtonPosition = FabPosition.End,
          floatingActionButton = {
            if (isTopLevel && !showAiChatSheet) {
              AnimatedAiLauncherButton(onClick = { showAiChatSheet = true })
            }
          },
          topBar = {
            if (isTopLevel) {
              Column {
                TopAppBar(
                  colors =
                    TopAppBarDefaults.topAppBarColors(
                      containerColor = MaterialTheme.colorScheme.surface
                    ),
                  navigationIcon = {
                    IconButton(
                      onClick = { scope.launch { drawerState.open() } },
                      modifier = Modifier.testTag("open_drawer_menu_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open navigation menu",
                      )
                    }
                  },
                  title = {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier =
                        Modifier.clip(RoundedCornerShape(8.dp))
                          .clickable { navigateTopTab(Route.HOME) }
                          .minimumInteractiveComponentSize()
                          .padding(vertical = 4.dp, horizontal = 4.dp)
                          .testTag("header_brand_home"),
                    ) {
                      UrbanEaseLogoMark(size = 28.dp, cornerRadius = 7.dp)
                      Text(
                        text = storeConfig.brandName,
                        style =
                          MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                      )
                    }
                  },
                  actions = {
                    Surface(
                      onClick = { showCityPicker = true },
                      shape = RoundedCornerShape(10.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier.testTag("city_picker_button"),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                          Modifier.padding(
                            horizontal = if (showFullCityInHeader) 8.dp else 6.dp,
                            vertical = 6.dp,
                          ),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.LocationOn,
                          contentDescription = "Location: $city",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(16.dp),
                        )
                        if (showFullCityInHeader) {
                          Spacer(modifier = Modifier.width(4.dp))
                          Text(
                            text = city,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                          )
                        }
                        Icon(
                          imageVector = Icons.Rounded.ExpandMore,
                          contentDescription = "Change city",
                          modifier = Modifier.size(15.dp),
                        )
                      }
                    }

                    IconButton(
                      onClick = { navController.navigate(Route.SEARCH_RESULTS) { launchSingleTop = true } },
                      modifier = Modifier.testTag("header_search_button"),
                    ) {
                      Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search")
                    }

                    IconButton(
                      onClick = { navController.navigate(Route.CART) { launchSingleTop = true } },
                      modifier = Modifier.padding(end = 2.dp).testTag("header_cart_button"),
                    ) {
                      BadgedBox(
                        badge = {
                          if (cartCount > 0) {
                            Badge(
                              containerColor = MaterialTheme.colorScheme.primary,
                              contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                              Text(cartCount.toString())
                            }
                          }
                        }
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.ShoppingCart,
                          contentDescription = "Open service cart",
                        )
                      }
                    }
                  },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              }
            } else if (subTitle != null) {
              SubpageTopBar(
                title = subTitle,
                onBack = { navController.popBackStack() },
                cartCount = cartCount,
                onOpenHome = { navigateTopTab(Route.HOME) },
                onOpenCart =
                  if (currentRoute == Route.CART || currentRoute == Route.BOOKING_CONFIRMATION) null
                  else {
                    { navController.navigate(Route.CART) { launchSingleTop = true } }
                  },
                onOpenSearch =
                  if (currentRoute == Route.SEARCH_RESULTS) null
                  else {
                    { navController.navigate(Route.SEARCH_RESULTS) { launchSingleTop = true } }
                  },
              )
            }
          },
          bottomBar = {
            if (!useRail && isTopLevel) {
              Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                  containerColor = MaterialTheme.colorScheme.surface,
                  windowInsets = WindowInsets.navigationBars,
                ) {
                  topTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateTopTab(tab.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      },
                      label = { Text(tab.label) },
                      colors =
                        NavigationBarItemDefaults.colors(
                          selectedIconColor = MaterialTheme.colorScheme.primary,
                          selectedTextColor = MaterialTheme.colorScheme.primary,
                          indicatorColor = UrbanEaseTokens.extended.primaryLight,
                        ),
                      modifier = Modifier.testTag("bottom_tab_${tab.route}"),
                    )
                  }
                }
              }
            }
          },
        ) { innerPadding ->
          Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (useRail && isTopLevel) {
              NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                topTabs.forEach { tab ->
                  val selected = currentRoute == tab.route
                  NavigationRailItem(
                    selected = selected,
                    onClick = { navigateTopTab(tab.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label) },
                  )
                }
              }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
              NavHost(
                navController = navController,
                startDestination = Route.HOME,
                modifier = Modifier.widthIn(max = 1000.dp).fillMaxSize(),
              ) {
                // Page 1: Homepage (Available for everyone)
                composable(Route.HOME) {
                  HomeScreen(
                    city = city,
                    searchQuery = searchQuery,
                    preferredDate = preferredDate,
                    preferredTimeSlot = preferredTimeSlot,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    recentlyViewedIds = recentlyViewedIds,
                    storeConfig = storeConfig,
                    offers = offers,
                    faqs = faqs,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onOpenSearchResults = { navController.navigate(Route.SEARCH_RESULTS) },
                    onUpdateSchedulePreference = viewModel::setSchedulePreference,
                    onCategoryClick = { cat -> navController.navigate(Route.categoryDetail(cat.id)) },
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onOrderServiceNow = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onScheduleServiceOrder = { svc, catName, iconKey, date, slot ->
                      scheduleAndOrderService(svc, catName, iconKey, date, slot)
                    },
                    onAddToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenServiceListing = { navController.navigate(Route.SERVICE_LISTING) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Page 10: Sign In / Sign Up
                composable(Route.AUTH) {
                  AuthScreen(
                    onAuthSuccess = { suppressAutoSignIn = false },
                    reasonMessage = pendingAuthMessage,
                    allowAutoSignIn = !suppressAutoSignIn,
                    onContinueBrowsing = {
                      suppressAutoSignIn = false
                      viewModel.clearPendingPostLoginNavigation()
                      navController.popBackStack()
                    },
                  )
                }

                // Page 2: All Services
                composable(Route.ALL_SERVICES) {
                  AllServicesScreen(
                    selectedGroup = selectedGroup,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onSelectGroup = viewModel::setSelectedGroup,
                    onCategoryClick = { cat -> navController.navigate(Route.categoryDetail(cat.id)) },
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onBookServiceNow = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onAddToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenServiceListing = { navController.navigate(Route.SERVICE_LISTING) },
                    onOpenCategoryManager = {
                      requireAuthAndNavigate(
                        Route.CATEGORY_MANAGER,
                        "Sign in to manage service categories & pricing.",
                      )
                    },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                    storeConfig = storeConfig,
                  )
                }

                // Page 3: Category Listing
                composable(
                  route = Route.CATEGORY_DETAIL,
                  arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
                ) { backStackEntry ->
                  val categoryId = backStackEntry.arguments?.getString("categoryId").orEmpty()
                  CategoryDetailScreen(
                    categoryId = categoryId,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onOpenHome = { navigateTopTab(Route.HOME) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenServiceListing = { navController.navigate(Route.SERVICE_LISTING) },
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onBookServiceNow = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onAddToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                    storeConfig = storeConfig,
                  )
                }

                // Page 4: Service Listing
                composable(Route.SERVICE_LISTING) {
                  ServiceListingScreen(
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onOpenHome = { navigateTopTab(Route.HOME) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onBookServiceNow = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onAddToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                    storeConfig = storeConfig,
                  )
                }

                // Page 5: Service Details
                composable(
                  route = Route.SERVICE_DETAILS,
                  arguments = listOf(navArgument("serviceId") { type = NavType.StringType }),
                ) { backStackEntry ->
                  val serviceId = backStackEntry.arguments?.getString("serviceId").orEmpty()
                  ServiceDetailsScreen(
                    serviceId = serviceId,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onMarkViewed = viewModel::markServiceViewed,
                    onOpenHome = { navigateTopTab(Route.HOME) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenCategory = { catId -> navController.navigate(Route.categoryDetail(catId)) },
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onAddToCart = { svc, catName, iconKey, pkgName, price ->
                      viewModel.addToCart(svc, catName, iconKey, pkgName, price)
                    },
                    onBookNow = { svc, catName, iconKey, pkgName, price ->
                      bookServiceNow(svc, catName, iconKey, pkgName, price)
                    },
                  )
                }

                // Page 6: Search Results
                composable(Route.SEARCH_RESULTS) {
                  SearchResultsScreen(
                    searchQuery = searchQuery,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onServiceClick = { svc -> navController.navigate(Route.serviceDetails(svc.id)) },
                    onBookServiceNow = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onAddToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                    storeConfig = storeConfig,
                  )
                }

                // Page 7: Cart
                composable(Route.CART) {
                  CartScreen(
                    cartItems = cartItems,
                    appliedCoupon = appliedCoupon,
                    priceSummary = priceSummary,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onUpdateQuantity = viewModel::updateCartQuantity,
                    onRemoveItem = viewModel::removeFromCart,
                    onClearCart = viewModel::clearCart,
                    onApplyCoupon = viewModel::applyCouponCode,
                    onRemoveCoupon = viewModel::removeCoupon,
                    onAddAddonToCart = { svc, catName, iconKey -> viewModel.addToCart(svc, catName, iconKey) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onProceedToCheckout = {
                      requireAuthAndNavigate(
                        targetRoute = Route.CHECKOUT,
                        reason = "Sign in or sign up to complete your booking ($preferredDate • $preferredTimeSlot).",
                      )
                    },
                  )
                }

                // Page 8: Checkout
                composable(Route.CHECKOUT) {
                  CheckoutScreen(
                    isSignedIn = isSignedIn,
                    cartItems = cartItems,
                    profile = profile,
                    initialScheduledDate = preferredDate,
                    initialTimeSlot = preferredTimeSlot,
                    enabledPaymentMethods = storeConfig.enabledPaymentMethods,
                    appliedCoupon = appliedCoupon,
                    priceSummary = priceSummary,
                    onApplyCoupon = viewModel::applyCouponCode,
                    onRemoveCoupon = viewModel::removeCoupon,
                    onRequireSignIn = {
                      requireAuthAndNavigate(
                        targetRoute = Route.CHECKOUT,
                        reason = "Sign in or sign up to confirm your service booking.",
                      )
                    },
                    onConfirmBooking = { customerName, customerEmail, customerPhone, date, slot, address, addressType, paymentMethod, notes ->
                      viewModel.checkoutCart(
                        customerName = customerName,
                        customerEmail = customerEmail,
                        customerPhone = customerPhone,
                        scheduledDate = date,
                        timeSlot = slot,
                        address = address,
                        addressType = addressType,
                        paymentMethod = paymentMethod,
                        notes = notes,
                        onConfirmed = {
                          navController.navigate(Route.BOOKING_CONFIRMATION) {
                            popUpTo(Route.HOME)
                          }
                        },
                      )
                    },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                  )
                }

                // Page 9: Booking Confirmation & Invoice
                composable(Route.BOOKING_CONFIRMATION) {
                  BookingConfirmationScreen(
                    confirmedBookings = lastConfirmedBookings,
                    profile = profile,
                    onViewBooking = { id -> navController.navigate(Route.bookingDetails(id)) },
                    onOpenMyBookings = { navigateTopTab(Route.BOOKINGS) },
                    onBackToHome = { navigateTopTab(Route.HOME) },
                  )
                }

                // Page 11: My Account
                composable(Route.ACCOUNT) {
                  MyAccountScreen(
                    isSignedIn = isSignedIn,
                    profileState = profileState,
                    bookingsState = bookingsState,
                    onRequireSignIn = {
                      requireAuthAndNavigate(
                        targetRoute = null,
                        reason = "Sign in or create an account to manage addresses, bookings & settings.",
                      )
                    },
                    onAddSavedAddress = viewModel::addSavedAddress,
                    onRemoveSavedAddress = viewModel::removeSavedAddress,
                    onOpenBookingDetails = { id -> navController.navigate(Route.bookingDetails(id)) },
                    onOpenMyBookings = { navigateTopTab(Route.BOOKINGS) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenServiceListing = { navController.navigate(Route.SERVICE_LISTING) },
                    onOpenCategoryManager = {
                      requireAuthAndNavigate(
                        Route.CATEGORY_MANAGER,
                        "Sign in to manage service categories & pricing.",
                      )
                    },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenSettings = {
                      requireAuthAndNavigate(
                        Route.SETTINGS,
                        "Sign in to manage your profile & settings.",
                      )
                    },
                    onSignOut = { signOut(credentialManager, scope) },
                  )
                }

                // Page 12: My Bookings
                composable(Route.BOOKINGS) {
                  BookingsScreen(
                    isSignedIn = isSignedIn,
                    bookingsState = bookingsState,
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onRequireSignIn = {
                      requireAuthAndNavigate(
                        targetRoute = null,
                        reason = "Sign in or sign up to view and manage your bookings.",
                      )
                    },
                    onViewDetails = { id -> navController.navigate(Route.bookingDetails(id)) },
                    onBookAgain = { svc, catName, iconKey -> bookServiceNow(svc, catName, iconKey) },
                    onBrowseServices = { navigateTopTab(Route.ALL_SERVICES) },
                  )
                }

                // Page 13: Booking Details
                composable(
                  route = Route.BOOKING_DETAILS,
                  arguments = listOf(navArgument("bookingId") { type = NavType.StringType }),
                ) { backStackEntry ->
                  val bookingId = backStackEntry.arguments?.getString("bookingId").orEmpty()
                  BookingDetailsScreen(
                    bookingId = bookingId,
                    bookingsState = bookingsState,
                    profile = profile,
                    onReschedule = viewModel::rescheduleBooking,
                    onCancelBooking = { id, payStatus ->
                      viewModel.updateBookingStatus(id, BookingStatus.CANCELLED, payStatus)
                    },
                    onMarkCompleted = { id, payStatus ->
                      viewModel.updateBookingStatus(id, BookingStatus.COMPLETED, payStatus)
                    },
                    onSubmitReview = viewModel::submitBookingReview,
                    onContactSupport = { navController.navigate(Route.CONTACT_US) },
                    onBack = { navController.popBackStack() },
                  )
                }

                // Page 14: Offers & Coupons
                composable(Route.OFFERS) {
                  OffersScreen(
                    offers = offers,
                    storeConfig = storeConfig,
                    onApplyCouponAndGoCart = { code ->
                      viewModel.applyCouponCode(code)
                      navController.navigate(Route.CART) { launchSingleTop = true }
                    },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Page 15: About Us
                composable(Route.ABOUT_US) {
                  AboutUsScreen(
                    storeConfig = storeConfig,
                    publishedPages = publishedPages,
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Page 16: Contact Us
                composable(Route.CONTACT_US) {
                  ContactUsScreen(
                    isSignedIn = isSignedIn,
                    profile = profile,
                    inquiriesState = inquiriesState,
                    storeConfig = storeConfig,
                    onRequireSignIn = {
                      requireAuthAndNavigate(
                        targetRoute = Route.CONTACT_US,
                        reason = "Sign in or sign up to send an inquiry to UrbanEase Support.",
                      )
                    },
                    onSubmitInquiry = viewModel::submitContactInquiry,
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Page 17: Help & Support
                composable(Route.HELP_SUPPORT) {
                  HelpSupportScreen(
                    storeConfig = storeConfig,
                    onOpenFaq = { navController.navigate(Route.FAQ) },
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Page 18: FAQ
                composable(Route.FAQ) {
                  FaqScreen(
                    faqs = faqs,
                    storeConfig = storeConfig,
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                    onOpenAllServices = { navigateTopTab(Route.ALL_SERVICES) },
                    onOpenOffers = { navController.navigate(Route.OFFERS) },
                    onOpenAboutUs = { navController.navigate(Route.ABOUT_US) },
                    onOpenHelpSupport = { navController.navigate(Route.HELP_SUPPORT) },
                    onOpenLegal = { policy -> navController.navigate(Route.legal(policy)) },
                  )
                }

                // Legal Pages
                composable(
                  route = Route.LEGAL,
                  arguments = listOf(navArgument("policyType") { type = NavType.StringType }),
                ) { backStackEntry ->
                  val raw = backStackEntry.arguments?.getString("policyType").orEmpty()
                  val policy = LegalPolicyType.entries.firstOrNull { it.name == raw } ?: LegalPolicyType.PRIVACY
                  LegalPolicyScreen(
                    policyType = policy,
                    onOpenContactUs = { navController.navigate(Route.CONTACT_US) },
                  )
                }

                // Category Manager (Backend CRUD)
                composable(Route.CATEGORY_MANAGER) {
                  CategoryManagerScreen(
                    categoriesState = categoriesState,
                    servicesState = servicesState,
                    onBack = { navController.popBackStack() },
                    onSaveCategory = viewModel::saveCategory,
                    onToggleCategoryActive = viewModel::toggleCategoryActive,
                    onDeleteCategory = viewModel::deleteCategory,
                    onSaveService = { existingId, catId, title, desc, price, duration, featured ->
                      viewModel.saveService(existingId, catId, title, desc, price, duration, featured)
                    },
                    onDeleteService = viewModel::deleteService,
                  )
                }

                // Shopify / WordPress-style Admin Panel
                composable(Route.ADMIN_PANEL) {
                  AdminPanelScreen(
                    adminAuthState = adminAuthState,
                    adminPasscodeError = adminPasscodeError,
                    storeConfig = storeConfig,
                    categories = adminCategories,
                    services = adminServices,
                    offers = adminOffers,
                    cmsPages = adminPages,
                    bookings = adminBookings,
                    inquiries = adminInquiries,
                    customers = adminCustomers,
                    onSetupPasscode = viewModel::setupAdminPasscode,
                    onUnlock = viewModel::unlockAdminWithPasscode,
                    onClearError = viewModel::clearAdminPasscodeError,
                    onChangePassword = viewModel::changeAdminPasscode,
                    onLockPanel = viewModel::lockAdminPanel,
                    onSeedDefaults = { viewModel.seedDefaultStorefrontToBackend(forceOverwrite = false) },
                    onSaveStorefrontConfig = viewModel::saveStorefrontConfig,
                    onSaveCategory = viewModel::saveCategory,
                    onToggleCategoryActive = viewModel::toggleCategoryActive,
                    onDeleteCategory = viewModel::deleteCategory,
                    onSaveService = viewModel::saveService,
                    onToggleServiceActive = viewModel::toggleServiceActiveAdmin,
                    onDeleteService = viewModel::deleteService,
                    onSaveOffer = viewModel::saveOfferAdmin,
                    onDeleteOffer = viewModel::deleteOfferAdmin,
                    onSaveCmsPage = viewModel::saveCmsPageAdmin,
                    onDeleteCmsPage = viewModel::deleteCmsPageAdmin,
                    onUpdateBookingAdmin = viewModel::updateBookingAdmin,
                    onUpdateInquiryAdmin = viewModel::updateInquiryAdmin,
                    onUpdateCustomerCrm = viewModel::updateCustomerCrm,
                  )
                }

                // Settings
                composable(Route.SETTINGS) {
                  SettingsScreen(
                    profileState = profileState,
                    availableCities = storeConfig.enabledCities,
                    currentSignedInEmail = currentUserEmail,
                    onBack = { navController.popBackStack() },
                    onSaveSettings = viewModel::updateProfileSettings,
                    onSignOut = {
                      signOut(credentialManager, scope) {
                        navigateTopTab(Route.HOME)
                      }
                    },
                    onSwitchAccount = {
                      suppressAutoSignIn = true
                      signOut(credentialManager, scope) {
                        viewModel.setPendingPostLoginNavigation(
                          Route.ADMIN_PANEL,
                          "Select your store owner Google account to continue to Admin Panel.",
                        )
                        navController.navigate(Route.AUTH) { launchSingleTop = true }
                      }
                    },
                    onOpenAdminPanel = {
                      navController.navigate(Route.ADMIN_PANEL) { launchSingleTop = true }
                    },
                  )
                }
              }
            }
          }
        }
      }
    }

    if (showCityPicker) {
      CityPickerDialog(
        currentCity = city,
        cities = storeConfig.enabledCities,
        onDismiss = { showCityPicker = false },
        onSelectCity = { chosen ->
          viewModel.updateCity(chosen)
          showCityPicker = false
        },
      )
    }

    if (showAiChatSheet) {
      UrbanEaseAiChatSheet(
        state = aiChatState,
        onSendMessage = viewModel::sendAiMessage,
        onRetry = viewModel::retryLastAiMessage,
        onClearChat = viewModel::clearAiChat,
        onDismissError = viewModel::dismissAiError,
        onDismiss = { showAiChatSheet = false },
      )
    }
  }
}

@Composable
private fun DrawerItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
) {
  NavigationDrawerItem(
    label = { Text(label) },
    selected = selected,
    icon = { Icon(icon, contentDescription = null) },
    onClick = onClick,
    modifier = Modifier.padding(horizontal = 12.dp),
  )
}
