package com.financetracker.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DueDatesTest {
    private val monthly = Subscription(
        id = "s",
        name = "Internet",
        amountMinor = 500_000,
        currency = Currency.ARS,
        frequency = Frequency.MENSUAL,
        dueDay = 10,
        categoryId = SystemCategories.EXPENSE_OTHERS,
        place = Place.EFECTIVO,
        method = Method.EFECTIVO,
        startDate = date("2026-01-01"),
    )
    private val annual = monthly.copy(frequency = Frequency.ANUAL, dueDay = 5, dueMonth = 3)

    private fun date(text: String) = LocalDate.parse(text)

    private fun pending(subscription: Subscription, today: String, vararg resolutions: DueResolution) =
        DueDates.pending(listOf(subscription), resolutions.toList(), date(today)).map { it.date.toString() }

    private fun resolution(period: String, status: Resolution = Resolution.CONFIRMADO) =
        DueResolution("s", period, status)

    @Test
    fun `una mensual esta pendiente desde su dia de cobro`() {
        val subscription = monthly.copy(startDate = date("2026-12-01"))

        assertEquals(emptyList<String>(), pending(subscription, "2026-12-09"))
        assertEquals(listOf("2026-12-10"), pending(subscription, "2026-12-10"))
    }

    @Test
    fun `no hay vencimientos anteriores al alta`() {
        val subscription = monthly.copy(startDate = date("2026-12-11"))

        assertEquals(emptyList<String>(), pending(subscription, "2026-12-31"))
        assertEquals(listOf("2027-01-10"), pending(subscription, "2027-01-10"))
    }

    @Test
    fun `queda un pendiente por cada periodo sin resolver`() {
        assertEquals(
            listOf("2026-01-10", "2026-03-10"),
            pending(monthly, "2026-04-09", resolution("2026-02", Resolution.OMITIDO)),
        )
    }

    @Test
    fun `el dia 31 vence el ultimo dia de los meses mas cortos`() {
        val subscription = monthly.copy(dueDay = 31)

        assertEquals(
            listOf("2026-01-31", "2026-02-28", "2026-03-31", "2026-04-30"),
            pending(subscription, "2026-04-30"),
        )
    }

    @Test
    fun `una anual vence una vez por año en su mes`() {
        assertEquals(listOf("2026-03-05", "2027-03-05"), pending(annual, "2027-12-31"))
        assertEquals(listOf("2027-03-05"), pending(annual, "2027-12-31", resolution("2026")))
    }

    @Test
    fun `el 29 de febrero vence el 28 en los años no bisiestos`() {
        val subscription = annual.copy(dueDay = 29, dueMonth = 2)

        assertEquals(listOf("2026-02-28", "2027-02-28", "2028-02-29"), pending(subscription, "2028-03-01"))
    }

    @Test
    fun `al cambiar la frecuencia se descartan los atrasados y no valen las resoluciones anteriores`() {
        val changed = annual.copy(dueMonth = 12, dueDay = 20, startDate = date("2026-12-15"))
        val old = resolution("2026-11", Resolution.OMITIDO)

        assertEquals(listOf("2026-12-20"), pending(changed, "2026-12-31", old))
        assertEquals(emptyList<Due>(), DueDates.omitted(listOf(changed), listOf(old)))
    }

    @Test
    fun `los totales reparten las anuales en doce meses y separan las monedas`() {
        val subscriptions = listOf(
            monthly.copy(amountMinor = 1_000),
            annual.copy(amountMinor = 2_400),
            monthly.copy(amountMinor = 500, currency = Currency.USD),
        )

        assertEquals(SubscriptionTotals(1_200, 14_400), SubscriptionTotals.of(subscriptions, Currency.ARS))
        assertEquals(SubscriptionTotals(500, 6_000), SubscriptionTotals.of(subscriptions, Currency.USD))
    }

    @Test
    fun `solo los omitidos desde startDate pueden volver a pendiente`() {
        val subscription = monthly.copy(startDate = date("2026-03-01"))
        val resolutions = listOf(
            resolution("2026-02", Resolution.OMITIDO),
            resolution("2026-03", Resolution.OMITIDO),
            resolution("2026-04"),
        )

        assertEquals(listOf("2026-03"), DueDates.omitted(listOf(subscription), resolutions).map { it.period })
        // Sin la resolución, vuelve a estar pendiente.
        assertEquals(listOf("2026-03-10"), pending(subscription, "2026-03-31"))
    }
}
