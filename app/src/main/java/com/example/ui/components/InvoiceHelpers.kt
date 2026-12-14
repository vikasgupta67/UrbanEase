package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ServiceBooking
import com.example.ui.theme.UrbanEaseTokens

fun buildInvoiceText(
  bookings: List<ServiceBooking>,
  fallbackName: String? = null,
  fallbackEmail: String? = null,
  fallbackPhone: String? = null,
): String {
  val primary = bookings.firstOrNull() ?: return ""
  val name = primary.customerName?.takeIf { it.isNotBlank() } ?: fallbackName.orEmpty().ifBlank { "Customer" }
  val email = primary.customerEmail?.takeIf { it.isNotBlank() } ?: fallbackEmail.orEmpty()
  val phone = primary.customerPhone?.takeIf { it.isNotBlank() } ?: fallbackPhone.orEmpty()

  val subtotal = bookings.sumOf { it.priceAmount * it.quantity }
  val discount = bookings.sumOf { it.discountAmount }
  val taxes = bookings.sumOf { it.taxAmount }
  val grandTotal =
    bookings.sumOf { bk -> if (bk.finalTotal > 0L) bk.finalTotal else (bk.priceAmount * bk.quantity) }

  return buildString {
    appendLine("UrbanEase Home Services — Tax Invoice")
    appendLine("Invoice #: INV-${primary.id}")
    appendLine("Booking ID: ${primary.id}")
    appendLine("----------------------------------------")
    appendLine("Customer: $name")
    if (email.isNotBlank()) appendLine("Email: $email")
    if (phone.isNotBlank()) appendLine("Mobile: $phone")
    appendLine("Address (${primary.addressType}): ${primary.address}")
    appendLine("Schedule: ${primary.scheduledDate} • ${primary.timeSlot}")
    appendLine("Assigned Pro: ${primary.assignedProName} (★ ${primary.assignedProRating})")
    appendLine("----------------------------------------")
    appendLine("Services Booked:")
    bookings.forEach { bk ->
      val lineTotal = if (bk.finalTotal > 0L) bk.finalTotal else (bk.priceAmount * bk.quantity)
      appendLine("• ${bk.serviceTitle} (${bk.categoryName}) × ${bk.quantity} — ₹$lineTotal")
    }
    appendLine("----------------------------------------")
    appendLine("Item Subtotal: ₹$subtotal")
    if (discount > 0L) appendLine("Coupon Discount: -₹$discount")
    appendLine("Taxes & Protection (5%): ₹$taxes")
    appendLine("Total Payable: ₹$grandTotal")
    appendLine("Payment Mode: ${primary.paymentMethod} (${primary.paymentStatus})")
    appendLine("----------------------------------------")
    appendLine("Thank you for choosing UrbanEase!")
    append("Helpline: +91 1800-209-4500 • care@urbanease.home")
  }
}

fun launchEmailInvoice(
  context: Context,
  recipientEmail: String,
  subject: String,
  body: String,
): Boolean {
  val cleanEmail = recipientEmail.trim()
  val mailtoIntent =
    Intent(Intent.ACTION_SENDTO).apply {
      data = Uri.parse("mailto:${Uri.encode(cleanEmail)}")
      if (cleanEmail.isNotEmpty()) {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
      }
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_TEXT, body)
    }
  return try {
    context.startActivity(mailtoIntent)
    true
  } catch (_: ActivityNotFoundException) {
    val fallback =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        if (cleanEmail.isNotEmpty()) {
          putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
        }
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
      }
    try {
      context.startActivity(Intent.createChooser(fallback, "Send Invoice via Email"))
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }
}

fun launchWhatsAppInvoice(
  context: Context,
  phone: String,
  invoiceText: String,
): Boolean {
  val digits = phone.filter { it.isDigit() }
  val waNumber =
    when {
      digits.length == 10 -> "91$digits"
      digits.startsWith("0") && digits.length == 11 -> "91${digits.drop(1)}"
      else -> digits
    }
  val uri =
    if (waNumber.isNotEmpty()) {
      Uri.parse("https://wa.me/$waNumber?text=${Uri.encode(invoiceText)}")
    } else {
      Uri.parse("https://wa.me/?text=${Uri.encode(invoiceText)}")
    }

  val whatsappDirect =
    Intent(Intent.ACTION_VIEW, uri).apply { setPackage("com.whatsapp") }
  try {
    context.startActivity(whatsappDirect)
    return true
  } catch (_: ActivityNotFoundException) {
    // Fallback to browser / WhatsApp Business / link handler
  }

  val browserIntent = Intent(Intent.ACTION_VIEW, uri)
  try {
    context.startActivity(browserIntent)
    return true
  } catch (_: ActivityNotFoundException) {
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, invoiceText)
      }
    return try {
      context.startActivity(Intent.createChooser(shareIntent, "Send Invoice on WhatsApp"))
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }
}

@Composable
fun InvoiceDeliveryButtons(
  bookings: List<ServiceBooking>,
  fallbackName: String? = null,
  fallbackEmail: String? = null,
  fallbackPhone: String? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val primary = bookings.firstOrNull() ?: return
  val email = primary.customerEmail?.takeIf { it.isNotBlank() } ?: fallbackEmail.orEmpty()
  val phone = primary.customerPhone?.takeIf { it.isNotBlank() } ?: fallbackPhone.orEmpty()
  val invoiceText =
    remember(bookings, fallbackName, fallbackEmail, fallbackPhone) {
      buildInvoiceText(bookings, fallbackName, fallbackEmail, fallbackPhone)
    }
  var statusNote by remember { mutableStateOf<String?>(null) }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Button(
      onClick = {
        val ok =
          launchEmailInvoice(
            context = context,
            recipientEmail = email,
            subject = "UrbanEase Tax Invoice #INV-${primary.id}",
            body = invoiceText,
          )
        statusNote =
          if (ok) "Opening email app for ${email.ifBlank { "your invoice" }}..."
          else "No email app found on this device to send INV-${primary.id}."
      },
      shape = RoundedCornerShape(10.dp),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
      modifier = Modifier.fillMaxWidth().height(46.dp).testTag("invoice_email_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Email,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = if (email.isNotBlank()) "Email Invoice ($email)" else "Email Invoice",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }

    OutlinedButton(
      onClick = {
        val ok =
          launchWhatsAppInvoice(
            context = context,
            phone = phone,
            invoiceText = invoiceText,
          )
        statusNote =
          if (ok) "Opening WhatsApp invoice for ${phone.ifBlank { "your mobile" }}..."
          else "WhatsApp or a browser is unavailable on this device."
      },
      shape = RoundedCornerShape(10.dp),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
      border = BorderStroke(1.dp, UrbanEaseTokens.extended.success),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = UrbanEaseTokens.extended.success),
      modifier = Modifier.fillMaxWidth().height(46.dp).testTag("invoice_whatsapp_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.Send,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = if (phone.isNotBlank()) "WhatsApp Invoice ($phone)" else "Send Invoice on WhatsApp",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }

    if (statusNote != null) {
      Text(
        text = statusNote!!,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp),
      )
    }
  }
}
