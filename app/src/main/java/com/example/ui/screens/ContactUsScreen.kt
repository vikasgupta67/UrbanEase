package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ContactInquiry
import com.example.data.LegalPolicyType
import com.example.data.StorefrontConfig
import com.example.data.UserProfile
import com.example.ui.components.MarketplaceFooter
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

// PAGE 16: Contact Us
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactUsScreen(
  isSignedIn: Boolean,
  profile: UserProfile?,
  inquiriesState: UiState<List<ContactInquiry>>,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  onRequireSignIn: () -> Unit,
  onSubmitInquiry: (
    senderName: String?,
    senderEmail: String?,
    subject: String,
    topic: String,
    message: String,
    phone: String?,
  ) -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val topics = remember {
    listOf("Booking Help", "Category Request", "Partner With Us", "Billing", "Feedback")
  }
  var selectedTopic by remember { mutableStateOf(topics.first()) }
  var senderName by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
  var senderEmail by remember(profile) { mutableStateOf(profile?.email.orEmpty()) }
  var subject by remember { mutableStateOf("") }
  var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
  var message by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val inquiries = (inquiriesState as? UiState.Success)?.data.orEmpty()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = "Get in Touch", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Reach UrbanEase customer care anytime for bookings, refunds, or partner inquiries.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          ContactInfoRow(Icons.Rounded.Call, "24/7 Helpline", storeConfig.supportPhone)
          ContactInfoRow(Icons.Rounded.Email, "Email Support", storeConfig.supportEmail)
          ContactInfoRow(Icons.Rounded.Schedule, "Service Hours", storeConfig.supportHours)
          ContactInfoRow(Icons.Rounded.LocationOn, "Office Address", storeConfig.supportHq)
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(text = "Send us a message", style = MaterialTheme.typography.titleMedium)

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            topics.forEach { t ->
              FilterChip(
                selected = selectedTopic == t,
                onClick = { selectedTopic = t },
                label = { Text(t, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }

          OutlinedTextField(
            value = senderName,
            onValueChange = { senderName = it },
            label = { Text("Your Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = senderEmail,
            onValueChange = { senderEmail = it },
            label = { Text("Email Address") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = subject,
            onValueChange = {
              subject = it
              errorText = null
            },
            label = { Text("Subject") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("contact_subject_input"),
          )

          OutlinedTextField(
            value = message,
            onValueChange = {
              message = it
              errorText = null
            },
            label = { Text("Message") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth().testTag("contact_message_input"),
          )

          if (errorText != null) {
            Text(
              text = errorText!!,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }

          Button(
            onClick = {
              if (!isSignedIn) {
                onRequireSignIn()
                return@Button
              }
              val s = subject.trim()
              val m = message.trim()
              when {
                s.length < 2 -> errorText = "Please enter a brief subject"
                m.length < 5 -> errorText = "Message should be at least 5 characters"
                else -> {
                  onSubmitInquiry(
                    senderName.trim().ifEmpty { null },
                    senderEmail.trim().ifEmpty { null },
                    s,
                    selectedTopic,
                    m,
                    phone.trim().ifEmpty { null },
                  )
                  subject = ""
                  message = ""
                }
              }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("contact_submit_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(if (isSignedIn) "Submit Inquiry" else "Sign In to Submit Inquiry")
          }
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onOpenHelpSupport,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        Text("Visit Help & Support Center")
      }
    }

    if (inquiries.isNotEmpty()) {
      item {
        Text(
          text = "Your Recent Inquiries (${inquiries.size})",
          style = MaterialTheme.typography.titleMedium,
        )
      }
      items(inquiries, key = { it.id }) { inq ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = inq.topic, style = MaterialTheme.typography.labelMedium)
              Surface(
                color = UrbanEaseTokens.extended.successContainer,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = inq.status,
                  style = MaterialTheme.typography.labelSmall,
                  color = UrbanEaseTokens.extended.success,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(text = inq.subject, style = MaterialTheme.typography.titleSmall)
            Text(
              text = inq.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!inq.adminReply.isNullOrBlank()) {
              Surface(
                color = UrbanEaseTokens.extended.primaryLight,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
              ) {
                Text(
                  text = "Support Reply: ${inq.adminReply}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }
        }
      }
    }

    item {
      MarketplaceFooter(
        onOpenAllServices = onOpenAllServices,
        onOpenOffers = onOpenOffers,
        onOpenAboutUs = onOpenAboutUs,
        onOpenContactUs = {},
        onOpenHelpSupport = onOpenHelpSupport,
        onOpenFaq = onOpenFaq,
        onOpenLegal = onOpenLegal,
        storeConfig = storeConfig,
      )
    }
  }
}

@Composable
private fun ContactInfoRow(icon: ImageVector, label: String, value: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(20.dp),
    )
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
  }
}
