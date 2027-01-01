package com.carousis.carbuddy.prototype

// Standalone JVM probe: compiles the production pure Kotlin files unchanged.
// It tests validator/estimator/due calculation, not Android repositories or UI.
fun main() {
    val today = "2024-12-31"
    val initial = listOf(
        Reading("initial", "2024-11-25", 179000, 1),
        Reading("service", "2024-12-01", 180000, 2),
        Reading("a", "2024-12-10", 184000, 3, "fuel"),
        Reading("b", "2024-12-15", 184150, 4, "fuel"),
        Reading("c", "2024-12-25", 185200, 5, "fuel"),
        Reading("manual", today, 185500, 6)
    )
    val samples = listOf(
        FuelSample(184000, 20000, 200000, filledFull = true),
        FuelSample(184150, 10000, 100000),
        FuelSample(185200, 35000, 350000, filledFull = true)
    )
    val plan = MaintenancePlan("Oil", 5000, 6, "month")
    var passed = 0
    var failed = 0
    fun test(id: String, action: () -> Unit) {
        try {
            action(); println("PASS | $id"); passed++
        } catch (e: Throwable) {
            println("FAIL | $id | ${e.message}"); failed++
        }
    }
    fun validate(date: String, km: Long, source: String = "service") {
        val candidate = Reading("new", date, km, initial.maxOf { it.sequence } + 1, source)
        planNewLinkedReading(initial, candidate, today)
    }
    fun reject(action: () -> Unit) {
        check(runCatching(action).exceptionOrNull() is IllegalArgumentException) { "Expected IllegalArgumentException" }
    }
    test("RS-02/RF-02/MC-02 validator: new higher mileage") { validate(today, 185600) }
    test("RS-03 validator: earlier date") { validate("2024-12-20", 185000) }
    test("RS-04 validator: older date") { validate("2024-12-05", 182000) }
    test("RS-06/RF-10 validator: conflict rejected") { reject { validate("2024-12-18", 185400) } }
    test("RS-07 validator: negative rejected") { reject { validate("2024-12-20", -1) } }
    test("RS-08/RF-12/MC-10 validator: future rejected") { reject { validate("2025-01-01", 185600) } }
    test("RS-03b linked insertion plan: earlier same-day service") { validate(today, 185400) }
    test("RF-13b linked insertion plan: earlier same-day fuel") { validate(today, 185400, "fuel") }
    test("MC-03b linked insertion plan: earlier same-day completion") { validate(today, 185400) }
    test("RS-03b control: same-day candidate placed BEFORE manual (hypothetical)") {
        val candidate = Reading("new", today, 185400, 6)
        val renumbered = initial.map { if (it.id == "manual") it.copy(sequence = 7) else it }
        validateChronology(renumbered, candidate, today)
    }
    test("MC-06 due: historical maintenance still overdue") {
        val due = calculateMaintenanceDue(plan, today, 185500, "2024-12-01", 180000)
        check(due.dueKm == 185000L && due.status == MaintenanceStatus.OVERDUE)
    }
    test("MC-12 due: both intervals") {
        val due = calculateMaintenanceDue(plan, today, 185500, "2024-12-20", 185000)
        check(due.dueKm == 190000L && due.dueDate == "2025-06-20")
    }
    test("RF-03 estimates: missing partial refill") {
        val missing = fuelEstimates(samples, 45000)
        val restored = fuelEstimates(samples.take(2) + FuelSample(184700, 15000, 150000) + samples.last(), 45000)
        check(missing.longTerm.kmPerLiter.toString() == "26.67")
        check(missing.recent.kmPerLiter.toString() == "26.67")
        check(restored.longTerm.kmPerLiter.toString() == "20.00")
        check(restored.recent.kmPerLiter.toString() == "20.00")
    }
    test("RF-10 estimator: reject nonmonotonic samples") {
        val corrupt = samples.take(2) + FuelSample(185400, 15000, 150000) + samples.last()
        val result = fuelEstimates(corrupt, 45000)
        check(result.longTerm.kmPerLiter == null && result.recent.kmPerLiter == null)
    }
    test("RF-11 volume: zero and negative") {
        reject { fuelPricePerLiter(0, 10000) }; reject { fuelPricePerLiter(-1000, 10000) }
    }
    println("JVM COMPONENT CHECKS: $passed PASS, $failed FAIL")
    if (failed > 0) kotlin.system.exitProcess(1)
}
