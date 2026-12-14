package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BookingStatus
import com.example.data.CategoryGroup
import com.example.data.CategoryIconKey
import com.example.data.DefaultCatalogSeed
import com.example.data.HomeServiceItem
import com.example.data.ServiceCategory
import com.example.ui.theme.UrbanEaseTokens

fun categoryIcon(key: CategoryIconKey): ImageVector =
  when (key) {
    CategoryIconKey.PLUMBING -> Icons.Rounded.Plumbing
    CategoryIconKey.ELECTRICAL -> Icons.Rounded.ElectricalServices
    CategoryIconKey.PAINTING -> Icons.Rounded.FormatPaint
    CategoryIconKey.SALON -> Icons.Rounded.Spa
    CategoryIconKey.CLEANING -> Icons.Rounded.CleaningServices
    CategoryIconKey.APPLIANCE -> Icons.Rounded.Kitchen
    CategoryIconKey.CARPENTRY -> Icons.Rounded.Carpenter
    CategoryIconKey.PEST_CONTROL -> Icons.Rounded.BugReport
    CategoryIconKey.CUSTOM -> Icons.Rounded.Build
  }

@Composable
fun categoryAccentColor(key: CategoryIconKey): Color =
  when (key) {
    CategoryIconKey.SALON, CategoryIconKey.CLEANING -> UrbanEaseTokens.extended.success
    else -> MaterialTheme.colorScheme.primary
  }

fun categoryBannerDrawable(key: CategoryIconKey): Int =
  when (key) {
    CategoryIconKey.SALON -> R.drawable.img_salon_banner_1797086240710
    CategoryIconKey.PAINTING, CategoryIconKey.CARPENTRY -> R.drawable.img_paint_banner_1797086242438
    CategoryIconKey.PLUMBING,
    CategoryIconKey.ELECTRICAL,
    CategoryIconKey.APPLIANCE -> R.drawable.img_repair_banner_1797086240186
    else -> R.drawable.img_hero_home_1797086240265
  }

@Composable
fun ServiceCard(
  service: HomeServiceItem,
  categoryName: String,
  onBookClick: () -> Unit,
  onScheduleClick: (() -> Unit)? = null,
  onAddToCartClick: (() -> Unit)? = null,
  onOpenDetails: (() -> Unit)? = null,
  showImageHeader: Boolean = false,
  iconKey: CategoryIconKey = CategoryIconKey.CUSTOM,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .then(if (onOpenDetails != null) Modifier.clickable(onClick = onOpenDetails) else Modifier)
        .testTag("service_card_${service.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column {
      if (showImageHeader) {
        Image(
          painter = painterResource(id = categoryBannerDrawable(iconKey)),
          contentDescription = service.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
        )
      }
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = UrbanEaseTokens.extended.primaryLight,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = categoryName,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = UrbanEaseTokens.extended.offerAccent,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${String.format("%.1f", service.rating)} (1.2k)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Text(
          text = service.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = service.shortDescription,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = service.priceLabel,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${service.durationMinutes} min",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (onAddToCartClick != null) {
            OutlinedIconButton(
              onClick = onAddToCartClick,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier =
                Modifier.size(44.dp)
                  .minimumInteractiveComponentSize()
                  .testTag("add_to_cart_${service.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddShoppingCart,
                contentDescription = "Add ${service.title} to cart",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          if (onScheduleClick != null) {
            OutlinedButton(
              onClick = onScheduleClick,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
              modifier =
                Modifier.weight(1f)
                  .height(44.dp)
                  .minimumInteractiveComponentSize()
                  .testTag("schedule_service_${service.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Schedule", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
          }
          Button(
            onClick = onBookClick,
            shape = RoundedCornerShape(10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier =
              Modifier.weight(1f)
                .height(44.dp)
                .minimumInteractiveComponentSize()
                .testTag("book_service_${service.id}"),
          ) {
            Text("Order Now", style = MaterialTheme.typography.labelLarge, maxLines = 1)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleServiceDialog(
  service: HomeServiceItem?,
  categoryName: String?,
  initialDate: String,
  initialTimeSlot: String,
  confirmLabel: String = "Confirm & Order",
  onDismiss: () -> Unit,
  onConfirm: (date: String, timeSlot: String) -> Unit,
) {
  var selectedDate by remember {
    mutableStateOf(
      if (initialDate in DefaultCatalogSeed.visitDates) initialDate
      else DefaultCatalogSeed.visitDates.first()
    )
  }
  var selectedSlot by remember {
    mutableStateOf(
      if (initialTimeSlot in DefaultCatalogSeed.timeSlots) initialTimeSlot
      else DefaultCatalogSeed.timeSlots.first()
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = if (service != null) "Schedule ${service.title}" else "Choose Arrival Time",
          style = MaterialTheme.typography.titleLarge,
        )
        if (service != null && categoryName != null) {
          Text(
            text = "$categoryName • ${service.priceLabel} • ${service.durationMinutes} min",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        } else {
          Text(
            text = "Tell us when you need the specialist to arrive",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(text = "Select Date", style = MaterialTheme.typography.labelLarge)
        }
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DefaultCatalogSeed.visitDates.forEach { d ->
            FilterChip(
              selected = selectedDate == d,
              onClick = { selectedDate = d },
              label = { Text(d) },
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(text = "When should the pro arrive?", style = MaterialTheme.typography.labelLarge)
        }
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
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(selectedDate, selectedSlot) },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("schedule_dialog_confirm"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun StatusChip(status: BookingStatus) {
  val (bg, fg) =
    when (status) {
      BookingStatus.SCHEDULED ->
        UrbanEaseTokens.extended.primaryLight to MaterialTheme.colorScheme.primary
      BookingStatus.CONFIRMED, BookingStatus.COMPLETED ->
        UrbanEaseTokens.extended.successContainer to UrbanEaseTokens.extended.success
      BookingStatus.CANCELLED ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
  Surface(color = bg, shape = RoundedCornerShape(50)) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun CityPickerDialog(
  currentCity: String,
  cities: List<String> = DefaultCatalogSeed.cities,
  onDismiss: () -> Unit,
  onSelectCity: (String) -> Unit,
) {
  val safeCities = cities.ifEmpty { DefaultCatalogSeed.cities }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = { Text("Select Service City", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        safeCities.forEach { city ->
          val selected = city.equals(currentCity, ignoreCase = true)
          Surface(
            color =
              if (selected) UrbanEaseTokens.extended.primaryLight
              else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border =
              BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectCity(city) }
                .minimumInteractiveComponentSize(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = city,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
  initial: ServiceCategory?,
  nextSortOrder: Long,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ) -> Unit,
) {
  var name by remember { mutableStateOf(initial?.name ?: "") }
  var description by remember { mutableStateOf(initial?.shortDescription ?: "") }
  var iconKey by remember { mutableStateOf(initial?.iconEnum ?: CategoryIconKey.CUSTOM) }
  var group by remember { mutableStateOf(initial?.groupEnum ?: CategoryGroup.REPAIR) }
  var active by remember { mutableStateOf(initial?.active ?: true) }
  var featured by remember { mutableStateOf(initial?.featured ?: true) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = if (initial == null) "New Service Category" else "Edit Category",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            errorText = null
          },
          label = { Text("Category Name (e.g. Landscaper)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = {
            description = it
            errorText = null
          },
          label = { Text("Short Description (max 140 chars)") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("category_desc_input"),
        )

        Text("Group", style = MaterialTheme.typography.labelLarge)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CategoryGroup.entries.forEach { g ->
            FilterChip(
              selected = group == g,
              onClick = { group = g },
              label = { Text(g.displayName, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }

        Text("Icon", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CategoryIconKey.entries.forEach { k ->
            val selected = iconKey == k
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
              shape = CircleShape,
              modifier = Modifier.size(44.dp).clip(CircleShape).clickable { iconKey = k },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = categoryIcon(k),
                  contentDescription = k.label,
                  tint =
                    if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Active in Catalog", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = active, onCheckedChange = { active = it })
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Featured on Home Grid", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = featured, onCheckedChange = { featured = it })
        }

        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val n = name.trim()
          val d = description.trim()
          when {
            n.length !in 2..50 -> errorText = "Name must be 2–50 characters"
            d.length !in 4..140 -> errorText = "Description must be 4–140 characters"
            else -> onSave(n, d, iconKey, group, initial?.sortOrder ?: nextSortOrder, active, featured)
          }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("save_category_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun ServiceEditorDialog(
  categories: List<ServiceCategory>,
  initialCategoryId: String?,
  initialService: HomeServiceItem?,
  onDismiss: () -> Unit,
  onSave: (
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
  ) -> Unit,
) {
  var selectedCategoryId by remember {
    mutableStateOf(
      initialService?.categoryId ?: initialCategoryId ?: categories.firstOrNull()?.id.orEmpty()
    )
  }
  var title by remember { mutableStateOf(initialService?.title ?: "") }
  var description by remember { mutableStateOf(initialService?.shortDescription ?: "") }
  var priceText by remember {
    mutableStateOf((initialService?.priceAmount ?: 399L).toString())
  }
  var durationText by remember {
    mutableStateOf((initialService?.durationMinutes ?: 45L).toString())
  }
  var featured by remember { mutableStateOf(initialService?.featured ?: false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = if (initialService == null) "Add Service" else "Edit Service",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Category", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { cat ->
            FilterChip(
              selected = selectedCategoryId == cat.id,
              onClick = { selectedCategoryId = cat.id },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Category,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text(cat.name) },
            )
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            errorText = null
          },
          label = { Text("Service Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("service_title_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = {
            description = it
            errorText = null
          },
          label = { Text("Short Description") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("service_desc_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Price (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = durationText,
            onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Mins") },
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
          Text("Feature in Most Booked", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = featured, onCheckedChange = { featured = it })
        }

        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val t = title.trim()
          val d = description.trim()
          val price = priceText.toLongOrNull() ?: -1L
          val dur = durationText.toLongOrNull() ?: -1L
          when {
            selectedCategoryId.isBlank() -> errorText = "Select a category first"
            t.length !in 2..70 -> errorText = "Title must be 2–70 characters"
            d.length !in 4..160 -> errorText = "Description must be 4–160 characters"
            price < 0L -> errorText = "Enter a valid price"
            dur < 5L -> errorText = "Duration must be at least 5 minutes"
            else -> onSave(selectedCategoryId, t, d, price, dur, featured)
          }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(44.dp).testTag("save_service_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
