package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.CategoryIconKey
import com.example.data.DefaultCatalogSeed
import com.example.data.HomeServiceItem
import com.example.data.ServiceBooking
import com.example.data.ServiceCategory
import com.example.data.UserProfile
import com.example.ui.components.InvoiceDeliveryButtons
import com.example.ui.components.StatusChip
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

// PAGE 12: My Bookings
@Composable
fun BookingsScreen(
  isSignedIn: Boolean,
  bookingsState: UiState<List<ServiceBooking>>,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onRequireSignIn: () -> Unit,
  onViewDetails: (String) -> Unit,
  onBookAgain: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onBrowseServices: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabLabels = remember { listOf("Upcoming", "Completed", "Cancelled") }
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
  val services = (servicesState as? UiState.Success)?.data.orEmpty()
  val serviceMap = remember(services) { services.associateBy { it.id } }
  val categoryMap = remember(categories) { categories.associateBy { it.id } }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
      Text(text = "My Bookings", style = MaterialTheme.typography.headlineMedium)
      Text(
        text = "Manage upcoming visits, invoices & past services",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (!isSignedIn) {
      Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.EventNote,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp),
            )
            Text(text = "Sign in to view your bookings", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "Sign in or sign up with Google to track scheduled pros, reschedule visits, or view invoices.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
              onClick = onRequireSignIn,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(46.dp).testTag("bookings_sign_in_button"),
            ) {
              Text("Sign In / Sign Up")
            }
            OutlinedButton(
              onClick = onBrowseServices,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
              Text("Explore Services")
            }
          }
        }
      }
      return
    }

    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
    ) {
      tabLabels.forEachIndexed { idx, label ->
        Tab(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          text = { Text(label) },
        )
      }
    }

    when (bookingsState) {
      is UiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }
      is UiState.Error -> {
        Box(modifier = Modifier.padding(16.dp)) {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
          ) {
            Text(
              text = bookingsState.message,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      }
      is UiState.Success -> {
        val filtered =
          remember(bookingsState.data, selectedTab) {
            when (selectedTab) {
              0 ->
                bookingsState.data.filter {
                  it.statusEnum == BookingStatus.SCHEDULED ||
                    it.statusEnum == BookingStatus.CONFIRMED
                }
              1 -> bookingsState.data.filter { it.statusEnum == BookingStatus.COMPLETED }
              else -> bookingsState.data.filter { it.statusEnum == BookingStatus.CANCELLED }
            }
          }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (filtered.isEmpty()) {
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(28.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.EventNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                  )
                  Text(
                    text = "No ${tabLabels[selectedTab].lowercase()} bookings",
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Text(
                    text = "Book verified plumbers, electricians, painters, or salon therapists anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Button(onClick = onBrowseServices, modifier = Modifier.testTag("empty_browse_button")) {
                    Text("Explore Services")
                  }
                }
              }
            }
          } else {
            items(filtered, key = { it.id }) { booking ->
              val svc = serviceMap[booking.serviceId]
              val cat = svc?.let { categoryMap[it.categoryId] }
              val iconKey = cat?.iconEnum ?: CategoryIconKey.CUSTOM
              val displayAmount = if (booking.finalTotal > 0L) "₹${booking.finalTotal}" else booking.priceLabel

              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onViewDetails(booking.id) }
                    .testTag("booking_card_${booking.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "ID: ${booking.id}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    StatusChip(booking.statusEnum)
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Image(
                      painter = painterResource(id = categoryBannerDrawable(iconKey)),
                      contentDescription = booking.serviceTitle,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = booking.serviceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${booking.categoryName} • Qty ${booking.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = displayAmount,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CalendarToday,
                      contentDescription = null,
                      modifier = Modifier.size(14.dp),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = "${booking.scheduledDate} • ${booking.timeSlot}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedButton(
                      onClick = { onViewDetails(booking.id) },
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Text("View Details")
                    }
                    if (svc != null) {
                      Button(
                        onClick = { onBookAgain(svc, booking.categoryName, iconKey) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                      ) {
                        Text("Book Again")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

// PAGE 13: Booking Details
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingDetailsScreen(
  bookingId: String,
  bookingsState: UiState<List<ServiceBooking>>,
  profile: UserProfile? = null,
  onReschedule: (
    bookingId: String,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
  ) -> Unit,
  onCancelBooking: (bookingId: String, currentPaymentStatus: String) -> Unit,
  onMarkCompleted: (bookingId: String, currentPaymentStatus: String) -> Unit,
  onSubmitReview: (bookingId: String, rating: Double, reviewText: String) -> Unit,
  onContactSupport: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
  val booking = bookings.firstOrNull { it.id == bookingId }

  if (booking == null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Booking not found", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = onBack) { Text("Back") }
      }
    }
    return
  }

  var showRescheduleDialog by remember { mutableStateOf(false) }
  var showInvoiceDialog by remember { mutableStateOf(false) }
  var reviewRating by remember(booking.userRating) {
    mutableIntStateOf((booking.userRating ?: 5.0).toInt().coerceIn(1, 5))
  }
  var reviewComment by remember(booking.userReview) { mutableStateOf(booking.userReview.orEmpty()) }

  val isActive =
    booking.statusEnum == BookingStatus.SCHEDULED || booking.statusEnum == BookingStatus.CONFIRMED
  val subtotal = booking.priceAmount * booking.quantity
  val finalAmount = if (booking.finalTotal > 0L) booking.finalTotal else subtotal

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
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
            Text(
              text = "Booking ID: ${booking.id}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StatusChip(booking.statusEnum)
          }
          Text(text = booking.serviceTitle, style = MaterialTheme.typography.headlineSmall)
          Text(
            text = "${booking.categoryName} • Quantity: ${booking.quantity}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!booking.notes.isNullOrBlank()) {
            Text(
              text = "Notes: ${booking.notes}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Assigned Pro Card
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(UrbanEaseTokens.extended.primaryLight),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = booking.assignedProName.take(2).uppercase(),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(text = booking.assignedProName, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Verified Specialist • ★ ${booking.assignedProRating}",
              style = MaterialTheme.typography.bodySmall,
              color = UrbanEaseTokens.extended.success,
            )
            if (!booking.assignedProPhone.isNullOrBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  text = booking.assignedProPhone,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    // Schedule & Address
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Appointment Details", style = MaterialTheme.typography.titleMedium)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Text("${booking.scheduledDate} • ${booking.timeSlot}", style = MaterialTheme.typography.bodyMedium)
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Text("${booking.addressType}: ${booking.address}", style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }

    // Price Breakdown & Payment Status
    item {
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
            Text("Payment Summary", style = MaterialTheme.typography.titleMedium)
            Surface(
              color = UrbanEaseTokens.extended.primaryLight,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "${booking.paymentMethod} • ${booking.paymentStatus}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Service Charges", style = MaterialTheme.typography.bodySmall)
            Text("₹$subtotal", style = MaterialTheme.typography.bodyMedium)
          }
          if (booking.discountAmount > 0L) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Discount (${booking.couponCode ?: "Promo"})", style = MaterialTheme.typography.bodySmall, color = UrbanEaseTokens.extended.success)
              Text("-₹${booking.discountAmount}", style = MaterialTheme.typography.bodyMedium, color = UrbanEaseTokens.extended.success)
            }
          }
          if (booking.taxAmount > 0L) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Taxes & Protection Fee", style = MaterialTheme.typography.bodySmall)
              Text("₹${booking.taxAmount}", style = MaterialTheme.typography.bodyMedium)
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total", style = MaterialTheme.typography.titleMedium)
            Text("₹$finalAmount", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
          }
          OutlinedButton(
            onClick = { showInvoiceDialog = true },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Download / View Invoice")
          }
        }
      }
    }

    // Active Booking Actions
    if (isActive) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { showRescheduleDialog = true },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(46.dp).testTag("reschedule_booking_button"),
            ) {
              Text("Reschedule")
            }
            Button(
              onClick = { onMarkCompleted(booking.id, booking.paymentStatus) },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(46.dp).testTag("complete_booking_button"),
            ) {
              Text("Mark Completed")
            }
          }
          OutlinedButton(
            onClick = { onCancelBooking(booking.id, booking.paymentStatus) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("cancel_booking_${booking.id}"),
          ) {
            Text("Cancel Booking", color = MaterialTheme.colorScheme.error)
          }
        }
      }
    }

    // Rate & Review when Completed
    if (booking.statusEnum == BookingStatus.COMPLETED) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = if (booking.userRating == null) "Rate & Review Service" else "Your Rating & Review",
              style = MaterialTheme.typography.titleMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              (1..5).forEach { star ->
                IconButton(onClick = { reviewRating = star }) {
                  Icon(
                    imageVector = if (star <= reviewRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Rate $star stars",
                    tint = UrbanEaseTokens.extended.offerAccent,
                  )
                }
              }
            }
            OutlinedTextField(
              value = reviewComment,
              onValueChange = { reviewComment = it },
              label = { Text("Share your feedback") },
              maxLines = 3,
              modifier = Modifier.fillMaxWidth(),
            )
            Button(
              onClick = { onSubmitReview(booking.id, reviewRating.toDouble(), reviewComment) },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
              Text(if (booking.userRating == null) "Submit Review" else "Update Review")
            }
          }
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onContactSupport,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Contact Support About This Booking")
      }
    }
  }

  if (showRescheduleDialog) {
    val dates = remember { listOf("Today", "Tomorrow", "In 2 Days", "This Weekend") }
    var nextDate by remember { mutableStateOf(booking.scheduledDate) }
    var nextSlot by remember { mutableStateOf(booking.timeSlot) }
    var nextAddress by remember { mutableStateOf(booking.address) }
    var nextType by remember { mutableStateOf(booking.addressType) }

    AlertDialog(
      onDismissRequest = { showRescheduleDialog = false },
      title = { Text("Reschedule Appointment") },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("New Date", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            dates.forEach { d ->
              FilterChip(selected = nextDate == d, onClick = { nextDate = d }, label = { Text(d) })
            }
          }
          Text("New Time Slot", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DefaultCatalogSeed.timeSlots.forEach { slot ->
              FilterChip(
                selected = nextSlot == slot,
                onClick = { nextSlot = slot },
                label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
          OutlinedTextField(
            value = nextAddress,
            onValueChange = { nextAddress = it },
            label = { Text("Service Address") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DefaultCatalogSeed.addressTypes.forEach { t ->
              FilterChip(selected = nextType == t, onClick = { nextType = t }, label = { Text(t) })
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onReschedule(booking.id, nextDate, nextSlot, nextAddress, nextType)
            showRescheduleDialog = false
          }
        ) {
          Text("Save Changes")
        }
      },
      dismissButton = { TextButton(onClick = { showRescheduleDialog = false }) { Text("Cancel") } },
    )
  }

  if (showInvoiceDialog) {
    val invoiceName = booking.customerName?.takeIf { it.isNotBlank() } ?: profile?.displayName.orEmpty()
    val invoiceEmail = booking.customerEmail?.takeIf { it.isNotBlank() } ?: profile?.email.orEmpty()
    val invoicePhone = booking.customerPhone?.takeIf { it.isNotBlank() } ?: profile?.phone.orEmpty()
    AlertDialog(
      onDismissRequest = { showInvoiceDialog = false },
      title = { Text("UrbanEase Tax Invoice") },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text("Invoice #: INV-${booking.id}", style = MaterialTheme.typography.labelMedium)
          if (invoiceName.isNotBlank()) Text("Customer: $invoiceName")
          if (invoiceEmail.isNotBlank()) Text("Email: $invoiceEmail")
          if (invoicePhone.isNotBlank()) Text("Mobile: $invoicePhone")
          Text("Service: ${booking.serviceTitle} × ${booking.quantity}")
          Text("Category: ${booking.categoryName}")
          Text("Date & Slot: ${booking.scheduledDate} (${booking.timeSlot})")
          Text("Address (${booking.addressType}): ${booking.address}")
          HorizontalDivider()
          Text("Subtotal: ₹$subtotal")
          if (booking.discountAmount > 0L) Text("Discount: -₹${booking.discountAmount}")
          Text("Taxes & Protection: ₹${booking.taxAmount}")
          Text(
            text = "Total (${booking.paymentMethod} • ${booking.paymentStatus}): ₹$finalAmount",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
          Spacer(modifier = Modifier.height(6.dp))
          InvoiceDeliveryButtons(
            bookings = listOf(booking),
            fallbackName = profile?.displayName,
            fallbackEmail = profile?.email,
            fallbackPhone = profile?.phone,
          )
        }
      },
      confirmButton = { TextButton(onClick = { showInvoiceDialog = false }) { Text("Done") } },
    )
  }
}
