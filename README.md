<p align="center">
  <img src="docs/banner.svg" alt="MngExpense — track every rupee, beautifully" width="100%"/>
</p>

<p align="center">
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/></a>
  <a href="https://developer.android.com/compose"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+"/>
  <img src="https://img.shields.io/badge/Room-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room"/>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-F7B93E?style=for-the-badge" alt="MIT License"/></a>
</p>

<p align="center">
  <b>A clean, offline-first expense tracker for Android.</b><br/>
  Log spending in seconds, see where your money goes, and export polished reports to <b>PDF</b> or <b>Excel</b>.
</p>

<p align="center">
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-features">Features</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-getting-started">Getting Started</a> •
  <a href="#-roadmap">Roadmap</a>
</p>

---

## 📸 Screenshots

<p align="center">
  <img src="docs/screenshots/dashboard.png" width="23%" alt="Dashboard"/>
  &nbsp;
  <img src="docs/screenshots/dashboard_charts.png" width="23%" alt="Charts and recent expenses"/>
  &nbsp;
  <img src="docs/screenshots/add_expense.png" width="23%" alt="Add expense"/>
  &nbsp;
  <img src="docs/screenshots/dark_dashboard.png" width="23%" alt="Dark mode"/>
</p>

<details>
<summary><b>📅 Day · Week · Month · Year views</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/week.png" width="23%" alt="Week view"/>
  &nbsp;
  <img src="docs/screenshots/week_bars.png" width="23%" alt="Daily spending chart"/>
  &nbsp;
  <img src="docs/screenshots/year.png" width="23%" alt="Year view"/>
  &nbsp;
  <img src="docs/screenshots/year_bars.png" width="23%" alt="Monthly spending chart"/>
</p>
</details>

<details>
<summary><b>✏️ Add, edit & delete</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/add_expense.png" width="23%" alt="Add expense form"/>
  &nbsp;
  <img src="docs/screenshots/date_picker.png" width="23%" alt="Date picker"/>
  &nbsp;
  <img src="docs/screenshots/edit_expense.png" width="23%" alt="Edit expense"/>
  &nbsp;
  <img src="docs/screenshots/delete_expense.png" width="23%" alt="Delete confirmation"/>
</p>
</details>

<h3 align="center">🧩 Home-screen widget</h3>
<p align="center">
  <img src="docs/screenshots/widget_pie_light.png" width="40%" alt="Widget: pie tab (light)"/>
  &nbsp;&nbsp;
  <img src="docs/screenshots/widget_bar_light.png" width="40%" alt="Widget: bar tab (light)"/>
  <br/><br/>
  <img src="docs/screenshots/widget_pie_dark.png" width="40%" alt="Widget: pie tab (dark)"/>
  &nbsp;&nbsp;
  <img src="docs/screenshots/widget_bar_dark.png" width="40%" alt="Widget: bar tab (dark)"/>
</p>

<details>
<summary><b>🏠 Widget on the home screen & one-tap add</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/widget_home.png" width="23%" alt="Widget on the home screen"/>
  &nbsp;
  <img src="docs/screenshots/widget_add_dialog.png" width="23%" alt="Add widget dialog"/>
  &nbsp;
  <img src="docs/screenshots/settings.png" width="23%" alt="Settings: Add tile and Add widget"/>
</p>
</details>

<details open>
<summary><b>⚡ Quick add from anywhere: Quick Settings tile & app shortcut</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/quick_tile.png" width="23%" alt="Add expense tile in Quick Settings"/>
  &nbsp;
  <img src="docs/screenshots/add_tile_dialog.png" width="23%" alt="One-tap Add tile dialog"/>
  &nbsp;
  <img src="docs/screenshots/app_shortcut.png" width="23%" alt="Long-press the app icon for Add expense"/>
  &nbsp;
  <img src="docs/screenshots/pinned_shortcut.png" width="23%" alt="Add expense pinned to the home screen"/>
</p>
</details>

<details>
<summary><b>📄 Reports: PDF & Excel export</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/dashboard_report.png" width="23%" alt="Generate report"/>
  &nbsp;
  <img src="docs/screenshots/export_saved.png" width="23%" alt="Report saved"/>
  &nbsp;
  <img src="docs/screenshots/pdf_report.png" width="36%" alt="Generated PDF report"/>
</p>
</details>

<details>
<summary><b>🌙 Dark mode & ⚙️ Settings</b></summary>
<br/>
<p align="center">
  <img src="docs/screenshots/dark_dashboard.png" width="23%" alt="Dark dashboard"/>
  &nbsp;
  <img src="docs/screenshots/dark_year.png" width="23%" alt="Dark year view"/>
  &nbsp;
  <img src="docs/screenshots/dark_add_expense.png" width="23%" alt="Dark add expense"/>
  &nbsp;
  <img src="docs/screenshots/settings.png" width="23%" alt="Shake settings"/>
</p>
</details>

---

## ✨ Features

<table>
<tr>
<td width="50%" valign="top">

### 💰 Track
- Add, edit and delete expenses in a few taps
- 🏷️ **Your own categories**: start with 7 built-in ones, then add, rename, recolour, pick an icon, reorder or delete
- Date picker that blocks future dates
- Optional notes on every expense
- Input checks for title and amount
- 🔁 **Recurring expenses**: rent, EMIs, subscriptions are added automatically
- 🎯 **Monthly budgets** (overall and per category) with alerts at 80% and when exceeded
- 🔍 **Search & filter** every transaction by text, date range, category, amount and type
- 💱 **Multiple currencies**: pick your home currency, and log expenses paid in any other currency
- 🤝 **Lend & borrow**: who owes you and whom you owe, part-payments, and a reminder on the due date

</td>
<td width="50%" valign="top">

### 📊 Understand
- **Day / Week / Month / Year** filters
- Step back and forward through any period
- Animated **donut chart** by category
- Animated **bar chart**: by category, day, week or month
- Total spent, transaction count, daily average
- **% change vs the previous period** ▲▼

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 📄 Export
- **PDF**: A4, multi-page, summary + full table, page numbers
- **Excel (.xlsx)**: *Expenses* sheet with a live `SUM` total + *Summary* sheet by category
- Save anywhere through the system file picker. **No storage permission needed.**
- **Backup & restore** to a folder that survives an uninstall, on a schedule
- Open the file right away from the "Report saved" snackbar

</td>
<td width="50%" valign="top">

### 🎨 Delight
- **Welcome screens** for new users: language, privacy, a chart to play with, and an optional set-up (currency, budget, reminder)
- **Bottom navigation** (Home · Transactions · Budgets · Recurring · Settings) that becomes a **side rail** on tablets, foldables and in landscape
- **Side menu (☰)** on every main screen with all features in one place: Home, Transactions, Budgets, Recurring, Lend & borrow, Categories, Backup & restore, Quick add, Shake to open and Settings, plus a quick *Add expense* button. **Settings** keeps only preferences: language, currency, reminder time and updates
- **Material You** dynamic colour on Android 12+
- Full **dark mode**
- Indian number formatting (`₹2,36,750`)
- **Works offline**: your expenses never leave the device
- **Quick Settings tile**: tap *Add expense* in the notification shade, with today's total shown on the tile
- **App shortcut**: long-press the app icon → *Add expense*, or pin it as its own home-screen icon
- **Home-screen widget**: today's spending as a **pie or bar chart** (switch with tabs), plus an *Add expense* button
- Optional **shake to open** the app, even from the lock screen

</td>
</tr>
</table>

---

## 🏗 Architecture

MngExpense follows **MVVM** with a single source of truth in Room. The UI observes `StateFlow`s, so every chart and total updates the moment an expense changes.

```mermaid
flowchart LR
    subgraph UI["🎨 UI · Jetpack Compose"]
        D[DashboardScreen]
        E[ExpenseEditScreen]
        S[ShakeSettingsScreen]
    end
    T[⚡ QuickAddTileService] -- opens --> E
    SC[📲 App shortcut] -- opens --> E
    W[🧩 TodayWidget · Glance] -- opens --> E
    R -. "on change: updateAll()" .-> W
    subgraph VM["🧠 ViewModels"]
        DVM[DashboardViewModel]
        EVM[ExpenseEditViewModel]
    end
    subgraph DATA["💾 Data"]
        R[ExpenseRepository]
        DAO[(Room · ExpenseDao)]
        X[ReportExporter<br/>PDF · XLSX]
    end
    P[Period<br/>date-range logic]

    D -- events --> DVM
    DVM -- StateFlow --> D
    E <--> EVM
    DVM --> R
    EVM --> R
    DVM --> X
    X --> R
    R --> DAO
    DVM -. uses .-> P
```

**Key design choices**
- 📆 **Dates are stored as epoch days**, not timestamps, so totals never shift with time zones.
- 🧮 **`Period`** is plain Kotlin (no Android types). It works out the date range, labels and chart buckets for each filter, and it's fully unit-tested.
- 📦 **No heavy libraries for reports.** PDFs use Android's built-in `PdfDocument`, and `.xlsx` files come from a small hand-written Office Open XML writer, which keeps the APK small.
- 🧭 **Navigation 3** with per-screen `ViewModelStore`s, so each screen gets fresh state.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.4 |
| **UI** | Jetpack Compose · Material 3 · Material Icons |
| **Architecture** | MVVM · Repository · `StateFlow` · unidirectional data flow |
| **Navigation** | AndroidX Navigation 3 |
| **Widget** | Jetpack Glance 1.2 (Material 3 dynamic colours) |
| **Database** | Room 2.8 (KSP) with migrations |
| **Background work** | WorkManager (daily recurring-expense job) |
| **Async** | Kotlin Coroutines & Flow |
| **Dates** | `java.time` + core library desugaring (works on API 24+) |
| **Reports** | `android.graphics.pdf.PdfDocument` · custom XLSX writer |
| **Build** | Gradle Kotlin DSL · Version Catalog · AGP 9 · R8 |
| **Testing** | JUnit 4 |

---

## 📂 Project Structure

```text
app/src/main/java/com/guruprasad/mngexpense/
├── MainActivity.kt              # Entry point + Navigation 3 graph
├── MngExpenseApp.kt             # Application: simple dependency container
├── Routes.kt                    # Type-safe navigation keys
│
├── domain/                      # Pure Kotlin, no Android types
│   ├── Expense.kt
│   ├── Category.kt              # Category keys, built-in defaults, live store, name rules
│   ├── Period.kt                # Date ranges, labels, chart buckets
│   ├── RecurringExpense.kt      # Repeat schedules, catch-up, rescheduling
│   ├── Budget.kt                # Budget status, pace, alert and over-budget rules
│   ├── TransactionFilter.kt     # Search, filters, sorting and day grouping
│   └── Currencies.kt            # Currency list and conversion
│
├── data/
│   ├── local/                   # Room: entities, DAOs, database + migrations
│   ├── repository/              # Expense, Recurring and Budget repositories
│   ├── budget/                  # Budget alert notifications
│   ├── recurring/               # Daily WorkManager job + "added" notification
│   ├── backup/                  # Backup JSON format, storage folder, scheduled job, restore
│   ├── export/                  # PdfWriter, XlsxWriter, ReportExporter
│   ├── widget/                  # Home-screen widget (Glance) + chart bitmaps
│   ├── tile/                    # Quick Settings "Add expense" tile
│   ├── service/                 # Shake detection (foreground service)
│   └── receivers/               # Restart shake service after reboot
│
├── ui/
│   ├── screens/
│   │   ├── dashboard/           # Dashboard UI + ViewModel
│   │   ├── expense/             # Add / Edit UI + ViewModel
│   │   ├── recurring/           # Recurring list + Add / Edit
│   │   ├── budget/              # Budgets screen + amount dialog
│   │   ├── transactions/        # All transactions: search, filter sheets, results
│   │   ├── backup/              # Backup & restore screen + first-launch restore prompt
│   │   ├── category/            # Manage categories: add, edit, reorder, delete
│   │   ├── onboarding/          # Welcome screens (first launch)
│   │   └── setting/             # Settings, Quick add and Shake-to-open screens
│   ├── navigation/              # Bottom bar / side rail tabs
│   ├── common/                  # Expense row, category colours, budget progress, date picker
│   └── theme/                   # Material 3 theme
│
└── util/                        # Money formatting (home currency), preferences
```

---

## 🚀 Getting Started

### Requirements
- **Android Studio**, latest stable
- **JDK 17+**
- A device or emulator running **Android 7.0 (API 24)** or newer

### Build & run
```bash
git clone https://github.com/GuruDev1736/MngExpense.git
cd MngExpense
./gradlew installDebug
```

### Run the tests
```bash
./gradlew testDebugUnitTest
```

Tests cover the period logic (week boundaries, month/year rollover, labels, chart buckets), currency formatting, and the XLSX writer (valid package, XML escaping, Excel date serials, `SUM` formula).

---

## 🧩 Home-screen widget

**Add it:** open the app → ⚙️ **Settings** → **Add widget**, or long-press your home screen → **Widgets** → **MngExpense** → *Today's spending*.

| | |
|---|---|
| **Pie / Bar tabs** | Switch how today's spending is shown. Each widget remembers its own choice. |
| **+ Add expense** | Opens the add form directly |
| **Header or chart** | Opens the full dashboard |
| **Live** | Updates as soon as you add, edit or delete an expense |
| **Resizable** | Charts are re-drawn for the exact size, so they stay sharp |
| **Themed** | Material You colours, light & dark mode |

> Widgets can't run Compose `Canvas`, so the bars and donut are drawn into bitmaps with `android.graphics`. All text (values, labels, legend) is real widget text, so it follows light/dark mode.

---

## ⚡ Quick add: tile & app shortcut

### App shortcut
Long-press the **MngExpense** icon → tap **Add expense**. Tap the **⊕** next to it to pin *Add expense* as its own home-screen icon.

### Quick Settings tile

1. Open the app → ⚙️ **Settings** → **Add tile** (Android 13+), and confirm the system dialog.<br/>
   On older Android versions: swipe down twice, tap ✎ **Edit**, and drag **Add expense** into your tiles.
2. From anywhere, swipe down and tap **Add expense**. The app opens straight on the add form.
3. On the lock screen, the system asks for your PIN or fingerprint first, so your expenses stay private.

The tile's subtitle shows **today's total** (Android 10+) and refreshes every time you open the panel.

---

## 🔁 Recurring expenses

Set up a cost that repeats **once**, and MngExpense adds it for you on the right day.

- **Create one:** tap the 🔁 icon on the dashboard → **Add recurring**, or turn on **Repeat** while adding a normal expense.
- **Schedules:** daily, weekly, monthly or yearly, every *N* days / weeks / months / years, with an optional end date (great for loan EMIs). A rule on the 31st falls on the last day of shorter months.
- **Never misses a payment:** a daily background job adds what is due just after midnight and shows a quiet notification. If the phone was off, everything missed is added the next time the app runs. Each date is added exactly once.
- **Overview:** the list shows each rule's next date and your **fixed costs per month**. The dashboard shows what is **coming up this week**, and auto-added expenses carry a 🔁 mark.
- **Change anytime:** pause and resume (paused months are skipped), edit the amount or the next payment date, or delete a rule. Expenses that were already added always stay in your history.

---

## 💱 Multiple currencies

- **Home currency:** choose it in ⚙️ **Settings → Home currency** (₹ by default). Totals, charts, budgets, reports, notifications and the widget all use it. Switching only relabels amounts, it doesn't convert them, so set it to the currency you live in.
- **Spent abroad?** On the add form, tap the currency code inside the amount field (e.g. **INR ▾**) and pick another one, such as USD. Enter the exchange rate (1 USD = 83.2 INR) and the app shows the converted amount right away.
- **Rates are remembered:** the next USD expense suggests 83.2 again. Rates are never fetched from the internet. Use the rate from your bank, card statement or exchange receipt.
- **What you see:** lists show the home amount with what you actually paid underneath (₹8,320 / $100). Excel reports add *Paid in* and *Amount paid* columns, and PDFs show it next to the title.
- Recurring expenses and budgets are in the home currency.

---

## 🔍 Search & filter

Tap 🔍 on the dashboard (or **See all transactions** under *Recent*) to see every expense, grouped by day with daily totals.

- **Search** titles and notes. Every word must match, in any order and any case ("auto office" finds "Auto to office"), and matches are highlighted.
- **Filter** with chips:
  - **Date:** all time, this month, last month, last 3 months, this year, or a custom range.
  - **Category:** pick one or several.
  - **Amount:** a minimum and/or maximum.
  - **Type:** recurring or one-time.
- **Sort** by newest, oldest, highest or lowest amount.
- The result count and total update as you type. Tap any result to edit it.
- **From the dashboard:** tap a category under *Spending by category* to see exactly those expenses for the period on screen.

---

## 🎯 Monthly budgets

- **Set a limit** for all spending, for single categories, or both: tap the 🐷 icon on the dashboard. A budget repeats every month until you change it.
- **See where you stand:** the dashboard's Month view shows how much is spent and left, the days to go and the categories close to their limit. Older months show whether you stayed under budget.
- **Pace estimate:** "On track: about ₹28,800 by month end". Only day-to-day spending is extrapolated; fixed costs such as rent are counted once, plus the recurring payments still due this month.
- **Warns before you save:** the add form says when an expense would take a budget over its limit.
- **Alerts:** a notification when a budget reaches **80%**, and one when it's **exceeded**, each at most once per budget per month (deleting and re-adding an expense doesn't repeat them). Expenses added by recurring rules count too. Turn alerts off on the Budgets screen.

---

## 🏷️ Categories

Side menu (☰) → **Categories**, or the **＋ New** chip right in the add-expense form.

- **Add** a category with a name, one of 20 colours and one of 40 icons. It works everywhere straight away: expenses, recurring expenses, budgets, charts, filters, the widget and reports.
- **Edit** any category, built-in ones too. A rename shows everywhere at once; expenses keep their category.
- **Reorder** with *Move up / Move down*. The order is the order in every list and chart.
- **Delete** asks where its expenses and recurring expenses should go (*Other* by default), and removes its budget. Nothing is lost. *Other* is always kept, as the fallback.
- **Restore built-in categories** (⋮ menu) brings back deleted built-in ones and their original names and colours; your own categories stay.
- Categories are included in backups.

---

## 💾 Backup & restore

Side menu (☰) → **Backup & restore**.

- **Back up now**, or turn on a **scheduled backup**: daily, weekly or monthly. The backup is **one JSON file, `MngExpense-backup.json`, replaced by every backup**, so it always holds your latest data: expenses, recurring expenses, budgets, categories, home currency and exchange rates. The new backup is written completely before it replaces the old one, so an interrupted backup never damages it.
- It is saved in **`Documents/MngExpense/Backups`**, outside the app, so **it survives an uninstall**.
- **Reinstall the app** and tap **I have a backup** on the first welcome screen. **Choose folder** opens the system folder picker at the backup folder; tap *Use this folder* and the app asks *"Restore your backup?"*. **Yes** restores the newest backup, including the backup schedule. **No** starts fresh and **keeps the file**: you can restore it any time later from the same screen (**Find older backups…**).
- **Import a backup file…** restores a backup copied from another phone or saved anywhere else.
- Restoring replaces the app's data, all or nothing. After a restore, the next backup updates the file you restored from.
- A backup from before a reinstall is never overwritten unless you restore it: if you choose *No, start fresh*, the new install backs up to `MngExpense-backup-2.json` and your old backup stays as it was.
- A notification tells you if a scheduled backup couldn't be saved.

> [!NOTE]
> **No storage permission on Android 11+.** Backups are written through MediaStore. After a reinstall Android no longer lets the app see the files it wrote before, so the user picks the backup folder once with the system folder picker, and the app reads its backups through that grant. Android 7–10 use the regular storage permission.

---

## ⬆️ In-app updates

When a new version is on Google Play, MngExpense offers it inside the app (Google Play's in-app updates):

- **Normal update (flexible):** Play asks *Update / No thanks*. The update downloads in the background while you keep using the app, then a bar says **Update downloaded · Restart**. After *No thanks* the app waits 3 days before asking again.
- **Urgent update (immediate):** an update ignored for **7 days**, or published with **priority 4–5** (set through the Play Developer API), opens Play's full-screen update, which must finish before the app is used. If you leave half-way, it continues when you come back.
- **Settings → Check for updates** shows the version and checks by hand at any time.

It only works when the app was installed from Google Play: debug builds and APKs installed with `adb` just say so. To try it, upload a build to **Internal app sharing**, install it from that link, then upload one with a higher `versionCode` and open the app.

## 🔐 Permissions

Every permission is optional. Apart from notifications and storage, they are all for the **shake-to-open** feature only. Expense tracking, recurring expenses and exports need **none** (recurring expenses still work with notifications off; you just aren't told).

| Permission | Why |
|---|---|
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Keeps shake detection running in the background |
| `POST_NOTIFICATIONS` | Shake-to-open status, recurring expenses that were added, and budget alerts |
| `SYSTEM_ALERT_WINDOW` | Lets the app open itself after a shake |
| `USE_FULL_SCREEN_INTENT` | Fallback to open over the lock screen |
| `RECEIVE_BOOT_COMPLETED` | Restarts shake detection after a reboot (only if you turned it on) |
| `READ_`/`WRITE_EXTERNAL_STORAGE` (Android 7–10 only) | Backups in `Documents/MngExpense`. Android 11+ needs no storage permission. |

> [!NOTE]
> Shake-to-open is **off by default**. Reports and backups need no storage permission on Android 11+; backups on Android 7–10 do.

---

## 👋 Welcome screens

New installs see four short screens, once; people updating never do (`OnboardingPolicy`):

1. **Welcome**, with the language choice and **I have a backup**
2. **Your data is yours**: no account needed, no ads, expenses stay on the phone, and what the app does send (crash reports and which features are used)
3. **Try it**: tap a few items and watch the chart grow (a demo, nothing is saved)
4. **Make it yours**: home currency, monthly budget and daily reminder, all optional

They can be skipped, and continue on the same screen if the app is closed midway. Opening the app from the tile, the widget or a shortcut goes straight to *Add expense*; the welcome screens wait for the next normal launch. The animations are drawn in Compose and follow the phone's *Remove animations* setting.

## 👤 Account (optional)

Sign up or sign in with **email and password** or **Google** (Firebase Authentication). Asked once, after the welcome screens or an update, with **Skip**; later in **Menu → Account**, which also has *Sign out* and *Delete account*. Forgotten passwords are reset by email.

- Stored: name, email, sign-in method, and when the account was created and last used. In Firebase Authentication and, as `users/<uid>`, in Realtime Database (`UserRecords`); *Delete account* removes both.
- **Database rules:** publish [`database.rules.json`](database.rules.json) in the Firebase console (Realtime Database → Rules). Each user can then reach only their own record, and nobody else can read any.
- **Expenses stay on the phone** and aren't linked to or backed up to the account.
- Opening the app from the tile, a shortcut or a notification goes straight there; the question waits for the next normal launch.
- **Google sign-in setup:** in the Firebase console, enable *Google* under Authentication → Sign-in method, add the SHA-1 of every signing key (debug, upload, and Play's app signing key), then download `google-services.json` again. Until the file contains a web client ID, the Google button is hidden.

Code: `data/account/` (rules unit-tested) and `ui/screens/account/`.

---

## 📈 Usage analytics

Firebase Analytics shows which screens and features are used. Every screen is a `screen_view` with its own name (`ScreenNames.kt`), and every action is an event in the `AppEvent` enum, such as `expense_added`, `budget_set` or `opened_from`.

- **Nothing the user writes is sent:** a detail can only be a yes/no or an enum value (`Detail`), so amounts, titles, notes and names can't get in. Usage isn't linked to the account, and the advertising ID permissions are removed.
- **To add an event:** add it to `AppEvent` and call `Analytics.log(…)` where the action has *succeeded*. Renaming one starts its count again.
- **To watch events live**, in Firebase → Analytics → DebugView: `adb shell setprop debug.firebase.analytics.app com.guruprasad.mngexpense.debug` (`.none.` turns it off).
- **Debug builds** count under the separate `.debug` app: choose the right app at the top of the dashboard.

## 🤝 Lend & borrow

Keep track of money you **lent to** or **borrowed from** people: *"Rahul owes me ₹500"*. Open it from the **side menu (☰)** or the **Home** card (shown while something is open).

- **You'll get / You owe** totals at the top; entries are split into **Open** and **Settled**, overdue ones first.
- **Part-payments:** *Add payment* records ₹200 of ₹500; *Mark settled* records whatever is left. Each payment can be deleted.
- **Due date (optional):** a notification on that day, with the daily 12 PM alarm (*"Rahul owes you ₹300 · Due today"*). Tapping it opens the entry. If the phone was off, it comes the next day.
- **Send a reminder:** shares a friendly message (WhatsApp, SMS, …) for money you lent.
- **Not spending:** entries never count in totals, charts, budgets or reports. They are included in **backups**; restoring a backup made before this feature keeps the entries on the phone.
- Code: `domain/Debt.kt` (unit-tested), `data/repository/DebtRepository.kt`, `ui/screens/debt/`. Database v6 adds the `debts` and `debt_payments` tables.

## 🧭 Tour and App guide

- **Quick tour of Home:** a card on Home offers it once, after the welcome screens and to people updating. Five tips: Add expense, the period, the chart, search and the menu. It never starts on its own.
- **Menu → App guide:** 9 short how-tos (tile and widget, shake, Pay after adding, budgets, recurring, Lend & borrow, search, backups). Each opens the real screen and dims everything except the control it explains, with **Next**, **Skip** and **Back** to leave.
- A tip whose control isn't on screen (e.g. the chart before any expense) is shown in the middle instead. During a tip a screen reader reads only the tip.
- Screens mark their controls with `Modifier.tourSpot(Spot.…)`. Code: `ui/tour/` (`Tour.kt` has the guides and steps, unit-tested).

## 💸 Pay after adding

Add an expense and go straight to your payment app, without closing MngExpense first. **Off by default**; turn it on and choose the app in **Settings → Pay after adding**.

- **Any UPI app** on the phone can be chosen (Google Pay, PhonePe, Paytm, a bank's app, …). They are found with the `upi:` link (`<queries>` in the manifest), so there is no fixed list.
- The form then shows **Pay with …** and the button says **Add and pay**. Turn the switch off for a single expense, e.g. one paid in cash.
- **Only for something bought now:** not when editing, for an earlier date, or in a foreign currency (`PayPolicy`).
- The payment app opens on **its own first screen**, where you tap *Scan*: UPI has no standard link to an app's scanner. MngExpense saves the expense first and can't tell whether the payment went through.
- Code: `data/pay/PaymentApps.kt`, `ui/screens/setting/PaymentCard.kt`.

## ⏰ Daily reminder

One notification a day, *"Did you add today's expenses?"*, at **12 PM**. Turn it on or off, or change the time, in **Settings → Daily reminder**. On Android 13+ the app asks for the notification permission when a new user turns the reminder on in the welcome screens (or sets a Lend & borrow due date), not at launch.

- **Only if needed:** if you've already added an expense for today, no notification. Adding one also removes a reminder that's showing.
- **Tap it** to go straight to *Add expense*.
- **Battery-friendly:** an inexact alarm (no special permission). Android may deliver it a minute or two late. It's set again after a reboot, an app update, or a clock/time-zone change.
- Code: `data/reminder/DailyReminder.kt`.

## 📊 Monthly summary

On the **1st of each month** (with the daily 12 PM alarm), one notification about the month that just ended:

> **November: you spent ₹18,400**
> 12% less than October · most on Food (₹6,200)

- Tapping it opens the dashboard **on that month**.
- Shown once per month; if the phone was off on the 1st, it comes the next day instead. Nothing is shown for a month with no expenses, and the first one comes the month after installing.
- Code: `data/summary/MonthlySummary.kt` (unit-tested). It has its own notification category (*Monthly summary*), so it can be turned off separately from the daily reminder.

## ⭐ Rating prompt

MngExpense asks for a Google Play rating with Google's **in-app review** card (the user rates without leaving the app), only at a good moment:

- **Just after an expense is saved**, never after an error, and never more than 3 times, at least 120 days apart.
- **Only active users:** expenses added on **7 different days** (recurring ones don't count) and the app installed for **7+ days**.
- **Only Play Store installs.** Google Play also decides on its own whether the card really appears, so it may not show every time.

Rules: `data/review/ReviewPolicy.kt` (unit-tested). To test the card, install through a Play **internal testing** track; it doesn't appear for builds installed from Android Studio.

## 🌐 Languages

MngExpense is available in **English, मराठी (Marathi) and हिंदी (Hindi)**.

- **Settings → Language**: *Phone's language*, English, मराठी or हिंदी. The app switches at once, notifications and the widget included.
- On **Android 13+** the language is also in the phone's **Settings → Apps → MngExpense → Language** (Android's per-app language); both always show the same choice.
- **Numbers are always written 1 2 3**, even in Marathi, where Android would otherwise use Devanagari digits (१ २ ३): amounts are easier to read and type.
- **Built-in categories** (Food, Transport…) show in the chosen language; categories you created or renamed keep your name.

### For developers

- All text lives in `res/values/strings.xml` (English), `values-mr/` and `values-hi/`. Screens use `stringResource()`; code outside the screens (notifications, widget, exports, category names) uses `AppText`, which unit tests point at the real English `strings.xml`.
- A string that isn't translated into both languages **fails the release build** (`MissingTranslation` is fatal in `lint {}`).
- **Pseudo-languages** are on in debug builds: set the debug app to *English (XA)* (`adb shell cmd locale set-app-locales com.guruprasad.mngexpense.debug --locales en-XA`). Every translated text shows accented and ~30% longer in [brackets], so text still hard-coded in English and layouts too tight for longer languages stand out.

## 🗺 Roadmap

- [x] Add / edit / delete expenses
- [x] Day, week, month and year dashboards with charts
- [x] PDF & Excel export
- [x] Dark mode & dynamic colour
- [x] 🎯 Monthly budgets with alerts
- [x] 🔍 Search & filter transactions
- [x] ⚡ Quick Settings tile for one-tap entry
- [x] 📲 App shortcut (long-press the icon)
- [x] 🧩 Home-screen widget with Pie / Bar tabs
- [x] 🔁 Recurring expenses
- [x] 💾 Backup & restore
- [x] 🏷️ Custom categories
- [x] 💱 Multiple currencies
- [x] 🌐 English, मराठी and हिंदी
- [x] 🤝 Lend & borrow
- [x] 👋 Welcome screens
- [x] 💸 Pay after adding
- [x] 🧭 Tour and App guide
- [x] 👤 Optional account
- [x] 📈 Usage analytics

---

## 🤝 Contributing

Contributions are welcome!

1. Fork the repository
2. Create a branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m "Add amazing feature"`
4. Push the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

Found a bug or have an idea? [Open an issue](https://github.com/GuruDev1736/MngExpense/issues).

---

## 📄 License

Distributed under the **MIT License**. See [`LICENSE`](LICENSE) for details.

<p align="center">
  <br/>
  Made with ❤️ and Jetpack Compose<br/>
  <sub>If you find this project useful, please consider giving it a ⭐</sub>
</p>
