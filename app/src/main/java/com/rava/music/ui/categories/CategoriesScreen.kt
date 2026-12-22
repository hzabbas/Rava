package com.rava.music.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rava.music.domain.model.Category
import com.rava.music.domain.model.CategoryColors
import com.rava.music.domain.model.CategoryIcons
import com.rava.music.ui.common.EmptyState

@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel = viewModel(factory = CategoriesViewModelFactory),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Category?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { creating = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("New category") },
            )
        },
    ) { padding ->
        if (categories.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Category,
                title = "No categories yet",
                message = "Create a category to start organizing your music.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding() + 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Column(Modifier.padding(bottom = 8.dp)) {
                        Text("Categories", style = MaterialTheme.typography.displaySmall)
                        Text(
                            "Long-press a track in your library and drop it on one of these.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(categories, key = { it.id }) { category ->
                    CategoryCard(
                        category = category,
                        onEdit = { editing = category },
                        onDelete = { deleting = category },
                    )
                }
            }
        }
    }

    val editorTarget = when {
        creating -> CategoryEditorTarget.New
        editing != null -> CategoryEditorTarget.Edit(editing!!)
        else -> null
    }
    if (editorTarget != null) {
        CategoryEditorDialog(
            target = editorTarget,
            onDismiss = { creating = false; editing = null },
            onConfirm = { name, color, icon ->
                when (editorTarget) {
                    is CategoryEditorTarget.New -> viewModel.add(name, color, icon)
                    is CategoryEditorTarget.Edit -> viewModel.update(
                        editorTarget.category.copy(name = name, color = color, iconKey = icon),
                    )
                }
                creating = false
                editing = null
            },
        )
    }

    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = { Text("Tracks stay in your library; only the category is removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target)
                        deleting = null
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun CategoryCard(category: Category, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onEdit)
            .padding(14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(category.color.copy(alpha = 0.18f)),
        ) {
            Icon(
                categoryIcon(category.iconKey),
                contentDescription = null,
                tint = category.color,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                category.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (category.trackCount == 1) "1 track" else "${category.trackCount} tracks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Rounded.Delete,
                contentDescription = "Delete ${category.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

sealed interface CategoryEditorTarget {
    data object New : CategoryEditorTarget
    data class Edit(val category: Category) : CategoryEditorTarget
}

@Composable
private fun CategoryEditorDialog(
    target: CategoryEditorTarget,
    onDismiss: () -> Unit,
    onConfirm: (name: String, color: Color, icon: String) -> Unit,
) {
    val initial = (target as? CategoryEditorTarget.Edit)?.category
    var name by remember(target) { mutableStateOf(initial?.name.orEmpty()) }
    var color by remember(target) { mutableStateOf(initial?.color ?: CategoryColors.all.first()) }
    var icon by remember(target) { mutableStateOf(initial?.iconKey ?: CategoryIcons.all.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New category" else "Edit category") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Text("Color", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryColors.all.take(5).forEach { swatch ->
                        ColorSwatch(swatch, selected = swatch == color) { color = swatch }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryColors.all.drop(5).take(5).forEach { swatch ->
                        ColorSwatch(swatch, selected = swatch == color) { color = swatch }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Icon", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIcons.all.take(5).forEach { key ->
                        IconChip(key, selected = key == icon, color = color) { icon = key }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIcons.all.drop(5).take(5).forEach { key ->
                        IconChip(key, selected = key == icon, color = color) { icon = key }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim(), color, icon) },
                enabled = name.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (selected) Modifier.padding(3.dp) else Modifier,
            )
            .clickable(onClick = onClick),
    ) {
        if (selected) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f)),
            )
        }
    }
}

@Composable
private fun IconChip(key: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(40.dp),
    ) {
        Icon(
            categoryIcon(key),
            contentDescription = key,
            tint = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
