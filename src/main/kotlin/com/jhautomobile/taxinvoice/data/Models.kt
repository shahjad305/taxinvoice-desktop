package com.jhautomobile.taxinvoice.data

import com.jhautomobile.taxinvoice.util.Money
import kotlinx.serialization.Serializable

@Serializable
data class WorkshopProfile(
    val name: String = "",
    val gstin: String = "",
    val mobile: String = "",
    val address: String = "",
    val defaultCgstPercent: Double = 9.0,
    val defaultSgstPercent: Double = 9.0,
    val firstInvoiceNo: Int = 1,
) {
    val isComplete: Boolean get() = name.isNotBlank() && gstin.isNotBlank()
}

@Serializable
data class BillTo(
    val id: Long = 0,
    val name: String,
    val address: String = "",
    val gstin: String = "",
)

@Serializable
data class CatalogItem(
    val id: Long = 0,
    val description: String,
    val hsnCode: String = "",
)

@Serializable
data class InvoiceLine(
    val id: Long = 0,
    val serial: Int = 0,
    val description: String,
    val hsnCode: String = "",
    val qty: Int = 1,
    val unitPrice: Double,
    val cgstPercent: Double,
    val sgstPercent: Double,
    val totalAmount: Double,
)

@Serializable
data class Invoice(
    val id: Long = 0,
    val invoiceNo: Int,
    val dateMillis: Long,
    val customerName: String,
    val customerAddress: String = "",
    val regNo: String = "",
    val vehicleModel: String = "",
    val chassisNo: String = "",
    val engineNo: String = "",
    val billToName: String = "",
    val billToAddress: String = "",
    val billToGstin: String = "",
    val cgstPercent: Double = 9.0,
    val sgstPercent: Double = 9.0,
    val lines: List<InvoiceLine> = emptyList(),
) {
    val taxableTotal: Double get() = Money.round2(lines.sumOf { it.unitPrice * it.qty })

    /** Sum of line totals incl. tax — what the customer actually pays. */
    val grandTotal: Double get() = Money.round2(lines.sumOf { it.totalAmount })

    /**
     * CGST = rate applied to the taxable value, rounded to paise.
     *
     * This has to be the rate x taxable value and nothing else — it is the figure
     * reported in GSTR-1, so it cannot be nudged to make the invoice column add
     * up. Any resulting difference is carried by [roundOff] instead.
     */
    val cgstTotal: Double get() = Money.round2(taxableTotal * cgstPercent / 100.0)

    /** SGST, computed the same way — equal to CGST for intra-state supply. */
    val sgstTotal: Double get() = Money.round2(taxableTotal * sgstPercent / 100.0)

    /** CGST + SGST, i.e. the total tax charged on this invoice. */
    val totalGst: Double get() = Money.round2(cgstTotal + sgstTotal)

    /**
     * The paise left over between taxable + tax and the tax-inclusive line totals
     * the owner typed. Usually 0.00, and at most a paisa or two either way.
     *
     * Exists because unit prices are back-calculated from tax-inclusive totals and
     * rounded, so rate x taxable cannot always reproduce the original total
     * exactly. Shown as its own row, the way standard GST invoices do it, so every
     * printed figure is independently correct and the column still ties.
     */
    val roundOff: Double get() = Money.round2(grandTotal - taxableTotal - totalGst)
}

/** Everything persisted to disk in one JSON file. */
@Serializable
data class AppData(
    val profile: WorkshopProfile? = null,
    val invoices: List<Invoice> = emptyList(),
    val catalog: List<CatalogItem> = emptyList(),
    val billTo: List<BillTo> = emptyList(),
)
