package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CategoryIconKey
import com.example.data.HomeServiceItem
import com.example.data.MarketplaceCatalogData
import com.example.data.ServiceCategory
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.BreadcrumbItem
import com.example.ui.components.HowItWorksSection
import com.example.ui.components.ServiceCard
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

// PAGE 05: Service Details
@Composable
fun ServiceDetailsScreen(
  serviceId: String,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onMarkViewed: (String) -> Unit,
  onOpenHome: () -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenCategory: (String) -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey, String, Long) -> Unit,
  onBookNow: (HomeServiceItem, String, CategoryIconKey, String, Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
  val services = (servicesState as? UiState.Success)?.data.orEmpty()
  val service = services.firstOrNull { it.id == serviceId }
  val category = categories.firstOrNull { it.id == service?.categoryId }
  val categoryName = category?.name ?: "Home Service"
  val iconKey = category?.iconEnum ?: CategoryIconKey.CUSTOM

  LaunchedEffect(serviceId) {
    if (serviceId.isNotBlank()) onMarkViewed(serviceId)
  }

  if (service == null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Service unavailable", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = onOpenAllServices) { Text("Browse All Services") }
      }
    }
    return
  }

  val packages = remember(service.id) { MarketplaceCatalogData.packagesForService(service) }
  var selectedPkg by remember(service.id) { mutableStateOf(packages.first()) }
  val effectivePrice = service.priceAmount + selectedPkg.extraPrice
  val effectiveDuration = service.durationMinutes + selectedPkg.extraMinutes
  val included = remember(iconKey) { MarketplaceCatalogData.includedItemsFor(iconKey) }
  val notIncluded = remember { MarketplaceCatalogData.notIncludedItems() }
  val (proName, _, proRating) = remember(categoryName) { MarketplaceCatalogData.proForCategory(categoryName) }
  val related =
    remember(services, service.id) {
      services.filter { it.id != service.id && it.active && it.categoryId == service.categoryId }
        .ifEmpty { services.filter { it.id != service.id && it.active }.take(3) }
    }
  val serviceFaqs = remember { MarketplaceCatalogData.faqs.take(3) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        BreadcrumbBar(
          items =
            listOf(
              BreadcrumbItem("Home", onOpenHome),
              BreadcrumbItem("Services", onOpenAllServices),
              BreadcrumbItem(categoryName) { category?.id?.let(onOpenCategory) },
              BreadcrumbItem(service.title),
            )
        )
      }

      // Large service photo + summary
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Image(
              painter = painterResource(id = categoryBannerDrawable(iconKey)),
              contentDescription = service.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            )
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = UrbanEaseTokens.extended.offerAccent,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${String.format("%.1f", service.rating)} • 1,240 reviews",
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }
              Text(text = service.title, style = MaterialTheme.typography.headlineSmall)
              Text(
                text = service.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Text(
                  text = "₹$effectivePrice",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "$effectiveDuration mins",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Packages / Variants
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = "Select Package", style = MaterialTheme.typography.titleLarge)
          packages.forEach { pkg ->
            val selected = pkg.id == selectedPkg.id
            val pkgPrice = service.priceAmount + pkg.extraPrice
            Surface(
              color =
                if (selected) UrbanEaseTokens.extended.primaryLight
                else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border =
                BorderStroke(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { selectedPkg = pkg }
                  .testTag("package_option_${pkg.id}"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                RadioButton(selected = selected, onClick = { selectedPkg = pkg })
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = pkg.name, style = MaterialTheme.typography.titleSmall)
                  Text(
                    text = pkg.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = "₹$pkgPrice",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
              }
            }
          }
        }
      }

      // What's Included / Not Included
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "What's included", style = MaterialTheme.typography.titleMedium)
            included.forEach { item ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = UrbanEaseTokens.extended.success,
                  modifier = Modifier.size(18.dp),
                )
                Text(text = item, style = MaterialTheme.typography.bodySmall)
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(text = "What's not included", style = MaterialTheme.typography.titleMedium)
            notIncluded.forEach { item ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = item,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Professional Information Card
      item {
        Surface(
          color = UrbanEaseTokens.extended.successContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surface),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = UrbanEaseTokens.extended.success,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Verified Specialist: $proName", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "★ $proRating rated • Background checked • Sanitized tools",
                style = MaterialTheme.typography.bodySmall,
                color = UrbanEaseTokens.extended.success,
              )
            }
          }
        }
      }

      item { HowItWorksSection() }

      // Customer Reviews
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = "Customer Reviews", style = MaterialTheme.typography.titleLarge)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(MarketplaceCatalogData.sampleReviews) { r ->
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.width(250.dp),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("★ ${r.rating} • ${r.reviewerName}", style = MaterialTheme.typography.labelMedium)
                  Text("\"${r.comment}\"", style = MaterialTheme.typography.bodySmall)
                  Text("${r.city} • ${r.dateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        }
      }

      // FAQ
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            serviceFaqs.forEachIndexed { idx, faq ->
              var expanded by remember { mutableStateOf(idx == 0) }
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(faq.question, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                  Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                  )
                }
                AnimatedVisibility(visible = expanded) {
                  Text(
                    faq.answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                  )
                }
              }
              if (idx < serviceFaqs.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              }
            }
          }
        }
      }

      // Related Services
      if (related.isNotEmpty()) {
        item { Text(text = "Related Services", style = MaterialTheme.typography.titleLarge) }
        items(related, key = { "rel_${it.id}" }) { rel ->
          val relCat = categories.firstOrNull { it.id == rel.categoryId }
          val relCatName = relCat?.name ?: categoryName
          val relIcon = relCat?.iconEnum ?: iconKey
          ServiceCard(
            service = rel,
            categoryName = relCatName,
            onBookClick = { onBookNow(rel, relCatName, relIcon, "Standard Service", rel.priceAmount) },
            onAddToCartClick = { onAddToCart(rel, relCatName, relIcon, "Standard Service", rel.priceAmount) },
            onOpenDetails = { onServiceClick(rel) },
            iconKey = relIcon,
          )
        }
      }
    }

    // Sticky Bottom CTA Bar
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "₹$effectivePrice",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = selectedPkg.name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedButton(
          onClick = { onAddToCart(service, categoryName, iconKey, selectedPkg.name, effectivePrice) },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.height(46.dp).testTag("details_add_to_cart"),
        ) {
          Text("Add to Cart")
        }
        Button(
          onClick = { onBookNow(service, categoryName, iconKey, selectedPkg.name, effectivePrice) },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.height(46.dp).testTag("details_book_now"),
        ) {
          Text("Book Now")
        }
      }
    }
  }
}
