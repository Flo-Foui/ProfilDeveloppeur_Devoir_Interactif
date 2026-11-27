package com.example.profildeveloppeur.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.data.DeveloperProfileUi
import com.example.profildeveloppeur.data.ProjectUi
import com.example.profildeveloppeur.data.sampleProfile
import com.example.profildeveloppeur.ui.components.ContactCard
import com.example.profildeveloppeur.ui.components.FavoriteFilter
import com.example.profildeveloppeur.ui.components.ProfileHeader
import com.example.profildeveloppeur.ui.components.ProjectCard
import com.example.profildeveloppeur.ui.components.ProjectCount
import com.example.profildeveloppeur.ui.components.ProjectSearchField
import com.example.profildeveloppeur.ui.components.SkillsRow
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

// Écran stateless : il ne garde pas l'état de la recherche ni des favoris.
// Il reçoit les valeurs à afficher et renvoie les actions avec des callbacks.
@Composable
fun ProfileScreen(
    profile: DeveloperProfileUi,
    projects: List<ProjectUi>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ProfileHeader(
                name = profile.name,
                role = profile.role,
                description = profile.description,
                isAvailable = profile.isAvailable,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        item {
            SectionTitle(text = "Compétences")
        }
        item {
            SkillsRow(skills = profile.skills)
        }

        item {
            SectionTitle(text = "Projets et expériences")
        }
        item {
            ProjectSearchField(
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            FavoriteFilter(
                showOnlyFavorites = showOnlyFavorites,
                favoriteCount = favoriteProjectIds.size,
                onToggleFavoriteFilter = onToggleFavoriteFilter,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            ProjectCount(
                count = projects.size,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (projects.isEmpty()) {
            item {
                EmptyProjectsMessage(
                    showOnlyFavorites = showOnlyFavorites,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        items(projects, key = { it.id }) { project ->
            ProjectCard(
                project = project,
                isFavorite = project.id in favoriteProjectIds,
                onFavoriteClick = { onFavoriteClick(project.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        item {
            SectionTitle(text = "Contact")
        }
        item {
            ContactCard(
                email = profile.email,
                location = profile.location,
                availability = profile.availability,
                onContactClick = onContactClick,
                onPortfolioClick = onPortfolioClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
            .padding(horizontal = 16.dp)
            .semantics { heading() }
    )
}

@Composable
fun EmptyProjectsMessage(
    showOnlyFavorites: Boolean,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (showOnlyFavorites) {
            "Aucun favori ne correspond. Ajoutez un projet aux favoris avec le cœur."
        } else {
            "Aucun projet ne correspond à la recherche."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

// Preview 1 : recherche vide, tous les projets, aucun favori, thème clair.
@Preview(name = "Tous les projets - thème clair", showBackground = true, heightDp = 2200)
@Composable
fun ProfileScreenAllProjectsPreview() {
    val profile = sampleProfile()
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(
            profile = profile,
            projects = profile.projects,
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = emptySet(),
            onFavoriteClick = {},
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}

// Preview 2 : recherche "compose", filtre favoris actif, plusieurs favoris, thème sombre.
@Preview(name = "Recherche + favoris - thème sombre", showBackground = true, heightDp = 1700)
@Composable
fun ProfileScreenFavoritesPreview() {
    val profile = sampleProfile()
    val searchQuery = "compose"
    val favoriteProjectIds = setOf(1, 2, 5, 6)
    ProfilDeveloppeurTheme(darkTheme = true) {
        ProfileScreen(
            profile = profile,
            projects = filterProjects(
                projects = profile.projects,
                searchQuery = searchQuery,
                showOnlyFavorites = true,
                favoriteProjectIds = favoriteProjectIds
            ),
            searchQuery = searchQuery,
            onSearchQueryChange = {},
            showOnlyFavorites = true,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = favoriteProjectIds,
            onFavoriteClick = {},
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}
