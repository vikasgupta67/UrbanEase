package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.PriceCheck
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LegalPolicyType
import com.example.data.StorefrontConfig
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrbanEaseTokens

@Composable
fun UrbanEaseLogoMark(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
  cornerRadius: Dp = (size * 0.25f),
  initials: String = "UE",
  backgroundColor: Color = MaterialTheme.colorScheme.primary,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(cornerRadius))
        .background(backgroundColor),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials.take(2).uppercase(),
      color = PureWhite,
      fontWeight = FontWeight.ExtraBold,
      fontSize = (size.value * 0.43f).sp,
      letterSpacing = (-0.5).sp,
      maxLines = 1,
      softWrap = false,
      style = MaterialTheme.typography.titleMedium.copy(
        lineHeight = (size.value * 0.48f).sp,
      ),
    )
  }
}

data class BreadcrumbItem(
  val label: String,
  val onClick: (() -> Unit)? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubpageTopBar(
  title: String,
  onBack: () -> Unit,
  cartCount: Int = 0,
  onOpenHome: (() -> Unit)? = null,
  onOpenCart: (() -> Unit)? = null,
  onOpenSearch: (() -> Unit)? = null,
  backTestTag: String = "subpage_back_button",
) {
  Column {
    TopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      navigationIcon = {
        IconButton(onClick = onBack, modifier = Modifier.testTag(backTestTag)) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (onOpenHome != null) {
            UrbanEaseLogoMark(
              size = 28.dp,
              cornerRadius = 7.dp,
              modifier =
                Modifier.clickable(onClick = onOpenHome)
                  .testTag("subpage_logo_home_button"),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      },
      actions = {
        if (onOpenSearch != null) {
          IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("subpage_search_button")) {
            Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search services")
          }
        }
        if (onOpenCart != null) {
          IconButton(onClick = onOpenCart, modifier = Modifier.testTag("subpage_cart_button")) {
            BadgedBox(
              badge = {
                if (cartCount > 0) {
                  Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ) {
                    Text(cartCount.toString())
                  }
                }
              }
            ) {
              Icon(imageVector = Icons.Rounded.ShoppingCart, contentDescription = "View cart")
            }
          }
        }
      },
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}

@Composable
fun BreadcrumbBar(
  items: List<BreadcrumbItem>,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    items.forEachIndexed { index, item ->
      val isLast = index == items.lastIndex
      Text(
        text = item.label,
        style = MaterialTheme.typography.labelSmall,
        color =
          if (isLast) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.primary,
        modifier =
          if (item.onClick != null && !isLast) {
            Modifier.clip(RoundedCornerShape(4.dp))
              .clickable(onClick = item.onClick)
              .padding(horizontal = 4.dp, vertical = 2.dp)
          } else {
            Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
          },
      )
      if (!isLast) {
        Icon(
          imageVector = Icons.Rounded.ChevronRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(14.dp),
        )
      }
    }
  }
}

@Composable
fun WhyChooseUsSection(modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(text = "Why choose UrbanEase?", style = MaterialTheme.typography.titleLarge)
      TrustBenefitItem(
        Icons.Rounded.VerifiedUser,
        "Verified professionals",
        "Every specialist completes ID, background & skill checks.",
      )
      TrustBenefitItem(
        Icons.Rounded.PriceCheck,
        "Transparent pricing",
        "Upfront rate cards with zero hidden visit charges.",
      )
      TrustBenefitItem(
        Icons.Rounded.Shield,
        "30-day quality assurance",
        "Free rework warranty if the same issue returns.",
      )
      TrustBenefitItem(
        Icons.Rounded.EventAvailable,
        "Convenient slot booking",
        "Same-day arrival windows and instant rescheduling.",
      )
      TrustBenefitItem(
        Icons.Rounded.SupportAgent,
        "Dedicated customer support",
        "24/7 helpline and quick resolution for every booking.",
      )
    }
  }
}

@Composable
private fun TrustBenefitItem(icon: ImageVector, title: String, subtitle: String) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(UrbanEaseTokens.extended.successContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = UrbanEaseTokens.extended.success,
        modifier = Modifier.size(18.dp),
      )
    }
    Column {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun HowItWorksSection(modifier: Modifier = Modifier) {
  val steps =
    listOf(
      "1" to ("Select Service" to "Pick from verified categories & transparent rate cards."),
      "2" to ("Choose Slot & Address" to "Pick a convenient day, time window, and saved address."),
      "3" to ("Pro Arrives on Time" to "Trained, sanitized specialist completes the job neatly."),
      "4" to ("Pay & Relax" to "UPI, cash, or card—backed by 30-day warranty and instant invoice."),
    )
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(text = "How it works", style = MaterialTheme.typography.titleLarge)
      steps.forEach { (num, copy) ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(30.dp)
                .clip(CircleShape)
                .background(UrbanEaseTokens.extended.primaryLight),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = num,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(text = copy.first, style = MaterialTheme.typography.titleSmall)
            Text(
              text = copy.second,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketplaceFooter(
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
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        UrbanEaseLogoMark(size = 28.dp, cornerRadius = 7.dp)
        Text(
          text = storeConfig.brandName,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
      }
      Text(
        text = "Verified doorstep home services across ${storeConfig.enabledCities.joinToString(", ")}.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Text(text = "Explore", style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        FooterLink("All Services", onOpenAllServices)
        FooterLink("Offers & Coupons", onOpenOffers)
        FooterLink("About Us", onOpenAboutUs)
        FooterLink("Contact Us", onOpenContactUs)
        FooterLink("Help & Support", onOpenHelpSupport)
        FooterLink("FAQ", onOpenFaq)
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Text(text = "Legal & Policies", style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        LegalPolicyType.entries.forEach { policy ->
          FooterLink(policy.title) { onOpenLegal(policy) }
        }
      }
      Text(
        text = "Helpline: ${storeConfig.supportPhone} • ${storeConfig.supportEmail}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FooterLink(label: String, onClick: () -> Unit) {
  TextButton(onClick = onClick) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
