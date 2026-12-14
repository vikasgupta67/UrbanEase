package com.example.ui.screens

import android.util.Patterns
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryIconKey
import com.example.data.CouponOffer
import com.example.data.DefaultCatalogSeed
import com.example.data.HomeServiceItem
import com.example.data.ServiceBooking
import com.example.data.ServiceCategory
import com.example.data.UserProfile
import com.example.ui.components.InvoiceDeliveryButtons
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.CartItem
import com.example.ui.viewmodel.CartPriceSummary
import com.example.ui.viewmodel.UiState

// PAGE 07: Cart
@Composable
fun CartScreen(
  cartItems: List<CartItem>,
  appliedCoupon: CouponOffer?,
  priceSummary: CartPriceSummary,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onUpdateQuantity: (serviceId: String, packageName: String, delta: Int) -> Unit,
  onRemoveItem: (serviceId: String, packageName: String) -> Unit,
  onClearCart: () -> Unit,
  onApplyCoupon: (String) -> Boolean,
  onRemoveCoupon: () -> Unit,
  onAddAddonToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAllServices: () -> Unit,
  onProceedToCheckout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var couponInput by remember { mutableStateOf("") }
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
  val services = (servicesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val categoryMap = remember(categories) { categories.associateBy { it.id } }
  val cartIds = remember(cartItems) { cartItems.map { it.service.id }.toSet() }
  val addOns = remember(services, cartIds) { services.filterNot { it.id in cartIds }.take(4) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    if (cartItems.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ShoppingCart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp),
            )
            Text(text = "Your Cart is Empty", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "Add home services like plumbing, AC care, cleaning, or salon spa to continue.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
              onClick = onOpenAllServices,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("empty_cart_browse"),
            ) {
              Text("Explore Services")
            }
          }
        }
      }
      return
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(text = "Your Cart", style = MaterialTheme.typography.headlineSmall)
            Text(
              text = "${cartItems.sumOf { it.quantity }} service item(s) selected",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          TextButton(onClick = onClearCart) { Text("Clear all") }
        }
      }

      items(cartItems, key = { "${it.service.id}_${it.packageName}" }) { item ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = categoryBannerDrawable(item.iconKey)),
              contentDescription = item.service.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(68.dp).clip(RoundedCornerShape(10.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = item.service.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${item.categoryName} • ${item.packageName}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "₹${item.unitPrice * item.quantity}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              IconButton(
                onClick = { onRemoveItem(item.service.id, item.packageName) },
                modifier = Modifier.size(28.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Remove item",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onUpdateQuantity(item.service.id, item.packageName, -1) },
                  modifier = Modifier.size(32.dp),
                ) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                }
                Text(
                  text = item.quantity.toString(),
                  style = MaterialTheme.typography.titleSmall,
                  modifier = Modifier.padding(horizontal = 4.dp),
                )
                IconButton(
                  onClick = { onUpdateQuantity(item.service.id, item.packageName, 1) },
                  modifier = Modifier.size(32.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                }
              }
            }
          }
        }
      }

      // Coupon Section
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalOffer,
                  contentDescription = null,
                  tint = UrbanEaseTokens.extended.offerAccent,
                  modifier = Modifier.size(18.dp),
                )
                Text(text = "Offers & Coupons", style = MaterialTheme.typography.titleSmall)
              }
              TextButton(onClick = onOpenOffers) {
                Text("View Offers", color = MaterialTheme.colorScheme.primary)
              }
            }

            if (appliedCoupon != null) {
              Surface(
                color = UrbanEaseTokens.extended.successContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${appliedCoupon.code} applied",
                      style = MaterialTheme.typography.titleSmall,
                      color = UrbanEaseTokens.extended.success,
                    )
                    Text(
                      text =
                        if (priceSummary.discount > 0L) "You save ₹${priceSummary.discount} on this order"
                        else "Minimum order ₹${appliedCoupon.minOrderAmount} required",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                  IconButton(onClick = onRemoveCoupon, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove coupon")
                  }
                }
              }
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = couponInput,
                  onValueChange = { couponInput = it.uppercase() },
                  placeholder = { Text("Enter WELCOME20") },
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("cart_coupon_input"),
                )
                Button(
                  onClick = {
                    if (onApplyCoupon(couponInput)) couponInput = ""
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(50.dp).testTag("cart_apply_coupon_button"),
                ) {
                  Text("Apply")
                }
              }
            }
          }
        }
      }

      // Price Breakdown
      item {
        PriceBreakdownCard(summary = priceSummary, couponCode = appliedCoupon?.code)
      }

      // Recommended Add-ons
      if (addOns.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Frequently Added Together", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(addOns, key = { "addon_${it.id}" }) { svc ->
                val cat = categoryMap[svc.categoryId]
                val catName = cat?.name ?: "Home Service"
                val iconKey = cat?.iconEnum ?: CategoryIconKey.CUSTOM
                Card(
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.width(200.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(svc.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${svc.priceLabel} • ${svc.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                      onClick = { onAddAddonToCart(svc, catName, iconKey) },
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier.fillMaxWidth().height(36.dp),
                    ) {
                      Text("+ Add", style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "₹${priceSummary.finalTotal}",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "Total payable (incl. taxes)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Button(
          onClick = onProceedToCheckout,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.height(48.dp).testTag("proceed_to_checkout_button"),
        ) {
          Text("Proceed to Checkout")
        }
      }
    }
  }
}

// PAGE 08: Order Form & Checkout
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutScreen(
  isSignedIn: Boolean,
  cartItems: List<CartItem>,
  profile: UserProfile?,
  initialScheduledDate: String,
  initialTimeSlot: String,
  enabledPaymentMethods: List<String> = DefaultCatalogSeed.paymentMethods,
  appliedCoupon: CouponOffer?,
  priceSummary: CartPriceSummary,
  onApplyCoupon: (String) -> Boolean,
  onRemoveCoupon: () -> Unit,
  onRequireSignIn: () -> Unit,
  onConfirmBooking: (
    customerName: String,
    customerEmail: String,
    customerPhone: String,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
    paymentMethod: String,
    notes: String?,
  ) -> Unit,
  onOpenAllServices: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!isSignedIn) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
          Text("Sign in to place your order", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Your selected services and arrival time ($initialScheduledDate • $initialTimeSlot) are saved. Sign in or sign up to fill your order details & confirm.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onRequireSignIn,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("checkout_sign_in_button"),
          ) {
            Text("Sign In / Sign Up")
          }
        }
      }
    }
    return
  }

  if (cartItems.isEmpty()) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("No services in checkout", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onOpenAllServices) { Text("Browse Services") }
      }
    }
    return
  }

  val dates = DefaultCatalogSeed.visitDates
  var customerName by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
  var email by remember(profile) { mutableStateOf(profile?.email.orEmpty()) }
  var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
  var address by remember(profile) {
    mutableStateOf(
      profile?.address?.takeIf { it.isNotBlank() }
        ?: profile?.savedAddresses?.firstOrNull()
        ?: "Sector 18, ${profile?.city ?: "Delhi NCR"}"
    )
  }
  var addressType by remember { mutableStateOf(DefaultCatalogSeed.addressTypes.first()) }
  var selectedDate by remember(initialScheduledDate) {
    mutableStateOf(if (initialScheduledDate in dates) initialScheduledDate else dates.first())
  }
  var selectedSlot by remember(initialTimeSlot) {
    mutableStateOf(
      if (initialTimeSlot in DefaultCatalogSeed.timeSlots) initialTimeSlot
      else DefaultCatalogSeed.timeSlots.first()
    )
  }
  val allowedPayments = enabledPaymentMethods.ifEmpty { DefaultCatalogSeed.paymentMethods }
  var paymentMethod by remember(allowedPayments) { mutableStateOf(allowedPayments.first()) }
  var notes by remember { mutableStateOf("") }
  var couponCodeInput by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Booking Summary
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Order Summary", style = MaterialTheme.typography.titleMedium)
            cartItems.forEach { entry ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${entry.service.title} (${entry.packageName}) × ${entry.quantity}",
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "₹${entry.unitPrice * entry.quantity}",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
            }
          }
        }
      }

      // 2. Customer Order Details Form (Name, Email, Phone, Address)
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Customer Details & Address", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Your tax invoice will be formatted for your Email & WhatsApp mobile number.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
              value = customerName,
              onValueChange = {
                customerName = it
                validationError = null
              },
              label = { Text("Full Name *") },
              leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
            )

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                validationError = null
              },
              label = { Text("Email Address (for Invoice) *") },
              leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("checkout_email_input"),
            )

            OutlinedTextField(
              value = phone,
              onValueChange = {
                phone = it
                validationError = null
              },
              label = { Text("Phone / WhatsApp Number *") },
              placeholder = { Text("+91 98XXXXXXXX") },
              leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input"),
            )

            if (!profile?.savedAddresses.isNullOrEmpty()) {
              Text(text = "Saved Addresses", style = MaterialTheme.typography.labelMedium)
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                profile!!.savedAddresses.forEach { saved ->
                  FilterChip(
                    selected = address == saved,
                    onClick = { address = saved },
                    label = { Text(saved, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                  )
                }
              }
            }

            OutlinedTextField(
              value = address,
              onValueChange = {
                address = it
                validationError = null
              },
              label = { Text("Complete Service Address *") },
              leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
            )

            Text(text = "Address Type", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              DefaultCatalogSeed.addressTypes.forEach { type ->
                FilterChip(
                  selected = addressType == type,
                  onClick = { addressType = type },
                  label = { Text(type) },
                )
              }
            }
          }
        }
      }

      // 3. Schedule Date & Time + Notes
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Schedule Time", style = MaterialTheme.typography.titleMedium)
            Text(text = "Preferred Date", style = MaterialTheme.typography.labelLarge)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              dates.forEach { d ->
                FilterChip(
                  selected = selectedDate == d,
                  onClick = { selectedDate = d },
                  label = { Text(d) },
                )
              }
            }
            Text(text = "Arrival Time Window", style = MaterialTheme.typography.labelLarge)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              DefaultCatalogSeed.timeSlots.forEach { slot ->
                FilterChip(
                  selected = selectedSlot == slot,
                  onClick = { selectedSlot = slot },
                  label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                )
              }
            }
            OutlinedTextField(
              value = notes,
              onValueChange = { notes = it },
              label = { Text("Special instructions for professional (optional)") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      // 4. Coupon + Payment Mode (UPI, Cash, Card)
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Payment Mode & Promo", style = MaterialTheme.typography.titleMedium)
            if (appliedCoupon == null) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = couponCodeInput,
                  onValueChange = { couponCodeInput = it.uppercase() },
                  placeholder = { Text("Promo code (e.g. WELCOME20)") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                  onClick = {
                    if (onApplyCoupon(couponCodeInput)) couponCodeInput = ""
                  },
                  modifier = Modifier.height(50.dp),
                ) {
                  Text("Apply")
                }
              }
            } else {
              Surface(
                color = UrbanEaseTokens.extended.successContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Coupon ${appliedCoupon.code} applied (-₹${priceSummary.discount})",
                    style = MaterialTheme.typography.labelMedium,
                    color = UrbanEaseTokens.extended.success,
                  )
                  TextButton(onClick = onRemoveCoupon) { Text("Remove") }
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(text = "Choose Payment Mode", style = MaterialTheme.typography.labelLarge)
            allowedPayments.forEach { method ->
              val selected = paymentMethod == method
              val (icon, subtitle) =
                when (method) {
                  "UPI" -> Icons.Rounded.QrCode2 to "Pay instantly via GPay, PhonePe, Paytm or BHIM UPI"
                  "Cash" -> Icons.Rounded.Payments to "Pay in cash after service completion"
                  else -> Icons.Rounded.CreditCard to "Credit or Debit card (Visa, Mastercard, RuPay)"
                }
              Surface(
                color =
                  if (selected) UrbanEaseTokens.extended.primaryLight
                  else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                border =
                  if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                  else null,
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { paymentMethod = method }
                    .testTag("payment_mode_${method.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  RadioButton(selected = selected, onClick = { paymentMethod = method })
                  Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = method,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                      text = subtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 5. Final Breakdown
      item {
        PriceBreakdownCard(summary = priceSummary, couponCode = appliedCoupon?.code)
      }

      if (validationError != null) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = validationError!!,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "₹${priceSummary.finalTotal}",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "Pay via $paymentMethod",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Button(
          onClick = {
            val cleanName = customerName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanAddress = address.trim()
            val phoneDigits = cleanPhone.filter { it.isDigit() }
            when {
              cleanName.length < 2 -> {
                validationError = "Please enter your full name (at least 2 characters)."
              }
              cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                validationError = "Please enter a valid email address to receive your invoice."
              }
              phoneDigits.length < 10 -> {
                validationError = "Please enter a valid 10-digit mobile number for WhatsApp invoice."
              }
              cleanAddress.length < 4 -> {
                validationError = "Please enter a complete service address (at least 4 characters)."
              }
              else -> {
                onConfirmBooking(
                  cleanName,
                  cleanEmail,
                  cleanPhone,
                  selectedDate,
                  selectedSlot,
                  cleanAddress,
                  addressType,
                  paymentMethod,
                  notes.trim().ifBlank { null },
                )
              }
            }
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.height(48.dp).testTag("checkout_confirm_button"),
        ) {
          Text("Confirm & Get Invoice")
        }
      }
    }
  }
}

// PAGE 09: Booking Confirmation & Tax Invoice
@Composable
fun BookingConfirmationScreen(
  confirmedBookings: List<ServiceBooking>,
  profile: UserProfile?,
  onViewBooking: (String) -> Unit,
  onOpenMyBookings: () -> Unit,
  onBackToHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = confirmedBookings.firstOrNull()
  val totalSubtotal = confirmedBookings.sumOf { it.priceAmount * it.quantity }
  val totalDiscount = confirmedBookings.sumOf { it.discountAmount }
  val totalTaxes = confirmedBookings.sumOf { it.taxAmount }
  val totalPaid =
    confirmedBookings.sumOf { if (it.finalTotal > 0L) it.finalTotal else (it.priceAmount * it.quantity) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Surface(
        color = UrbanEaseTokens.extended.successContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Confirmed",
              tint = UrbanEaseTokens.extended.success,
              modifier = Modifier.size(40.dp),
            )
          }
          Text(
            text = "Order Confirmed!",
            style = MaterialTheme.typography.headlineSmall,
            color = UrbanEaseTokens.extended.success,
          )
          Text(
            text =
              if (confirmedBookings.size > 1) "${confirmedBookings.size} services scheduled cleanly."
              else "Your verified specialist is assigned and your invoice is ready below.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    if (primary != null) {
      val displayName = primary.customerName?.takeIf { it.isNotBlank() } ?: profile?.displayName.orEmpty()
      val displayEmail = primary.customerEmail?.takeIf { it.isNotBlank() } ?: profile?.email.orEmpty()
      val displayPhone = primary.customerPhone?.takeIf { it.isNotBlank() } ?: profile?.phone.orEmpty()

      // Tax Invoice Card + Email & WhatsApp Delivery
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("confirmation_invoice_card"),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ReceiptLong,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Tax Invoice #INV-${primary.id}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
              }
              Surface(
                color = UrbanEaseTokens.extended.primaryLight,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "${primary.paymentMethod} • ${primary.paymentStatus}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (displayName.isNotBlank()) {
              InvoiceKeyValueRow("Customer", displayName)
            }
            if (displayEmail.isNotBlank()) {
              InvoiceKeyValueRow("Email", displayEmail)
            }
            if (displayPhone.isNotBlank()) {
              InvoiceKeyValueRow("Mobile / WhatsApp", displayPhone)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
              Text("${primary.scheduledDate} • ${primary.timeSlot}", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
              Text("${primary.addressType}: ${primary.address}", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp), tint = UrbanEaseTokens.extended.success)
              Text("Assigned Pro: ${primary.assignedProName} (★ ${primary.assignedProRating})", style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            confirmedBookings.forEach { bk ->
              val itemAmount = if (bk.finalTotal > 0L) bk.finalTotal else (bk.priceAmount * bk.quantity)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("${bk.serviceTitle} × ${bk.quantity}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("₹$itemAmount", style = MaterialTheme.typography.titleSmall)
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            InvoiceKeyValueRow("Item Subtotal", "₹$totalSubtotal")
            if (totalDiscount > 0L) {
              InvoiceKeyValueRow("Coupon Discount", "-₹$totalDiscount")
            }
            InvoiceKeyValueRow("Taxes & Protection", "₹$totalTaxes")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Grand Total (${primary.paymentMethod})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
              Text(
                text = "₹$totalPaid",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
              text = "Send Invoice Directly",
              style = MaterialTheme.typography.titleSmall,
            )
            InvoiceDeliveryButtons(
              bookings = confirmedBookings,
              fallbackName = profile?.displayName,
              fallbackEmail = profile?.email,
              fallbackPhone = profile?.phone,
            )
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = {
            if (confirmedBookings.size == 1 && primary != null) onViewBooking(primary.id)
            else onOpenMyBookings()
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confirmation_view_booking"),
        ) {
          Text("View Booking")
        }
        OutlinedButton(
          onClick = onBackToHome,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confirmation_back_home"),
        ) {
          Text("Back to Homepage")
        }
      }
    }
  }
}

@Composable
private fun InvoiceKeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = 8.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun PriceBreakdownCard(
  summary: CartPriceSummary,
  couponCode: String?,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(text = "Price Breakdown", style = MaterialTheme.typography.titleMedium)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Item Subtotal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("₹${summary.subtotal}", style = MaterialTheme.typography.bodyMedium)
      }
      if (summary.discount > 0L) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Coupon Discount (${couponCode ?: ""})", style = MaterialTheme.typography.bodySmall, color = UrbanEaseTokens.extended.success)
          Text("-₹${summary.discount}", style = MaterialTheme.typography.bodyMedium, color = UrbanEaseTokens.extended.success)
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Taxes & Service Protection (${summary.taxPercent}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("₹${summary.taxAndFees}", style = MaterialTheme.typography.bodyMedium)
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Total Payable", style = MaterialTheme.typography.titleMedium)
        Text(
          text = "₹${summary.finalTotal}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
