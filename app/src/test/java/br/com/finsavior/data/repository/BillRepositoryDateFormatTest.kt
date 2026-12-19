package br.com.finsavior.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class BillRepositoryDateFormatTest {

    @Test
    fun formatMonthForApi_convertsYearMonthToBackendFormat() {
        val repo = BillRepository(api = FakeFinSaviorApi)
        assertEquals("Jan 2026", repo.formatMonthForApi("2026-01"))
        assertEquals("Dec 2026", repo.formatMonthForApi("2026-12"))
        assertEquals("May 2025", repo.formatMonthForApi("2025-05"))
    }
}
