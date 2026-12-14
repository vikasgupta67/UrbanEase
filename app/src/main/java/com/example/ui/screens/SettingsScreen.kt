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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DarkThemeMode
import com.example.data.DefaultCatalogSeed
import com.example.data.UserProfile
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  profileState: UiState<UserProfile?>,
  availableCities: List<String> = DefaultCatalogSeed.cities,
  currentSignedInEmail: String? = null,
  onBack: () -> Unit,
  onSaveSettings: (
    displayName: String,
    city: String,
    address: String?,
    phone: String?,
    notificationsEnabled: Boolean,
    darkThemeMode: DarkThemeMode,
  ) -> Unit,
  onSignOut: () -> Unit,
  onSwitchAccount: () -> Unit = onSignOut,
  onOpenAdminPanel: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val profile = (profileState as? UiState.Success)?.data
  val safeCities = availableCities.ifEmpty { DefaultCatalogSeed.cities }
  var displayName by remember { mutableStateOf(profile?.displayName ?: "UrbanEase Member") }
  var city by remember { mutableStateOf(profile?.city ?: safeCities.first()) }
  var address by remember { mutableStateOf(profile?.address.orEmpty()) }
  var phone by remember { mutableStateOf(profile?.phone.orEmpty()) }
  var notifications by remember { mutableStateOf(profile?.notificationsEnabled ?: true) }
  var themeMode by remember { mutableStateOf(profile?.themeModeEnum ?: DarkThemeMode.SYSTEM) }

  LaunchedEffect(profile) {
    if (profile != null) {
      displayName = profile.displayName
      city = profile.city
      address = profile.address.orEmpty()
      phone = profile.phone.orEmpty()
      notifications = profile.notificationsEnabled
      themeMode = profile.themeModeEnum
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text(text = "Settings", style = MaterialTheme.typography.headlineSmall)
          Text(
            text = "Profile, city, notifications & appearance",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(text = "Personal Details", style = MaterialTheme.typography.titleMedium)

          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
          )

          OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Default Service Address") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("settings_address_input"),
          )

          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          Text(text = "Service City", style = MaterialTheme.typography.labelLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            safeCities.forEach { c ->
              FilterChip(
                selected = city == c,
                onClick = { city = c },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(c, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(text = "App Preferences", style = MaterialTheme.typography.titleMedium)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Booking Alerts & Updates", style = MaterialTheme.typography.bodyMedium)
              Text(
                "Receive arrival alerts and offer notifications",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = notifications,
              onCheckedChange = { notifications = it },
              modifier = Modifier.testTag("settings_notifications_switch"),
            )
          }

          Text(text = "Theme Appearance", style = MaterialTheme.typography.labelLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DarkThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = themeMode == mode,
                onClick = { themeMode = mode },
                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }
      }
    }

    item {
      val activeEmail = currentSignedInEmail?.takeIf { it.isNotBlank() } ?: profile?.email.orEmpty()
      Card(
        onClick = onOpenAdminPanel,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("settings_admin_panel_button"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.AdminPanelSettings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Admin Panel", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Manage catalog, orders, SRM, CRM & theme",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = "Open Admin Panel",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (activeEmail.isNotBlank()) {
            Text(
              text = "App session: $activeEmail",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Button(
        onClick = {
          onSaveSettings(
            displayName,
            city,
            address.ifBlank { null },
            phone.ifBlank { null },
            notifications,
            themeMode,
          )
        },
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_save_button"),
      ) {
        Text("Save Settings")
      }
    }

    item {
      OutlinedButton(
        onClick = onSwitchAccount,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_switch_account_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.SwitchAccount,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text("Switch App Account")
      }
    }

    item {
      OutlinedButton(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text("Sign Out")
      }
    }
  }
}
