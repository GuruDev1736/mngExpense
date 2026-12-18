package com.guruprasad.mngexpense.ui.screens.onboarding

import android.Manifest
import androidx.activity.compose.LocalActivity
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.reminder.ReminderPrefs
import com.guruprasad.mngexpense.ui.common.CurrencyPickerDialog
import com.guruprasad.mngexpense.ui.screens.setting.setHomeCurrency
import com.guruprasad.mngexpense.util.AppCurrency
import com.guruprasad.mngexpense.util.AppLanguage
import com.guruprasad.mngexpense.util.Language
import com.guruprasad.mngexpense.util.currencyName
import com.guruprasad.mngexpense.util.currencySymbol
import com.guruprasad.mngexpense.util.money
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

/**
 * A picture above the text, or beside it when the window is wide and short (landscape). The
 * text scrolls if it doesn't fit, e.g. with a large font size.
 */
@Composable
private fun PageLayout(art: @Composable (Modifier) -> Unit, text: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val height = maxHeight
        val width = maxWidth
        if (width > height && width >= 560.dp) {
            Row(Modifier.fillMaxSize().padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(0.8f), contentAlignment = Alignment.Center) {
                    art(Modifier.size(min(height, width * 0.38f)))
                }
                Spacer(Modifier.width(32.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), content = text)
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = height),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                art(Modifier.padding(vertical = 8.dp).size(min(width * 0.82f, height * 0.46f)))
                Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 24.dp), content = text)
            }
        }
    }
}

@Composable
private fun Heading(text: String, palette: PagePalette) {
    Text(
        text, color = palette.text, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp, style = TextStyle(lineBreak = LineBreak.Heading), modifier = Modifier.semantics { heading() }
    )
}

@Composable
private fun Body(text: String, palette: PagePalette, modifier: Modifier = Modifier) {
    Text(text, color = palette.softText, fontSize = 17.sp, lineHeight = 25.sp, modifier = modifier)
}

// ---- 1. Welcome + language ----

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WelcomePage(palette: PagePalette, active: Boolean, played: Boolean, onPlayed: () -> Unit) {
    val intro = rememberIntro(active, played, 2200, onPlayed)
    PageLayout(art = { WelcomeArt(intro, palette, it) }) {
        Heading(stringResource(R.string.onb_welcome_title), palette)
        Body(stringResource(R.string.onb_welcome_text), palette, Modifier.padding(top = 10.dp))
        Spacer(Modifier.height(22.dp))
        val activity = LocalActivity.current
        // What's on screen now: the language picked in the app, or the phone's
        val shown = Language.fromTag(LocalConfiguration.current.locales[0].toLanguageTag())
            .takeIf { it != Language.SYSTEM } ?: Language.ENGLISH
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Language.entries.filter { it != Language.SYSTEM }.forEach { language ->
                val selected = language == shown
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) palette.button else palette.card,
                    contentColor = if (selected) palette.onButton else palette.onCard,
                    modifier = Modifier.selectable(selected, role = Role.RadioButton) {
                        if (!selected && activity != null) AppLanguage.set(activity, language)
                    }
                ) {
                    Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                        Text(language.nativeName.orEmpty(), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ---- 2. Privacy ----

@Composable
internal fun PrivacyPage(palette: PagePalette, active: Boolean, played: Boolean, onPlayed: () -> Unit) {
    val intro = rememberIntro(active, played, 2400, onPlayed)
    PageLayout(art = { PrivacyArt(intro, palette, it) }) {
        Heading(stringResource(R.string.onb_private_title), palette)
        Spacer(Modifier.height(14.dp))
        Promise(Icons.Filled.PersonOff, R.string.onb_no_account, R.string.onb_no_account_desc, palette)
        Promise(Icons.Filled.Block, R.string.onb_no_ads, R.string.onb_no_ads_desc, palette)
        Promise(Icons.Filled.PhoneAndroid, R.string.onb_on_phone, R.string.onb_on_phone_desc, palette)
        // Said openly: the one thing the app does send
        Text(
            stringResource(R.string.onb_crash_note), color = palette.softText, fontSize = 14.sp, lineHeight = 20.sp,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun Promise(icon: ImageVector, title: Int, text: Int, palette: PagePalette) {
    Row(Modifier.padding(vertical = 7.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(14.dp), color = palette.card, contentColor = palette.onCard) {
            Icon(icon, contentDescription = null, modifier = Modifier.padding(11.dp).size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(stringResource(title), color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(text), color = palette.softText, fontSize = 15.sp, lineHeight = 21.sp)
        }
    }
}

// ---- 3. Try it ----

private class DemoItem(val label: Int, val amount: Int, val color: Color, val icon: ImageVector)

private val DemoItems = listOf(
    DemoItem(R.string.onb_item_chai, 20, Brand.Green, Icons.Filled.Coffee),
    DemoItem(R.string.onb_item_auto, 60, Brand.Orange, Icons.Filled.ElectricRickshaw),
    DemoItem(R.string.onb_item_snacks, 120, Brand.Amber, Icons.Filled.Fastfood),
    DemoItem(R.string.onb_item_movie, 250, Brand.Pink, Icons.Filled.Movie)
)

@Composable
internal fun TryPage(palette: PagePalette) {
    // How often each item was tapped
    var taps by rememberSaveable(stateSaver = listSaver<List<Int>, Int>(save = { it }, restore = { it })) {
        mutableStateOf(List(DemoItems.size) { 0 })
    }
    val total = DemoItems.indices.sumOf { DemoItems[it].amount * taps[it] }
    PageLayout(
        art = { modifier ->
            Box(modifier, contentAlignment = Alignment.Center) {
                DemoRing(
                    DemoItems.mapIndexed { i, item -> item.color to (item.amount * taps[i]).toFloat() },
                    track = palette.text.copy(alpha = 0.10f),
                    modifier = Modifier.padding(16.dp)
                )
                val shown by animateFloatAsState(total.toFloat(), tween(450), label = "total")
                val empty = stringResource(R.string.onb_try_empty)
                Text(
                    if (total == 0) empty else money(shown.toInt().toDouble(), rounded = true),
                    color = palette.text, textAlign = TextAlign.Center,
                    fontSize = if (total == 0) 20.sp else 36.sp, lineHeight = if (total == 0) 26.sp else 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.widthIn(max = 150.dp).clearAndSetSemantics {
                        // The amount counts up on screen; a screen reader hears only the result
                        contentDescription = if (total == 0) empty else money(total.toDouble(), rounded = true)
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }
        }
    ) {
        Heading(stringResource(R.string.onb_try_title), palette)
        Body(stringResource(R.string.onb_try_text), palette, Modifier.padding(top = 10.dp))
        Spacer(Modifier.height(18.dp))
        DemoItems.indices.chunked(2).forEach { pair ->
            Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { i ->
                    val item = DemoItems[i]
                    Surface(
                        onClick = { taps = taps.toMutableList().also { it[i] = (it[i] + 1).coerceAtMost(99) } },
                        shape = RoundedCornerShape(16.dp), color = palette.card, contentColor = palette.onCard,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(Modifier.heightIn(min = 60.dp).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(10.dp), color = item.color, contentColor = Brand.Ink) {
                                Icon(item.icon, contentDescription = null, modifier = Modifier.padding(6.dp).size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            // Below each other: side by side, a large font size breaks the words
                            Column {
                                Text(stringResource(item.label), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(money(item.amount.toDouble(), rounded = true), color = palette.softText, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.onb_try_note), color = palette.softText, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

// ---- 4. Set up ----

private val CardShape = RoundedCornerShape(20.dp)
private val AMOUNT_INPUT = Regex("""\d{0,9}(\.\d{0,2})?""")

/** What was filled in on the last page; saved when the user finishes. */
@Stable
internal class SetupState(budgetText: String, reminder: Boolean) {
    var budgetText by mutableStateOf(budgetText)
        private set
    var reminder by mutableStateOf(reminder)

    /** Null: no budget wanted. */
    val budget: Double? get() = budgetText.toDoubleOrNull()?.takeIf { it > 0 }

    fun onBudgetChange(text: String) {
        val v = text.replace(',', '.')
        if (AMOUNT_INPUT.matches(v)) budgetText = v
    }

    companion object {
        val Saver: Saver<SetupState, Any> = listSaver(
            save = { listOf(it.budgetText, it.reminder) },
            restore = { SetupState(it[0] as String, it[1] as Boolean) }
        )
    }
}

@Composable
internal fun rememberSetupState(): SetupState {
    val context = LocalContext.current
    return rememberSaveable(saver = SetupState.Saver) {
        // Before Android 13 nothing needs to be allowed, so the reminder starts switched on
        SetupState("", reminder = NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
}

@Composable
internal fun SetupPage(palette: PagePalette, state: SetupState) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
        ) {
            Heading(stringResource(R.string.onb_setup_title), palette)
            Body(stringResource(R.string.onb_setup_text), palette, Modifier.padding(top = 10.dp, bottom = 18.dp))
            CurrencyRow(palette)
            Spacer(Modifier.height(12.dp))
            BudgetCard(palette, state)
            Spacer(Modifier.height(12.dp))
            ReminderRow(palette, state)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SetupCard(palette: PagePalette, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = CardShape, color = palette.card, contentColor = palette.onCard,
        border = BorderStroke(1.dp, palette.text.copy(alpha = 0.10f)), modifier = modifier.fillMaxWidth()
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
private fun CurrencyRow(palette: PagePalette) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val scope = rememberCoroutineScope()
    var picking by rememberSaveable { mutableStateOf(false) }
    SetupCard(palette, Modifier.clip(CardShape).clickable(role = Role.Button) { picking = true }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CurrencyExchange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.currency_home_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("${currencyName(AppCurrency.code, locale)} (${currencySymbol()})", color = palette.softText, fontSize = 14.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
    if (picking) CurrencyPickerDialog(
        title = stringResource(R.string.currency_home_title),
        selected = AppCurrency.code,
        onPick = {
            picking = false
            setHomeCurrency(context, it, scope)
        },
        onDismiss = { picking = false }
    )
}

@Composable
private fun BudgetCard(palette: PagePalette, state: SetupState) {
    SetupCard(palette) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Text(stringResource(R.string.onb_budget_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        OutlinedTextField(
            value = state.budgetText,
            onValueChange = state::onBudgetChange,
            label = { Text(stringResource(R.string.onb_budget_hint)) },
            prefix = { Text(currencySymbol() + " ") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        // A budget of which 80% is used: where the app's first alert comes
        val fill by animateFloatAsState(if (state.budget == null) 0f else 0.8f, tween(700), label = "budget")
        Canvas(Modifier.padding(top = 14.dp).fillMaxWidth().height(10.dp)) {
            val radius = CornerRadius(size.height / 2)
            drawRoundRect(palette.onCard.copy(alpha = 0.12f), cornerRadius = radius)
            if (fill > 0.02f) drawRoundRect(Brand.Green, size = Size(size.width * fill, size.height), cornerRadius = radius)
        }
        val budget = state.budget
        Text(
            when {
                budget == null -> stringResource(R.string.onb_budget_none)
                // The alert is a notification: promise it only if those are on
                state.reminder -> stringResource(
                    R.string.onb_budget_alert, money(budget / 30, rounded = true), money(budget * 0.8, rounded = true)
                )
                else -> stringResource(R.string.onb_budget_day, money(budget / 30, rounded = true))
            },
            color = palette.softText, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun ReminderRow(palette: PagePalette, state: SetupState) {
    val context = LocalContext.current
    var blocked by rememberSaveable { mutableStateOf(false) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        state.reminder = granted
        blocked = !granted
    }
    fun onChange(on: Boolean) {
        val allowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        when {
            !on || allowed -> { state.reminder = on; blocked = false }
            Build.VERSION.SDK_INT >= 33 -> askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> blocked = true
        }
    }
    SetupCard(palette, Modifier.clip(CardShape).toggleable(state.reminder, role = Role.Switch, onValueChange = ::onChange)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.reminder_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (blocked) stringResource(R.string.onb_reminder_blocked)
                    else stringResource(R.string.reminder_on_desc, reminderTimeText(context)),
                    color = palette.softText, fontSize = 14.sp, lineHeight = 20.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = state.reminder, onCheckedChange = null)
        }
    }
}

/** In the phone's own 12/24-hour setting. */
private fun reminderTimeText(context: Context): String =
    android.text.format.DateFormat.getTimeFormat(context).format(
        Date.from(LocalDate.now().atTime(ReminderPrefs.time(context)).atZone(ZoneId.systemDefault()).toInstant())
    )
