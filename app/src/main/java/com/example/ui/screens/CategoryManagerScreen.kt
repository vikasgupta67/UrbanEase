package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CategoryGroup
import com.example.data.CategoryIconKey
import com.example.data.HomeServiceItem
import com.example.data.ServiceCategory
import com.example.ui.components.CategoryEditorDialog
import com.example.ui.components.ServiceEditorDialog
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.viewmodel.UiState

@Composable
fun CategoryManagerScreen(
  categoriesState: UiState<List<ServiceCategory>>,
  servicesState: UiState<List<HomeServiceItem>>,
  onBack: () -> Unit,
  onSaveCategory: (
    existingId: String?,
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ) -> Unit,
  onToggleCategoryActive: (String, Boolean) -> Unit,
  onDeleteCategory: (String) -> Unit,
  onSaveService: (
    existingId: String?,
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
  ) -> Unit,
  onDeleteService: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
  val services = (servicesState as? UiState.Success)?.data.orEmpty()
  val servicesByCat = remember(services) { services.groupBy { it.categoryId } }

  var showCategoryDialog by remember { mutableStateOf(false) }
  var editingCategory by remember { mutableStateOf<ServiceCategory?>(null) }
  var deletingCategory by remember { mutableStateOf<ServiceCategory?>(null) }

  var showServiceDialog by remember { mutableStateOf(false) }
  var serviceDialogCatId by remember { mutableStateOf<String?>(null) }
  var editingService by remember { mutableStateOf<HomeServiceItem?>(null) }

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
        IconButton(onClick = onBack, modifier = Modifier.testTag("category_manager_back")) {
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(text = "Category Manager", style = MaterialTheme.typography.headlineSmall)
          Text(
            text = "Manage categories & services synced live to your database",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = {
            editingCategory = null
            showCategoryDialog = true
          },
          modifier = Modifier.weight(1f).testTag("add_category_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Category")
        }
        FilledTonalButton(
          onClick = {
            editingService = null
            serviceDialogCatId = categories.firstOrNull()?.id
            showServiceDialog = true
          },
          enabled = categories.isNotEmpty(),
          modifier = Modifier.weight(1f).testTag("add_service_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Service")
        }
      }
    }

    items(categories, key = { it.id }) { cat ->
      val catServices = servicesByCat[cat.id].orEmpty()
      val accent = categoryAccentColor(cat.iconEnum)
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(text = cat.name, style = MaterialTheme.typography.titleMedium)
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = cat.groupEnum.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = cat.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = cat.active,
              onCheckedChange = { onToggleCategoryActive(cat.id, it) },
              modifier = Modifier.testTag("toggle_category_${cat.id}"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${catServices.size} services",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              TextButton(
                onClick = {
                  editingService = null
                  serviceDialogCatId = cat.id
                  showServiceDialog = true
                }
              ) {
                Text("+ Service")
              }
              IconButton(
                onClick = {
                  editingCategory = cat
                  showCategoryDialog = true
                },
                modifier = Modifier.testTag("edit_category_${cat.id}"),
              ) {
                Icon(imageVector = Icons.Rounded.Edit, contentDescription = "Edit ${cat.name}")
              }
              IconButton(
                onClick = { deletingCategory = cat },
                modifier = Modifier.testTag("delete_category_${cat.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = "Delete ${cat.name}",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }

          if (catServices.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            catServices.forEach { svc ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = svc.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                  )
                  Text(
                    text = "${svc.priceLabel} • ${svc.durationMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Row {
                  IconButton(
                    onClick = {
                      editingService = svc
                      serviceDialogCatId = svc.categoryId
                      showServiceDialog = true
                    }
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Edit,
                      contentDescription = "Edit ${svc.title}",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  IconButton(onClick = { onDeleteService(svc.id) }) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Delete ${svc.title}",
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showCategoryDialog) {
    CategoryEditorDialog(
      initial = editingCategory,
      nextSortOrder = (categories.maxOfOrNull { it.sortOrder } ?: -1L) + 1L,
      onDismiss = { showCategoryDialog = false },
      onSave = { name, desc, iconKey, group, sortOrder, active, featured ->
        onSaveCategory(
          editingCategory?.id,
          name,
          desc,
          iconKey,
          group,
          sortOrder,
          active,
          featured,
        )
        showCategoryDialog = false
      },
    )
  }

  if (showServiceDialog) {
    ServiceEditorDialog(
      categories = categories,
      initialCategoryId = serviceDialogCatId,
      initialService = editingService,
      onDismiss = { showServiceDialog = false },
      onSave = { catId, title, desc, price, duration, featured ->
        onSaveService(editingService?.id, catId, title, desc, price, duration, featured)
        showServiceDialog = false
      },
    )
  }

  deletingCategory?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingCategory = null },
      title = { Text("Delete ${target.name}?") },
      text = {
        Text("This removes the category and all services inside it from your catalog.")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteCategory(target.id)
            deletingCategory = null
          }
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { deletingCategory = null }) { Text("Cancel") }
      },
    )
  }
}
