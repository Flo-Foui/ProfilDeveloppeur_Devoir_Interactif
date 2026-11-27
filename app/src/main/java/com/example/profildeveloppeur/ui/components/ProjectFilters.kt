package com.example.profildeveloppeur.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Champ de recherche stateless : la valeur vient du parent,
// chaque frappe est renvoyée avec onSearchQueryChange.
@Composable
fun ProjectSearchField(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        label = { Text(text = "Rechercher un projet") },
        placeholder = { Text(text = "Titre, technologie, année...") },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Effacer la recherche"
                    )
                }
            }
        },
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun FavoriteFilter(
    showOnlyFavorites: Boolean,
    favoriteCount: Int,
    onToggleFavoriteFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = !showOnlyFavorites,
            onClick = { if (showOnlyFavorites) onToggleFavoriteFilter() },
            label = { Text(text = "Tous les projets") }
        )
        FilterChip(
            selected = showOnlyFavorites,
            onClick = { if (!showOnlyFavorites) onToggleFavoriteFilter() },
            label = { Text(text = "Favoris uniquement ($favoriteCount)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        )
    }
}

// Le texte change avec la recherche et le filtre ;
// liveRegion permet à TalkBack d'annoncer le nouveau nombre.
@Composable
fun ProjectCount(
    count: Int,
    modifier: Modifier = Modifier
) {
    Text(
        text = when (count) {
            0 -> "Aucun projet affiché"
            1 -> "1 projet affiché"
            else -> "$count projets affichés"
        },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}
