package com.ram.mealmate.ui.screens.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ram.mealmate.R
import com.ram.mealmate.ui.components.PageIndicator
import com.ram.mealmate.ui.components.PrimaryOutlinedButton
import com.ram.mealmate.ui.theme.Charcoal
import com.ram.mealmate.ui.theme.CharcoalMuted
import com.ram.mealmate.ui.theme.MealMateTheme
import com.ram.mealmate.ui.theme.SageGreen
import com.ram.mealmate.ui.theme.SageGreenDark
import com.ram.mealmate.ui.theme.White
import kotlinx.coroutines.launch

data class OnboardingPage(
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
    // TODO: Replace with your artwork (e.g. @DrawableRes val illustration: Int) once the files are added.
    val placeholderIcon: ImageVector,
)

val onboardingPages = listOf(
    OnboardingPage(R.string.onboarding_title_1, R.string.onboarding_subtitle_1, Icons.Outlined.RestaurantMenu),
    OnboardingPage(R.string.onboarding_title_2, R.string.onboarding_subtitle_2, Icons.Outlined.AutoAwesome),
    OnboardingPage(R.string.onboarding_title_3, R.string.onboarding_subtitle_3, Icons.Outlined.LiveTv),
    OnboardingPage(R.string.onboarding_title_4, R.string.onboarding_subtitle_4, Icons.Outlined.Insights),
    OnboardingPage(R.string.onboarding_title_5, R.string.onboarding_subtitle_5, Icons.AutoMirrored.Outlined.MenuBook),
)

/**
 * 5-page onboarding. Pages change by swiping or with the Next button; on the last page the
 * button reads "Get started" and calls [onGetStarted].
 */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(pageCount = { onboardingPages.size }),
) {
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    // The onboarding design is light-only: green fading to white.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to SageGreen, 0.65f to White, 1f to White))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                OnboardingPageContent(onboardingPages[pageIndex])
            }

            PageIndicator(
                pageCount = onboardingPages.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.padding(vertical = 24.dp),
            )

            PrimaryOutlinedButton(
                contentColor = SageGreenDark, // this page is light in both themes
                text = stringResource(if (isLastPage) R.string.onboarding_get_started else R.string.onboarding_next),
                onClick = {
                    if (isLastPage) {
                        onGetStarted()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Charcoal,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(page.subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = CharcoalMuted,
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            IllustrationPlaceholder(page.placeholderIcon)
        }
    }
}

// TODO: Replace this placeholder with the real onboarding artwork, e.g.
//  Image(painterResource(R.drawable.onboarding_1), contentDescription = null, modifier = Modifier.fillMaxWidth())
@Composable
private fun IllustrationPlaceholder(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(220.dp)
            .background(White.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SageGreenDark,
            modifier = Modifier.size(96.dp),
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingFirstPagePreview() {
    MealMateTheme(darkTheme = false) { OnboardingScreen(onGetStarted = {}) }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingLastPagePreview() {
    MealMateTheme(darkTheme = false) {
        OnboardingScreen(
            onGetStarted = {},
            pagerState = rememberPagerState(initialPage = onboardingPages.lastIndex) { onboardingPages.size },
        )
    }
}
