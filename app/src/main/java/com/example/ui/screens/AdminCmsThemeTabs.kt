package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.CmsPageItem
import com.example.data.DarkThemeMode
import com.example.data.DefaultCatalogSeed
import com.example.data.StorefrontConfig
import com.example.ui.theme.PureWhite
import com.example.ui.theme.parseHexColorOrNull

// Tab 5: Pages & WordPress-style CMS Content
@Composable
fun AdminPagesCmsTab(
  storeConfig: StorefrontConfig,
  cmsPages: List<CmsPageItem>,
  onSaveStorefrontConfig: (StorefrontConfig) -> Unit,
  onAddCmsPage: () -> Unit,
  onEditCmsPage: (CmsPageItem) -> Unit,
  onToggleCmsPublished: (CmsPageItem, Boolean) -> Unit,
  onDeleteCmsPage: (CmsPageItem) -> Unit,
) {
  var brandName by remember { mutableStateOf(storeConfig.brandName) }
  var tagline by remember { mutableStateOf(storeConfig.tagline) }
  var heroHeading by remember { mutableStateOf(storeConfig.heroHeading) }
  var heroSubtitle by remember { mutableStateOf(storeConfig.heroSubtitle) }
  var announcementActive by remember { mutableStateOf(storeConfig.announcementActive) }
  var announcementText by remember { mutableStateOf(storeConfig.announcementText.orEmpty()) }
  var aboutHeadline by remember { mutableStateOf(storeConfig.aboutHeadline) }
  var aboutBody by remember { mutableStateOf(storeConfig.aboutBody) }
  var supportPhone by remember { mutableStateOf(storeConfig.supportPhone) }
  var supportEmail by remember { mutableStateOf(storeConfig.supportEmail) }
  var supportHours by remember { mutableStateOf(storeConfig.supportHours) }
  var supportHq by remember { mutableStateOf(storeConfig.supportHq) }
  var showOffers by remember { mutableStateOf(storeConfig.showOffersSection) }
  var showReviews by remember { mutableStateOf(storeConfig.showReviewsSection) }
  var showFaq by remember { mutableStateOf(storeConfig.showFaqSection) }

  LaunchedEffect(storeConfig) {
    brandName = storeConfig.brandName
    tagline = storeConfig.tagline
    heroHeading = storeConfig.heroHeading
    heroSubtitle = storeConfig.heroSubtitle
    announcementActive = storeConfig.announcementActive
    announcementText = storeConfig.announcementText.orEmpty()
    aboutHeadline = storeConfig.aboutHeadline
    aboutBody = storeConfig.aboutBody
    supportPhone = storeConfig.supportPhone
    supportEmail = storeConfig.supportEmail
    supportHours = storeConfig.supportHours
    supportHq = storeConfig.supportHq
    showOffers = storeConfig.showOffersSection
    showReviews = storeConfig.showReviewsSection
    showFaq = storeConfig.showFaqSection
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = "Storefront Copy & Sections", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = heroHeading, onValueChange = { heroHeading = it }, label = { Text("Home Hero Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = heroSubtitle, onValueChange = { heroSubtitle = it }, label = { Text("Home Hero Subtitle") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Announcement Banner", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = announcementActive, onCheckedChange = { announcementActive = it })
          }
          if (announcementActive) {
            OutlinedTextField(value = announcementText, onValueChange = { announcementText = it }, label = { Text("Announcement Text") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          }

          OutlinedTextField(value = aboutHeadline, onValueChange = { aboutHeadline = it }, label = { Text("About Us Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = aboutBody, onValueChange = { aboutBody = it }, label = { Text("About Us Description") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Support Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = supportHours, onValueChange = { supportHours = it }, label = { Text("Support Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = supportHq, onValueChange = { supportHq = it }, label = { Text("HQ Address") }, maxLines = 2, modifier = Modifier.fillMaxWidth())

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Offers Banner on Home", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showOffers, onCheckedChange = { showOffers = it })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Customer Reviews", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showReviews, onCheckedChange = { showReviews = it })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show FAQ Section on Home", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showFaq, onCheckedChange = { showFaq = it })
          }

          Button(
            onClick = {
              onSaveStorefrontConfig(
                storeConfig.copy(
                  brandName = brandName,
                  tagline = tagline,
                  heroHeading = heroHeading,
                  heroSubtitle = heroSubtitle,
                  announcementActive = announcementActive,
                  announcementText = announcementText.trim().takeIf { it.isNotEmpty() },
                  aboutHeadline = aboutHeadline,
                  aboutBody = aboutBody,
                  supportPhone = supportPhone,
                  supportEmail = supportEmail,
                  supportHours = supportHours,
                  supportHq = supportHq,
                  showOffersSection = showOffers,
                  showReviewsSection = showReviews,
                  showFaqSection = showFaq,
                )
              )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_publish_cms_button"),
          ) {
            Text("Publish Storefront Content")
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("CMS Pages & FAQs (${cmsPages.size})", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onAddCmsPage, shape = RoundedCornerShape(10.dp), modifier = Modifier.testTag("admin_add_cms_page_button")) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add")
        }
      }
    }

    items(cmsPages, key = { it.id }) { pg ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("${pg.pageType} • ${pg.categoryLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(pg.title, style = MaterialTheme.typography.titleSmall)
          }
          Switch(checked = pg.published, onCheckedChange = { onToggleCmsPublished(pg, it) })
          IconButton(onClick = { onEditCmsPage(pg) }) {
            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${pg.title}")
          }
          IconButton(onClick = { onDeleteCmsPage(pg) }) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${pg.title}", tint = MaterialTheme.colorScheme.error)
          }
        }
      }
    }
  }
}

// Tab 6: Theme, Payment Methods, Tax, Cities & Admin Security
private val PRESET_BRAND_COLORS =
  listOf(
    "#6E42C1" to "Urban Purple",
    "#0F766E" to "Teal Studio",
    "#1D4ED8" to "Royal Blue",
    "#C2410C" to "Warm Terracotta",
    "#15803D" to "Emerald Fresh",
    "#BE185D" to "Berry Rose",
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminThemePayTab(
  storeConfig: StorefrontConfig,
  onSaveStorefrontConfig: (StorefrontConfig) -> Unit,
  onChangeAdminPassword: (String, String) -> Unit,
) {
  var primaryHex by remember { mutableStateOf(storeConfig.primaryColorHex) }
  var defaultTheme by remember { mutableStateOf(storeConfig.defaultThemeModeEnum) }
  var enabledPayments by remember { mutableStateOf(storeConfig.enabledPaymentMethods) }
  var taxText by remember { mutableStateOf(storeConfig.taxPercent.toString()) }
  var cities by remember { mutableStateOf(storeConfig.enabledCities) }
  var newCityInput by remember { mutableStateOf("") }

  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }

  LaunchedEffect(storeConfig) {
    primaryHex = storeConfig.primaryColorHex
    defaultTheme = storeConfig.defaultThemeModeEnum
    enabledPayments = storeConfig.enabledPaymentMethods
    taxText = storeConfig.taxPercent.toString()
    cities = storeConfig.enabledCities
  }

  val previewColor = parseHexColorOrNull(primaryHex) ?: MaterialTheme.colorScheme.primary

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Brand Theme & Colors", style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            PRESET_BRAND_COLORS.forEach { (hex, label) ->
              val c = parseHexColorOrNull(hex) ?: Color(0xFF6E42C1)
              val selected = primaryHex.equals(hex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                    .clickable { primaryHex = hex },
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(Icons.Rounded.Check, contentDescription = label, tint = PureWhite, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(previewColor))
            OutlinedTextField(
              value = primaryHex,
              onValueChange = { primaryHex = it.uppercase().take(7) },
              label = { Text("Primary Hex (#6E42C1)") },
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("admin_theme_hex_input"),
            )
          }

          Text("Default Storefront Theme Mode", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DarkThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = defaultTheme == mode,
                onClick = { defaultTheme = mode },
                label = { Text(mode.label) },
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Checkout Payment Methods & Tax", style = MaterialTheme.typography.titleMedium)
          DefaultCatalogSeed.paymentMethods.forEach { method ->
            val enabled = method in enabledPayments
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(method, style = MaterialTheme.typography.bodyMedium)
              Switch(
                checked = enabled,
                onCheckedChange = { checked ->
                  enabledPayments =
                    if (checked) (enabledPayments + method).distinct()
                    else enabledPayments.filterNot { it == method }.ifEmpty { listOf(method) }
                },
              )
            }
          }
          OutlinedTextField(
            value = taxText,
            onValueChange = { taxText = it.filter { c -> c.isDigit() } },
            label = { Text("Checkout Tax & Protection Fee (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("admin_tax_percent_input"),
          )

          Text("Supported Service Cities", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cities.forEach { city ->
              Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                Row(
                  modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(city, style = MaterialTheme.typography.labelSmall)
                  if (cities.size > 1) {
                    IconButton(
                      onClick = { cities = cities.filterNot { it == city } },
                      modifier = Modifier.size(22.dp),
                    ) {
                      Icon(Icons.Rounded.Close, contentDescription = "Remove $city", modifier = Modifier.size(14.dp))
                    }
                  }
                }
              }
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
              value = newCityInput,
              onValueChange = { newCityInput = it },
              label = { Text("Add City") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            Button(
              onClick = {
                val c = newCityInput.trim()
                if (c.length >= 2 && c !in cities) {
                  cities = cities + c
                  newCityInput = ""
                }
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(48.dp),
            ) {
              Text("Add")
            }
          }

          Button(
            onClick = {
              onSaveStorefrontConfig(
                storeConfig.copy(
                  primaryColorHex = primaryHex,
                  defaultThemeMode = defaultTheme.name,
                  enabledPaymentMethods = enabledPayments,
                  taxPercent = (taxText.toLongOrNull() ?: 5L).coerceIn(0L, 30L),
                  enabledCities = cities,
                )
              )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_publish_theme_pay_button"),
          ) {
            Text("Publish Theme & Payment Settings")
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
          Text("Admin Portal Security", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("New Admin Password (min 6 chars)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm New Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Button(
            onClick = {
              onChangeAdminPassword(newPassword, confirmPassword)
              newPassword = ""
              confirmPassword = ""
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp),
          ) {
            Text("Update Admin Password")
          }
        }
      }
    }
  }
}
