package com.jhautomobile.taxinvoice.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import kotlinx.serialization.json.Json
import java.io.File

/** Where all app files live on disk: <user home>/TaxInvoice/ */
object AppPaths {
    val dir: File by lazy {
        File(System.getProperty("user.home"), "TaxInvoice").apply { mkdirs() }
    }
    val dataFile: File get() = File(dir, "data.json")
    val prefsFile: File get() = File(dir, "prefs.json")
    val invoicesDir: File by lazy { File(dir, "invoices").apply { mkdirs() } }
}

private val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/**
 * In-memory, Compose-observable application state backed by a single JSON file.
 * Every mutation updates the snapshot state (so the UI recomposes) and writes to disk.
 */
class AppState private constructor(initial: AppData) {

    var profile by mutableStateOf(initial.profile)
        private set
    val invoices: SnapshotStateList<Invoice> = initial.invoices.toMutableStateList()
    val catalog: SnapshotStateList<CatalogItem> = initial.catalog.toMutableStateList()
    val billTo: SnapshotStateList<BillTo> = initial.billTo.toMutableStateList()

    // ---- Profile ----
    fun saveProfile(p: WorkshopProfile) { profile = p; persist() }

    // ---- Numbering ----
    fun nextInvoiceNo(): Int {
        val max = invoices.maxOfOrNull { it.invoiceNo }
        return if (max != null) max + 1 else (profile?.firstInvoiceNo ?: 1)
    }

    private fun nextInvoiceId(): Long = (invoices.maxOfOrNull { it.id } ?: 0L) + 1
    fun nextSerial(inv: Invoice): Int = (inv.lines.maxOfOrNull { it.serial } ?: 0) + 1
    private fun nextLineId(inv: Invoice): Long = (inv.lines.maxOfOrNull { it.id } ?: 0L) + 1

    // ---- Invoices ----
    fun createInvoice(invoice: Invoice): Long {
        val withId = invoice.copy(id = nextInvoiceId())
        invoices.add(withId)
        persist()
        return withId.id
    }

    fun invoiceById(id: Long): Invoice? = invoices.firstOrNull { it.id == id }

    fun updateInvoice(updated: Invoice) {
        val idx = invoices.indexOfFirst { it.id == updated.id }
        if (idx >= 0) { invoices[idx] = updated; persist() }
    }

    fun deleteInvoice(id: Long) {
        invoices.removeAll { it.id == id }
        persist()
    }

    fun addLine(invoiceId: Long, line: InvoiceLine) {
        val inv = invoiceById(invoiceId) ?: return
        val newLine = line.copy(id = nextLineId(inv), serial = nextSerial(inv))
        updateInvoice(inv.copy(lines = inv.lines + newLine))
    }

    fun updateLine(invoiceId: Long, line: InvoiceLine) {
        val inv = invoiceById(invoiceId) ?: return
        updateInvoice(inv.copy(lines = inv.lines.map { if (it.id == line.id) line else it }))
    }

    fun deleteLine(invoiceId: Long, lineId: Long) {
        val inv = invoiceById(invoiceId) ?: return
        updateInvoice(inv.copy(lines = inv.lines.filterNot { it.id == lineId }))
    }

    /** Re-derive each line's unit price when the invoice tax rates change. */
    fun applyTaxToLines(invoiceId: Long, cgst: Double, sgst: Double) {
        val inv = invoiceById(invoiceId) ?: return
        val newLines = inv.lines.map { l ->
            val unit = com.jhautomobile.taxinvoice.util.Money.unitPriceFromTotal(
                l.totalAmount / l.qty.coerceAtLeast(1), cgst, sgst
            )
            l.copy(cgstPercent = cgst, sgstPercent = sgst, unitPrice = unit)
        }
        updateInvoice(inv.copy(cgstPercent = cgst, sgstPercent = sgst, lines = newLines))
    }

    // ---- Catalog ----
    fun addCatalog(item: CatalogItem) {
        val id = (catalog.maxOfOrNull { it.id } ?: 0L) + 1
        catalog.add(item.copy(id = id)); persist()
    }
    fun updateCatalog(item: CatalogItem) {
        val idx = catalog.indexOfFirst { it.id == item.id }
        if (idx >= 0) { catalog[idx] = item; persist() }
    }
    fun deleteCatalog(item: CatalogItem) { catalog.removeAll { it.id == item.id }; persist() }

    // ---- Bill-To ----
    fun addBillTo(item: BillTo) {
        val id = (billTo.maxOfOrNull { it.id } ?: 0L) + 1
        billTo.add(item.copy(id = id)); persist()
    }
    fun updateBillTo(item: BillTo) {
        val idx = billTo.indexOfFirst { it.id == item.id }
        if (idx >= 0) { billTo[idx] = item; persist() }
    }
    fun deleteBillTo(item: BillTo) { billTo.removeAll { it.id == item.id }; persist() }

    private fun snapshot() = AppData(
        profile = profile,
        invoices = invoices.toList(),
        catalog = catalog.toList(),
        billTo = billTo.toList(),
    )

    private fun persist() {
        runCatching {
            AppPaths.dataFile.writeText(json.encodeToString(AppData.serializer(), snapshot()))
        }
    }

    companion object {
        fun load(): AppState {
            val data = runCatching {
                if (AppPaths.dataFile.exists())
                    json.decodeFromString(AppData.serializer(), AppPaths.dataFile.readText())
                else null
            }.getOrNull()

            // First run: seed catalog + sample bill-to.
            val seeded = data ?: AppData(
                catalog = SeedData.catalogItems,
                billTo = SeedData.billToParties,
            )
            return AppState(seeded)
        }
    }
}
