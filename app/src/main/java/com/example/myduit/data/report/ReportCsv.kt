package com.example.myduit.data.report

import com.example.myduit.data.model.Transaction

/**
 * CSV builder untuk layar Ekspor.
 *
 * Cell di-quote sesuai RFC 4180, dan cell yang akan diperlakukan spreadsheet
 * sebagai formula (diawali = + - @ TAB CR) diberi prefix `'`. Tanpa ini,
 * judul transaksi seperti `=HYPERLINK(...)` ikut tereksekusi saat file dibuka
 * di Excel/Google Sheets (CSV formula injection).
 */
object ReportCsv {

    fun build(txList: List<Transaction>): String = buildString {
        val income = txList.filter { it.isIncome }.sumOf { it.amount }
        val expense = txList.filter { !it.isIncome }.sumOf { it.amount }
        val balance = income - expense

        append("Laporan Keuangan MyDuit\n")
        append("Total Pemasukan,Total Pengeluaran,Saldo Bersih\n")
        append("$income,$expense,$balance\n\n")
        append("Rincian Transaksi:\n")
        append("Tanggal,Jenis,Kategori,Keterangan,Nominal\n")
        txList.forEach { tx ->
            val jenis = if (tx.isIncome) "Pemasukan" else "Pengeluaran"
            append(cell(tx.date))
            append(',')
            append(cell(jenis))
            append(',')
            append(cell(tx.category))
            append(',')
            append(cell(tx.title))
            append(',')
            append(cell(tx.amount.toString()))
            append('\n')
        }
    }

    private fun cell(value: String): String {
        val safe = if (value.isNotEmpty() && value[0] in "=+-@\t\r") "'$value" else value
        val needsQuotes = safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"${safe.replace("\"", "\"\"")}\"" else safe
    }
}
