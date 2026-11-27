package com.example.profildeveloppeur.ui.profile

import androidx.lifecycle.ViewModel
import com.example.profildeveloppeur.data.sampleProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProfileViewModel : ViewModel() {

    // L'état modifiable reste privé : seul le ViewModel peut le changer.
    private val _uiState = MutableStateFlow(ProfileUiState(profile = sampleProfile()))

    // L'interface lit seulement cette version en lecture seule.
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.withProjects(searchQuery = query)
        }
    }

    fun onToggleFavoriteFilter() {
        _uiState.update { state ->
            state.withProjects(showOnlyFavorites = !state.showOnlyFavorites)
        }
    }

    fun onFavoriteClick(projectId: Int) {
        _uiState.update { state ->
            val favorites = if (projectId in state.favoriteProjectIds) {
                state.favoriteProjectIds - projectId
            } else {
                state.favoriteProjectIds + projectId
            }
            // On recalcule aussi la liste : si le filtre favoris est actif,
            // un projet retiré des favoris doit disparaître tout de suite.
            state.withProjects(favoriteProjectIds = favorites)
        }
    }

    private fun ProfileUiState.withProjects(
        searchQuery: String = this.searchQuery,
        showOnlyFavorites: Boolean = this.showOnlyFavorites,
        favoriteProjectIds: Set<Int> = this.favoriteProjectIds
    ): ProfileUiState = copy(
        searchQuery = searchQuery,
        showOnlyFavorites = showOnlyFavorites,
        favoriteProjectIds = favoriteProjectIds,
        projects = filterProjects(
            projects = profile.projects,
            searchQuery = searchQuery,
            showOnlyFavorites = showOnlyFavorites,
            favoriteProjectIds = favoriteProjectIds
        )
    )
}
