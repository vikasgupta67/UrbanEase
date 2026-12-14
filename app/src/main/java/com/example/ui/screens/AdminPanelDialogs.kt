package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.CmsPageItem
import com.example.data.ContactInquiry
import com.example.data.DefaultCatalogSeed
import com.example.data.DiscountType
import com.example.data.ServiceBooking
import com.example.data.StorefrontOffer
import com.example.data.UserProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOfferEditorDialog(
  initial: StorefrontOffer?,
  onDismiss: () -> Unit,
  onSave: (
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
) {
  var code by remember { mutableStateOf(initial?.code ?: "") }
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var description by remember { mutableStateOf(initial?.description ?: "") }
  var discountType by remember {
    mutableStateOf(
      if (initial?.discountType == DiscountType.FLAT.name) DiscountType.FLAT else DiscountType.PERCENT
    )
  }
  var valueText by remember { mutableStateOf((initial?.discountValue ?: 15L).toString()) }
  var maxDiscText by remember { mutableStateOf((initial?.maxDiscount ?: 250L).toString()) }
  var minOrderText by remember { mutableStateOf((initial?.minOrderAmount ?: 499L).toString()) }
  var validUntil by remember { mutableStateOf(initial?.validUntil ?: "Valid till 31 Dec 2026") }
  var termsText by remember { mutableStateOf(initial?.terms?.joinToString("\n") ?: "Applicable on all services") }
  var active by remember { mutableStateOf(initial?.active ?: true) }
  var expired by remember { mutableStateOf(initial?.expired ?: false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = if (initial == null) "Create Offer / Coupon" else "Edit ${initial.code}",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = code,
          onValueChange = {
            code = it.uppercase()
            errorText = null
          },
          enabled = initial == null,
          label = { Text("Coupon Code (e.g. SAVE25)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_offer_code_input"),
        )
        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            errorText = null
          },
          label = { Text("Headline") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = description,
          onValueChange = {
            description = it
            errorText = null
          },
          label = { Text("Description") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Discount Type", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = discountType == DiscountType.PERCENT,
            onClick = { discountType = DiscountType.PERCENT },
            label = { Text("Percent (%)") },
          )
          FilterChip(
            selected = discountType == DiscountType.FLAT,
            onClick = { discountType = DiscountType.FLAT },
            label = { Text("Flat (₹)") },
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = valueText,
            onValueChange = { valueText = it.filter { c -> c.isDigit() } },
            label = { Text(if (discountType == DiscountType.PERCENT) "% Off" else "Flat ₹") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = maxDiscText,
            onValueChange = { maxDiscText = it.filter { c -> c.isDigit() } },
            label = { Text("Max ₹") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = minOrderText,
            onValueChange = { minOrderText = it.filter { c -> c.isDigit() } },
            label = { Text("Min ₹") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        OutlinedTextField(
          value = validUntil,
          onValueChange = { validUntil = it },
          label = { Text("Validity Label") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = termsText,
          onValueChange = { termsText = it },
          label = { Text("Terms (one per line)") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Active in Storefront", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = active, onCheckedChange = { active = it })
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Mark Expired", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = expired, onCheckedChange = { expired = it })
        }
        if (errorText != null) {
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val c = code.trim().uppercase()
          val t = title.trim()
          val d = description.trim()
          val v = valueText.toLongOrNull() ?: 0L
          val mx = maxDiscText.toLongOrNull() ?: 0L
          val mn = minOrderText.toLongOrNull() ?: 0L
          when {
            c.length !in 2..30 -> errorText = "Code must be 2–30 characters"
            t.length < 2 -> errorText = "Headline required"
            d.length < 4 -> errorText = "Description required"
            v < 1L -> errorText = "Discount value must be at least 1"
            mx < 1L -> errorText = "Max discount must be at least 1"
            else -> {
              val terms = termsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(8)
              onSave(initial?.code, c, t, d, discountType, v, mx, mn, validUntil, terms, active, expired)
            }
          }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("admin_save_offer_button"),
      ) {
        Text("Save Offer")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun AdminCmsPageDialog(
  initial: CmsPageItem?,
  nextSortOrder: Long,
  onDismiss: () -> Unit,
  onSave: (
    existingId: String?,
    slug: String,
    title: String,
    pageType: String,
    categoryLabel: String,
    body: String,
    published: Boolean,
    sortOrder: Long,
  ) -> Unit,
) {
  var pageType by remember { mutableStateOf(initial?.pageType ?: "FAQ") }
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var slug by remember { mutableStateOf(initial?.slug ?: "") }
  var categoryLabel by remember { mutableStateOf(initial?.categoryLabel ?: "Booking & Scheduling") }
  var body by remember { mutableStateOf(initial?.body ?: "") }
  var sortOrderText by remember { mutableStateOf((initial?.sortOrder ?: nextSortOrder).toString()) }
  var published by remember { mutableStateOf(initial?.published ?: true) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = if (initial == null) "Add CMS Page / FAQ" else "Edit Content",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Content Type", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = pageType == "FAQ",
            onClick = { pageType = "FAQ" },
            label = { Text("FAQ Entry") },
          )
          FilterChip(
            selected = pageType == "PAGE",
            onClick = { pageType = "PAGE" },
            label = { Text("Info Page Section") },
          )
        }
        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            errorText = null
          },
          label = { Text(if (pageType == "FAQ") "Question" else "Page Title") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("admin_cms_title_input"),
        )
        OutlinedTextField(
          value = categoryLabel,
          onValueChange = { categoryLabel = it },
          label = { Text(if (pageType == "FAQ") "FAQ Category" else "Section Badge") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = body,
          onValueChange = {
            body = it
            errorText = null
          },
          label = { Text(if (pageType == "FAQ") "Answer" else "Page Body Content") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().testTag("admin_cms_body_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = slug,
            onValueChange = { slug = it },
            label = { Text("Slug (optional)") },
            singleLine = true,
            modifier = Modifier.weight(2f),
          )
          OutlinedTextField(
            value = sortOrderText,
            onValueChange = { sortOrderText = it.filter { c -> c.isDigit() } },
            label = { Text("Order") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Published to App", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = published, onCheckedChange = { published = it })
        }
        if (errorText != null) {
          Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val t = title.trim()
          val b = body.trim()
          when {
            t.length < 2 -> errorText = "Title / Question is required"
            b.length < 4 -> errorText = "Content / Answer must be at least 4 characters"
            else ->
              onSave(
                initial?.id,
                slug,
                t,
                pageType,
                categoryLabel.ifBlank { "General" },
                b,
                published,
                sortOrderText.toLongOrNull() ?: nextSortOrder,
              )
          }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("admin_save_cms_button"),
      ) {
        Text("Publish")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBookingManageDialog(
  booking: ServiceBooking,
  onDismiss: () -> Unit,
  onSave: (
    bookingId: String,
    status: BookingStatus,
    paymentStatus: String,
    assignedProName: String,
    assignedProPhone: String?,
    adminNote: String?,
  ) -> Unit,
) {
  var status by remember { mutableStateOf(booking.statusEnum) }
  var paymentStatus by remember { mutableStateOf(booking.paymentStatus) }
  var proName by remember { mutableStateOf(booking.assignedProName) }
  var proPhone by remember { mutableStateOf(booking.assignedProPhone.orEmpty()) }
  var adminNote by remember { mutableStateOf(booking.adminNote.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Column {
        Text("Manage Order ${booking.id}", style = MaterialTheme.typography.titleLarge)
        Text(
          text = "${booking.serviceTitle} • ₹${booking.finalTotal}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("SRM Order Status", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          BookingStatus.entries.forEach { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        Text("Payment Status", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("Pending", "Paid", "Refunded").forEach { ps ->
            FilterChip(
              selected = paymentStatus == ps,
              onClick = { paymentStatus = ps },
              label = { Text(ps, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = proName,
          onValueChange = { proName = it },
          label = { Text("Assigned Specialist Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = proPhone,
          onValueChange = { proPhone = it },
          label = { Text("Specialist Phone") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = adminNote,
          onValueChange = { adminNote = it },
          label = { Text("SRM Dispatch Note") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            booking.id,
            status,
            paymentStatus,
            proName,
            proPhone.trim().takeIf { it.isNotEmpty() },
            adminNote.trim().takeIf { it.isNotEmpty() },
          )
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("admin_save_booking_button"),
      ) {
        Text("Update Order")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun AdminInquiryManageDialog(
  inquiry: ContactInquiry,
  onDismiss: () -> Unit,
  onSave: (inquiryId: String, status: String, adminReply: String?) -> Unit,
) {
  var status by remember { mutableStateOf(inquiry.status) }
  var reply by remember { mutableStateOf(inquiry.adminReply.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = { Text("Support Ticket", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(inquiry.subject, style = MaterialTheme.typography.titleSmall)
        Text(
          text = inquiry.message,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Ticket Status", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("OPEN", "IN_PROGRESS", "RESOLVED").forEach { st ->
            FilterChip(
              selected = status == st,
              onClick = { status = st },
              label = { Text(st.replace('_', ' '), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = reply,
          onValueChange = { reply = it },
          label = { Text("Reply visible to customer") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(inquiry.id, status, reply.trim().takeIf { it.isNotEmpty() }) },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp),
      ) {
        Text("Save Ticket")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCustomerCrmDialog(
  customer: UserProfile,
  onDismiss: () -> Unit,
  onSave: (targetUserId: String, crmStage: String, crmNotes: String?) -> Unit,
) {
  var stage by remember {
    mutableStateOf(
      if (customer.crmStage in DefaultCatalogSeed.crmStages) customer.crmStage else "Active"
    )
  }
  var notes by remember { mutableStateOf(customer.crmNotes.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Column {
        Text(customer.displayName, style = MaterialTheme.typography.titleLarge)
        Text(
          text = customer.email.ifBlank { customer.userId },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("CRM Lifecycle Stage", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DefaultCatalogSeed.crmStages.forEach { s ->
            FilterChip(
              selected = stage == s,
              onClick = { stage = s },
              label = { Text(s) },
            )
          }
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Internal CRM Notes") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(customer.userId, stage, notes.trim().takeIf { it.isNotEmpty() }) },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp),
      ) {
        Text("Save CRM")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
