package com.guruprasad.mngexpense.ui.screens.onboarding

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.ui.screens.backup.RestorePrompt
import com.guruprasad.mngexpense.ui.screens.backup.RestorePromptState
import com.guruprasad.mngexpense.ui.screens.backup.RestorePromptViewModel
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

internal const val PAGE_WELCOME = 0
internal const val PAGE_PRIVACY = 1
internal const val PAGE_TRY = 2
internal const val PAGE_SETUP = 3
internal const val PAGE_COUNT = 4

/**
 * The welcome screens, shown once to new users instead of two dialogs at first launch:
 * welcome + language, privacy, a demo to play with, and an optional set-up.
 * [onAddExpense] opens the add form after the last one.
 */
@Composable
fun OnboardingScreen(
    vm: OnboardingViewModel,
    onAddExpense: () -> Unit,
    restoreVm: RestorePromptViewModel = viewModel(factory = RestorePromptViewModel.Factory)
) {
    val restored by restoreVm.restored.collectAsStateWithLifecycle()
    val restoreState by restoreVm.state.collectAsStateWithLifecycle()
    var askedRestore by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(restored) { if (restored) vm.restored() }

    OnboardingTheme {
        OnboardingContent(
            startPage = vm.startPage,
            onPage = vm::onPage,
            onSkip = {
                restoreVm.dismiss()
                vm.skip()
            },
            onHaveBackup = {
                restoreVm.reopen()
                askedRestore = true
            },
            onComplete = { budget, reminder, addExpense ->
                restoreVm.dismiss()
                vm.complete(budget, reminder)
                if (addExpense) onAddExpense()
            }
        )
        // Only when asked for, or when a backup was found without asking
        if (askedRestore || restoreState is RestorePromptState.Found) RestorePrompt(restoreVm)
    }
}

@Composable
internal fun OnboardingContent(
    startPage: Int,
    onPage: (Int) -> Unit,
    onSkip: () -> Unit,
    onHaveBackup: () -> Unit,
    onComplete: (budget: Double?, reminder: Boolean, addExpense: Boolean) -> Unit
) {
    val pages = if (isSystemInDarkTheme()) DarkPages else LightPages
    val pager = rememberPagerState(startPage.coerceIn(0, PAGE_COUNT - 1)) { PAGE_COUNT }
    val scope = rememberCoroutineScope()
    val setup = rememberSetupState()
    var welcomePlayed by rememberSaveable { mutableStateOf(false) }
    var privacyPlayed by rememberSaveable { mutableStateOf(false) }

    /** The colours between the two pages on screen. */
    val palette by remember(pages) {
        derivedStateOf {
            val offset = pager.currentPageOffsetFraction
            val other = pager.currentPage + if (offset < 0) -1 else 1
            pages[pager.currentPage].blend(pages[other.coerceIn(0, PAGE_COUNT - 1)], offset.absoluteValue)
        }
    }
    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    LaunchedEffect(pager.settledPage) { onPage(pager.settledPage) }
    BackHandler(enabled = pager.currentPage > 0) { goTo(pager.currentPage - 1) }
    StatusBarIcons(dark = pages[pager.currentPage].lightBackground)

    Box(Modifier.fillMaxSize().drawBehind { drawRect(palette.background) }) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
                // The last page has its own way out: "Explore the app"
                androidx.compose.animation.AnimatedVisibility(
                    visible = pager.currentPage != PAGE_SETUP, enter = fadeIn(), exit = fadeOut()
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.padding(end = 8.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.text)
                    ) { Text(stringResource(R.string.onb_skip), fontSize = 16.sp) }
                }
            }

            HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { page ->
                val colors = pages[page]
                val active = pager.settledPage == page
                when (page) {
                    PAGE_WELCOME -> WelcomePage(colors, active, welcomePlayed) { welcomePlayed = true }
                    PAGE_PRIVACY -> PrivacyPage(colors, active, privacyPlayed) { privacyPlayed = true }
                    PAGE_TRY -> TryPage(colors)
                    else -> SetupPage(colors, setup)
                }
            }

            val page = pager.currentPage
            val last = page == PAGE_SETUP
            val mainButton: @Composable (Modifier) -> Unit = { modifier ->
                Button(
                    onClick = { if (last) onComplete(setup.budget, setup.reminder, true) else goTo(page + 1) },
                    modifier = modifier,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.button, contentColor = palette.onButton)
                ) {
                    Text(
                        stringResource(
                            when (page) {
                                PAGE_WELCOME -> R.string.onb_start
                                PAGE_SETUP -> R.string.onb_add_first
                                else -> R.string.onb_next
                            }
                        ),
                        fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
                    )
                }
            }
            val link: @Composable () -> Unit = {
                val text = when (page) {
                    PAGE_WELCOME -> R.string.onb_have_backup
                    PAGE_SETUP -> R.string.onb_explore
                    else -> null
                }
                if (text != null) TextButton(
                    onClick = { if (last) onComplete(setup.budget, setup.reminder, false) else onHaveBackup() },
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.text)
                ) { Text(stringResource(text), fontSize = 16.sp) }
            }

            if (LocalConfiguration.current.screenHeightDp < 480) {
                // A phone in landscape: one row, leaving the height to the page
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PageDots(page, palette)
                    Spacer(Modifier.weight(1f))
                    link()
                    Spacer(Modifier.size(12.dp))
                    mainButton(Modifier.heightIn(min = 48.dp).widthIn(min = 180.dp))
                }
            } else {
                Column(
                    Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 24.dp).padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PageDots(page, palette)
                    Spacer(Modifier.size(16.dp))
                    mainButton(Modifier.fillMaxWidth().heightIn(min = 56.dp))
                    // Always takes its space, so the main button doesn't jump between pages
                    Box(Modifier.heightIn(min = 52.dp), contentAlignment = Alignment.Center) { link() }
                }
            }
        }
    }
}

@Composable
private fun PageDots(current: Int, palette: PagePalette) {
    val description = stringResource(R.string.onb_page, current + 1, PAGE_COUNT)
    Row(
        Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(PAGE_COUNT) { i ->
            val width by androidx.compose.animation.core.animateDpAsState(if (i == current) 28.dp else 8.dp, label = "dot")
            Box(
                Modifier.size(width, 8.dp)
                    .background(palette.text.copy(alpha = if (i == current) 1f else 0.3f), CircleShape)
            )
        }
    }
}

/** The page now deciding the bar icons: one fading out must not undo what the next one set. */
private var barIconsOwner: Any? = null

/** Status and navigation bar icons that stay readable on each page; put back when leaving. */
@Composable
internal fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    val normal = !isSystemInDarkTheme()
    val controller = remember(window, view) { WindowCompat.getInsetsController(window, view) }
    val owner = remember { Any() }
    LaunchedEffect(dark) {
        barIconsOwner = owner
        controller.isAppearanceLightStatusBars = dark
        controller.isAppearanceLightNavigationBars = dark
    }
    DisposableEffect(controller, normal) {
        onDispose {
            if (barIconsOwner === owner) {
                controller.isAppearanceLightStatusBars = normal
                controller.isAppearanceLightNavigationBars = normal
                barIconsOwner = null
            }
        }
    }
}
