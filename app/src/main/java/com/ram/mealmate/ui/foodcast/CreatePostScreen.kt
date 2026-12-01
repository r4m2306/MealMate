package com.ram.mealmate.ui.foodcast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ram.mealmate.R
import com.ram.mealmate.ui.components.FormErrorBanner
import com.ram.mealmate.ui.components.MealMateTextField
import com.ram.mealmate.ui.components.UriImageOrPlaceholder
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.White

/** Form for a new Community post. */
@Composable
fun CreatePostScreen(
    onBack: () -> Unit,
    onPosted: () -> Unit,
    viewModel: CreatePostViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isPosted) { if (state.isPosted) onPosted() }

    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        // Null means the picker was dismissed: keep the current photo.
        if (uri != null) viewModel.onPhotoChange(uri.toString())
    }
    CreatePostContent(
        state = state,
        onPickPhoto = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
        onRemovePhoto = { viewModel.onPhotoChange(null) },
        onCaptionChange = viewModel::onCaptionChange,
        onTagsChange = viewModel::onTagsChange,
        onPost = viewModel::onPost,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostContent(
    state: CreatePostUiState,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onCaptionChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onPost: () -> Unit,
    onBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_create_post), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = innerPadding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PhotoBox(photoUri = state.photoUri, onPick = onPickPhoto, onRemove = onRemovePhoto)
            MealMateTextField(
                value = state.caption,
                onValueChange = onCaptionChange,
                label = stringResource(R.string.create_caption),
                placeholder = stringResource(R.string.create_caption_hint),
                imeAction = ImeAction.Default,
                singleLine = false,
                minLines = 3,
            )
            MealMateTextField(
                value = state.tags,
                onValueChange = onTagsChange,
                label = stringResource(R.string.create_tags),
                placeholder = stringResource(R.string.create_tags_hint),
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            )
            if (state.error != null) FormErrorBanner(stringResource(state.error))
            Button(
                onClick = onPost,
                enabled = state.canPost,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = Charcoal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = stringResource(R.string.create_post),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun PhotoBox(photoUri: String?, onPick: () -> Unit, onRemove: () -> Unit) {
    val label = stringResource(if (photoUri == null) R.string.create_add_photo else R.string.create_change_photo)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onPick),
        contentAlignment = Alignment.Center,
    ) {
        if (photoUri == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Outlined.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            UriImageOrPlaceholder(uri = photoUri, modifier = Modifier.fillMaxSize())
            IconButton(
                onClick = onRemove,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.55f),
                    contentColor = White,
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
            ) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_remove_photo))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreatePostPreview() {
    MealMateTheme(darkTheme = false) {
        CreatePostContent(CreatePostUiState(caption = "Adobo night"), {}, {}, {}, {}, {}, {})
    }
}
