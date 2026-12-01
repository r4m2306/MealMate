package com.ram.mealmate.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.data.FakeFoodCastRepository
import com.ram.mealmate.data.FakeRecipeCatalogRepository
import com.ram.mealmate.domain.BudgetPeriod
import com.ram.mealmate.domain.CatalogRecipe
import com.ram.mealmate.domain.CommunityPost
import com.ram.mealmate.domain.DietaryPreference
import com.ram.mealmate.domain.MealBudget
import com.ram.mealmate.domain.UserProfile
import com.ram.mealmate.ui.components.CompactOutlinedButton
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.LogoutDialog
import com.ram.mealmate.ui.components.MealMateCard
import com.ram.mealmate.ui.components.UriImageOrPlaceholder
import com.ram.mealmate.ui.foodcast.AvatarPlaceholder
import com.ram.mealmate.ui.recipe.RecipeGridCard
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.pageBackgroundColor
import com.ram.mealmate.ui.tracker.BudgetDialog
import com.ram.mealmate.ui.util.formatPeso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val AvatarSize = 96.dp
private const val POST_COLUMNS = 3
private const val RECIPE_COLUMNS = 2

/** The dialogs opened from the settings list. */
private enum class ProfileDialog { Diet, Budget, Theme, About, Logout }

/**
 * Profile, own posts, saved recipes and settings (Profile tab).
 *
 * @param bottomBar reserves the space covered by the app's bottom navigation bar.
 * @param scrollToTop emits when the already-selected Profile tab is tapped again.
 */
@Composable
fun ProfileScreen(
    onRecipeClick: (String) -> Unit,
    onLoggedOut: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    scrollToTop: Flow<Unit> = emptyFlow(),
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var dialog by rememberSaveable { mutableStateOf<ProfileDialog?>(null) }
    val closeDialog = { dialog = null }
    LaunchedEffect(scrollToTop) {
        scrollToTop.collect { listState.animateScrollToItem(0) }
    }
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        // Null means the picker was dismissed: keep the current photo.
        if (uri != null) viewModel.onAvatarPicked(uri.toString())
    }
    ProfileContent(
        state = state,
        onAvatarClick = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
        onEditProfile = { viewModel.onEditProfile() },
        onTabChange = { viewModel.onTabChange(it) },
        onRecipeClick = onRecipeClick,
        onUnsave = { viewModel.onUnsave(it) },
        onDietClick = { dialog = ProfileDialog.Diet },
        onBudgetClick = { dialog = ProfileDialog.Budget },
        onNotificationsChange = { viewModel.onNotificationsChange(it) },
        onThemeClick = { dialog = ProfileDialog.Theme },
        onAboutClick = { dialog = ProfileDialog.About },
        onLogoutClick = { dialog = ProfileDialog.Logout },
        bottomBar = bottomBar,
        listState = listState,
    )
    state.nameForm?.let { form ->
        EditProfileDialog(
            form = form,
            onNameChange = { viewModel.onNameChange(it) },
            onSave = viewModel::onSaveName,
            onDismiss = viewModel::onDismissEdit,
        )
    }
    when (dialog) {
        ProfileDialog.Diet -> DietaryPreferencesDialog(
            selected = state.profile.dietaryPreferences,
            onSave = {
                viewModel.onPreferencesChange(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        ProfileDialog.Budget -> state.budget?.let { budget ->
            BudgetDialog(
                budget = budget,
                onSave = {
                    viewModel.onBudgetChange(it)
                    closeDialog()
                },
                onDismiss = closeDialog,
            )
        }
        ProfileDialog.Theme -> ThemeDialog(
            selected = state.themeMode,
            onSelect = {
                viewModel.onThemeChange(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        ProfileDialog.About -> AboutDialog(onDismiss = closeDialog)
        ProfileDialog.Logout -> LogoutDialog(
            onConfirm = {
                closeDialog()
                viewModel.logout()
                onLoggedOut()
            },
            onDismiss = closeDialog,
        )
        null -> Unit
    }
}

@Composable
fun ProfileContent(
    state: ProfileUiState,
    onAvatarClick: () -> Unit,
    onEditProfile: () -> Unit,
    onTabChange: (ProfileTab) -> Unit,
    onRecipeClick: (String) -> Unit,
    onUnsave: (String) -> Unit,
    onDietClick: () -> Unit,
    onBudgetClick: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onThemeClick: () -> Unit,
    onAboutClick: () -> Unit,
    onLogoutClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
) {
    Scaffold(
        containerColor = pageBackgroundColor(),
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = bottomBar,
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                // Clear of the selected tab's circle, which rises above the bar.
                bottom = innerPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.error != null) {
                item(key = "error") { FormErrorBanner(stringResource(state.error)) }
            }
            item(key = "header") {
                ProfileHeader(state.profile, onAvatarClick = onAvatarClick, onEdit = onEditProfile)
            }
            item(key = "stats") { StatsRow(state) }
            item(key = "tabs") { TabSelector(state.tab, onTabChange) }
            when (state.tab) {
                ProfileTab.Posts -> {
                    if (state.posts.isEmpty()) {
                        item(key = "no_posts") { EmptyMessage(stringResource(R.string.profile_no_posts)) }
                    }
                    items(state.posts.chunked(POST_COLUMNS)) { row -> PostRow(row) }
                }
                ProfileTab.Saved -> {
                    if (state.savedRecipes.isEmpty()) {
                        item(key = "no_saved") { EmptyMessage(stringResource(R.string.profile_no_saved)) }
                    }
                    items(state.savedRecipes.chunked(RECIPE_COLUMNS)) { row -> RecipeRow(row, onRecipeClick, onUnsave) }
                }
            }
            item(key = "settings") {
                SettingsSection(
                    state = state,
                    onEditProfile = onEditProfile,
                    onDietClick = onDietClick,
                    onBudgetClick = onBudgetClick,
                    onNotificationsChange = onNotificationsChange,
                    onThemeClick = onThemeClick,
                    onAboutClick = onAboutClick,
                )
            }
            item(key = "logout") { LogoutButton(onLogoutClick) }
        }
    }
}

// --- Header ---

@Composable
private fun ProfileHeader(profile: UserProfile, onAvatarClick: () -> Unit, onEdit: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        val description = stringResource(R.string.cd_change_avatar)
        Box(
            Modifier
                .size(AvatarSize)
                .clickable(role = Role.Button, onClick = onAvatarClick)
                .semantics { contentDescription = description },
        ) {
            if (profile.avatarUri == null) {
                AvatarPlaceholder(size = AvatarSize)
            } else {
                UriImageOrPlaceholder(
                    uri = profile.avatarUri,
                    modifier = Modifier
                        .size(AvatarSize)
                        .clip(CircleShape),
                )
            }
            Icon(
                Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = Charcoal,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(SageGreen, CircleShape)
                    .padding(6.dp)
                    .size(16.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = profile.name ?: stringResource(R.string.home_name_fallback),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = profile.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        CompactOutlinedButton(
            text = stringResource(R.string.profile_edit),
            onClick = onEdit,
            modifier = Modifier.width(160.dp),
        )
    }
}

@Composable
private fun StatsRow(state: ProfileUiState) {
    MealMateCard(Modifier.fillMaxWidth()) {
        Row {
            Stat(state.savedRecipes.size, stringResource(R.string.profile_stat_saved), Modifier.weight(1f))
            Stat(state.posts.size, stringResource(R.string.profile_stat_posts), Modifier.weight(1f))
            Stat(state.streamsWatched, stringResource(R.string.profile_stat_watched), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// --- Posts & saved ---

@Composable
private fun TabSelector(selected: ProfileTab, onSelect: (ProfileTab) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        ProfileTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                shape = SegmentedButtonDefaults.itemShape(index, ProfileTab.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text(
                    stringResource(
                        when (tab) {
                            ProfileTab.Posts -> R.string.profile_tab_posts
                            ProfileTab.Saved -> R.string.profile_tab_saved
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
    )
}

@Composable
private fun PostRow(posts: List<CommunityPost>) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        posts.forEach { post ->
            UriImageOrPlaceholder(
                uri = post.photoUri,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .semantics { contentDescription = post.caption },
            )
        }
        repeat(POST_COLUMNS - posts.size) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun RecipeRow(recipes: List<CatalogRecipe>, onClick: (String) -> Unit, onUnsave: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        recipes.forEach { recipe ->
            RecipeGridCard(
                recipe = recipe,
                saved = true,
                onToggleSaved = { onUnsave(recipe.id) },
                onClick = { onClick(recipe.id) },
                modifier = Modifier.weight(1f),
            )
        }
        repeat(RECIPE_COLUMNS - recipes.size) { Spacer(Modifier.weight(1f)) }
    }
}

// --- Settings ---

@Composable
private fun SettingsSection(
    state: ProfileUiState,
    onEditProfile: () -> Unit,
    onDietClick: () -> Unit,
    onBudgetClick: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onThemeClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    val preferences = DietaryPreference.entries.filter { it in state.profile.dietaryPreferences }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.profile_settings),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(top = 8.dp)
                .semantics { heading() },
        )
        MealMateCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) {
            SettingsRow(Icons.Outlined.Edit, stringResource(R.string.profile_edit), onClick = onEditProfile)
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.Restaurant,
                title = stringResource(R.string.profile_diet),
                detail = if (preferences.isEmpty()) {
                    stringResource(R.string.profile_diet_none)
                } else {
                    preferences.map { stringResource(it.label) }.joinToString(", ")
                },
                onClick = onDietClick,
            )
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.AccountBalanceWallet,
                title = stringResource(
                    when (state.budget?.period) {
                        BudgetPeriod.Daily -> R.string.profile_budget_daily
                        BudgetPeriod.Weekly, null -> R.string.profile_budget_weekly
                    }
                ),
                detail = state.budget?.let { formatPeso(it.amount) },
                onClick = onBudgetClick,
            )
            HorizontalDivider()
            NotificationsRow(state.profile.notificationsEnabled, onNotificationsChange)
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.DarkMode,
                title = stringResource(R.string.profile_theme),
                detail = stringResource(state.themeMode.label),
                onClick = onThemeClick,
            )
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.profile_about),
                detail = stringResource(R.string.profile_version, appVersion()),
                onClick = onAboutClick,
            )
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, onClick: () -> Unit, detail: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NotificationsRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    // The whole row is the switch, so it's easy to hit and reads as one thing to TalkBack.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.profile_notifications),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = enabled, onCheckedChange = null)
    }
}

@Composable
private fun LogoutButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
    ) {
        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_logout), fontWeight = FontWeight.SemiBold)
    }
}

private val previewState = ProfileUiState(
    profile = UserProfile(
        name = "Foodie",
        email = "foodie@example.com",
        dietaryPreferences = setOf(DietaryPreference.Halal, DietaryPreference.LowSugar),
    ),
    posts = FakeFoodCastRepository.samplePosts(),
    savedRecipes = FakeRecipeCatalogRepository.SAMPLE_RECIPES.take(3),
    streamsWatched = 4,
    budget = MealBudget(),
)

@Preview(name = "Profile – posts", showBackground = true, showSystemUi = true)
@Composable
private fun ProfilePostsPreview() {
    MealMateTheme(darkTheme = false) {
        ProfileContent(previewState, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Profile – saved, dark", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileSavedPreview() {
    MealMateTheme(darkTheme = true) {
        ProfileContent(previewState.copy(tab = ProfileTab.Saved), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Profile – new user", showBackground = true, showSystemUi = true)
@Composable
private fun ProfileEmptyPreview() {
    MealMateTheme(darkTheme = false) {
        ProfileContent(
            ProfileUiState(UserProfile(email = "new@example.com"), budget = MealBudget()),
            {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
        )
    }
}
