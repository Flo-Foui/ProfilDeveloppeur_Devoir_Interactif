# Profil développeur interactif

## Description

Application Android en Jetpack Compose qui reprend mon « Profil développeur » des devoirs précédents
et le transforme en petit portfolio interactif.

On peut maintenant :

- rechercher un projet par titre, technologie, description ou année (la liste se met à jour à chaque lettre tapée) ;
- ajouter ou retirer un projet des favoris avec le cœur de chaque carte ;
- afficher tous les projets ou seulement les favoris ;
- voir le nombre de projets affichés (« 7 projets affichés », « 1 projet affiché », « Aucun projet affiché ») ;
- afficher ou masquer les coordonnées dans la zone contact.

Les données restent locales (`data/SampleData.kt`) : pas d'API, pas de base de données, pas de navigation.
Chaque projet a un `id`, utilisé pour les favoris et comme clé dans la `LazyColumn`.

## États gérés

| État | Type | Où il est géré | Rôle |
|---|---|---|---|
| `searchQuery` | `String` | `ProfileViewModel` | texte tapé dans le champ de recherche |
| `showOnlyFavorites` | `Boolean` | `ProfileViewModel` | filtre « Tous les projets » / « Favoris uniquement » |
| `favoriteProjectIds` | `Set<Int>` | `ProfileViewModel` | identifiants des projets mis en favoris |
| `projects` | `List<ProjectUi>` | `ProfileViewModel` | liste des projets à afficher après recherche + filtre |
| `showContactInfo` | `Boolean` | `ContactCard` (état local) | coordonnées affichées ou masquées |

Le nombre de projets affichés n'est pas un état à part : il est calculé avec `projects.size`.

## État local

Dans `ContactCard`, le bouton « Afficher les coordonnées » / « Masquer les coordonnées » utilise un état local :

```kotlin
var showContactInfo by rememberSaveable { mutableStateOf(false) }
```

J'ai laissé cet état dans le composable parce qu'il ne concerne que l'affichage de cette carte :
aucun autre composant n'en a besoin et il ne change pas les données de l'écran. Le mettre dans le ViewModel
aurait alourdi l'état global pour rien.
J'ai pris `rememberSaveable` plutôt que `remember` pour que la carte reste ouverte après une rotation de l'écran.

## State Hoisting

L'état de la recherche, du filtre et des favoris est remonté (hoisted) hors des composables d'affichage.
`ProfileScreen` est stateless : il ne contient aucun `remember` pour ces valeurs, il reçoit :

- `searchQuery` + `onSearchQueryChange` ;
- `showOnlyFavorites` + `onToggleFavoriteFilter` ;
- `favoriteProjectIds` + `onFavoriteClick` ;
- la liste `projects` déjà filtrée.

Même chose plus bas : `ProjectSearchField`, `FavoriteFilter` et `ProjectCard` (`isFavorite` + `onFavoriteClick`)
reçoivent une valeur et renvoient un événement. Les données descendent, les événements remontent.

Rendre l'écran stateless permet :

- d'avoir une seule source de vérité (le ViewModel), donc pas de risque que le compteur, le filtre et la liste ne soient pas d'accord ;
- de faire des previews facilement, en passant directement des valeurs sans créer de ViewModel ;
- de réutiliser les composants avec d'autres données.

## ViewModel

`ProfileViewModel` contient l'état de l'écran et la logique de filtrage :

- `onSearchQueryChange(query)` met à jour la recherche ;
- `onToggleFavoriteFilter()` inverse le filtre favoris ;
- `onFavoriteClick(projectId)` ajoute ou retire l'`id` du `Set` des favoris.

Après chaque action, la liste `projects` est recalculée avec `filterProjects(...)`.
C'est aussi le cas quand on retire un favori : si le filtre « Favoris uniquement » est actif, le projet disparaît tout de suite.

Le ViewModel ne dépend d'aucun composant Compose (pas de `remember`, pas de `mutableStateOf`) et il survit
aux changements de configuration comme la rotation, donc on ne perd pas la recherche ni les favoris.

## StateFlow

Dans le ViewModel, l'état est stocké dans un `MutableStateFlow` privé, et exposé en lecture seule :

```kotlin
private val _uiState = MutableStateFlow(ProfileUiState(profile = sampleProfile()))
val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
```

Seul le ViewModel peut modifier l'état, avec `_uiState.update { it.copy(...) }`, ce qui crée un nouvel objet `ProfileUiState`.

Dans `ProfileContainer`, l'interface s'abonne au flux :

```kotlin
val uiState by viewModel.uiState.collectAsState()
```

À chaque nouvelle valeur émise par le `StateFlow`, `collectAsState()` déclenche une recomposition
et `ProfileScreen` est redessiné avec les nouvelles valeurs (champ de recherche, chips, compteur, cœurs, liste).

## Organisation du code

```
app/src/main/java/com/example/profildeveloppeur/
├── MainActivity.kt              -> thème + Scaffold, appelle ProfileContainer
├── data/
│   ├── DeveloperProfileUi.kt    -> data classes DeveloperProfileUi, SkillUi, ProjectUi
│   └── SampleData.kt            -> données locales
└── ui/
    ├── profile/
    │   ├── ProfileUiState.kt    -> état de l'écran + fonction filterProjects
    │   ├── ProfileViewModel.kt  -> MutableStateFlow privé, StateFlow public, actions
    │   ├── ProfileContainer.kt  -> récupère le ViewModel, collectAsState, passe les callbacks
    │   └── ProfileScreen.kt     -> écran stateless + les deux previews
    ├── components/
    │   ├── ProjectCard.kt       -> carte d'un projet avec le bouton favori
    │   ├── ProjectFilters.kt    -> champ de recherche, filtre favoris, compteur
    │   ├── ContactCard.kt       -> zone contact avec l'état local
    │   ├── ProfileHeader.kt     -> en-tête, avatar et badge
    │   └── SkillChip.kt         -> LazyRow des compétences
    └── theme/                   -> couleurs, typographie, formes (clair / sombre)
```

- **`ProfileViewModel`** : garde l'état, applique la recherche et les filtres, expose un `StateFlow`.
- **`ProfileUiState`** : data class qui regroupe tout ce que l'écran affiche.
- **`ProfileContainer`** : seul composable qui connaît le ViewModel ; il fait le lien avec l'écran.
- **`ProfileScreen`** : écran stateless, affiche les valeurs reçues et remonte les actions.
- **`ProjectCard`** : affiche un projet et son cœur, remonte le clic avec `onFavoriteClick`.

### Previews

Dans `ProfileScreen.kt`, les previews appellent directement `ProfileScreen` (sans ViewModel) :

- `ProfileScreenAllProjectsPreview` : recherche vide, tous les projets, aucun favori, thème clair ;
- `ProfileScreenFavoritesPreview` : recherche « compose », filtre favoris actif, plusieurs favoris, thème sombre.

## Capture d'écran

| Au lancement (clair) | Recherche + favoris (sombre) | Coordonnées affichées |
|---|---|---|
| ![Tous les projets](captures/interactif-clair.png) | ![Recherche et filtre favoris](captures/interactif-favoris-sombre.png) | ![Zone contact dépliée](captures/interactif-contact.png) |

Captures faites sur l'émulateur Android (Medium Phone, API 37).
