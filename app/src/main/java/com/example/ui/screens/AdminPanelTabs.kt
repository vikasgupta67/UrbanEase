package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.ContactInquiry
import com.example.data.HomeServiceItem
import com.example.data.ServiceBooking
import com.example.data.ServiceCategory
import com.example.data.StorefrontOffer
import com.example.data.UserProfile
import com.example.ui.components.StatusChip
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.UrbanEaseTokens

// Tab 1: Sales & Operations Dashboard
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardTab(
  bookings: List<ServiceBooking>,
  services: List<HomeServiceItem>,
  customers: List<UserProfile>,
  inquiries: List<ContactInquiry>,
  onNavigateOrders: () -> Unit,
  onNavigateCrm: () -> Unit,
) {
  val activeRevenueBookings = remember(bookings) {
    bookings.filter { it.statusEnum != BookingStatus.CANCELLED }
  }
  val totalRevenue = remember(activeRevenueBookings) {
    activeRevenueBookings.sumOf { it.finalTotal }
  }
  val totalOrders = bookings.size
  val avgOrder = if (activeRevenueBookings.isEmpty()) 0L else totalRevenue / activeRevenueBookings.size
  val activeServicesCount = services.count { it.active }
  val openTickets = inquiries.count { it.status != "RESOLVED" }

  val paymentStats = remember(activeRevenueBookings) {
    listOf("UPI", "Cash", "Card").map { mode ->
      val matching = activeRevenueBookings.filter { it.paymentMethod.equals(mode, ignoreCase = true) }
      Triple(mode, matching.size, matching.sumOf { it.finalTotal })
    }
  }
  val topCategories = remember(activeRevenueBookings) {
    activeRevenueBookings
      .groupBy { it.categoryName.ifBlank { "General" } }
      .map { (cat, list) -> Triple(cat, list.size, list.sumOf { it.finalTotal }) }
      .sortedByDescending { it.third }
      .take(5)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(text = "Sales & Store Overview", style = MaterialTheme.typography.titleLarge)
    }

    item {
      val kpis =
        listOf(
          "Total Revenue" to "₹$totalRevenue",
          "Total Orders" to totalOrders.toString(),
          "Avg Order Value" to "₹$avgOrder",
          "Active Services" to "$activeServicesCount / ${services.size}",
          "Customers (CRM)" to customers.size.toString(),
          "Open Tickets" to openTickets.toString(),
        )
      FlowRow(
        maxItemsInEachRow = 2,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        kpis.forEach { (label, value) ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }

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
            Text(text = "Order Pipeline (SRM)", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onNavigateOrders) { Text("Manage All") }
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            BookingStatus.entries.forEach { st ->
              val count = bookings.count { it.statusEnum == st }
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = "${st.label}: $count",
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = "Payment Methods Breakdown", style = MaterialTheme.typography.titleMedium)
          val maxRev = paymentStats.maxOfOrNull { it.third }?.coerceAtLeast(1L) ?: 1L
          paymentStats.forEach { (mode, count, rev) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("$mode ($count orders)", style = MaterialTheme.typography.bodySmall)
                Text("₹$rev", style = MaterialTheme.typography.titleSmall)
              }
              LinearProgressIndicator(
                progress = { (rev.toFloat() / maxRev.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
              )
            }
          }
        }
      }
    }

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
            Text(text = "Top Categories by Sales", style = MaterialTheme.typography.titleMedium)
            if (openTickets > 0) {
              TextButton(onClick = onNavigateCrm) { Text("$openTickets Open Tickets") }
            }
          }
          if (topCategories.isEmpty()) {
            Text(
              text = "No completed or scheduled orders yet. Sales analytics populate live as customers book.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            topCategories.forEach { (cat, count, rev) ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("$cat • $count orders", style = MaterialTheme.typography.bodySmall)
                Text("₹$rev", style = MaterialTheme.typography.titleSmall)
              }
            }
          }
        }
      }
    }
  }
}

// Tab 2: Orders & SRM Dispatch
@Composable
fun AdminOrdersSrmTab(
  bookings: List<ServiceBooking>,
  onManageBooking: (ServiceBooking) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var filterStatus by remember { mutableStateOf<BookingStatus?>(null) }

  val filtered = remember(bookings, query, filterStatus) {
    val q = query.trim()
    bookings.filter { bk ->
      val statusOk = filterStatus == null || bk.statusEnum == filterStatus
      val queryOk =
        q.isEmpty() ||
          bk.id.contains(q, true) ||
          bk.serviceTitle.contains(q, true) ||
          (bk.customerName ?: "").contains(q, true) ||
          (bk.customerPhone ?: "").contains(q, true)
      statusOk && queryOk
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search order ID, service, customer or phone...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = filterStatus == null,
          onClick = { filterStatus = null },
          label = { Text("All (${bookings.size})") },
        )
        BookingStatus.entries.forEach { st ->
          FilterChip(
            selected = filterStatus == st,
            onClick = { filterStatus = if (filterStatus == st) null else st },
            label = { Text("${st.label} (${bookings.count { it.statusEnum == st }})") },
          )
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "No orders match this filter.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(20.dp),
          )
        }
      }
    } else {
      items(filtered, key = { it.id }) { bk ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${bk.id} • ₹${bk.finalTotal} (${bk.paymentMethod}/${bk.paymentStatus})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              StatusChip(bk.statusEnum)
            }
            Text(bk.serviceTitle, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Customer: ${bk.customerName ?: "Member"} • ${bk.customerPhone ?: bk.customerEmail ?: "—"}",
              style = MaterialTheme.typography.bodySmall,
            )
            Text(
              text = "Slot: ${bk.scheduledDate} • ${bk.timeSlot} | ${bk.address}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Assigned Pro: ${bk.assignedProName} (${bk.assignedProPhone ?: "No phone"})",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!bk.adminNote.isNullOrBlank()) {
              Text(
                text = "SRM Note: ${bk.adminNote}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Button(
              onClick = { onManageBooking(bk) },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(42.dp).testTag("admin_manage_order_${bk.id}"),
            ) {
              Text("Manage Order / SRM")
            }
          }
        }
      }
    }
  }
}

// Tab 3: Catalog (Products / Services, Categories & Coupons)
@Composable
fun AdminCatalogTab(
  categories: List<ServiceCategory>,
  services: List<HomeServiceItem>,
  offers: List<StorefrontOffer>,
  onAddCategory: () -> Unit,
  onEditCategory: (ServiceCategory) -> Unit,
  onToggleCategoryActive: (String, Boolean) -> Unit,
  onDeleteCategory: (ServiceCategory) -> Unit,
  onAddService: (String?) -> Unit,
  onEditService: (HomeServiceItem) -> Unit,
  onToggleServiceActive: (String, Boolean) -> Unit,
  onDeleteService: (HomeServiceItem) -> Unit,
  onAddOffer: () -> Unit,
  onEditOffer: (StorefrontOffer) -> Unit,
  onDeleteOffer: (StorefrontOffer) -> Unit,
) {
  var subTab by remember { mutableStateOf(0) } // 0=Services, 1=Categories, 2=Coupons
  val catMap = remember(categories) { categories.associateBy { it.id } }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("Services (${services.size})") })
        FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("Categories (${categories.size})") })
        FilterChip(selected = subTab == 2, onClick = { subTab = 2 }, label = { Text("Offers (${offers.size})") })
      }
    }

    when (subTab) {
      0 -> {
        item {
          Button(
            onClick = { onAddService(categories.firstOrNull()?.id) },
            enabled = categories.isNotEmpty(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_add_service_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Service Product")
          }
        }
        items(services, key = { it.id }) { svc ->
          val catName = catMap[svc.categoryId]?.name ?: svc.categoryId
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(svc.title, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "$catName • ${svc.priceLabel} • ${svc.durationMinutes} min",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Switch(
                checked = svc.active,
                onCheckedChange = { onToggleServiceActive(svc.id, it) },
              )
              IconButton(onClick = { onEditService(svc) }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${svc.title}")
              }
              IconButton(onClick = { onDeleteService(svc) }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${svc.title}", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }

      1 -> {
        item {
          Button(
            onClick = onAddCategory,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_add_category_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Category")
          }
        }
        items(categories, key = { it.id }) { cat ->
          val accent = categoryAccentColor(cat.iconEnum)
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
              ) {
                Icon(categoryIcon(cat.iconEnum), contentDescription = cat.name, tint = accent)
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(cat.name, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${cat.groupEnum.displayName} • #${cat.sortOrder}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = cat.active,
                onCheckedChange = { onToggleCategoryActive(cat.id, it) },
              )
              IconButton(onClick = { onEditCategory(cat) }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${cat.name}")
              }
              IconButton(onClick = { onDeleteCategory(cat) }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${cat.name}", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }

      else -> {
        item {
          Button(
            onClick = onAddOffer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_add_offer_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Create Promo Offer")
          }
        }
        items(offers, key = { it.code }) { offer ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${offer.code} • ${offer.title}", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${if (offer.active) "Active" else "Hidden"}${if (offer.expired) " • Expired" else ""} • Min ₹${offer.minOrderAmount}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(onClick = { onEditOffer(offer) }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${offer.code}")
              }
              IconButton(onClick = { onDeleteOffer(offer) }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${offer.code}", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }
    }
  }
}

// Tab 4: CRM (Customers & Support Tickets)
@Composable
fun AdminCrmTab(
  customers: List<UserProfile>,
  bookings: List<ServiceBooking>,
  inquiries: List<ContactInquiry>,
  onEditCustomerCrm: (UserProfile) -> Unit,
  onManageInquiry: (ContactInquiry) -> Unit,
) {
  var subTab by remember { mutableStateOf(0) } // 0=Customers, 1=Support Tickets
  var search by remember { mutableStateOf("") }

  val filteredCustomers = remember(customers, search) {
    val q = search.trim()
    if (q.isEmpty()) customers
    else customers.filter {
      it.displayName.contains(q, true) ||
        it.email.contains(q, true) ||
        (it.phone ?: "").contains(q, true) ||
        it.city.contains(q, true)
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = subTab == 0,
          onClick = { subTab = 0 },
          label = { Text("Customers (${customers.size})") },
        )
        FilterChip(
          selected = subTab == 1,
          onClick = { subTab = 1 },
          label = { Text("Tickets (${inquiries.size})") },
        )
      }
    }

    if (subTab == 0) {
      item {
        OutlinedTextField(
          value = search,
          onValueChange = { search = it },
          placeholder = { Text("Search customers by name, email, city...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      items(filteredCustomers, key = { it.userId.ifBlank { it.id } }) { cust ->
        val uid = cust.userId.ifBlank { cust.id }
        val custOrders = bookings.filter { it.userId == uid && it.statusEnum != BookingStatus.CANCELLED }
        val spend = custOrders.sumOf { it.finalTotal }
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(cust.displayName, style = MaterialTheme.typography.titleMedium)
              Surface(
                color = UrbanEaseTokens.extended.primaryLight,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = cust.crmStage.ifBlank { "Active" },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = "${cust.email.ifBlank { "No email" }} • ${cust.city}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Orders: ${custOrders.size} • Lifetime Spend: ₹$spend",
              style = MaterialTheme.typography.labelMedium,
            )
            if (!cust.crmNotes.isNullOrBlank()) {
              Text(
                text = "Note: ${cust.crmNotes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TextButton(onClick = { onEditCustomerCrm(cust) }) {
              Text("Update CRM Stage & Notes")
            }
          }
        }
      }
    } else {
      if (inquiries.isEmpty()) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("No support inquiries submitted yet.", modifier = Modifier.padding(20.dp))
          }
        }
      } else {
        items(inquiries, key = { it.id }) { inq ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(inq.topic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                  Text(
                    text = inq.status.replace('_', ' '),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
              Text(inq.subject, style = MaterialTheme.typography.titleSmall)
              Text(
                text = "${inq.senderName ?: "Customer"} (${inq.senderEmail ?: inq.contactPhone ?: "—"})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(inq.message, style = MaterialTheme.typography.bodySmall)
              if (!inq.adminReply.isNullOrBlank()) {
                Text(
                  text = "Reply: ${inq.adminReply}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Button(
                onClick = { onManageInquiry(inq) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(42.dp),
              ) {
                Text("Reply / Update Status")
              }
            }
          }
        }
      }
    }
  }
}
