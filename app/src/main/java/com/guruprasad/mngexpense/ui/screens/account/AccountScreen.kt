package com.guruprasad.mngexpense.ui.screens.account

import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.guruprasad.mngexpense.R
import com.guruprasad.mngexpense.data.account.Account
import com.guruprasad.mngexpense.data.account.AccountError
import com.guruprasad.mngexpense.data.account.AccountRules
import com.guruprasad.mngexpense.ui.screens.onboarding.Brand
import com.guruprasad.mngexpense.ui.screens.onboarding.DarkPages
import com.guruprasad.mngexpense.ui.screens.onboarding.LightPages
import com.guruprasad.mngexpense.ui.screens.onboarding.OnboardingTheme
import com.guruprasad.mngexpense.ui.screens.onboarding.StatusBarIcons
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The sign-in question before Home, shown once. "Skip" is always in reach. */
@Composable
fun SignInPrompt(vm: AccountViewModel) = OnboardingTheme {
    SignInPage(vm) {
        TextButton(
            onClick = vm::skipPrompt,
            enabled = !vm.busy,
            colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp)
        ) { Text(stringResource(R.string.account_skip), fontSize = 16.sp) }
    }
}

/** Menu → Account: the sign-in form, or the account when signed in. */
@Composable
fun AccountScreen(vm: AccountViewModel, onBack: () -> Unit) = OnboardingTheme {
    val account by vm.account.collectAsStateWithLifecycle()
    val backButton: @Composable BoxScope.() -> Unit = {
        IconButton(
            onClick = { vm.clearMessages(); onBack() },
            colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 4.dp)
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
    }
    when (val user = account) {
        null -> SignInPage(vm, backButton)
        else -> AccountDetails(vm, user, backButton)
    }
}

/** The last welcome page's colours, so both feel like one flow. */
@Composable
private fun sheetPalette() = (if (isSystemInDarkTheme()) DarkPages else LightPages).last()

private enum class Field { NAME, EMAIL, PASSWORD }

@Composable
private fun SignInPage(vm: AccountViewModel, corner: @Composable BoxScope.() -> Unit) {
    var focused by remember { mutableStateOf<Field?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    val typed = when (focused) {
        Field.NAME -> vm.name
        Field.EMAIL -> vm.email
        else -> null
    }
    val mood = BuddyMood(
        lookAt = typed?.let { (it.length / 12f - 1f).coerceIn(-1f, 1f) },
        hidesEyes = focused == Field.PASSWORD,
        peeks = passwordVisible,
        sad = vm.error != null
    )
    val firstName = vm.name.trim().substringBefore(' ').take(16)
    HeroPage(
        mood = mood,
        title = when {
            !vm.creating -> stringResource(R.string.account_hero_back)
            firstName.isEmpty() -> stringResource(R.string.account_hero_new)
            else -> stringResource(R.string.account_hello, firstName)
        },
        subtitle = stringResource(
            when {
                !vm.creating -> R.string.account_hero_back_sub
                firstName.isEmpty() -> R.string.account_hero_new_sub
                else -> R.string.account_hello_sub
            }
        ),
        corner = corner
    ) {
        SignInForm(vm, passwordVisible, { passwordVisible = it }) { field, hasFocus ->
            if (hasFocus) focused = field else if (focused == field) focused = null
        }
    }
}

/** The brand-coloured top with the character, and a sheet with [content] below (beside it in landscape). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroPage(
    mood: BuddyMood,
    title: String,
    subtitle: String,
    corner: @Composable BoxScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    StatusBarIcons(dark = false)
    val typing = WindowInsets.isImeVisible
    val sheetColor = sheetPalette().background
    val sheet: @Composable (Modifier, Shape) -> Unit = { modifier, shape ->
        Surface(modifier, shape = shape, color = sheetColor) {
            Box(
                Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.End)),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content
                )
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Brand.Navy, Color(0xFF35509A))))) {
        if (LocalConfiguration.current.screenHeightDp < 480) Row {
            // A phone in landscape
            Box(Modifier.weight(0.7f).fillMaxHeight().safeDrawingPadding()) {
                Hero(mood, title, subtitle, small = true, Modifier.align(Alignment.Center))
                corner()
            }
            sheet(Modifier.weight(1f).fillMaxHeight().statusBarsPadding(), RoundedCornerShape(topStart = 32.dp))
        } else Column {
            Box(Modifier.fillMaxWidth().statusBarsPadding()) {
                FloatingIcons(Modifier.matchParentSize(), visible = !typing)
                Hero(mood, title, subtitle, small = typing, Modifier.align(Alignment.Center).padding(vertical = if (typing) 10.dp else 22.dp))
                corner()
            }
            sheet(Modifier.weight(1f).fillMaxWidth(), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
        }
    }
}

@Composable
private fun Hero(mood: BuddyMood, title: String, subtitle: String, small: Boolean, modifier: Modifier) {
    val size by animateDpAsState(if (small) 84.dp else 136.dp, label = "buddy")
    Column(modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ChartBuddy(mood, Modifier.size(size))
        Spacer(Modifier.size(if (small) 6.dp else 14.dp))
        Text(
            title,
            style = if (small) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        if (!small) Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Brand.Sky, textAlign = TextAlign.Center)
    }
}

private class Floating(val icon: ImageVector, val color: Color, val x: Float, val y: Float, val size: Dp, val phase: Float)

private val FloatingItems = listOf(
    Floating(Icons.Filled.Coffee, Brand.Green, 0.12f, 0.46f, 46.dp, 0f),
    Floating(Icons.Filled.ElectricRickshaw, Brand.Orange, 0.88f, 0.50f, 48.dp, 0.4f),
    Floating(Icons.Filled.Movie, Brand.Pink, 0.25f, 0.16f, 36.dp, 0.7f),
    Floating(Icons.Filled.Fastfood, Brand.Amber, 0.74f, 0.18f, 36.dp, 0.2f)
)

/** Everyday expenses drifting around the character; they leave when the keyboard needs the space. */
@Composable
private fun FloatingIcons(modifier: Modifier, visible: Boolean) {
    val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "icons")
    val time by rememberInfiniteTransition(label = "float").animateFloat(
        0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "time"
    )
    BoxWithConstraints(modifier.graphicsLayer { this.alpha = alpha }) {
        FloatingItems.forEach { item ->
            Box(
                Modifier
                    .offset(maxWidth * item.x - item.size / 2, maxHeight * item.y - item.size / 2)
                    .graphicsLayer {
                        val angle = (time + item.phase) * 2 * PI.toFloat()
                        translationY = sin(angle) * 6.dp.toPx()
                        rotationZ = cos(angle) * 6f
                    }
                    .size(item.size)
                    .background(item.color, RoundedCornerShape(item.size * 0.32f)),
                contentAlignment = Alignment.Center
            ) { Icon(item.icon, contentDescription = null, Modifier.size(item.size * 0.55f), tint = Brand.Ink) }
        }
    }
}

@Composable
private fun ColumnScope.SignInForm(
    vm: AccountViewModel,
    passwordVisible: Boolean,
    onPasswordVisible: (Boolean) -> Unit,
    onFocus: (Field, Boolean) -> Unit
) {
    val activity = LocalActivity.current
    val focus = LocalFocusManager.current
    fun submit() {
        focus.clearFocus()
        vm.submit()
    }
    ModeSwitch(vm.creating, enabled = !vm.busy) { if (it != vm.creating) vm.switchMode() }

    if (vm.googleAvailable && activity != null) {
        GoogleButton(enabled = !vm.busy) { vm.google(activity) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f))
            Text(
                stringResource(R.string.account_or), Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(Modifier.weight(1f))
        }
    }

    AnimatedVisibility(vm.creating) {
        SoftField(
            value = vm.name,
            onValueChange = { vm.name = it; vm.clearMessages() },
            label = R.string.account_name,
            icon = Icons.Filled.Person,
            isError = vm.error == AccountError.NAME_MISSING,
            enabled = !vm.busy,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.onFocusChanged { onFocus(Field.NAME, it.isFocused) }
                .semantics { contentType = ContentType.PersonFullName }
        )
    }
    SoftField(
        value = vm.email,
        onValueChange = { vm.email = it; vm.clearMessages() },
        label = R.string.account_email,
        icon = Icons.Filled.Email,
        isError = vm.error == AccountError.EMAIL_INVALID || vm.error == AccountError.EMAIL_IN_USE,
        enabled = !vm.busy,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier.onFocusChanged { onFocus(Field.EMAIL, it.isFocused) }
            .semantics { contentType = ContentType.EmailAddress }
    )
    PasswordField(
        value = vm.password,
        onValueChange = { vm.password = it; vm.clearMessages() },
        visible = passwordVisible,
        onVisible = onPasswordVisible,
        isNew = vm.creating,
        isError = vm.error in PASSWORD_ERRORS,
        enabled = !vm.busy,
        onDone = ::submit,
        modifier = Modifier.onFocusChanged { onFocus(Field.PASSWORD, it.isFocused) }
    )
    if (!vm.creating) TextButton(
        onClick = vm::forgotPassword, enabled = !vm.busy, modifier = Modifier.align(Alignment.End)
    ) { Text(stringResource(R.string.account_forgot)) }

    Messages(vm)

    Button(
        onClick = ::submit,
        enabled = !vm.busy,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    ) {
        if (vm.busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        else {
            Text(
                stringResource(if (vm.creating) R.string.account_create else R.string.account_sign_in),
                fontSize = 17.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, Modifier.size(20.dp))
        }
    }
    PrivacyNote()
}

/** "Sign up | Sign in", with a pill that slides to the chosen one. */
@Composable
private fun ModeSwitch(creating: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val position by animateFloatAsState(if (creating) 0f else 1f, spring(dampingRatio = 0.8f), label = "mode")
    val pill = MaterialTheme.colorScheme.primary
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        Modifier.fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(4.dp)
            .drawBehind {
                val half = size.width / 2
                val x = half * if (rtl) 1 - position else position
                drawRoundRect(pill, Offset(x, 0f), Size(half, size.height), CornerRadius(size.height / 2))
            }
            .selectableGroup()
    ) {
        listOf(true to R.string.account_sign_up, false to R.string.account_sign_in).forEach { (mode, label) ->
            val selected = mode == creating
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer, label = "tab"
            )
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(CircleShape)
                    .selectable(selected, enabled = enabled, role = Role.Tab) { onChange(mode) },
                contentAlignment = Alignment.Center
            ) { Text(stringResource(label), color = color, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun AccountDetails(vm: AccountViewModel, account: Account, corner: @Composable BoxScope.() -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val firstName = account.name.trim().substringBefore(' ')
    HeroPage(
        mood = BuddyMood(sad = confirmDelete),
        title = if (firstName.isEmpty()) stringResource(R.string.account_title) else stringResource(R.string.account_hello, firstName),
        subtitle = account.email,
        corner = corner
    ) {
        PrivacyNote()
        if (!confirmDelete) Messages(vm)
        OutlinedButton(
            onClick = vm::signOut, enabled = !vm.busy, shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) { Text(stringResource(R.string.account_sign_out)) }
        TextButton(
            onClick = { vm.clearMessages(); confirmDelete = true },
            enabled = !vm.busy,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.account_delete)) }
    }
    if (confirmDelete) DeleteDialog(vm, account) { confirmDelete = false }
}

/** Closes by itself once the account is gone: the page behind it turns into the sign-in form. */
@Composable
private fun DeleteDialog(vm: AccountViewModel, account: Account, onDismiss: () -> Unit) {
    val activity = LocalActivity.current ?: return
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val canDelete = !vm.busy && (!account.hasPassword || password.isNotEmpty())
    fun delete() = vm.delete(activity, password.takeIf { account.hasPassword })
    AlertDialog(
        onDismissRequest = { if (!vm.busy) onDismiss() },
        title = { Text(stringResource(R.string.account_delete_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.account_delete_text))
                if (account.hasPassword) PasswordField(
                    value = password,
                    onValueChange = { password = it; vm.clearMessages() },
                    visible = visible,
                    onVisible = { visible = it },
                    isNew = false,
                    isError = vm.error in PASSWORD_ERRORS,
                    enabled = !vm.busy,
                    onDone = { if (canDelete) delete() }
                ) else Text(stringResource(R.string.account_delete_google))
                Messages(vm)
            }
        },
        confirmButton = {
            TextButton(
                onClick = ::delete,
                enabled = canDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text(stringResource(R.string.account_delete)) }
        },
        dismissButton = {
            TextButton(onClick = { vm.clearMessages(); onDismiss() }, enabled = !vm.busy) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

private val PASSWORD_ERRORS = setOf(AccountError.PASSWORD_MISSING, AccountError.PASSWORD_SHORT, AccountError.WRONG_LOGIN)

/** What the account stores, where the user decides. */
@Composable
private fun PrivacyNote() {
    Row {
        Icon(Icons.Filled.Lock, contentDescription = null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(R.string.account_privacy),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun fieldColor() = if (isSystemInDarkTheme()) sheetPalette().card else Color(0xFFE9EDFA)

/** A filled, rounded field without the usual outline. */
@Composable
private fun SoftField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    icon: ImageVector,
    isError: Boolean,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    supportingText: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) = TextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(stringResource(label)) },
    leadingIcon = { Icon(icon, contentDescription = null) },
    trailingIcon = trailingIcon,
    supportingText = supportingText,
    isError = isError,
    singleLine = true,
    enabled = enabled,
    visualTransformation = visualTransformation,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    shape = RoundedCornerShape(18.dp),
    colors = TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        unfocusedContainerColor = fieldColor(),
        disabledContainerColor = fieldColor(),
        focusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer
    ),
    modifier = modifier.fillMaxWidth()
)

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onVisible: (Boolean) -> Unit,
    isNew: Boolean,
    isError: Boolean,
    enabled: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) = SoftField(
    value = value,
    onValueChange = onValueChange,
    label = R.string.account_password,
    icon = Icons.Filled.Lock,
    supportingText = if (isNew) ({ Text(stringResource(R.string.account_password_hint, AccountRules.MIN_PASSWORD)) }) else null,
    isError = isError,
    enabled = enabled,
    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
    trailingIcon = {
        IconButton(onClick = { onVisible(!visible) }) {
            Icon(
                if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = stringResource(if (visible) R.string.account_hide_password else R.string.account_show_password)
            )
        }
    },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    modifier = modifier.semantics { contentType = if (isNew) ContentType.NewPassword else ContentType.Password }
)

/** Google's branding rules: white button, its logo in the original colours. */
@Composable
private fun GoogleButton(enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF1F1F1F)),
        border = BorderStroke(1.dp, Color(0xFF747775)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        Image(painterResource(R.drawable.ic_google), contentDescription = null, Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.account_google))
    }
}

/** The error or the "reset link sent" line; read aloud when it appears. */
@Composable
private fun Messages(vm: AccountViewModel) {
    val error = vm.error
    val sentTo = vm.resetSentTo
    val text = when {
        error == AccountError.PASSWORD_SHORT -> stringResource(R.string.account_error_short, AccountRules.MIN_PASSWORD)
        error != null -> stringResource(error.message)
        sentTo != null -> stringResource(R.string.account_reset_sent, sentTo)
        else -> return
    }
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@get:StringRes
private val AccountError.message: Int
    get() = when (this) {
        AccountError.NAME_MISSING -> R.string.account_error_name
        AccountError.EMAIL_INVALID -> R.string.account_error_email
        AccountError.PASSWORD_MISSING -> R.string.account_error_password
        AccountError.PASSWORD_SHORT -> R.string.account_error_short
        AccountError.WRONG_LOGIN -> R.string.account_error_wrong
        AccountError.OTHER_ACCOUNT -> R.string.account_error_other_account
        AccountError.EMAIL_IN_USE -> R.string.account_error_in_use
        AccountError.DISABLED -> R.string.account_error_disabled
        AccountError.TOO_MANY_TRIES -> R.string.account_error_too_many
        AccountError.OFFLINE -> R.string.account_error_offline
        AccountError.NO_GOOGLE_ACCOUNT -> R.string.account_error_no_google
        AccountError.OTHER -> R.string.account_error_other
    }
