package com.jhautomobile.taxinvoice.data

/** Default catalog + sample Bill-To, loaded on first run. Editable later. */
object SeedData {

    val catalogItems: List<CatalogItem> = listOf(
        "FR BUMPER" to "8708",
        "RADIATOR GRILL" to "8708",
        "RH MIRROR" to "7007",
        "HOOD" to "8708",
        "RH HEAD LIGHT" to "8512",
        "LH HEAD LIGHT" to "8512",
        "RH HOOD HINGE" to "8708",
        "LH HOOD HINGE" to "8708",
        "UPPER MEMBER" to "8512",
        "WASHER TANK" to "8512",
        "CONDENSOR" to "4545",
        "RADIATOR" to "8708",
        "COWL TOP" to "777",
        "COVER FR END UPPER" to "8512",
        "COVER FR END LOWER" to "8512",
        "HOOD LATCH" to "3434",
        "FR BUMPER PAINT" to "8512",
        "RH FENDER PAINT" to "8512",
        "LH FENDER PAINT" to "8512",
        "HOOD PAINT" to "8512",
        "RH FR DOOR PAINT" to "8512",
        "RH MIRROR COVER PAINT" to "8512",
        "LAMP SUPPORT PAINTING" to "8512",
        "MEMBER PAINTING" to "8512",
        "DENTING" to "8512",
        "REMOVING & FITTING" to "8512",
    ).mapIndexed { i, (desc, hsn) -> CatalogItem(id = (i + 1).toLong(), description = desc, hsnCode = hsn) }

    val billToParties: List<BillTo> = listOf(
        BillTo(
            id = 1,
            name = "Go Digit General Insurance Limited",
            address = "2nd Floor, MR Tower, Line Tank Road",
            gstin = "20AACCO4128Q1ZE"
        ),
    )
}
