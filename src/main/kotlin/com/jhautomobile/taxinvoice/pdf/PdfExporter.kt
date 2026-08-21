package com.jhautomobile.taxinvoice.pdf

import com.jhautomobile.taxinvoice.data.AppPaths
import com.jhautomobile.taxinvoice.data.Invoice
import com.jhautomobile.taxinvoice.data.WorkshopProfile
import com.jhautomobile.taxinvoice.util.Dates
import com.jhautomobile.taxinvoice.util.Money
import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.FontFactory
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import java.awt.Color
import java.io.File
import java.io.FileOutputStream

/** Renders an [Invoice] to a PDF laid out like the sample TAX INVOICE. */
object PdfExporter {

    private val NORMAL: Font = FontFactory.getFont(FontFactory.HELVETICA, 8f, Font.NORMAL, Color.BLACK)
    private val BOLD: Font = FontFactory.getFont(FontFactory.HELVETICA, 8f, Font.BOLD, Color.BLACK)
    private val TITLE: Font = FontFactory.getFont(FontFactory.HELVETICA, 15f, Font.BOLD, Color.BLACK)
    private val HEADER_BG = Color(0xDD, 0xE6, 0xF2)

    fun generate(profile: WorkshopProfile, inv: Invoice): File {
        val file = File(AppPaths.invoicesDir, "Invoice-${inv.invoiceNo}.pdf")
        val doc = Document(PageSize.A4, 36f, 36f, 28f, 28f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        // Title
        doc.add(Paragraph("TAX INVOICE", TITLE).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 8f
        })

        // Header: workshop | customer | inv no & date
        doc.add(headerTable(profile, inv))

        // Bill To
        billToTable(inv)?.let { doc.add(it) }

        // Items
        doc.add(Paragraph(" ", NORMAL).apply { spacingAfter = 2f })
        doc.add(itemsTable(inv))

        // Terms
        doc.add(termsParagraph())

        // Signature
        doc.add(Paragraph("AUTHORIZED SIGNATURE", BOLD).apply {
            alignment = Element.ALIGN_RIGHT
            spacingBefore = 36f
        })

        doc.close()
        return file
    }

    private fun cell(lines: List<Pair<String, Font>>, align: Int = Element.ALIGN_LEFT): PdfPCell {
        val c = PdfPCell()
        c.setPadding(4f)
        c.verticalAlignment = Element.ALIGN_TOP
        lines.forEach { (text, font) ->
            c.addElement(Paragraph(text, font).apply { alignment = align })
        }
        return c
    }

    private fun headerTable(profile: WorkshopProfile, inv: Invoice): PdfPTable {
        val t = PdfPTable(3)
        t.widthPercentage = 100f
        t.setWidths(floatArrayOf(40f, 38f, 22f))

        val left = buildList {
            add("GSTIN NO: ${profile.gstin}" to BOLD)
            add(profile.name to BOLD)
            if (profile.mobile.isNotBlank()) add("M: ${profile.mobile}" to NORMAL)
            profile.address.split("\n").forEach { if (it.isNotBlank()) add(it to NORMAL) }
        }
        val cust = buildList {
            add("CUSTOMER: ${inv.customerName}" to NORMAL)
            if (inv.customerAddress.isNotBlank()) add("ADDRESS: ${inv.customerAddress}" to NORMAL)
            if (inv.regNo.isNotBlank()) add("REG NO: ${inv.regNo}" to NORMAL)
            if (inv.vehicleModel.isNotBlank()) add("VEHICLE MODEL: ${inv.vehicleModel}" to NORMAL)
            if (inv.chassisNo.isNotBlank()) add("CHASSIS NO: ${inv.chassisNo}" to NORMAL)
            if (inv.engineNo.isNotBlank()) add("ENGINE NO: ${inv.engineNo}" to NORMAL)
        }
        val invCol = listOf(
            "INV NO: ${inv.invoiceNo}" to BOLD,
            "INV DATE: ${Dates.format(inv.dateMillis)}" to BOLD,
        )

        t.addCell(cell(left))
        t.addCell(cell(cust))
        t.addCell(cell(invCol))
        return t
    }

    private fun billToTable(inv: Invoice): PdfPTable? {
        if (inv.billToName.isBlank() && inv.billToGstin.isBlank()) return null
        val lines = buildList {
            add("BILL TO: ${inv.billToName}" to NORMAL)
            if (inv.billToAddress.isNotBlank()) add("ADDRESS: ${inv.billToAddress}" to NORMAL)
            if (inv.billToGstin.isNotBlank()) add("GSTIN NO: ${inv.billToGstin}" to NORMAL)
        }
        val t = PdfPTable(1)
        t.widthPercentage = 100f
        t.addCell(cell(lines))
        return t
    }

    private fun itemsTable(inv: Invoice): PdfPTable {
        val t = PdfPTable(8)
        t.widthPercentage = 100f
        t.setWidths(floatArrayOf(6f, 30f, 12f, 7f, 14f, 10f, 10f, 16f))

        val headers = listOf("S.NO", "DESCRIPTION", "HSN", "QTY", "UNIT PRICE", "CGST%", "SGST%", "TOTAL")
        val aligns = listOf(
            Element.ALIGN_CENTER, Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_CENTER,
            Element.ALIGN_RIGHT, Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_RIGHT
        )
        headers.forEachIndexed { i, h ->
            t.addCell(PdfPCell(Phrase(h, BOLD)).apply {
                horizontalAlignment = aligns[i]
                backgroundColor = HEADER_BG
                setPadding(4f)
            })
        }

        inv.lines.sortedBy { it.serial }.forEachIndexed { idx, l ->
            val cells = listOf(
                (idx + 1).toString(),
                l.description,
                l.hsnCode,
                l.qty.toString(),
                Money.format(l.unitPrice),
                Money.formatTrim(l.cgstPercent),
                Money.formatTrim(l.sgstPercent),
                Money.format(l.totalAmount),
            )
            cells.forEachIndexed { i, value ->
                t.addCell(PdfPCell(Phrase(value, NORMAL)).apply {
                    horizontalAlignment = aligns[i]
                    setPadding(4f)
                })
            }
        }

        // TOTAL row (taxable value under the UNIT PRICE column)
        t.addCell(PdfPCell(Phrase("TOTAL", BOLD)).apply {
            colspan = 4; horizontalAlignment = Element.ALIGN_RIGHT; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase(Money.format(inv.taxableTotal), BOLD)).apply {
            horizontalAlignment = Element.ALIGN_RIGHT; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase("", NORMAL)).apply { colspan = 3 })

        // Sub-heading over the two tax amounts, matching the workshop's existing
        // hand-made invoice: the amounts sit under their own CGST/SGST columns.
        t.addCell(PdfPCell(Phrase("", NORMAL)).apply { colspan = 5 })
        t.addCell(PdfPCell(Phrase("CGST(%)", BOLD)).apply {
            horizontalAlignment = Element.ALIGN_CENTER; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase("SGST(%)", BOLD)).apply {
            horizontalAlignment = Element.ALIGN_CENTER; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase("", NORMAL)))

        t.addCell(PdfPCell(Phrase("", NORMAL)).apply { colspan = 5 })
        t.addCell(PdfPCell(Phrase(Money.format(inv.cgstTotal), BOLD)).apply {
            horizontalAlignment = Element.ALIGN_CENTER; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase(Money.format(inv.sgstTotal), BOLD)).apply {
            horizontalAlignment = Element.ALIGN_CENTER; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase("", NORMAL)))

        // TOTAL GST row
        t.addCell(PdfPCell(Phrase("TOTAL GST:-  ${Money.format(inv.totalGst)}", BOLD)).apply {
            colspan = 7; horizontalAlignment = Element.ALIGN_RIGHT; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase("", NORMAL)))

        // GRAND TOTAL row
        t.addCell(PdfPCell(Phrase("GRAND TOTAL", BOLD)).apply {
            colspan = 7; horizontalAlignment = Element.ALIGN_RIGHT; setPadding(4f)
        })
        t.addCell(PdfPCell(Phrase(Money.format(inv.grandTotal), BOLD)).apply {
            horizontalAlignment = Element.ALIGN_RIGHT; setPadding(4f)
        })
        return t
    }

    private fun termsParagraph(): Paragraph {
        val p = Paragraph()
        p.spacingBefore = 10f
        p.add(Phrase("Terms & Conditions:-\n", BOLD))
        val terms = listOf(
            "Our responsibility ceases after materials are delivered & we are not responsible for any loss or damage.",
            "Goods once sold will not be taken back.",
            "Interest @18% will be charged on amount remaining unpaid after 45 days of invoice date.",
            "All replacement will be subject to our inspection & approval. E.& O.E.",
        )
        terms.forEach { p.add(Phrase("$it\n", NORMAL)) }
        return p
    }
}
