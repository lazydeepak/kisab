package com.susankhya.kisab.ui

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.LocaleManager
import android.app.TimePickerDialog
import android.content.Intent
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognizerIntent
import android.provider.Settings
import android.net.Uri
import android.os.Bundle
import android.os.LocaleList
import android.text.Editable
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextWatcher
import android.text.format.DateFormat
import android.text.style.RelativeSizeSpan
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.annotation.RequiresApi
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.susankhya.kisab.BuildConfig
import com.susankhya.kisab.R
import com.susankhya.kisab.domain.FarmActivityCatalog
import com.susankhya.kisab.domain.FarmActivityType
import com.susankhya.kisab.domain.FarmEntry
import com.susankhya.kisab.domain.FarmEntryKind
import com.susankhya.kisab.domain.FarmSliceService
import com.susankhya.kisab.domain.FarmState
import com.susankhya.kisab.domain.FarmTotals
import com.susankhya.kisab.domain.FarmTransaction
import com.susankhya.kisab.domain.FarmTransactionDraft
import com.susankhya.kisab.domain.FinancialPeriodPreset
import com.susankhya.kisab.domain.FarmPlanningCalculator
import com.susankhya.kisab.domain.ArithmeticOperation
import com.susankhya.kisab.domain.KisanCalculators
import com.susankhya.kisab.domain.FarmManagement
import com.susankhya.kisab.domain.AccountLink
import com.susankhya.kisab.domain.AccountLinkService
import com.susankhya.kisab.domain.LocalUserService
import com.susankhya.kisab.domain.LandUnit
import com.susankhya.kisab.domain.Party
import com.susankhya.kisab.domain.PartyDraft
import com.susankhya.kisab.domain.PartyLedgerEntryType
import com.susankhya.kisab.domain.PartyRole
import com.susankhya.kisab.domain.FarmProduct
import com.susankhya.kisab.domain.ProductSaleDetail
import com.susankhya.kisab.domain.ProductSaleHistory
import com.susankhya.kisab.domain.ProductUnit
import com.susankhya.kisab.domain.FarmSupply
import com.susankhya.kisab.domain.SupplyUsageDraft
import com.susankhya.kisab.domain.ProductionRecordDraft
import com.susankhya.kisab.domain.ProductionSession
import com.susankhya.kisab.domain.productionForDay
import com.susankhya.kisab.domain.supplyQuantityUsedSince
import com.susankhya.kisab.domain.supplyUsageCountSince
import com.susankhya.kisab.domain.ProductionAllocationDraft
import com.susankhya.kisab.domain.ProductionAllocationType
import com.susankhya.kisab.domain.PartyLedger
import com.susankhya.kisab.domain.PartyLedgerSummary
import com.susankhya.kisab.domain.partyLedger
import com.susankhya.kisab.domain.partyLedgerSummary
import com.susankhya.kisab.domain.farmerOverview
import com.susankhya.kisab.domain.PaymentStatus
import com.susankhya.kisab.domain.Trade
import com.susankhya.kisab.domain.TradeDraft
import com.susankhya.kisab.domain.TradeType
import com.susankhya.kisab.domain.TraditionalGrainUnit
import com.susankhya.kisab.domain.TransactionCategory
import com.susankhya.kisab.domain.TransactionType
import com.susankhya.kisab.domain.Settlement
import com.susankhya.kisab.domain.SettlementDraft
import com.susankhya.kisab.domain.TradePaymentSummary
import com.susankhya.kisab.domain.compatibleWith
import com.susankhya.kisab.domain.paymentSummaryFor
import com.susankhya.kisab.domain.transactionsNewestFirst
import com.susankhya.kisab.persistence.AndroidStorageAccessFrameworkBackupFileAdapter
import com.susankhya.kisab.persistence.FarmBackupCodec
import com.susankhya.kisab.persistence.FarmBackupException
import com.susankhya.kisab.persistence.FarmBackupFileAdapter
import com.susankhya.kisab.persistence.SharedPreferencesAppLanguagePreferences
import com.susankhya.kisab.persistence.SharedPreferencesDateCalendarPreferences
import com.susankhya.kisab.persistence.SharedPreferencesAppAppearancePreferences
import com.susankhya.kisab.persistence.SharedPreferencesAppTextSizePreferences
import com.susankhya.kisab.persistence.SharedPreferencesBackupFreshnessStore
import com.susankhya.kisab.persistence.SharedPreferencesFarmStore
import com.susankhya.kisab.KisabSessionApp
import com.susankhya.kisab.account.AccountApi
import com.susankhya.kisab.account.EmailOtpFlow
import com.susankhya.kisab.account.EmailOtpFlowError
import com.susankhya.kisab.account.EmailOtpFlowResult
import com.susankhya.kisab.account.EmailOtpFlowState
import com.susankhya.kisab.account.EstablishAccountResponse
import com.susankhya.kisab.account.FakeAccountApi
import com.susankhya.kisab.account.OnlineAccountFailureReason
import com.susankhya.kisab.account.OnlineAccountResult
import com.susankhya.kisab.account.OnlineAccountService
import com.susankhya.kisab.account.UnavailableAccountApi
import com.susankhya.kisab.notifications.NotificationCategory
import com.susankhya.kisab.notifications.NotificationChannels
import com.susankhya.kisab.notifications.NotificationCoordinator
import com.susankhya.kisab.notifications.DueReminderScheduler
import com.susankhya.kisab.notifications.NotificationDeepLink
import com.susankhya.kisab.notifications.NotificationPermission
import com.susankhya.kisab.notifications.NotificationPermissionPresentation
import com.susankhya.kisab.notifications.NotificationPermissionUiState
import com.susankhya.kisab.notifications.NotificationPreferences
import com.susankhya.kisab.persistence.SharedPreferencesAccountLinkStore
import com.susankhya.kisab.persistence.SharedPreferencesNotificationPreferences
import com.susankhya.kisab.persistence.SharedPreferencesPrivateBuildClockStore
import com.susankhya.kisab.persistence.SharedPreferencesPrivateBuildWarningStore
import com.susankhya.kisab.release.PrivateBuildAccessStage
import com.susankhya.kisab.release.PrivateBuildExpiryGate
import com.susankhya.kisab.release.PrivateBuildExpirySnapshot
import com.susankhya.kisab.session.KisabSessionStorageAdapter
import com.susankhya.kisab.persistence.SharedPreferencesLocalUserStore
import com.susankhya.kisab.update.ApkDownloader
import com.susankhya.kisab.update.ApkInstaller
import com.susankhya.kisab.update.StaticManifestUpdateSource
import com.susankhya.kisab.update.UpdateCheckResult
import com.susankhya.kisab.update.UpdateInfo
import com.susankhya.kisab.update.VersionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.IdentityHashMap
import java.util.Locale

class FarmActivity : AppCompatActivity() {
    private lateinit var store: SharedPreferencesFarmStore
    private lateinit var service: FarmSliceService
    private lateinit var localUserService: LocalUserService
    private lateinit var accountLinkService: AccountLinkService
    private lateinit var onlineAccountService: OnlineAccountService
    private lateinit var emailOtpFlow: EmailOtpFlow
    private lateinit var privateBuildExpiryGate: PrivateBuildExpiryGate
    private lateinit var privateBuildWarningStore: SharedPreferencesPrivateBuildWarningStore
    private var privateBuildExpiryStartupHandled = false
    internal lateinit var backupFileAdapter: FarmBackupFileAdapter

    private enum class Destination { TODAY, KHATA, FARM_WORK, MORE, HISAB, SETTINGS, FARMS, FARM_DETAILS, ADD_FARM }
    private enum class KhataFilter { ALL, TO_RECEIVE, TO_PAY }

    private val moneyFormatter = MoneyFormatter()
    private val moneyInputParser = MoneyInputParser(moneyFormatter)
    private val numberFormatter = NumberFormatter()
    private val decimalValueFormatter = DecimalValueFormatter()
    private val timePresentation = TimePresentation()

    private val presentationLocale: java.util.Locale
        get() = PresentationLocale.presentationLocale(resources.configuration.locales.get(0))

    private val deviceZone: ZoneId
        get() = ZoneId.systemDefault()

    private lateinit var scrollView: ScrollView
    private lateinit var shellRoot: LinearLayout
    private lateinit var shellAppBar: LinearLayout
    private lateinit var shellTitle: TextView
    private lateinit var shellFarmSwitchIcon: ImageView
    private lateinit var shellMenuButton: ImageButton
    private lateinit var privateBuildExpiryBanner: TextView
    private lateinit var bottomNavigation: LinearLayout
    private lateinit var navTodayItem: LinearLayout
    private lateinit var navKhataItem: LinearLayout
    private lateinit var navRecordItem: LinearLayout
    private lateinit var navFarmWorkItem: LinearLayout
    private lateinit var navMoreItem: LinearLayout
    private lateinit var hisabKitabScreen: ScrollView
    private lateinit var hisabScreen: ScrollView
    private lateinit var farmWorkScreen: ScrollView
    private lateinit var moreScreen: ScrollView
    private lateinit var settingsScreen: ScrollView

    private lateinit var hisabNoFarmText: TextView
    private lateinit var hisabNoPartiesText: TextView
    private lateinit var hisabCalculatorContainer: LinearLayout
    private lateinit var hisabPartySpinner: Spinner
    private lateinit var hisabPartyRoleText: TextView
    private lateinit var hisabPeriodSpinner: Spinner
    private lateinit var hisabSalesText: TextView
    private lateinit var hisabPurchasesText: TextView
    private lateinit var hisabPaymentsReceivedText: TextView
    private lateinit var hisabPaymentsMadeText: TextView
    private lateinit var hisabActivityEmptyText: TextView
    private lateinit var hisabPositionAsOfText: TextView
    private lateinit var hisabToReceiveText: TextView
    private lateinit var hisabToPayText: TextView
    private lateinit var hisabNetText: TextView
    private lateinit var hisabPositionEmptyText: TextView
    private lateinit var arithmeticFirstInput: EditText
    private lateinit var arithmeticOperationSpinner: Spinner
    private lateinit var arithmeticSecondInput: EditText
    private lateinit var calculateArithmeticButton: Button
    private lateinit var arithmeticResultText: TextView
    private lateinit var profitCostInput: EditText
    private lateinit var profitRevenueInput: EditText
    private lateinit var calculateProfitButton: Button
    private lateinit var profitResultText: TextView
    private lateinit var interestPrincipalInput: EditText
    private lateinit var interestRateInput: EditText
    private lateinit var interestMonthsInput: EditText
    private lateinit var calculateInterestButton: Button
    private lateinit var interestResultText: TextView
    private lateinit var landValueInput: EditText
    private lateinit var landFromUnitSpinner: Spinner
    private lateinit var landToUnitSpinner: Spinner
    private lateinit var convertLandButton: Button
    private lateinit var landResultText: TextView
    private lateinit var grainValueInput: EditText
    private lateinit var grainFromUnitSpinner: Spinner
    private lateinit var grainToUnitSpinner: Spinner
    private lateinit var convertGrainButton: Button
    private lateinit var grainResultText: TextView

    // Farm Planning
    private lateinit var farmPlanningCalculatorSpinner: Spinner
    private lateinit var seedCalculatorContainer: LinearLayout
    private lateinit var seedAreaInput: EditText
    private lateinit var seedLandUnitSpinner: Spinner
    private lateinit var seedRateInput: EditText
    private lateinit var seedPriceInput: EditText
    private lateinit var calculateSeedButton: Button
    private lateinit var seedResultText: TextView
    private lateinit var fertilizerCalculatorContainer: LinearLayout
    private lateinit var fertilizerAreaInput: EditText
    private lateinit var fertilizerLandUnitSpinner: Spinner
    private lateinit var fertilizerRateInput: EditText
    private lateinit var fertilizerPriceInput: EditText
    private lateinit var calculateFertilizerButton: Button
    private lateinit var fertilizerResultText: TextView
    private lateinit var feedCalculatorContainer: LinearLayout
    private lateinit var feedAnimalCountInput: EditText
    private lateinit var feedKgPerAnimalInput: EditText
    private lateinit var feedDaysInput: EditText
    private lateinit var feedPriceInput: EditText
    private lateinit var calculateFeedButton: Button
    private lateinit var feedResultText: TextView
    private lateinit var milkCalculatorContainer: LinearLayout
    private lateinit var milkAnimalCountInput: EditText
    private lateinit var milkLitresPerAnimalInput: EditText
    private lateinit var milkDaysInput: EditText
    private lateinit var milkPriceInput: EditText
    private lateinit var calculateMilkButton: Button
    private lateinit var milkResultText: TextView
    private lateinit var cropYieldCalculatorContainer: LinearLayout
    private lateinit var cropYieldAreaInput: EditText
    private lateinit var cropYieldLandUnitSpinner: Spinner
    private lateinit var cropYieldRateInput: EditText
    private lateinit var cropYieldPriceInput: EditText
    private lateinit var calculateCropYieldButton: Button
    private lateinit var cropYieldResultText: TextView
    private var farmPlanningCalculator: FarmPlanningCalculator = FarmPlanningCalculator.SEED
    private var farmPlanningSelectionSuppressed = false

    private var hisabPartyChoices: List<Party> = emptyList()
    private var hisabSelectedPartyId: String? = null
    private var hisabPeriodPreset: FinancialPeriodPreset = FinancialPeriodPreset.THIS_MONTH
    private var hisabSelectionSuppressed = false

    private lateinit var partiesEmptyText: TextView
    private lateinit var partiesContainer: LinearLayout
    private lateinit var addPartyButton: Button
    private lateinit var tradesSectionLabel: TextView
    private lateinit var partiesSectionLabel: TextView
    private lateinit var partyKhataContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var partyKhataTitle: TextView
    private lateinit var partyKhataRoleText: TextView
    private lateinit var partyKhataToReceiveText: TextView
    private lateinit var partyKhataToPayText: TextView
    private lateinit var partyKhataNetText: TextView
    private lateinit var partyKhataInterestText: TextView
    private lateinit var khataNewSaleButton: Button
    private lateinit var khataNewPurchaseButton: Button
    private lateinit var khataEditPartyButton: Button
    private lateinit var khataShareButton: Button
    private lateinit var seasonSummaryButton: Button
    private lateinit var closeKhataButton: Button
    private lateinit var khataEmptyText: TextView
    private lateinit var khataEntriesContainer: LinearLayout
    private lateinit var partyEditorTitle: TextView
    private lateinit var partyNameInput: EditText
    private lateinit var partyRoleSpinner: Spinner
    private lateinit var partyContactInput: EditText
    private lateinit var selectPartyContactButton: Button
    private lateinit var partyNotesInput: EditText
    private lateinit var partyValidationMessageText: TextView
    private lateinit var savePartyButton: Button
    private lateinit var cancelPartyButton: Button
    private lateinit var deletePartyButton: Button

    private lateinit var newSaleButton: Button
    private lateinit var newPurchaseButton: Button
    private lateinit var hisabSummaryContainer: LinearLayout
    private lateinit var toReceiveText: TextView
    private lateinit var toPayText: TextView
    private lateinit var financialOverviewContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var overviewPeriodSpinner: Spinner
    private lateinit var overviewCashIncomeText: TextView
    private lateinit var overviewCashExpenseText: TextView
    private lateinit var overviewCashNetText: TextView
    private lateinit var overviewSalesText: TextView
    private lateinit var overviewPurchasesText: TextView
    private lateinit var overviewPaymentsReceivedText: TextView
    private lateinit var overviewPaymentsMadeText: TextView
    private lateinit var overviewPositionAsOfText: TextView
    private lateinit var overviewReceivableText: TextView
    private lateinit var overviewPayableText: TextView
    private lateinit var overviewNetPositionText: TextView
    private lateinit var overviewTrendEmptyText: TextView
    private lateinit var overviewTrendContainer: LinearLayout
    private var overviewPeriodPreset: FinancialPeriodPreset = FinancialPeriodPreset.THIS_MONTH
    private lateinit var tradeEditorContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var tradeEditorTitle: TextView
    private lateinit var tradePartySpinner: Spinner
    private lateinit var tradeActivityLabel: TextView
    private lateinit var tradeActivitySpinner: Spinner
    private lateinit var tradeTotalInput: EditText
    private lateinit var tradeStatusPaidRadio: RadioButton
    private lateinit var tradeStatusPartialRadio: RadioButton
    private lateinit var tradeStatusUnpaidRadio: RadioButton
    private lateinit var tradePaidLabel: TextView
    private lateinit var tradePaidInput: EditText
    private lateinit var tradeDescriptionInput: EditText
    private lateinit var tradeDateTimeText: TextView
    private lateinit var changeTradeDateTimeButton: Button
    private lateinit var tradeDueDateButton: Button
    private lateinit var tradeInterestInput: EditText
    private lateinit var tradePhotoButton: Button
    private lateinit var tradePhotoViewButton: Button
    private lateinit var tradePhotoRemoveButton: Button
    private lateinit var tradeValidationMessageText: TextView
    private lateinit var saveTradeButton: Button
    private lateinit var cancelTradeButton: Button
    private lateinit var deleteTradeButton: Button
    private lateinit var tradePaidDueText: TextView
    private lateinit var managePaymentsButton: Button
    private lateinit var tradeStatusLabel: TextView
    private lateinit var tradeStatusRadioGroup: RadioGroup
    private lateinit var tradesEmptyText: TextView
    private lateinit var tradesContainer: LinearLayout

    private lateinit var settlementEditorContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var settlementEditorTitle: TextView
    private lateinit var settlementTradeSummaryText: TextView
    private lateinit var settlementPaidDueText: TextView
    private lateinit var settlementEditorFormTitle: TextView
    private lateinit var settlementAmountLabel: TextView
    private lateinit var settlementAmountInput: EditText
    private lateinit var settlementDateTimeLabel: TextView
    private lateinit var settlementDateTimeText: TextView
    private lateinit var changeSettlementDateTimeButton: Button
    private lateinit var settlementNoteInput: EditText
    private lateinit var settlementValidationMessageText: TextView
    private lateinit var saveSettlementButton: Button
    private lateinit var cancelSettlementFormButton: Button
    private lateinit var deleteSettlementButton: Button
    private lateinit var settlementsHistoryLabel: TextView
    private lateinit var settlementsEmptyText: TextView
    private lateinit var settlementsContainer: LinearLayout
    private lateinit var addSettlementButton: Button
    private lateinit var doneSettlementsButton: Button

    private lateinit var settingsDataNoFarmText: TextView
    private lateinit var settingsExportBackupButton: Button
    private lateinit var settingsShareBackupButton: Button
    private lateinit var settingsImportBackupButton: Button
    private lateinit var settingsAboutSection: View
    private lateinit var settingsAboutVersionText: TextView
    private lateinit var settingsAboutUpdateStatusText: TextView
    private lateinit var settingsAboutUpdateButton: Button
    private lateinit var settingsAppearanceSection: TextView
    private lateinit var settingsDataSection: TextView
    private lateinit var settingsAccountSection: TextView
    private lateinit var settingsAccountStatusLabel: TextView
    private lateinit var settingsAccountStatusDetail: TextView
    private lateinit var settingsAccountSignInRequiredText: TextView
    private lateinit var settingsAccountEmailSignInButton: Button
    private lateinit var settingsNotificationsSection: TextView
    private lateinit var settingsNotificationsStatusText: TextView
    private lateinit var settingsNotificationsExplanationText: TextView
    private lateinit var settingsNotificationsActionButton: Button
    private lateinit var notificationUpdatesOnRadio: RadioButton
    private lateinit var notificationUpdatesOffRadio: RadioButton
    private lateinit var notificationRemindersOnRadio: RadioButton
    private lateinit var notificationRemindersOffRadio: RadioButton
    private lateinit var notificationPaymentsOnRadio: RadioButton
    private lateinit var notificationPaymentsOffRadio: RadioButton
    private lateinit var notificationPreferences: NotificationPreferences
    private var notificationSelectionSuppressed = false
    private lateinit var requestNotificationPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var farmsScreen: ScrollView
    private lateinit var farmsListContainer: LinearLayout
    private lateinit var farmsEmptyText: TextView
    private lateinit var addFarmButton: Button
    private lateinit var farmDetailsScreen: ScrollView
    private lateinit var farmDetailsNameText: TextView
    private lateinit var farmDetailsRenameButton: Button
    private lateinit var farmDetailsCurrencyText: TextView
    private lateinit var farmDetailsChangeCurrencyButton: Button
    private lateinit var farmDetailsActiveStatusText: TextView
    private lateinit var farmDetailsSwitchButton: Button
    private lateinit var farmDetailsActivitiesEmptyText: TextView
    private lateinit var farmDetailsActivitiesContainer: LinearLayout
    private lateinit var farmDetailsChangeActivitiesButton: Button
    private lateinit var farmDetailsBreakdownContainer: LinearLayout
    private lateinit var farmDetailsResetButton: Button
    private lateinit var farmDetailsDeleteButton: Button
    private lateinit var addFarmScreen: ScrollView
    private lateinit var addFarmNameInput: EditText
    private lateinit var addFarmCurrencyText: TextView
    private lateinit var addFarmChangeCurrencyButton: Button
    private lateinit var addFarmActivitiesText: TextView
    private lateinit var addFarmChooseActivitiesButton: Button
    private lateinit var addFarmCreateButton: Button
    private lateinit var settingsTextSizeValueText: TextView
    private lateinit var settingsTextSizeSeekBar: SeekBar
    private lateinit var currencyDisplayOnRadio: RadioButton
    private lateinit var currencyDisplayOffRadio: RadioButton
    private lateinit var numberGroupingOnRadio: RadioButton
    private lateinit var numberGroupingOffRadio: RadioButton
    private lateinit var appearanceModeFollowSystemRadio: RadioButton
    private lateinit var appearanceModeLightRadio: RadioButton
    private lateinit var appearanceModeDarkRadio: RadioButton
    private lateinit var languageFollowDeviceRadio: RadioButton
    private lateinit var languageEnglishRadio: RadioButton
    private lateinit var languageNepaliRadio: RadioButton
    private lateinit var calendarBothRadio: RadioButton
    private lateinit var calendarBsPrimaryRadio: RadioButton
    private lateinit var calendarGregorianOnlyRadio: RadioButton
    private lateinit var dateCalendarPreferences: DateCalendarPreferences
    private var dateCalendarDisplay: DateCalendarDisplay = DateCalendarDisplay.BOTH
    private var calendarCheckSuppressed = false

    private lateinit var createFarmContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var farmDetailsContainer: androidx.appcompat.widget.LinearLayoutCompat
    private lateinit var farmNameInput: EditText
    private lateinit var createFarmCurrencyText: TextView
    private lateinit var changeCreateFarmCurrencyButton: Button
    private lateinit var createFarmButton: Button
    private lateinit var createFarmActivitiesText: TextView
    private lateinit var createFarmChooseActivitiesButton: Button
    private lateinit var transactionEditorContainer: LinearLayoutCompat
    private lateinit var transactionEditorTitle: TextView
    private lateinit var transactionTypeIncomeRadio: RadioButton
    private lateinit var transactionTypeExpenseRadio: RadioButton
    private lateinit var transactionCategorySpinner: Spinner
    private lateinit var transactionActivityLabel: TextView
    private lateinit var transactionActivitySpinner: Spinner
    private lateinit var transactionAmountInput: EditText
    private lateinit var transactionDescriptionInput: EditText
    private lateinit var transactionDateTimeText: TextView
    private lateinit var changeDateTimeButton: Button
    private lateinit var validationMessageText: TextView
    private lateinit var saveTransactionButton: Button
    private lateinit var cancelTransactionButton: Button
    private lateinit var deleteTransactionButton: Button
    private lateinit var recentTransactionsTitle: TextView
    private lateinit var recentTransactionsContainer: LinearLayout
    private lateinit var farmToolsToggleButton: Button
    private lateinit var farmToolsContainer: LinearLayoutCompat
    private lateinit var summaryText: TextView
    private lateinit var entriesText: TextView
    private lateinit var entryKindSpinner: Spinner
    private lateinit var entryLabelInput: EditText
    private lateinit var entryQuantityInput: EditText
    private lateinit var addEntryButton: Button
    private lateinit var exportBackupButton: Button
    private lateinit var shareBackupButton: Button
    private lateinit var importBackupButton: Button
    private lateinit var farmerOverviewMonthButton: Button
    private lateinit var farmWorkProductionButton: Button
    private lateinit var farmWorkAllocationButton: Button
    private lateinit var farmWorkBoughtButton: Button
    private lateinit var farmWorkUsedButton: Button
    private lateinit var farmWorkRemainingButton: Button
    private lateinit var moreHisabButton: Button
    private lateinit var moreFarmsButton: Button
    private lateinit var moreSettingsButton: Button
    private lateinit var moreBackupButton: Button
    private lateinit var moreAboutButton: Button

    private lateinit var todayHeaderBar: LinearLayout
    private lateinit var todayDateText: TextView
    private lateinit var todayHeroCard: View
    private lateinit var todayHeroTitle: TextView
    private lateinit var todayEmptyStateText: TextView
    private lateinit var todayProductionContainer: View
    private lateinit var todayProductionHeadlineText: TextView
    private lateinit var todayUnexplainedContainer: View
    private lateinit var todayUnexplainedText: TextView
    private lateinit var todayReconcileButton: Button
    private lateinit var todayMoneyMetricsContainer: View
    private lateinit var todaySalesValueText: TextView
    private lateinit var todayReceivedValueText: TextView
    private lateinit var todayExpensesValueText: TextView
    private lateinit var todayCreditSalesContainer: View
    private lateinit var todayCreditSalesValueText: TextView
    private lateinit var todayMoneyAttentionCard: View
    private lateinit var todayKhataSettledText: TextView
    private lateinit var todayReceivableContainer: View
    private lateinit var todayReceivableAmountText: TextView
    private lateinit var todayViewReceivablesButton: Button
    private lateinit var todayPayableContainer: View
    private lateinit var todayPayableAmountText: TextView
    private lateinit var todayViewPayablesButton: Button
    private lateinit var todayFarmStatusCard: View
    private lateinit var todayNoFarmStatusText: TextView
    private lateinit var todayProductionStatusText: TextView
    private lateinit var todaySuppliesStatusText: TextView
    private lateinit var todayViewFarmWorkButton: Button

    private lateinit var farmWorkRecordProductionButton: Button
    private lateinit var farmWorkNoProductsText: TextView
    private lateinit var farmWorkProductionContainer: LinearLayout
    private lateinit var farmWorkBuySupplyButton: Button
    private lateinit var farmWorkNoSuppliesText: TextView
    private lateinit var farmWorkSuppliesContainer: LinearLayout

    private lateinit var khataOverviewContainer: LinearLayout
    private lateinit var khataSearchInput: EditText
    private lateinit var khataFilterRadioGroup: RadioGroup
    private lateinit var khataFilterAllRadio: RadioButton
    private lateinit var khataFilterToReceiveRadio: RadioButton
    private lateinit var khataFilterToPayRadio: RadioButton
    private lateinit var khataFilterEmptyText: TextView
    private lateinit var partyKhataHeadlineCard: View
    private lateinit var partyKhataHeadlineText: TextView
    private lateinit var khataContextualReceiveButton: Button
    private lateinit var khataContextualPayButton: Button

    private var currentKhataFilter: KhataFilter = KhataFilter.ALL
    private var khataSearchQuery: String = ""
    private var khataFilterSuppressed = false

    private lateinit var createBackupDocumentLauncher: ActivityResultLauncher<Intent>
    private lateinit var openBackupDocumentLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var voiceInputLauncher: ActivityResultLauncher<Intent>
    private var voiceTarget: EditText? = null
    private lateinit var takePhotoLauncher: ActivityResultLauncher<Uri>
    private var pendingPhotoFile: File? = null
    private var pendingPhotoCallback: ((File?) -> Unit)? = null
    private var tradeEditorPendingPhoto: File? = null
    private lateinit var pickContactLauncher: ActivityResultLauncher<Intent>
    private lateinit var languagePreferences: AppLanguagePreferences
    private lateinit var textSizePreferences: AppTextSizePreferences
    private lateinit var appearancePreferences: AppearancePreferences
    private var languageCheckSuppressed = false
    private var textSizeChangeSuppressed = false
    private var appearanceSelectionSuppressed = false
    private var pendingSettingsScrollToSection: View? = null
    private val originalTextSizesPx = IdentityHashMap<TextView, Float>()

    private var currentFarmId: String? = null
    /** Farm selected in Farm Management (details/reset/delete/export target). */
    private var managedFarmId: String? = null
    private var pendingExportFarmId: String? = null
    private var pendingDangerBackupGate: String? = null // "reset" or "delete"
    private var addFarmCurrencyCode: String = FarmState.DEFAULT_CURRENCY_CODE
    private var createFarmActivities: Set<FarmActivityType> = emptySet()
    private var addFarmActivities: Set<FarmActivityType> = emptySet()
    private var pendingExportContent: String? = null
    private var pendingResetBackupGate = false
    private val resetFlow = ResetFarmFlow { performResetFarmData() }
    private val deleteFlow = DeleteFarmFlow { performDeleteManagedFarm() }
    private val clock: Clock = Clock { System.currentTimeMillis() }
    private lateinit var backupFreshnessStore: BackupFreshnessStore
    private lateinit var backupFreshness: BackupFreshnessChecker

    private var createFarmCurrencyCode: String = FarmState.DEFAULT_CURRENCY_CODE

    private var currentDestination: Destination = Destination.TODAY
    private var lastPrimaryDestination: Destination = Destination.TODAY
    private var editorState: TransactionEditorState? = null
    private var editorBaseline: TransactionEditorState? = null
    private var toolsExpanded: Boolean = false
    private var syncTypeListenersSuppressed = false
    private var syncTradeStatusListener = false
    private var editingPartyId: String? = null
    private var tradeEditorState: TradeEditorState? = null
    private var tradeEditorBaseline: TradeEditorState? = null
    private var tradeParties: List<Party?> = emptyList()
    private var settlementEditorState: SettlementEditorState? = null
    private var settlementEditorBaseline: SettlementEditorState? = null
    private var settlementTargetTradeId: String? = null
    private var khataPartyId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        appearancePreferences = SharedPreferencesAppAppearancePreferences(applicationContext)
        AppCompatDelegate.setDefaultNightMode(appearancePreferences.appearanceMode().nightMode)
        super.onCreate(savedInstanceState)

        store = SharedPreferencesFarmStore(applicationContext)
        service = FarmSliceService(store)
        localUserService = LocalUserService(SharedPreferencesLocalUserStore(applicationContext))
        localUserService.migrateExistingInstall(service.currentFarmId())
        accountLinkService = AccountLinkService(SharedPreferencesAccountLinkStore(applicationContext))
        val accountApi: AccountApi = if (BuildConfig.DEBUG) FakeAccountApi.demo() else UnavailableAccountApi
        onlineAccountService = OnlineAccountService(
            accountApi,
            KisabSessionStorageAdapter(KisabSessionApp().storage(applicationContext)),
            accountLinkService
        )
        emailOtpFlow = EmailOtpFlow(accountApi)
        notificationPreferences = SharedPreferencesNotificationPreferences(applicationContext)
        NotificationChannels.ensureCreated(applicationContext)
        requestNotificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { _ ->
            if (currentDestination == Destination.SETTINGS) renderNotificationsSettings()
        }
        privateBuildWarningStore = SharedPreferencesPrivateBuildWarningStore(applicationContext)
        privateBuildExpiryGate = PrivateBuildExpiryGate(
            enabled = BuildConfig.PRIVATE_BUILD_EXPIRY_ENABLED,
            expiresAtEpochMillis = BuildConfig.PRIVATE_BUILD_EXPIRES_AT_EPOCH_MILLIS,
            deviceClock = clock,
            clockStore = SharedPreferencesPrivateBuildClockStore(applicationContext)
        )
        backupFileAdapter = AndroidStorageAccessFrameworkBackupFileAdapter(applicationContext)
        languagePreferences = SharedPreferencesAppLanguagePreferences(applicationContext)
        dateCalendarPreferences = SharedPreferencesDateCalendarPreferences(applicationContext)
        dateCalendarDisplay = dateCalendarPreferences.load()
        textSizePreferences = SharedPreferencesAppTextSizePreferences(applicationContext)
        backupFreshnessStore = SharedPreferencesBackupFreshnessStore(applicationContext)
        backupFreshness = BackupFreshnessChecker(backupFreshnessStore, clock)
        createFarmCurrencyCode = FarmCurrencies.defaultFor(Locale.getDefault())

        takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = pendingPhotoFile
            val callback = pendingPhotoCallback
            pendingPhotoFile = null
            pendingPhotoCallback = null
            if (success && file != null && file.exists() && file.length() > 0) {
                callback?.invoke(file)
            } else {
                file?.delete()
                callback?.invoke(null)
            }
        }

        voiceInputLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val target = voiceTarget
            voiceTarget = null
            if (result.resultCode == RESULT_OK && target != null) {
                val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    val normalized = normalizeSpokenNumberText(spoken)
                    target.setText(normalized)
                    target.setSelection(normalized.length)
                }
            }
        }

        createBackupDocumentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val uri = result.data?.data
                val content = pendingExportContent
                pendingExportContent = null
                if (uri == null || content == null) {
                    pendingExportFarmId = null
                    showToast(R.string.toast_export_cancelled)
                    finishDangerBackupGate(succeeded = false)
                    return@registerForActivityResult
                }
                try {
                    backupFileAdapter.writeText(uri.toString(), content, FarmBackupCodec.MAX_BACKUP_BYTES)
                    showToast(R.string.toast_backup_exported)
                    recordSuccessfulBackup(pendingExportFarmId ?: currentFarmId)
                    pendingExportFarmId = null
                    finishDangerBackupGate(succeeded = true)
                } catch (exception: FarmBackupException) {
                    showValidationMessage(FarmUiError.fromBackupFailure(exception).resourceId)
                    finishDangerBackupGate(succeeded = false)
                } catch (exception: Exception) {
                    Log.e(LOG_TAG, "export backup failed", exception)
                    showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
                    finishDangerBackupGate(succeeded = false)
                }
            } else {
                pendingExportContent = null
                pendingExportFarmId = null
                showToast(R.string.toast_export_cancelled)
                finishDangerBackupGate(succeeded = false)
            }
        }

        openBackupDocumentLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) {
                showToast(R.string.toast_import_cancelled)
                return@registerForActivityResult
            }
            try {
                val content = backupFileAdapter.readText(uri.toString(), FarmBackupCodec.MAX_BACKUP_BYTES)
                handleImportedBackupContent(content)
            } catch (exception: FarmBackupException) {
                showValidationMessage(FarmUiError.fromBackupFailure(exception).resourceId)
            } catch (exception: Exception) {
                Log.e(LOG_TAG, "import backup failed", exception)
                showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
            }
        }

        pickContactLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val uri = result.data?.data ?: return@registerForActivityResult
                val cursor = contentResolver.query(
                    uri,
                    arrayOf(
                        android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null, null
                )
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numberIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val name = if (nameIdx >= 0) it.getString(nameIdx) else ""
                        val number = if (numberIdx >= 0) it.getString(numberIdx) else ""
                        if (name.isNotBlank() && partyNameInput.text?.toString()?.isBlank() != false) {
                            partyNameInput.setText(name)
                        }
                        if (number.isNotBlank()) {
                            partyContactInput.setText(number)
                        }
                    }
                }
            }
        }

        setContentView(R.layout.activity_shell)
        bindViews()
        applyShellSystemBarInsets()
        wireListeners()
        syncTextSizeSelection()
        applyAppTextSize()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (editorState != null) {
                    if (isEditorDirty()) {
                        showDiscardDialog { closeEditor() }
                    } else {
                        closeEditor()
                    }
                } else if (currentDestination == Destination.KHATA && settlementTargetTradeId != null) {
                    if (settlementEditorState != null) {
                        if (isSettlementEditorDirty()) {
                            showDiscardDialog { cancelSettlementForm() }
                        } else {
                            cancelSettlementForm()
                        }
                    } else {
                        closeSettlementEditor()
                    }
                } else if (currentDestination == Destination.KHATA && tradeEditorState != null) {
                    if (isTradeEditorDirty()) {
                        showDiscardDialog { closeTradeEditor() }
                    } else {
                        closeTradeEditor()
                    }
                } else if (currentDestination == Destination.KHATA && editingPartyId != null) {
                    if (isPartyEditorDirty()) {
                        showDiscardDialog { closePartyEditor() }
                    } else {
                        closePartyEditor()
                    }
                } else if (currentDestination == Destination.KHATA && khataPartyId != null) {
                    closePartyKhata()
                } else if (currentDestination == Destination.FARM_DETAILS || currentDestination == Destination.ADD_FARM) {
                    managedFarmId = null
                    showDestination(Destination.FARMS)
                } else if (currentDestination == Destination.FARMS || currentDestination == Destination.SETTINGS || currentDestination == Destination.HISAB) {
                    managedFarmId = null
                    showDestination(lastPrimaryDestination)
                } else if (currentDestination != Destination.TODAY) {
                    showDestination(Destination.TODAY)
                } else {
                    finish()
                }
            }
        })

        restoreDestinationFrom(savedInstanceState)
        restoreOverviewPeriodFrom(savedInstanceState)
        restoreHisabSelectionFrom(savedInstanceState)
        restoreFarmPlanningFrom(savedInstanceState)
        render()
        showDestination(currentDestination)
        ensurePrivateBuildExpiryUi()
        handleNotificationDeepLink(intent)
        restoreEditorFrom(savedInstanceState)
        restoreTradeEditorFrom(savedInstanceState)
        restoreSettlementEditorFrom(savedInstanceState)
        restoreKhataFrom(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_DESTINATION, currentDestination.name)
        outState.putString(STATE_LAST_PRIMARY_DESTINATION, lastPrimaryDestination.name)
        outState.putBoolean(STATE_TOOLS_EXPANDED, toolsExpanded)
        outState.putString(STATE_OVERVIEW_PERIOD_PRESET, overviewPeriodPreset.name)
        outState.putString(STATE_HISAB_PARTY_ID, hisabSelectedPartyId)
        outState.putString(STATE_HISAB_PERIOD_PRESET, hisabPeriodPreset.name)
        outState.putString(STATE_FARM_PLANNING_CALCULATOR, farmPlanningCalculator.name)
        val state = currentEditorState()
        if (state != null) {
            outState.putBoolean(STATE_EDITOR_OPEN, true)
            writeEditorState(outState, STATE_EDITOR_PREFIX, state)
            editorBaseline?.let { writeEditorState(outState, STATE_EDITOR_BASELINE_PREFIX, it) }
        }
        val tradeState = currentTradeEditorState()
        if (tradeState != null) {
            outState.putBoolean(STATE_TRADE_EDITOR_OPEN, true)
            writeTradeEditorState(outState, STATE_TRADE_EDITOR_PREFIX, tradeState)
            tradeEditorBaseline?.let {
                writeTradeEditorState(outState, STATE_TRADE_EDITOR_BASELINE_PREFIX, it)
            }
        }
        settlementTargetTradeId?.let { target ->
            outState.putString(STATE_SETTLEMENT_TARGET_TRADE_ID, target)
            val settlementState = currentSettlementEditorState()
            if (settlementState != null) {
                outState.putBoolean(STATE_SETTLEMENT_EDITOR_OPEN, true)
                writeSettlementEditorState(outState, STATE_SETTLEMENT_EDITOR_PREFIX, settlementState)
                settlementEditorBaseline?.let {
                    writeSettlementEditorState(outState, STATE_SETTLEMENT_EDITOR_BASELINE_PREFIX, it)
                }
            }
        }
        outState.putString(STATE_KHATA_FILTER, currentKhataFilter.name)
        khataPartyId?.let { outState.putString(STATE_KHATA_PARTY_ID, it) }
    }

    private fun restoreDestinationFrom(bundle: Bundle?) {
        val name = bundle?.getString(STATE_DESTINATION) ?: return
        val saved = runCatching { Destination.valueOf(name) }.getOrNull()
        if (saved != null) currentDestination = saved
        val primaryName = bundle?.getString(STATE_LAST_PRIMARY_DESTINATION) ?: return
        val primary = runCatching { Destination.valueOf(primaryName) }.getOrNull()
        if (primary != null) lastPrimaryDestination = primary
    }

    /**
     * Restores the selected financial-overview period across recreation. A
     * missing, unknown, or otherwise unreadable value is a no-op, leaving the
     * declaration default ([FinancialPeriodPreset.THIS_MONTH]) in place — the
     * backward-compatible default. The preset field is set *before* the Spinner
     * selection is synchronized so the selection listener (which re-renders
     * only when the preset actually changes) does not render prematurely.
     */
    private fun restoreOverviewPeriodFrom(bundle: Bundle?) {
        val name = bundle?.getString(STATE_OVERVIEW_PERIOD_PRESET) ?: return
        val saved = runCatching { FinancialPeriodPreset.valueOf(name) }.getOrNull() ?: return
        overviewPeriodPreset = saved
        val position = FarmOrdering.financialPeriodPresets.indexOf(saved)
        if (position >= 0) {
            overviewPeriodSpinner.setSelection(position)
        }
    }

    private fun restoreHisabSelectionFrom(bundle: Bundle?) {
        hisabSelectedPartyId = bundle?.getString(STATE_HISAB_PARTY_ID)
        val presetName = bundle?.getString(STATE_HISAB_PERIOD_PRESET)
        val savedPreset = presetName?.let {
            runCatching { FinancialPeriodPreset.valueOf(it) }.getOrNull()
        }
        if (savedPreset != null) hisabPeriodPreset = savedPreset
        val periodPosition = FarmOrdering.financialPeriodPresets.indexOf(hisabPeriodPreset)
        if (periodPosition >= 0) hisabPeriodSpinner.setSelection(periodPosition)
    }

    private fun restoreFarmPlanningFrom(bundle: Bundle?) {
        val name = bundle?.getString(STATE_FARM_PLANNING_CALCULATOR) ?: return
        val saved = runCatching { FarmPlanningCalculator.valueOf(name) }.getOrNull() ?: return
        farmPlanningCalculator = saved
    }

    private fun bindViews() {
        shellRoot = findViewById(R.id.shellRoot)
        shellAppBar = findViewById(R.id.shellAppBar)
        scrollView = findViewById(R.id.scrollView)
        shellTitle = findViewById(R.id.shellTitle)
        shellFarmSwitchIcon = findViewById<ImageView>(R.id.shellFarmSwitchIcon)
        shellMenuButton = findViewById(R.id.shellMenuButton)
        privateBuildExpiryBanner = findViewById(R.id.privateBuildExpiryBanner)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        navTodayItem = findViewById(R.id.navTodayItem)
        navKhataItem = findViewById(R.id.navKhataItem)
        navRecordItem = findViewById(R.id.navRecordItem)
        navFarmWorkItem = findViewById(R.id.navFarmWorkItem)
        navMoreItem = findViewById(R.id.navMoreItem)
        hisabKitabScreen = findViewById(R.id.hisabKitabScreen)
        hisabScreen = findViewById(R.id.hisabScreen)
        farmWorkScreen = findViewById(R.id.farmWorkScreen)
        moreScreen = findViewById(R.id.moreScreen)
        settingsScreen = findViewById(R.id.settingsScreen)
        hisabNoFarmText = findViewById(R.id.hisabNoFarmText)
        hisabNoPartiesText = findViewById(R.id.hisabNoPartiesText)
        hisabCalculatorContainer = findViewById(R.id.hisabCalculatorContainer)
        hisabPartySpinner = findViewById(R.id.hisabPartySpinner)
        hisabPartyRoleText = findViewById(R.id.hisabPartyRoleText)
        hisabPeriodSpinner = findViewById(R.id.hisabPeriodSpinner)
        hisabSalesText = findViewById(R.id.hisabSalesText)
        hisabPurchasesText = findViewById(R.id.hisabPurchasesText)
        hisabPaymentsReceivedText = findViewById(R.id.hisabPaymentsReceivedText)
        hisabPaymentsMadeText = findViewById(R.id.hisabPaymentsMadeText)
        hisabActivityEmptyText = findViewById(R.id.hisabActivityEmptyText)
        hisabPositionAsOfText = findViewById(R.id.hisabPositionAsOfText)
        hisabToReceiveText = findViewById(R.id.hisabToReceiveText)
        hisabToPayText = findViewById(R.id.hisabToPayText)
        hisabNetText = findViewById(R.id.hisabNetText)
        hisabPositionEmptyText = findViewById(R.id.hisabPositionEmptyText)
        arithmeticFirstInput = findViewById(R.id.arithmeticFirstInput)
        arithmeticOperationSpinner = findViewById(R.id.arithmeticOperationSpinner)
        arithmeticSecondInput = findViewById(R.id.arithmeticSecondInput)
        calculateArithmeticButton = findViewById(R.id.calculateArithmeticButton)
        arithmeticResultText = findViewById(R.id.arithmeticResultText)
        profitCostInput = findViewById(R.id.profitCostInput)
        profitRevenueInput = findViewById(R.id.profitRevenueInput)
        calculateProfitButton = findViewById(R.id.calculateProfitButton)
        profitResultText = findViewById(R.id.profitResultText)
        interestPrincipalInput = findViewById(R.id.interestPrincipalInput)
        interestRateInput = findViewById(R.id.interestRateInput)
        interestMonthsInput = findViewById(R.id.interestMonthsInput)
        calculateInterestButton = findViewById(R.id.calculateInterestButton)
        interestResultText = findViewById(R.id.interestResultText)
        landValueInput = findViewById(R.id.landValueInput)
        landFromUnitSpinner = findViewById(R.id.landFromUnitSpinner)
        landToUnitSpinner = findViewById(R.id.landToUnitSpinner)
        convertLandButton = findViewById(R.id.convertLandButton)
        landResultText = findViewById(R.id.landResultText)
        grainValueInput = findViewById(R.id.grainValueInput)
        grainFromUnitSpinner = findViewById(R.id.grainFromUnitSpinner)
        grainToUnitSpinner = findViewById(R.id.grainToUnitSpinner)
        convertGrainButton = findViewById(R.id.convertGrainButton)
        grainResultText = findViewById(R.id.grainResultText)

        // Farm Planning
        farmPlanningCalculatorSpinner = findViewById(R.id.farmPlanningCalculatorSpinner)
        seedCalculatorContainer = findViewById(R.id.seedCalculatorContainer)
        seedAreaInput = findViewById(R.id.seedAreaInput)
        seedLandUnitSpinner = findViewById(R.id.seedLandUnitSpinner)
        seedRateInput = findViewById(R.id.seedRateInput)
        seedPriceInput = findViewById(R.id.seedPriceInput)
        calculateSeedButton = findViewById(R.id.calculateSeedButton)
        seedResultText = findViewById(R.id.seedResultText)
        fertilizerCalculatorContainer = findViewById(R.id.fertilizerCalculatorContainer)
        fertilizerAreaInput = findViewById(R.id.fertilizerAreaInput)
        fertilizerLandUnitSpinner = findViewById(R.id.fertilizerLandUnitSpinner)
        fertilizerRateInput = findViewById(R.id.fertilizerRateInput)
        fertilizerPriceInput = findViewById(R.id.fertilizerPriceInput)
        calculateFertilizerButton = findViewById(R.id.calculateFertilizerButton)
        fertilizerResultText = findViewById(R.id.fertilizerResultText)
        feedCalculatorContainer = findViewById(R.id.feedCalculatorContainer)
        feedAnimalCountInput = findViewById(R.id.feedAnimalCountInput)
        feedKgPerAnimalInput = findViewById(R.id.feedKgPerAnimalInput)
        feedDaysInput = findViewById(R.id.feedDaysInput)
        feedPriceInput = findViewById(R.id.feedPriceInput)
        calculateFeedButton = findViewById(R.id.calculateFeedButton)
        feedResultText = findViewById(R.id.feedResultText)
        milkCalculatorContainer = findViewById(R.id.milkCalculatorContainer)
        milkAnimalCountInput = findViewById(R.id.milkAnimalCountInput)
        milkLitresPerAnimalInput = findViewById(R.id.milkLitresPerAnimalInput)
        milkDaysInput = findViewById(R.id.milkDaysInput)
        milkPriceInput = findViewById(R.id.milkPriceInput)
        calculateMilkButton = findViewById(R.id.calculateMilkButton)
        milkResultText = findViewById(R.id.milkResultText)
        cropYieldCalculatorContainer = findViewById(R.id.cropYieldCalculatorContainer)
        cropYieldAreaInput = findViewById(R.id.cropYieldAreaInput)
        cropYieldLandUnitSpinner = findViewById(R.id.cropYieldLandUnitSpinner)
        cropYieldRateInput = findViewById(R.id.cropYieldRateInput)
        cropYieldPriceInput = findViewById(R.id.cropYieldPriceInput)
        calculateCropYieldButton = findViewById(R.id.calculateCropYieldButton)
        cropYieldResultText = findViewById(R.id.cropYieldResultText)

        arithmeticOperationSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ArithmeticOperation.values().map { FarmLabels.arithmeticOperation(this, it) }
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        val landLabels = LandUnit.values().map { FarmLabels.landUnit(this, it) }
        landFromUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            landLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        landToUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            landLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        landToUnitSpinner.setSelection(LandUnit.values().indexOf(LandUnit.SQUARE_METRE))
        val grainLabels = TraditionalGrainUnit.values().map { FarmLabels.grainUnit(this, it) }
        grainFromUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            grainLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        grainToUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            grainLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        grainToUnitSpinner.setSelection(TraditionalGrainUnit.values().indexOf(TraditionalGrainUnit.MANA))

        // Farm Planning spinners
        val calculatorLabels = farmPlanningCalculatorChoices().map { FarmLabels.farmPlanningCalculator(this, it) }
        farmPlanningCalculatorSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            calculatorLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        farmPlanningCalculatorSpinner.setSelection(farmPlanningCalculatorChoices().indexOf(farmPlanningCalculator))
        farmPlanningCalculatorSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val calculator = farmPlanningCalculatorChoices().getOrNull(position)
                if (calculator != null && calculator != farmPlanningCalculator && !farmPlanningSelectionSuppressed) {
                    farmPlanningCalculator = calculator
                    renderFarmPlanning()
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
        seedLandUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            landLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        seedLandUnitSpinner.setSelection(LandUnit.values().indexOf(LandUnit.SQUARE_METRE))
        fertilizerLandUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            landLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        fertilizerLandUnitSpinner.setSelection(LandUnit.values().indexOf(LandUnit.SQUARE_METRE))
        cropYieldLandUnitSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            landLabels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        cropYieldLandUnitSpinner.setSelection(LandUnit.values().indexOf(LandUnit.SQUARE_METRE))

        hisabPeriodSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            FarmOrdering.financialPeriodPresets.map { FarmLabels.financialPeriodPreset(this, it) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        partiesEmptyText = findViewById(R.id.partiesEmptyText)
        partiesContainer = findViewById(R.id.partiesContainer)
        addPartyButton = findViewById(R.id.addPartyButton)
        tradesSectionLabel = findViewById(R.id.tradesSectionLabel)
        partiesSectionLabel = findViewById(R.id.partiesSectionLabel)
        partyKhataContainer = findViewById(R.id.partyKhataContainer)
        partyKhataTitle = findViewById(R.id.partyKhataTitle)
        partyKhataRoleText = findViewById(R.id.partyKhataRoleText)
        partyKhataToReceiveText = findViewById(R.id.partyKhataToReceiveText)
        partyKhataToPayText = findViewById(R.id.partyKhataToPayText)
        partyKhataNetText = findViewById(R.id.partyKhataNetText)
        partyKhataInterestText = findViewById(R.id.partyKhataInterestText)
        khataNewSaleButton = findViewById(R.id.khataNewSaleButton)
        khataNewPurchaseButton = findViewById(R.id.khataNewPurchaseButton)
        khataEditPartyButton = findViewById(R.id.khataEditPartyButton)
        khataShareButton = findViewById(R.id.khataShareButton)
        seasonSummaryButton = findViewById(R.id.seasonSummaryButton)
        closeKhataButton = findViewById(R.id.closeKhataButton)
        khataEmptyText = findViewById(R.id.khataEmptyText)
        khataEntriesContainer = findViewById(R.id.khataEntriesContainer)
        partyEditorTitle = findViewById(R.id.partyEditorTitle)
        partyNameInput = findViewById(R.id.partyNameInput)
        partyRoleSpinner = findViewById(R.id.partyRoleSpinner)
        partyContactInput = findViewById(R.id.partyContactInput)
        selectPartyContactButton = findViewById(R.id.selectPartyContactButton)
        selectPartyContactButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            runCatching { pickContactLauncher.launch(intent) }.onFailure {
                showToast(R.string.toast_contact_picker_failed)
            }
        }
        partyNotesInput = findViewById(R.id.partyNotesInput)
        partyValidationMessageText = findViewById(R.id.partyValidationMessageText)
        savePartyButton = findViewById(R.id.savePartyButton)
        cancelPartyButton = findViewById(R.id.cancelPartyButton)
        deletePartyButton = findViewById(R.id.deletePartyButton)
        settingsDataNoFarmText = findViewById(R.id.settingsDataNoFarmText)
        settingsExportBackupButton = findViewById(R.id.settingsExportBackupButton)
        settingsShareBackupButton = findViewById(R.id.settingsShareBackupButton)
        settingsImportBackupButton = findViewById(R.id.settingsImportBackupButton)
        settingsAboutSection = findViewById(R.id.settingsAboutSection)
        settingsAboutVersionText = findViewById(R.id.settingsAboutVersionText)
        settingsAboutUpdateStatusText = findViewById(R.id.settingsAboutUpdateStatusText)
        settingsAboutUpdateButton = findViewById(R.id.settingsAboutUpdateButton)
        settingsAppearanceSection = findViewById(R.id.settingsAppearanceSection)
        settingsDataSection = findViewById(R.id.settingsDataSection)
        settingsAccountSection = findViewById(R.id.settingsAccountSection)
        settingsAccountStatusLabel = findViewById(R.id.settingsAccountStatusLabel)
        settingsAccountStatusDetail = findViewById(R.id.settingsAccountStatusDetail)
        settingsAccountSignInRequiredText = findViewById(R.id.settingsAccountSignInRequiredText)
        settingsAccountEmailSignInButton = findViewById(R.id.settingsAccountEmailSignInButton)
        settingsAccountEmailSignInButton.setOnClickListener { showEmailSignInDialog() }
        settingsNotificationsSection = findViewById(R.id.settingsNotificationsSection)
        settingsNotificationsStatusText = findViewById(R.id.settingsNotificationsStatusText)
        settingsNotificationsExplanationText = findViewById(R.id.settingsNotificationsExplanationText)
        settingsNotificationsActionButton = findViewById(R.id.settingsNotificationsActionButton)
        notificationUpdatesOnRadio = findViewById(R.id.notificationUpdatesOnRadio)
        notificationUpdatesOffRadio = findViewById(R.id.notificationUpdatesOffRadio)
        notificationRemindersOnRadio = findViewById(R.id.notificationRemindersOnRadio)
        notificationRemindersOffRadio = findViewById(R.id.notificationRemindersOffRadio)
        notificationPaymentsOnRadio = findViewById(R.id.notificationPaymentsOnRadio)
        notificationPaymentsOffRadio = findViewById(R.id.notificationPaymentsOffRadio)
        farmsScreen = findViewById(R.id.farmsScreen)
        farmsListContainer = findViewById(R.id.farmsListContainer)
        farmsEmptyText = findViewById(R.id.farmsEmptyText)
        addFarmButton = findViewById(R.id.addFarmButton)
        farmDetailsScreen = findViewById(R.id.farmDetailsScreen)
        farmDetailsNameText = findViewById(R.id.farmDetailsNameText)
        farmDetailsRenameButton = findViewById(R.id.farmDetailsRenameButton)
        farmDetailsCurrencyText = findViewById(R.id.farmDetailsCurrencyText)
        farmDetailsChangeCurrencyButton = findViewById(R.id.farmDetailsChangeCurrencyButton)
        farmDetailsActiveStatusText = findViewById(R.id.farmDetailsActiveStatusText)
        farmDetailsSwitchButton = findViewById(R.id.farmDetailsSwitchButton)
        farmDetailsActivitiesEmptyText = findViewById(R.id.farmDetailsActivitiesEmptyText)
        farmDetailsActivitiesContainer = findViewById(R.id.farmDetailsActivitiesContainer)
        farmDetailsChangeActivitiesButton = findViewById(R.id.farmDetailsChangeActivitiesButton)
        farmDetailsBreakdownContainer = findViewById(R.id.farmDetailsBreakdownContainer)
        farmDetailsResetButton = findViewById(R.id.farmDetailsResetButton)
        farmDetailsDeleteButton = findViewById(R.id.farmDetailsDeleteButton)
        addFarmScreen = findViewById(R.id.addFarmScreen)
        addFarmNameInput = findViewById(R.id.addFarmNameInput)
        addFarmCurrencyText = findViewById(R.id.addFarmCurrencyText)
        addFarmChangeCurrencyButton = findViewById(R.id.addFarmChangeCurrencyButton)
        addFarmActivitiesText = findViewById(R.id.addFarmActivitiesText)
        addFarmChooseActivitiesButton = findViewById(R.id.addFarmChooseActivitiesButton)
        addFarmCreateButton = findViewById(R.id.addFarmCreateButton)
        settingsTextSizeValueText = findViewById(R.id.settingsTextSizeValueText)
        settingsTextSizeSeekBar = findViewById(R.id.settingsTextSizeSeekBar)
        currencyDisplayOnRadio = findViewById(R.id.currencyDisplayOnRadio)
        currencyDisplayOffRadio = findViewById(R.id.currencyDisplayOffRadio)
        numberGroupingOnRadio = findViewById(R.id.numberGroupingOnRadio)
        numberGroupingOffRadio = findViewById(R.id.numberGroupingOffRadio)
        appearanceModeFollowSystemRadio = findViewById(R.id.appearanceModeFollowSystemRadio)
        appearanceModeLightRadio = findViewById(R.id.appearanceModeLightRadio)
        appearanceModeDarkRadio = findViewById(R.id.appearanceModeDarkRadio)
        languageFollowDeviceRadio = findViewById(R.id.languageFollowDeviceRadio)
        languageEnglishRadio = findViewById(R.id.languageEnglishRadio)
        languageNepaliRadio = findViewById(R.id.languageNepaliRadio)
        calendarBothRadio = findViewById(R.id.calendarBothRadio)
        calendarBsPrimaryRadio = findViewById(R.id.calendarBsPrimaryRadio)
        calendarGregorianOnlyRadio = findViewById(R.id.calendarGregorianOnlyRadio)
        createFarmContainer = findViewById(R.id.createFarmContainer)
        farmDetailsContainer = findViewById(R.id.farmDetailsContainer)
        farmNameInput = findViewById(R.id.farmNameInput)
        createFarmCurrencyText = findViewById(R.id.createFarmCurrencyText)
        changeCreateFarmCurrencyButton = findViewById(R.id.changeCreateFarmCurrencyButton)
        createFarmButton = findViewById(R.id.createFarmButton)
        createFarmActivitiesText = findViewById(R.id.createFarmActivitiesText)
        createFarmChooseActivitiesButton = findViewById(R.id.createFarmChooseActivitiesButton)
        transactionEditorContainer = findViewById(R.id.transactionEditorContainer)
        transactionEditorTitle = findViewById(R.id.transactionEditorTitle)
        transactionTypeIncomeRadio = findViewById(R.id.transactionTypeIncomeRadio)
        transactionTypeExpenseRadio = findViewById(R.id.transactionTypeExpenseRadio)
        transactionCategorySpinner = findViewById(R.id.transactionCategorySpinner)
        transactionActivityLabel = findViewById(R.id.transactionActivityLabel)
        transactionActivitySpinner = findViewById(R.id.transactionActivitySpinner)
        transactionAmountInput = findViewById(R.id.transactionAmountInput)
        transactionDescriptionInput = findViewById(R.id.transactionDescriptionInput)
        transactionDateTimeText = findViewById(R.id.transactionDateTimeText)
        changeDateTimeButton = findViewById(R.id.changeDateTimeButton)
        validationMessageText = findViewById(R.id.validationMessageText)
        saveTransactionButton = findViewById(R.id.saveTransactionButton)
        cancelTransactionButton = findViewById(R.id.cancelTransactionButton)
        deleteTransactionButton = findViewById(R.id.deleteTransactionButton)
        recentTransactionsTitle = findViewById(R.id.recentTransactionsTitle)
        recentTransactionsContainer = findViewById(R.id.recentTransactionsContainer)
        farmToolsToggleButton = findViewById(R.id.farmToolsToggleButton)
        farmToolsContainer = findViewById(R.id.farmToolsContainer)
        summaryText = findViewById(R.id.summaryText)
        entriesText = findViewById(R.id.entriesText)
        entryKindSpinner = findViewById(R.id.entryKindSpinner)
        entryLabelInput = findViewById(R.id.entryLabelInput)
        entryQuantityInput = findViewById(R.id.entryQuantityInput)
        addEntryButton = findViewById(R.id.addEntryButton)
        exportBackupButton = findViewById(R.id.exportBackupButton)
        shareBackupButton = findViewById(R.id.shareBackupButton)
        importBackupButton = findViewById(R.id.importBackupButton)
        farmerOverviewMonthButton = findViewById(R.id.farmerOverviewMonthButton)
        farmWorkProductionButton = findViewById(R.id.farmWorkProductionButton)
        farmWorkAllocationButton = findViewById(R.id.farmWorkAllocationButton)
        farmWorkBoughtButton = findViewById(R.id.farmWorkBoughtButton)
        farmWorkUsedButton = findViewById(R.id.farmWorkUsedButton)
        farmWorkRemainingButton = findViewById(R.id.farmWorkRemainingButton)
        moreHisabButton = findViewById(R.id.moreHisabButton)
        moreFarmsButton = findViewById(R.id.moreFarmsButton)
        moreSettingsButton = findViewById(R.id.moreSettingsButton)
        moreBackupButton = findViewById(R.id.moreBackupButton)
        moreAboutButton = findViewById(R.id.moreAboutButton)

        todayHeaderBar = findViewById(R.id.todayHeaderBar)
        todayDateText = findViewById(R.id.todayDateText)
        todayHeroCard = findViewById(R.id.todayHeroCard)
        todayHeroTitle = findViewById(R.id.todayHeroTitle)
        todayEmptyStateText = findViewById(R.id.todayEmptyStateText)
        todayProductionContainer = findViewById(R.id.todayProductionContainer)
        todayProductionHeadlineText = findViewById(R.id.todayProductionHeadlineText)
        todayUnexplainedContainer = findViewById(R.id.todayUnexplainedContainer)
        todayUnexplainedText = findViewById(R.id.todayUnexplainedText)
        todayReconcileButton = findViewById(R.id.todayReconcileButton)
        todayMoneyMetricsContainer = findViewById(R.id.todayMoneyMetricsContainer)
        todaySalesValueText = findViewById(R.id.todaySalesValueText)
        todayReceivedValueText = findViewById(R.id.todayReceivedValueText)
        todayExpensesValueText = findViewById(R.id.todayExpensesValueText)
        todayCreditSalesContainer = findViewById(R.id.todayCreditSalesContainer)
        todayCreditSalesValueText = findViewById(R.id.todayCreditSalesValueText)
        todayMoneyAttentionCard = findViewById(R.id.todayMoneyAttentionCard)
        todayKhataSettledText = findViewById(R.id.todayKhataSettledText)
        todayReceivableContainer = findViewById(R.id.todayReceivableContainer)
        todayReceivableAmountText = findViewById(R.id.todayReceivableAmountText)
        todayViewReceivablesButton = findViewById(R.id.todayViewReceivablesButton)
        todayPayableContainer = findViewById(R.id.todayPayableContainer)
        todayPayableAmountText = findViewById(R.id.todayPayableAmountText)
        todayViewPayablesButton = findViewById(R.id.todayViewPayablesButton)
        todayFarmStatusCard = findViewById(R.id.todayFarmStatusCard)
        todayNoFarmStatusText = findViewById(R.id.todayNoFarmStatusText)
        todayProductionStatusText = findViewById(R.id.todayProductionStatusText)
        todaySuppliesStatusText = findViewById(R.id.todaySuppliesStatusText)
        todayViewFarmWorkButton = findViewById(R.id.todayViewFarmWorkButton)

        farmWorkRecordProductionButton = findViewById(R.id.farmWorkRecordProductionButton)
        farmWorkNoProductsText = findViewById(R.id.farmWorkNoProductsText)
        farmWorkProductionContainer = findViewById(R.id.farmWorkProductionContainer)
        farmWorkBuySupplyButton = findViewById(R.id.farmWorkBuySupplyButton)
        farmWorkNoSuppliesText = findViewById(R.id.farmWorkNoSuppliesText)
        farmWorkSuppliesContainer = findViewById(R.id.farmWorkSuppliesContainer)

        khataOverviewContainer = findViewById(R.id.khataOverviewContainer)
        khataSearchInput = findViewById(R.id.khataSearchInput)
        khataFilterRadioGroup = findViewById(R.id.khataFilterRadioGroup)
        khataFilterAllRadio = findViewById(R.id.khataFilterAllRadio)
        khataFilterToReceiveRadio = findViewById(R.id.khataFilterToReceiveRadio)
        khataFilterToPayRadio = findViewById(R.id.khataFilterToPayRadio)
        khataFilterEmptyText = findViewById(R.id.khataFilterEmptyText)
        partyKhataHeadlineCard = findViewById(R.id.partyKhataHeadlineCard)
        partyKhataHeadlineText = findViewById(R.id.partyKhataHeadlineText)
        khataContextualReceiveButton = findViewById(R.id.khataContextualReceiveButton)
        khataContextualPayButton = findViewById(R.id.khataContextualPayButton)

        entryKindSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            FarmOrdering.entryKinds.map { FarmLabels.entryKind(this, it) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        partyRoleSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            FarmOrdering.partyRoles.map { FarmLabels.partyRole(this, it) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        newSaleButton = findViewById(R.id.newSaleButton)
        newPurchaseButton = findViewById(R.id.newPurchaseButton)
        toReceiveText = findViewById(R.id.toReceiveText)
        toPayText = findViewById(R.id.toPayText)
        hisabSummaryContainer = findViewById(R.id.hisabSummaryContainer)
        financialOverviewContainer = findViewById(R.id.financialOverviewContainer)
        overviewPeriodSpinner = findViewById(R.id.overviewPeriodSpinner)
        overviewCashIncomeText = findViewById(R.id.overviewCashIncomeText)
        overviewCashExpenseText = findViewById(R.id.overviewCashExpenseText)
        overviewCashNetText = findViewById(R.id.overviewCashNetText)
        overviewSalesText = findViewById(R.id.overviewSalesText)
        overviewPurchasesText = findViewById(R.id.overviewPurchasesText)
        overviewPaymentsReceivedText = findViewById(R.id.overviewPaymentsReceivedText)
        overviewPaymentsMadeText = findViewById(R.id.overviewPaymentsMadeText)
        overviewPositionAsOfText = findViewById(R.id.overviewPositionAsOfText)
        overviewReceivableText = findViewById(R.id.overviewReceivableText)
        overviewPayableText = findViewById(R.id.overviewPayableText)
        overviewNetPositionText = findViewById(R.id.overviewNetPositionText)
        overviewTrendEmptyText = findViewById(R.id.overviewTrendEmptyText)
        overviewTrendContainer = findViewById(R.id.overviewTrendContainer)

        overviewPeriodSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            FarmOrdering.financialPeriodPresets.map { FarmLabels.financialPeriodPreset(this, it) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        tradeEditorContainer = findViewById(R.id.tradeEditorContainer)
        tradeEditorTitle = findViewById(R.id.tradeEditorTitle)
        tradePartySpinner = findViewById(R.id.tradePartySpinner)
        tradeActivityLabel = findViewById(R.id.tradeActivityLabel)
        tradeActivitySpinner = findViewById(R.id.tradeActivitySpinner)
        tradeTotalInput = findViewById(R.id.tradeTotalInput)
        tradeStatusPaidRadio = findViewById(R.id.tradeStatusPaidRadio)
        tradeStatusPartialRadio = findViewById(R.id.tradeStatusPartialRadio)
        tradeStatusUnpaidRadio = findViewById(R.id.tradeStatusUnpaidRadio)
        tradePaidLabel = findViewById(R.id.tradePaidLabel)
        tradePaidInput = findViewById(R.id.tradePaidInput)
        tradeDescriptionInput = findViewById(R.id.tradeDescriptionInput)
        tradeDateTimeText = findViewById(R.id.tradeDateTimeText)
        changeTradeDateTimeButton = findViewById(R.id.changeTradeDateTimeButton)
        tradeDueDateButton = findViewById(R.id.tradeDueDateButton)
        tradeInterestInput = findViewById(R.id.tradeInterestInput)
        tradePhotoButton = findViewById(R.id.tradePhotoButton)
        tradePhotoViewButton = findViewById(R.id.tradePhotoViewButton)
        tradePhotoRemoveButton = findViewById(R.id.tradePhotoRemoveButton)
        tradeValidationMessageText = findViewById(R.id.tradeValidationMessageText)
        saveTradeButton = findViewById(R.id.saveTradeButton)
        cancelTradeButton = findViewById(R.id.cancelTradeButton)
        deleteTradeButton = findViewById(R.id.deleteTradeButton)
        tradePaidDueText = findViewById(R.id.tradePaidDueText)
        managePaymentsButton = findViewById(R.id.managePaymentsButton)
        tradeStatusLabel = findViewById(R.id.tradeStatusLabel)
        tradeStatusRadioGroup = findViewById(R.id.tradeStatusRadioGroup)
        tradesEmptyText = findViewById(R.id.tradesEmptyText)
        tradesContainer = findViewById(R.id.tradesContainer)
        settlementEditorContainer = findViewById(R.id.settlementEditorContainer)
        settlementEditorTitle = findViewById(R.id.settlementEditorTitle)
        settlementTradeSummaryText = findViewById(R.id.settlementTradeSummaryText)
        settlementPaidDueText = findViewById(R.id.settlementPaidDueText)
        settlementEditorFormTitle = findViewById(R.id.settlementEditorFormTitle)
        settlementAmountLabel = findViewById(R.id.settlementAmountLabel)
        settlementAmountInput = findViewById(R.id.settlementAmountInput)
        settlementDateTimeLabel = findViewById(R.id.settlementDateTimeLabel)
        settlementDateTimeText = findViewById(R.id.settlementDateTimeText)
        changeSettlementDateTimeButton = findViewById(R.id.changeSettlementDateTimeButton)
        settlementNoteInput = findViewById(R.id.settlementNoteInput)
        settlementValidationMessageText = findViewById(R.id.settlementValidationMessageText)
        saveSettlementButton = findViewById(R.id.saveSettlementButton)
        cancelSettlementFormButton = findViewById(R.id.cancelSettlementFormButton)
        deleteSettlementButton = findViewById(R.id.deleteSettlementButton)
        settlementsHistoryLabel = findViewById(R.id.settlementsHistoryLabel)
        settlementsEmptyText = findViewById(R.id.settlementsEmptyText)
        settlementsContainer = findViewById(R.id.settlementsContainer)
        addSettlementButton = findViewById(R.id.addSettlementButton)
        doneSettlementsButton = findViewById(R.id.doneSettlementsButton)
    }

    private fun applyShellSystemBarInsets() {
        val baseAppBarTop = shellAppBar.paddingTop
        val baseAppBarBottom = shellAppBar.paddingBottom
        val baseAppBarStart = shellAppBar.paddingStart
        val baseAppBarEnd = shellAppBar.paddingEnd
        val baseNavTop = bottomNavigation.paddingTop
        val baseNavBottom = bottomNavigation.paddingBottom
        val baseNavStart = bottomNavigation.paddingStart
        val baseNavEnd = bottomNavigation.paddingEnd
        ViewCompat.setOnApplyWindowInsetsListener(shellRoot) { _, insets ->
            val statusBarTopInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navigationBarBottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            shellAppBar.setPaddingRelative(
                baseAppBarStart,
                ShellInsets.appBarTopPadding(baseAppBarTop, statusBarTopInset),
                baseAppBarEnd,
                baseAppBarBottom,
            )
            bottomNavigation.setPaddingRelative(
                baseNavStart,
                baseNavTop,
                baseNavEnd,
                ShellInsets.bottomNavigationBottomPadding(baseNavBottom, navigationBarBottomInset),
            )
            insets
        }
    }

    private fun wireListeners() {
        createFarmButton.setOnClickListener { createFarm() }
        changeCreateFarmCurrencyButton.setOnClickListener {
            showCurrencyChooser(createFarmCurrencyCode) { code ->
                createFarmCurrencyCode = code
                createFarmCurrencyText.text = FarmCurrencies.label(code, presentationLocale)
            }
        }
        addEntryButton.setOnClickListener { addEntry() }
        exportBackupButton.setOnClickListener { exportBackup() }
        shareBackupButton.setOnClickListener { shareBackup() }
        importBackupButton.setOnClickListener { importBackup() }
        shellTitle.setOnClickListener { showFarmSwitcherDialog() }
        shellFarmSwitchIcon.setOnClickListener { showFarmSwitcherDialog() }
        todayReconcileButton.setOnClickListener { showProductionAllocationDialog() }
        todayViewReceivablesButton.setOnClickListener {
            setKhataFilter(KhataFilter.TO_RECEIVE)
            navigateTo(Destination.KHATA)
        }
        todayViewPayablesButton.setOnClickListener {
            setKhataFilter(KhataFilter.TO_PAY)
            navigateTo(Destination.KHATA)
        }
        todayViewFarmWorkButton.setOnClickListener { navigateTo(Destination.FARM_WORK) }
        farmerOverviewMonthButton.setOnClickListener { showFarmerMonthDialog() }
        farmWorkRecordProductionButton.setOnClickListener { showProductionDialog() }
        farmWorkBuySupplyButton.setOnClickListener { showSupplierPurchaseDialog() }
        farmWorkProductionButton.setOnClickListener { showProductionDialog() }
        farmWorkAllocationButton.setOnClickListener { showProductionAllocationDialog() }
        farmWorkBoughtButton.setOnClickListener { showSupplierPurchaseDialog() }
        farmWorkUsedButton.setOnClickListener { showSupplyUsageDialog() }
        farmWorkRemainingButton.setOnClickListener { showSupplyStockDialog() }
        moreHisabButton.setOnClickListener { navigateTo(Destination.HISAB) }
        moreFarmsButton.setOnClickListener {
            managedFarmId = null
            navigateTo(Destination.FARMS)
        }
        moreSettingsButton.setOnClickListener {
            pendingSettingsScrollToSection = null
            navigateTo(Destination.SETTINGS)
        }
        moreBackupButton.setOnClickListener {
            pendingSettingsScrollToSection = settingsDataSection
            navigateTo(Destination.SETTINGS)
        }
        moreAboutButton.setOnClickListener { showAboutDialog() }

        khataSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                khataSearchQuery = s?.toString()?.trim().orEmpty()
                renderParties()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        khataFilterRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (!khataFilterSuppressed) {
                currentKhataFilter = when (checkedId) {
                    R.id.khataFilterToReceiveRadio -> KhataFilter.TO_RECEIVE
                    R.id.khataFilterToPayRadio -> KhataFilter.TO_PAY
                    else -> KhataFilter.ALL
                }
                renderParties()
            }
        }

        khataContextualReceiveButton.setOnClickListener {
            val partyId = khataPartyId ?: return@setOnClickListener
            showReceivedMoneyDialog(partyId)
        }

        khataContextualPayButton.setOnClickListener {
            val partyId = khataPartyId ?: return@setOnClickListener
            showSupplierPaymentDialog(partyId)
        }
        settingsExportBackupButton.setOnClickListener { exportBackup() }
        settingsShareBackupButton.setOnClickListener { shareBackup() }
        settingsImportBackupButton.setOnClickListener { importBackup() }
        settingsAboutUpdateButton.setOnClickListener { checkForPrivateAppUpdate() }
        settingsNotificationsActionButton.setOnClickListener { onNotificationsActionClicked() }
        notificationUpdatesOnRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.APP_UPDATES, true)
            }
        }
        notificationUpdatesOffRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.APP_UPDATES, false)
            }
        }
        notificationRemindersOnRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.BACKUP_REMINDERS, true)
            }
        }
        notificationRemindersOffRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.BACKUP_REMINDERS, false)
            }
        }
        notificationPaymentsOnRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.PAYMENT_REMINDERS, true)
            }
        }
        notificationPaymentsOffRadio.setOnCheckedChangeListener { _, isChecked ->
            if (!notificationSelectionSuppressed && isChecked) {
                notificationPreferences.setCategoryEnabled(NotificationCategory.PAYMENT_REMINDERS, false)
            }
        }
        addFarmButton.setOnClickListener { openAddFarmScreen() }
        farmDetailsRenameButton.setOnClickListener { showRenameFarmDialog() }
        farmDetailsChangeCurrencyButton.setOnClickListener { showManagedFarmCurrencyChooser() }
        farmDetailsSwitchButton.setOnClickListener { switchToManagedFarm() }
        farmDetailsResetButton.setOnClickListener { showResetFarmDataConfirmation() }
        farmDetailsDeleteButton.setOnClickListener { showDeleteFarmConfirmation() }
        addFarmChangeCurrencyButton.setOnClickListener {
            showCurrencyChooser(addFarmCurrencyCode) { code ->
                addFarmCurrencyCode = code
                addFarmCurrencyText.text = FarmCurrencies.label(code, presentationLocale)
            }
        }
        addFarmCreateButton.setOnClickListener { createFarmFromAddScreen() }
        settingsTextSizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser || textSizeChangeSuppressed) return
                onTextSizeSelected(AppTextSize.MIN_SP + progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        navTodayItem.setOnClickListener { navigateTo(Destination.TODAY) }
        navKhataItem.setOnClickListener { navigateTo(Destination.KHATA) }
        navRecordItem.setOnClickListener { showRecordSheet() }
        navFarmWorkItem.setOnClickListener { navigateTo(Destination.FARM_WORK) }
        navMoreItem.setOnClickListener { navigateTo(Destination.MORE) }
        shellMenuButton.setOnClickListener { showShellMenu() }
        calculateArithmeticButton.setOnClickListener { calculateArithmetic() }
        calculateProfitButton.setOnClickListener { calculateProfit() }
        calculateInterestButton.setOnClickListener { calculateInterest() }
        convertLandButton.setOnClickListener { convertLand() }
        convertGrainButton.setOnClickListener { convertGrain() }
        calculateSeedButton.setOnClickListener { calculateSeed() }
        calculateFertilizerButton.setOnClickListener { calculateFertilizer() }
        calculateFeedButton.setOnClickListener { calculateFeed() }
        calculateMilkButton.setOnClickListener { calculateMilk() }
        calculateCropYieldButton.setOnClickListener { calculateCropYield() }

        hisabPartySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (hisabSelectionSuppressed) return
                val selected = hisabPartyChoices.getOrNull(position)?.id ?: return
                if (selected != hisabSelectedPartyId) {
                    hisabSelectedPartyId = selected
                    renderHisabCalculator()
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
        hisabPeriodSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val preset = FarmOrdering.financialPeriodPresets.getOrNull(position) ?: return
                if (preset != hisabPeriodPreset) {
                    hisabPeriodPreset = preset
                    renderHisabCalculator()
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }

        addPartyButton.setOnClickListener {
            confirmDiscardTradeIfNeeded {
                confirmDiscardSettlementIfNeeded { openPartyEditor(null) }
            }
        }
        savePartyButton.setOnClickListener { saveParty() }
        cancelPartyButton.setOnClickListener { closePartyEditor() }
        deletePartyButton.setOnClickListener { confirmDeleteParty() }
        closeKhataButton.setOnClickListener { closePartyKhata() }
        khataEditPartyButton.setOnClickListener {
            val partyId = khataPartyId ?: return@setOnClickListener
            partyKhataContainer.visibility = View.GONE
            openPartyEditor(partyId)
        }
        khataShareButton.setOnClickListener {
            sharePartyKhata()
        }
        seasonSummaryButton.setOnClickListener {
            showSeasonSummaryDialog()
        }
        khataNewSaleButton.setOnClickListener {
            val partyId = khataPartyId ?: return@setOnClickListener
            confirmDiscardSettlementIfNeeded {
                partyKhataContainer.visibility = View.GONE
                openTradeEditorForNew(TradeType.SALE, preselectedPartyId = partyId)
            }
        }
        khataNewPurchaseButton.setOnClickListener {
            val partyId = khataPartyId ?: return@setOnClickListener
            confirmDiscardSettlementIfNeeded {
                partyKhataContainer.visibility = View.GONE
                openTradeEditorForNew(TradeType.PURCHASE, preselectedPartyId = partyId)
            }
        }

        newSaleButton.setOnClickListener { openTradeEditorForNew(TradeType.SALE) }
        newPurchaseButton.setOnClickListener { openTradeEditorForNew(TradeType.PURCHASE) }
        overviewPeriodSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val preset = FarmOrdering.financialPeriodPresets.getOrNull(position)
                if (preset != null && preset != overviewPeriodPreset) {
                    overviewPeriodPreset = preset
                    renderFinancialOverview()
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
        saveTradeButton.setOnClickListener { saveTrade() }
        cancelTradeButton.setOnClickListener { cancelTradeEditing() }
        deleteTradeButton.setOnClickListener { confirmDeleteTrade() }
        tradeActivitySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                onTradeActivityChanged()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
        changeTradeDateTimeButton.setOnClickListener { showTradeDateTimePickers() }
        tradeDueDateButton.setOnClickListener {
            val state = tradeEditorState ?: return@setOnClickListener
            showRecordDateTimePicker(state.dueAt ?: OffsetDateTime.now(deviceZone)) { picked ->
                tradeEditorState = state.copy(dueAt = picked)
                updateTradeDueDisplay()
            }
        }
        tradeDueDateButton.setOnLongClickListener {
            val state = tradeEditorState ?: return@setOnLongClickListener false
            if (state.dueAt == null) {
                false
            } else {
                tradeEditorState = state.copy(dueAt = null)
                updateTradeDueDisplay()
                true
            }
        }
        tradePhotoButton.setOnClickListener {
            val state = tradeEditorState ?: return@setOnClickListener
            val farmId = currentFarmId ?: return@setOnClickListener
            launchPhotoCapture { captured ->
                if (captured == null) {
                    showToast(R.string.photo_capture_failed)
                } else if (state.mode == TradeEditorMode.EDIT && state.tradeId != null) {
                    deleteTradePhotoFile(service.trade(farmId, state.tradeId)?.photoRef)
                    attachCapturedPhoto(captured, farmId, state.tradeId)
                    updateTradePhotoButtons()
                } else {
                    tradeEditorPendingPhoto?.delete()
                    tradeEditorPendingPhoto = captured
                    updateTradePhotoButtons()
                }
            }
        }
        tradePhotoViewButton.setOnClickListener {
            val state = tradeEditorState ?: return@setOnClickListener
            val farmId = currentFarmId ?: return@setOnClickListener
            val tradeId = state.tradeId ?: return@setOnClickListener
            val ref = service.trade(farmId, tradeId)?.photoRef ?: return@setOnClickListener
            val file = File(File(filesDir, "photos"), ref)
            if (!file.exists()) {
                showToast(R.string.photo_capture_failed)
                return@setOnClickListener
            }
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching { startActivity(intent) }.onFailure { showToast(R.string.photo_open_failed) }
        }
        tradePhotoRemoveButton.setOnClickListener {
            val state = tradeEditorState ?: return@setOnClickListener
            val farmId = currentFarmId ?: return@setOnClickListener
            val tradeId = state.tradeId ?: return@setOnClickListener
            val ref = service.trade(farmId, tradeId)?.photoRef
            service.setTradePhoto(farmId, tradeId, null)
            deleteTradePhotoFile(ref)
            updateTradePhotoButtons()
        }
        tradeStatusPaidRadio.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) onTradePaymentStatusChanged(PaymentStatus.PAID)
        }
        tradeStatusPartialRadio.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) onTradePaymentStatusChanged(PaymentStatus.PARTIAL)
        }
        tradeStatusUnpaidRadio.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) onTradePaymentStatusChanged(PaymentStatus.UNPAID)
        }
        managePaymentsButton.setOnClickListener { openPaymentsForTradeBeingEdited() }
        addSettlementButton.setOnClickListener { newSettlementForm() }
        doneSettlementsButton.setOnClickListener { closeSettlementEditor() }
        saveSettlementButton.setOnClickListener { saveSettlement() }
        cancelSettlementFormButton.setOnClickListener { cancelSettlementEditing() }
        deleteSettlementButton.setOnClickListener { confirmDeleteSettlement() }
        changeSettlementDateTimeButton.setOnClickListener { showSettlementDateTimePickers() }

        val languageRadios = listOf(
            languageFollowDeviceRadio to AppLanguage.FOLLOW_DEVICE,
            languageEnglishRadio to AppLanguage.ENGLISH,
            languageNepaliRadio to AppLanguage.NEPALI
        )
        languageRadios.forEach { (radio, language) ->
            radio.setOnClickListener {
                if (!languageCheckSuppressed) onLanguageSelected(language)
            }
        }

        val calendarRadios = listOf(
            calendarBothRadio to DateCalendarDisplay.BOTH,
            calendarBsPrimaryRadio to DateCalendarDisplay.BS_PRIMARY,
            calendarGregorianOnlyRadio to DateCalendarDisplay.GREGORIAN_ONLY,
        )
        calendarRadios.forEach { (radio, display) ->
            radio.setOnClickListener {
                if (!calendarCheckSuppressed) onCalendarDisplaySelected(display)
            }
        }

        val currencyDisplayRadios = listOf(
            currencyDisplayOnRadio to true,
            currencyDisplayOffRadio to false
        )
        currencyDisplayRadios.forEach { (radio, on) ->
            radio.setOnClickListener {
                if (!appearanceSelectionSuppressed) onCurrencyDisplaySelected(on)
            }
        }

        val numberGroupingRadios = listOf(
            numberGroupingOnRadio to true,
            numberGroupingOffRadio to false
        )
        numberGroupingRadios.forEach { (radio, on) ->
            radio.setOnClickListener {
                if (!appearanceSelectionSuppressed) onNumberGroupingSelected(on)
            }
        }

        val appearanceModeRadios = listOf(
            appearanceModeFollowSystemRadio to AppearanceMode.FOLLOW_SYSTEM,
            appearanceModeLightRadio to AppearanceMode.LIGHT,
            appearanceModeDarkRadio to AppearanceMode.DARK
        )
        appearanceModeRadios.forEach { (radio, mode) ->
            radio.setOnClickListener {
                if (!appearanceSelectionSuppressed) onAppearanceModeSelected(mode)
            }
        }

        transactionTypeIncomeRadio.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) onTransactionTypeChanged(TransactionType.INCOME)
        }
        transactionTypeExpenseRadio.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) onTransactionTypeChanged(TransactionType.EXPENSE)
        }
        saveTransactionButton.setOnClickListener { saveTransaction() }
        cancelTransactionButton.setOnClickListener { cancelEditing() }
        deleteTransactionButton.setOnClickListener { deleteTransaction() }
        changeDateTimeButton.setOnClickListener { showDateTimePickers() }
        farmToolsToggleButton.setOnClickListener { toggleFarmTools() }
        createFarmChooseActivitiesButton.setOnClickListener {
            showFarmActivitiesChooser(createFarmActivities) {
                createFarmActivities = it
                createFarmActivitiesText.text = activitySummaryText(createFarmActivities)
            }
        }
        addFarmChooseActivitiesButton.setOnClickListener {
            showFarmActivitiesChooser(addFarmActivities) {
                addFarmActivities = it
                addFarmActivitiesText.text = activitySummaryText(addFarmActivities)
            }
        }
        farmDetailsChangeActivitiesButton.setOnClickListener { showManagedFarmActivitiesChooser() }
        transactionActivitySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                onTransactionActivityChanged()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
    }

    // --- Shell navigation ---------------------------------------------------

    private fun navigateTo(destination: Destination) {
        if (destination == currentDestination) {
            render()
            scrollSettingsToPendingSection()
            return
        }
        confirmDiscardIfNeeded {
            confirmDiscardSettlementIfNeeded {
                confirmDiscardTradeIfNeeded {
                    confirmDiscardPartyIfNeeded { showDestination(destination) }
                }
            }
        }
    }

    private fun showDestination(destination: Destination) {
        currentDestination = destination
        if (destination != Destination.KHATA) {
            if (khataPartyId != null) closePartyKhata()
            if (editingPartyId != null) setPartyEditorVisible(false)
        }
        if (destination in setOf(Destination.TODAY, Destination.KHATA, Destination.FARM_WORK, Destination.MORE)) {
            lastPrimaryDestination = destination
        }
        scrollView.visibility = if (destination == Destination.TODAY) View.VISIBLE else View.GONE
        hisabKitabScreen.visibility = if (destination == Destination.KHATA) View.VISIBLE else View.GONE
        farmWorkScreen.visibility = if (destination == Destination.FARM_WORK) View.VISIBLE else View.GONE
        moreScreen.visibility = if (destination == Destination.MORE) View.VISIBLE else View.GONE
        hisabScreen.visibility = if (destination == Destination.HISAB) View.VISIBLE else View.GONE
        settingsScreen.visibility = if (destination == Destination.SETTINGS) View.VISIBLE else View.GONE
        farmsScreen.visibility = if (destination == Destination.FARMS) View.VISIBLE else View.GONE
        farmDetailsScreen.visibility = if (destination == Destination.FARM_DETAILS) View.VISIBLE else View.GONE
        addFarmScreen.visibility = if (destination == Destination.ADD_FARM) View.VISIBLE else View.GONE
        updateShellTitle()
        updateShellNavigationState()
        if (destination == Destination.SETTINGS) renderSettings()
        if (destination == Destination.KHATA) renderHisabKitab()
        if (destination == Destination.FARM_WORK) renderFarmWork()
        if (destination == Destination.HISAB) renderHisabCalculator()
        if (destination == Destination.FARMS) renderFarmsList()
        if (destination == Destination.FARM_DETAILS) renderFarmDetails()
        if (destination == Destination.ADD_FARM) renderAddFarmScreen()
        applyAppTextSize()
        scrollSettingsToPendingSection()
    }

    private fun scrollSettingsToPendingSection() {
        val target = pendingSettingsScrollToSection ?: return
        pendingSettingsScrollToSection = null
        settingsScreen.post { settingsScreen.smoothScrollTo(0, target.top) }
    }

    private fun showShellMenu() {
        PopupMenu(this, shellMenuButton).apply {
            inflate(R.menu.menu_shell_overflow)
            applyMenuTextScale(menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menuSettings -> {
                        pendingSettingsScrollToSection = null
                        navigateTo(Destination.SETTINGS)
                        true
                    }
                    R.id.menuBackupRestore -> {
                        pendingSettingsScrollToSection = settingsDataSection
                        navigateTo(Destination.SETTINGS)
                        true
                    }
                    R.id.menuFarms -> {
                        managedFarmId = null
                        navigateTo(Destination.FARMS)
                        true
                    }
                    R.id.menuAbout -> {
                        showAboutDialog()
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    private fun applyMenuTextScale(menu: android.view.Menu) {
        val scale = textSizePreferences.load().toFloat() / AppTextSize.BASE_SP
        for (index in 0 until menu.size()) {
            val item = menu.getItem(index)
            val title = item.title ?: continue
            item.title = SpannableString(title).also {
                it.setSpan(RelativeSizeSpan(scale), 0, it.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun updateShellNavigationState() {
        navTodayItem.isSelected = currentDestination == Destination.TODAY
        navKhataItem.isSelected = currentDestination == Destination.KHATA
        navRecordItem.isSelected = false
        navFarmWorkItem.isSelected = currentDestination == Destination.FARM_WORK
        navMoreItem.isSelected = currentDestination == Destination.MORE
    }

    private fun showRecordSheet() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.record_action_sheet)
        dialog.window?.apply {
            setGravity(Gravity.BOTTOM)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        dialog.findViewById<Button>(R.id.recordSheetProductionButton).setOnClickListener {
            dialog.dismiss()
            showProductionDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetSellButton).setOnClickListener {
            dialog.dismiss()
            showQuickSaleDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetReceivedMoneyButton).setOnClickListener {
            dialog.dismiss()
            showReceivedMoneyDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetBoughtButton).setOnClickListener {
            dialog.dismiss()
            showSupplierPurchaseDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetUsedButton).setOnClickListener {
            dialog.dismiss()
            showSupplyUsageDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetOtherIncomeButton).setOnClickListener {
            dialog.dismiss()
            confirmDiscardIfNeeded {
                openEditorForNew(
                    TransactionType.INCOME,
                    R.string.transaction_editor_new_other_income,
                    TransactionCategory.OTHER_INCOME
                )
            }
        }
        dialog.findViewById<Button>(R.id.recordSheetOtherExpenseButton).setOnClickListener {
            dialog.dismiss()
            confirmDiscardIfNeeded {
                openEditorForNew(
                    TransactionType.EXPENSE,
                    R.string.transaction_editor_new_other_expense,
                    TransactionCategory.OTHER_EXPENSE
                )
            }
        }
        dialog.findViewById<Button>(R.id.recordSheetPaidMoneyButton).setOnClickListener {
            dialog.dismiss()
            showSupplierPaymentDialog()
        }
        dialog.findViewById<Button>(R.id.recordSheetCancelButton).setOnClickListener { dialog.dismiss() }
        dialog.show()
        val scale = textSizePreferences.load().toFloat() / AppTextSize.BASE_SP
        dialog.window?.decorView?.let { applyTextScale(it, scale) }
    }

    private fun calculateArithmetic() {
        val first = calculatorValue(arithmeticFirstInput, allowNegative = true) ?: return
        val second = calculatorValue(arithmeticSecondInput, allowNegative = true) ?: return
        val operation = ArithmeticOperation.values().getOrNull(arithmeticOperationSpinner.selectedItemPosition)
            ?: return
        if (operation == ArithmeticOperation.DIVIDE && second.signum() == 0) {
            arithmeticSecondInput.error = string(R.string.calculator_divide_zero_error)
            return
        }
        val result = KisanCalculators.arithmetic(first, second, operation)
        showCalculatorResult(
            arithmeticResultText,
            string(R.string.result_format, formatCalculatorValue(result))
        )
    }

    private fun calculateProfit() {
        val cost = calculatorValue(profitCostInput) ?: return
        val revenue = calculatorValue(profitRevenueInput) ?: return
        val result = KisanCalculators.profit(cost, revenue)
        val label = when (result.amount.signum()) {
            1 -> string(R.string.profit_label)
            -1 -> string(R.string.loss_label)
            else -> string(R.string.no_profit_loss_label)
        }
        showCalculatorResult(
            profitResultText,
            string(
                R.string.profit_result_format,
                label,
                formatCalculatorValue(result.amount.abs()),
                formatCalculatorPercent(result.marginPercent),
                formatCalculatorPercent(result.markupPercent)
            )
        )
    }

    private fun calculateInterest() {
        val principal = calculatorValue(interestPrincipalInput) ?: return
        val rate = calculatorValue(interestRateInput) ?: return
        val months = calculatorValue(interestMonthsInput) ?: return
        val result = KisanCalculators.simpleInterest(principal, rate, months)
        showCalculatorResult(
            interestResultText,
            string(
                R.string.interest_result_format,
                formatCalculatorValue(result.interest),
                formatCalculatorValue(result.total)
            )
        )
    }

    private fun convertLand() {
        val value = calculatorValue(landValueInput) ?: return
        val units = LandUnit.values()
        val from = units.getOrNull(landFromUnitSpinner.selectedItemPosition) ?: return
        val to = units.getOrNull(landToUnitSpinner.selectedItemPosition) ?: return
        val result = KisanCalculators.convertLand(value, from, to)
        showCalculatorResult(
            landResultText,
            string(
                R.string.land_result_format,
                formatCalculatorValue(value),
                FarmLabels.landUnit(this, from),
                formatCalculatorValue(result),
                FarmLabels.landUnit(this, to)
            )
        )
    }

    private fun convertGrain() {
        val value = calculatorValue(grainValueInput) ?: return
        val units = TraditionalGrainUnit.values()
        val from = units.getOrNull(grainFromUnitSpinner.selectedItemPosition) ?: return
        val to = units.getOrNull(grainToUnitSpinner.selectedItemPosition) ?: return
        val result = KisanCalculators.convertGrain(value, from, to)
        showCalculatorResult(
            grainResultText,
            string(
                R.string.grain_result_format,
                formatCalculatorValue(value),
                FarmLabels.grainUnit(this, from),
                formatCalculatorValue(result),
                FarmLabels.grainUnit(this, to)
            )
        )
    }

    private fun calculateSeed() {
        val area = calculatorValue(seedAreaInput) ?: return
        val rate = calculatorValue(seedRateInput) ?: return
        val price = calculatorValue(seedPriceInput) ?: return
        LandUnit.values().getOrNull(seedLandUnitSpinner.selectedItemPosition) ?: return
        val result = KisanCalculators.seedQuantityAndCost(area, rate, price)
        showCalculatorResult(
            seedResultText,
            string(
                R.string.seed_result_format,
                formatCalculatorValue(result.quantityKg),
                formatCalculatorValue(result.totalCost)
            )
        )
    }

    private fun calculateFertilizer() {
        val area = calculatorValue(fertilizerAreaInput) ?: return
        val rate = calculatorValue(fertilizerRateInput) ?: return
        val price = calculatorValue(fertilizerPriceInput) ?: return
        LandUnit.values().getOrNull(fertilizerLandUnitSpinner.selectedItemPosition) ?: return
        val result = KisanCalculators.fertilizerQuantityAndCost(area, rate, price)
        showCalculatorResult(
            fertilizerResultText,
            string(
                R.string.fertilizer_result_format,
                formatCalculatorValue(result.quantityKg),
                formatCalculatorValue(result.totalCost)
            )
        )
    }

    private fun calculateFeed() {
        feedAnimalCountInput.error = null
        val animalCount = decimalValueFormatter.parseNonNegativeWhole(
            presentationLocale,
            feedAnimalCountInput.text.toString()
        )
        if (animalCount == null) {
            feedAnimalCountInput.error = string(R.string.calculator_input_error)
            feedAnimalCountInput.requestFocus()
            return
        }
        val rate = calculatorValue(feedKgPerAnimalInput) ?: return
        val days = calculatorValue(feedDaysInput) ?: return
        val price = calculatorValue(feedPriceInput) ?: return
        val result = KisanCalculators.feedRequirementAndCost(animalCount, rate, days, price)
        showCalculatorResult(
            feedResultText,
            string(
                R.string.feed_result_format,
                formatCalculatorValue(result.totalKg),
                formatCalculatorValue(result.totalCost)
            )
        )
    }

    private fun calculateMilk() {
        milkAnimalCountInput.error = null
        val animalCount = decimalValueFormatter.parseNonNegativeWhole(
            presentationLocale,
            milkAnimalCountInput.text.toString()
        )
        if (animalCount == null) {
            milkAnimalCountInput.error = string(R.string.calculator_input_error)
            milkAnimalCountInput.requestFocus()
            return
        }
        val rate = calculatorValue(milkLitresPerAnimalInput) ?: return
        val days = calculatorValue(milkDaysInput) ?: return
        val price = calculatorValue(milkPriceInput) ?: return
        val result = KisanCalculators.milkProductionAndRevenue(animalCount, rate, days, price)
        showCalculatorResult(
            milkResultText,
            string(
                R.string.milk_result_format,
                formatCalculatorValue(result.totalLitres),
                formatCalculatorValue(result.revenue)
            )
        )
    }

    private fun calculateCropYield() {
        val area = calculatorValue(cropYieldAreaInput) ?: return
        val rate = calculatorValue(cropYieldRateInput) ?: return
        val price = calculatorValue(cropYieldPriceInput) ?: return
        LandUnit.values().getOrNull(cropYieldLandUnitSpinner.selectedItemPosition) ?: return
        val result = KisanCalculators.cropYieldAndRevenue(area, rate, price)
        showCalculatorResult(
            cropYieldResultText,
            string(
                R.string.crop_yield_result_format,
                formatCalculatorValue(result.totalKg),
                formatCalculatorValue(result.revenue)
            )
        )
    }

    private fun renderFarmPlanning() {
        farmPlanningSelectionSuppressed = true
        farmPlanningCalculatorSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            farmPlanningCalculatorChoices().map { FarmLabels.farmPlanningCalculator(this, it) }
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        farmPlanningCalculatorSpinner.setSelection(farmPlanningCalculatorChoices().indexOf(farmPlanningCalculator).coerceAtLeast(0))
        farmPlanningSelectionSuppressed = false

        seedCalculatorContainer.visibility = if (farmPlanningCalculator == FarmPlanningCalculator.SEED) View.VISIBLE else View.GONE
        fertilizerCalculatorContainer.visibility = if (farmPlanningCalculator == FarmPlanningCalculator.FERTILIZER) View.VISIBLE else View.GONE
        feedCalculatorContainer.visibility = if (farmPlanningCalculator == FarmPlanningCalculator.FEED) View.VISIBLE else View.GONE
        milkCalculatorContainer.visibility = if (farmPlanningCalculator == FarmPlanningCalculator.MILK) View.VISIBLE else View.GONE
        cropYieldCalculatorContainer.visibility = if (farmPlanningCalculator == FarmPlanningCalculator.CROP_YIELD) View.VISIBLE else View.GONE

    }

    private fun calculatorValue(input: EditText, allowNegative: Boolean = false): BigDecimal? {
        input.error = null
        val value = decimalValueFormatter.parse(presentationLocale, input.text.toString())
        if (value == null || (!allowNegative && value.signum() < 0)) {
            input.error = string(
                if (allowNegative) R.string.calculator_number_error else R.string.calculator_input_error
            )
            input.requestFocus()
            return null
        }
        return value
    }

    private fun formatCalculatorValue(value: BigDecimal): String =
        decimalValueFormatter.format(
            presentationLocale,
            value,
            grouping = appearancePreferences.numberGroupingOn()
        )

    private fun formatCalculatorPercent(value: BigDecimal?): String = value?.let {
        string(R.string.percent_value_format, formatCalculatorValue(it))
    } ?: string(R.string.not_available_short)

    private fun showCalculatorResult(target: TextView, result: String) {
        target.text = result
        target.visibility = View.VISIBLE
    }

    private fun renderHisabCalculator() {
        renderFarmPlanning()
        val farmId = currentFarmId
        if (farmId == null) {
            hisabNoFarmText.visibility = View.VISIBLE
            hisabNoPartiesText.visibility = View.GONE
            hisabCalculatorContainer.visibility = View.GONE
            return
        }

        val parties = service.parties(farmId)
            .filter { it.role != PartyRole.OTHER }
            .sortedWith(compareBy<Party> { it.name.lowercase(presentationLocale) }.thenBy { it.id })
        if (parties.isEmpty()) {
            hisabPartyChoices = emptyList()
            hisabSelectedPartyId = null
            hisabNoFarmText.visibility = View.GONE
            hisabNoPartiesText.visibility = View.VISIBLE
            hisabCalculatorContainer.visibility = View.GONE
            return
        }

        hisabNoFarmText.visibility = View.GONE
        hisabNoPartiesText.visibility = View.GONE
        hisabCalculatorContainer.visibility = View.VISIBLE
        hisabPartyChoices = parties
        val selectedParty = parties.firstOrNull { it.id == hisabSelectedPartyId } ?: parties.first()
        hisabSelectedPartyId = selectedParty.id

        hisabSelectionSuppressed = true
        hisabPartySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            parties.map { it.name }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        hisabPartySpinner.setSelection(parties.indexOfFirst { it.id == selectedParty.id })
        hisabSelectionSuppressed = false

        val result = try {
            service.partyHisab(
                farmId = farmId,
                partyId = selectedParty.id,
                preset = hisabPeriodPreset,
                now = OffsetDateTime.now(deviceZone),
                zone = deviceZone
            )
        } catch (exception: RuntimeException) {
            showUnexpectedFailure(exception, "render party hisab")
            return
        }

        val currency = currentFarmCurrency()
        val activity = result.activity
        val position = result.position
        val hasActivity = activity.salesMinor > 0L || activity.purchasesMinor > 0L ||
            activity.paymentsReceivedMinor > 0L || activity.paymentsMadeMinor > 0L
        val hasPosition = position.toReceiveMinor > 0L || position.toPayMinor > 0L

        hisabPartyRoleText.text = string(
            R.string.hisab_party_role_format,
            FarmLabels.partyRole(this, result.party.role)
        )
        hisabSalesText.text = string(R.string.overview_sales_format, formatMoney(currency, activity.salesMinor))
        hisabPurchasesText.text = string(
            R.string.overview_purchases_format,
            formatMoney(currency, activity.purchasesMinor)
        )
        hisabPaymentsReceivedText.text = string(
            R.string.overview_payments_received_format,
            formatMoney(currency, activity.paymentsReceivedMinor)
        )
        hisabPaymentsMadeText.text = string(
            R.string.overview_payments_made_format,
            formatMoney(currency, activity.paymentsMadeMinor)
        )
        hisabSalesText.visibility = if (hasActivity) View.VISIBLE else View.GONE
        hisabPurchasesText.visibility = if (hasActivity) View.VISIBLE else View.GONE
        hisabPaymentsReceivedText.visibility = if (hasActivity) View.VISIBLE else View.GONE
        hisabPaymentsMadeText.visibility = if (hasActivity) View.VISIBLE else View.GONE
        hisabActivityEmptyText.visibility = if (hasActivity) View.GONE else View.VISIBLE

        hisabPositionAsOfText.text = string(
            R.string.overview_position_as_of_format,
            timePresentation.displayDateTime(
                presentationLocale,
                deviceZone,
                result.period.endExclusive.minusNanos(1)
            )
        )
        hisabToReceiveText.text = string(
            R.string.to_receive_summary_format,
            formatMoney(currency, position.toReceiveMinor)
        )
        hisabToPayText.text = string(
            R.string.to_pay_summary_format,
            formatMoney(currency, position.toPayMinor)
        )
        hisabNetText.text = string(
            R.string.net_position_format,
            formatMoney(currency, position.netMinor)
        )
        hisabPositionAsOfText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        hisabToReceiveText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        hisabToPayText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        hisabNetText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        hisabPositionEmptyText.visibility = if (hasPosition) View.GONE else View.VISIBLE
    }

    private fun updateShellTitle() {
        val isToday = currentDestination == Destination.TODAY
        val hasFarm = currentFarmId != null
        shellFarmSwitchIcon.visibility = if (isToday && hasFarm) View.VISIBLE else View.GONE
        shellFarmSwitchIcon.isClickable = isToday && hasFarm
        shellFarmSwitchIcon.isFocusable = isToday && hasFarm
        shellTitle.isClickable = isToday && hasFarm
        shellTitle.isFocusable = isToday && hasFarm

        shellTitle.text = when (currentDestination) {
            Destination.TODAY -> {
                val farm = currentFarmId?.let { service.loadFarm(it) }
                farm?.name ?: string(R.string.app_name)
            }
            Destination.KHATA -> string(R.string.nav_khata)
            Destination.FARM_WORK -> string(R.string.nav_farm_work)
            Destination.MORE -> string(R.string.nav_more)
            Destination.HISAB -> string(R.string.nav_hisab)
            Destination.SETTINGS -> string(R.string.nav_settings)
            Destination.FARMS -> string(R.string.farms_page_title)
            Destination.FARM_DETAILS -> string(R.string.farm_details_page_title)
            Destination.ADD_FARM -> string(R.string.add_farm_page_title)
        }
    }

    private fun showFarmSwitcherDialog() {
        val persisted = service.farmIds()
        val owned = localUserService.ownedFarmIds()
        val visibleIds = FarmManagement.visibleFarmIds(persisted, owned)
        val activeId = currentFarmId ?: service.currentFarmId()
        val farms = visibleIds.mapNotNull { service.loadFarm(it) }
        val farmItems = farms.map { farm ->
            val activeSuffix = if (farm.id == activeId) "  ·  " + string(R.string.farm_switcher_active_badge) else ""
            "${farm.name} (${farm.currencyCode})$activeSuffix"
        }.toTypedArray()

        val activeIndex = farms.indexOfFirst { it.id == activeId }
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.farm_switcher_dialog_title)
            .setSingleChoiceItems(farmItems, activeIndex) { d, which ->
                val selectedFarm = farms.getOrNull(which)
                d.dismiss()
                if (selectedFarm != null && selectedFarm.id != activeId) {
                    switchToFarm(selectedFarm.id)
                }
            }
            .setPositiveButton(R.string.farm_switcher_manage_farms) { _, _ ->
                managedFarmId = null
                navigateTo(Destination.FARMS)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun switchToFarm(farmId: String) {
        if (!requireMutationsAllowed()) return
        try {
            service.setCurrentFarmId(farmId)
            currentFarmId = farmId
            managedFarmId = farmId
            khataPartyId = null
            editingPartyId = null
            tradeEditorState = null
            settlementEditorState = null
            render()
            showToast(R.string.toast_farm_switched)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "switch farm failed")
        }
    }

    // --- Hisab-Kitab: trades ------------------------------------------------

    private fun renderHisabKitab() {
        if (khataPartyId != null) {
            refreshKhataView()
        } else {
            currentFarmId?.let { service.ensurePredefinedItems(it) }
            updateHisabKitabChromeVisibility(false)
            renderHisabSummary()
            renderFinancialOverview()
            renderTrades()
            renderParties()
        }
    }

    private fun renderHisabSummary() {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        if (farm == null) {
            hisabSummaryContainer.visibility = View.GONE
            return
        }
        hisabSummaryContainer.visibility = View.VISIBLE
        val currency = farm.currencyCode
        val toReceive = farm.parties.fold(0L) { acc, party ->
            Math.addExact(acc, farm.partyLedgerSummary(party.id).toReceiveMinor)
        }
        val toPay = farm.parties.fold(0L) { acc, party ->
            Math.addExact(acc, farm.partyLedgerSummary(party.id).toPayMinor)
        }
        toReceiveText.text = formatMoney(currency, toReceive)
        toPayText.text = formatMoney(currency, toPay)
    }

    private fun renderFinancialOverview() {
        val farmId = currentFarmId
        if (farmId == null) {
            financialOverviewContainer.visibility = View.GONE
            return
        }
        financialOverviewContainer.visibility = View.VISIBLE
        val overview = try {
            service.farmFinancialOverview(farmId, overviewPeriodPreset, OffsetDateTime.now(deviceZone), deviceZone)
        } catch (exception: ArithmeticException) {
            Log.e(LOG_TAG, "financial overview overflow", exception)
            showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
            return
        }
        val currency = currentFarmCurrency()
        val cash = overview.cashTotals
        val trade = overview.tradeTotals
        val position = overview.currentPosition
        val hasCash = cash.incomeMinor > 0 || cash.expenseMinor > 0
        val hasTrade = trade.grossSalesMinor > 0 || trade.grossPurchasesMinor > 0 ||
            trade.paymentsReceivedMinor > 0 || trade.paymentsMadeMinor > 0
        val hasPosition = position.receivableMinor > 0 || position.payableMinor > 0

        overviewCashIncomeText.text = string(R.string.overview_income_format, formatMoney(currency, cash.incomeMinor))
        overviewCashExpenseText.text = string(R.string.overview_expenses_format, formatMoney(currency, cash.expenseMinor))
        overviewCashNetText.text = string(R.string.overview_cash_net_format, formatMoney(currency, cash.netMinor))
        overviewCashIncomeText.visibility = if (hasCash) View.VISIBLE else View.GONE
        overviewCashExpenseText.visibility = if (hasCash) View.VISIBLE else View.GONE
        overviewCashNetText.visibility = if (hasCash) View.VISIBLE else View.GONE

        overviewSalesText.text = string(R.string.overview_sales_format, formatMoney(currency, trade.grossSalesMinor))
        overviewPurchasesText.text = string(R.string.overview_purchases_format, formatMoney(currency, trade.grossPurchasesMinor))
        overviewPaymentsReceivedText.text = string(
            R.string.overview_payments_received_format, formatMoney(currency, trade.paymentsReceivedMinor)
        )
        overviewPaymentsMadeText.text = string(R.string.overview_payments_made_format, formatMoney(currency, trade.paymentsMadeMinor))
        overviewSalesText.visibility = if (hasTrade) View.VISIBLE else View.GONE
        overviewPurchasesText.visibility = if (hasTrade) View.VISIBLE else View.GONE
        overviewPaymentsReceivedText.visibility = if (hasTrade) View.VISIBLE else View.GONE
        overviewPaymentsMadeText.visibility = if (hasTrade) View.VISIBLE else View.GONE

        // The position counts facts strictly before endExclusive; show the last
        // *included* instant so "As of" never presents the excluded boundary as
        // included. MEDIUM format drops sub-seconds, so this reads as the final
        // second of the period (e.g. "…11:59:59 PM" for a month boundary).
        overviewPositionAsOfText.text = string(
            R.string.overview_position_as_of_format,
            timePresentation.displayDateTime(
                presentationLocale,
                deviceZone,
                overview.period.endExclusive.minusNanos(1)
            )
        )
        overviewReceivableText.text = string(
            R.string.overview_receivable_format, formatMoney(currency, position.receivableMinor)
        )
        overviewPayableText.text = string(R.string.overview_payable_format, formatMoney(currency, position.payableMinor))
        overviewNetPositionText.text = string(R.string.net_position_format, formatMoney(currency, position.netMinor))
        overviewPositionAsOfText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        overviewReceivableText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        overviewPayableText.visibility = if (hasPosition) View.VISIBLE else View.GONE
        overviewNetPositionText.visibility = if (hasPosition) View.VISIBLE else View.GONE

        overviewTrendContainer.removeAllViews()
        val rows = overview.monthlyTrend
        overviewTrendEmptyText.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        overviewTrendContainer.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
        if (rows.isEmpty()) return
        rows.forEach { row ->
            val line = TextView(this)
            val monthLabel = YearMonth.of(row.year, row.month)
                .atDay(1)
                .format(DateTimeFormatter.ofPattern("MMM yyyy").withLocale(presentationLocale))
            line.text = string(
                R.string.trend_row_format,
                monthLabel,
                formatMoney(currency, row.cashIncomeMinor),
                formatMoney(currency, row.cashExpenseMinor),
                formatMoney(currency, row.salesMinor),
                formatMoney(currency, row.purchasesMinor),
                formatMoney(currency, row.paymentsReceivedMinor),
                formatMoney(currency, row.paymentsMadeMinor)
            )
            line.setPadding(0, dp(4), 0, dp(4))
            overviewTrendContainer.addView(line)
        }
    }

    private fun renderTrades() {
        val farmId = currentFarmId ?: run {
            tradesSectionLabel.visibility = View.GONE
            tradesEmptyText.visibility = View.VISIBLE
            tradesContainer.removeAllViews()
            return
        }
        val farm = service.loadFarm(farmId)
        val currency = farm?.currencyCode ?: FarmState.DEFAULT_CURRENCY_CODE
        val trades = service.trades(farmId)
        val settlements = farm?.settlements.orEmpty()
        tradesSectionLabel.visibility = if (trades.isEmpty()) View.GONE else View.VISIBLE
        tradesEmptyText.visibility = if (trades.isEmpty()) View.VISIBLE else View.GONE
        tradesContainer.removeAllViews()
        if (trades.isEmpty()) return
        val inflater = LayoutInflater.from(this)
        trades.forEach { trade ->
            val row = inflater.inflate(R.layout.item_trade_row, tradesContainer, false) as TextView
            row.setTag(trade.id)
            val summary = settlements.paymentSummaryFor(trade)
            val statusText = if (summary.status == PaymentStatus.PAID) {
                string(R.string.trade_row_paid)
            } else {
                string(R.string.trade_row_status_due_format, formatMoney(currency, summary.outstandingMinor))
            }
            row.text = if (trade.activity == null) {
                string(
                    R.string.trade_row_format,
                    FarmLabels.tradeType(this, trade.type),
                    displayTradeCounterparty(trade),
                    formatMoney(currency, trade.totalMinor),
                    string(R.string.trade_row_time_format, statusText, displayTradeTime(trade))
                )
            } else {
                "${activityDisplayName(trade.activity)} | " + string(
                    R.string.trade_row_format,
                    FarmLabels.tradeType(this, trade.type),
                    displayTradeCounterparty(trade),
                    formatMoney(currency, trade.totalMinor),
                    string(R.string.trade_row_time_format, statusText, displayTradeTime(trade))
                )
            }
            row.contentDescription = row.text
            row.setOnClickListener {
                confirmDiscardPartyIfNeeded { openTradeEditorForTrade(trade) }
            }
            tradesContainer.addView(row)
        }
    }

    private fun displayTradeCounterparty(trade: Trade): String {
        val partyId = trade.partyId ?: return string(if (trade.type == TradeType.SALE) R.string.cash_sale_label else R.string.cash_purchase_label)
        val farm = currentFarmId?.let { service.loadFarm(it) }
        val party = farm?.parties?.firstOrNull { it.id == partyId }
        return party?.name ?: string(if (trade.type == TradeType.SALE) R.string.cash_sale_label else R.string.cash_purchase_label)
    }

    private fun openTradeEditorForNew(type: TradeType, preselectedPartyId: String? = null) {
        confirmDiscardIfNeeded {
            confirmDiscardPartyIfNeeded {
                val state = TradeEditorState.create(
                    type = type,
                    occurredAt = OffsetDateTime.now(deviceZone)
                ).copy(partyId = preselectedPartyId)
                applyTradeEditorState(state, baseline = state)
            }
        }
    }

    private fun openTradeEditorForTrade(trade: Trade) {
        confirmDiscardIfNeeded {
            confirmDiscardPartyIfNeeded {
                val summary = currentFarmId?.let { service.tradePaymentSummary(it, trade) }
                val state = TradeEditorState(
                    mode = TradeEditorMode.EDIT,
                    tradeId = trade.id,
                    type = trade.type,
                    partyId = trade.partyId,
                    totalText = moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), trade.totalMinor),
                    paidStatus = summary?.status ?: PaymentStatus.UNPAID,
                    paidText = "",
                    description = trade.description,
                    occurredAt = trade.occurredAt,
                    activity = trade.activity,
                    dueAt = trade.dueAt,
                    interestRateText = formatInterestPercent(trade.interestAnnualRateBps)
                )
                applyTradeEditorState(state, baseline = state)
            }
        }
    }

    private fun applyTradeEditorState(state: TradeEditorState, baseline: TradeEditorState) {
        tradeEditorPendingPhoto?.delete()
        tradeEditorPendingPhoto = null
        tradeEditorState = state
        tradeEditorBaseline = baseline
        tradeParties = buildTradePartyChoices(state.type)
        refreshTradePartySpinner(state.type, state.partyId)
        refreshTradeActivityChoices(state.activity)
        tradeEditorTitle.text = string(tradeEditorTitleRes(state))
        tradeTotalInput.setText(state.totalText)
        syncTradeStatusListener = true
        if (state.mode == TradeEditorMode.CREATE) {
            when (state.paidStatus) {
                PaymentStatus.PAID -> tradeStatusPaidRadio.isChecked = true
                PaymentStatus.PARTIAL -> tradeStatusPartialRadio.isChecked = true
                PaymentStatus.UNPAID -> tradeStatusUnpaidRadio.isChecked = true
            }
        }
        syncTradeStatusListener = false
        state.paidStatus.let { updateTradePaymentVisibility(it) }
        tradePaidInput.setText(state.paidText)
        tradeDescriptionInput.setText(state.description)
        tradeInterestInput.setText(state.interestRateText)
        refreshTradeEditorPaymentSection(state)
        updateTradeDateTimeDisplay()
        updateTradeDueDisplay()
        updateTradePhotoButtons()
        saveTradeButton.text = string(tradeSaveActionRes(state))
        deleteTradeButton.visibility = if (state.mode == TradeEditorMode.EDIT) View.VISIBLE else View.GONE
        tradeValidationMessageText.visibility = View.GONE
        tradeEditorContainer.visibility = View.VISIBLE
        if (state.mode == TradeEditorMode.CREATE) tradeTotalInput.requestFocus()
    }

    private fun refreshTradeEditorPaymentSection(state: TradeEditorState) {
        val editMode = state.mode == TradeEditorMode.EDIT
        tradeStatusLabel.visibility = if (editMode) View.GONE else View.VISIBLE
        tradeStatusRadioGroup.visibility = if (editMode) View.GONE else View.VISIBLE
        tradePaidLabel.visibility = if (editMode) View.GONE else View.VISIBLE
        tradePaidInput.visibility = if (editMode) View.GONE else View.VISIBLE
        tradePaidDueText.visibility = if (editMode) View.VISIBLE else View.GONE
        managePaymentsButton.visibility = if (editMode) View.VISIBLE else View.GONE
        if (editMode) {
            state.tradeId?.let { tradeId ->
                currentFarmId?.let { farmId ->
                    val trade = service.trade(farmId, tradeId)
                    if (trade != null) {
                        val summary = service.tradePaymentSummary(farmId, trade)
                        tradePaidDueText.text = tradePaidDueSummary(summary)
                    }
                }
            }
        } else {
            tradePaidDueText.text = ""
            updateTradePaymentVisibility(state.paidStatus)
        }
    }

    private fun buildTradePartyChoices(type: TradeType): List<Party?> {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        val compatible = farm?.parties?.filter { it.role.compatibleWith(type) }?.sortedBy { it.name.lowercase() }.orEmpty()
        return listOf(null) + compatible
    }

    private fun refreshTradePartySpinner(type: TradeType, selectedPartyId: String?) {
        val options = tradeParties
        val labels = listOf(string(R.string.trade_party_none)) + options.drop(1).map { it!!.name }
        tradePartySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            labels
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        val position = options.indexOfFirst { it?.id == selectedPartyId }.coerceAtLeast(0)
        tradePartySpinner.setSelection(position)
    }

    private fun selectedTradePartyId(): String? =
        tradeParties.getOrNull(tradePartySpinner.selectedItemPosition)?.id

    private fun tradeActivityChoices(): List<FarmActivityType?> {
        val farm = currentFarmId?.let { service.loadFarm(it) } ?: return listOf(null)
        return FarmActivityCatalog.activityChoices(farm.activities.toSet(), tradeEditorState?.activity)
    }

    /** Activity choices for create-only dialogs (General + enabled activities only). */
    private fun farmActivityChoicesForDialog(): List<FarmActivityType?> {
        val farm = currentFarmId?.let { service.loadFarm(it) } ?: return listOf(null)
        return listOf(null) + FarmActivityCatalog.displayOrder.filter { it in farm.activities }
    }

    private fun selectedTradeActivity(): FarmActivityType? {
        val choices = tradeActivityChoices()
        val position = tradeActivitySpinner.selectedItemPosition.coerceIn(0, choices.size - 1)
        return choices[position]
    }

    private fun refreshTradeActivityChoices(currentActivity: FarmActivityType?) {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        val hasEnabled = farm != null && farm.activities.isNotEmpty()
        val show = hasEnabled || currentActivity != null
        tradeActivityLabel.visibility = if (show) View.VISIBLE else View.GONE
        tradeActivitySpinner.visibility = if (show) View.VISIBLE else View.GONE
        val choices = if (farm == null) listOf<FarmActivityType?>(null)
        else FarmActivityCatalog.activityChoices(farm.activities.toSet(), currentActivity)
        tradeActivitySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            choices.map { activity ->
                if (activity == null) string(R.string.transaction_activity_general_option)
                else activityDisplayName(activity)
            }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        tradeActivitySpinner.setSelection(choices.indexOf(currentActivity).coerceAtLeast(0))
    }

    private fun onTradeActivityChanged() {
        val state = tradeEditorState ?: return
        tradeEditorState = state.copy(activity = selectedTradeActivity())
    }

    private fun onTradePaymentStatusChanged(status: PaymentStatus) {
        if (syncTradeStatusListener) return
        val state = tradeEditorState ?: return
        tradeEditorState = state.copy(paidStatus = status)
        updateTradePaymentVisibility(status)
    }

    private fun updateTradePaymentVisibility(status: PaymentStatus) {
        val partial = status == PaymentStatus.PARTIAL
        tradePaidLabel.visibility = if (partial) View.VISIBLE else View.GONE
        tradePaidInput.visibility = if (partial) View.VISIBLE else View.GONE
    }

    private fun selectedTradePaymentStatus(): PaymentStatus = when {
        tradeStatusPartialRadio.isChecked -> PaymentStatus.PARTIAL
        tradeStatusUnpaidRadio.isChecked -> PaymentStatus.UNPAID
        else -> PaymentStatus.PAID
    }

    private fun isTradeEditorDirty(): Boolean {
        val baseline = tradeEditorBaseline ?: return false
        val current = currentTradeEditorState() ?: return false
        return current != baseline
    }

    private fun currentTradeEditorState(): TradeEditorState? {
        val state = tradeEditorState ?: return null
        val editMode = state.mode == TradeEditorMode.EDIT
        return state.copy(
            partyId = selectedTradePartyId(),
            totalText = tradeTotalInput.text?.toString().orEmpty(),
            paidStatus = if (editMode) state.paidStatus else selectedTradePaymentStatus(),
            paidText = if (editMode) state.paidText else tradePaidInput.text?.toString().orEmpty(),
            description = tradeDescriptionInput.text?.toString().orEmpty(),
            activity = selectedTradeActivity(),
            interestRateText = tradeInterestInput.text?.toString().orEmpty()
        )
    }

    private fun closeTradeEditor() {
        tradeEditorState = null
        tradeEditorBaseline = null
        tradeParties = emptyList()
        tradeEditorContainer.visibility = View.GONE
        tradeValidationMessageText.visibility = View.GONE
        tradeTotalInput.setText("")
        tradePaidInput.setText("")
        tradeDescriptionInput.setText("")
        tradeInterestInput.setText("")
        tradeEditorPendingPhoto?.delete()
        tradeEditorPendingPhoto = null
        if (currentDestination == Destination.KHATA && khataPartyId != null) {
            refreshKhataView()
        }
    }

    private fun refreshKhataView() {
        updateHisabKitabChromeVisibility(true)
        renderPartyKhata()
    }

    private fun confirmDiscardTradeIfNeeded(action: () -> Unit) {
        if (tradeEditorState != null && isTradeEditorDirty()) {
            showDiscardDialog {
                closeTradeEditor()
                action()
            }
        } else {
            action()
        }
    }

    private fun confirmDiscardSettlementIfNeeded(action: () -> Unit) {
        if (settlementEditorState != null && isSettlementEditorDirty()) {
            showDiscardDialog {
                cancelSettlementForm()
                action()
            }
        } else {
            action()
        }
    }

    private fun cancelTradeEditing() {
        if (isTradeEditorDirty()) {
            showDiscardDialog { closeTradeEditor() }
        } else {
            closeTradeEditor()
        }
    }

    private fun saveTrade() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentTradeEditorState() ?: return
        val total = when (val result = moneyInputParser.parse(presentationLocale, currentFarmCurrency(), state.totalText)) {
            is MoneyInputResult.Valid -> result.amountMinor
            MoneyInputResult.Missing -> return showTradeEditorError(FarmUiError.TRADE_TOTAL_REQUIRED, tradeTotalInput)
            MoneyInputResult.NotPositive -> return showTradeEditorError(FarmUiError.AMOUNT_NOT_POSITIVE, tradeTotalInput)
            MoneyInputResult.Invalid -> return showTradeEditorError(FarmUiError.AMOUNT_INVALID, tradeTotalInput)
            MoneyInputResult.TooPrecise -> return showTradeEditorError(FarmUiError.AMOUNT_TOO_PRECISE, tradeTotalInput)
            MoneyInputResult.TooLarge -> return showTradeEditorError(FarmUiError.AMOUNT_TOO_LARGE, tradeTotalInput)
        }
        val paid = when (state.paidStatus) {
            PaymentStatus.PAID -> total
            PaymentStatus.UNPAID -> 0L
            PaymentStatus.PARTIAL -> {
                when (val result = moneyInputParser.parse(presentationLocale, currentFarmCurrency(), state.paidText)) {
                    is MoneyInputResult.Valid -> when {
                        result.amountMinor <= 0 -> return showTradeEditorError(FarmUiError.TRADE_PAID_OUT_OF_RANGE, tradePaidInput)
                        result.amountMinor >= total -> return showTradeEditorError(FarmUiError.TRADE_PAID_OUT_OF_RANGE, tradePaidInput)
                        else -> result.amountMinor
                    }
                    else -> return showTradeEditorError(FarmUiError.TRADE_PAID_OUT_OF_RANGE, tradePaidInput)
                }
            }
        }
        val interestBps = parseInterestRateBps(tradeInterestInput.text?.toString().orEmpty())
            ?: return showTradeEditorError(FarmUiError.INTEREST_RATE_INVALID, tradeInterestInput)
        val partyId = selectedTradePartyId()
        if (paid < total && partyId == null) {
            return showTradeEditorError(FarmUiError.TRADE_PARTY_REQUIRED, tradePartySpinner)
        }
        if (state.mode == TradeEditorMode.EDIT) {
            val tradeId = state.tradeId
            val settled = tradeId?.let { id ->
                service.trade(farmId, id)?.let { service.tradePaymentSummary(farmId, it) }
            }?.paidMinor ?: 0L
            if (settled > total) {
                return showTradeEditorError(FarmUiError.TRADE_TOTAL_BELOW_SETTLED, tradeTotalInput)
            }
        }
        val occurredAt = state.occurredAt.atZoneSameInstant(deviceZone)
            .toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val draft = TradeDraft(
            type = state.type,
            partyId = partyId,
            totalMinor = total,
            description = state.description,
            occurredAt = occurredAt,
            activity = state.activity,
            dueAt = state.dueAt?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            interestAnnualRateBps = interestBps
        )
        try {
            val savedTrade = if (state.mode == TradeEditorMode.CREATE) {
                service.addTradeWithInitialSettlement(farmId, draft, initialSettlementMinor = paid.takeIf { it > 0 })
                    .also { showToast(R.string.toast_trade_created) }
            } else {
                service.updateTrade(farmId, state.tradeId!!, draft)
                    .also { showToast(R.string.toast_trade_updated) }
            }
            syncDueReminder(farmId, savedTrade.id)
            tradeEditorPendingPhoto?.let { attachCapturedPhoto(it, farmId, savedTrade.id); tradeEditorPendingPhoto = null }
            closeTradeEditor()
            renderHisabKitab()
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "save trade failed")
        }
    }

    private fun confirmDeleteTrade() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentTradeEditorState() ?: return
        if (state.mode != TradeEditorMode.EDIT) return
        val tradeId = state.tradeId ?: return
        val trade = service.trade(farmId, tradeId)
        if (trade != null && service.tradePaymentSummary(farmId, trade).paidMinor > 0L) {
            return showTradeEditorError(FarmUiError.TRADE_HAS_PAYMENTS, deleteTradeButton)
        }
        AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_trade_title))
            .setMessage(string(R.string.dialog_delete_trade_message))
            .setPositiveButton(string(R.string.delete_trade_action)) { _, _ ->
                try {
                    service.deleteTrade(farmId, tradeId)
                    syncDueReminder(farmId, tradeId)
                    deleteTradePhotoFile(trade?.photoRef)
                    closeTradeEditor()
                    renderHisabKitab()
                    showToast(R.string.toast_trade_deleted)
                } catch (exception: Exception) {
                    showUnexpectedFailure(exception, "delete trade failed")
                }
            }
            .setNegativeButton(string(R.string.action_cancel), null)
            .show()
    }

    private fun showTradeDateTimePickers() {
        val zone = deviceZone
        val current = tradeEditorState?.occurredAt?.atZoneSameInstant(zone) ?: ZonedDateTime.now(zone)
        val datePicker = DatePickerDialog(
            this,
            { _, year, monthOfYear, dayOfMonth ->
                val timePicker = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        tradeEditorState = tradeEditorState?.copy(
                            occurredAt = EditorDateTime.fromPickerValues(year, monthOfYear, dayOfMonth, hourOfDay, minute, zone)
                        )
                        updateTradeDateTimeDisplay()
                    },
                    current.hour,
                    current.minute,
                    DateFormat.is24HourFormat(this)
                )
                timePicker.show()
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        )
        datePicker.show()
    }

    private fun updateTradeDateTimeDisplay() {
        val occurredAt = tradeEditorState?.occurredAt ?: return
        val now = OffsetDateTime.now()
        val baseFormatted = if (timePresentation.isToday(deviceZone, occurredAt, now)) {
            string(
                R.string.today_time_format,
                string(R.string.today_label),
                timePresentation.shortTime(presentationLocale, deviceZone, occurredAt)
            )
        } else {
            timePresentation.displayDateTime(presentationLocale, deviceZone, occurredAt)
        }
        tradeDateTimeText.text = timePresentation.formatWithCalendar(
            presentationLocale, deviceZone, occurredAt, dateCalendarDisplay, baseFormatted,
        )
    }

    private fun tradeEditorTitleRes(state: TradeEditorState): Int = when (state.mode) {
        TradeEditorMode.CREATE -> if (state.type == TradeType.SALE) R.string.trade_editor_new_sale else R.string.trade_editor_new_purchase
        TradeEditorMode.EDIT -> if (state.type == TradeType.SALE) R.string.trade_editor_edit_sale else R.string.trade_editor_edit_purchase
    }

    private fun tradeSaveActionRes(state: TradeEditorState): Int = when (state.mode) {
        TradeEditorMode.CREATE -> if (state.type == TradeType.SALE) R.string.save_sale_action else R.string.save_purchase_action
        TradeEditorMode.EDIT -> R.string.update_trade_action
    }

    private fun showTradeEditorError(error: FarmUiError, field: View) {
        val message = string(error.resourceId)
        tradeValidationMessageText.text = message
        tradeValidationMessageText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        field.requestFocus()
    }

    private fun currentFarmCurrency(): String {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        return farm?.currencyCode ?: FarmState.DEFAULT_CURRENCY_CODE
    }

    private fun displayTradeTime(trade: Trade): String =
        timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, trade.occurredAt, dateCalendarDisplay)

    private fun restoreTradeEditorFrom(bundle: Bundle?) {
        if (bundle == null) return
        if (!bundle.getBoolean(STATE_TRADE_EDITOR_OPEN, false)) return
        val state = readTradeEditorState(bundle, STATE_TRADE_EDITOR_PREFIX) ?: return
        val baseline = readTradeEditorState(bundle, STATE_TRADE_EDITOR_BASELINE_PREFIX) ?: state
        applyTradeEditorState(state, baseline = baseline)
    }

    private fun writeTradeEditorState(bundle: Bundle, prefix: String, state: TradeEditorState) {
        bundle.putString(prefix + STATE_TRADE_EDITOR_MODE, state.mode.name)
        bundle.putString(prefix + STATE_TRADE_EDITOR_TRADE_ID, state.tradeId)
        bundle.putString(prefix + STATE_TRADE_EDITOR_TYPE, state.type.name)
        bundle.putString(prefix + STATE_TRADE_EDITOR_PARTY_ID, state.partyId)
        bundle.putString(prefix + STATE_TRADE_EDITOR_TOTAL, state.totalText)
        bundle.putString(prefix + STATE_TRADE_EDITOR_PAID_STATUS, state.paidStatus.name)
        bundle.putString(prefix + STATE_TRADE_EDITOR_PAID, state.paidText)
        bundle.putString(prefix + STATE_TRADE_EDITOR_DESCRIPTION, state.description)
        bundle.putString(prefix + STATE_TRADE_EDITOR_OCCURRED_AT, state.occurredAt.toInstant().toString())
        bundle.putString(prefix + STATE_TRADE_EDITOR_ACTIVITY, state.activity?.name)
    }

    private fun readTradeEditorState(bundle: Bundle, prefix: String): TradeEditorState? {
        val mode = bundle.getString(prefix + STATE_TRADE_EDITOR_MODE)?.let {
            runCatching { TradeEditorMode.valueOf(it) }.getOrNull()
        } ?: return null
        val type = bundle.getString(prefix + STATE_TRADE_EDITOR_TYPE)?.let {
            runCatching { TradeType.valueOf(it) }.getOrNull()
        } ?: return null
        val paidStatus = bundle.getString(prefix + STATE_TRADE_EDITOR_PAID_STATUS)?.let {
            runCatching { PaymentStatus.valueOf(it) }.getOrNull()
        } ?: return null
        val occurredAt = bundle.getString(prefix + STATE_TRADE_EDITOR_OCCURRED_AT)?.let {
            runCatching { OffsetDateTime.parse(it) }.getOrNull()
        } ?: return null
        val activity = bundle.getString(prefix + STATE_TRADE_EDITOR_ACTIVITY)?.let {
            runCatching { FarmActivityType.valueOf(it) }.getOrNull()
        }
        return TradeEditorState(
            mode = mode,
            tradeId = bundle.getString(prefix + STATE_TRADE_EDITOR_TRADE_ID),
            type = type,
            partyId = bundle.getString(prefix + STATE_TRADE_EDITOR_PARTY_ID),
            totalText = bundle.getString(prefix + STATE_TRADE_EDITOR_TOTAL).orEmpty(),
            paidStatus = paidStatus,
            paidText = bundle.getString(prefix + STATE_TRADE_EDITOR_PAID).orEmpty(),
            description = bundle.getString(prefix + STATE_TRADE_EDITOR_DESCRIPTION).orEmpty(),
            occurredAt = occurredAt,
            activity = activity
        )
    }

    // --- Hisab-Kitab: settlement (payment) editor ------------------------------

    private fun openPaymentsForTradeBeingEdited() {
        val state = tradeEditorState ?: return
        val tradeId = state.tradeId ?: return
        confirmDiscardIfNeeded {
            settlementTargetTradeId = tradeId
            tradeEditorContainer.visibility = View.GONE
            settlementEditorContainer.visibility = View.VISIBLE
            settlementEditorState = null
            settlementEditorBaseline = null
            renderSettlementEditor()
        }
    }

    private fun renderSettlementEditor() {
        val farmId = currentFarmId ?: run {
            closeSettlementEditor()
            showMissingFarmMessage()
            return
        }
        val tradeId = settlementTargetTradeId ?: return
        val trade = service.trade(farmId, tradeId)
        if (trade == null) {
            closeSettlementEditor()
            showMissingFarmMessage()
            return
        }
        val currency = currentFarmCurrency()
        val summary = service.tradePaymentSummary(farmId, trade)
        val state = settlementEditorState
        val formOpen = state != null

        settlementEditorTitle.text = string(
            if (state?.mode == SettlementEditorMode.EDIT) R.string.edit_payment_title else R.string.new_payment_title
        )
        settlementTradeSummaryText.text = string(
            R.string.settlement_trade_summary_format,
            FarmLabels.tradeType(this, trade.type),
            displayTradeCounterparty(trade),
            formatMoney(currency, trade.totalMinor)
        )
        settlementPaidDueText.text = tradePaidDueSummary(summary)

        settlementEditorFormTitle.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementEditorFormTitle.text = string(
            if (state?.mode == SettlementEditorMode.EDIT) R.string.edit_payment_title else R.string.new_payment_title
        )
        settlementAmountLabel.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementAmountInput.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementDateTimeLabel.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementDateTimeText.visibility = if (formOpen) View.VISIBLE else View.GONE
        changeSettlementDateTimeButton.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementNoteInput.visibility = if (formOpen) View.VISIBLE else View.GONE
        settlementValidationMessageText.visibility = View.GONE
        saveSettlementButton.visibility = if (formOpen) View.VISIBLE else View.GONE
        saveSettlementButton.text = string(
            if (state?.mode == SettlementEditorMode.CREATE) R.string.add_payment_action else R.string.update_payment_action
        )
        cancelSettlementFormButton.visibility = if (formOpen) View.VISIBLE else View.GONE
        deleteSettlementButton.visibility =
            if (state?.mode == SettlementEditorMode.EDIT && formOpen) View.VISIBLE else View.GONE
        if (state != null) {
            settlementAmountInput.setText(state.amountText)
            settlementNoteInput.setText(state.note)
            updateSettlementDateTimeDisplay()
        }

        val settlements = service.settlementsForTrade(farmId, tradeId)
        settlementsHistoryLabel.visibility = View.VISIBLE
        settlementsHistoryLabel.text = string(
            if (trade.type == TradeType.SALE) R.string.payments_received_label else R.string.payments_made_label
        )
        settlementsEmptyText.visibility = if (settlements.isEmpty()) View.VISIBLE else View.GONE
        settlementsContainer.removeAllViews()
        if (settlements.isNotEmpty()) {
            val inflater = LayoutInflater.from(this)
            settlements.forEach { settlement ->
                val row = inflater.inflate(R.layout.item_settlement_row, settlementsContainer, false) as TextView
                row.setTag(settlement.id)
                val timeText = displaySettlementTime(settlement)
                val detail = if (settlement.note.isBlank()) {
                    string(
                        R.string.settlement_row_detail_format,
                        formatMoney(currency, settlement.amountMinor),
                        timeText
                    )
                } else {
                    string(
                        R.string.settlement_row_detail_format,
                        formatMoney(currency, settlement.amountMinor),
                        string(R.string.settlement_row_format, settlement.note, timeText)
                    )
                }
                row.text = detail
                row.contentDescription = detail
                row.setOnClickListener {
                    if (isSettlementEditorDirty()) {
                        showDiscardDialog { editSettlementForm(settlement) }
                    } else {
                        editSettlementForm(settlement)
                    }
                }
                settlementsContainer.addView(row)
            }
        }

        addSettlementButton.visibility = if (formOpen) View.GONE else View.VISIBLE
        addSettlementButton.text = string(
            if (trade.type == TradeType.SALE) R.string.receive_payment_action else R.string.record_payment_action
        )
    }

    private fun newSettlementForm() {
        val tradeId = settlementTargetTradeId ?: return
        val state = SettlementEditorState.create(
            tradeId = tradeId,
            occurredAt = OffsetDateTime.now(deviceZone)
        )
        applySettlementEditorState(state, baseline = state)
    }

    private fun editSettlementForm(settlement: Settlement) {
        val state = SettlementEditorState(
            mode = SettlementEditorMode.EDIT,
            tradeId = settlement.tradeId,
            settlementId = settlement.id,
            amountText = moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), settlement.amountMinor),
            note = settlement.note,
            occurredAt = settlement.occurredAt
        )
        applySettlementEditorState(state, baseline = state)
    }

    private fun applySettlementEditorState(state: SettlementEditorState, baseline: SettlementEditorState) {
        settlementEditorState = state
        settlementEditorBaseline = baseline
        settlementAmountInput.setText(state.amountText)
        settlementNoteInput.setText(state.note)
        updateSettlementDateTimeDisplay()
        settlementValidationMessageText.visibility = View.GONE
        renderSettlementEditor()
    }

    private fun currentSettlementEditorState(): SettlementEditorState? {
        val state = settlementEditorState ?: return null
        return state.copy(
            amountText = settlementAmountInput.text?.toString().orEmpty(),
            note = settlementNoteInput.text?.toString().orEmpty()
        )
    }

    private fun isSettlementEditorDirty(): Boolean {
        val baseline = settlementEditorBaseline ?: return false
        val current = currentSettlementEditorState() ?: return false
        return current != baseline
    }

    private fun cancelSettlementForm() {
        settlementEditorState = null
        settlementEditorBaseline = null
        renderSettlementEditor()
    }

    private fun cancelSettlementEditing() {
        if (isSettlementEditorDirty()) {
            showDiscardDialog { cancelSettlementForm() }
        } else {
            cancelSettlementForm()
        }
    }

    private fun closeSettlementEditor() {
        settlementTargetTradeId = null
        settlementEditorState = null
        settlementEditorBaseline = null
        settlementEditorContainer.visibility = View.GONE
        settlementValidationMessageText.visibility = View.GONE
        settlementAmountInput.setText("")
        settlementNoteInput.setText("")
        if (tradeEditorState != null) {
            tradeEditorContainer.visibility = View.VISIBLE
            tradeEditorState?.let { refreshTradeEditorPaymentSection(it) }
        }
        if (currentDestination == Destination.KHATA && khataPartyId != null && tradeEditorState == null) {
            refreshKhataView()
            return
        }
        renderHisabKitab()
    }

    private fun saveSettlement() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentSettlementEditorState() ?: return
        val tradeId = settlementTargetTradeId ?: return
        val trade = service.trade(farmId, tradeId)
        if (trade == null) {
            closeSettlementEditor()
            showMissingFarmMessage()
            return
        }
        val amount = when (val result = moneyInputParser.parse(presentationLocale, currentFarmCurrency(), state.amountText)) {
            is MoneyInputResult.Valid -> result.amountMinor
            MoneyInputResult.Missing -> return showSettlementEditorError(FarmUiError.SETTLEMENT_AMOUNT_REQUIRED, settlementAmountInput)
            MoneyInputResult.NotPositive -> return showSettlementEditorError(FarmUiError.SETTLEMENT_AMOUNT_REQUIRED, settlementAmountInput)
            MoneyInputResult.Invalid -> return showSettlementEditorError(FarmUiError.SETTLEMENT_AMOUNT_REQUIRED, settlementAmountInput)
            MoneyInputResult.TooPrecise -> return showSettlementEditorError(FarmUiError.SETTLEMENT_AMOUNT_REQUIRED, settlementAmountInput)
            MoneyInputResult.TooLarge -> return showSettlementEditorError(FarmUiError.SETTLEMENT_AMOUNT_REQUIRED, settlementAmountInput)
        }
        val currentPaid = service.tradePaymentSummary(farmId, trade).paidMinor
        val excludingSelf = settlementEditorState?.let { os ->
            if (os.settlementId != null) {
                currentPaid - (service.settlement(farmId, os.settlementId)?.amountMinor ?: 0L)
            } else {
                currentPaid
            }
        } ?: currentPaid
        if (excludingSelf + amount > trade.totalMinor) {
            return showSettlementEditorError(FarmUiError.SETTLEMENT_OVER_REMAINING, settlementAmountInput)
        }
        if (excludingSelf + amount < trade.totalMinor && trade.partyId == null) {
            return showSettlementEditorError(FarmUiError.SETTLEMENT_REQUIRES_PARTY, settlementAmountInput)
        }
        val occurredAt = state.occurredAt.atZoneSameInstant(deviceZone)
            .toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val note = state.note
        try {
            if (state.mode == SettlementEditorMode.CREATE) {
                service.addSettlement(farmId, SettlementDraft(tradeId = tradeId, amountMinor = amount, occurredAt = occurredAt, note = note))
                showToast(R.string.toast_settlement_created)
            } else {
                service.updateSettlement(farmId, state.settlementId!!, SettlementDraft(tradeId = tradeId, amountMinor = amount, occurredAt = occurredAt, note = note))
                showToast(R.string.toast_settlement_updated)
            }
            syncDueReminder(farmId, tradeId)
            cancelSettlementForm()
            renderSettlementEditor()
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "save settlement failed")
        }
    }

    private fun confirmDeleteSettlement() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentSettlementEditorState() ?: return
        if (state.mode != SettlementEditorMode.EDIT) return
        val settlementId = state.settlementId ?: return
        AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_payment_title))
            .setMessage(string(R.string.dialog_delete_payment_message))
            .setPositiveButton(string(R.string.delete_payment_action)) { _, _ ->
                try {
                    val deletedTradeId = service.settlement(farmId, settlementId)?.tradeId
                    service.deleteSettlement(farmId, settlementId)
                    if (deletedTradeId != null) syncDueReminder(farmId, deletedTradeId)
                    showToast(R.string.toast_settlement_deleted)
                    cancelSettlementForm()
                    renderSettlementEditor()
                } catch (exception: Exception) {
                    showUnexpectedFailure(exception, "delete settlement failed")
                }
            }
            .setNegativeButton(string(R.string.action_cancel), null)
            .show()
    }

    private fun showSettlementDateTimePickers() {
        val zone = deviceZone
        val current = settlementEditorState?.occurredAt?.atZoneSameInstant(zone) ?: ZonedDateTime.now(zone)
        val datePicker = DatePickerDialog(
            this,
            { _, year, monthOfYear, dayOfMonth ->
                val timePicker = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        settlementEditorState = settlementEditorState?.copy(
                            occurredAt = EditorDateTime.fromPickerValues(year, monthOfYear, dayOfMonth, hourOfDay, minute, zone)
                        )
                        updateSettlementDateTimeDisplay()
                    },
                    current.hour,
                    current.minute,
                    DateFormat.is24HourFormat(this)
                )
                timePicker.show()
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        )
        datePicker.show()
    }

    private fun updateSettlementDateTimeDisplay() {
        val occurredAt = settlementEditorState?.occurredAt ?: return
        val now = OffsetDateTime.now()
        val baseFormatted = if (timePresentation.isToday(deviceZone, occurredAt, now)) {
            string(
                R.string.today_time_format,
                string(R.string.today_label),
                timePresentation.shortTime(presentationLocale, deviceZone, occurredAt)
            )
        } else {
            timePresentation.displayDateTime(presentationLocale, deviceZone, occurredAt)
        }
        settlementDateTimeText.text = timePresentation.formatWithCalendar(
            presentationLocale, deviceZone, occurredAt, dateCalendarDisplay, baseFormatted,
        )
    }

    private fun tradePaidDueSummary(summary: TradePaymentSummary): String =
        string(
            R.string.trade_paid_due_summary_format,
            formatMoney(currentFarmCurrency(), summary.paidMinor),
            formatMoney(currentFarmCurrency(), summary.outstandingMinor)
        )

    private fun displaySettlementTime(settlement: Settlement): String =
        timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, settlement.occurredAt, dateCalendarDisplay)

    private fun showSettlementEditorError(error: FarmUiError, field: View) {
        val message = string(error.resourceId)
        settlementValidationMessageText.text = message
        settlementValidationMessageText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        field.requestFocus()
    }

    private fun restoreSettlementEditorFrom(bundle: Bundle?) {
        if (bundle == null) return
        val target = bundle.getString(STATE_SETTLEMENT_TARGET_TRADE_ID) ?: return
        if (currentFarmId?.let { service.trade(it, target) } == null) return
        settlementTargetTradeId = target
        tradeEditorContainer.visibility = View.GONE
        settlementEditorContainer.visibility = View.VISIBLE
        val state = if (bundle.getBoolean(STATE_SETTLEMENT_EDITOR_OPEN, false)) {
            readSettlementEditorState(bundle, STATE_SETTLEMENT_EDITOR_PREFIX)
        } else {
            null
        }
        val baseline = if (state != null) {
            readSettlementEditorState(bundle, STATE_SETTLEMENT_EDITOR_BASELINE_PREFIX) ?: state
        } else {
            null
        }
        if (state != null) {
            applySettlementEditorState(state, baseline = baseline ?: state)
        } else {
            settlementEditorState = null
            settlementEditorBaseline = null
            renderSettlementEditor()
        }
    }

    private fun writeSettlementEditorState(bundle: Bundle, prefix: String, state: SettlementEditorState) {
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_MODE, state.mode.name)
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_TRADE_ID, state.tradeId)
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_SETTLEMENT_ID, state.settlementId)
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_AMOUNT, state.amountText)
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_NOTE, state.note)
        bundle.putString(prefix + STATE_SETTLEMENT_EDITOR_OCCURRED_AT, state.occurredAt.toInstant().toString())
    }

    private fun readSettlementEditorState(bundle: Bundle, prefix: String): SettlementEditorState? {
        val mode = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_MODE)?.let {
            runCatching { SettlementEditorMode.valueOf(it) }.getOrNull()
        } ?: return null
        val tradeId = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_TRADE_ID) ?: return null
        val occurredAt = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_OCCURRED_AT)?.let {
            runCatching { OffsetDateTime.parse(it) }.getOrNull()
        } ?: return null
        return SettlementEditorState(
            mode = mode,
            tradeId = tradeId,
            settlementId = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_SETTLEMENT_ID),
            amountText = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_AMOUNT).orEmpty(),
            note = bundle.getString(prefix + STATE_SETTLEMENT_EDITOR_NOTE).orEmpty(),
            occurredAt = occurredAt
        )
    }

    // --- Parties ------------------------------------------------------------

    private fun renderParties() {
        val farmId = currentFarmId ?: run {
            partiesEmptyText.visibility = View.VISIBLE
            khataFilterEmptyText.visibility = View.GONE
            partiesContainer.removeAllViews()
            return
        }
        val allParties = service.parties(farmId)
        if (allParties.isEmpty()) {
            partiesEmptyText.visibility = View.VISIBLE
            khataFilterEmptyText.visibility = View.GONE
            partiesContainer.removeAllViews()
            return
        }
        partiesEmptyText.visibility = View.GONE

        val partySummaries = allParties.map { party ->
            party to service.partyLedgerSummary(farmId, party.id)
        }

        val query = khataSearchQuery.lowercase()
        val searched = if (query.isBlank()) {
            partySummaries
        } else {
            partySummaries.filter { (party, _) ->
                party.name.lowercase().contains(query) || party.contact.lowercase().contains(query)
            }
        }

        val filtered = when (currentKhataFilter) {
            KhataFilter.ALL -> searched
            KhataFilter.TO_RECEIVE -> searched.filter { (_, summary) -> summary.toReceiveMinor > 0 }
            KhataFilter.TO_PAY -> searched.filter { (_, summary) -> summary.toPayMinor > 0 }
        }

        if (filtered.isEmpty()) {
            khataFilterEmptyText.visibility = View.VISIBLE
            partiesContainer.removeAllViews()
            return
        }
        khataFilterEmptyText.visibility = View.GONE
        partiesContainer.removeAllViews()

        val sorted = filtered.sortedWith(
            compareByDescending<Pair<Party, PartyLedgerSummary>> { (_, s) -> maxOf(s.toReceiveMinor, s.toPayMinor) > 0L }
                .thenByDescending { (_, s) -> maxOf(s.toReceiveMinor, s.toPayMinor) }
                .thenBy { (p, _) -> p.name.lowercase() }
        )

        val currency = currentFarmCurrency()
        val inflater = LayoutInflater.from(this)
        sorted.forEach { (party, summary) ->
            val row = inflater.inflate(R.layout.item_party_row, partiesContainer, false) as TextView
            row.setTag(party.id)
            val statusText = when {
                summary.toReceiveMinor > 0 -> "${string(R.string.today_receivable_label)} ${formatMoney(currency, summary.toReceiveMinor)}"
                summary.toPayMinor > 0 -> "${string(R.string.today_payable_label)} ${formatMoney(currency, summary.toPayMinor)}"
                else -> string(R.string.khata_settled_label)
            }
            val contactText = if (party.contact.isNotBlank()) " · ${party.contact}" else ""
            val roleText = FarmLabels.partyRole(this, party.role)
            row.text = "${party.name}\n$statusText ($roleText$contactText)"
            row.contentDescription = "${party.name}, $statusText, $roleText$contactText"
            row.setOnClickListener {
                openPartyKhataFor(party.id)
            }
            partiesContainer.addView(row)
        }
    }

    private fun openPartyEditor(partyId: String?) {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val party = partyId?.let { service.party(farmId, it) }
        editingPartyId = partyId
        partyEditorTitle.text = string(R.string.party_editor_title)
        partyNameInput.setText(party?.name ?: "")
        val roleIndex = FarmOrdering.partyRoles.indexOf(party?.role ?: PartyRole.CUSTOMER)
            .coerceAtLeast(0)
        partyRoleSpinner.setSelection(roleIndex)
        partyContactInput.setText(party?.contact ?: "")
        partyNotesInput.setText(party?.notes ?: "")
        setPartyEditorVisible(true)
        partyNameInput.requestFocus()
    }

    private fun saveParty() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val name = partyNameInput.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            showPartyValidationMessage(FarmUiError.PARTY_NAME_REQUIRED.resourceId)
            partyNameInput.requestFocus()
            return
        }
        val role = selectedPartyRole()
        val partyId = editingPartyId
        if (partyId != null) {
            val referencedTypes = service.trades(farmId).filter { it.partyId == partyId }.map { it.type }.distinct()
            val incompatibleType = referencedTypes.firstOrNull { !role.compatibleWith(it) }
            if (incompatibleType != null) {
                showPartyValidationMessage(FarmUiError.PARTY_ROLE_INCOMPATIBLE.resourceId)
                partyRoleSpinner.requestFocus()
                return
            }
        }
        val draft = PartyDraft(
            name = name,
            role = role,
            contact = partyContactInput.text?.toString()?.trim().orEmpty(),
            notes = partyNotesInput.text?.toString()?.trim().orEmpty()
        )
        try {
            if (partyId == null) {
                service.addParty(farmId, draft)
                showToast(R.string.toast_party_saved)
            } else {
                service.updateParty(farmId, partyId, draft)
                showToast(R.string.toast_party_saved)
            }
            closePartyEditor()
            if (currentDestination == Destination.KHATA && khataPartyId != null) {
                refreshKhataView()
            } else {
                renderParties()
            }
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "save party failed")
        }
    }

    private fun confirmDeleteParty() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val partyId = editingPartyId ?: return
        if (service.trades(farmId).any { it.partyId == partyId }) {
            showPartyValidationMessage(FarmUiError.PARTY_HAS_TRADES.resourceId)
            return
        }
        AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_party_title))
            .setMessage(string(R.string.dialog_delete_party_message))
            .setPositiveButton(string(R.string.delete_party_action)) { _, _ ->
                try {
                    service.deleteParty(farmId, partyId)
                    closePartyEditor()
                    renderParties()
                    showToast(R.string.toast_party_deleted)
                } catch (exception: Exception) {
                    showUnexpectedFailure(exception, "delete party failed")
                }
            }
            .setNegativeButton(string(R.string.action_cancel), null)
            .show()
    }

    private fun closePartyEditor() {
        editingPartyId = null
        setPartyEditorVisible(false)
        if (currentDestination == Destination.KHATA && khataPartyId != null) {
            refreshKhataView()
        } else {
            renderParties()
        }
    }

    // --- Party Khata (M5-04) -----------------------------------------------

    private fun openPartyKhataFor(partyId: String) {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        if (service.party(farmId, partyId) == null) {
            showMissingFarmMessage()
            return
        }
        confirmDiscardTradeIfNeeded {
            confirmDiscardSettlementIfNeeded {
                if (editingPartyId != null) {
                    confirmDiscardPartyIfNeeded { showPartyKhata(partyId) }
                } else {
                    showPartyKhata(partyId)
                }
            }
        }
    }

    private fun showPartyKhata(partyId: String) {
        khataPartyId = partyId
        updateHisabKitabChromeVisibility(true)
        renderPartyKhata()
    }

    private fun renderPartyKhata() {
        val farmId = currentFarmId ?: run {
            closePartyKhata()
            return
        }
        val partyId = khataPartyId ?: return
        val party = service.party(farmId, partyId)
        if (party == null) {
            closePartyKhata()
            return
        }
        val ledger = service.partyLedger(farmId, partyId)
        val currency = currentFarmCurrency()
        partyKhataTitle.text = party.name
        val contactSubtitle = if (party.contact.isNotBlank()) " · ${party.contact}" else ""
        partyKhataRoleText.text = "${FarmLabels.partyRole(this, party.role)}$contactSubtitle"

        when {
            ledger.summary.toReceiveMinor > 0 -> {
                partyKhataHeadlineText.text = string(
                    R.string.khata_headline_to_receive_format,
                    formatMoney(currency, ledger.summary.toReceiveMinor)
                )
                partyKhataHeadlineText.setTextColor(getColor(R.color.receivableText))
                khataContextualReceiveButton.visibility = View.VISIBLE
                khataContextualPayButton.visibility = View.GONE
            }
            ledger.summary.toPayMinor > 0 -> {
                partyKhataHeadlineText.text = string(
                    R.string.khata_headline_to_pay_format,
                    formatMoney(currency, ledger.summary.toPayMinor)
                )
                partyKhataHeadlineText.setTextColor(getColor(R.color.payableText))
                khataContextualReceiveButton.visibility = View.GONE
                khataContextualPayButton.visibility = View.VISIBLE
            }
            else -> {
                partyKhataHeadlineText.text = string(
                    R.string.khata_headline_settled_format,
                    formatMoney(currency, 0L)
                )
                partyKhataHeadlineText.setTextColor(getColor(R.color.textSecondary))
                khataContextualReceiveButton.visibility = View.GONE
                khataContextualPayButton.visibility = View.GONE
            }
        }

        partyKhataToReceiveText.text = string(
            R.string.to_receive_summary_format,
            formatMoney(currency, ledger.summary.toReceiveMinor)
        )
        partyKhataToPayText.text = string(
            R.string.to_pay_summary_format,
            formatMoney(currency, ledger.summary.toPayMinor)
        )
        partyKhataNetText.text = string(
            R.string.net_position_format,
            partyBalanceSemantics(currency, ledger.summary.netMinor)
        )
        val interestLines = khataInterestLines(farmId, party.id, currency)
        partyKhataInterestText.text = interestLines.joinToString("\n")
        partyKhataInterestText.visibility = if (interestLines.isEmpty()) View.GONE else View.VISIBLE

        khataNewSaleButton.visibility =
            if (party.role.compatibleWith(TradeType.SALE)) View.VISIBLE else View.GONE
        khataNewPurchaseButton.visibility =
            if (party.role.compatibleWith(TradeType.PURCHASE)) View.VISIBLE else View.GONE

        val entries = ledger.entries
        val tradesById = service.loadFarm(farmId)?.trades?.associateBy { it.id }.orEmpty()
        khataEmptyText.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        khataEntriesContainer.removeAllViews()
        if (entries.isEmpty()) return

        val inflater = LayoutInflater.from(this)
        val now = OffsetDateTime.now(deviceZone)
        entries.asReversed().forEach { entry ->
            val row = inflater.inflate(R.layout.item_ledger_entry_row, khataEntriesContainer, false) as TextView
            row.setTag(entry.sourceId)
            val actionFormatted = when (entry.sourceType) {
                PartyLedgerEntryType.SALE -> string(R.string.khata_entry_sold_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PURCHASE -> string(R.string.khata_entry_bought_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PAYMENT_RECEIVED -> string(R.string.khata_entry_received_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PAYMENT_MADE -> string(R.string.khata_entry_paid_format, formatMoney(currency, entry.amountMinor))
            }
            val gregorianDate = if (timePresentation.isToday(deviceZone, entry.occurredAt, now)) {
                string(
                    R.string.today_time_format,
                    string(R.string.today_label),
                    timePresentation.shortTime(presentationLocale, deviceZone, entry.occurredAt)
                )
            } else {
                timePresentation.displayDateTime(presentationLocale, deviceZone, entry.occurredAt)
            }
            val dateFormatted = timePresentation.formatWithCalendar(
                presentationLocale, deviceZone, entry.occurredAt, dateCalendarDisplay, gregorianDate,
            )
            val detail = buildString {
                append(actionFormatted)
                append("  ·  ").append(dateFormatted)
                append("\n").append(
                    string(
                        R.string.ledger_entry_balance_after_format,
                        partyBalanceSemantics(currency, entry.runningBalanceMinor)
                    )
                )
                if (entry.description.isNotBlank()) append("\n").append(entry.description)
                if (tradesById[entry.tradeId]?.photoRef != null) append("\n").append(string(R.string.photo_attached_label))
                if (entry.sourceType == PartyLedgerEntryType.SALE) {
                    service.loadFarm(farmId)?.productSaleDetails
                        ?.firstOrNull { it.tradeId == entry.tradeId }
                        ?.let { prodDetail ->
                            val product = service.product(farmId, prodDetail.productId)
                            if (product != null) {
                                append("\n").append(
                                    string(
                                        R.string.khata_product_sale_detail_format,
                                        product.name,
                                        prodDetail.normalizedQuantity().toPlainString(),
                                        productUnitLabel(prodDetail.unit, prodDetail.customUnitLabel),
                                        formatMoney(currency, prodDetail.rateMinor)
                                    )
                                )
                            }
                        }
                }
            }
            row.text = detail
            row.contentDescription = detail
            row.setOnClickListener {
                when (entry.sourceType) {
                    PartyLedgerEntryType.SALE, PartyLedgerEntryType.PURCHASE -> openTradeFromKhata(entry.tradeId)
                    PartyLedgerEntryType.PAYMENT_RECEIVED, PartyLedgerEntryType.PAYMENT_MADE ->
                        openSettlementFromKhata(entry.sourceId, entry.tradeId)
                }
            }
            khataEntriesContainer.addView(row)
        }
    }

    private fun parseInterestRateBps(text: String): Int? {
        val trimmed = text.trim().replace(",", ".")
        if (trimmed.isEmpty()) return 0
        val percent = runCatching { java.math.BigDecimal(trimmed) }.getOrNull() ?: return null
        val bps = (percent * java.math.BigDecimal(100)).setScale(0, java.math.RoundingMode.HALF_UP).toInt()
        return bps.takeIf { it in 0..TradeDraft.MAX_INTEREST_BPS }
    }

    private fun formatInterestPercent(bps: Int): String =
        if (bps <= 0) "" else java.math.BigDecimal(bps).movePointLeft(2).stripTrailingZeros().toPlainString()

    private fun updateTradePhotoButtons() {
        val state = tradeEditorState
        val farmId = currentFarmId
        val existingRef = if (state?.mode == TradeEditorMode.EDIT && farmId != null && state.tradeId != null) {
            service.trade(farmId, state.tradeId)?.photoRef
        } else {
            null
        }
        tradePhotoButton.text = string(
            when {
                tradeEditorPendingPhoto != null -> R.string.photo_attached_label
                existingRef != null -> R.string.photo_replace_action
                else -> R.string.photo_attach_action
            },
        )
        tradePhotoViewButton.visibility = if (existingRef != null) View.VISIBLE else View.GONE
        tradePhotoRemoveButton.visibility = if (existingRef != null) View.VISIBLE else View.GONE
    }

    private fun updateTradeDueDisplay() {
        val dueAt = tradeEditorState?.dueAt
        tradeDueDateButton.text = if (dueAt != null) {
            string(
                R.string.due_date_set_format,
                timePresentation.formatWithCalendar(
                    presentationLocale, deviceZone, dueAt, dateCalendarDisplay,
                    timePresentation.displayDate(presentationLocale, deviceZone, dueAt),
                ),
            )
        } else {
            string(R.string.due_date_not_set)
        }
    }

    private fun syncDueReminder(farmId: String, tradeId: String) {
        val trade = service.trade(farmId, tradeId)
        val dueAt = trade?.dueAt
        if (trade == null || dueAt == null) {
            DueReminderScheduler.cancel(this, tradeId)
            return
        }
        val outstanding = service.tradePaymentSummary(farmId, trade).outstandingMinor
        if (outstanding > 0) {
            DueReminderScheduler.schedule(this, farmId, tradeId, dueAt, deviceZone)
        } else {
            DueReminderScheduler.cancel(this, tradeId)
        }
    }

    /**
     * Launches the system camera into a pending file in the app-private
     * photos directory. [onResult] receives the captured file on success or
     * null on cancel/failure (temp file already deleted in that case).
     */
    private fun launchPhotoCapture(onResult: (File?) -> Unit) {
        val dir = File(filesDir, "photos").apply { mkdirs() }
        pendingPhotoFile?.delete()
        val file = File(dir, ".pending-${System.currentTimeMillis()}.jpg")
        pendingPhotoFile = file
        pendingPhotoCallback = onResult
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        runCatching { takePhotoLauncher.launch(uri) }.onFailure {
            pendingPhotoFile = null
            pendingPhotoCallback = null
            file.delete()
            onResult(null)
        }
    }

    private fun attachCapturedPhoto(pending: File, farmId: String, tradeId: String) {
        val target = File(File(filesDir, "photos").apply { mkdirs() }, "$tradeId.jpg")
        if (target.exists()) target.delete()
        val moved = pending.renameTo(target) || runCatching {
            pending.copyTo(target, overwrite = true)
            pending.delete()
            true
        }.getOrDefault(false)
        if (moved) service.setTradePhoto(farmId, tradeId, target.name)
    }

    private fun deleteTradePhotoFile(photoRef: String?) {
        if (photoRef != null) File(File(filesDir, "photos"), photoRef).delete()
    }

    private fun khataInterestLines(farmId: String, partyId: String, currency: String): List<String> {
        val projection = service.partyInterestProjection(farmId, partyId, OffsetDateTime.now(deviceZone))
        val lines = mutableListOf<String>()
        if (projection.toReceiveInterestMinor > 0) {
            lines += string(
                R.string.khata_interest_to_receive_format,
                formatMoney(currency, projection.toReceiveInterestMinor),
            )
        }
        if (projection.toPayInterestMinor > 0) {
            lines += string(
                R.string.khata_interest_to_pay_format,
                formatMoney(currency, projection.toPayInterestMinor),
            )
        }
        return lines
    }

    private fun showSeasonSummaryDialog() {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val currency = currentFarmCurrency()
        var bsYear = BikramSambatCalendar.fromGregorian(LocalDate.now(deviceZone))?.year
            ?: return showMissingFarmMessage()

        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val yearLabel = TextView(this).apply {
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        val prevButton = Button(this).apply {
            text = "‹"
            contentDescription = string(R.string.season_prev_year)
            layoutParams = LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT)
            minWidth = 0
        }
        val nextButton = Button(this).apply {
            text = "›"
            contentDescription = string(R.string.season_next_year)
            layoutParams = LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT)
            minWidth = 0
        }
        headerRow.addView(prevButton)
        headerRow.addView(yearLabel)
        headerRow.addView(nextButton)

        val summaryText = TextView(this).apply {
            textSize = 14f
            setPadding(0, dp(8), 0, dp(4))
        }
        content.addView(headerRow)
        content.addView(summaryText)

        fun buildText(): String {
            val summary = farm.seasonSummary(bsYear, deviceZone)
            if (summary == null || (
                summary.totals.grossSalesMinor == 0L &&
                    summary.totals.grossPurchasesMinor == 0L &&
                    summary.totals.cashInMinor == 0L &&
                    summary.totals.cashOutMinor == 0L &&
                    summary.byProductProduction.isEmpty()
                )
            ) {
                return string(R.string.season_no_data)
            }
            val activityLines = summary.byActivity.map { totals ->
                val label = totals.activity?.let { activityDisplayName(it) }
                    ?: string(R.string.transaction_activity_general_option)
                val netCash = totals.incomeMinor + totals.paymentsReceivedMinor -
                    (totals.expenseMinor + totals.paymentsMadeMinor)
                string(
                    R.string.season_activity_line_format,
                    label,
                    formatMoney(currency, totals.grossSalesMinor),
                    formatMoney(currency, totals.grossPurchasesMinor),
                    formatMoney(currency, netCash),
                )
            }
            return buildSeasonShareText(
                title = string(R.string.season_share_title_format, farm.name, bsYear),
                soldLine = string(R.string.overview_sales_format, formatMoney(currency, summary.totals.grossSalesMinor)),
                boughtLine = string(R.string.overview_purchases_format, formatMoney(currency, summary.totals.grossPurchasesMinor)),
                cashInLine = string(R.string.season_cash_in_format, formatMoney(currency, summary.totals.cashInMinor)),
                cashOutLine = string(R.string.season_cash_out_format, formatMoney(currency, summary.totals.cashOutMinor)),
                netCashLine = string(R.string.season_net_cash_format, formatMoney(currency, summary.totals.netCashMinor)),
                activityLines = activityLines,
                productionLines = summary.byProductProduction.map { production ->
                    string(
                        R.string.season_production_line_format,
                        production.productName,
                        formatQuantity(production.quantity),
                        supplyUnitLabel(production.unit, production.customUnitLabel),
                    )
                },
            )
        }
        fun refresh() {
            yearLabel.text = string(R.string.season_year_label_format, bsYear)
            summaryText.text = buildText()
        }
        prevButton.setOnClickListener {
            bsYear--
            refresh()
        }
        nextButton.setOnClickListener {
            bsYear++
            refresh()
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.season_summary_action)
            .setView(scrollView)
            .setPositiveButton(R.string.share_action) { _, _ ->
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summaryText.text.toString())
                }
                runCatching {
                    startActivity(Intent.createChooser(sendIntent, string(R.string.share_action)))
                }.onFailure { showToast(R.string.share_failed) }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
        refresh()
    }

    /**
     * Voice dictation into [target] via the system recognizer intent in the
     * app's presentation language. Intent-based (no RECORD_AUDIO permission;
     * the system recognizer handles the microphone). Where no recognizer is
     * available the launch fails gracefully with a toast.
     */
    private fun launchVoiceInput(target: EditText) {
        voiceTarget = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, presentationLocale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, string(R.string.voice_input_prompt))
        }
        runCatching { voiceInputLauncher.launch(intent) }.onFailure {
            voiceTarget = null
            showToast(R.string.voice_not_available)
        }
    }

    private fun sharePartyKhata() {
        val farmId = currentFarmId ?: return
        val partyId = khataPartyId ?: return
        val party = service.party(farmId, partyId) ?: return
        val ledger = service.partyLedger(farmId, partyId)
        val currency = currentFarmCurrency()
        val balanceLine = when {
            ledger.summary.toReceiveMinor > 0 -> string(
                R.string.khata_headline_to_receive_format,
                formatMoney(currency, ledger.summary.toReceiveMinor)
            )
            ledger.summary.toPayMinor > 0 -> string(
                R.string.khata_headline_to_pay_format,
                formatMoney(currency, ledger.summary.toPayMinor)
            )
            else -> string(
                R.string.khata_headline_settled_format,
                formatMoney(currency, 0L)
            )
        }
        val now = OffsetDateTime.now(deviceZone)
        val entryLines = ledger.entries.map { entry ->
            val actionText = when (entry.sourceType) {
                PartyLedgerEntryType.SALE -> string(R.string.khata_entry_sold_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PURCHASE -> string(R.string.khata_entry_bought_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PAYMENT_RECEIVED -> string(R.string.khata_entry_received_format, formatMoney(currency, entry.amountMinor))
                PartyLedgerEntryType.PAYMENT_MADE -> string(R.string.khata_entry_paid_format, formatMoney(currency, entry.amountMinor))
            }
            val gregorianDate = if (timePresentation.isToday(deviceZone, entry.occurredAt, now)) {
                string(
                    R.string.today_time_format,
                    string(R.string.today_label),
                    timePresentation.shortTime(presentationLocale, deviceZone, entry.occurredAt)
                )
            } else {
                timePresentation.displayDateTime(presentationLocale, deviceZone, entry.occurredAt)
            }
            val dateText = timePresentation.formatWithCalendar(
                presentationLocale, deviceZone, entry.occurredAt, dateCalendarDisplay, gregorianDate,
            )
            val descriptionParts = mutableListOf<String>()
            if (entry.description.isNotBlank()) descriptionParts += entry.description
            if (entry.sourceType == PartyLedgerEntryType.SALE) {
                service.loadFarm(farmId)?.productSaleDetails
                    ?.firstOrNull { it.tradeId == entry.tradeId }
                    ?.let { prodDetail ->
                        val product = service.product(farmId, prodDetail.productId)
                        if (product != null) {
                            descriptionParts += string(
                                R.string.khata_product_sale_detail_format,
                                product.name,
                                prodDetail.normalizedQuantity().toPlainString(),
                                productUnitLabel(prodDetail.unit, prodDetail.customUnitLabel),
                                formatMoney(currency, prodDetail.rateMinor)
                            )
                        }
                    }
            }
            KhataShareEntryLine(
                actionText = actionText,
                dateText = dateText,
                balanceText = string(
                    R.string.ledger_entry_balance_after_format,
                    partyBalanceSemantics(currency, entry.runningBalanceMinor)
                ),
                description = descriptionParts.joinToString("\n"),
            )
        }
        val subtitle = if (party.contact.isNotBlank()) {
            "${FarmLabels.partyRole(this, party.role)} · ${party.contact}"
        } else {
            FarmLabels.partyRole(this, party.role)
        }
        val shareText = buildPartyKhataShareText(
            title = string(R.string.khata_share_title_format, party.name),
            subtitle = subtitle,
            balanceLine = balanceLine,
            entries = entryLines,
            interestLines = khataInterestLines(farmId, party.id, currency),
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            startActivity(Intent.createChooser(sendIntent, string(R.string.share_khata_action)))
        }.onFailure {
            showToast(R.string.share_failed)
        }
    }

    private fun closePartyKhata() {
        khataPartyId = null
        updateHisabKitabChromeVisibility(false)
        renderHisabKitab()
    }

    private fun updateHisabKitabChromeVisibility(khataActive: Boolean) {
        val chromeVisibility = if (khataActive) View.GONE else View.VISIBLE
        khataOverviewContainer.visibility = chromeVisibility
        // The empty-state message and the Add party CTA live inside the khata
        // overview chrome; they must track the chrome visibility just like the
        // overview container itself, otherwise the empty state renders with a
        // header and no visible action. (Regained in UX redesign refactor.)
        partiesEmptyText.visibility = chromeVisibility
        addPartyButton.visibility = chromeVisibility
        partyKhataContainer.visibility = if (khataActive) View.VISIBLE else View.GONE
    }

    private fun setKhataFilter(filter: KhataFilter) {
        currentKhataFilter = filter
        syncKhataFilterSelection()
    }

    private fun syncKhataFilterSelection() {
        khataFilterSuppressed = true
        when (currentKhataFilter) {
            KhataFilter.ALL -> khataFilterAllRadio.isChecked = true
            KhataFilter.TO_RECEIVE -> khataFilterToReceiveRadio.isChecked = true
            KhataFilter.TO_PAY -> khataFilterToPayRadio.isChecked = true
        }
        khataFilterSuppressed = false
    }

    private fun partyBalanceSemantics(currency: String, balanceMinor: Long): String = when {
        balanceMinor > 0 -> string(R.string.you_should_receive_format, formatMoney(currency, balanceMinor))
        balanceMinor < 0 -> string(R.string.you_should_pay_format, formatMoney(currency, kotlin.math.abs(balanceMinor)))
        else -> string(R.string.net_settled_label)
    }

    private fun openTradeFromKhata(tradeId: String) {
        val farmId = currentFarmId ?: return
        val trade = service.trade(farmId, tradeId) ?: return
        partyKhataContainer.visibility = View.GONE
        openTradeEditorForTrade(trade)
    }

    private fun openSettlementFromKhata(settlementId: String, tradeId: String) {
        val farmId = currentFarmId ?: return
        val settlement = service.settlement(farmId, settlementId) ?: return
        if (service.trade(farmId, tradeId) == null) return
        settlementTargetTradeId = tradeId
        partyKhataContainer.visibility = View.GONE
        tradeEditorContainer.visibility = View.GONE
        settlementEditorContainer.visibility = View.VISIBLE
        settlementEditorState = null
        settlementEditorBaseline = null
        editSettlementForm(settlement)
    }

    private fun restoreKhataFrom(bundle: Bundle?) {
        if (bundle == null) return
        bundle.getString(STATE_KHATA_FILTER)?.let { runCatching { KhataFilter.valueOf(it) }.getOrNull() }?.let {
            currentKhataFilter = it
            syncKhataFilterSelection()
        }
        val partyId = bundle.getString(STATE_KHATA_PARTY_ID) ?: return
        val farmId = currentFarmId ?: return
        if (service.party(farmId, partyId) == null) return
        khataPartyId = partyId
        updateHisabKitabChromeVisibility(true)
        val layeredEditor = tradeEditorState != null || settlementTargetTradeId != null || editingPartyId != null
        if (layeredEditor) {
            partyKhataContainer.visibility = View.GONE
        }
        renderPartyKhata()
    }

    private fun setPartyEditorVisible(visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        partyEditorTitle.visibility = visibility
        partyNameInput.visibility = visibility
        val roleLabel = findViewById<TextView>(R.id.partyRoleLabel)
        roleLabel.visibility = visibility
        partyRoleSpinner.visibility = visibility
        partyContactInput.visibility = visibility
        selectPartyContactButton.visibility = visibility
        partyNotesInput.visibility = visibility
        savePartyButton.visibility = visibility
        cancelPartyButton.visibility = visibility
        if (!visible) {
            // Closed editor = cleared form. Without this the hidden inputs
            // keep the last party's values and isPartyEditorDirty() stays
            // true forever (spurious discard prompts on later navigation).
            editingPartyId = null
            partyNameInput.setText("")
            partyContactInput.setText("")
            partyNotesInput.setText("")
            partyRoleSpinner.setSelection(
                FarmOrdering.partyRoles.indexOf(PartyRole.CUSTOMER).coerceAtLeast(0),
            )
            partyValidationMessageText.visibility = View.GONE
        }
        deletePartyButton.visibility = if (visible && editingPartyId != null) View.VISIBLE else View.GONE
    }

    private fun isPartyEditorDirty(): Boolean {
        val farmId = currentFarmId ?: return false
        val party = editingPartyId?.let { service.party(farmId, it) }
        return isPartyFormDirty(
            editingPartyId = editingPartyId,
            name = partyNameInput.text?.toString().orEmpty(),
            role = selectedPartyRole(),
            contact = partyContactInput.text?.toString().orEmpty(),
            notes = partyNotesInput.text?.toString().orEmpty(),
            persisted = party,
        )
    }

    private fun confirmDiscardPartyIfNeeded(action: () -> Unit) {
        if (isPartyEditorDirty()) {
            showDiscardDialog(action)
        } else {
            action()
        }
    }

    private fun selectedPartyRole(): PartyRole =
        FarmOrdering.partyRoles[partyRoleSpinner.selectedItemPosition.coerceIn(0, FarmOrdering.partyRoles.size - 1)]

    private fun createFarm() {
        if (!requireMutationsAllowed()) return
        val name = farmNameInput.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            showValidationMessage(FarmUiError.FARM_NAME_REQUIRED.resourceId)
            return
        }
        try {
            val farm = service.createFarm(name, createFarmCurrencyCode, createFarmActivities.toList())
            service.setCurrentFarmId(farm.id)
            localUserService.associateFarm(farm.id)
            currentFarmId = farm.id
            managedFarmId = farm.id
            createFarmActivities = emptySet()
            render()
            showToast(R.string.toast_farm_created)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "create farm failed")
        }
    }

    private fun addEntry() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val label = entryLabelInput.text?.toString()?.trim().orEmpty()
        if (label.isBlank()) {
            showValidationMessage(FarmUiError.ENTRY_LABEL_REQUIRED.resourceId)
            return
        }
        val quantity = entryQuantityInput.text?.toString()?.trim()?.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            showValidationMessage(FarmUiError.ENTRY_QUANTITY_POSITIVE_WHOLE.resourceId)
            return
        }
        try {
            val entry = FarmEntry(
                kind = selectedEntryKind(),
                label = label,
                quantity = quantity
            )
            service.addEntry(farmId, entry)
            entryLabelInput.setText("")
            entryQuantityInput.setText("")
            render()
            showToast(R.string.toast_entry_added)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "add entry failed")
        }
    }

    // --- Transaction editor -------------------------------------------------

    private fun openEditorForNew(
        type: TransactionType,
        titleRes: Int = R.string.transaction_editor_new_section,
        category: TransactionCategory? = null
    ) {
        val state = TransactionEditorState.create(
            type = type,
            occurredAt = OffsetDateTime.now(deviceZone),
            category = category
        )
        applyEditorState(state, baseline = state, titleOverride = titleRes)
    }

    private fun openEditorForTransaction(transaction: FarmTransaction) {
        val state = TransactionEditorState(
            mode = TransactionEditorMode.EDIT,
            transactionId = transaction.id,
            type = transaction.type,
            category = transaction.category,
            activity = transaction.activity,
            amountText = moneyFormatter.toEditFieldValue(presentationLocale, farmCurrencyOf(transaction), transaction.amountMinor),
            description = transaction.description,
            occurredAt = transaction.occurredAt
        )
        applyEditorState(state, baseline = state)
    }

    private fun farmCurrencyOf(transaction: FarmTransaction): String {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        return farm?.currencyCode ?: FarmState.DEFAULT_CURRENCY_CODE
    }

    private fun applyEditorState(
        state: TransactionEditorState,
        baseline: TransactionEditorState,
        titleOverride: Int? = null
    ) {
        editorState = state
        editorBaseline = baseline
        transactionEditorTitle.text = string(
            titleOverride
                ?: if (state.mode == TransactionEditorMode.CREATE) R.string.transaction_editor_new_section
                else R.string.transaction_editor_edit_section
        )
        syncTypeListenersSuppressed = true
        transactionTypeIncomeRadio.isChecked = state.type == TransactionType.INCOME
        transactionTypeExpenseRadio.isChecked = state.type == TransactionType.EXPENSE
        syncTypeListenersSuppressed = false
        refreshCategoryChoices(state.type)
        val categoryIndex = transactionCategoryChoices(state.type).indexOf(state.category).coerceAtLeast(0)
        transactionCategorySpinner.setSelection(categoryIndex)
        refreshActivityChoices(state.activity)
        val activityIndex = transactionActivityChoices().indexOf(state.activity).coerceAtLeast(0)
        transactionActivitySpinner.setSelection(activityIndex)
        transactionAmountInput.setText(state.amountText)
        transactionDescriptionInput.setText(state.description)
        updateDateTimeDisplay()
        saveTransactionButton.text = string(saveActionRes(state))
        deleteTransactionButton.visibility =
            if (state.mode == TransactionEditorMode.EDIT) View.VISIBLE else View.GONE
        validationMessageText.visibility = View.GONE
        transactionEditorContainer.visibility = View.VISIBLE
        if (state.mode == TransactionEditorMode.CREATE) {
            transactionAmountInput.requestFocus()
            scrollEditorIntoView()
        }
    }

    private fun closeEditor() {
        editorState = null
        editorBaseline = null
        transactionEditorContainer.visibility = View.GONE
        validationMessageText.visibility = View.GONE
        transactionAmountInput.setText("")
        transactionDescriptionInput.setText("")
    }

    private fun cancelEditing() {
        if (isEditorDirty()) {
            showDiscardDialog { closeEditor() }
        } else {
            closeEditor()
        }
    }

    private fun confirmDiscardIfNeeded(action: () -> Unit) {
        if (editorState != null && isEditorDirty()) {
            showDiscardDialog {
                closeEditor()
                action()
            }
        } else {
            action()
        }
    }

    private fun isEditorDirty(): Boolean {
        val baseline = editorBaseline ?: return false
        val current = currentEditorState() ?: return false
        return current != baseline
    }

    private fun currentEditorState(): TransactionEditorState? {
        val state = editorState ?: return null
        return state.copy(
            type = selectedTransactionType(),
            category = selectedTransactionCategory(),
            activity = selectedTransactionActivity(),
            amountText = transactionAmountInput.text?.toString().orEmpty(),
            description = transactionDescriptionInput.text?.toString().orEmpty()
        )
    }

    private fun onTransactionTypeChanged(type: TransactionType) {
        if (syncTypeListenersSuppressed) return
        val state = editorState ?: return
        val categories = transactionCategoryChoices(type)
        refreshCategoryChoices(type)
        val updated = state.copy(type = type, category = categories.first())
        editorState = updated
        transactionCategorySpinner.setSelection(0)
        saveTransactionButton.text = string(saveActionRes(updated))
    }

    private fun showRecordDateTimePicker(
        initialDateTime: OffsetDateTime,
        onDateTimeSelected: (OffsetDateTime) -> Unit
    ) {
        val date = initialDateTime.atZoneSameInstant(deviceZone).toLocalDate()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val time = initialDateTime.atZoneSameInstant(deviceZone).toLocalTime()
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        val selected = java.time.LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute)
                            .atZone(deviceZone)
                            .toOffsetDateTime()
                        onDateTimeSelected(selected)
                    },
                    time.hour,
                    time.minute,
                    false
                ).show()
            },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        ).show()
    }

    private fun showQuickSaleDialog(
        preselectedCustomerId: String? = null,
        preselectedProductId: String? = null,
        prefilledRateMinor: Long? = null
    ) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val recentCustomerIds = ProductSaleHistory.recentCustomerIds(farm)
        val customers = service.parties(farmId)
            .filter { it.role.compatibleWith(TradeType.SALE) }
            .sortedWith(compareBy<Party> { recentCustomerIds.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE }.thenBy { it.name.lowercase() })
        if (customers.isEmpty()) {
            showQuickCustomerDialog { customer ->
                showQuickSaleDialog(preselectedCustomerId = customer.id, preselectedProductId = preselectedProductId, prefilledRateMinor = prefilledRateMinor)
            }
            return
        }
        val recentProductIds = ProductSaleHistory.recentProductIds(farm)
        val products = service.products(farmId)
            .sortedWith(compareBy<FarmProduct> { recentProductIds.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE }.thenBy { it.name.lowercase() })
        if (products.isEmpty()) {
            showProductCreationDialog { showQuickSaleDialog() }
            return
        }
        val selectableCustomers = customers.toMutableList()
        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val customerSpinner = Spinner(this)
        val customerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, selectableCustomers.map { it.name }.toMutableList())
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        customerSpinner.adapter = customerAdapter

        val addCustomerButton = Button(this).apply {
            text = string(R.string.quick_sale_add_customer)
            minHeight = dp(44)
        }
        val productSpinner = Spinner(this)
        productSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, products.map { product ->
            "${product.name} · ${productUnitLabel(product.defaultUnit, product.customUnitLabel)}"
        }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val saleActivityChoices = farmActivityChoicesForDialog()
        val saleActivitySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@FarmActivity,
                android.R.layout.simple_spinner_item,
                saleActivityChoices.map { activity ->
                    if (activity == null) string(R.string.transaction_activity_general_option)
                    else activityDisplayName(activity)
                }
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            visibility = if (saleActivityChoices.size > 1) View.VISIBLE else View.GONE
        }

        val customerBalanceText = TextView(this).apply {
            textSize = 13f
            setTextColor(getColor(R.color.receivableText))
            setPadding(0, dp(2), 0, dp(6))
        }

        val quantityInput = EditText(this).apply {
            hint = string(R.string.quick_sale_quantity)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val quantityVoiceButton = Button(this).apply {
            text = string(R.string.voice_input_action)
            minHeight = dp(44)
            setOnClickListener { launchVoiceInput(quantityInput) }
        }
        val rateInput = EditText(this).apply {
            hint = string(R.string.quick_sale_rate)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val rateVoiceButton = Button(this).apply {
            text = string(R.string.voice_input_action)
            minHeight = dp(44)
            setOnClickListener { launchVoiceInput(rateInput) }
        }
        val lastRateText = TextView(this).apply {
            textSize = 13f
            setTextColor(getColor(R.color.textSecondary))
            setPadding(0, dp(2), 0, dp(2))
        }
        var saleDueAt: OffsetDateTime? = null
        fun refreshDueButton(button: Button) {
            val due = saleDueAt
            button.text = if (due != null) {
                string(
                    R.string.due_date_set_format,
                    timePresentation.formatWithCalendar(
                        presentationLocale, deviceZone, due, dateCalendarDisplay,
                        timePresentation.displayDate(presentationLocale, deviceZone, due),
                    ),
                )
            } else {
                string(R.string.due_date_not_set)
            }
        }
        val dueButton = Button(this).apply {
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(saleDueAt ?: OffsetDateTime.now(deviceZone)) { picked ->
                    saleDueAt = picked
                    refreshDueButton(this)
                }
            }
            setOnLongClickListener {
                if (saleDueAt == null) {
                    false
                } else {
                    saleDueAt = null
                    refreshDueButton(this)
                    true
                }
            }
        }
        refreshDueButton(dueButton)
        val interestInput = EditText(this).apply {
            hint = string(R.string.interest_rate_hint)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        var pendingSalePhoto: File? = null
        val salePhotoButton = Button(this).apply {
            text = string(R.string.photo_attach_action)
            minHeight = dp(44)
            setOnClickListener {
                launchPhotoCapture { captured ->
                    if (captured == null) {
                        showToast(R.string.photo_capture_failed)
                    } else {
                        pendingSalePhoto?.delete()
                        pendingSalePhoto = captured
                        text = string(R.string.photo_attached_label)
                    }
                }
            }
        }
        val unitText = TextView(this).apply {
            textSize = 13f
            setTextColor(getColor(R.color.textSecondary))
        }

        val summaryTile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@FarmActivity, R.drawable.bg_metric_tile)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
            layoutParams = lp
        }
        val summaryText = TextView(this).apply {
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        summaryTile.addView(summaryText)

        val paymentGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val paidRadio = RadioButton(this).apply { text = string(R.string.quick_sale_paid) }
        val creditRadio = RadioButton(this).apply { text = string(R.string.quick_sale_credit) }
        val partialRadio = RadioButton(this).apply { text = string(R.string.quick_sale_partial) }
        paymentGroup.addView(paidRadio)
        paymentGroup.addView(creditRadio)
        paymentGroup.addView(partialRadio)
        paidRadio.isChecked = true

        val partialInput = EditText(this).apply {
            hint = string(R.string.quick_sale_partial_amount)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            visibility = View.GONE
        }

        var saleOccurredAt = OffsetDateTime.now(deviceZone)
        val dateTimeButton = Button(this).apply {
            text = string(R.string.record_change_date_time)
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(saleOccurredAt) { selected ->
                    saleOccurredAt = selected
                    text = timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, selected, dateCalendarDisplay)
                }
            }
        }

        content.addView(labelText(R.string.quick_sale_customer))
        content.addView(customerSpinner)
        content.addView(addCustomerButton)
        content.addView(customerBalanceText)
        content.addView(labelText(R.string.quick_sale_product))
        content.addView(productSpinner)
        content.addView(labelText(R.string.transaction_activity_label))
        content.addView(saleActivitySpinner)
        content.addView(quantityInput)
        content.addView(quantityVoiceButton)
        content.addView(unitText)
        content.addView(rateInput)
        content.addView(rateVoiceButton)
        content.addView(lastRateText)
        content.addView(dueButton)
        content.addView(interestInput)
        content.addView(salePhotoButton)
        content.addView(summaryTile)
        content.addView(paymentGroup)
        content.addView(partialInput)
        content.addView(dateTimeButton)

        var rateEdited = prefilledRateMinor != null
        var suppressRateEdit = false
        fun selectedCustomer(): Party? = selectableCustomers.getOrNull(customerSpinner.selectedItemPosition)
        fun selectedProduct(): FarmProduct? = products.getOrNull(productSpinner.selectedItemPosition)
        fun refreshRateSuggestion() {
            val customerId = selectedCustomer()?.id
            val productId = selectedProduct()?.id ?: return
            val currentFarm = service.loadFarm(farmId) ?: return
            val latest = if (customerId != null) {
                ProductSaleHistory.latestSaleRateForCustomerAndProduct(currentFarm, customerId, productId)
                    ?: ProductSaleHistory.latestSaleRateForProduct(currentFarm, productId)
            } else {
                ProductSaleHistory.latestSaleRateForProduct(currentFarm, productId)
            }
            val hintText = if (latest != null) {
                string(
                    R.string.quick_sale_last_rate_format,
                    formatMoney(currentFarmCurrency(), latest.rateMinor),
                    timePresentation.formatWithCalendar(
                        presentationLocale, deviceZone, latest.occurredAt, dateCalendarDisplay,
                        timePresentation.displayDate(presentationLocale, deviceZone, latest.occurredAt),
                    ),
                )
            } else {
                ""
            }
            val trendText = buildRecentRatesText(
                string(R.string.quick_sale_recent_rates_label),
                ProductSaleHistory.recentSaleRatesForContext(currentFarm, customerId, productId).map { entry ->
                    formatMoney(currentFarmCurrency(), entry.rateMinor) to
                        timePresentation.formatWithCalendar(
                            presentationLocale, deviceZone, entry.occurredAt, dateCalendarDisplay,
                            timePresentation.displayDate(presentationLocale, deviceZone, entry.occurredAt),
                        )
                },
            )
            lastRateText.text = if (trendText.isEmpty()) hintText else hintText + "\n" + trendText
            if (rateEdited || latest == null) return
            suppressRateEdit = true
            rateInput.setText(moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), latest.rateMinor))
            rateInput.setSelection(rateInput.text?.length ?: 0)
            suppressRateEdit = false
        }
        fun refreshCustomerBalance() {
            val customer = selectedCustomer() ?: return
            val summary = service.partyLedgerSummary(farmId, customer.id)
            customerBalanceText.text = if (summary.toReceiveMinor > 0) {
                string(
                    R.string.quick_sale_customer_balance_format,
                    formatMoney(currentFarmCurrency(), summary.toReceiveMinor)
                )
            } else {
                ""
            }
        }
        fun refreshSummary() {
            val product = selectedProduct() ?: return
            unitText.text = productUnitLabel(product.defaultUnit, product.customUnitLabel)
            val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty())
            val rate = moneyInputParser.parse(presentationLocale, currentFarmCurrency(), rateInput.text?.toString().orEmpty())
            if (quantity == null || rate !is MoneyInputResult.Valid) {
                summaryText.text = ""
                return
            }
            val total = runCatching {
                ProductSaleDetail("preview", product.id, quantity, product.defaultUnit, product.customUnitLabel, rate.amountMinor).totalMinor()
            }.getOrNull() ?: run {
                summaryText.text = ""
                return
            }
            val paid = when {
                paidRadio.isChecked -> total
                creditRadio.isChecked -> 0L
                else -> (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), partialInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor
            }
            summaryText.text = if (paid == null || paid > total) {
                string(R.string.quick_sale_total_format, formatMoney(currentFarmCurrency(), total))
            } else {
                string(
                    R.string.quick_sale_summary_format,
                    formatMoney(currentFarmCurrency(), total),
                    when {
                        paid == total -> string(R.string.quick_sale_paid_summary)
                        paid == 0L -> string(R.string.quick_sale_credit_summary)
                        else -> string(
                            R.string.quick_sale_partial_summary,
                            formatMoney(currentFarmCurrency(), paid),
                            formatMoney(currentFarmCurrency(), total - paid)
                        )
                    }
                )
            }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = refreshSummary()
            override fun afterTextChanged(text: Editable?) = Unit
        }
        quantityInput.addTextChangedListener(watcher)
        rateInput.addTextChangedListener(watcher)
        rateInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                if (!suppressRateEdit) rateEdited = true
                refreshSummary()
            }
            override fun afterTextChanged(text: Editable?) = Unit
        })
        customerSpinner.onItemSelectedListener = simpleItemSelectedListener {
            refreshCustomerBalance()
            refreshRateSuggestion()
            refreshSummary()
        }
        productSpinner.onItemSelectedListener = simpleItemSelectedListener {
            refreshRateSuggestion()
            refreshSummary()
        }
        partialRadio.setOnCheckedChangeListener { _, checked ->
            partialInput.visibility = if (checked) View.VISIBLE else View.GONE
            refreshSummary()
        }
        partialInput.addTextChangedListener(watcher)
        addCustomerButton.setOnClickListener {
            showQuickCustomerDialog { customer ->
                selectableCustomers.add(0, customer)
                customerAdapter.clear()
                customerAdapter.addAll(selectableCustomers.map { it.name })
                customerAdapter.notifyDataSetChanged()
                customerSpinner.setSelection(0)
            }
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.quick_sale_title)
            .setView(scrollView)
            .setPositiveButton(R.string.quick_sale_save, null)
            .setNeutralButton(R.string.quick_sale_add_product) { _, _ -> showProductCreationDialog { showQuickSaleDialog() } }
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnDismissListener {
            pendingSalePhoto?.delete()
            pendingSalePhoto = null
        }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val product = selectedProduct() ?: return@setOnClickListener
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty())
                    ?: return@setOnClickListener showToast(R.string.quick_sale_quantity_invalid)
                val rate = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), rateInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)
                    ?: return@setOnClickListener showToast(R.string.quick_sale_rate_invalid)
                val total = runCatching {
                    ProductSaleDetail("preview", product.id, quantity, product.defaultUnit, product.customUnitLabel, rate.amountMinor).totalMinor()
                }.getOrElse { return@setOnClickListener showToast(R.string.quick_sale_total_invalid) }
                val paid = when {
                    paidRadio.isChecked -> total
                    creditRadio.isChecked -> 0L
                    else -> (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), partialInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor
                        ?: return@setOnClickListener showToast(R.string.quick_sale_partial_invalid)
                }
                if (paid > total) return@setOnClickListener showToast(R.string.quick_sale_partial_invalid)
                val interestBps = parseInterestRateBps(interestInput.text?.toString().orEmpty())
                    ?: return@setOnClickListener showToast(R.string.error_interest_rate_invalid)
                try {
                    val savedTrade = service.addProductSale(
                        farmId = farmId,
                        partyId = selectedCustomer()!!.id,
                        productId = product.id,
                        quantity = quantity,
                        rateMinor = rate.amountMinor,
                        initialPaymentMinor = paid,
                        occurredAt = saleOccurredAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                        activity = saleActivityChoices.getOrNull(saleActivitySpinner.selectedItemPosition),
                        dueAt = saleDueAt?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                        interestAnnualRateBps = interestBps,
                    )
                    syncDueReminder(farmId, savedTrade.id)
                    pendingSalePhoto?.let { attachCapturedPhoto(it, farmId, savedTrade.id); pendingSalePhoto = null }
                    dialog.dismiss()
                    render()
                    showQuickSaleSavedDialog(selectedCustomer()!!.id, product.id, rate.amountMinor)
                } catch (exception: Exception) {
                    showUnexpectedFailure(exception, "save quick sale failed")
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
        customerSpinner.setSelection(selectableCustomers.indexOfFirst { it.id == preselectedCustomerId }.coerceAtLeast(0))
        productSpinner.setSelection(products.indexOfFirst { it.id == preselectedProductId }.coerceAtLeast(0))
        if (prefilledRateMinor != null) {
            suppressRateEdit = true
            rateInput.setText(moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), prefilledRateMinor))
            suppressRateEdit = false
        }
        refreshCustomerBalance()
        refreshRateSuggestion()
        refreshSummary()
    }

    private fun showQuickCustomerDialog(afterCreate: (Party) -> Unit) {
        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)
        val nameInput = EditText(this).apply { hint = string(R.string.quick_sale_customer_name) }
        val phoneInput = EditText(this).apply {
            hint = string(R.string.quick_sale_customer_phone)
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        content.addView(nameInput)
        content.addView(phoneInput)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.quick_sale_add_customer)
            .setView(scrollView)
            .setPositiveButton(R.string.action_ok, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val farmId = currentFarmId ?: return@setOnClickListener
                val name = nameInput.text?.toString()?.trim().orEmpty()
                if (name.isBlank()) return@setOnClickListener showToast(R.string.quick_sale_customer_name_required)
                try {
                    val customer = service.addParty(
                        farmId,
                        PartyDraft(name = name, role = PartyRole.CUSTOMER, contact = phoneInput.text?.toString()?.trim().orEmpty())
                    )
                    dialog.dismiss()
                    afterCreate(customer)
                } catch (exception: Exception) {
                    Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showSupplyPurchaseDialog() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val supplies = service.supplies(farmId)
        if (supplies.isEmpty()) {
            showSupplyCreationDialog { showSupplyPurchaseDialog() }
            return
        }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val supplySpinner = Spinner(this)
        supplySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, supplies.map { it.name })
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        val quantityInput = EditText(this).apply { hint = string(R.string.supply_quantity); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val unitText = TextView(this)
        val costInput = EditText(this).apply { hint = string(R.string.supply_cost); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val noteInput = EditText(this).apply { hint = string(R.string.supply_note) }
        content.addView(supplySpinner); content.addView(quantityInput); content.addView(unitText); content.addView(costInput); content.addView(noteInput)
        fun refreshUnit() { supplies.getOrNull(supplySpinner.selectedItemPosition)?.let { unitText.text = supplyUnitLabel(it.unit, it.customUnitLabel) } }
        supplySpinner.onItemSelectedListener = simpleItemSelectedListener { refreshUnit() }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.supply_purchase_title).setView(content)
            .setNeutralButton(R.string.supply_add) { _, _ -> showSupplyCreationDialog { showSupplyPurchaseDialog() } }
            .setPositiveButton(R.string.action_ok, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val supply = supplies.getOrNull(supplySpinner.selectedItemPosition) ?: return@setOnClickListener
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.supply_quantity_invalid)
                val cost = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), costInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor
                    ?: return@setOnClickListener showToast(R.string.supply_cost_invalid)
                try {
                    service.addSupplyPurchase(
                        farmId, supply.id, quantity, supply.unit, cost, TransactionCategory.SUPPLIES,
                        OffsetDateTime.now(deviceZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                        noteInput.text?.toString().orEmpty().ifBlank { supply.name }
                    )
                    dialog.dismiss(); render(); showToast(R.string.supply_saved)
                } catch (exception: Exception) { Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show() }
            }
        }
        dialog.show(); refreshUnit()
    }

    private fun showSupplierPurchaseDialog(targetSupplyId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val supplies = service.supplies(farmId)
        if (supplies.isEmpty()) return showSupplyCreationDialog { showSupplierPurchaseDialog(targetSupplyId) }
        val suppliers = service.parties(farmId).filter { it.role.compatibleWith(TradeType.PURCHASE) }
        if (suppliers.isEmpty()) return showSupplierCreationDialog { showSupplierPurchaseDialog(targetSupplyId) }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val supplierSpinner = Spinner(this)
        supplierSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suppliers.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        val supplySpinner = Spinner(this)
        supplySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, supplies.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetSupplyId != null) {
            val idx = supplies.indexOfFirst { it.id == targetSupplyId }
            if (idx >= 0) supplySpinner.setSelection(idx)
        }
        val purchaseActivityChoices = farmActivityChoicesForDialog()
        val purchaseActivitySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@FarmActivity,
                android.R.layout.simple_spinner_item,
                purchaseActivityChoices.map { activity ->
                    if (activity == null) string(R.string.transaction_activity_general_option)
                    else activityDisplayName(activity)
                }
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            visibility = if (purchaseActivityChoices.size > 1) View.VISIBLE else View.GONE
        }
        val quantityInput = EditText(this).apply { hint = string(R.string.supply_quantity); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val costInput = EditText(this).apply { hint = string(R.string.supply_cost); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val paidInput = EditText(this).apply { hint = string(R.string.supplier_payment_now); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; visibility = View.GONE }
        var purchaseDueAt: OffsetDateTime? = null
        fun refreshPurchaseDueButton(button: Button) {
            val due = purchaseDueAt
            button.text = if (due != null) {
                string(
                    R.string.due_date_set_format,
                    timePresentation.formatWithCalendar(
                        presentationLocale, deviceZone, due, dateCalendarDisplay,
                        timePresentation.displayDate(presentationLocale, deviceZone, due),
                    ),
                )
            } else {
                string(R.string.due_date_not_set)
            }
        }
        val purchaseDueButton = Button(this).apply {
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(purchaseDueAt ?: OffsetDateTime.now(deviceZone)) { picked ->
                    purchaseDueAt = picked
                    refreshPurchaseDueButton(this)
                }
            }
            setOnLongClickListener {
                if (purchaseDueAt == null) {
                    false
                } else {
                    purchaseDueAt = null
                    refreshPurchaseDueButton(this)
                    true
                }
            }
        }
        refreshPurchaseDueButton(purchaseDueButton)
        val purchaseInterestInput = EditText(this).apply { hint = string(R.string.interest_rate_hint); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        var purchasePendingPhoto: File? = null
        val purchasePhotoButton = Button(this).apply {
            text = string(R.string.photo_attach_action)
            minHeight = dp(44)
            setOnClickListener {
                launchPhotoCapture { captured ->
                    if (captured == null) {
                        showToast(R.string.photo_capture_failed)
                    } else {
                        purchasePendingPhoto?.delete()
                        purchasePendingPhoto = captured
                        text = string(R.string.photo_attached_label)
                    }
                }
            }
        }
        val stateGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val paid = RadioButton(this).apply { text = string(R.string.supplier_payment_state_paid) }
        val credit = RadioButton(this).apply { text = string(R.string.supplier_payment_state_credit) }
        val partial = RadioButton(this).apply { text = string(R.string.supplier_payment_state_partial) }
        stateGroup.addView(paid); stateGroup.addView(credit); stateGroup.addView(partial); paid.isChecked = true
        val summary = TextView(this).apply { setTypeface(typeface, android.graphics.Typeface.BOLD) }
        content.addView(supplierSpinner); content.addView(supplySpinner); content.addView(labelText(R.string.transaction_activity_label)); content.addView(purchaseActivitySpinner); content.addView(quantityInput); content.addView(costInput); content.addView(stateGroup); content.addView(paidInput); content.addView(purchaseDueButton); content.addView(purchaseInterestInput); content.addView(purchasePhotoButton); content.addView(summary)
        fun refreshSummary() {
            val cost = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), costInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor ?: return
            val paidNow = if (paid.isChecked) cost else if (credit.isChecked) 0L else (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), paidInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor ?: 0L
            summary.text = string(R.string.quick_sale_summary_format, formatMoney(currentFarmCurrency(), cost), string(R.string.supplier_payment_balance_format, formatMoney(currentFarmCurrency(), cost - paidNow)))
        }
        costInput.addTextChangedListener(object : TextWatcher { override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit; override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = refreshSummary(); override fun afterTextChanged(e: Editable?) = Unit })
        paidInput.addTextChangedListener(object : TextWatcher { override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit; override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = refreshSummary(); override fun afterTextChanged(e: Editable?) = Unit })
        partial.setOnCheckedChangeListener { _, checked -> paidInput.visibility = if (checked) View.VISIBLE else View.GONE; refreshSummary() }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.supply_purchase_title).setView(content).setNeutralButton(R.string.supplier_add) { _, _ -> showSupplierCreationDialog { showSupplierPurchaseDialog(targetSupplyId) } }.setPositiveButton(R.string.action_ok, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnDismissListener { purchasePendingPhoto?.delete(); purchasePendingPhoto = null }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val supply = supplies[supplySpinner.selectedItemPosition]
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.supply_quantity_invalid)
                val cost = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), costInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor ?: return@setOnClickListener showToast(R.string.supply_cost_invalid)
                val paidNow = if (paid.isChecked) cost else if (credit.isChecked) 0L else (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), paidInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor ?: return@setOnClickListener showToast(R.string.supply_cost_invalid)
                val interestBps = parseInterestRateBps(purchaseInterestInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.error_interest_rate_invalid)
                try { val savedTrade = service.addSupplierPurchase(farmId, suppliers[supplierSpinner.selectedItemPosition].id, supply.id, quantity, supply.unit, cost, paidNow, OffsetDateTime.now(deviceZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), supply.name, purchaseActivityChoices.getOrNull(purchaseActivitySpinner.selectedItemPosition), dueAt = purchaseDueAt?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), interestAnnualRateBps = interestBps); syncDueReminder(farmId, savedTrade.id); purchasePendingPhoto?.let { attachCapturedPhoto(it, farmId, savedTrade.id); purchasePendingPhoto = null }; dialog.dismiss(); render(); showToast(R.string.supply_saved) } catch (exception: Exception) { Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show() }
            }
        }
        dialog.show()
    }

    private fun showSupplierCreationDialog(afterCreate: (Party) -> Unit) {
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val name = EditText(this).apply { hint = string(R.string.quick_sale_customer_name) }
        val phone = EditText(this).apply { hint = string(R.string.quick_sale_customer_phone); inputType = android.text.InputType.TYPE_CLASS_PHONE }
        content.addView(name); content.addView(phone)
        val dialog = AlertDialog.Builder(this).setTitle(R.string.supplier_add).setView(content).setPositiveButton(R.string.action_ok, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnShowListener { dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { val farmId = currentFarmId ?: return@setOnClickListener; val value = name.text?.toString()?.trim().orEmpty(); if (value.isBlank()) return@setOnClickListener showToast(R.string.quick_sale_customer_name_required); val supplier = service.addParty(farmId, PartyDraft(value, PartyRole.SUPPLIER, phone.text?.toString()?.trim().orEmpty())); dialog.dismiss(); afterCreate(supplier) } }
        dialog.show()
    }

    private fun showSupplierPaymentDialog(targetPartyId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val suppliers = service.parties(farmId).filter { it.role.compatibleWith(TradeType.PURCHASE) }
        if (suppliers.isEmpty()) return showToast(R.string.supplier_no_balance)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val spinner = Spinner(this); spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suppliers.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetPartyId != null) {
            val idx = suppliers.indexOfFirst { it.id == targetPartyId }
            if (idx >= 0) spinner.setSelection(idx)
        }
        val balance = TextView(this); val amount = EditText(this).apply { hint = string(R.string.received_money_amount); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }; val full = Button(this).apply { text = string(R.string.supplier_payment_full_amount); minHeight = dp(48) }
        content.addView(spinner); content.addView(balance); content.addView(amount); content.addView(full)
        fun refresh() { val value = service.partyLedgerSummary(farmId, suppliers[spinner.selectedItemPosition].id).toPayMinor; balance.text = string(R.string.supplier_payment_balance_format, formatMoney(currentFarmCurrency(), value)); full.isEnabled = value > 0; full.setOnClickListener { amount.setText(moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), value)); amount.setSelection(amount.text?.length ?: 0) } }
        spinner.onItemSelectedListener = simpleItemSelectedListener { refresh() }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.supplier_payment_title).setView(content).setPositiveButton(R.string.action_ok, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnShowListener { dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { val value = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), amount.text?.toString().orEmpty()) as? MoneyInputResult.Valid)?.amountMinor ?: return@setOnClickListener showToast(R.string.received_money_amount_invalid); try { val recorded = service.recordSupplierPayment(farmId, suppliers[spinner.selectedItemPosition].id, value, OffsetDateTime.now(deviceZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)); recorded.map { it.tradeId }.distinct().forEach { syncDueReminder(farmId, it) }; dialog.dismiss(); render(); showToast(R.string.supplier_payment_saved) } catch (exception: Exception) { val message = if (exception.message?.contains("exceeds") == true) string(R.string.supplier_overpayment) else string(R.string.supplier_payment_failed); Toast.makeText(this, message, Toast.LENGTH_SHORT).show() } } }
        dialog.show(); refresh()
    }

    private fun showSupplyUsageDialog(targetSupplyId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val supplies = service.supplies(farmId)
        if (supplies.isEmpty()) return showToast(R.string.supply_empty)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val supplySpinner = Spinner(this)
        supplySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, supplies.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetSupplyId != null) {
            val idx = supplies.indexOfFirst { it.id == targetSupplyId }
            if (idx >= 0) supplySpinner.setSelection(idx)
        }
        val balanceText = TextView(this)
        val quantityInput = EditText(this).apply { hint = string(R.string.supply_quantity); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val noteInput = EditText(this).apply { hint = string(R.string.supply_note) }
        content.addView(supplySpinner); content.addView(balanceText); content.addView(quantityInput); content.addView(noteInput)
        fun refreshBalance() { supplies.getOrNull(supplySpinner.selectedItemPosition)?.let { balanceText.text = string(R.string.supply_remaining_format, it.name, formatQuantity(service.supplyAvailable(farmId, it.id))) } }
        supplySpinner.onItemSelectedListener = simpleItemSelectedListener { refreshBalance() }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.supply_usage_title).setView(content).setPositiveButton(R.string.action_ok, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val supply = supplies.getOrNull(supplySpinner.selectedItemPosition) ?: return@setOnClickListener
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.supply_quantity_invalid)
                try {
                    service.addSupplyUsage(farmId, SupplyUsageDraft(supply.id, quantity, supply.unit, OffsetDateTime.now(deviceZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), noteInput.text?.toString().orEmpty()))
                    dialog.dismiss(); render(); showToast(R.string.supply_used_saved)
                } catch (exception: Exception) {
                    if (exception.message?.contains("exceeds available") == true) showToast(R.string.supply_usage_too_high)
                    else Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show(); refreshBalance()
    }

    private fun showSupplyStockDialog() {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val usedSince = OffsetDateTime.now().minusDays(30)
        val message = if (farm.supplies.isEmpty()) string(R.string.supply_empty) else farm.supplies.sortedBy { it.name.lowercase() }.joinToString("\n\n") { supply ->
            val purchases = farm.supplyPurchaseDetails.filter { it.supplyId == supply.id }.sumOf { it.quantity }
            val used = farm.supplyUsages.filter { it.supplyId == supply.id }.sumOf { it.quantity }
            val recentUsed = farm.supplyQuantityUsedSince(supply.id, usedSince)
            val recentCount = farm.supplyUsageCountSince(supply.id, usedSince)
            string(R.string.supply_remaining_format, supply.name, formatQuantity(purchases.subtract(used))) +
                "\n" + string(R.string.supply_activity_format, formatQuantity(purchases), formatQuantity(used)) +
                if (recentCount > 0) {
                    "\n" + resources.getQuantityString(
                        R.plurals.supply_used_last_30_days_format,
                        recentCount,
                        formatQuantity(recentUsed),
                        supplyUnitLabel(supply.unit, supply.customUnitLabel),
                        recentCount,
                    )
                } else {
                    ""
                }
        }
        AlertDialog.Builder(this).setTitle(R.string.supply_stock_title).setMessage(message).setPositiveButton(R.string.action_done, null).show()
    }

    private fun showSupplyCreationDialog(afterSave: (FarmSupply) -> Unit) {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val suggestions = farm.activities.flatMap { FarmActivityCatalog.predefinedSupplies(it) }.distinctBy { it.name }

        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val nameInput = EditText(this).apply { hint = string(R.string.supply_name_hint) }
        val units = listOf(ProductUnit.KILOGRAM, ProductUnit.LITRE, ProductUnit.BAG, ProductUnit.PACKET, ProductUnit.BOTTLE, ProductUnit.PIECE, ProductUnit.MANA, ProductUnit.PATHI, ProductUnit.MURI)
        val unitSpinner = Spinner(this)
        unitSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units.map { supplyUnitLabel(it, "") })
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        if (suggestions.isNotEmpty()) {
            val suggestionSpinner = Spinner(this)
            val suggestionChoices = listOf(string(R.string.item_library_choose_suggestion)) + suggestions.map { it.name }
            suggestionSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suggestionChoices)
                .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            suggestionSpinner.onItemSelectedListener = simpleItemSelectedListener {
                val idx = suggestionSpinner.selectedItemPosition
                if (idx > 0) {
                    val suggestion = suggestions[idx - 1]
                    nameInput.setText(suggestion.name)
                    val unitIdx = units.indexOf(suggestion.defaultUnit)
                    if (unitIdx >= 0) unitSpinner.setSelection(unitIdx)
                }
            }
            content.addView(suggestionSpinner)
            suggestionSpinner.setPadding(0, 0, 0, dp(12))
        }

        content.addView(nameInput)
        content.addView(unitSpinner)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.supply_add)
            .setView(scrollView)
            .setPositiveButton(R.string.action_ok, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text?.toString()?.trim().orEmpty()
                if (name.isBlank()) return@setOnClickListener showToast(R.string.supply_name_required)
                try {
                    val supply = service.addSupply(farmId, name, units[unitSpinner.selectedItemPosition])
                    dialog.dismiss()
                    showToast(R.string.supply_add_saved)
                    afterSave(supply)
                } catch (exception: Exception) {
                    Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun renderFarmWork() {
        val farmId = currentFarmId ?: return
        val farm = service.loadFarm(farmId) ?: return

        // 1. Production Section
        val products = farm.products
        if (products.isEmpty()) {
            farmWorkNoProductsText.visibility = View.VISIBLE
            farmWorkProductionContainer.removeAllViews()
        } else {
            farmWorkNoProductsText.visibility = View.GONE
            farmWorkProductionContainer.removeAllViews()
            val today = OffsetDateTime.now(deviceZone).toLocalDate()
            val todayRecords = farm.productionForDay(today, deviceZone)

            products.forEach { product ->
                val records = todayRecords.filter { it.productId == product.id }
                val reconciliation = service.productionReconciliation(farmId, product.id, today, deviceZone)
                val unitLabel = productUnitLabel(product.defaultUnit, product.customUnitLabel)

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(this@FarmActivity, R.drawable.bg_today_card)
                    setPadding(dp(16), dp(16), dp(16), dp(16))
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(8)
                    }
                    layoutParams = params
                }

                // Title: Product name · Today
                val titleView = TextView(this).apply {
                    text = "${product.name} · ${string(R.string.today_label)}"
                    textSize = 18f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                }
                card.addView(titleView)

                // Today total produced headline
                val producedView = TextView(this).apply {
                    text = string(R.string.farm_work_today_production_headline, formatQuantity(reconciliation.produced), unitLabel)
                    textSize = 15f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setPadding(0, dp(4), 0, 0)
                }
                card.addView(producedView)

                // Sessions (Morning / Evening / Other) if any recorded
                val morningQty = records.firstOrNull { it.session == ProductionSession.MORNING }?.quantity
                val eveningQty = records.firstOrNull { it.session == ProductionSession.EVENING }?.quantity
                val otherQty = records.firstOrNull { it.session == ProductionSession.OTHER }?.quantity

                if (morningQty != null || eveningQty != null || otherQty != null) {
                    val sessionParts = mutableListOf<String>()
                    if (morningQty != null) sessionParts.add(string(R.string.farm_work_morning_label, "${formatQuantity(morningQty)} $unitLabel"))
                    if (eveningQty != null) sessionParts.add(string(R.string.farm_work_evening_label, "${formatQuantity(eveningQty)} $unitLabel"))
                    if (otherQty != null) sessionParts.add("${string(R.string.production_other)}: ${formatQuantity(otherQty)} $unitLabel")

                    val sessionView = TextView(this).apply {
                        text = sessionParts.joinToString("  ·  ")
                        textSize = 13f
                        setTextColor(getColor(R.color.textSecondary))
                        setPadding(0, dp(2), 0, 0)
                    }
                    card.addView(sessionView)
                }

                // Reconciliation section ("Where did it go? / कहाँ गयो?")
                val equationTitle = TextView(this).apply {
                    text = string(R.string.farm_work_where_went)
                    textSize = 14f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setPadding(0, dp(12), 0, dp(4))
                }
                card.addView(equationTitle)

                // Sold breakdown
                val soldText = string(R.string.farm_work_sold_label, "${formatQuantity(reconciliation.sold)} $unitLabel")
                val soldView = TextView(this).apply {
                    text = soldText
                    textSize = 13f
                }
                card.addView(soldView)

                // Allocations breakdown
                if (reconciliation.allocations.isNotEmpty()) {
                    val allocLines = reconciliation.allocations.map { (type, qty) ->
                        val label = when (type) {
                            ProductionAllocationType.HOME_USE -> string(R.string.production_home_use)
                            ProductionAllocationType.PROCESSING -> string(R.string.production_processing)
                            ProductionAllocationType.ANIMAL_FEED -> string(R.string.production_animal_feed)
                            ProductionAllocationType.WASTE -> string(R.string.production_waste)
                            ProductionAllocationType.OTHER -> string(R.string.production_other)
                        }
                        "$label: ${formatQuantity(qty)} $unitLabel"
                    }
                    val allocView = TextView(this).apply {
                        text = allocLines.joinToString("\n")
                        textSize = 13f
                        setPadding(0, dp(2), 0, 0)
                    }
                    card.addView(allocView)
                }

                // Production reconciliation status
                if (reconciliation.unitMismatch) {
                    val mismatchView = TextView(this).apply {
                        text = string(R.string.farm_work_unit_mismatch)
                        textSize = 13f
                        setTextColor(getColor(R.color.payableText))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setPadding(0, dp(6), 0, 0)
                    }
                    card.addView(mismatchView)
                } else if (reconciliation.unexplained > BigDecimal.ZERO) {
                    val unexplainedTile = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        background = ContextCompat.getDrawable(this@FarmActivity, R.drawable.bg_metric_tile)
                        setPadding(dp(12), dp(8), dp(12), dp(8))
                        gravity = android.view.Gravity.CENTER_VERTICAL
                        val p = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = dp(8) }
                        layoutParams = p
                    }
                    val warnText = TextView(this).apply {
                        text = string(R.string.farm_work_unexplained_label, "${formatQuantity(reconciliation.unexplained)} $unitLabel")
                        textSize = 13f
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setTextColor(getColor(R.color.payableText))
                        val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        layoutParams = lp
                    }
                    val reconcileBtn = Button(this).apply {
                        text = string(R.string.today_reconcile_action)
                        minHeight = dp(40)
                        setOnClickListener { showProductionAllocationDialog(product.id) }
                    }
                    unexplainedTile.addView(warnText)
                    unexplainedTile.addView(reconcileBtn)
                    card.addView(unexplainedTile)
                } else if (reconciliation.isInconsistent) {
                    val overAllocatedView = TextView(this).apply {
                        text = string(R.string.farm_work_over_allocated_label, "${formatQuantity(reconciliation.unexplained.abs())} $unitLabel")
                        textSize = 13f
                        setTextColor(getColor(R.color.payableText))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setPadding(0, dp(6), 0, 0)
                    }
                    card.addView(overAllocatedView)
                } else if (reconciliation.produced > BigDecimal.ZERO) {
                    val explainedView = TextView(this).apply {
                        text = string(R.string.farm_work_all_explained)
                        textSize = 13f
                        setTextColor(getColor(R.color.receivableText))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setPadding(0, dp(6), 0, 0)
                    }
                    card.addView(explainedView)
                }

                // Contextual action buttons for this product
                val actionRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val p = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(12) }
                    layoutParams = p
                }
                val recordBtn = Button(this).apply {
                    text = string(R.string.farm_work_record_production_action)
                    minHeight = dp(44)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    setOnClickListener { showProductionDialog(product.id) }
                }
                val explainBtn = Button(this).apply {
                    text = string(R.string.farm_work_explain_production_action)
                    minHeight = dp(44)
                    val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = dp(8)
                    }
                    layoutParams = lp
                    setOnClickListener { showProductionAllocationDialog(product.id) }
                }
                actionRow.addView(recordBtn)
                actionRow.addView(explainBtn)
                card.addView(actionRow)

                farmWorkProductionContainer.addView(card)
            }
        }

        // 2. Supplies Section
        val supplies = farm.supplies
        if (supplies.isEmpty()) {
            farmWorkNoSuppliesText.visibility = View.VISIBLE
            farmWorkSuppliesContainer.removeAllViews()
        } else {
            farmWorkNoSuppliesText.visibility = View.GONE
            farmWorkSuppliesContainer.removeAllViews()

            supplies.forEach { supply ->
                val purchases = farm.supplyPurchaseDetails.filter { it.supplyId == supply.id }.fold(BigDecimal.ZERO) { acc, d -> acc.add(d.quantity) }
                val used = farm.supplyUsages.filter { it.supplyId == supply.id }.fold(BigDecimal.ZERO) { acc, u -> acc.add(u.quantity) }
                val remaining = purchases.subtract(used)
                val unitLabel = supplyUnitLabel(supply.unit, supply.customUnitLabel)

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(this@FarmActivity, R.drawable.bg_today_card)
                    setPadding(dp(16), dp(16), dp(16), dp(16))
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(8)
                    }
                    layoutParams = params
                }

                // Top row: Supply name + Remaining quantity
                val topRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }
                val nameView = TextView(this).apply {
                    text = supply.name
                    textSize = 18f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    layoutParams = lp
                }
                val remainingView = TextView(this).apply {
                    text = string(R.string.farm_work_supply_remaining_format, formatQuantity(remaining), unitLabel)
                    textSize = 15f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(getColor(if (remaining > BigDecimal.ZERO) R.color.receivableText else R.color.textSecondary))
                }
                topRow.addView(nameView)
                topRow.addView(remainingView)
                card.addView(topRow)

                // Secondary movement summary
                val movementView = TextView(this).apply {
                    text = string(R.string.farm_work_supply_movement_format, "${formatQuantity(purchases)} $unitLabel", "${formatQuantity(used)} $unitLabel")
                    textSize = 13f
                    setTextColor(getColor(R.color.textSecondary))
                    setPadding(0, dp(4), 0, 0)
                }
                card.addView(movementView)

                // Contextual buttons: [Use] [Buy]
                val actionRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val p = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(12) }
                    layoutParams = p
                }
                val useBtn = Button(this).apply {
                    text = string(R.string.farm_work_use_supply_action)
                    minHeight = dp(44)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    setOnClickListener { showSupplyUsageDialog(supply.id) }
                }
                val buyBtn = Button(this).apply {
                    text = string(R.string.supply_purchase_action)
                    minHeight = dp(44)
                    val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = dp(8)
                    }
                    layoutParams = lp
                    setOnClickListener { showSupplierPurchaseDialog(supply.id) }
                }
                actionRow.addView(useBtn)
                actionRow.addView(buyBtn)
                card.addView(actionRow)

                farmWorkSuppliesContainer.addView(card)
            }
        }
    }

    private fun supplyUnitLabel(unit: ProductUnit, customLabel: String): String = when (unit) {
        ProductUnit.LITRE -> string(R.string.supply_unit_litre)
        ProductUnit.KILOGRAM -> string(R.string.supply_unit_kilogram)
        ProductUnit.PIECE -> string(R.string.supply_unit_piece)
        ProductUnit.BAG -> string(R.string.supply_unit_bag)
        ProductUnit.PACKET -> string(R.string.supply_unit_packet)
        ProductUnit.BOTTLE -> string(R.string.supply_unit_bottle)
        ProductUnit.MANA -> string(R.string.supply_unit_mana)
        ProductUnit.PATHI -> string(R.string.supply_unit_pathi)
        ProductUnit.MURI -> string(R.string.supply_unit_muri)
        ProductUnit.CUSTOM -> customLabel
    }

    private fun formatQuantity(quantity: BigDecimal): String = quantity.stripTrailingZeros().toPlainString()

    private fun showProductionDialog(targetProductId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val products = service.products(farmId)
        if (products.isEmpty()) {
            showProductCreationDialog { showProductionDialog(targetProductId) }
            return
        }
        val today = OffsetDateTime.now(deviceZone).toLocalDate()
        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val todaySummary = TextView(this).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            textSize = 14f
        }
        val productSpinner = Spinner(this)
        productSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, products.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetProductId != null) {
            val idx = products.indexOfFirst { it.id == targetProductId }
            if (idx >= 0) productSpinner.setSelection(idx)
        }
        val unitText = TextView(this).apply {
            textSize = 13f
            setTextColor(getColor(R.color.textSecondary))
        }
        val quantityInput = EditText(this).apply {
            hint = string(R.string.production_quantity)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val sessionGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        val morning = RadioButton(this).apply { text = string(R.string.production_morning) }
        val evening = RadioButton(this).apply { text = string(R.string.production_evening) }
        val other = RadioButton(this).apply { text = string(R.string.production_other) }
        sessionGroup.addView(morning)
        sessionGroup.addView(evening)
        sessionGroup.addView(other)
        morning.isChecked = true

        var prodOccurredAt = OffsetDateTime.now(deviceZone)
        val dateTimeButton = Button(this).apply {
            text = string(R.string.record_change_date_time)
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(prodOccurredAt) { selected ->
                    prodOccurredAt = selected
                    text = timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, selected, dateCalendarDisplay)
                }
            }
        }

        val records = farm.productionForDay(today, deviceZone)
        fun sessionOf(): ProductionSession = when { morning.isChecked -> ProductionSession.MORNING; evening.isChecked -> ProductionSession.EVENING; else -> ProductionSession.OTHER }
        fun selectedProduct(): FarmProduct? = products.getOrNull(productSpinner.selectedItemPosition)
        fun refreshSummary() {
            val lines = products.mapNotNull { product ->
                val reconciliation = service.productionReconciliation(farmId, product.id, today, deviceZone)
                reconciliation.produced.takeIf { it > BigDecimal.ZERO }?.let {
                    string(
                        R.string.production_reconciliation_format,
                        product.name,
                        formatQuantity(reconciliation.produced),
                        formatQuantity(reconciliation.sold),
                        formatQuantity(reconciliation.unexplained),
                        productUnitLabel(product.defaultUnit, product.customUnitLabel)
                    )
                }
            }
            todaySummary.text = if (lines.isEmpty()) string(R.string.production_empty) else lines.joinToString("\n\n")
        }
        var productionDialog: AlertDialog? = null
        val deleteButton = Button(this).apply {
            text = string(R.string.production_delete)
            setTextColor(getColor(R.color.payableText))
            background = ContextCompat.getDrawable(this@FarmActivity, R.drawable.button_danger_background)
            minHeight = dp(44)
            visibility = View.GONE
        }
        fun refreshUnitAndExisting() {
            val product = selectedProduct() ?: return
            unitText.text = productUnitLabel(product.defaultUnit, product.customUnitLabel)
            val existing = records.firstOrNull { it.productId == product.id && it.session == sessionOf() }
            quantityInput.setText(existing?.quantity?.let(::formatQuantity).orEmpty())
            if (existing != null) {
                deleteButton.visibility = View.VISIBLE
                deleteButton.setOnClickListener {
                    val delDialog = AlertDialog.Builder(this).setTitle(R.string.production_delete_title).setMessage(R.string.production_delete_message)
                        .setPositiveButton(R.string.production_delete) { _, _ ->
                            service.deleteProductionRecord(farmId, existing.id); productionDialog?.dismiss(); render(); showToast(R.string.production_deleted)
                        }.setNegativeButton(R.string.action_cancel, null).create()
                    delDialog.show()
                    scaleDialogContent(delDialog)
                }
            } else {
                deleteButton.visibility = View.GONE
            }
        }
        val allocationButton = Button(this).apply { text = string(R.string.production_allocate); minHeight = dp(48) }
        content.addView(todaySummary)
        content.addView(allocationButton)
        content.addView(labelText(R.string.production_product))
        content.addView(productSpinner)
        content.addView(quantityInput)
        content.addView(unitText)
        content.addView(sessionGroup)
        content.addView(dateTimeButton)
        content.addView(deleteButton)

        val dialog = AlertDialog.Builder(this).setTitle(R.string.production_title).setView(scrollView)
            .setNeutralButton(R.string.production_add_product) { _, _ -> showProductCreationDialog { showProductionDialog(targetProductId) } }
            .setPositiveButton(R.string.production_save, null).setNegativeButton(R.string.action_cancel, null).create()
        productionDialog = dialog
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val product = selectedProduct() ?: return@setOnClickListener
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.production_quantity_invalid)
                val existing = records.firstOrNull { it.productId == product.id && it.session == sessionOf() }
                try {
                    service.addProductionRecord(
                        farmId,
                        ProductionRecordDraft(product.id, quantity, product.defaultUnit, prodOccurredAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), sessionOf()),
                        deviceZone
                    )
                    dialog.dismiss(); render(); showToast(if (existing == null) R.string.production_saved else R.string.production_updated)
                } catch (exception: Exception) { Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show() }
            }
        }
        productSpinner.onItemSelectedListener = simpleItemSelectedListener { refreshUnitAndExisting() }
        sessionGroup.setOnCheckedChangeListener { _, _ -> refreshUnitAndExisting() }
        allocationButton.setOnClickListener { showProductionAllocationDialog(selectedProduct()?.id) }
        dialog.show(); refreshSummary(); refreshUnitAndExisting()
        scaleDialogContent(dialog)
        if (records.isNotEmpty()) {
            dialog.setOnDismissListener { }
            content.setOnClickListener { refreshSummary() }
        }
    }

    private fun showProductionAllocationDialog(targetProductId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val products = service.products(farmId)
        if (products.isEmpty()) return showToast(R.string.production_empty)
        val date = OffsetDateTime.now(deviceZone).toLocalDate()
        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val productSpinner = Spinner(this)
        productSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, products.map { it.name }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetProductId != null) {
            val idx = products.indexOfFirst { it.id == targetProductId }
            if (idx >= 0) productSpinner.setSelection(idx)
        }
        val unexplainedText = TextView(this).apply {
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(getColor(R.color.payableText))
        }
        val typeSpinner = Spinner(this)
        val types = ProductionAllocationType.values().toList()
        typeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types.map { allocationTypeLabel(it) }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        val quantityInput = EditText(this).apply { hint = string(R.string.production_quantity); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val noteInput = EditText(this).apply { hint = string(R.string.production_allocation_note) }

        var allocOccurredAt = OffsetDateTime.now(deviceZone)
        val dateTimeButton = Button(this).apply {
            text = string(R.string.record_change_date_time)
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(allocOccurredAt) { selected ->
                    allocOccurredAt = selected
                    text = timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, selected, dateCalendarDisplay)
                }
            }
        }

        content.addView(productSpinner); content.addView(unexplainedText); content.addView(typeSpinner); content.addView(quantityInput); content.addView(noteInput); content.addView(dateTimeButton)
        fun refreshUnexplained() {
            val product = products.getOrNull(productSpinner.selectedItemPosition) ?: return
            val reconciliation = service.productionReconciliation(farmId, product.id, date, deviceZone)
            unexplainedText.text = string(R.string.production_unexplained_format, formatQuantity(reconciliation.unexplained), productUnitLabel(product.defaultUnit, product.customUnitLabel))
        }
        productSpinner.onItemSelectedListener = simpleItemSelectedListener { refreshUnexplained() }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.production_allocate_title).setView(scrollView).setPositiveButton(R.string.production_save, null).setNegativeButton(R.string.action_cancel, null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val product = products.getOrNull(productSpinner.selectedItemPosition) ?: return@setOnClickListener
                val quantity = parseSaleQuantity(quantityInput.text?.toString().orEmpty()) ?: return@setOnClickListener showToast(R.string.production_quantity_invalid)
                val type = types[typeSpinner.selectedItemPosition]
                try {
                    service.addProductionAllocation(
                        farmId,
                        ProductionAllocationDraft(product.id, quantity, product.defaultUnit, allocOccurredAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), type, noteInput.text?.toString().orEmpty()),
                        deviceZone
                    )
                    dialog.dismiss(); render(); showToast(R.string.production_allocation_saved)
                } catch (exception: Exception) {
                    if (exception.message?.contains("exceeds unexplained") == true) showToast(R.string.production_allocation_too_high)
                    else Toast.makeText(this, exception.message ?: string(R.string.error_unexpected), Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show(); refreshUnexplained()
        scaleDialogContent(dialog)
    }

    private fun allocationTypeLabel(type: ProductionAllocationType): String = when (type) {
        ProductionAllocationType.HOME_USE -> string(R.string.production_home_use)
        ProductionAllocationType.PROCESSING -> string(R.string.production_processing)
        ProductionAllocationType.ANIMAL_FEED -> string(R.string.production_animal_feed)
        ProductionAllocationType.WASTE -> string(R.string.production_waste)
        ProductionAllocationType.OTHER -> string(R.string.production_other)
    }

    private fun showQuickSaleSavedDialog(customerId: String, productId: String, rateMinor: Long) {
        AlertDialog.Builder(this)
            .setTitle(R.string.quick_sale_saved)
            .setMessage(R.string.quick_sale_sell_again_message)
            .setPositiveButton(R.string.quick_sale_sell_again) { _, _ ->
                showQuickSaleDialog(customerId, productId, rateMinor)
            }
            .setNegativeButton(R.string.action_done, null)
            .show()
    }

    private fun showProductCreationDialog(afterSave: () -> Unit) {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val suggestions = farm.activities.flatMap { FarmActivityCatalog.predefinedProducts(it) }.distinctBy { it.name }

        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)

        val units = listOf(ProductUnit.LITRE, ProductUnit.KILOGRAM, ProductUnit.PIECE, ProductUnit.BAG, ProductUnit.PACKET, ProductUnit.BOTTLE, ProductUnit.MANA, ProductUnit.PATHI, ProductUnit.MURI)
        val nameInput = EditText(this).apply { hint = string(R.string.quick_sale_product_name) }
        val unitSpinner = Spinner(this)
        unitSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units.map { productUnitLabel(it, "") })
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        if (suggestions.isNotEmpty()) {
            val suggestionSpinner = Spinner(this)
            val suggestionChoices = listOf(string(R.string.item_library_choose_suggestion)) + suggestions.map { it.name }
            suggestionSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, suggestionChoices)
                .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            suggestionSpinner.onItemSelectedListener = simpleItemSelectedListener {
                val idx = suggestionSpinner.selectedItemPosition
                if (idx > 0) {
                    val suggestion = suggestions[idx - 1]
                    nameInput.setText(suggestion.name)
                    val unitIdx = units.indexOf(suggestion.defaultUnit)
                    if (unitIdx >= 0) unitSpinner.setSelection(unitIdx)
                }
            }
            content.addView(suggestionSpinner)
            suggestionSpinner.setPadding(0, 0, 0, dp(12))
        }

        content.addView(nameInput)
        content.addView(unitSpinner)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.quick_sale_add_product)
            .setView(scrollView)
            .setPositiveButton(R.string.action_ok, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text?.toString()?.trim().orEmpty()
                if (name.isBlank()) return@setOnClickListener showToast(R.string.quick_sale_product_name_required)
                try {
                    service.addProduct(farmId, name, units[unitSpinner.selectedItemPosition])
                    dialog.dismiss()
                    showToast(R.string.quick_sale_product_added)
                    afterSave()
                } catch (exception: IllegalArgumentException) {
                    if (exception.message?.contains("already exists", ignoreCase = true) == true) {
                        showEditorError(FarmUiError.PRODUCT_NAME_EXISTS, nameInput)
                    } else {
                        showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
                    }
                } catch (exception: Exception) {
                    showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showReceivedMoneyDialog(targetPartyId: String? = null) {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val recentCustomerIds = ProductSaleHistory.recentCustomerIds(farm)
        val customers = service.parties(farmId)
            .filter { it.role.compatibleWith(TradeType.SALE) }
            .sortedWith(compareBy<Party> { recentCustomerIds.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE }.thenBy { it.name.lowercase() })
        if (customers.isEmpty()) return showToast(R.string.quick_sale_no_customers)
        val scrollView = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        scrollView.addView(content)
        val customerSpinner = Spinner(this)
        customerSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, customers.map { it.name })
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        if (targetPartyId != null) {
            val idx = customers.indexOfFirst { it.id == targetPartyId }
            if (idx >= 0) customerSpinner.setSelection(idx)
        }
        val balanceText = TextView(this)
        val amountInput = EditText(this).apply {
            hint = string(R.string.received_money_amount)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val fullAmountButton = Button(this).apply {
            text = string(R.string.received_money_full_amount)
            minHeight = dp(48)
        }

        var paymentOccurredAt = OffsetDateTime.now(deviceZone)
        val dateTimeButton = Button(this).apply {
            text = string(R.string.record_change_date_time)
            minHeight = dp(44)
            setOnClickListener {
                showRecordDateTimePicker(paymentOccurredAt) { selected ->
                    paymentOccurredAt = selected
                    text = timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, selected, dateCalendarDisplay)
                }
            }
        }

        content.addView(customerSpinner)
        content.addView(balanceText)
        content.addView(amountInput)
        content.addView(fullAmountButton)
        content.addView(dateTimeButton)

        fun selectedOutstanding(): Long = service.partyLedgerSummary(
            farmId,
            customers[customerSpinner.selectedItemPosition].id
        ).toReceiveMinor
        fun refreshBalance() {
            balanceText.text = string(
                R.string.received_money_balance_format,
                formatMoney(currentFarmCurrency(), selectedOutstanding())
            )
            fullAmountButton.isEnabled = selectedOutstanding() > 0L
        }
        fullAmountButton.setOnClickListener {
            amountInput.setText(moneyFormatter.toEditFieldValue(presentationLocale, currentFarmCurrency(), selectedOutstanding()))
            amountInput.setSelection(amountInput.text?.length ?: 0)
        }
        customerSpinner.onItemSelectedListener = simpleItemSelectedListener { refreshBalance() }
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.received_money_title)
            .setView(scrollView)
            .setPositiveButton(R.string.received_money_save, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = (moneyInputParser.parse(presentationLocale, currentFarmCurrency(), amountInput.text?.toString().orEmpty()) as? MoneyInputResult.Valid)
                    ?: return@setOnClickListener showToast(R.string.received_money_amount_invalid)
                try {
                    service.recordCustomerPayment(
                        farmId = farmId,
                        partyId = customers[customerSpinner.selectedItemPosition].id,
                        amountMinor = amount.amountMinor,
                        occurredAt = paymentOccurredAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    )
                    dialog.dismiss()
                    render()
                    showToast(R.string.received_money_saved)
                } catch (exception: Exception) {
                    val message = when {
                        exception.message?.contains("No outstanding balance") == true -> string(R.string.received_money_no_balance)
                        exception.message?.contains("exceeds the outstanding") == true -> string(R.string.received_money_overpayment)
                        else -> string(R.string.received_money_failed)
                    }
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
        refreshBalance()
    }

    private fun parseSaleQuantity(raw: String): BigDecimal? {
        val input = raw.trim()
        if (input.isBlank()) return null
        val symbols = DecimalFormatSymbols.getInstance(presentationLocale)
        return runCatching {
            input.replace(symbols.groupingSeparator.toString(), "")
                .replace(symbols.decimalSeparator, '.')
                .toBigDecimal()
                .takeIf { it > BigDecimal.ZERO && it.scale() <= ProductSaleDetail.MAX_QUANTITY_SCALE }
        }.getOrNull()
    }

    private fun productUnitLabel(unit: ProductUnit, customLabel: String): String = when (unit) {
        ProductUnit.LITRE -> string(R.string.product_unit_litre)
        ProductUnit.KILOGRAM -> string(R.string.product_unit_kilogram)
        ProductUnit.PIECE -> string(R.string.product_unit_piece)
        ProductUnit.BAG -> string(R.string.product_unit_bag)
        ProductUnit.PACKET -> string(R.string.product_unit_packet)
        ProductUnit.BOTTLE -> string(R.string.product_unit_bottle)
        ProductUnit.MANA -> string(R.string.product_unit_mana)
        ProductUnit.PATHI -> string(R.string.product_unit_pathi)
        ProductUnit.MURI -> string(R.string.product_unit_muri)
        ProductUnit.CUSTOM -> customLabel
    }

    private fun labelText(resourceId: Int): TextView = TextView(this).apply {
        text = string(resourceId)
        setPadding(0, dp(8), 0, dp(2))
    }

    private fun simpleItemSelectedListener(onSelected: () -> Unit) = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) = onSelected()
    }

    private fun saveTransaction() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentEditorState() ?: return
        val farm = service.loadFarm(farmId)
        val farmCurrency = farm?.currencyCode ?: FarmState.DEFAULT_CURRENCY_CODE
        val amount = when (val result = moneyInputParser.parse(presentationLocale, farmCurrency, state.amountText)) {
            is MoneyInputResult.Valid -> result.amountMinor
            MoneyInputResult.Missing -> return showEditorError(FarmUiError.AMOUNT_REQUIRED, transactionAmountInput)
            MoneyInputResult.NotPositive -> return showEditorError(FarmUiError.AMOUNT_NOT_POSITIVE, transactionAmountInput)
            MoneyInputResult.Invalid -> return showEditorError(FarmUiError.AMOUNT_INVALID, transactionAmountInput)
            MoneyInputResult.TooPrecise -> return showEditorError(FarmUiError.AMOUNT_TOO_PRECISE, transactionAmountInput)
            MoneyInputResult.TooLarge -> return showEditorError(FarmUiError.AMOUNT_TOO_LARGE, transactionAmountInput)
        }
        if (state.description.isBlank()) {
            showEditorError(FarmUiError.TRANSACTION_DESCRIPTION_REQUIRED, transactionDescriptionInput)
            return
        }
        val occurredAt = state.occurredAt.atZoneSameInstant(deviceZone)
            .toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val draft = FarmTransactionDraft(
            type = state.type,
            category = state.category,
            activity = state.activity,
            amountMinor = amount,
            description = state.description,
            occurredAt = occurredAt
        )
        try {
            if (state.mode == TransactionEditorMode.CREATE) {
                service.createTransaction(farmId, draft)
                showToast(R.string.toast_transaction_created)
            } else {
                service.updateTransaction(farmId, state.transactionId!!, draft)
                showToast(R.string.toast_transaction_updated)
            }
            closeEditor()
            render()
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "save transaction failed")
        }
    }

    private fun deleteTransaction() {
        if (!requireMutationsAllowed()) return
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val state = currentEditorState() ?: return
        if (state.mode != TransactionEditorMode.EDIT) return
        val transactionId = state.transactionId ?: return
        AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_transaction_title))
            .setMessage(string(R.string.dialog_delete_transaction_message))
            .setPositiveButton(string(R.string.action_delete)) { _, _ ->
                try {
                    service.deleteTransaction(farmId, transactionId)
                    closeEditor()
                    render()
                    showToast(R.string.toast_transaction_deleted)
                } catch (exception: Exception) {
                    showUnexpectedFailure(exception, "delete transaction failed")
                }
            }
            .setNegativeButton(string(R.string.action_cancel), null)
            .show()
    }

    private fun showDateTimePickers() {
        val zone = deviceZone
        val current = editorState?.occurredAt?.atZoneSameInstant(zone) ?: ZonedDateTime.now(zone)
        val datePicker = DatePickerDialog(
            this,
            { _, year, monthOfYear, dayOfMonth ->
                val timePicker = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        editorState = editorState?.copy(
                            occurredAt = EditorDateTime.fromPickerValues(year, monthOfYear, dayOfMonth, hourOfDay, minute, zone)
                        )
                        updateDateTimeDisplay()
                    },
                    current.hour,
                    current.minute,
                    DateFormat.is24HourFormat(this)
                )
                timePicker.show()
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        )
        datePicker.show()
    }

    private fun showCurrencyChooser(currentCode: String, onSelected: (String) -> Unit) {
        val labels = FarmCurrencies.SUPPORTED.map { FarmCurrencies.label(it, presentationLocale) }
        val selectedIndex = FarmCurrencies.SUPPORTED.indexOf(currentCode).coerceAtLeast(0)
        var dialog: AlertDialog? = null
        dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.currency_choice_dialog_title))
            .setSingleChoiceItems(labels.toTypedArray(), selectedIndex) { _, which ->
                val code = FarmCurrencies.SUPPORTED[which]
                dialog?.dismiss()
                onSelected(code)
            }
            .setNegativeButton(string(R.string.action_cancel), null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showChangeCurrencyConfirmation(fromCode: String, toCode: String) {
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_change_currency_title))
            .setMessage(
                string(
                    R.string.dialog_change_currency_message_format,
                    FarmCurrencies.label(fromCode, presentationLocale),
                    FarmCurrencies.label(toCode, presentationLocale)
                )
            )
            .setPositiveButton(string(R.string.change_currency_action)) { _, _ -> applyFarmCurrencyChange(toCode) }
            .setNegativeButton(string(R.string.action_cancel), null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun applyFarmCurrencyChange(code: String) {
        if (!requireMutationsAllowed()) return
        val farmId = managedFarmId ?: currentFarmId ?: return showMissingFarmMessage()
        try {
            service.setFarmCurrency(farmId, code)
            render()
            if (currentDestination == Destination.FARM_DETAILS) renderFarmDetails()
            showToast(R.string.toast_currency_changed)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "change farm currency failed")
        }
    }

    // --- Farm name -------------------------------------------------------------

    private fun showRenameFarmDialog() {
        val farmId = managedFarmId ?: currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val input = EditText(this).apply {
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT
            setText(farm.name)
            setSelection(farm.name.length)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_rename_farm_title))
            .setView(input)
            .setPositiveButton(string(R.string.settings_rename_farm_action), null)
            .setNegativeButton(string(R.string.action_cancel), null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = input.text?.toString()?.trim().orEmpty()
                if (name.isBlank()) {
                    showValidationMessage(FarmUiError.FARM_NAME_REQUIRED.resourceId)
                } else {
                    performRenameFarm(farm, name)
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun performRenameFarm(farm: FarmState, name: String) {
        if (!requireMutationsAllowed()) return
        try {
            service.renameFarm(farm.id, name)
            render()
            if (currentDestination == Destination.FARM_DETAILS) renderFarmDetails()
            if (currentDestination == Destination.FARMS) renderFarmsList()
            showToast(R.string.toast_farm_renamed)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "rename farm failed")
        }
    }

    // --- Danger Zone ----------------------------------------------------------

    private fun targetManagementFarmId(): String? =
        managedFarmId ?: currentFarmId

    private fun showResetFarmDataConfirmation() {
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        managedFarmId = farm.id
        resetFlow.begin()
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_reset_farm_title))
            .setMessage(string(R.string.dialog_reset_farm_message))
            .setPositiveButton(string(R.string.action_continue)) { _, _ ->
                val recent = isRecentBackupFor(farm.id)
                resetFlow.proceedFromWarning(recentBackup = recent)
                if (recent) {
                    showRecentBackupConfirmation(forDelete = false)
                } else {
                    showDangerBackupGateDialog(forDelete = false)
                }
            }
            .setNegativeButton(string(R.string.action_cancel)) { _, _ -> resetFlow.cancel() }
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showDangerBackupGateDialog(forDelete: Boolean) {
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val lastBackupAt = backupFreshnessStore.lastSuccessfulBackupAt(farmId)
        val gateDetail = lastBackupAt?.let {
            string(R.string.dialog_reset_backup_gate_stale_format, formatBackupTime(it))
        } ?: string(R.string.dialog_reset_backup_gate_none)
        val messageRes = if (forDelete) R.string.dialog_delete_backup_gate_message else R.string.dialog_reset_backup_gate_message
        val titleRes = if (forDelete) R.string.dialog_delete_backup_gate_title else R.string.dialog_reset_backup_gate_title
        val backupNowButton = Button(this).apply {
            text = string(R.string.reset_backup_now_action)
            minHeight = dp(52)
        }
        val existingBackupButton = Button(this).apply {
            text = string(R.string.reset_backup_existing_action)
            minHeight = dp(52)
        }
        val messageView = TextView(this).apply {
            text = string(messageRes) + "\n\n" + gateDetail
            setLineSpacing(0f, 1.15f)
            setPadding(0, 0, 0, dp(12))
        }
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(backupNowButton)
            addView(
                existingBackupButton,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10) }
            )
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(
                LinearLayout(this@FarmActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(4), 0, dp(4), 0)
                    addView(messageView)
                    addView(actions)
                }
            )
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(titleRes))
            .setView(scroll)
            .setNegativeButton(string(R.string.action_cancel)) { _, _ ->
                if (forDelete) deleteFlow.cancel() else resetFlow.cancel()
            }
            .create()
        backupNowButton.setOnClickListener {
            dialog.dismiss()
            pendingDangerBackupGate = if (forDelete) "delete" else "reset"
            pendingResetBackupGate = !forDelete
            exportBackupForFarm(farmId)
        }
        existingBackupButton.setOnClickListener {
            dialog.dismiss()
            if (forDelete) {
                deleteFlow.acknowledgeExistingBackup()
                showDeleteTypedConfirmation()
            } else {
                resetFlow.acknowledgeExistingBackup()
                showResetTypedConfirmation()
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showResetTypedConfirmation() {
        val input = EditText(this).apply {
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            minHeight = dp(52)
        }
        val body = typedConfirmationBody(string(R.string.dialog_reset_typed_message), input)
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_reset_typed_title))
            .setView(body)
            .setPositiveButton(string(R.string.reset_farm_data_action), null)
            .setNegativeButton(string(R.string.action_cancel)) { _, _ -> resetFlow.cancel() }
            .setOnCancelListener { resetFlow.cancel() }
            .create()
        dialog.setOnShowListener {
            val confirmButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            confirmButton.isEnabled = resetFlow.canType(input.text?.toString().orEmpty())
            input.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(text: Editable?) {
                    confirmButton.isEnabled = resetFlow.canType(text?.toString().orEmpty())
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            })
            confirmButton.setOnClickListener {
                if (resetFlow.confirm(input.text?.toString().orEmpty())) {
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
        input.requestFocus()
    }

    /** Resolves the pending backup-gate export result without new backup code. */
    private fun finishDangerBackupGate(succeeded: Boolean) {
        val kind = pendingDangerBackupGate
        val wasReset = pendingResetBackupGate
        pendingDangerBackupGate = null
        pendingResetBackupGate = false
        if (kind == null && !wasReset) return
        val forDelete = kind == "delete"
        if (succeeded) {
            if (forDelete) {
                deleteFlow.onBackupSucceeded()
                showDeleteTypedConfirmation()
            } else {
                resetFlow.onBackupSucceeded()
                showResetTypedConfirmation()
            }
        } else {
            if (forDelete) deleteFlow.onBackupCancelledOrFailed()
            else resetFlow.onBackupCancelledOrFailed()
        }
    }

    private fun isRecentBackupFor(farmId: String): Boolean =
        backupFreshness.isRecent(farmId)

    /** Records app-local backup freshness metadata; never touches farm accounting data. */
    private fun recordSuccessfulBackup(farmId: String? = pendingExportFarmId ?: currentFarmId) {
        val id = farmId ?: return
        backupFreshnessStore.recordSuccessfulBackup(id, clock.nowMillis())
    }

    private fun showRecentBackupConfirmation(forDelete: Boolean) {
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val lastBackupAt = backupFreshnessStore.lastSuccessfulBackupAt(farmId)
        val titleRes = if (forDelete) R.string.dialog_delete_recent_backup_title else R.string.dialog_reset_recent_backup_title
        val messageRes = if (forDelete) R.string.dialog_delete_recent_backup_message_format else R.string.dialog_reset_recent_backup_message_format
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(titleRes))
            .setMessage(string(messageRes, formatBackupTime(lastBackupAt)))
            .setPositiveButton(string(R.string.action_continue)) { _, _ ->
                if (forDelete) showDeleteTypedConfirmation() else showResetTypedConfirmation()
            }
            .setNegativeButton(string(R.string.action_cancel)) { _, _ ->
                if (forDelete) deleteFlow.cancel() else resetFlow.cancel()
            }
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    /** Farmer-friendly recorded backup time, e.g. "Today, 1:56 PM" or a localized date/time. */
    private fun formatBackupTime(recordedAtMillis: Long?): String {
        if (recordedAtMillis == null) return string(R.string.dialog_reset_backup_gate_none)
        val stored = OffsetDateTime.ofInstant(Instant.ofEpochMilli(recordedAtMillis), deviceZone)
        val now = OffsetDateTime.now(deviceZone)
        return if (timePresentation.isToday(deviceZone, stored, now)) {
            string(
                R.string.today_time_format,
                string(R.string.today_label),
                timePresentation.shortTime(presentationLocale, deviceZone, stored)
            )
        } else {
            timePresentation.displayDateTime(presentationLocale, deviceZone, stored)
        }
    }

    private fun performResetFarmData() {
        if (!requireMutationsAllowed()) return
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        closeEditor()
        try {
            service.resetFarmData(farm.id)
            render()
            if (currentDestination == Destination.FARM_DETAILS) renderFarmDetails()
            showToast(R.string.toast_farm_data_reset)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "reset farm data failed")
            render()
        }
    }

    private fun showDeleteFarmConfirmation() {
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        managedFarmId = farm.id
        deleteFlow.begin()
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_farm_title))
            .setMessage(string(R.string.dialog_delete_farm_named_message_format, farm.name))
            .setPositiveButton(string(R.string.action_continue)) { _, _ ->
                val recent = isRecentBackupFor(farm.id)
                deleteFlow.proceedFromWarning(recentBackup = recent)
                if (recent) {
                    showRecentBackupConfirmation(forDelete = true)
                } else {
                    showDangerBackupGateDialog(forDelete = true)
                }
            }
            .setNegativeButton(string(R.string.action_cancel)) { _, _ -> deleteFlow.cancel() }
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showDeleteTypedConfirmation() {
        val input = EditText(this).apply {
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            minHeight = dp(52)
        }
        val body = typedConfirmationBody(string(R.string.dialog_delete_farm_typed_message), input)
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.dialog_delete_farm_typed_title))
            .setView(body)
            .setPositiveButton(string(R.string.delete_farm_action), null)
            .setNegativeButton(string(R.string.action_cancel)) { _, _ -> deleteFlow.cancel() }
            .setOnCancelListener { deleteFlow.cancel() }
            .create()
        dialog.setOnShowListener {
            val confirmButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            confirmButton.isEnabled = deleteFlow.canType(input.text?.toString().orEmpty())
            input.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(text: Editable?) {
                    confirmButton.isEnabled = deleteFlow.canType(text?.toString().orEmpty())
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            })
            confirmButton.setOnClickListener {
                if (deleteFlow.confirm(input.text?.toString().orEmpty())) {
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
        scaleDialogContent(dialog)
        input.requestFocus()
    }

    /** Scrollable message + keyword field so 36sp + keyboard keep actions reachable. */
    private fun typedConfirmationBody(message: String, input: EditText): View {
        val messageView = TextView(this).apply {
            text = message
            setLineSpacing(0f, 1.15f)
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), 0, dp(4), 0)
            addView(messageView)
            addView(
                input,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(12) }
            )
        }
        return ScrollView(this).apply {
            isFillViewport = true
            addView(column)
        }
    }

    private fun performDeleteManagedFarm() {
        if (!requireMutationsAllowed()) return
        val farmId = targetManagementFarmId() ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        closeEditor()
        try {
            val previousCurrent = service.currentFarmId()
            service.deleteFarm(farm.id)
            localUserService.disassociateFarm(farm.id)
            backupFreshnessStore.clearFarm(farm.id)
            val remaining = service.farmIds()
            val next = FarmManagement.nextCurrentFarmIdAfterDelete(farm.id, previousCurrent, remaining)
            if (next != null) {
                service.setCurrentFarmId(next)
            }
            currentFarmId = service.currentFarmId()
            managedFarmId = null
            render()
            showDestination(if (currentFarmId == null) Destination.TODAY else Destination.FARMS)
            showToast(R.string.toast_farm_deleted)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "delete farm failed")
            currentFarmId = service.currentFarmId()
            render()
        }
    }

    private fun updateDateTimeDisplay() {
        val occurredAt = editorState?.occurredAt ?: return
        val now = OffsetDateTime.now()
        val baseFormatted = if (timePresentation.isToday(deviceZone, occurredAt, now)) {
            string(
                R.string.today_time_format,
                string(R.string.today_label),
                timePresentation.shortTime(presentationLocale, deviceZone, occurredAt)
            )
        } else {
            timePresentation.displayDateTime(presentationLocale, deviceZone, occurredAt)
        }
        transactionDateTimeText.text = timePresentation.formatWithCalendar(
            presentationLocale, deviceZone, occurredAt, dateCalendarDisplay, baseFormatted,
        )
    }

    private fun showDiscardDialog(onDiscard: () -> Unit) {
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.discard_changes_title))
            .setMessage(string(R.string.discard_changes_message))
            .setPositiveButton(string(R.string.action_discard)) { _, _ -> onDiscard() }
            .setNegativeButton(string(R.string.action_keep_editing), null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun saveActionRes(state: TransactionEditorState): Int = when (state.mode) {
        TransactionEditorMode.CREATE -> {
            if (state.type == TransactionType.INCOME) R.string.save_income_action else R.string.save_expense_action
        }
        TransactionEditorMode.EDIT -> R.string.update_transaction_action
    }

    private fun restoreEditorFrom(bundle: Bundle?) {
        if (bundle == null) return
        toolsExpanded = bundle.getBoolean(STATE_TOOLS_EXPANDED, false)
        updateToolsExpansion()
        if (!bundle.getBoolean(STATE_EDITOR_OPEN, false)) return
        val state = readEditorState(bundle, STATE_EDITOR_PREFIX) ?: return
        val baseline = readEditorState(bundle, STATE_EDITOR_BASELINE_PREFIX) ?: state
        applyEditorState(state, baseline = baseline)
    }

    private fun writeEditorState(bundle: Bundle, prefix: String, state: TransactionEditorState) {
        bundle.putString(prefix + STATE_EDITOR_MODE, state.mode.name)
        bundle.putString(prefix + STATE_EDITOR_TRANSACTION_ID, state.transactionId)
        bundle.putString(prefix + STATE_EDITOR_TYPE, state.type.name)
        bundle.putString(prefix + STATE_EDITOR_CATEGORY, state.category.name)
        bundle.putString(prefix + STATE_EDITOR_ACTIVITY, state.activity?.name)
        bundle.putString(prefix + STATE_EDITOR_AMOUNT, state.amountText)
        bundle.putString(prefix + STATE_EDITOR_DESCRIPTION, state.description)
        bundle.putString(prefix + STATE_EDITOR_OCCURRED_AT, state.occurredAt.toInstant().toString())
    }

    private fun readEditorState(bundle: Bundle, prefix: String): TransactionEditorState? {
        val mode = bundle.getString(prefix + STATE_EDITOR_MODE)?.let {
            runCatching { TransactionEditorMode.valueOf(it) }.getOrNull()
        } ?: return null
        val type = bundle.getString(prefix + STATE_EDITOR_TYPE)?.let {
            runCatching { TransactionType.valueOf(it) }.getOrNull()
        } ?: return null
        val category = bundle.getString(prefix + STATE_EDITOR_CATEGORY)?.let {
            runCatching { TransactionCategory.valueOf(it) }.getOrNull()
        } ?: return null
        val activity = bundle.getString(prefix + STATE_EDITOR_ACTIVITY)?.let {
            runCatching { FarmActivityType.valueOf(it) }.getOrNull()
        }
        val occurredAt = bundle.getString(prefix + STATE_EDITOR_OCCURRED_AT)?.let {
            runCatching { OffsetDateTime.parse(it) }.getOrNull()
        } ?: return null
        return TransactionEditorState(
            mode = mode,
            transactionId = bundle.getString(prefix + STATE_EDITOR_TRANSACTION_ID),
            type = type,
            category = category,
            activity = activity,
            amountText = bundle.getString(prefix + STATE_EDITOR_AMOUNT).orEmpty(),
            description = bundle.getString(prefix + STATE_EDITOR_DESCRIPTION).orEmpty(),
            occurredAt = occurredAt
        )
    }

    // --- Rendering ----------------------------------------------------------

    private fun render() {
        val farm = service.currentFarmId()?.let { service.loadFarm(it) }
        if (farm == null) {
            currentFarmId = null
            createFarmContainer.visibility = View.VISIBLE
            farmDetailsContainer.visibility = View.GONE
            createFarmCurrencyText.text = FarmCurrencies.label(createFarmCurrencyCode, presentationLocale)
            createFarmActivitiesText.text = activitySummaryText(createFarmActivities)
            updateShellTitle()
            applyAppTextSize()
            return
        }
        currentFarmId = farm.id
        createFarmContainer.visibility = View.GONE
        farmDetailsContainer.visibility = View.VISIBLE
        renderFarm(farm)
        updateShellTitle()
        if (currentDestination == Destination.SETTINGS) renderSettings()
        if (currentDestination == Destination.KHATA) renderHisabKitab()
        if (currentDestination == Destination.FARM_WORK) renderFarmWork()
        if (currentDestination == Destination.HISAB) renderHisabCalculator()
        if (currentDestination == Destination.FARMS) renderFarmsList()
        if (currentDestination == Destination.FARM_DETAILS) renderFarmDetails()
        if (currentDestination == Destination.ADD_FARM) renderAddFarmScreen()
        applyAppTextSize()
    }

    private fun renderFarm(farm: FarmState) {
        val currency = farm.currencyCode
        val totals = try {
            FarmTotals.of(farm.transactions)
        } catch (exception: ArithmeticException) {
            Log.e(LOG_TAG, "farm totals overflow", exception)
            showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
            return
        }
        renderFarmerOverview(farm)
        renderRecentTransactions(farm, currency)
        renderFarmTools(farm, currency, totals)
    }

    private fun renderFarmerOverview(farm: FarmState) {
        val now = OffsetDateTime.now(deviceZone)
        val overview = farm.farmerOverview(now, deviceZone).daily
        val currency = farm.currencyCode

        // Date header
        todayDateText.text = timePresentation.formatWithCalendar(
            presentationLocale, deviceZone, now, dateCalendarDisplay,
            timePresentation.displayDate(presentationLocale, deviceZone, now),
        )

        // 1. Today Hero Card
        val hasDailyProduction = overview.production.isNotEmpty()
        val hasDailyMoney = overview.salesMinor > 0 || overview.moneyReceivedMinor > 0 || overview.expensesMinor > 0 || overview.creditSalesMinor > 0
        val hasTodayActivity = hasDailyProduction || hasDailyMoney

        todayEmptyStateText.visibility = if (hasTodayActivity) View.GONE else View.VISIBLE
        todayProductionContainer.visibility = if (hasDailyProduction) View.VISIBLE else View.GONE

        if (hasDailyProduction) {
            val prodSummary = overview.production.joinToString(", ") {
                "${it.name}: ${formatQuantity(it.quantity)} ${productUnitLabel(it.unit, "")}"
            }
            todayProductionHeadlineText.text = string(R.string.farmer_overview_production_format, prodSummary)

            val unexplained = overview.production.filter { it.unexplained != null && it.unexplained > BigDecimal.ZERO }
            if (unexplained.isNotEmpty()) {
                todayUnexplainedContainer.visibility = View.VISIBLE
                val unexplainedSummary = unexplained.joinToString(", ") {
                    "${it.name} ${formatQuantity(it.unexplained ?: BigDecimal.ZERO)} ${productUnitLabel(it.unit, "")}"
                }
                todayUnexplainedText.text = string(R.string.today_unexplained_warning_format, unexplainedSummary)
            } else {
                todayUnexplainedContainer.visibility = View.GONE
            }
        } else {
            todayUnexplainedContainer.visibility = View.GONE
        }

        todaySalesValueText.text = formatMoney(currency, overview.salesMinor)
        todayReceivedValueText.text = formatMoney(currency, overview.moneyReceivedMinor)
        todayExpensesValueText.text = formatMoney(currency, overview.expensesMinor)

        if (overview.creditSalesMinor > 0) {
            todayCreditSalesContainer.visibility = View.VISIBLE
            todayCreditSalesValueText.text = formatMoney(currency, overview.creditSalesMinor)
        } else {
            todayCreditSalesContainer.visibility = View.GONE
        }

        // 2. Money Needing Attention Card (Directional Khata)
        val receivable = overview.currentReceivableMinor
        val payable = overview.currentPayableMinor
        val allSettled = receivable == 0L && payable == 0L

        todayKhataSettledText.visibility = if (allSettled) View.VISIBLE else View.GONE
        todayReceivableContainer.visibility = if (receivable > 0) View.VISIBLE else View.GONE
        todayPayableContainer.visibility = if (payable > 0) View.VISIBLE else View.GONE

        todayReceivableAmountText.text = formatMoney(currency, receivable)
        todayPayableAmountText.text = formatMoney(currency, payable)

        // 3. Farm Status Card
        val hasProducts = farm.products.isNotEmpty()
        val hasSupplies = overview.supplies.isNotEmpty()

        if (!hasProducts && !hasSupplies && overview.production.isEmpty()) {
            todayNoFarmStatusText.visibility = View.VISIBLE
            todayProductionStatusText.visibility = View.GONE
            todaySuppliesStatusText.visibility = View.GONE
        } else {
            todayNoFarmStatusText.visibility = View.GONE
            if (overview.production.isNotEmpty()) {
                todayProductionStatusText.visibility = View.VISIBLE
                todayProductionStatusText.text = string(
                    R.string.farmer_overview_production_format,
                    overview.production.joinToString(", ") { "${it.name}: ${formatQuantity(it.quantity)} ${productUnitLabel(it.unit, "")}" }
                )
            } else {
                todayProductionStatusText.visibility = View.GONE
            }

            if (overview.supplies.isNotEmpty()) {
                todaySuppliesStatusText.visibility = View.VISIBLE
                todaySuppliesStatusText.text = string(
                    R.string.farmer_overview_supplies_format,
                    overview.supplies.joinToString(", ") { "${it.name} ${formatQuantity(it.quantity)} ${productUnitLabel(it.unit, "")}" }
                )
            } else {
                todaySuppliesStatusText.visibility = View.GONE
            }
        }

        val lines = mutableListOf<String>(string(R.string.farmer_overview_today_title))
        overview.production.forEach { production ->
            lines += string(R.string.farmer_overview_production_format, "${production.name}: ${formatQuantity(production.quantity)} ${productUnitLabel(production.unit, "")}")
            if (production.unexplained != null && production.unexplained != BigDecimal.ZERO) {
                lines += string(R.string.farmer_overview_unexplained_format, "${production.name} ${formatQuantity(production.unexplained)} ${productUnitLabel(production.unit, "")}")
            }
        }
        lines += string(R.string.farmer_overview_sales_format, formatMoney(farm.currencyCode, overview.salesMinor))
        lines += string(R.string.farmer_overview_received_format, formatMoney(farm.currencyCode, overview.moneyReceivedMinor))
        lines += string(R.string.farmer_overview_expenses_format, formatMoney(farm.currencyCode, overview.expensesMinor))
        lines += string(R.string.farmer_overview_receivable_format, formatMoney(farm.currencyCode, overview.currentReceivableMinor))
        lines += string(R.string.farmer_overview_payable_format, formatMoney(farm.currencyCode, overview.currentPayableMinor))
        lines += string(R.string.farmer_overview_credit_sales_format, formatMoney(farm.currencyCode, overview.creditSalesMinor))
        if (overview.supplies.isNotEmpty()) {
            lines += string(R.string.farmer_overview_supplies_format, overview.supplies.joinToString(", ") { "${it.name} ${formatQuantity(it.quantity)} ${productUnitLabel(it.unit, "")}" })
        }
    }

    private fun showFarmerMonthDialog() {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val overview = farm.farmerOverview(OffsetDateTime.now(deviceZone), deviceZone).monthly
        val lines = mutableListOf<String>(string(R.string.farmer_overview_month_title))
        overview.production.forEach { production ->
            lines += string(R.string.farmer_overview_production_format, "${production.name}: ${formatQuantity(production.quantity)} ${productUnitLabel(production.unit, "")}")
        }
        lines += string(R.string.farmer_overview_sales_format, formatMoney(farm.currencyCode, overview.salesMinor))
        lines += string(R.string.farmer_overview_received_format, formatMoney(farm.currencyCode, overview.moneyReceivedMinor))
        lines += string(R.string.farmer_overview_expenses_format, formatMoney(farm.currencyCode, overview.expensesMinor))
        lines += string(R.string.farmer_overview_receivable_format, formatMoney(farm.currencyCode, overview.currentReceivableMinor))
        lines += string(R.string.farmer_overview_payable_format, formatMoney(farm.currencyCode, overview.currentPayableMinor))
        if (overview.supplies.isNotEmpty()) lines += string(R.string.farmer_overview_supplies_format, overview.supplies.joinToString(", ") { "${it.name} ${formatQuantity(it.quantity)} ${productUnitLabel(it.unit, "")}" })
        val dialog = AlertDialog.Builder(this).setTitle(R.string.farmer_overview_month_title).setMessage(lines.joinToString("\n")).setPositiveButton(R.string.action_done, null).create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun renderRecentTransactions(farm: FarmState, currency: String) {
        val transactions = farm.transactionsNewestFirst().take(5)
        recentTransactionsContainer.removeAllViews()
        if (transactions.isEmpty()) {
            val empty = TextView(this)
            empty.text = string(R.string.empty_transactions)
            empty.setPadding(0, dp(8), 0, dp(8))
            recentTransactionsContainer.addView(empty)
            return
        }
        val inflater = LayoutInflater.from(this)
        transactions.forEach { transaction ->
            val row = inflater.inflate(R.layout.item_recent_transaction, recentTransactionsContainer, false) as TextView
            row.setTag(transaction.id)
            row.text = if (transaction.activity == null) {
                string(
                    R.string.transaction_row_format,
                    displayTransactionTime(transaction),
                    FarmLabels.transactionType(this, transaction.type),
                    FarmLabels.transactionCategory(this, transaction.category),
                    transaction.description,
                    formatMoney(currency, transaction.amountMinor)
                )
            } else {
                string(
                    R.string.transaction_row_with_activity_format,
                    activityDisplayName(transaction.activity),
                    displayTransactionTime(transaction),
                    FarmLabels.transactionType(this, transaction.type),
                    FarmLabels.transactionCategory(this, transaction.category),
                    transaction.description,
                    formatMoney(currency, transaction.amountMinor)
                )
            }
            row.contentDescription = string(
                R.string.recent_transaction_accessibility_format,
                FarmLabels.transactionType(this, transaction.type),
                transaction.description,
                formatMoney(currency, transaction.amountMinor)
            )
            row.setOnClickListener {
                confirmDiscardIfNeeded { openEditorForTransaction(transaction) }
            }
            recentTransactionsContainer.addView(row)
        }
    }

    private fun renderFarmTools(farm: FarmState, currency: String, totals: FarmTotals) {
        summaryText.text = string(
            R.string.farm_tools_summary_format,
            farm.name,
            formatCount(farm.entries.size),
            formatMoney(currency, totals.balanceMinor)
        )
        entriesText.text = if (farm.entries.isEmpty()) {
            string(R.string.empty_entries)
        } else {
            farm.entries.joinToString("\n") { entry ->
                string(
                    R.string.entry_row_format,
                    FarmLabels.entryKind(this, entry.kind),
                    entry.label,
                    formatCount(entry.quantity)
                )
            }
        }
    }

    private fun renderSettings() {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        settingsDataNoFarmText.visibility = if (farm == null) View.VISIBLE else View.GONE
        settingsExportBackupButton.visibility = if (farm == null) View.GONE else View.VISIBLE
        settingsShareBackupButton.visibility = if (farm == null) View.GONE else View.VISIBLE
        settingsImportBackupButton.visibility = View.VISIBLE
        settingsAboutVersionText.text = string(R.string.settings_about_version_format, appVersionName())
        settingsAboutUpdateButton.visibility = if (BuildConfig.STORE_BUILD) View.GONE else View.VISIBLE
        settingsAboutUpdateStatusText.visibility = if (BuildConfig.STORE_BUILD) View.GONE else View.VISIBLE
        settingsAboutUpdateStatusText.text = if (BuildConfig.PRIVATE_UPDATE_MANIFEST_URL.isBlank()) {
            string(R.string.settings_about_update_status_unknown)
        } else {
            string(R.string.update_status_up_to_date)
        }
        renderAccountSettingsSection()
        renderNotificationsSettings()
        syncLanguageSelection()
        syncCalendarSelection()
        syncTextSizeSelection()
        syncAppearanceSelection()
    }

    /**
     * Account section shows only real link state. Session is not read here
     * (secure storage is suspend); linked without a known session stays Connected
     * and does not show "Sign-in required" until a reliable session probe exists.
     */

    private fun renderNotificationsSettings() {
        val granted = NotificationPermission.isGranted(this)
        val ui = NotificationPermissionPresentation.uiState(
            granted = granted,
            requiresRuntime = NotificationPermission.requiresRuntimePermission()
        )
        settingsNotificationsStatusText.text = string(
            if (ui == NotificationPermissionUiState.ON) R.string.settings_notifications_status_on
            else R.string.settings_notifications_status_off
        )
        settingsNotificationsActionButton.text = string(
            if (ui == NotificationPermissionUiState.ON) R.string.settings_notifications_open_system_action
            else R.string.settings_notifications_enable_action
        )
        notificationSelectionSuppressed = true
        val updatesOn = notificationPreferences.isCategoryEnabled(NotificationCategory.APP_UPDATES)
        notificationUpdatesOnRadio.isChecked = updatesOn
        notificationUpdatesOffRadio.isChecked = !updatesOn
        val remindersOn = notificationPreferences.isCategoryEnabled(NotificationCategory.BACKUP_REMINDERS)
        notificationRemindersOnRadio.isChecked = remindersOn
        notificationRemindersOffRadio.isChecked = !remindersOn
        val paymentsOn = notificationPreferences.isCategoryEnabled(NotificationCategory.PAYMENT_REMINDERS)
        notificationPaymentsOnRadio.isChecked = paymentsOn
        notificationPaymentsOffRadio.isChecked = !paymentsOn
        notificationSelectionSuppressed = false
    }

    private fun onNotificationsActionClicked() {
        if (!NotificationPermission.requiresRuntimePermission()) {
            openSystemNotificationSettings()
            return
        }
        if (NotificationPermission.isGranted(this)) {
            openSystemNotificationSettings()
            return
        }
        // Intentional Settings-only prompt — not on cold start.
        requestNotificationPermissionLauncher.launch(NotificationPermission.PERMISSION)
    }

    private fun openSystemNotificationSettings() {
        val intent = Intent().apply {
            action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        runCatching { startActivity(intent) }
    }

    private fun handleNotificationDeepLink(intent: Intent?) {
        val raw = intent?.getStringExtra(NotificationCoordinator.EXTRA_NOTIFICATION_DEEP_LINK) ?: return
        intent.removeExtra(NotificationCoordinator.EXTRA_NOTIFICATION_DEEP_LINK)
        val link = runCatching { NotificationDeepLink.valueOf(raw) }.getOrNull() ?: return
        when (link) {
            NotificationDeepLink.UPDATE_INFO -> {
                showDestination(Destination.SETTINGS)
                pendingSettingsScrollToSection = settingsAboutSection
                settingsScreen.post {
                    scrollSettingsToPendingSection()
                    showPrivateBuildUpdateInfo()
                }
            }
            NotificationDeepLink.BACKUP_DATA -> {
                pendingSettingsScrollToSection = settingsDataSection
                showDestination(Destination.SETTINGS)
                scrollSettingsToPendingSection()
            }
            NotificationDeepLink.NOTIFICATION_SETTINGS -> {
                pendingSettingsScrollToSection = settingsNotificationsSection
                showDestination(Destination.SETTINGS)
                scrollSettingsToPendingSection()
            }
            NotificationDeepLink.KHATA_PARTY -> {
                val partyId = intent.getStringExtra(NotificationCoordinator.EXTRA_PARTY_ID)
                intent.removeExtra(NotificationCoordinator.EXTRA_PARTY_ID)
                if (partyId != null) openPartyKhataFor(partyId)
            }
        }
    }

    private fun renderAccountSettingsSection() {
        val user = localUserService.ensureLocalUser()
        val link = accountLinkService.linkState(user.userId)
        val ui = AccountSettingsPresentation.uiState(link, hasActiveSession = null)
        when (ui.status) {
            AccountConnectionStatus.LOCAL_ONLY -> {
                settingsAccountStatusLabel.text = string(R.string.settings_account_status_local_only)
                settingsAccountStatusDetail.text = string(R.string.settings_account_local_only_detail)
            }
            AccountConnectionStatus.CONNECTED -> {
                settingsAccountStatusLabel.text = string(R.string.settings_account_status_connected)
                settingsAccountStatusDetail.text = string(R.string.settings_account_connected_detail)
            }
        }
        settingsAccountEmailSignInButton.visibility =
            if (ui.status == AccountConnectionStatus.LOCAL_ONLY) View.VISIBLE else View.GONE
        settingsAccountSignInRequiredText.visibility =
            if (ui.showSignInRequired) View.VISIBLE else View.GONE
        if (ui.showSignInRequired) {
            settingsAccountSignInRequiredText.text = string(R.string.settings_account_sign_in_required)
        }
    }

    // --- Email OTP sign-in (ADR-0004) --------------------------------------

    private fun showEmailSignInDialog() {
        val emailInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            hint = string(R.string.email_input_hint)
            setPadding(dp(20), 0, dp(20), 0)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(emailInput)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.email_sign_in_title))
            .setView(container)
            .setPositiveButton(string(R.string.email_input_next), null)
            .setNegativeButton(string(R.string.action_cancel), null)
            .create()
        val continueButton: () -> Unit = {
            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                showToast(R.string.account_error_invalid_email)
            } else {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) { emailOtpFlow.request(email) }
                    when (result) {
                        is EmailOtpFlowResult.Success -> {
                            dialog.dismiss()
                            showOtpDialog(email)
                        }
                        is EmailOtpFlowResult.Error -> {
                            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                            showToast(flowErrorStringRes(result.error))
                        }
                    }
                }
            }
        }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { continueButton() }
        }
        emailInput.setOnEditorActionListener { _, _, _ ->
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
            true
        }
        dialog.show()
    }

    private fun showOtpDialog(email: String) {
        val messageText = TextView(this).apply {
            text = string(R.string.email_otp_message_format, email)
            setLineSpacing(0f, 1.2f)
        }
        val codeInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = string(R.string.otp_input_hint)
            setPadding(dp(20), 0, dp(20), 0)
        }
        val errorText = TextView(this).apply {
            text = ""
            setTextColor(getColor(R.color.textSecondary))
            setPadding(dp(4), dp(4), dp(4), 0)
        }
        val resendText = TextView(this).apply {
            setPadding(dp(4), dp(8), dp(4), 0)
            setTextColor(getColor(R.color.textSecondary))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(messageText)
            addView(codeInput)
            addView(errorText)
            addView(resendText)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(string(R.string.email_otp_title))
            .setView(content)
            .setPositiveButton(string(R.string.otp_submit_action), null)
            .setNegativeButton(string(R.string.action_cancel), null)
            .create()

        fun renderResend() {
            val availableAt = emailOtpFlow.resendAvailableAtEpochMillis()
            val remainingSeconds = availableAt?.let { (it - System.currentTimeMillis()) } ?: 0L
            resendText.text = if (remainingSeconds > 0) {
                string(R.string.otp_resend_available_in_format, (remainingSeconds + 999) / 1000)
            } else {
                string(R.string.otp_resend_action)
            }
            resendText.setTextColor(
                getColor(if (remainingSeconds > 0) R.color.textSecondary else R.color.bottomNavSelectedContent)
            )
        }

        fun onResendClicked() {
            if (!emailOtpFlow.isAwaitingCode()) return
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
            errorText.text = ""
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) { emailOtpFlow.resend() }
                when (result) {
                    is EmailOtpFlowResult.Success -> {
                        codeInput.text?.clear()
                        renderResend()
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                    }
                    is EmailOtpFlowResult.Error -> {
                        errorText.text = string(flowErrorStringRes(result.error))
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                        renderResend()
                    }
                }
            }
        }

        dialog.setOnShowListener {
            resendText.setOnClickListener { onResendClicked() }
            renderResend()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val code = codeInput.text.toString().trim()
                if (code.isEmpty()) {
                    errorText.text = string(R.string.account_error_invalid_email_or_code)
                    return@setOnClickListener
                }
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
                errorText.text = ""
                lifecycleScope.launch {
                    val result = withContext(Dispatchers.IO) { emailOtpFlow.verify(code) }
                    when (result) {
                        is EmailOtpFlowResult.Error -> {
                            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                            errorText.text = string(flowErrorStringRes(result.error))
                            renderResend()
                        }
                        is EmailOtpFlowResult.Success -> {
                            val established = (result.state as? EmailOtpFlowState.Established)
                                ?: return@launch
                            persistEmailOtpEstablishment(established.response, dialog::dismiss)
                        }
                    }
                }
            }
            lifecycleScope.launch {
                while (isActive && dialog.isShowing) {
                    renderResend()
                    delay(1000)
                }
            }
        }
        codeInput.setOnEditorActionListener { _, _, _ ->
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
            true
        }
        dialog.show()
    }

    private fun persistEmailOtpEstablishment(
        response: EstablishAccountResponse,
        onDone: () -> Unit
    ) {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                onlineAccountService.persistEstablishment(
                    localUserId = localUserService.currentUser()?.userId
                        ?: localUserService.ensureLocalUser().userId,
                    response = response
                )
            }
            when (result) {
                is OnlineAccountResult.Success -> {
                    emailOtpFlow.reset()
                    onDone()
                    renderAccountSettingsSection()
                    showToast(R.string.toast_account_signed_in)
                }
                is OnlineAccountResult.Failure -> {
                    emailOtpFlow.reset()
                    val messageRes = when (result.reason) {
                        OnlineAccountFailureReason.ACCOUNT_LINK_CONFLICT -> R.string.account_error_account_conflict
                        else -> R.string.account_error_unavailable
                    }
                    showToast(messageRes)
                }
            }
        }
    }

    private fun flowErrorStringRes(error: EmailOtpFlowError): Int = when (error) {
        EmailOtpFlowError.INVALID_CODE -> R.string.account_error_invalid_email_or_code
        EmailOtpFlowError.OTP_EXPIRED -> R.string.account_error_otp_expired
        EmailOtpFlowError.OTP_RATE_LIMITED -> R.string.account_error_otp_rate_limited
        EmailOtpFlowError.RESEND_NOT_READY -> R.string.email_otp_resend_not_ready
        EmailOtpFlowError.CONNECTION -> R.string.account_error_transport
        EmailOtpFlowError.UNAVAILABLE -> R.string.account_error_unavailable
    }

    private fun renderFarmsList() {
        farmsListContainer.removeAllViews()
        val persisted = service.farmIds()
        val owned = localUserService.ownedFarmIds()
        val visibleIds = FarmManagement.visibleFarmIds(persisted, owned)
        val activeId = service.currentFarmId()
        farmsEmptyText.visibility = if (visibleIds.isEmpty()) View.VISIBLE else View.GONE
        farmsEmptyText.text = string(R.string.farms_empty_text)
        val secondaryColor = getColor(R.color.textSecondary)
        val badgeTextColor = getColor(R.color.farmActiveBadgeText)
        for (farmId in visibleIds) {
            val farm = service.loadFarm(farmId) ?: continue
            val isActive = farm.id == activeId
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
                minimumHeight = dp(56)
                isClickable = true
                isFocusable = true
                background = getDrawable(R.drawable.bg_farm_list_row)
            }
            val nameView = TextView(this).apply {
                text = farm.name
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setLineSpacing(0f, 1.1f)
            }
            row.addView(nameView)
            if (isActive) {
                val badge = TextView(this).apply {
                    text = string(R.string.farm_active_badge)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(badgeTextColor)
                    background = getDrawable(R.drawable.bg_farm_active_badge)
                    // Keep badge subordinate to the farm name (not color-only).
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(8) }
                }
                row.addView(badge)
            }
            val currencyLabel = FarmCurrencies.label(farm.currencyCode, presentationLocale)
            row.addView(
                TextView(this).apply {
                    text = currencyLabel
                    setTextColor(secondaryColor)
                    setLineSpacing(0f, 1.1f)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(6) }
                }
            )
            row.setOnClickListener { openFarmDetails(farm.id) }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            farmsListContainer.addView(row, lp)
        }
    }

    private fun renderFarmDetails() {
        val farmId = managedFarmId ?: return showDestination(Destination.FARMS)
        val farm = service.loadFarm(farmId) ?: run {
            managedFarmId = null
            showDestination(Destination.FARMS)
            return
        }
        val isActive = farm.id == service.currentFarmId()
        farmDetailsNameText.text = farm.name
        farmDetailsCurrencyText.text = FarmCurrencies.label(farm.currencyCode, presentationLocale)
        farmDetailsActiveStatusText.text = string(
            if (isActive) R.string.farm_active_status else R.string.farm_inactive_status
        )
        farmDetailsActiveStatusText.setTextColor(
            getColor(if (isActive) R.color.farmActiveBadgeText else R.color.textSecondary)
        )
        farmDetailsSwitchButton.visibility = if (isActive) View.GONE else View.VISIBLE
        renderFarmActivitiesSection(farm, farmDetailsActivitiesContainer, farmDetailsActivitiesEmptyText)
        renderFarmActivityBreakdown(farm)
    }

    private fun renderAddFarmScreen() {
        addFarmCurrencyCode = FarmCurrencies.defaultFor(Locale.getDefault())
        addFarmCurrencyText.text = FarmCurrencies.label(addFarmCurrencyCode, presentationLocale)
        addFarmActivitiesText.text = activitySummaryText(addFarmActivities)
    }

    private fun openFarmDetails(farmId: String) {
        managedFarmId = farmId
        showDestination(Destination.FARM_DETAILS)
    }

    private fun openAddFarmScreen() {
        addFarmNameInput.setText("")
        addFarmActivities = emptySet()
        renderAddFarmScreen()
        showDestination(Destination.ADD_FARM)
    }

    private fun createFarmFromAddScreen() {
        if (!requireMutationsAllowed()) return
        val name = addFarmNameInput.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            showValidationMessage(FarmUiError.FARM_NAME_REQUIRED.resourceId)
            return
        }
        try {
            val farm = service.createFarm(name, addFarmCurrencyCode, addFarmActivities.toList())
            service.setCurrentFarmId(farm.id)
            localUserService.associateFarm(farm.id)
            currentFarmId = farm.id
            managedFarmId = farm.id
            khataPartyId = null
            editingPartyId = null
            tradeEditorState = null
            settlementEditorState = null
            render()
            showDestination(Destination.TODAY)
            showToast(R.string.toast_farm_created)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "add farm failed")
        }
    }

    private fun switchToManagedFarm() {
        val farmId = managedFarmId ?: return
        try {
            service.setCurrentFarmId(farmId)
            currentFarmId = farmId
            khataPartyId = null
            editingPartyId = null
            tradeEditorState = null
            settlementEditorState = null
            render()
            renderFarmDetails()
            showToast(R.string.toast_farm_switched)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "switch farm failed")
        }
    }

    private fun showManagedFarmCurrencyChooser() {
        val farmId = managedFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        showCurrencyChooser(farm.currencyCode) { code ->
            if (code != farm.currencyCode) {
                if (farm.hasMonetaryRecords()) {
                    showChangeCurrencyConfirmation(farm.currencyCode, code)
                } else {
                    applyFarmCurrencyChange(code)
                }
            }
        }
    }

    private fun activityDisplayName(activity: FarmActivityType): String =
        getString(FarmLabels.activityTypeRes(activity))

    private fun activitySummaryText(activities: Set<FarmActivityType>): String {
        if (activities.isEmpty()) return string(R.string.farm_activities_none_text)
        return FarmActivityCatalog.displayOrder.filter { it in activities }
            .joinToString("\n", transform = ::activityDisplayName)
    }

    private fun showFarmActivitiesChooser(
        current: Set<FarmActivityType>,
        onSelected: (Set<FarmActivityType>) -> Unit
    ) {
        val order = FarmOrdering.farmActivities
        val checked = BooleanArray(order.size) { order[it] in current }
        val labels = order.map { activityDisplayName(it) }.toTypedArray()
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.farm_activities_dialog_title)
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val result = order.filterIndexed { index, _ -> checked[index] }.toSet()
                onSelected(result)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun showManagedFarmActivitiesChooser() {
        val farmId = managedFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        showFarmActivitiesChooser(farm.activities.toSet()) { selected ->
            service.setFarmActivities(farmId, selected)
            renderFarmDetails()
        }
    }

    private fun renderFarmActivitiesSection(
        farm: com.susankhya.kisab.domain.FarmState,
        container: LinearLayout,
        emptyText: TextView
    ) {
        container.removeAllViews()
        val enabled = FarmActivityCatalog.displayOrder.filter { it in farm.activities }
        val disabled = FarmActivityCatalog.displayOrder.filter { it in farm.disabledActivities }
        emptyText.visibility = if (enabled.isEmpty()) View.VISIBLE else View.GONE
        enabled.forEach { activity ->
            container.addView(
                activityRow(activity, enabled = true) {
                    service.disableFarmActivity(farm.id, activity)
                    renderFarmDetails()
                }
            )
        }
        disabled.forEach { activity ->
            container.addView(
                activityRow(activity, enabled = false) {
                    service.reEnableFarmActivity(farm.id, activity)
                    renderFarmDetails()
                }
            )
        }
    }

    private fun activityRow(
        activity: FarmActivityType,
        enabled: Boolean,
        onToggle: () -> Unit
    ): View {
        val label = string(
            if (enabled) R.string.farm_activity_enabled_format else R.string.farm_activity_disabled_format,
            activityDisplayName(activity)
        )
        val button = Button(this)
        button.text = label
        button.minHeight = dp(48)
        button.setOnClickListener { onToggle() }
        return button
    }

    private fun renderFarmActivityBreakdown(farm: com.susankhya.kisab.domain.FarmState) {
        val breakdown = service.farmActivityBreakdown(farm.id)
        val secondaryColor = getColor(R.color.textSecondary)
        farmDetailsBreakdownContainer.removeAllViews()
        if (breakdown.isEmpty()) {
            val empty = TextView(this).apply {
                setText(R.string.farm_activity_breakdown_empty_text)
                setTextColor(secondaryColor)
            }
            farmDetailsBreakdownContainer.addView(empty)
            return
        }
        breakdown.forEach { total ->
            val cashLine = string(
                R.string.farm_activity_breakdown_row_format,
                if (total.activity == null) string(R.string.activity_general) else activityDisplayName(total.activity),
                formatMoney(farm.currencyCode, total.incomeMinor),
                formatMoney(farm.currencyCode, total.expenseMinor),
                formatMoney(farm.currencyCode, total.balanceMinor)
            )
            val tradeLine = string(
                R.string.farm_activity_breakdown_trade_row_format,
                formatMoney(farm.currencyCode, total.grossSalesMinor),
                formatMoney(farm.currencyCode, total.grossPurchasesMinor),
                formatMoney(farm.currencyCode, total.paymentsReceivedMinor),
                formatMoney(farm.currencyCode, total.paymentsMadeMinor)
            )
            val hasTrade = total.grossSalesMinor != 0L || total.grossPurchasesMinor != 0L ||
                total.paymentsReceivedMinor != 0L || total.paymentsMadeMinor != 0L
            val row = TextView(this).apply {
                this.text = if (hasTrade) "$cashLine\n$tradeLine" else cashLine
                setTextColor(secondaryColor)
                setLineSpacing(0f, 1.1f)
                setPadding(0, dp(4), 0, dp(4))
            }
            farmDetailsBreakdownContainer.addView(row)
        }
    }

    private fun onTextSizeSelected(textSizeSp: Int) {
        val coerced = AppTextSize.coerce(textSizeSp)
        textSizePreferences.save(coerced)
        settingsTextSizeValueText.text = string(R.string.text_size_value_format, coerced)
        applyAppTextSize()
    }

    private fun syncTextSizeSelection() {
        val selected = textSizePreferences.load()
        textSizeChangeSuppressed = true
        settingsTextSizeSeekBar.max = AppTextSize.MAX_SP - AppTextSize.MIN_SP
        settingsTextSizeSeekBar.progress = selected - AppTextSize.MIN_SP
        settingsTextSizeValueText.text = string(R.string.text_size_value_format, selected)
        textSizeChangeSuppressed = false
    }

    private fun syncAppearanceSelection() {
        appearanceSelectionSuppressed = true
        val currencyDisplay = appearancePreferences.currencyDisplayOn()
        currencyDisplayOnRadio.isChecked = currencyDisplay
        currencyDisplayOffRadio.isChecked = !currencyDisplay
        val numberGrouping = appearancePreferences.numberGroupingOn()
        numberGroupingOnRadio.isChecked = numberGrouping
        numberGroupingOffRadio.isChecked = !numberGrouping
        val mode = appearancePreferences.appearanceMode()
        appearanceModeFollowSystemRadio.isChecked = mode == AppearanceMode.FOLLOW_SYSTEM
        appearanceModeLightRadio.isChecked = mode == AppearanceMode.LIGHT
        appearanceModeDarkRadio.isChecked = mode == AppearanceMode.DARK
        appearanceSelectionSuppressed = false
    }

    private fun onCurrencyDisplaySelected(on: Boolean) {
        appearancePreferences.saveCurrencyDisplay(on)
        render()
    }

    private fun onNumberGroupingSelected(on: Boolean) {
        appearancePreferences.saveNumberGrouping(on)
        render()
    }

    private fun onAppearanceModeSelected(mode: AppearanceMode) {
        appearancePreferences.saveAppearanceMode(mode)
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
    }

    private fun applyAppTextSize() {
        val scale = textSizePreferences.load().toFloat() / AppTextSize.BASE_SP
        applyTextScale(shellRoot, scale)
    }

    /** Dialog windows sit outside [shellRoot]; scale their content with the same app text size and resize for IME. */
    private fun scaleDialogContent(dialog: AlertDialog) {
        val root = dialog.window?.decorView ?: return
        dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val scale = textSizePreferences.load().toFloat() / AppTextSize.BASE_SP
        applyTextScale(root, scale)
    }

    private fun applyTextScale(view: View, scale: Float) {
        if (view is TextView) {
            val original = originalTextSizesPx.getOrPut(view) { view.textSize }
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, original * scale)
        }
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                applyTextScale(view.getChildAt(index), scale)
            }
        }
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationDeepLink(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::privateBuildExpiryGate.isInitialized) {
            val snapshot = privateBuildExpirySnapshot()
            val dayKey = PrivateBuildExpiryPresentation.localDayKey(
                snapshot.evaluationEpochMillis, deviceZone
            )
            val already = privateBuildWarningStore.lastWarningDayKey() == dayKey
            updatePrivateBuildExpiryBanner(
                snapshot,
                PrivateBuildExpiryPresentation.uiHints(snapshot, already)
            )
        }
    }

    private fun privateBuildExpirySnapshot(): PrivateBuildExpirySnapshot =
        privateBuildExpiryGate.snapshot()

    private fun requireMutationsAllowed(): Boolean {
        if (privateBuildExpiryGate.mutationsAllowed()) return true
        showToast(R.string.private_build_expiry_blocked_toast)
        return false
    }

    private fun ensurePrivateBuildExpiryUi() {
        val snapshot = privateBuildExpirySnapshot()
        val dayKey = PrivateBuildExpiryPresentation.localDayKey(
            snapshot.evaluationEpochMillis,
            deviceZone
        )
        val already = privateBuildWarningStore.lastWarningDayKey() == dayKey
        val hints = PrivateBuildExpiryPresentation.uiHints(snapshot, already)
        updatePrivateBuildExpiryBanner(snapshot, hints)
        if (!privateBuildExpiryStartupHandled) {
            privateBuildExpiryStartupHandled = true
            if (hints.shouldShowStartupDialog) {
                if (hints.kind == PrivateBuildExpiryPresentation.MessageKind.WARNING_DAYS_REMAINING) {
                    privateBuildWarningStore.markWarningShown(dayKey)
                }
                showPrivateBuildExpiryDialog(snapshot, hints)
            }
        }
    }

    private fun updatePrivateBuildExpiryBanner(
        snapshot: PrivateBuildExpirySnapshot,
        hints: PrivateBuildExpiryPresentation.UiHints
    ) {
        if (!hints.showPersistentBanner) {
            privateBuildExpiryBanner.visibility = View.GONE
            return
        }
        privateBuildExpiryBanner.visibility = View.VISIBLE
        privateBuildExpiryBanner.text = when (hints.kind) {
            PrivateBuildExpiryPresentation.MessageKind.EXPIRED_BANNER ->
                string(R.string.private_build_expiry_banner_expired)
            PrivateBuildExpiryPresentation.MessageKind.CRITICAL_DAYS_REMAINING ->
                resources.getQuantityString(
                    R.plurals.private_build_expiry_banner_critical_format,
                    snapshot.daysRemaining.toInt(),
                    snapshot.daysRemaining.toInt()
                )
            else -> string(R.string.private_build_expiry_banner_expired)
        }
        privateBuildExpiryBanner.setOnClickListener { showPrivateBuildUpdateInfo() }
    }

    private fun showPrivateBuildExpiryDialog(
        snapshot: PrivateBuildExpirySnapshot,
        hints: PrivateBuildExpiryPresentation.UiHints
    ) {
        val dateText = PrivateBuildExpiryPresentation.formatExpiryDate(
            snapshot.expiresAtEpochMillis,
            presentationLocale,
            deviceZone
        )
        val (titleRes, message) = when (hints.kind) {
            PrivateBuildExpiryPresentation.MessageKind.WARNING_DAYS_REMAINING ->
                R.string.private_build_expiry_dialog_warning_title to resources.getQuantityString(
                    R.plurals.private_build_expiry_dialog_warning_message_format,
                    snapshot.daysRemaining.toInt(),
                    snapshot.daysRemaining.toInt(),
                    dateText
                )
            PrivateBuildExpiryPresentation.MessageKind.CRITICAL_DAYS_REMAINING ->
                R.string.private_build_expiry_dialog_critical_title to resources.getQuantityString(
                    R.plurals.private_build_expiry_dialog_critical_message_format,
                    snapshot.daysRemaining.toInt(),
                    snapshot.daysRemaining.toInt(),
                    dateText
                )
            PrivateBuildExpiryPresentation.MessageKind.EXPIRED_BANNER ->
                R.string.private_build_expiry_dialog_expired_title to string(
                    R.string.private_build_expiry_dialog_expired_message
                )
            else -> return
        }
        AlertDialog.Builder(this)
            .setTitle(titleRes)
            .setMessage(message)
            .setPositiveButton(R.string.private_build_expiry_update_action) { _, _ ->
                showPrivateBuildUpdateInfo()
            }
            .setNegativeButton(R.string.action_done, null)
            .show()
    }

    private fun showPrivateBuildUpdateInfo() {
        checkForPrivateAppUpdate(showDialogWhenNoUpdate = true)
    }

    private fun checkForPrivateAppUpdate(showDialogWhenNoUpdate: Boolean = false) {
        // Store (Play) builds never use the private self-update channel.
        if (BuildConfig.STORE_BUILD) return
        val source = StaticManifestUpdateSource(BuildConfig.PRIVATE_UPDATE_MANIFEST_URL.takeIf { it.isNotBlank() })
        val current = VersionInfo(appVersionCode(), appVersionName())
        settingsAboutUpdateStatusText.text = string(R.string.update_status_checking)
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { source.checkForUpdate(current) }
            when (result) {
                is UpdateCheckResult.UpdateAvailable -> {
                    settingsAboutUpdateStatusText.text = string(R.string.update_status_update_available)
                    showUpdateDialog(current, result.info)
                }
                UpdateCheckResult.NoUpdate -> {
                    settingsAboutUpdateStatusText.text = string(R.string.update_status_up_to_date)
                    if (showDialogWhenNoUpdate) {
                        showNoUpdateDialog(current)
                    }
                }
                UpdateCheckResult.UnableToCheck -> {
                    settingsAboutUpdateStatusText.text = string(R.string.update_status_unable_to_check)
                    if (showDialogWhenNoUpdate) {
                        showUnableToCheckDialog(current)
                    }
                }
            }
        }
    }

    private fun showNoUpdateDialog(current: VersionInfo) {
        AlertDialog.Builder(this)
            .setTitle(R.string.update_dialog_title)
            .setMessage(
                string(R.string.update_dialog_current_version, current.versionName) + "\n\n" +
                    string(R.string.update_dialog_no_update_message)
            )
            .setPositiveButton(R.string.update_dialog_done_action, null)
            .show()
    }

    private fun showUnableToCheckDialog(current: VersionInfo) {
        AlertDialog.Builder(this)
            .setTitle(R.string.update_dialog_title)
            .setMessage(
                string(R.string.update_dialog_current_version, current.versionName) + "\n\n" +
                    string(R.string.update_dialog_unable_to_check_message)
            )
            .setPositiveButton(R.string.update_dialog_done_action, null)
            .show()
    }

    private fun showUpdateDialog(current: VersionInfo, update: UpdateInfo) {
        val notes = update.releaseNotes?.takeIf { it.isNotBlank() }
        val published = update.publishedAt?.takeIf { it.isNotBlank() }
        val details = buildString {
            append(string(R.string.update_dialog_current_version, current.versionName))
            append("\n")
            append(string(R.string.update_dialog_new_version, update.versionName))
            if (published != null) {
                append("\n")
                append(string(R.string.update_published_label))
                append(": ")
                append(published)
            }
            append("\n\n")
            append(string(R.string.update_dialog_saved_note))
            if (!notes.isNullOrBlank()) {
                append("\n\n")
                append(string(R.string.update_release_notes_label))
                append(":\n")
                append(notes)
            }
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.update_dialog_title)
            .setMessage(details)
            .setPositiveButton(R.string.update_dialog_download_action) { _, _ ->
                startPrivateApkDownload(update)
            }
            .setNegativeButton(R.string.update_dialog_done_action, null)
            .show()
    }

    private fun startPrivateApkDownload(update: UpdateInfo) {
        val installer = ApkInstaller(this)
        if (!installer.hasInstallPermission()) {
            settingsAboutUpdateStatusText.text = string(R.string.update_status_install_permission_required)
            showToast(R.string.update_install_permission_required)
            installer.openSettingsForInstallPermission()
            return
        }
        settingsAboutUpdateStatusText.text = string(R.string.update_status_download_in_progress)
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                ApkDownloader(this@FarmActivity).download(update.apkUrl, update.sha256)
            }
            if (result.isSuccess && result.file != null) {
                val launched = installer.launchInstall(result.file)
                if (!launched) {
                    settingsAboutUpdateStatusText.text = string(R.string.update_status_failed)
                    showToast(R.string.update_download_failed)
                } else {
                    settingsAboutUpdateStatusText.text = string(R.string.update_status_install_ready)
                }
            } else {
                settingsAboutUpdateStatusText.text = string(R.string.update_status_failed)
                showToast(if (result.error == "checksum mismatch") R.string.update_download_invalid else R.string.update_download_failed)
            }
        }
    }

    private fun privateBuildExpiryAboutSuffix(): String {
        val snapshot = privateBuildExpirySnapshot()
        if (!snapshot.enabled) return ""
        return if (snapshot.stage == PrivateBuildAccessStage.EXPIRED) {
            "\n\n" + string(R.string.private_build_expiry_about_expired)
        } else {
            val dateText = PrivateBuildExpiryPresentation.formatExpiryDate(
                snapshot.expiresAtEpochMillis,
                presentationLocale,
                deviceZone
            )
            "\n\n" + string(R.string.private_build_expiry_about_line_format, dateText)
        }
    }

    private fun appVersionCode(): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageManager.getPackageInfo(packageName, 0).longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0).versionCode.toLong()
        }
    }

    private fun appVersionName(): String {
        val versionName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0)).versionName
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0).versionName
        }
        return versionName ?: string(R.string.app_name)
    }

    private fun showAboutDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.dialog_about_title)
            .setMessage(
                string(
                    R.string.settings_about_version_format,
                    appVersionName()
                ) + "\n\n" + string(R.string.settings_about_privacy_note) + privateBuildExpiryAboutSuffix()
            )
            .setPositiveButton(R.string.action_done, null)
            .create()
        dialog.show()
        scaleDialogContent(dialog)
    }

    private fun onLanguageSelected(language: AppLanguage) {
        if (languagePreferences.load() == language) return
        languagePreferences.save(language)
        applyAppLanguage(language)
    }

    private fun onCalendarDisplaySelected(display: DateCalendarDisplay) {
        if (dateCalendarPreferences.load() == display) return
        dateCalendarPreferences.save(display)
        dateCalendarDisplay = display
        render()
    }

    private fun syncCalendarSelection() {
        calendarCheckSuppressed = true
        val selected = dateCalendarPreferences.load()
        dateCalendarDisplay = selected
        calendarBothRadio.isChecked = selected == DateCalendarDisplay.BOTH
        calendarBsPrimaryRadio.isChecked = selected == DateCalendarDisplay.BS_PRIMARY
        calendarGregorianOnlyRadio.isChecked = selected == DateCalendarDisplay.GREGORIAN_ONLY
        calendarCheckSuppressed = false
    }

    private fun syncLanguageSelection() {
        languageCheckSuppressed = true
        val selected = languagePreferences.load()
        languageFollowDeviceRadio.isChecked = selected == AppLanguage.FOLLOW_DEVICE
        languageEnglishRadio.isChecked = selected == AppLanguage.ENGLISH
        languageNepaliRadio.isChecked = selected == AppLanguage.NEPALI
        languageCheckSuppressed = false
    }

    private fun applyAppLanguage(language: AppLanguage) {
        val tag = language.languageTag
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            applySystemLocales(tag)
        } else {
            AppCompatDelegate.setApplicationLocales(
                if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun applySystemLocales(tag: String?) {
        getSystemService(LocaleManager::class.java).applicationLocales =
            if (tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
    }

    private fun toggleFarmTools() {
        toolsExpanded = !toolsExpanded
        updateToolsExpansion()
    }

    private fun updateToolsExpansion() {
        farmToolsContainer.visibility = if (toolsExpanded) View.VISIBLE else View.GONE
        farmToolsToggleButton.text = string(
            if (toolsExpanded) R.string.hide_farm_tools_action else R.string.show_farm_tools_action
        )
    }

    private fun scrollEditorIntoView() {
        scrollView.post { scrollView.smoothScrollTo(0, transactionEditorContainer.top) }
    }

    // --- Backup -------------------------------------------------------------

    private fun exportBackup() {
        exportBackupForFarm(currentFarmId ?: return showMissingFarmMessage())
    }

    private fun exportBackupForFarm(farmId: String) {
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val backupContent = FarmBackupCodec.encode(farm)
        pendingExportFarmId = farmId
        pendingExportContent = backupContent
        val safeName = backupFileSafeName(farm.name)
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, string(R.string.backup_filename_format, safeName))
        }
        createBackupDocumentLauncher.launch(intent)
    }

    private fun backupFileSafeName(farmName: String): String =
        farmName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
            .takeIf { it.isNotBlank() } ?: string(R.string.backup_filename_fallback)

    private fun shareBackup() {
        val farmId = currentFarmId ?: return showMissingFarmMessage()
        val farm = service.loadFarm(farmId) ?: return showMissingFarmMessage()
        val backupContent = FarmBackupCodec.encode(farm)
        val file = File(File(cacheDir, "backups").apply { mkdirs() }, string(R.string.backup_filename_format, backupFileSafeName(farm.name)))
        runCatching {
            file.writeText(backupContent, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, string(R.string.share_backup_action)))
        }.onFailure {
            showToast(R.string.share_backup_failed)
        }
    }

    internal fun createBackupContentForCurrentFarm(): String? {
        val farmId = currentFarmId ?: return null
        val farm = service.loadFarm(farmId) ?: return null
        return FarmBackupCodec.encode(farm)
    }

    internal fun createBackupContentForFarm(farmId: String): String? {
        val farm = service.loadFarm(farmId) ?: return null
        return FarmBackupCodec.encode(farm)
    }

    private fun importBackup() {
        if (!requireMutationsAllowed()) return
        openBackupDocumentLauncher.launch(arrayOf("application/octet-stream"))
    }

    internal fun handleImportedBackupContent(content: String) {
        try {
            val envelope = FarmBackupCodec.decode(content)
            val localFarm = service.loadFarm(envelope.farm.id)
            val preview = FarmImportPreviewFactory.build(
                backupFarm = envelope.farm,
                localFarm = localFarm,
                exportedAt = envelope.exportedAt
            )
            showImportConfirmation(envelope.farm, preview)
        } catch (exception: FarmBackupException) {
            showValidationMessage(FarmUiError.fromBackupFailure(exception).resourceId)
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "import backup content failed")
        }
    }

    private fun showImportConfirmation(farm: FarmState, preview: FarmImportPreview) {
        val message = buildImportPreviewMessage(farm, preview)
        val titleRes = if (preview.isUpdate) {
            R.string.dialog_import_update_title
        } else {
            R.string.dialog_import_add_title
        }
        val actionRes = if (preview.isUpdate) {
            R.string.action_update_farm
        } else {
            R.string.action_add_imported_farm
        }
        AlertDialog.Builder(this)
            .setTitle(string(titleRes))
            .setMessage(message)
            .setPositiveButton(string(actionRes)) { _, _ ->
                if (editorState != null && isEditorDirty()) {
                    showDiscardDialog { replaceFarmWith(farm, preview.isUpdate) }
                } else {
                    closeEditor()
                    replaceFarmWith(farm, preview.isUpdate)
                }
            }
            .setNegativeButton(string(R.string.action_cancel)) { _, _ ->
                showToast(R.string.toast_import_cancelled)
            }
            .show()
    }

    internal fun buildImportPreviewMessage(farm: FarmState, preview: FarmImportPreview): String {
        val lines = mutableListOf<String>()
        lines += string(
            if (preview.isUpdate) R.string.dialog_import_update_headline
            else R.string.dialog_import_add_headline
        )
        lines += ""
        lines += string(R.string.dialog_import_backup_farm_line_format, preview.backupFarmName)
        preview.localFarmNameIfDifferent?.let { localName ->
            lines += string(R.string.dialog_import_local_farm_line_format, localName)
        }
        lines += string(
            R.string.dialog_import_currency_line_format,
            FarmCurrencies.label(preview.backupCurrencyCode, presentationLocale)
        )
        preview.backupExportedAt?.let { exportedAt ->
            lines += string(
                R.string.dialog_import_exported_at_line_format,
                timePresentation.displayDateTime(presentationLocale, deviceZone, exportedAt)
            )
        }
        val balanceText = try {
            formatMoney(farm.currencyCode, FarmTotals.of(farm.transactions).balanceMinor)
        } catch (exception: ArithmeticException) {
            Log.e(LOG_TAG, "imported farm totals overflow", exception)
            formatMoney(farm.currencyCode, 0L)
        }
        lines += string(
            R.string.dialog_import_summary_line_format,
            formatCount(preview.backupEntryCount),
            formatCount(preview.backupTransactionCount),
            balanceText
        )
        preview.diffHints?.let { diff ->
            if (diff.nameChanged && preview.localFarmNameIfDifferent != null) {
                lines += string(
                    R.string.dialog_import_diff_name_format,
                    preview.localFarmNameIfDifferent,
                    preview.backupFarmName
                )
            }
            if (diff.currencyChanged) {
                val localFarm = service.loadFarm(farm.id)
                if (localFarm != null) {
                    lines += string(
                        R.string.dialog_import_diff_currency_format,
                        FarmCurrencies.label(localFarm.currencyCode, presentationLocale),
                        FarmCurrencies.label(preview.backupCurrencyCode, presentationLocale)
                    )
                }
            }
            if (diff.recordCountChanged) {
                lines += string(
                    R.string.dialog_import_diff_records_format,
                    formatCount(diff.localRecordCount),
                    formatCount(diff.backupRecordCount)
                )
            }
        }
        lines += ""
        lines += string(
            if (preview.isUpdate) R.string.dialog_import_update_note
            else R.string.dialog_import_add_note
        )
        return lines.joinToString("\n")
    }

    private fun replaceFarmWith(farm: FarmState, isUpdate: Boolean) {
        if (!requireMutationsAllowed()) return
        closeEditor()
        // Multi-farm safe: same id updates that farm only; new id adds another farm.
        // Other local farms are never wiped. Ownership of other farms is unchanged.
        try {
            service.importFarm(farm)
            localUserService.associateFarm(farm.id)
            currentFarmId = farm.id
            render()
            showToast(
                if (isUpdate) R.string.toast_farm_updated_from_backup
                else R.string.toast_farm_added_from_backup
            )
        } catch (exception: Exception) {
            showUnexpectedFailure(exception, "import farm failed")
            currentFarmId = service.currentFarmId()
            render()
        }
    }

    private fun buildImportedFarmSummary(farm: FarmState): String {
        val currencyCode = farm.currencyCode
        val totals = try {
            FarmTotals.of(farm.transactions)
        } catch (exception: ArithmeticException) {
            Log.e(LOG_TAG, "imported farm totals overflow", exception)
            showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
            return ""
        }
        return string(
            R.string.imported_farm_summary_format,
            formatCount(farm.entries.size),
            formatCount(farm.transactions.size),
            formatMoney(currencyCode, totals.balanceMinor)
        )
    }

    // --- Presentation helpers (also test seams) ------------------------------

    internal fun formattedBalance(currencyCode: String?, balanceMinor: Long): String =
        formatMoney(currencyCode ?: "NPR", balanceMinor)

    internal fun formatMoney(currencyCode: String, amountMinor: Long): String =
        moneyFormatter.format(
            presentationLocale,
            currencyCode,
            amountMinor,
            showCurrency = appearancePreferences.currencyDisplayOn(),
            grouping = appearancePreferences.numberGroupingOn()
        )

    internal fun formatCount(value: Int): String =
        numberFormatter.format(
            presentationLocale,
            value,
            grouping = appearancePreferences.numberGroupingOn()
        )

    internal fun displayTransactionTime(transaction: FarmTransaction): String =
        timePresentation.displayDateTimeWithCalendar(presentationLocale, deviceZone, transaction.occurredAt, dateCalendarDisplay)

    internal fun editFieldAmount(currencyCode: String, amountMinor: Long): String =
        moneyFormatter.toEditFieldValue(presentationLocale, currencyCode, amountMinor)

    internal fun editorOccurredAtIsoForTest(): String? =
        editorState?.occurredAt?.atZoneSameInstant(deviceZone)
            ?.toOffsetDateTime()
            ?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    internal fun pickerUses24HourView(): Boolean = DateFormat.is24HourFormat(this)

    // --- Validation and messages ---------------------------------------------

    private fun showEditorError(error: FarmUiError, field: View?, vararg formatArgs: Any) {
        showValidationMessage(error.resourceId, *formatArgs)
        field?.requestFocus()
    }

    private fun selectedEntryKind(): FarmEntryKind = FarmOrdering.entryKinds[entryKindSpinner.selectedItemPosition]

    private fun selectedTransactionType(): TransactionType =
        if (transactionTypeExpenseRadio.isChecked) TransactionType.EXPENSE else TransactionType.INCOME

    private fun activeFarmActivities(): Set<FarmActivityType> {
        val farm = currentFarmId?.let { service.loadFarm(it) } ?: return emptySet()
        return farm.activities.toSet()
    }

    private fun farmPlanningCalculatorChoices(): List<FarmPlanningCalculator> =
        FarmActivityCatalog.orderedCalculators(activeFarmActivities())

    private fun transactionCategoryChoices(type: TransactionType): List<TransactionCategory> =
        FarmActivityCatalog.orderedCategories(activeFarmActivities(), type)

    private fun selectedTransactionCategory(): TransactionCategory {
        val type = selectedTransactionType()
        val categories = transactionCategoryChoices(type)
        val position = transactionCategorySpinner.selectedItemPosition.coerceIn(0, categories.size - 1)
        return categories[position]
    }

    private fun refreshCategoryChoices(type: TransactionType) {
        val categories = transactionCategoryChoices(type)
        transactionCategorySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories.map { FarmLabels.transactionCategory(this, it) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun transactionActivityChoices(): List<FarmActivityType?> {
        val farm = currentFarmId?.let { service.loadFarm(it) } ?: return listOf(null)
        return FarmActivityCatalog.activityChoices(farm.activities.toSet(), editorState?.activity)
    }

    private fun selectedTransactionActivity(): FarmActivityType? {
        val choices = transactionActivityChoices()
        val position = transactionActivitySpinner.selectedItemPosition.coerceIn(0, choices.size - 1)
        return choices[position]
    }

    private fun refreshActivityChoices(currentActivity: FarmActivityType?) {
        val farm = currentFarmId?.let { service.loadFarm(it) }
        val hasEnabled = farm != null && farm.activities.isNotEmpty()
        val show = hasEnabled || currentActivity != null
        transactionActivityLabel.visibility = if (show) View.VISIBLE else View.GONE
        transactionActivitySpinner.visibility = if (show) View.VISIBLE else View.GONE
        val choices = if (farm == null) listOf<FarmActivityType?>(null)
        else FarmActivityCatalog.activityChoices(farm.activities.toSet(), currentActivity)
        transactionActivitySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            choices.map { activity ->
                if (activity == null) string(R.string.transaction_activity_general_option)
                else activityDisplayName(activity)
            }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun onTransactionActivityChanged() {
        val state = editorState ?: return
        val updated = state.copy(activity = selectedTransactionActivity())
        editorState = updated
        refreshCategoryChoices(updated.type)
        val categoryIndex = transactionCategoryChoices(updated.type).indexOf(updated.category).coerceAtLeast(0)
        transactionCategorySpinner.setSelection(categoryIndex)
    }

    private fun showValidationMessage(@StringRes resId: Int, vararg formatArgs: Any) {
        val message = string(resId, *formatArgs)
        validationMessageText.text = message
        validationMessageText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showPartyValidationMessage(@StringRes resId: Int, vararg formatArgs: Any) {
        val message = string(resId, *formatArgs)
        partyValidationMessageText.text = message
        partyValidationMessageText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showToast(@StringRes resId: Int) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show()
    }

    private fun showUnexpectedFailure(exception: Exception, contextLog: String) {
        Log.e(LOG_TAG, "$contextLog: ${exception.message}", exception)
        showValidationMessage(FarmUiError.UNEXPECTED.resourceId)
    }

    private fun showMissingFarmMessage() {
        showToast(FarmUiError.CURRENT_FARM_MISSING.resourceId)
    }

    private fun string(@StringRes resId: Int, vararg formatArgs: Any): String =
        if (formatArgs.isEmpty()) getString(resId) else getString(resId, *formatArgs)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val LOG_TAG = "FarmActivity"
        const val STATE_DESTINATION = "destination"
        const val STATE_LAST_PRIMARY_DESTINATION = "lastPrimaryDestination"
        const val STATE_EDITOR_PREFIX = "editor"
        const val STATE_EDITOR_BASELINE_PREFIX = "editorBaseline"
        const val STATE_EDITOR_OPEN = "editorOpen"
        const val STATE_EDITOR_MODE = "Mode"
        const val STATE_EDITOR_TRANSACTION_ID = "TransactionId"
        const val STATE_EDITOR_TYPE = "Type"
        const val STATE_EDITOR_CATEGORY = "Category"
        const val STATE_EDITOR_ACTIVITY = "Activity"
        const val STATE_EDITOR_AMOUNT = "Amount"
        const val STATE_EDITOR_DESCRIPTION = "Description"
        const val STATE_EDITOR_OCCURRED_AT = "OccurredAt"
        const val STATE_TOOLS_EXPANDED = "toolsExpanded"
        const val STATE_TRADE_EDITOR_OPEN = "tradeEditorOpen"
        const val STATE_TRADE_EDITOR_PREFIX = "tradeEditor"
        const val STATE_TRADE_EDITOR_BASELINE_PREFIX = "tradeEditorBaseline"
        const val STATE_TRADE_EDITOR_MODE = "Mode"
        const val STATE_TRADE_EDITOR_TRADE_ID = "TradeId"
        const val STATE_TRADE_EDITOR_TYPE = "Type"
        const val STATE_TRADE_EDITOR_PARTY_ID = "PartyId"
        const val STATE_TRADE_EDITOR_TOTAL = "Total"
        const val STATE_TRADE_EDITOR_PAID_STATUS = "PaidStatus"
        const val STATE_TRADE_EDITOR_PAID = "Paid"
        const val STATE_TRADE_EDITOR_DESCRIPTION = "Description"
        const val STATE_TRADE_EDITOR_OCCURRED_AT = "OccurredAt"
        const val STATE_TRADE_EDITOR_ACTIVITY = "Activity"
        const val STATE_SETTLEMENT_TARGET_TRADE_ID = "settlementTargetTradeId"
        const val STATE_KHATA_PARTY_ID = "khataPartyId"
        const val STATE_KHATA_FILTER = "khataFilter"
        const val STATE_OVERVIEW_PERIOD_PRESET = "overviewPeriodPreset"
        const val STATE_HISAB_PARTY_ID = "hisabPartyId"
        const val STATE_HISAB_PERIOD_PRESET = "hisabPeriodPreset"
        const val STATE_SETTLEMENT_EDITOR_OPEN = "settlementEditorOpen"
        const val STATE_SETTLEMENT_EDITOR_PREFIX = "settlementEditor"
        const val STATE_SETTLEMENT_EDITOR_BASELINE_PREFIX = "settlementEditorBaseline"
        const val STATE_SETTLEMENT_EDITOR_MODE = "Mode"
        const val STATE_SETTLEMENT_EDITOR_TRADE_ID = "TradeId"
        const val STATE_SETTLEMENT_EDITOR_SETTLEMENT_ID = "SettlementId"
        const val STATE_SETTLEMENT_EDITOR_AMOUNT = "Amount"
        const val STATE_SETTLEMENT_EDITOR_NOTE = "Note"
        const val STATE_SETTLEMENT_EDITOR_OCCURRED_AT = "OccurredAt"
        const val STATE_FARM_PLANNING_CALCULATOR = "farmPlanningCalculator"
    }
}
