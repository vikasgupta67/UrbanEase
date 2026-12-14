package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CmsPageItem
import com.example.data.FaqEntry
import com.example.data.LegalPolicyType
import com.example.data.MarketplaceCatalogData
import com.example.data.StorefrontConfig
import com.example.ui.components.MarketplaceFooter
import com.example.ui.components.WhyChooseUsSection
import com.example.ui.theme.UrbanEaseTokens

// PAGE 15: About Us
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutUsScreen(
  storeConfig: StorefrontConfig = StorefrontConfig(),
  publishedPages: List<CmsPageItem> = emptyList(),
  onOpenAllServices: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val milestones =
    listOf(
      "50,000+" to "Homes Served",
      "4.9 ★" to "Average Rating",
      "${storeConfig.enabledCities.size} Cities" to "Active Hubs",
      "30 Days" to "Service Warranty",
    )

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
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
            contentDescription = storeConfig.aboutHeadline,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
          )
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = storeConfig.aboutHeadline, style = MaterialTheme.typography.headlineSmall)
            Text(
              text = storeConfig.aboutBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      FlowRow(
        maxItemsInEachRow = 2,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        milestones.forEach { (stat, label) ->
          Surface(
            color = UrbanEaseTokens.extended.primaryLight,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = stat,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
              Text(text = label, style = MaterialTheme.typography.bodySmall)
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = "Our Mission & Vision", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Mission: Empower urban households with reliable, studio-grade home services delivered safely at transparent prices.",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "Vision: Train and equip 100,000+ skilled tradespeople and therapists with modern tools and standardized quality checklists.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(text = "Core Values", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "• Safety & Hygiene First   • Upfront Rate Cards   • Respect for Time   • 30-Day Rework Guarantee",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (publishedPages.isNotEmpty()) {
      items(publishedPages, key = { it.id }) { page ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = page.categoryLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(text = page.title, style = MaterialTheme.typography.titleMedium)
            Text(
              text = page.body,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item { WhyChooseUsSection() }

    item {
      MarketplaceFooter(
        onOpenAllServices = onOpenAllServices,
        onOpenOffers = onOpenOffers,
        onOpenAboutUs = {},
        onOpenContactUs = onOpenContactUs,
        onOpenHelpSupport = onOpenHelpSupport,
        onOpenFaq = onOpenFaq,
        onOpenLegal = onOpenLegal,
        storeConfig = storeConfig,
      )
    }
  }
}

// PAGE 17: Help & Support
@Composable
fun HelpSupportScreen(
  storeConfig: StorefrontConfig = StorefrontConfig(),
  onOpenFaq: () -> Unit,
  onOpenContactUs: () -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  var helpQuery by remember { mutableStateOf("") }
  val topics = remember { MarketplaceCatalogData.helpTopics }
  val filtered =
    remember(topics, helpQuery) {
      val q = helpQuery.trim()
      if (q.isEmpty()) topics
      else topics.filter { t ->
        t.title.contains(q, ignoreCase = true) ||
          t.articles.any { it.first.contains(q, ignoreCase = true) || it.second.contains(q, ignoreCase = true) }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = "How Can We Help You?", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Browse quick troubleshooting guides or reach support directly.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      OutlinedTextField(
        value = helpQuery,
        onValueChange = { helpQuery = it },
        placeholder = { Text("Search help articles (refund, reschedule, coupon...)") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          ),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    items(filtered, key = { it.id }) { topic ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(text = topic.title, style = MaterialTheme.typography.titleMedium)
          Text(
            text = topic.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          topic.articles.forEach { (headline, body) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(text = headline, style = MaterialTheme.typography.titleSmall)
              Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onOpenFaq,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          Text("Browse FAQs")
        }
        Button(
          onClick = onOpenContactUs,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Contact Support")
        }
      }
    }

    item {
      MarketplaceFooter(
        onOpenAllServices = onOpenAllServices,
        onOpenOffers = onOpenOffers,
        onOpenAboutUs = onOpenAboutUs,
        onOpenContactUs = onOpenContactUs,
        onOpenHelpSupport = {},
        onOpenFaq = onOpenFaq,
        onOpenLegal = onOpenLegal,
        storeConfig = storeConfig,
      )
    }
  }
}

// PAGE 18: FAQ
@Composable
fun FaqScreen(
  faqs: List<FaqEntry> = MarketplaceCatalogData.faqs,
  storeConfig: StorefrontConfig = StorefrontConfig(),
  onOpenContactUs: () -> Unit,
  onOpenAllServices: () -> Unit,
  onOpenOffers: () -> Unit,
  onOpenAboutUs: () -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenLegal: (LegalPolicyType) -> Unit,
  modifier: Modifier = Modifier,
) {
  var query by remember { mutableStateOf("") }
  var selectedCat by remember { mutableStateOf<String?>(null) }
  val allFaqs = faqs.ifEmpty { MarketplaceCatalogData.faqs }
  val categories = remember(allFaqs) {
    (MarketplaceCatalogData.faqCategories + allFaqs.map { it.category }).distinct()
  }
  val filtered =
    remember(allFaqs, query, selectedCat) {
      allFaqs.filter { entry ->
        val cMatch = selectedCat == null || entry.category == selectedCat
        val qMatch =
          query.isBlank() ||
            entry.question.contains(query.trim(), ignoreCase = true) ||
            entry.answer.contains(query.trim(), ignoreCase = true)
        cMatch && qMatch
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = "Frequently Asked Questions", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "Everything about bookings, payments, cancellations & warranties.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search questions...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
          ),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = selectedCat == null,
          onClick = { selectedCat = null },
          label = { Text("All") },
        )
        categories.forEach { cat ->
          FilterChip(
            selected = selectedCat == cat,
            onClick = { selectedCat = if (selectedCat == cat) null else cat },
            label = { Text(cat) },
          )
        }
      }
    }

    items(filtered, key = { it.question }) { faq ->
      var expanded by remember { mutableStateOf(false) }
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = faq.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(text = faq.question, style = MaterialTheme.typography.titleSmall)
            }
            Icon(
              imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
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
      }
    }

    item {
      Surface(
        color = UrbanEaseTokens.extended.primaryLight,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "Still need help?", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "Our support team responds 24/7.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(onClick = onOpenContactUs, shape = RoundedCornerShape(10.dp)) {
            Text("Contact Support")
          }
        }
      }
    }

    item {
      MarketplaceFooter(
        onOpenAllServices = onOpenAllServices,
        onOpenOffers = onOpenOffers,
        onOpenAboutUs = onOpenAboutUs,
        onOpenContactUs = onOpenContactUs,
        onOpenHelpSupport = onOpenHelpSupport,
        onOpenFaq = {},
        onOpenLegal = onOpenLegal,
        storeConfig = storeConfig,
      )
    }
  }
}

// LEGAL POLICY PAGE
@Composable
fun LegalPolicyScreen(
  policyType: LegalPolicyType,
  onOpenContactUs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sections = remember(policyType) { MarketplaceCatalogData.policySections(policyType) }
  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = policyType.title, style = MaterialTheme.typography.headlineSmall)
        Text(
          text = policyType.lastUpdated,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    items(sections) { sec ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(text = sec.heading, style = MaterialTheme.typography.titleMedium)
          Text(
            text = sec.body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    item {
      OutlinedButton(
        onClick = onOpenContactUs,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        Text("Questions? Contact UrbanEase Support")
      }
    }
  }
}
