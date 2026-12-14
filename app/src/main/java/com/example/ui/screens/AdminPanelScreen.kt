package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.CategoryGroup
import com.example.data.CategoryIconKey
import com.example.data.CmsPageItem
import com.example.data.ContactInquiry
import com.example.data.DiscountType
import com.example.data.HomeServiceItem
import com.example.data.ServiceBooking
import com.example.data.ServiceCategory
import com.example.data.StorefrontConfig
import com.example.data.StorefrontOffer
import com.example.data.UserProfile
import com.example.ui.components.CategoryEditorDialog
import com.example.ui.components.ServiceEditorDialog
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.AdminAuthState

private enum class AdminWorkspaceTab(val label: String) {
  DASHBOARD("Dashboard"),
  ORDERS("Orders & SRM"),
  CATALOG("Catalog"),
  CRM("CRM"),
  PAGES("Pages & CMS"),
  THEME("Theme & Pay"),
}

@Composable
fun AdminPanelScreen(
  adminAuthState: AdminAuthState,
  adminPasscodeError: String?,
  storeConfig: StorefrontConfig,
  categories: List<ServiceCategory>,
  services: List<HomeServiceItem>,
  offers: List<StorefrontOffer>,
  cmsPages: List<CmsPageItem>,
  bookings: List<ServiceBooking>,
  inquiries: List<ContactInquiry>,
  customers: List<UserProfile>,
  onSetupPasscode: (email: String, pass: String, confirm: String) -> Unit,
  onUnlock: (email: String, pass: String) -> Unit,
  onClearError: () -> Unit,
  onChangePassword: (newPass: String, confirm: String) -> Unit,
  onLockPanel: () -> Unit,
  onSeedDefaults: () -> Unit,
  onSaveStorefrontConfig: (StorefrontConfig) -> Unit,
  onSaveCategory: (
    existingId: String?,
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ) -> Unit,
  onToggleCategoryActive: (String, Boolean) -> Unit,
  onDeleteCategory: (String) -> Unit,
  onSaveService: (
    existingId: String?,
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
    active: Boolean,
  ) -> Unit,
  onToggleServiceActive: (String, Boolean) -> Unit,
  onDeleteService: (String) -> Unit,
  onSaveOffer: (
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
  ) -> Unit,
  onDeleteOffer: (String) -> Unit,
  onSaveCmsPage: (
    existingId: String?,
    slug: String,
    title: String,
    pageType: String,
    categoryLabel: String,
    body: String,
    published: Boolean,
    sortOrder: Long,
  ) -> Unit,
  onDeleteCmsPage: (String) -> Unit,
  onUpdateBookingAdmin: (
    bookingId: String,
    status: BookingStatus,
    paymentStatus: String,
    assignedProName: String,
    assignedProPhone: String?,
    adminNote: String?,
  ) -> Unit,
  onUpdateInquiryAdmin: (inquiryId: String, status: String, adminReply: String?) -> Unit,
  onUpdateCustomerCrm: (targetUserId: String, crmStage: String, crmNotes: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  when (adminAuthState) {
    AdminAuthState.Loading ->
      Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }

    AdminAuthState.NeedsSetup ->
      AdminSetupPasscodeGate(
        errorText = adminPasscodeError,
        onSetup = onSetupPasscode,
        onClearError = onClearError,
        modifier = modifier,
      )

    AdminAuthState.WrongAccount,
    is AdminAuthState.Locked ->
      AdminUnlockGate(
        errorText = adminPasscodeError,
        onUnlock = onUnlock,
        onClearError = onClearError,
        modifier = modifier,
      )

    is AdminAuthState.Unlocked ->
      AdminWorkspace(
        storeConfig = storeConfig,
        categories = categories,
        services = services,
        offers = offers,
        cmsPages = cmsPages,
        bookings = bookings,
        inquiries = inquiries,
        customers = customers,
        onChangePassword = onChangePassword,
        onLockPanel = onLockPanel,
        onSeedDefaults = onSeedDefaults,
        onSaveStorefrontConfig = onSaveStorefrontConfig,
        onSaveCategory = onSaveCategory,
        onToggleCategoryActive = onToggleCategoryActive,
        onDeleteCategory = onDeleteCategory,
        onSaveService = onSaveService,
        onToggleServiceActive = onToggleServiceActive,
        onDeleteService = onDeleteService,
        onSaveOffer = onSaveOffer,
        onDeleteOffer = onDeleteOffer,
        onSaveCmsPage = onSaveCmsPage,
        onDeleteCmsPage = onDeleteCmsPage,
        onUpdateBookingAdmin = onUpdateBookingAdmin,
        onUpdateInquiryAdmin = onUpdateInquiryAdmin,
        onUpdateCustomerCrm = onUpdateCustomerCrm,
        modifier = modifier,
      )
  }
}

@Composable
private fun AdminSetupPasscodeGate(
  errorText: String?,
  onSetup: (String, String, String) -> Unit,
  onClearError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirm by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Admin Panel Setup", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Enter your administrator email ID and create a secure password to manage your store.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = email,
          onValueChange = {
            email = it
            onClearError()
          },
          label = { Text("Email ID") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_setup_email_input"),
        )
        OutlinedTextField(
          value = password,
          onValueChange = {
            password = it
            onClearError()
          },
          label = { Text("Create Password") },
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (showPassword) "Hide password" else "Show password",
              )
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_setup_password_input"),
        )
        OutlinedTextField(
          value = confirm,
          onValueChange = {
            confirm = it
            onClearError()
          },
          label = { Text("Confirm Password") },
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_setup_confirm_input"),
        )
        if (!errorText.isNullOrBlank()) {
          Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Button(
          onClick = { onSetup(email, password, confirm) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_setup_submit_button"),
        ) {
          Text("Login & Activate")
        }
      }
    }
  }
}

@Composable
private fun AdminUnlockGate(
  errorText: String?,
  onUnlock: (String, String) -> Unit,
  onClearError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Admin Login", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Sign in with your administrator email ID and password.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = email,
          onValueChange = {
            email = it
            onClearError()
          },
          label = { Text("Email ID") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_unlock_email_input"),
        )
        OutlinedTextField(
          value = password,
          onValueChange = {
            password = it
            onClearError()
          },
          label = { Text("Password") },
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (showPassword) "Hide password" else "Show password",
              )
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_unlock_password_input"),
        )
        if (!errorText.isNullOrBlank()) {
          Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Button(
          onClick = { onUnlock(email, password) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_unlock_submit_button"),
        ) {
          Text("Login")
        }
      }
    }
  }
}

@Composable
private fun AdminWorkspace(
  storeConfig: StorefrontConfig,
  categories: List<ServiceCategory>,
  services: List<HomeServiceItem>,
  offers: List<StorefrontOffer>,
  cmsPages: List<CmsPageItem>,
  bookings: List<ServiceBooking>,
  inquiries: List<ContactInquiry>,
  customers: List<UserProfile>,
  onChangePassword: (String, String) -> Unit,
  onLockPanel: () -> Unit,
  onSeedDefaults: () -> Unit,
  onSaveStorefrontConfig: (StorefrontConfig) -> Unit,
  onSaveCategory: (
    existingId: String?,
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ) -> Unit,
  onToggleCategoryActive: (String, Boolean) -> Unit,
  onDeleteCategory: (String) -> Unit,
  onSaveService: (
    existingId: String?,
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
    active: Boolean,
  ) -> Unit,
  onToggleServiceActive: (String, Boolean) -> Unit,
  onDeleteService: (String) -> Unit,
  onSaveOffer: (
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
  ) -> Unit,
  onDeleteOffer: (String) -> Unit,
  onSaveCmsPage: (
    existingId: String?,
    slug: String,
    title: String,
    pageType: String,
    categoryLabel: String,
    body: String,
    published: Boolean,
    sortOrder: Long,
  ) -> Unit,
  onDeleteCmsPage: (String) -> Unit,
  onUpdateBookingAdmin: (
    bookingId: String,
    status: BookingStatus,
    paymentStatus: String,
    assignedProName: String,
    assignedProPhone: String?,
    adminNote: String?,
  ) -> Unit,
  onUpdateInquiryAdmin: (inquiryId: String, status: String, adminReply: String?) -> Unit,
  onUpdateCustomerCrm: (targetUserId: String, crmStage: String, crmNotes: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableStateOf(AdminWorkspaceTab.DASHBOARD) }

  var showCatDialog by remember { mutableStateOf(false) }
  var editingCat by remember { mutableStateOf<ServiceCategory?>(null) }
  var deletingCat by remember { mutableStateOf<ServiceCategory?>(null) }

  var showSvcDialog by remember { mutableStateOf(false) }
  var svcInitCatId by remember { mutableStateOf<String?>(null) }
  var editingSvc by remember { mutableStateOf<HomeServiceItem?>(null) }
  var deletingSvc by remember { mutableStateOf<HomeServiceItem?>(null) }

  var showOfferDialog by remember { mutableStateOf(false) }
  var editingOffer by remember { mutableStateOf<StorefrontOffer?>(null) }
  var deletingOffer by remember { mutableStateOf<StorefrontOffer?>(null) }

  var showCmsDialog by remember { mutableStateOf(false) }
  var editingCms by remember { mutableStateOf<CmsPageItem?>(null) }
  var deletingCms by remember { mutableStateOf<CmsPageItem?>(null) }

  var managingBooking by remember { mutableStateOf<ServiceBooking?>(null) }
  var managingInquiry by remember { mutableStateOf<ContactInquiry?>(null) }
  var editingCustomer by remember { mutableStateOf<UserProfile?>(null) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("${storeConfig.brandName} Admin", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
              Surface(color = UrbanEaseTokens.extended.successContainer, shape = RoundedCornerShape(50)) {
                Text(
                  text = "Live Backend",
                  style = MaterialTheme.typography.labelSmall,
                  color = UrbanEaseTokens.extended.success,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "${bookings.size} Orders • ${services.size} Services • ${customers.size} Customers",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onSeedDefaults, contentPadding = PaddingValues(horizontal = 8.dp)) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Sync")
            }
            IconButton(onClick = onLockPanel, modifier = Modifier.testTag("admin_lock_button")) {
              Icon(Icons.Rounded.Lock, contentDescription = "Lock Admin Panel")
            }
          }
        }
        ScrollableTabRow(
          selectedTabIndex = selectedTab.ordinal,
          containerColor = MaterialTheme.colorScheme.surface,
          edgePadding = 12.dp,
        ) {
          AdminWorkspaceTab.entries.forEach { tab ->
            Tab(
              selected = selectedTab == tab,
              onClick = { selectedTab = tab },
              text = { Text(tab.label, maxLines = 1) },
              modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (selectedTab) {
        AdminWorkspaceTab.DASHBOARD ->
          AdminDashboardTab(
            bookings = bookings,
            services = services,
            customers = customers,
            inquiries = inquiries,
            onNavigateOrders = { selectedTab = AdminWorkspaceTab.ORDERS },
            onNavigateCrm = { selectedTab = AdminWorkspaceTab.CRM },
          )

        AdminWorkspaceTab.ORDERS ->
          AdminOrdersSrmTab(
            bookings = bookings,
            onManageBooking = { managingBooking = it },
          )

        AdminWorkspaceTab.CATALOG ->
          AdminCatalogTab(
            categories = categories,
            services = services,
            offers = offers,
            onAddCategory = {
              editingCat = null
              showCatDialog = true
            },
            onEditCategory = {
              editingCat = it
              showCatDialog = true
            },
            onToggleCategoryActive = onToggleCategoryActive,
            onDeleteCategory = { deletingCat = it },
            onAddService = { catId ->
              editingSvc = null
              svcInitCatId = catId
              showSvcDialog = true
            },
            onEditService = {
              editingSvc = it
              svcInitCatId = it.categoryId
              showSvcDialog = true
            },
            onToggleServiceActive = onToggleServiceActive,
            onDeleteService = { deletingSvc = it },
            onAddOffer = {
              editingOffer = null
              showOfferDialog = true
            },
            onEditOffer = {
              editingOffer = it
              showOfferDialog = true
            },
            onDeleteOffer = { deletingOffer = it },
          )

        AdminWorkspaceTab.CRM ->
          AdminCrmTab(
            customers = customers,
            bookings = bookings,
            inquiries = inquiries,
            onEditCustomerCrm = { editingCustomer = it },
            onManageInquiry = { managingInquiry = it },
          )

        AdminWorkspaceTab.PAGES ->
          AdminPagesCmsTab(
            storeConfig = storeConfig,
            cmsPages = cmsPages,
            onSaveStorefrontConfig = onSaveStorefrontConfig,
            onAddCmsPage = {
              editingCms = null
              showCmsDialog = true
            },
            onEditCmsPage = {
              editingCms = it
              showCmsDialog = true
            },
            onToggleCmsPublished = { pg, pub ->
              onSaveCmsPage(pg.id, pg.slug, pg.title, pg.pageType, pg.categoryLabel, pg.body, pub, pg.sortOrder)
            },
            onDeleteCmsPage = { deletingCms = it },
          )

        AdminWorkspaceTab.THEME ->
          AdminThemePayTab(
            storeConfig = storeConfig,
            onSaveStorefrontConfig = onSaveStorefrontConfig,
            onChangeAdminPassword = onChangePassword,
          )
      }
    }
  }

  if (showCatDialog) {
    CategoryEditorDialog(
      initial = editingCat,
      nextSortOrder = (categories.maxOfOrNull { it.sortOrder } ?: -1L) + 1L,
      onDismiss = { showCatDialog = false },
      onSave = { name, desc, iconKey, group, sortOrder, active, featured ->
        onSaveCategory(editingCat?.id, name, desc, iconKey, group, sortOrder, active, featured)
        showCatDialog = false
      },
    )
  }

  if (showSvcDialog) {
    ServiceEditorDialog(
      categories = categories,
      initialCategoryId = svcInitCatId,
      initialService = editingSvc,
      onDismiss = { showSvcDialog = false },
      onSave = { catId, title, desc, price, duration, featured ->
        onSaveService(editingSvc?.id, catId, title, desc, price, duration, featured, editingSvc?.active ?: true)
        showSvcDialog = false
      },
    )
  }

  if (showOfferDialog) {
    AdminOfferEditorDialog(
      initial = editingOffer,
      onDismiss = { showOfferDialog = false },
      onSave = { existingCode, code, title, desc, type, value, maxD, minO, valid, terms, active, expired ->
        onSaveOffer(existingCode, code, title, desc, type, value, maxD, minO, valid, terms, active, expired)
        showOfferDialog = false
      },
    )
  }

  if (showCmsDialog) {
    AdminCmsPageDialog(
      initial = editingCms,
      nextSortOrder = (cmsPages.maxOfOrNull { it.sortOrder } ?: -1L) + 1L,
      onDismiss = { showCmsDialog = false },
      onSave = { id, slug, title, type, cat, body, published, sort ->
        onSaveCmsPage(id, slug, title, type, cat, body, published, sort)
        showCmsDialog = false
      },
    )
  }

  managingBooking?.let { target ->
    AdminBookingManageDialog(
      booking = target,
      onDismiss = { managingBooking = null },
      onSave = { id, st, paySt, pro, phone, note ->
        onUpdateBookingAdmin(id, st, paySt, pro, phone, note)
        managingBooking = null
      },
    )
  }

  managingInquiry?.let { target ->
    AdminInquiryManageDialog(
      inquiry = target,
      onDismiss = { managingInquiry = null },
      onSave = { id, st, reply ->
        onUpdateInquiryAdmin(id, st, reply)
        managingInquiry = null
      },
    )
  }

  editingCustomer?.let { target ->
    AdminCustomerCrmDialog(
      customer = target,
      onDismiss = { editingCustomer = null },
      onSave = { uid, stage, notes ->
        onUpdateCustomerCrm(uid, stage, notes)
        editingCustomer = null
      },
    )
  }

  deletingCat?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingCat = null },
      title = { Text("Delete ${target.name}?") },
      text = { Text("This permanently deletes the category and all services linked to it.") },
      confirmButton = {
        Button(onClick = { onDeleteCategory(target.id); deletingCat = null }) { Text("Delete") }
      },
      dismissButton = { OutlinedButton(onClick = { deletingCat = null }) { Text("Cancel") } },
    )
  }

  deletingSvc?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingSvc = null },
      title = { Text("Delete ${target.title}?") },
      text = { Text("Customers will no longer see this service in the storefront.") },
      confirmButton = {
        Button(onClick = { onDeleteService(target.id); deletingSvc = null }) { Text("Delete") }
      },
      dismissButton = { OutlinedButton(onClick = { deletingSvc = null }) { Text("Cancel") } },
    )
  }

  deletingOffer?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingOffer = null },
      title = { Text("Delete Offer ${target.code}?") },
      text = { Text("Removes this coupon code from checkout and the Offers page.") },
      confirmButton = {
        Button(onClick = { onDeleteOffer(target.code); deletingOffer = null }) { Text("Delete") }
      },
      dismissButton = { OutlinedButton(onClick = { deletingOffer = null }) { Text("Cancel") } },
    )
  }

  deletingCms?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingCms = null },
      title = { Text("Delete Content?") },
      text = { Text("Remove \"${target.title}\" from CMS pages & FAQs.") },
      confirmButton = {
        Button(onClick = { onDeleteCmsPage(target.id); deletingCms = null }) { Text("Delete") }
      },
      dismissButton = { OutlinedButton(onClick = { deletingCms = null }) { Text("Cancel") } },
    )
  }
}
