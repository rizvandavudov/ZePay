// utils/StringManager.kt
package com.example.zepay.utils

import android.content.Context
import com.example.zepay.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StringManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Navigation / Screens
    fun getMainScreen() = context.getString(R.string.main_screen)
    fun getIncomingGoods() = context.getString(R.string.incoming_goods)
    fun getDailyTaken() = context.getString(R.string.daily_taken)
    fun getDailySent() = context.getString(R.string.daily_sent)
    fun getDailyExpense() = context.getString(R.string.daily_expense)
    fun getInitialBalance() = context.getString(R.string.initial_balance)
    fun getAboutScreen() = context.getString(R.string.about_screen)
    fun getSupportScreen() = context.getString(R.string.support_screen)
    fun getBackupScreen() = context.getString(R.string.backup_screen)
    fun getReportScreen() = context.getString(R.string.report_screen)

    // Common Actions
    fun getAdd() = context.getString(R.string.add)
    fun getDelete() = context.getString(R.string.delete)
    fun getSave() = context.getString(R.string.save)
    fun getCancel() = context.getString(R.string.cancel)
    fun getBack() = context.getString(R.string.back)
    fun getSearch() = context.getString(R.string.search)
    fun getSearchPlaceholder() = context.getString(R.string.search_placeholder)
    fun getContinue() = context.getString(R.string.continue_btn)
    fun getYes() = context.getString(R.string.yes)
    fun getNo() = context.getString(R.string.no)

    // Form Labels
    fun getAmount() = context.getString(R.string.amount)
    fun getTotalAmount() = context.getString(R.string.total_amount)
    fun getDate() = context.getString(R.string.date)
    fun getDescription() = context.getString(R.string.description)
    fun getResult() = context.getString(R.string.result)

    // Validation Messages
    fun getAmountRequired() = context.getString(R.string.amount_required)
    fun getAmountInvalid() = context.getString(R.string.amount_invalid)
    fun getAmountNegative() = context.getString(R.string.amount_negative)
    fun getAmountZero() = context.getString(R.string.amount_zero)
    fun getAmountTooLarge() = context.getString(R.string.amount_too_large)
    fun getDateRequired() = context.getString(R.string.date_required)
    fun getDateInvalid() = context.getString(R.string.date_invalid)
    fun getDateFuture() = context.getString(R.string.date_future)
    fun getDateTooOld() = context.getString(R.string.date_too_old)
    fun getDescriptionTooLong() = context.getString(R.string.description_too_long)
    fun getDescriptionInvalid() = context.getString(R.string.description_invalid)

    // Dialog Titles
    fun getAddIncomingGood() = context.getString(R.string.add_incoming_good)
    fun getAddDailyTaken() = context.getString(R.string.add_daily_taken)
    fun getAddDailySent() = context.getString(R.string.add_daily_sent)
    fun getAddDailyExpense() = context.getString(R.string.add_daily_expense)
    fun getAddInitialBalance() = context.getString(R.string.add_initial_balance)
    fun getConfirmDelete() = context.getString(R.string.confirm_delete)

    // Dialog Content
    fun getConfirmDeleteMessage() = context.getString(R.string.confirm_delete_message)
    fun getTodayInitialDeleteConfirm() = context.getString(R.string.today_initial_delete_confirm)
    fun getDeleteConfirmYes() = context.getString(R.string.delete_confirm_yes)
    fun getDeleteConfirmNo() = context.getString(R.string.delete_confirm_no)

    // Description Placeholders
    fun getDescriptionIncomingGood() = context.getString(R.string.description_incoming_good)
    fun getDescriptionDailyTaken() = context.getString(R.string.description_daily_taken)
    fun getDescriptionDailySent() = context.getString(R.string.description_daily_sent)
    fun getDescriptionDailyExpense() = context.getString(R.string.description_daily_expense)

    // Error Messages
    fun getErrorGeneral() = context.getString(R.string.error_general)
    fun getErrorDatabase() = context.getString(R.string.error_database)
    fun getErrorNetwork() = context.getString(R.string.error_network)
    fun getErrorFile() = context.getString(R.string.error_file)
    fun getErrorLoadingData() = context.getString(R.string.error_loading_data)
    fun getErrorSavingData() = context.getString(R.string.error_saving_data)
    fun getErrorDeletingData() = context.getString(R.string.error_deleting_data)

    // Loading Messages
    fun getLoading() = context.getString(R.string.loading)
    fun getLoadingData() = context.getString(R.string.loading_data)
    fun getSavingData() = context.getString(R.string.saving_data)
    fun getDeletingData() = context.getString(R.string.deleting_data)

    // Currency Formatting
    fun formatCurrency(amount: Double): String {
        return context.getString(R.string.amount_format, FormatUtils.formatNumber(amount))
    }

    fun getCurrencySymbol() = context.getString(R.string.currency_symbol)


    // Empty States
    fun getEmptyList() = context.getString(R.string.empty_list)
    fun getEmptySearch() = context.getString(R.string.empty_search)

    // Support Screen
    fun getConfirm() = context.getString(R.string.confirm)

    fun getSupportTitle() = context.getString(R.string.support_title)
    fun getSupportQuestion() = context.getString(R.string.support_question)
    fun getSupportDescription() = context.getString(R.string.support_description)
    fun getEmailSupport() = context.getString(R.string.email_support)
    fun getWhatsappSupport() = context.getString(R.string.whatsapp_support)
    fun getPhoneSupport() = context.getString(R.string.phone_support)
    fun getSupportEmail() = context.getString(R.string.support_email)
    fun getSupportPhone() = context.getString(R.string.support_phone)
    fun getSupportNote() = context.getString(R.string.support_note)

    // Backup Screen
    fun getBackupTitle() = context.getString(R.string.backup_title)
    fun getBackupDescription() = context.getString(R.string.backup_description)
    fun getBackupSubtitle() = context.getString(R.string.backup_subtitle)
    fun getBackupStart() = context.getString(R.string.backup_start)
    fun getBackupCreate() = context.getString(R.string.backup_create)
    fun getBackupRestore() = context.getString(R.string.backup_restore)
    fun getBackupSuccess() = context.getString(R.string.backup_success)
    fun getBackupError() = context.getString(R.string.backup_error)
    fun getBackupLoading() = context.getString(R.string.backup_loading)

    // Report Screen
    fun getReportTitle() = context.getString(R.string.report_title)
    fun getReportStartDate(date: String) = context.getString(R.string.report_start_date, date)
    fun getReportEndDate(date: String) = context.getString(R.string.report_end_date, date)
    fun getReportSelect() = context.getString(R.string.report_select)
    fun getReportCancel() = context.getString(R.string.report_cancel)
    fun getReportIncomingAmount() = context.getString(R.string.report_incoming_amount)
    fun getReportTakenAmount() = context.getString(R.string.report_taken_amount)
    fun getReportExpenseAmount() = context.getString(R.string.report_expense_amount)
    fun getReportSentAmount() = context.getString(R.string.report_sent_amount)
    fun getReportFinancialDistribution() = context.getString(R.string.report_financial_distribution)
    fun getReportTotalBalance() = context.getString(R.string.report_total_balance)
    fun getReportLegendIncoming() = context.getString(R.string.report_legend_incoming)
    fun getReportLegendTaken() = context.getString(R.string.report_legend_taken)
    fun getReportLegendExpense() = context.getString(R.string.report_legend_expense)
    fun getReportLegendSent() = context.getString(R.string.report_legend_sent)

    // About Screen
    fun getAboutTitle() = context.getString(R.string.about_title)
    fun getAboutDescription() = context.getString(R.string.about_description)
    fun getAppSlogan() = context.getString(R.string.app_slogan)
    fun getAppDescription() = context.getString(R.string.app_description)
    fun getAppVersion() = context.getString(R.string.app_version)
}

// Helper methods for StringManager
private fun formatNumber(amount: Double): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).format(amount)
}
