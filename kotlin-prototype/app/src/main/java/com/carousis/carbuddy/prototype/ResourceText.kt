package com.carousis.carbuddy.prototype

import android.content.Context
import java.util.Locale

// Translate presentation labels, never persisted identifiers or user-entered content.
internal class ResourceText(private val context: Context? = null) {
    fun text(id: Int, english: String, vararg args: Any): String =
        if (context != null) context.getString(id, *args)
        else if (args.isEmpty()) english else String.format(Locale.US, english, *args)

    fun label(value: DashboardStatus) = text(when (value) {
        DashboardStatus.OVERDUE -> R.string.text_overdue_07217
        DashboardStatus.DUE -> R.string.text_due_145ca
        DashboardStatus.DUE_SOON -> R.string.text_due_soon_a01f6
        DashboardStatus.UP_TO_DATE -> R.string.text_up_to_date_82fb1
        DashboardStatus.NOT_SCHEDULED -> R.string.text_not_scheduled_9c367
        DashboardStatus.DISABLED -> R.string.text_disabled_f4f44
    }, value.label)

    fun label(value: DashboardFilter) = text(when (value) {
        DashboardFilter.ALL -> R.string.text_all_6a720
        DashboardFilter.ATTENTION -> R.string.text_needs_attention_a1267
        DashboardFilter.UP_TO_DATE -> R.string.text_up_to_date_82fb1
        DashboardFilter.NOT_SCHEDULED -> R.string.text_not_scheduled_9c367
        DashboardFilter.DISABLED -> R.string.text_disabled_f4f44
    }, value.label)

    fun label(value: FuelConfidence) = text(when (value) {
        FuelConfidence.INSUFFICIENT -> R.string.text_collecting_data_e6976
        FuelConfidence.LOW -> R.string.text_low_a1249
        FuelConfidence.MEDIUM -> R.string.text_medium_d4049
        FuelConfidence.HIGH -> R.string.text_high_b1a59
    }, value.label)

    fun label(value: FuelMethod) = text(when (value) {
        FuelMethod.FULL_TO_FULL -> R.string.text_full_to_full_7c399
        FuelMethod.FUEL_BALANCE -> R.string.text_fuel_balance_673a9
        FuelMethod.REGRESSION -> R.string.text_purchase_trend_9bb40
    }, value.label)

    fun label(value: FuelPeriod) = text(when (value) {
        FuelPeriod.ALL -> R.string.text_all_time_dbad4
        FuelPeriod.MONTH -> R.string.text_this_month_1b478
        FuelPeriod.LAST_MONTH -> R.string.text_last_month_9cce4
        FuelPeriod.YEAR -> R.string.text_this_year_094c0
    }, value.label)

    fun label(value: ItemCategory) = text(when (value) {
        ItemCategory.PART -> R.string.text_part_88be9
        ItemCategory.LABOR -> R.string.text_labor_b40e1
        ItemCategory.COMBINED -> R.string.text_combined_b6c53
        ItemCategory.OTHER -> R.string.text_other_6e6a6
    }, value.label)

    fun label(value: ExpenseSource) = text(when (value) {
        ExpenseSource.FUEL -> R.string.text_fuel_0b645
        ExpenseSource.SERVICE -> R.string.text_service_329cb
        ExpenseSource.MANUAL -> R.string.text_manual_4e836
    }, value.label)

    fun scheduleName(templateId: String?, name: String): String = when (templateId to name) {
        "00000000-0000-4000-8000-000000000101" to "Engine oil" -> text(R.string.text_engine_oil_49573, name)
        "00000000-0000-4000-8000-000000000102" to "Oil filter" -> text(R.string.text_oil_filter_680d8, name)
        "00000000-0000-4000-8000-000000000103" to "Air filter" -> text(R.string.text_air_filter_88d27, name)
        "00000000-0000-4000-8000-000000000104" to "Tire pressure check" -> text(R.string.text_tire_pressure_check_ad92a, name)
        "00000000-0000-4000-8000-000000000105" to "Transmission oil" -> text(R.string.text_transmission_oil_94cfa, name)
        "00000000-0000-4000-8000-000000000106" to "Coolant" -> text(R.string.text_coolant_32bc6, name)
        "00000000-0000-4000-8000-000000000107" to "Brake fluid" -> text(R.string.text_brake_fluid_c7fae, name)
        "00000000-0000-4000-8000-000000000108" to "Belt inspection" -> text(R.string.text_belt_inspection_11326, name)
        "00000000-0000-4000-8000-000000000109" to "Battery check" -> text(R.string.text_battery_check_fa459, name)
        "00000000-0000-4000-8000-000000000110" to "Tire rotation" -> text(R.string.text_tire_rotation_65144, name)
        else -> name
    }

    fun category(name: String): String = when (name) {
        "Parking" -> text(R.string.text_parking_aef05, name)
        "Toll" -> text(R.string.text_toll_56942, name)
        "Car Wash" -> text(R.string.text_car_wash_db017, name)
        "Spare Parts" -> text(R.string.text_spare_parts_2d314, name)
        "Accessories" -> text(R.string.text_accessories_f3b50, name)
        "Insurance" -> text(R.string.text_insurance_e3149, name)
        "Other" -> text(R.string.text_other_6e6a6, name)
        else -> name
    }

    fun expenseCategory(entry: ExpenseEntry) = if (entry.source == ExpenseSource.MANUAL) category(entry.category) else label(entry.source)

    // A missing workshop is null; a user-entered name is never translated.
    fun expenseDescription(entry: ExpenseEntry) = entry.description
        ?: text(R.string.expense_service_record, "Service record")

    fun chartLabel(name: String): String = when {
        name.startsWith("Manual · ") -> label(ExpenseSource.MANUAL) + " · " + category(name.removePrefix("Manual · "))
        name == "Other categories" -> text(R.string.other_categories, name)
        name == "Fuel" -> label(ExpenseSource.FUEL)
        name == "Service" -> label(ExpenseSource.SERVICE)
        else -> name
    }

    fun timeUnit(unit: String): String = when (unit) {
        "day" -> text(R.string.text_day_a2620, unit)
        "month" -> text(R.string.text_month_02171, unit)
        "year" -> text(R.string.text_year_4ff0b, unit)
        "days" -> text(R.string.text_days_5548a, unit)
        else -> unit
    }
}

// Keep domain validation and diagnostic messages intact; translate known user-facing errors at the boundary.
internal fun Context.localizedError(error: Throwable): String? {
    val message = error.message ?: return null
    return when (message) {
        "Enter a valid number." -> getString(R.string.text_enter_a_valid_number_89c57)
        "Reading conflicts with mileage history. Correct the date or mileage." -> getString(R.string.error_354caf01)
        "Enter a valid nonnegative odometer reading." -> getString(R.string.text_enter_a_valid_nonnegative_odometer_reading_65a30)
        "Enter a valid odometer reading." -> getString(R.string.text_enter_a_valid_odometer_reading_4b314)
        "Enter the actual odometer reading." -> getString(R.string.text_enter_the_actual_odometer_reading_cf43f)
        "Enter a positive fuel volume." -> getString(R.string.error_f75c7b15)
        "Total cost cannot be negative." -> getString(R.string.error_4f3b45b8)
        "Price cannot be negative." -> getString(R.string.error_527fe801)
        "Purchase price cannot be negative." -> getString(R.string.error_fd96c25d)
        "Enter a quantity with up to 3 decimal places." -> getString(R.string.error_cc326ec1)
        "Quantity must be positive." -> getString(R.string.error_c839af83)
        "Quantity is too large." -> getString(R.string.error_52645f04)
        "Item subtotal is too large." -> getString(R.string.error_39638934)
        "Service total is too large." -> getString(R.string.error_43edbf9f)
        "Choose Part, Labor or Combined." -> getString(R.string.error_f0e442e3)
        "Enter an item description." -> getString(R.string.error_a39ebddb)
        "Enter the fuel type." -> getString(R.string.error_23ab7ff1)
        "This car is archived." -> getString(R.string.error_34c0df7b)
        "This schedule is disabled." -> getString(R.string.error_d2bef2e6)
        "This template has already been added to this car." -> getString(R.string.error_bcb10676)
        "Choose a future reminder date." -> getString(R.string.error_843f8ed8)
        "Choose a valid date." -> getString(R.string.error_82f4c8da)
        "Enter valid fuel details." -> getString(R.string.error_f38adb3a)
        else -> when {
            message.startsWith("Enter a valid date (") && message.endsWith(").") ->
                getString(R.string.error_date_pattern, message.removePrefix("Enter a valid date (").removeSuffix(")."))
            message.startsWith("Reading conflicts with mileage history. For ") && message.endsWith(" km.") ->
                message.removeSuffix(" km.") + " " + RegionalPreferences(this).units().distance.symbol + "."
            else -> message
        }
    }
}
