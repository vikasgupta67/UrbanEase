package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAuthConfig
import com.example.data.AdminPasswordHasher
import com.example.data.AiChatMessage
import com.example.data.AiChatUiState
import com.example.data.BookingStatus
import com.example.data.CategoryGroup
import com.example.data.CategoryIconKey
import com.example.data.CmsPageItem
import com.example.data.ContactInquiry
import com.example.data.CouponOffer
import com.example.data.DarkThemeMode
import com.example.data.DefaultCatalogSeed
import com.example.data.DiscountType
import com.example.data.FaqEntry
import com.example.data.HomeServiceItem
import com.example.data.MarketplaceCatalogData
import com.example.data.ServiceBooking
import com.example.data.ServiceCategory
import com.example.data.StorefrontConfig
import com.example.data.StorefrontOffer
import com.example.data.UrbanEaseAiAssistant
import com.example.data.UrbanEaseRepository
import com.example.data.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

sealed interface AdminAuthState {
  data object WrongAccount : AdminAuthState

  data object Loading : AdminAuthState

  data object NeedsSetup : AdminAuthState

  data class Locked(val adminEmail: String) : AdminAuthState

  data class Unlocked(val adminEmail: String) : AdminAuthState
}

data class CartItem(
  val service: HomeServiceItem,
  val categoryName: String,
  val iconKey: CategoryIconKey = CategoryIconKey.CUSTOM,
  val packageName: String = "Standard Service",
  val unitPrice: Long = service.priceAmount,
  val quantity: Int = 1,
)

data class CartPriceSummary(
  val subtotal: Long = 0L,
  val discount: Long = 0L,
  val taxAndFees: Long = 0L,
  val taxPercent: Long = 5L,
  val finalTotal: Long = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class UrbanEaseViewModel(
  private val repository: UrbanEaseRepository,
  private val aiAssistant: UrbanEaseAiAssistant = UrbanEaseAiAssistant(),
) : ViewModel() {

  private val currentUserIdFlow = MutableStateFlow<String?>(null)
  private val currentUserEmailFlow = MutableStateFlow<String?>(null)
  private val isAdminAccountFlow = MutableStateFlow(false)
  private val _adminSessionUnlocked = MutableStateFlow(false)
  private val _adminPasscodeError = MutableStateFlow<String?>(null)
  val adminPasscodeError: StateFlow<String?> = _adminPasscodeError.asStateFlow()

  private var initializedUid: String? = null

  private val _guestCity = MutableStateFlow("Delhi NCR")
  val guestCity: StateFlow<String> = _guestCity.asStateFlow()

  private val _preferredDate = MutableStateFlow(DefaultCatalogSeed.visitDates.first())
  val preferredDate: StateFlow<String> = _preferredDate.asStateFlow()

  private val _preferredTimeSlot = MutableStateFlow(DefaultCatalogSeed.timeSlots.first())
  val preferredTimeSlot: StateFlow<String> = _preferredTimeSlot.asStateFlow()

  private val _pendingPostLoginRoute = MutableStateFlow<String?>(null)
  val pendingPostLoginRoute: StateFlow<String?> = _pendingPostLoginRoute.asStateFlow()

  private val _pendingAuthMessage = MutableStateFlow<String?>(null)
  val pendingAuthMessage: StateFlow<String?> = _pendingAuthMessage.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedGroup = MutableStateFlow<CategoryGroup?>(null)
  val selectedGroup: StateFlow<CategoryGroup?> = _selectedGroup.asStateFlow()

  private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
  val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

  private val _appliedCoupon = MutableStateFlow<CouponOffer?>(null)
  val appliedCoupon: StateFlow<CouponOffer?> = _appliedCoupon.asStateFlow()

  private val _recentlyViewedIds = MutableStateFlow<List<String>>(emptyList())
  val recentlyViewedIds: StateFlow<List<String>> = _recentlyViewedIds.asStateFlow()

  private val _lastConfirmedBookings = MutableStateFlow<List<ServiceBooking>>(emptyList())
  val lastConfirmedBookings: StateFlow<List<ServiceBooking>> = _lastConfirmedBookings.asStateFlow()

  private val _aiChatState = MutableStateFlow(AiChatUiState())
  val aiChatState: StateFlow<AiChatUiState> = _aiChatState.asStateFlow()

  private var aiMessageCounter = 0L

  private val _feedbackEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackEvents = _feedbackEvents.asSharedFlow()

  fun setAuthenticatedUser(user: FirebaseUser?) {
    val nextUid = user?.uid
    val prevUid = currentUserIdFlow.value
    currentUserEmailFlow.value =
      user?.email?.takeIf { it.isNotBlank() }
        ?: user?.providerData?.firstNotNullOfOrNull { it.email?.takeIf(String::isNotBlank) }
    val isAdmin = repository.isAdminUser(user)
    isAdminAccountFlow.value = isAdmin
    if (!isAdmin) {
      _adminSessionUnlocked.value = false
      _adminPasscodeError.value = null
    }
    if (prevUid != nextUid) {
      if (prevUid != null && nextUid != prevUid) {
        _lastConfirmedBookings.value = emptyList()
      }
      currentUserIdFlow.value = nextUid
    }
    if (user != null && initializedUid != user.uid) {
      initializedUid = user.uid
      viewModelScope.launch {
        repository.ensureUserInitialized(user).onFailure { err ->
          Log.w(TAG, "Initial seed failed", err)
          _feedbackEvents.tryEmit(err.localizedMessage ?: "Failed to sync catalog")
        }
      }
    } else if (user == null) {
      initializedUid = null
    }
  }

  private fun <T> Flow<T>.toUiStateFlow(
    label: String,
    initial: UiState<T> = UiState.Loading,
  ): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load $label"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = initial,
      )

  // --- Global Public Storefront State ---

  val storefrontConfigState: StateFlow<StorefrontConfig> =
    repository
      .observeStorefrontConfig()
      .map { it ?: StorefrontConfig() }
      .catch { error ->
        Log.w(TAG, "Storefront fallback used", error)
        emit(StorefrontConfig())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StorefrontConfig(),
      )

  val categoriesState: StateFlow<UiState<List<ServiceCategory>>> =
    repository
      .observeGlobalCategories()
      .map { list -> if (list.isEmpty()) DefaultCatalogSeed.seedCategoryModels() else list }
      .catch { error ->
        Log.w(TAG, "Global categories fallback used", error)
        emit(DefaultCatalogSeed.seedCategoryModels())
      }
      .toUiStateFlow("categories", UiState.Success(DefaultCatalogSeed.seedCategoryModels()))

  val servicesState: StateFlow<UiState<List<HomeServiceItem>>> =
    repository
      .observeGlobalServices()
      .map { list -> if (list.isEmpty()) DefaultCatalogSeed.seedServiceModels() else list }
      .catch { error ->
        Log.w(TAG, "Global services fallback used", error)
        emit(DefaultCatalogSeed.seedServiceModels())
      }
      .toUiStateFlow("services", UiState.Success(DefaultCatalogSeed.seedServiceModels()))

  val offersState: StateFlow<List<CouponOffer>> =
    repository
      .observeGlobalOffers()
      .map { list ->
        if (list.isEmpty()) MarketplaceCatalogData.offers else list.map { it.toCouponOffer() }
      }
      .catch { error ->
        Log.w(TAG, "Global offers fallback used", error)
        emit(MarketplaceCatalogData.offers)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MarketplaceCatalogData.offers,
      )

  val cmsPagesState: StateFlow<List<CmsPageItem>> =
    repository
      .observeGlobalPages()
      .catch { error ->
        Log.w(TAG, "Global CMS pages fallback used", error)
        emit(DefaultCatalogSeed.seedCmsPages())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val faqsState: StateFlow<List<FaqEntry>> =
    cmsPagesState
      .map { pages ->
        val customFaqs = pages.filter { it.pageType == "FAQ" && it.published }.map { it.toFaqEntry() }
        if (customFaqs.isEmpty()) MarketplaceCatalogData.faqs else customFaqs
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MarketplaceCatalogData.faqs,
      )

  val publishedInfoPagesState: StateFlow<List<CmsPageItem>> =
    cmsPagesState
      .map { pages -> pages.filter { it.pageType == "PAGE" && it.published } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  // --- Signed-In User State ---

  val profileState: StateFlow<UiState<UserProfile?>> =
    currentUserIdFlow
      .flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else repository.observeProfile(uid)
      }
      .toUiStateFlow("profile", UiState.Success(null))

  val bookingsState: StateFlow<UiState<List<ServiceBooking>>> =
    currentUserIdFlow
      .flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeBookings(uid)
      }
      .toUiStateFlow("bookings", UiState.Success(emptyList()))

  val inquiriesState: StateFlow<UiState<List<ContactInquiry>>> =
    currentUserIdFlow
      .flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeInquiries(uid)
      }
      .toUiStateFlow("inquiries", UiState.Success(emptyList()))

  // --- Admin Auth & Live Backend Collections ---

  private sealed interface AdminDocLoad {
    data object Loading : AdminDocLoad
    data class Loaded(val config: AdminAuthConfig?) : AdminDocLoad
  }

  private val adminAuthDocFlow: StateFlow<AdminDocLoad> =
    isAdminAccountFlow
      .flatMapLatest { isAdmin ->
        if (!isAdmin) flowOf(AdminDocLoad.Loaded(null))
        else repository.observeAdminAuth().map<AdminAuthConfig?, AdminDocLoad> { AdminDocLoad.Loaded(it) }
          .catch { err ->
            Log.w(TAG, "Error loading admin auth doc", err)
            emit(AdminDocLoad.Loaded(null))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AdminDocLoad.Loading,
      )

  val adminAuthState: StateFlow<AdminAuthState> =
    combine(isAdminAccountFlow, adminAuthDocFlow, _adminSessionUnlocked) { isAdmin, docLoad, unlocked ->
      when {
        !isAdmin -> AdminAuthState.WrongAccount
        docLoad is AdminDocLoad.Loading -> AdminAuthState.Loading
        docLoad is AdminDocLoad.Loaded && docLoad.config == null -> AdminAuthState.NeedsSetup
        docLoad is AdminDocLoad.Loaded && docLoad.config != null ->
          if (unlocked) AdminAuthState.Unlocked(docLoad.config.adminEmail)
          else AdminAuthState.Locked(docLoad.config.adminEmail)
        else -> AdminAuthState.WrongAccount
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = AdminAuthState.WrongAccount,
    )

  private val adminActiveFlow: Flow<Boolean> =
    combine(isAdminAccountFlow, _adminSessionUnlocked) { isAdmin, unlocked -> isAdmin && unlocked }

  val adminCategoriesState: StateFlow<List<ServiceCategory>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllCategoriesAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminServicesState: StateFlow<List<HomeServiceItem>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllServicesAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminOffersState: StateFlow<List<StorefrontOffer>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllOffersAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminPagesState: StateFlow<List<CmsPageItem>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllPagesAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminBookingsState: StateFlow<List<ServiceBooking>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllBookingsAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminInquiriesState: StateFlow<List<ContactInquiry>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllInquiriesAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  val adminCustomersState: StateFlow<List<UserProfile>> =
    adminActiveFlow
      .flatMapLatest { active -> if (!active) flowOf(emptyList()) else repository.observeAllCustomersAdmin() }
      .catch { emit(emptyList()) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

  fun setupAdminPasscode(emailInput: String, newPasscode: String, confirmPasscode: String) {
    val cleanEmail = emailInput.trim()
    when {
      cleanEmail.isBlank() -> {
        _adminPasscodeError.value = "Please enter your admin email ID"
      }
      !cleanEmail.equals(AdminAuthConfig.ADMIN_EMAIL, ignoreCase = true) -> {
        _adminPasscodeError.value = "Invalid admin email ID"
      }
      newPasscode.length < 6 -> {
        _adminPasscodeError.value = "Password must be at least 6 characters"
      }
      newPasscode != confirmPasscode -> {
        _adminPasscodeError.value = "Passwords do not match"
      }
      else -> {
        _adminPasscodeError.value = null
        viewModelScope.launch {
          repository
            .setupOrUpdateAdminPasscode(newPasscode)
            .onSuccess {
              repository.seedGlobalStorefrontDefaults(forceOverwrite = false)
              _adminSessionUnlocked.value = true
              _feedbackEvents.tryEmit("Admin Panel unlocked & backend synced")
            }
            .onFailure { err ->
              _adminPasscodeError.value = err.localizedMessage ?: "Could not configure admin password"
            }
        }
      }
    }
  }

  fun unlockAdminWithPasscode(emailInput: String, passcodeInput: String) {
    val cleanEmail = emailInput.trim()
    if (cleanEmail.isBlank() || passcodeInput.isBlank()) {
      _adminPasscodeError.value = "Enter both admin email ID and password"
      return
    }
    if (!cleanEmail.equals(AdminAuthConfig.ADMIN_EMAIL, ignoreCase = true)) {
      _adminPasscodeError.value = "Invalid admin email ID or password"
      return
    }
    if (!isAdminAccountFlow.value) {
      val activeEmail = currentUserEmailFlow.value
      _adminPasscodeError.value =
        if (activeEmail.isNullOrBlank()) {
          "No active app session. Sign in from Account or Settings with your store owner Google account first."
        } else {
          "Currently signed in as $activeEmail. Use Switch Account in Settings to sign in with your store owner Google account, then unlock Admin Panel."
        }
      return
    }
    val doc = (adminAuthDocFlow.value as? AdminDocLoad.Loaded)?.config
    if (doc == null) {
      _adminPasscodeError.value = "Admin password not configured yet"
      return
    }
    if (AdminPasswordHasher.verifyPasscode(passcodeInput, doc.passcodeSalt, doc.passcodeHash)) {
      _adminPasscodeError.value = null
      _adminSessionUnlocked.value = true
      viewModelScope.launch {
        repository.seedGlobalStorefrontDefaults(forceOverwrite = false)
      }
    } else {
      _adminPasscodeError.value = "Invalid admin email ID or password"
    }
  }

  fun clearAdminPasscodeError() {
    _adminPasscodeError.value = null
  }

  fun changeAdminPasscode(newPasscode: String, confirmPasscode: String) {
    if (newPasscode.length < 6) {
      _feedbackEvents.tryEmit("New password must be at least 6 characters")
      return
    }
    if (newPasscode != confirmPasscode) {
      _feedbackEvents.tryEmit("Passwords do not match")
      return
    }
    viewModelScope.launch {
      repository
        .setupOrUpdateAdminPasscode(newPasscode)
        .onSuccess { _feedbackEvents.tryEmit("Admin password updated") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update password") }
    }
  }

  fun lockAdminPanel() {
    _adminSessionUnlocked.value = false
    _adminPasscodeError.value = null
  }

  fun saveStorefrontConfig(config: StorefrontConfig) {
    viewModelScope.launch {
      repository
        .saveStorefrontConfig(config)
        .onSuccess { _feedbackEvents.tryEmit("Storefront changes published live") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to save storefront settings") }
    }
  }

  fun seedDefaultStorefrontToBackend(forceOverwrite: Boolean = false) {
    viewModelScope.launch {
      repository
        .seedGlobalStorefrontDefaults(forceOverwrite = forceOverwrite)
        .onSuccess { _feedbackEvents.tryEmit("Storefront catalog & defaults synced to database") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not seed defaults") }
    }
  }

  // --- Storefront Customer Actions ---

  fun setSchedulePreference(date: String, timeSlot: String) {
    _preferredDate.value = date
    _preferredTimeSlot.value = timeSlot
  }

  fun setPendingPostLoginNavigation(route: String?, reasonMessage: String? = null) {
    _pendingPostLoginRoute.value = route
    _pendingAuthMessage.value = reasonMessage
  }

  fun clearPendingPostLoginNavigation() {
    _pendingPostLoginRoute.value = null
    _pendingAuthMessage.value = null
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSelectedGroup(group: CategoryGroup?) {
    _selectedGroup.value = group
  }

  fun markServiceViewed(serviceId: String) {
    _recentlyViewedIds.update { prev ->
      (listOf(serviceId) + prev.filterNot { it == serviceId }).take(6)
    }
  }

  fun addToCart(
    service: HomeServiceItem,
    categoryName: String,
    iconKey: CategoryIconKey = CategoryIconKey.CUSTOM,
    packageName: String = "Standard Service",
    unitPrice: Long = service.priceAmount,
  ) {
    _cartItems.update { items ->
      val idx = items.indexOfFirst { it.service.id == service.id && it.packageName == packageName }
      if (idx >= 0) {
        items.toMutableList().apply {
          this[idx] = this[idx].copy(quantity = (this[idx].quantity + 1).coerceAtMost(10))
        }
      } else {
        items +
          CartItem(
            service = service,
            categoryName = categoryName,
            iconKey = iconKey,
            packageName = packageName,
            unitPrice = unitPrice,
            quantity = 1,
          )
      }
    }
    _feedbackEvents.tryEmit("Added ${service.title} to cart")
  }

  fun updateCartQuantity(serviceId: String, packageName: String, delta: Int) {
    _cartItems.update { items ->
      items.mapNotNull { item ->
        if (item.service.id != serviceId || item.packageName != packageName) item
        else {
          val next = item.quantity + delta
          if (next <= 0) null else item.copy(quantity = next.coerceAtMost(10))
        }
      }
    }
  }

  fun removeFromCart(serviceId: String, packageName: String) {
    _cartItems.update { items ->
      items.filterNot { it.service.id == serviceId && it.packageName == packageName }
    }
  }

  fun clearCart() {
    _cartItems.value = emptyList()
    _appliedCoupon.value = null
  }

  fun computeCartSummary(
    items: List<CartItem> = _cartItems.value,
    coupon: CouponOffer? = _appliedCoupon.value,
    taxPercent: Long = storefrontConfigState.value.taxPercent,
  ): CartPriceSummary {
    val safeTaxPct = taxPercent.coerceIn(0L, 30L)
    val subtotal = items.sumOf { it.unitPrice * it.quantity }
    val discount = coupon?.computeDiscount(subtotal) ?: 0L
    val discounted = (subtotal - discount).coerceAtLeast(0L)
    val taxes = (discounted * safeTaxPct) / 100L
    return CartPriceSummary(
      subtotal = subtotal,
      discount = discount,
      taxAndFees = taxes,
      taxPercent = safeTaxPct,
      finalTotal = discounted + taxes,
    )
  }

  fun applyCouponCode(rawCode: String): Boolean {
    val liveOffers = offersState.value
    val offer =
      liveOffers.firstOrNull { it.code.equals(rawCode.trim(), ignoreCase = true) }
        ?: MarketplaceCatalogData.findCoupon(rawCode)
    return when {
      offer == null -> {
        _feedbackEvents.tryEmit("Coupon code \"$rawCode\" not found")
        false
      }
      offer.expired -> {
        _feedbackEvents.tryEmit("Coupon ${offer.code} has expired")
        false
      }
      else -> {
        _appliedCoupon.value = offer
        val subtotal = _cartItems.value.sumOf { it.unitPrice * it.quantity }
        if (subtotal in 1 until offer.minOrderAmount) {
          _feedbackEvents.tryEmit(
            "Coupon ${offer.code} selected (add ₹${offer.minOrderAmount - subtotal} more to unlock)"
          )
        } else {
          _feedbackEvents.tryEmit("Coupon ${offer.code} applied!")
        }
        true
      }
    }
  }

  fun removeCoupon() {
    _appliedCoupon.value = null
  }

  fun checkoutCart(
    customerName: String,
    customerEmail: String,
    customerPhone: String,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
    paymentMethod: String,
    notes: String?,
    onConfirmed: () -> Unit,
  ) {
    val snapshot = _cartItems.value
    if (snapshot.isEmpty()) return
    val coupon = _appliedCoupon.value
    val taxPct = storefrontConfigState.value.taxPercent.coerceIn(0L, 30L)
    val summary = computeCartSummary(snapshot, coupon, taxPct)
    val totalSubtotal = summary.subtotal.coerceAtLeast(1L)

    viewModelScope.launch {
      val created = mutableListOf<ServiceBooking>()
      var firstError: String? = null
      snapshot.forEachIndexed { index, entry ->
        val itemSub = entry.unitPrice * entry.quantity
        val itemDiscount =
          if (index == snapshot.lastIndex) {
            (summary.discount - created.sumOf { it.discountAmount }).coerceAtLeast(0L)
          } else {
            (summary.discount * itemSub) / totalSubtotal
          }
        val netItem = (itemSub - itemDiscount).coerceAtLeast(0L)
        val itemTax = (netItem * taxPct) / 100L
        val itemFinal = netItem + itemTax
        val pkgNote =
          buildString {
            if (entry.packageName != "Standard Service") append(entry.packageName)
            if (!notes.isNullOrBlank()) {
              if (isNotEmpty()) append(" • ")
              append(notes.trim())
            }
          }.ifBlank { null }

        val res =
          repository.createBooking(
            service = entry.service,
            categoryName = entry.categoryName,
            unitPrice = entry.unitPrice,
            quantity = entry.quantity,
            scheduledDate = scheduledDate,
            timeSlot = timeSlot,
            address = address,
            addressType = addressType,
            paymentMethod = paymentMethod,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone,
            couponCode = coupon?.code?.takeIf { itemDiscount > 0L },
            discountAmount = itemDiscount,
            taxAmount = itemTax,
            finalTotal = itemFinal,
            notes = pkgNote,
          )
        res.onSuccess { created.add(it) }
          .onFailure { if (firstError == null) firstError = it.localizedMessage }
      }
      if (created.isNotEmpty()) {
        _lastConfirmedBookings.value = created
        _cartItems.value = emptyList()
        _appliedCoupon.value = null
        onConfirmed()
      } else {
        _feedbackEvents.tryEmit(firstError ?: "Checkout failed")
      }
    }
  }

  fun updateCity(city: String) {
    _guestCity.value = city
    if (currentUserIdFlow.value.isNullOrBlank()) {
      _feedbackEvents.tryEmit("Location updated to $city")
      return
    }
    val profile = (profileState.value as? UiState.Success)?.data ?: return
    viewModelScope.launch {
      val res =
        repository.updateProfileSettings(
          displayName = profile.displayName,
          city = city,
          address = profile.address,
          phone = profile.phone,
          notificationsEnabled = profile.notificationsEnabled,
          darkThemeMode = profile.themeModeEnum,
        )
      res.onSuccess { _feedbackEvents.tryEmit("Location updated to $city") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update city") }
    }
  }

  fun updateProfileSettings(
    displayName: String,
    city: String,
    address: String?,
    phone: String?,
    notificationsEnabled: Boolean,
    darkThemeMode: DarkThemeMode,
  ) {
    viewModelScope.launch {
      val res =
        repository.updateProfileSettings(
          displayName = displayName,
          city = city,
          address = address,
          phone = phone,
          notificationsEnabled = notificationsEnabled,
          darkThemeMode = darkThemeMode,
        )
      res.onSuccess { _feedbackEvents.tryEmit("Settings saved") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not save settings") }
    }
  }

  fun addSavedAddress(newAddress: String) {
    val clean = newAddress.trim().take(200)
    if (clean.length < 4) {
      _feedbackEvents.tryEmit("Address must be at least 4 characters")
      return
    }
    val profile = (profileState.value as? UiState.Success)?.data
    val current = profile?.savedAddresses.orEmpty()
    val updated = (listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) }).take(5)
    viewModelScope.launch {
      repository
        .updateSavedAddresses(updated, clean)
        .onSuccess { _feedbackEvents.tryEmit("Address saved") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not save address") }
    }
  }

  fun removeSavedAddress(address: String) {
    val profile = (profileState.value as? UiState.Success)?.data ?: return
    val updated = profile.savedAddresses.filterNot { it == address }
    viewModelScope.launch {
      repository
        .updateSavedAddresses(updated, updated.firstOrNull())
        .onSuccess { _feedbackEvents.tryEmit("Address removed") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not remove address") }
    }
  }

  // --- Catalog, Offer, CMS, SRM & CRM Admin Mutations ---

  fun saveCategory(
    existingId: String?,
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ) {
    viewModelScope.launch {
      val res =
        repository.saveCategory(
          existingId = existingId,
          name = name,
          shortDescription = shortDescription,
          iconKey = iconKey,
          group = group,
          sortOrder = sortOrder,
          active = active,
          featured = featured,
        )
      res.onSuccess {
          _feedbackEvents.tryEmit(
            if (existingId == null) "Category added" else "Category updated"
          )
        }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to save category") }
    }
  }

  fun toggleCategoryActive(categoryId: String, active: Boolean) {
    viewModelScope.launch {
      repository
        .toggleCategoryActive(categoryId, active)
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update category") }
    }
  }

  fun deleteCategory(categoryId: String) {
    viewModelScope.launch {
      repository
        .deleteCategory(categoryId)
        .onSuccess { _feedbackEvents.tryEmit("Category removed") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to delete category") }
    }
  }

  fun saveService(
    existingId: String?,
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
    active: Boolean = true,
  ) {
    viewModelScope.launch {
      val res =
        repository.saveService(
          existingId = existingId,
          categoryId = categoryId,
          title = title,
          shortDescription = shortDescription,
          priceAmount = priceAmount,
          durationMinutes = durationMinutes,
          featured = featured,
          active = active,
        )
      res.onSuccess {
          _feedbackEvents.tryEmit(if (existingId == null) "Service added" else "Service updated")
        }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to save service") }
    }
  }

  fun toggleServiceActiveAdmin(serviceId: String, active: Boolean) {
    viewModelScope.launch {
      repository
        .toggleServiceActiveAdmin(serviceId, active)
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update service") }
    }
  }

  fun deleteService(serviceId: String) {
    viewModelScope.launch {
      repository
        .deleteService(serviceId)
        .onSuccess { _feedbackEvents.tryEmit("Service removed") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to delete service") }
    }
  }

  fun saveOfferAdmin(
    existingCode: String?,
    code: String,
    title: String,
    description: String,
    discountType: DiscountType,
    discountValue: Long,
    maxDiscount: Long,
    minOrderAmount: Long,
    validUntil: String,
    terms: List<String>,
    active: Boolean,
    expired: Boolean,
  ) {
    viewModelScope.launch {
      repository
        .saveOfferAdmin(
          existingCode = existingCode,
          code = code,
          title = title,
          description = description,
          discountType = discountType,
          discountValue = discountValue,
          maxDiscount = maxDiscount,
          minOrderAmount = minOrderAmount,
          validUntil = validUntil,
          terms = terms,
          active = active,
          expired = expired,
        )
        .onSuccess { _feedbackEvents.tryEmit("Offer saved") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to save offer") }
    }
  }

  fun deleteOfferAdmin(offerCode: String) {
    viewModelScope.launch {
      repository
        .deleteOfferAdmin(offerCode)
        .onSuccess { _feedbackEvents.tryEmit("Offer deleted") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to delete offer") }
    }
  }

  fun saveCmsPageAdmin(
    existingId: String?,
    slug: String,
    title: String,
    pageType: String,
    categoryLabel: String,
    body: String,
    published: Boolean,
    sortOrder: Long,
  ) {
    viewModelScope.launch {
      repository
        .saveCmsPageAdmin(
          existingId = existingId,
          slug = slug,
          title = title,
          pageType = pageType,
          categoryLabel = categoryLabel,
          body = body,
          published = published,
          sortOrder = sortOrder,
        )
        .onSuccess { _feedbackEvents.tryEmit("Content saved") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to save content") }
    }
  }

  fun deleteCmsPageAdmin(pageId: String) {
    viewModelScope.launch {
      repository
        .deleteCmsPageAdmin(pageId)
        .onSuccess { _feedbackEvents.tryEmit("Content deleted") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to delete content") }
    }
  }

  fun updateBookingStatus(
    bookingId: String,
    status: BookingStatus,
    currentPaymentStatus: String,
  ) {
    viewModelScope.launch {
      repository
        .updateBookingStatus(bookingId, status, currentPaymentStatus)
        .onSuccess { _feedbackEvents.tryEmit("Booking marked ${status.label}") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not update booking") }
    }
  }

  fun updateBookingAdmin(
    bookingId: String,
    status: BookingStatus,
    paymentStatus: String,
    assignedProName: String,
    assignedProPhone: String?,
    adminNote: String?,
  ) {
    viewModelScope.launch {
      repository
        .updateBookingAdmin(
          bookingId = bookingId,
          status = status,
          paymentStatus = paymentStatus,
          assignedProName = assignedProName,
          assignedProPhone = assignedProPhone,
          adminNote = adminNote,
        )
        .onSuccess { _feedbackEvents.tryEmit("Order $bookingId updated") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not update order") }
    }
  }

  fun rescheduleBooking(
    bookingId: String,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
  ) {
    viewModelScope.launch {
      repository
        .rescheduleBooking(bookingId, scheduledDate, timeSlot, address, addressType)
        .onSuccess { _feedbackEvents.tryEmit("Booking rescheduled to $scheduledDate • $timeSlot") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not reschedule booking") }
    }
  }

  fun submitBookingReview(bookingId: String, rating: Double, reviewText: String) {
    viewModelScope.launch {
      repository
        .submitBookingReview(bookingId, rating, reviewText)
        .onSuccess { _feedbackEvents.tryEmit("Thank you for rating your service!") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Could not submit review") }
    }
  }

  fun submitContactInquiry(
    senderName: String?,
    senderEmail: String?,
    subject: String,
    topic: String,
    message: String,
    contactPhone: String?,
  ) {
    viewModelScope.launch {
      repository
        .submitContactInquiry(senderName, senderEmail, subject, topic, message, contactPhone)
        .onSuccess { _feedbackEvents.tryEmit("Inquiry sent! Our team will reach out shortly.") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to submit inquiry") }
    }
  }

  fun updateInquiryAdmin(inquiryId: String, status: String, adminReply: String?) {
    viewModelScope.launch {
      repository
        .updateInquiryAdmin(inquiryId, status, adminReply)
        .onSuccess { _feedbackEvents.tryEmit("Support ticket updated") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update ticket") }
    }
  }

  fun updateCustomerCrm(targetUserId: String, crmStage: String, crmNotes: String?) {
    viewModelScope.launch {
      repository
        .updateCustomerCrm(targetUserId, crmStage, crmNotes)
        .onSuccess { _feedbackEvents.tryEmit("Customer CRM updated") }
        .onFailure { _feedbackEvents.tryEmit(it.localizedMessage ?: "Failed to update CRM") }
    }
  }

  // --- AI Chatbot ---

  fun sendAiMessage(rawPrompt: String) {
    val cleanPrompt = rawPrompt.trim()
    if (cleanPrompt.isBlank() || _aiChatState.value.isStreaming) return

    val priorMessages = _aiChatState.value.messages
    val alreadyHasUserTail =
      priorMessages.lastOrNull()?.let { it.isUser && it.text == cleanPrompt } == true
    val historyForModel = if (alreadyHasUserTail) priorMessages.dropLast(1) else priorMessages
    val updatedMessages =
      if (alreadyHasUserTail) priorMessages
      else priorMessages + AiChatMessage(id = "user_${++aiMessageCounter}", isUser = true, text = cleanPrompt)

    _aiChatState.value =
      AiChatUiState(
        messages = updatedMessages,
        isStreaming = true,
        streamingText = "",
        errorMessage = null,
        lastFailedPrompt = null,
      )

    val activeCity =
      (profileState.value as? UiState.Success)?.data?.city ?: _guestCity.value
    val activeCategories =
      (categoriesState.value as? UiState.Success)?.data ?: DefaultCatalogSeed.seedCategoryModels()
    val activeServices =
      (servicesState.value as? UiState.Success)?.data ?: DefaultCatalogSeed.seedServiceModels()

    viewModelScope.launch {
      try {
        val replyText =
          aiAssistant.streamReply(
            history = historyForModel,
            userMessage = cleanPrompt,
            activeCity = activeCity,
            categories = activeCategories,
            services = activeServices,
            onStreamReset = {
              _aiChatState.update { it.copy(streamingText = "") }
            },
            onChunk = { partial ->
              _aiChatState.update { it.copy(streamingText = partial) }
            },
          )

        if (replyText.isNotBlank()) {
          _aiChatState.update { state ->
            state.copy(
              messages =
                state.messages +
                  AiChatMessage(id = "ai_${++aiMessageCounter}", isUser = false, text = replyText),
              isStreaming = false,
              streamingText = "",
              errorMessage = null,
              lastFailedPrompt = null,
            )
          }
        } else {
          _aiChatState.update { state ->
            state.copy(
              isStreaming = false,
              streamingText = "",
              errorMessage = "Assistant returned an empty response. Please try again.",
              lastFailedPrompt = cleanPrompt,
            )
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "UrbanEase AI request timed out", e)
        _aiChatState.update { state ->
          state.copy(
            isStreaming = false,
            streamingText = "",
            errorMessage = "Assistant timed out while responding. Please tap Retry.",
            lastFailedPrompt = cleanPrompt,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "UrbanEase AI request failed", e)
        _aiChatState.update { state ->
          state.copy(
            isStreaming = false,
            streamingText = "",
            errorMessage = e.localizedMessage ?: "Unable to reach UrbanEase Assistant.",
            lastFailedPrompt = cleanPrompt,
          )
        }
      }
    }
  }

  fun retryLastAiMessage() {
    val failed = _aiChatState.value.lastFailedPrompt ?: return
    sendAiMessage(failed)
  }

  fun dismissAiError() {
    _aiChatState.update { it.copy(errorMessage = null) }
  }

  fun clearAiChat() {
    if (_aiChatState.value.isStreaming) return
    _aiChatState.value = AiChatUiState()
  }

  private companion object {
    const val TAG = "UrbanEaseVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
