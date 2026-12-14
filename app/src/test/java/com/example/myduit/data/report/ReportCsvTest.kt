package com.example.myduit.data.report

import com.example.myduit.data.model.Transaction
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportCsvTest {

    private fun tx(title: String, category: String = "Makan") = Transaction(
        id = "1",
        title = title,
        amount = 1000.0,
        isIncome = false,
        date = "01 Jan 2026",
        category = category
    )

    @Test
    fun `formula title tidak tereksekusi`() {
        val csv = ReportCsv.build(listOf(tx("=HYPERLINK(\"http://evil\",\"x\")")))
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"http://evil\"\",\"\"x\"\")\""))
    }

    @Test
    fun `koma dan kutip tetap di dalam satu cell`() {
        val csv = ReportCsv.build(listOf(tx("kopi, \"enak\"")))
        assertTrue(csv.contains("\"kopi, \"\"enak\"\"\""))
    }

    @Test
    fun `judul biasa tidak diubah`() {
        val csv = ReportCsv.build(listOf(tx("kopi")))
        assertTrue(csv.contains(",kopi,"))
    }
}
