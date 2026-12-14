package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryIconKey
import com.example.data.CouponOffer
import com.example.data.FaqEntry
import com.example.data.HomeServiceItem
import com.example.data.LegalPolicyType
import com.example.data.MarketplaceCatalogData
import com.example.data.ServiceCategory
import com.example.data.StorefrontConfig
import com.example.ui.components.HowItWorksSection
import com.example.ui.components.MarketplaceFooter
import com.example.ui.components.ScheduleServiceDialog
import com.example.ui.components.ServiceCard
import com.example.ui.components.WhyChooseUsSection
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  city: String,
  searchQuery: String,
  preferredDate: String,
  preferredTimeSlot: String,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  recentlyViewedIds: List<String>,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  offers: List<CouponOffer> = MarketplaceCatalogData.offers,
  faqs: List<FaqEntry> = MarketplaceCatalogData.faqs,
  onSearchQueryChange: (String) -> Unit,
  onOpenSearchResults: () -> Unit,
  onUpdateSchedulePreference: (date: String, timeSlot: String) -> Unit,
  onCategoryClick: (ServiceCategory) -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onOrderServiceNow: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onScheduleServiceOrder: (HomeServiceItem, String, CategoryIconKey, String, String) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenServiceListing: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val services = (servicesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val categoryMap = remember(categories) { categories.associateBy { it.id } }

  var selectedHomeCategoryId by remember { mutableStateOf<String?>(null) }
  var scheduleDialogTarget by remember {
    mutableStateOf<Triple<HomeServiceItem, String, CategoryIconKey>?>(null)
  }
  var showArrivalTimeDialog by remember { mutableStateOf(false) }

  val query = searchQuery.trim()
  val filteredCategories =
    remember(categories, query) {
      if (query.isBlank()) categories
      else categories.filter {
        it.name.contains(query, ignoreCase = true) ||
          it.shortDescription.contains(query, ignoreCase = true)
      }
    }
  val filteredServices =
    remember(services, query) {
      if (query.isBlank()) services
      else services.filter {
        it.title.contains(query, ignoreCase = true) ||
          it.shortDescription.contains(query, ignoreCase = true)
      }
    }

  val homeShowcaseServices =
    remember(services, categories, selectedHomeCategoryId) {
      if (selectedHomeCategoryId != null) {
        services.filter { it.categoryId == selectedHomeCategoryId }
      } else {
        // Curate services across Plumber, Electrician, Painter, Salon, Cleaning & Appliance Repair
        val catOrder = categories.mapIndexed { idx, cat -> cat.id to idx }.toMap()
        val ordered = services.sortedWith(
          compareBy<HomeServiceItem> { catOrder[it.categoryId] ?: 999 }.thenByDescending { it.featured }
        )
        val perCategory = ordered.groupBy { it.categoryId }
        val balanced = categories.mapNotNull { cat -> perCategory[cat.id]?.firstOrNull() }
        balanced.take(6).ifEmpty { services.take(6) }
      }
    }

  val recentServices =
    remember(services, recentlyViewedIds) {
      val map = services.associateBy { it.id }
      recentlyViewedIds.mapNotNull { map[it] }.ifEmpty { services.takeLast(3) }
    }

  val previewFaqs = remember(faqs) { faqs.ifEmpty { MarketplaceCatalogData.faqs }.take(4) }
  val featuredOffer = remember(offers) { offers.firstOrNull { !it.expired } }
  val reviews = remember { MarketplaceCatalogData.sampleReviews }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    // Search Bar (#F7F7F8, 12.dp radius, #EAEAEA border)
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
          Text(
            text = "Search plumber, electrician, painter, salon...",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          IconButton(onClick = onOpenSearchResults) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Search services",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onOpenSearchResults() }),
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
      )
    }

    if (categoriesState is UiState.Loading || servicesState is UiState.Loading) {
      item {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }
    } else if (categoriesState is UiState.Error) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = categoriesState.message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    } else if (query.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Quick matches (${filteredServices.size})",
            style = MaterialTheme.typography.titleMedium,
          )
          TextButton(onClick = onOpenSearchResults) {
            Text("Full Search & Filters", color = MaterialTheme.colorScheme.primary)
          }
        }
      }
      if (filteredCategories.isNotEmpty()) {
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filteredCategories, key = { it.id }) { cat ->
              CategoryTileCard(
                cat = cat,
                onClick = { onCategoryClick(cat) },
                modifier = Modifier.width(108.dp),
              )
            }
          }
        }
      }
      items(filteredServices, key = { it.id }) { svc ->
        val cat = categoryMap[svc.categoryId]
        val catName = cat?.name ?: "Home Service"
        val iconKey = cat?.iconEnum ?: CategoryIconKey.CUSTOM
        ServiceCard(
          service = svc,
          categoryName = catName,
          onBookClick = { onOrderServiceNow(svc, catName, iconKey) },
          onScheduleClick = { scheduleDialogTarget = Triple(svc, catName, iconKey) },
          onAddToCartClick = { onAddToCart(svc, catName, iconKey) },
          onOpenDetails = { onServiceClick(svc) },
          iconKey = iconKey,
        )
      }
    } else {
      // Optional Storefront Announcement Banner
      if (storeConfig.announcementActive && !storeConfig.announcementText.isNullOrBlank()) {
        item {
          Surface(
            color = UrbanEaseTokens.extended.primaryLight,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth().clickable { onOpenOffers() },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalOffer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = storeConfig.announcementText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      // Section 2: Hero Banner with Order Now & Schedule Visit
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Image(
              painter = painterResource(id = R.drawable.img_hero_home_1797086240265),
              contentDescription = "Bright modern home serviced by ${storeConfig.brandName}",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            )
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = UrbanEaseTokens.extended.primaryLight,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "SERVING $city".uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }

              Text(
                text = storeConfig.heroHeading,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Text(
                text = storeConfig.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    val first = services.firstOrNull()
                    if (first != null) {
                      val cat = categoryMap[first.categoryId]
                      onOrderServiceNow(first, cat?.name ?: "Home Service", cat?.iconEnum ?: CategoryIconKey.CUSTOM)
                    } else {
                      onOpenAllServices()
                    }
                  },
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                  modifier = Modifier.weight(1f).height(46.dp).testTag("hero_book_button"),
                ) {
                  Text(
                    text = "Order Now",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                  )
                }

                OutlinedButton(
                  onClick = { showArrivalTimeDialog = true },
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                  modifier = Modifier.weight(1f).height(46.dp).testTag("hero_schedule_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Schedule Time",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Section 3: Popular Service Categories (8 categories)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(text = "Popular Service Categories", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "Plumber, Electrician, Painter, Salon & more",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            TextButton(
              onClick = onOpenAllServices,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = "See all",
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
              )
            }
          }

          val featuredCats = categories.filter { it.featured }.ifEmpty { categories }.take(8)
          FlowRow(
            maxItemsInEachRow = 4,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            featuredCats.forEach { cat ->
              CategoryTileCard(
                cat = cat,
                onClick = { onCategoryClick(cat) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Section 4: Plumber, Electrician & Home Services (Order Now or Schedule Time directly on Home)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(text = "Plumber, Electrician & Services", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "Order now or schedule when our pro should arrive",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            TextButton(
              onClick = onOpenServiceListing,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = "Compare all",
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
              )
            }
          }

          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = selectedHomeCategoryId == null,
              onClick = { selectedHomeCategoryId = null },
              label = { Text("All Popular") },
              modifier = Modifier.testTag("home_filter_all"),
            )
            categories.forEach { cat ->
              FilterChip(
                selected = selectedHomeCategoryId == cat.id,
                onClick = {
                  selectedHomeCategoryId = if (selectedHomeCategoryId == cat.id) null else cat.id
                },
                label = { Text(cat.name) },
                modifier = Modifier.testTag("home_filter_${cat.id}"),
              )
            }
          }
        }
      }

      items(homeShowcaseServices, key = { it.id }) { svc ->
        val cat = categoryMap[svc.categoryId]
        val catName = cat?.name ?: "Home Service"
        val iconKey = cat?.iconEnum ?: CategoryIconKey.CUSTOM
        ServiceCard(
          service = svc,
          categoryName = catName,
          onBookClick = { onOrderServiceNow(svc, catName, iconKey) },
          onScheduleClick = { scheduleDialogTarget = Triple(svc, catName, iconKey) },
          onAddToCartClick = { onAddToCart(svc, catName, iconKey) },
          onOpenDetails = { onServiceClick(svc) },
          iconKey = iconKey,
        )
      }

      // Section 5: Promotional Banner (#FFF3E5 Offer Background + Explore Offer button)
      if (storeConfig.showOffersSection && featuredOffer != null) {
        item {
          Surface(
            color = UrbanEaseTokens.extended.offerContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, UrbanEaseTokens.extended.offerAccent.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth().clickable { onOpenOffers() }.testTag("home_promo_banner"),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.surface),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = UrbanEaseTokens.extended.offerAccent,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = featuredOffer.title,
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Text(
                    text = featuredOffer.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(8.dp),
                  border = BorderStroke(1.dp, UrbanEaseTokens.extended.offerAccent.copy(alpha = 0.4f)),
                ) {
                  Text(
                    text = "CODE: ${featuredOffer.code}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = UrbanEaseTokens.extended.offerAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
                Button(
                  onClick = onOpenOffers,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(40.dp).testTag("home_explore_offer_button"),
                ) {
                  Text("Explore Offer", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // Section 6: Recommended & Recently Viewed Services
      if (recentServices.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text =
                if (recentlyViewedIds.isNotEmpty()) "Recently viewed & recommended"
                else "Recommended for your home",
              style = MaterialTheme.typography.titleLarge,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              items(recentServices, key = { "rec_${it.id}" }) { svc ->
                val cat = categoryMap[svc.categoryId]
                SpotlightBannerCard(
                  title = svc.title,
                  subtitle = "${svc.priceLabel} • ${svc.durationMinutes} min • ★ ${svc.rating}",
                  imageRes =
                    when (cat?.iconEnum ?: CategoryIconKey.CUSTOM) {
                      CategoryIconKey.SALON -> R.drawable.img_salon_banner_1797086240710
                      CategoryIconKey.PAINTING, CategoryIconKey.CARPENTRY ->
                        R.drawable.img_paint_banner_1797086242438
                      CategoryIconKey.PLUMBING,
                      CategoryIconKey.ELECTRICAL,
                      CategoryIconKey.APPLIANCE -> R.drawable.img_repair_banner_1797086240186
                      else -> R.drawable.img_hero_home_1797086240265
                    },
                  onClick = { onServiceClick(svc) },
                )
              }
            }
          }
        }
      }

      // Section 7: Why Choose Us?
      item { WhyChooseUsSection() }

      // Section 8: How It Works (4-step guide)
      item { HowItWorksSection() }

      // Section 9: Customer Reviews
      if (storeConfig.showReviewsSection) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Trusted by households", style = MaterialTheme.typography.titleLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              items(reviews) { review ->
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.width(260.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      repeat(5) {
                        Icon(
                          imageVector = Icons.Rounded.Star,
                          contentDescription = null,
                          tint = UrbanEaseTokens.extended.offerAccent,
                          modifier = Modifier.size(15.dp),
                        )
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = review.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = "\"${review.comment}\"",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 3,
                    )
                    Text(
                      text = "${review.reviewerName} • ${review.city}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Section 10: FAQ Preview
      if (storeConfig.showFaqSection) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Frequently asked questions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
              )
              TextButton(
                onClick = onOpenFaq,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "All FAQs",
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column {
                previewFaqs.forEachIndexed { idx, faq ->
                  var expanded by remember { mutableStateOf(idx == 0) }
                  Column(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = faq.question,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                      )
                      Icon(
                        imageVector =
                          if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    AnimatedVisibility(visible = expanded) {
                      Text(
                        text = faq.answer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                      )
                    }
                  }
                  if (idx < previewFaqs.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  }
                }
              }
            }
          }
        }
      }

      // Section 11: Full Marketplace Footer
      item {
        MarketplaceFooter(
          onOpenAllServices = onOpenAllServices,
          onOpenOffers = onOpenOffers,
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

  val target = scheduleDialogTarget
  if (target != null) {
    ScheduleServiceDialog(
      service = target.first,
      categoryName = target.second,
      initialDate = preferredDate,
      initialTimeSlot = preferredTimeSlot,
      confirmLabel = "Schedule & Order",
      onDismiss = { scheduleDialogTarget = null },
      onConfirm = { date, slot ->
        scheduleDialogTarget = null
        onScheduleServiceOrder(target.first, target.second, target.third, date, slot)
      },
    )
  }

  if (showArrivalTimeDialog) {
    ScheduleServiceDialog(
      service = null,
      categoryName = null,
      initialDate = preferredDate,
      initialTimeSlot = preferredTimeSlot,
      confirmLabel = "Save Arrival Time",
      onDismiss = { showArrivalTimeDialog = false },
      onConfirm = { date, slot ->
        showArrivalTimeDialog = false
        onUpdateSchedulePreference(date, slot)
      },
    )
  }
}

@Composable
private fun CategoryTileCard(
  cat: ServiceCategory,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = categoryAccentColor(cat.iconEnum)
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .testTag("category_tile_${cat.id}"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = categoryIcon(cat.iconEnum),
          contentDescription = cat.name,
          tint = accent,
          modifier = Modifier.size(22.dp),
        )
      }
      Text(
        text = cat.name,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SpotlightBannerCard(
  title: String,
  subtitle: String,
  imageRes: Int,
  onClick: () -> Unit,
) {
  Card(
    modifier =
      Modifier.width(230.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
      )
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
