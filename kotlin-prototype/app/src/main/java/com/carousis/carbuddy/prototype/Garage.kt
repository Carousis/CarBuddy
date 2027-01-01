package com.carousis.carbuddy.prototype

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class VehicleDetails(
    val brand: String, val model: String, val year: Int,
    val nickname: String? = null, val plate: String? = null,
    val transmission: String? = null, val engineCapacity: Long? = null,
    val fuelType: String? = null, val purchaseDate: String? = null,
    val purchasePrice: Long? = null, val photoPath: String? = null, val fuelTankCapacityMl: Long? = null
) {
    val label: String get() = nickname ?: "$brand $model"

    fun validate(today: String) {
        require(brand.isNotBlank() && model.isNotBlank()) { "Brand and model are required." }
        require(year in 1886..(today.substring(0, 4).toInt() + 1)) { "Enter a valid model year." }
        require(engineCapacity == null || engineCapacity > 0) { "Engine capacity must be positive." }
        require(fuelTankCapacityMl == null || fuelTankCapacityMl in 1000..1000000) { "Enter a tank capacity between 1 and 1000 L." }
        require(purchasePrice == null || purchasePrice >= 0) { "Purchase price cannot be negative." }
        purchaseDate?.let { validateHistoryDate(it, today) }
        require(photoPath == null || validPhotoPath(photoPath)) { "Invalid photo path." }
    }
}

internal data class Reading(
    val id: String, val date: String, val km: Long, val sequence: Long,
    val source: String = "manual", val notes: String? = null
)

internal fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

internal fun validateHistoryDate(date: String, today: String) {
    require(validDate(date) && date >= "1886-01-01" && date <= today) {
        "Enter a valid date, not in the future (YYYY-MM-DD)."
    }
}

internal fun validateChronology(existing: List<Reading>, candidate: Reading, today: String) {
    require(candidate.km in 0..999999999) { "Enter a valid nonnegative odometer reading." }
    validateHistoryDate(candidate.date, today)
    val rest = existing.filter { it.id != candidate.id }
    require(rest.none { it.date == candidate.date && it.km == candidate.km }) {
        "This reading is already recorded for that date."
    }
    val sorted = (rest + candidate).sortedWith(compareBy({ it.date }, { it.sequence }, { it.id }))
    val index = sorted.indexOf(candidate)
    val lower = sorted.getOrNull(index - 1)?.km
    val upper = sorted.getOrNull(index + 1)?.km
    require((lower == null || candidate.km >= lower) && (upper == null || candidate.km <= upper)) {
        val allowed = when {
            lower != null && upper != null -> "between $lower and $upper km"
            lower != null -> "at least $lower km"
            else -> "at most $upper km"
        }
        "Reading conflicts with mileage history. For ${candidate.date}, enter $allowed."
    }
    require(sorted.zipWithNext().all { (a, b) -> a.km <= b.km }) {
        "Reading conflicts with mileage history. Correct the date or mileage."
    }
}

// New linked observations infer same-day order from mileage, while preserving the
// relative order of existing observations. Only later rows on that date need new
// sequences. The caller must apply the plan and insert in the same transaction.
internal fun planNewLinkedReading(existing: List<Reading>, candidate: Reading, today: String): List<Reading> {
    val shifted = existing.filter { it.date == candidate.date && it.km > candidate.km }
        .sortedWith(compareBy({ it.sequence }, { it.id }))
        .mapIndexed { index, reading -> reading.copy(sequence = candidate.sequence + index + 1) }
    val byId = shifted.associateBy { it.id }
    validateChronology(existing.map { byId[it.id] ?: it }, candidate, today)
    return shifted
}

internal fun validPhotoPath(path: String) = Regex("^vehicle_photos/[a-f0-9-]+\\.png$").matches(path)
