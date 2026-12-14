package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CategoryIconKey
import com.example.data.HomeServiceItem
import com.example.data.LegalPolicyType
import com.example.data.ServiceCategory
import com.example.data.StorefrontConfig
import com.example.ui.components.MarketplaceFooter
import com.example.ui.components.ServiceCard
import com.example.ui.viewmodel.UiState

// PAGE 06: Search Results
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchResultsScreen(
  searchQuery: String,
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onSearchQueryChange: (String) -> Unit,
  onServiceClick: (HomeServiceItem) -> Unit,
  onBookServiceNow: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onAddToCart: (HomeServiceItem, String, CategoryIconKey) -> Unit,
  onOpenAllServices: () -> Unit,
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

  var selectedCategoryId by remember { mutableStateOf<String?>(null) }
  var maxPriceUnder1000 by remember { mutableStateOf(false) }
  var highRatedOnly by remember { mutableStateOf(false) }
  var sortLowToHigh by remember { mutableStateOf(false) }

  val quickSuggestions = remember { listOf("Plumber", "Electrician", "Facial", "AC", "Paint", "Cleaning") }

  val matches =
    remember(services, categories, searchQuery, selectedCategoryId, maxPriceUnder1000, highRatedOnly, sortLowToHigh) {
      val q = searchQuery.trim()
      val filtered =
        services.filter { svc ->
          val catName = categoryMap[svc.categoryId]?.name.orEmpty()
          val qMatch =
            q.isEmpty() ||
              svc.title.contains(q, ignoreCase = true) ||
              svc.shortDescription.contains(q, ignoreCase = true) ||
              catName.contains(q, ignoreCase = true)
          val cMatch = selectedCategoryId == null || svc.categoryId == selectedCategoryId
          val pMatch = !maxPriceUnder1000 || svc.priceAmount <= 1000L
          val rMatch = !highRatedOnly || svc.rating >= 4.8
          qMatch && cMatch && pMatch && rMatch
        }
      if (sortLowToHigh) filtered.sortedBy { it.priceAmount }
      else filtered.sortedByDescending { it.rating }
    }

  val fallbackPopular = remember(services) { services.filter { it.featured }.ifEmpty { services }.take(3) }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Search services, categories, repairs...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().testTag("search_results_input"),
      )
    }

    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        quickSuggestions.forEach { term ->
          SuggestionChip(
            onClick = { onSearchQueryChange(term) },
            label = { Text(term, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }

    // Filters & Sort
    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = maxPriceUnder1000,
          onClick = { maxPriceUnder1000 = !maxPriceUnder1000 },
          label = { Text("Under ₹1,000") },
        )
        FilterChip(
          selected = highRatedOnly,
          onClick = { highRatedOnly = !highRatedOnly },
          label = { Text("4.8+ ★") },
        )
        FilterChip(
          selected = sortLowToHigh,
          onClick = { sortLowToHigh = !sortLowToHigh },
          label = { Text("Price: Low to High") },
        )
        categories.forEach { cat ->
          FilterChip(
            selected = selectedCategoryId == cat.id,
            onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
            label = { Text(cat.name) },
          )
        }
      }
    }

    item {
      Text(
        text =
          if (searchQuery.isBlank()) "All Results (${matches.size})"
          else "Results for \"${searchQuery.trim()}\" (${matches.size})",
        style = MaterialTheme.typography.titleMedium,
      )
    }

    if (matches.isEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SearchOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
            Text("No matching services found", style = MaterialTheme.typography.titleMedium)
            Text(
              "Try clearing filters or explore our most popular services below.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = {
              onSearchQueryChange("")
              selectedCategoryId = null
              maxPriceUnder1000 = false
              highRatedOnly = false
            }) {
              Text("Reset Filters")
            }
          }
        }
      }

      if (fallbackPopular.isNotEmpty()) {
        item { Text("Suggested Popular Services", style = MaterialTheme.typography.titleMedium) }
        items(fallbackPopular, key = { "sug_${it.id}" }) { svc ->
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
    } else {
      items(matches, key = { it.id }) { svc ->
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

    item { Spacer(modifier = Modifier.height(8.dp)) }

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
