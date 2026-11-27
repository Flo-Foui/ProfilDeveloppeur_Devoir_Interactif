package com.example.profildeveloppeur.ui.profile

import com.example.profildeveloppeur.data.DeveloperProfileUi
import com.example.profildeveloppeur.data.ProjectUi
import com.example.profildeveloppeur.data.sampleProfile

// Tout ce que l'écran doit afficher, regroupé dans un seul objet.
data class ProfileUiState(
    val profile: DeveloperProfileUi = sampleProfile(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val projects: List<ProjectUi> = profile.projects
)

// Recherche sur le titre, la description, les technologies et l'année,
// puis filtre "favoris uniquement" si besoin.
fun filterProjects(
    projects: List<ProjectUi>,
    searchQuery: String,
    showOnlyFavorites: Boolean,
    favoriteProjectIds: Set<Int>
): List<ProjectUi> {
    val query = searchQuery.trim()
    return projects.filter { project ->
        val matchesQuery = query.isBlank() ||
            project.title.contains(query, ignoreCase = true) ||
            project.description.contains(query, ignoreCase = true) ||
            project.period.contains(query, ignoreCase = true) ||
            project.technologies.any { it.contains(query, ignoreCase = true) }
        val matchesFavorite = !showOnlyFavorites || project.id in favoriteProjectIds
        matchesQuery && matchesFavorite
    }
}
