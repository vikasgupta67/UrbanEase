package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CouponOffer
import com.example.data.LegalPolicyType
import com.example.data.MarketplaceCatalogData
import com.example.data.ServiceBooking
import com.example.data.StorefrontConfig
import com.example.data.UserProfile
import com.example.ui.components.MarketplaceFooter
import com.example.ui.components.StatusChip
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

// PAGE 11: My Account
@Composable
fun MyAccountScreen(
  isSignedIn: Boolean,
  profileState: UiState<UserProfile?>,
  bookingsState: UiState<List<ServiceBooking>>,
  onRequireSignIn: () -> Unit,
  onAddSavedAddress: (String) -> Unit,
  onRemoveSavedAddress: (String) -> Unit,
  onOpenBookingDetails: (String) -> Unit,
  onOpenMyBookings: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenServiceListing: () -> Unit,
  onOpenCategoryManager: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenSettings: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val profile = (profileState as? UiState.Success)?.data
  val recentBookings = (bookingsState as? UiState.Success)?.data.orEmpty().take(2)
  val name = if (isSignedIn) profile?.displayName ?: "UrbanEase Member" else "Guest User"
  val initials =
    name
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercase() }
      .ifEmpty { "UE" }

  var showAddAddressDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item { Text(text = "My Account", style = MaterialTheme.typography.headlineMedium) }

    // Profile / Guest Header Card
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(54.dp)
                  .clip(CircleShape)
                  .background(UrbanEaseTokens.extended.primaryLight),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = initials,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(text = name, style = MaterialTheme.typography.titleMedium)
              if (isSignedIn) {
                if (!profile?.email.isNullOrBlank()) {
                  Text(
                    text = profile!!.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (!profile?.phone.isNullOrBlank()) {
                  Text(
                    text = profile!!.phone!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              } else {
                Text(
                  text = "Sign in or sign up to book services, save addresses & track visits.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = profile?.city ?: "Delhi NCR",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
            }
          }
          if (!isSignedIn) {
            Button(
              onClick = onRequireSignIn,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(46.dp).testTag("account_sign_in_button"),
            ) {
              Text("Sign In / Sign Up with Google")
            }
          }
        }
      }
    }

    // Saved Addresses Section (signed in only)
    if (isSignedIn) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = "Saved Addresses", style = MaterialTheme.typography.titleMedium)
              TextButton(onClick = { showAddAddressDialog = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Add")
              }
            }
            val addresses = profile?.savedAddresses.orEmpty()
            if (addresses.isEmpty()) {
              Text(
                text = "No saved addresses yet. Add Home or Office for faster checkout.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              addresses.forEach { addr ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = addr,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  IconButton(onClick = { onRemoveSavedAddress(addr) }, modifier = Modifier.size(32.dp)) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Remove address",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Recent Bookings Preview
    if (isSignedIn && recentBookings.isNotEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = "Recent Bookings", style = MaterialTheme.typography.titleMedium)
              TextButton(onClick = onOpenMyBookings) { Text("View All") }
            }
            recentBookings.forEach { bk ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenBookingDetails(bk.id) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(bk.serviceTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${bk.scheduledDate} • ${bk.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip(bk.statusEnum)
              }
            }
          }
        }
      }
    }

    // Navigation Menu Card
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          AccountOptionRow(Icons.Rounded.LocalOffer, "Offers & Coupons", "Active promo codes & savings", onOpenOffers, "menu_offers")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.HomeRepairService, "Service Listing", "Filter & compare all available services", onOpenServiceListing, "menu_services_directory")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.Tune, "Manage Categories & Services", "Add, edit, or organize service catalog", onOpenCategoryManager, "menu_category_manager")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.EventNote, "My Bookings", "Upcoming, completed & cancelled visits", onOpenMyBookings, "menu_bookings")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.AutoMirrored.Rounded.HelpOutline, "Help & Support", "Guides, troubleshooting & policies", onOpenHelpSupport, "menu_help")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.QuestionAnswer, "FAQ", "Answers to common questions", onOpenFaq, "menu_faq")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.Info, "About Us", "Our story, mission & trust metrics", onOpenAboutUs, "menu_about")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.SupportAgent, "Contact Us", "24/7 support helpline & inquiry form", onOpenContactUs, "menu_contact_us")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          AccountOptionRow(Icons.Rounded.Settings, "Settings", "Profile, city, theme & notification preferences", onOpenSettings, "menu_settings")
        }
      }
    }

    if (isSignedIn) {
      item {
        OutlinedButton(
          onClick = onSignOut,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("menu_sign_out_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text("Sign Out", color = MaterialTheme.colorScheme.primary)
        }
      }
    }
  }

  if (showAddAddressDialog) {
    var draftAddress by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddAddressDialog = false },
      title = { Text("Add Saved Address") },
      text = {
        OutlinedTextField(
          value = draftAddress,
          onValueChange = { draftAddress = it },
          label = { Text("e.g. Home: D-24 Sector 18, Noida") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(onClick = {
          onAddSavedAddress(draftAddress)
          showAddAddressDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showAddAddressDialog = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun AccountOptionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

// PAGE 14: Offers & Coupons
@Composable
fun OffersScreen(
  offers: List<CouponOffer> = MarketplaceCatalogData.offers,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  onApplyCouponAndGoCart: (String) -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val sourceOffers = offers.ifEmpty { MarketplaceCatalogData.offers }
  val activeOffers = remember(sourceOffers) { sourceOffers.filterNot { it.expired } }
  val expiredOffers = remember(sourceOffers) { sourceOffers.filter { it.expired } }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Surface(
        color = UrbanEaseTokens.extended.offerContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, UrbanEaseTokens.extended.offerAccent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Offers & Coupons",
            style = MaterialTheme.typography.headlineSmall,
          )
          Text(
            text = "Apply verified UrbanEase promo codes directly to your service cart.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item { Text(text = "Active Promo Codes", style = MaterialTheme.typography.titleLarge) }

    items(activeOffers, key = { it.code }) { offer ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = UrbanEaseTokens.extended.primaryLight,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = offer.code,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
            Text(
              text = offer.validUntil,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(text = offer.title, style = MaterialTheme.typography.titleMedium)
          Text(
            text = offer.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          offer.terms.forEach { term ->
            Text(
              text = "• $term",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = { onApplyCouponAndGoCart(offer.code) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("apply_offer_${offer.code}"),
          ) {
            Text("Apply Coupon")
          }
        }
      }
    }

    if (expiredOffers.isNotEmpty()) {
      item { Text(text = "Recently Expired", style = MaterialTheme.typography.titleMedium) }
      items(expiredOffers, key = { it.code }) { offer ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(offer.code, style = MaterialTheme.typography.titleSmall)
              Text(offer.validUntil, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(offer.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    item {
      MarketplaceFooter(
        onOpenAllServices = onOpenAllServices,
        onOpenOffers = {},
        onOpenAboutUs = onOpenAboutUs,
        onOpenContactUs = onOpenContactUs,
        onOpenHelpSupport = onOpenHelpSupport,
        onOpenFaq = onOpenFaq,
        onOpenLegal = onOpenLegal,
        storeConfig = storeConfig,
      )
    }
  }
}
