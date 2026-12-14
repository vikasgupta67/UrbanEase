package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryGroup
import com.example.data.CategoryIconKey
import com.example.data.HomeServiceItem
import com.example.data.LegalPolicyType
import com.example.data.MarketplaceCatalogData
import com.example.data.ServiceCategory
import com.example.data.StorefrontConfig
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.BreadcrumbItem
import com.example.ui.components.MarketplaceFooter
import com.example.ui.components.ServiceCard
import com.example.ui.components.WhyChooseUsSection
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.components.categoryIcon
import com.example.ui.theme.UrbanEaseTokens
import com.example.ui.viewmodel.UiState

// PAGE 02: All Services
@Composable
fun AllServicesScreen(
  selectedGroup: CategoryGroup?,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onSelectGroup: (CategoryGroup?) -> Unit,
  onCategoryClick: (ServiceCategory) -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onBookServiceNow: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenServiceListing: () -> Unit,
  onOpenCategoryManager: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val services = (servicesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val categoryMap = remember(categories) { categories.associateBy { it.id } }
  val serviceCounts = remember(services) { services.groupingBy { it.categoryId }.eachCount() }
  val filtered =
    remember(categories, selectedGroup) {
      if (selectedGroup == null) categories
      else categories.filter { it.groupEnum == selectedGroup }
    }
  val featuredServices = remember(services) { services.filter { it.featured }.ifEmpty { services }.take(3) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = "Explore All Services", style = MaterialTheme.typography.headlineMedium)
          Text(
            text = "Browse categories, featured services & transparent rates.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        FilledTonalButton(
          onClick = onOpenCategoryManager,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("open_category_manager_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Manage")
        }
      }
    }

    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = selectedGroup == null,
          onClick = { onSelectGroup(null) },
          label = { Text("All") },
        )
        CategoryGroup.entries.forEach { group ->
          FilterChip(
            selected = selectedGroup == group,
            onClick = { onSelectGroup(if (selectedGroup == group) null else group) },
            label = { Text(group.displayName) },
          )
        }
      }
    }

    if (categoriesState is UiState.Loading) {
      item {
        Box(
          modifier = Modifier.fillMaxWidth().padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
    } else if (filtered.isEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("No active categories in this group", style = MaterialTheme.typography.titleMedium)
            Text(
              "Tap Manage to add or activate categories.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(filtered, key = { it.id }) { cat ->
        val count = serviceCounts[cat.id] ?: 0
        val accent = categoryAccentColor(cat.iconEnum)
        Card(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onCategoryClick(cat) }
              .testTag("category_list_card_${cat.id}"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = categoryIcon(cat.iconEnum),
                contentDescription = cat.name,
                tint = accent,
                modifier = Modifier.size(24.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = cat.name,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = "$count services",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = cat.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = "Open ${cat.name}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (featuredServices.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(text = "Frequently Booked Services", style = MaterialTheme.typography.titleLarge)
          TextButton(onClick = onOpenServiceListing) {
            Text("Filter & Compare", color = MaterialTheme.colorScheme.primary)
          }
        }
      }
      items(featuredServices, key = { "feat_${it.id}" }) { svc ->
        val cat = categoryMap[svc.categoryId]
        val catName = cat?.name ?: "Home Service"
        val iconKey = cat?.iconEnum ?: CategoryIconKey.CUSTOM
        ServiceCard(
          service = svc,
          categoryName = catName,
          onBookClick = { onBookServiceNow(svc, catName, iconKey) },
          onAddToCartClick = { onAddToCart(svc, catName, iconKey) },
          onOpenDetails = { onServiceClick(svc) },
          iconKey = iconKey,
        )
      }
    }

    item {
      MarketplaceFooter(
        onOpenAllServices = {},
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

// PAGE 03: Category Listing
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryDetailScreen(
  categoryId: String,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onOpenHome: () -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenServiceListing: () -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onBookServiceNow: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
  val category = categories.firstOrNull { it.id == categoryId }
  val allServices =
    (servicesState as? UiState.Success)
      ?.data
      .orEmpty()
      .filter { it.categoryId == categoryId && it.active }
  val subcategories =
    remember(category) {
      MarketplaceCatalogData.subcategoriesFor(category?.iconEnum ?: CategoryIconKey.CUSTOM)
    }
  var selectedSub by remember { mutableStateOf<String?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      BreadcrumbBar(
        items =
          listOf(
            BreadcrumbItem("Home", onOpenHome),
            BreadcrumbItem("All Services", onOpenAllServices),
            BreadcrumbItem(category?.name ?: "Category"),
          )
      )
    }

    if (category != null) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Image(
              painter = painterResource(id = categoryBannerDrawable(category.iconEnum)),
              contentDescription = category.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            )
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "${category.name} Services",
                  style = MaterialTheme.typography.headlineSmall,
                  modifier = Modifier.weight(1f),
                )
                Surface(
                  color = UrbanEaseTokens.extended.offerContainer,
                  shape = RoundedCornerShape(50),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Star,
                      contentDescription = null,
                      tint = UrbanEaseTokens.extended.offerAccent,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("4.8 ★", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
              Text(
                text = category.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(
                onClick = onOpenServiceListing,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Compare All Services")
              }
            }
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(text = "Popular Specializations", style = MaterialTheme.typography.titleMedium)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            subcategories.forEach { sub ->
              FilterChip(
                selected = selectedSub == sub,
                onClick = { selectedSub = if (selectedSub == sub) null else sub },
                label = { Text(sub, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }
      }
    }

    if (allServices.isEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "No services listed under this category yet. Add services from Category Manager.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(20.dp),
          )
        }
      }
    } else {
      items(allServices, key = { it.id }) { svc ->
        val catName = category?.name ?: "Home Service"
        val iconKey = category?.iconEnum ?: CategoryIconKey.CUSTOM
        ServiceCard(
          service = svc,
          categoryName = catName,
          onBookClick = { onBookServiceNow(svc, catName, iconKey) },
          onAddToCartClick = { onAddToCart(svc, catName, iconKey) },
          onOpenDetails = { onServiceClick(svc) },
          iconKey = iconKey,
        )
      }
    }

    item { WhyChooseUsSection() }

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

// PAGE 04: Service Listing (Filter + Sort + Comparison)
private enum class ServiceSortMode(val label: String) {
  POPULAR("Popular"),
  PRICE_LOW("Price: Low to High"),
  PRICE_HIGH("Price: High to Low"),
  RATING("Top Rated"),
}

@Composable
fun ServiceListingScreen(
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onOpenHome: () -> Unit,
  onOpenAllServices: () -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onBookServiceNow: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val services = (servicesState as? UiState.Success)?.data.orEmpty().filter { it.active }
  val categoryMap = remember(categories) { categories.associateBy { it.id } }

  var selectedCatId by remember { mutableStateOf<String?>(null) }
  var minRating48 by remember { mutableStateOf(false) }
  var sortMode by remember { mutableStateOf(ServiceSortMode.POPULAR) }

  val filteredServices =
    remember(services, selectedCatId, minRating48, sortMode) {
      val base =
        services.filter { svc ->
          (selectedCatId == null || svc.categoryId == selectedCatId) &&
            (!minRating48 || svc.rating >= 4.8)
        }
      when (sortMode) {
        ServiceSortMode.POPULAR -> base.sortedByDescending { it.featured }
        ServiceSortMode.PRICE_LOW -> base.sortedBy { it.priceAmount }
        ServiceSortMode.PRICE_HIGH -> base.sortedByDescending { it.priceAmount }
        ServiceSortMode.RATING -> base.sortedByDescending { it.rating }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      BreadcrumbBar(
        items =
          listOf(
            BreadcrumbItem("Home", onOpenHome),
            BreadcrumbItem("All Services", onOpenAllServices),
            BreadcrumbItem("Service Listing"),
          )
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = "All Available Services", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Compare rates, ratings & duration across every UrbanEase service.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Category filter row
    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = selectedCatId == null,
          onClick = { selectedCatId = null },
          label = { Text("All Categories") },
        )
        categories.forEach { cat ->
          FilterChip(
            selected = selectedCatId == cat.id,
            onClick = { selectedCatId = if (selectedCatId == cat.id) null else cat.id },
            label = { Text(cat.name) },
          )
        }
      }
    }

    // Sort & Rating Filter row
    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = minRating48,
          onClick = { minRating48 = !minRating48 },
          label = { Text("4.8+ ★") },
        )
        ServiceSortMode.entries.forEach { mode ->
          FilterChip(
            selected = sortMode == mode,
            onClick = { sortMode = mode },
            label = { Text(mode.label) },
          )
        }
      }
    }

    item {
      Surface(
        color = UrbanEaseTokens.extended.successContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = UrbanEaseTokens.extended.success,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Showing ${filteredServices.size} verified services • Tap any card for full inclusions",
            style = MaterialTheme.typography.bodySmall,
            color = UrbanEaseTokens.extended.success,
          )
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
        onBookClick = { onBookServiceNow(svc, catName, iconKey) },
        onAddToCartClick = { onAddToCart(svc, catName, iconKey) },
        onOpenDetails = { onServiceClick(svc) },
        showImageHeader = true,
        iconKey = iconKey,
      )
    }

    item { WhyChooseUsSection() }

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
