# Tax Invoice — Windows desktop app

A Compose for Desktop (Kotlin/JVM) version of the Tax Invoice app. Same features as
the Android app **except** the RC camera-scan (not available on desktop). Data is
stored locally and independently from the phone.

## What it does
- First-launch **activation** (code `3005SH2026`, 5-minute lockout after 5 wrong tries)
- First-run **workshop setup** (name, GSTIN, mobile, address, default CGST/SGST, starting invoice no.)
- **New invoice** → customer details → opens an editable invoice
- **Add items** with live **search** of the catalog (fills HSN), enter Total Amount → unit price auto-calculated
- Edit/remove items and customer details anytime
- **Export / Open PDF** in the sample TAX INVOICE format
- Manage **Items** and **Bill-To** lists

## Where your data lives
Everything is saved under your user folder:

```
C:\Users\<you>\TaxInvoice\
   ├── data.json        ← all invoices, items, bill-to, profile
   ├── prefs.json       ← activation state
   └── invoices\        ← generated PDFs
```

**To back up:** copy the `TaxInvoice` folder (especially `data.json`) to a USB drive or Google Drive.
**To restore on a new PC:** copy that folder back to `C:\Users\<you>\TaxInvoice\`.

## How to run (development)
1. Install **JDK 17** and **IntelliJ IDEA** (Community edition is free).
2. Open this folder (`TaxInvoiceDesktop`) in IntelliJ — let it sync Gradle.
3. Run:
   ```
   ./gradlew run        (macOS/Linux)
   gradlew.bat run      (Windows)
   ```

## How to build a Windows installer (.msi)
Run **on a Windows machine** (jpackage needs the target OS; WiX Toolset 3.x must be installed and on PATH):
```
gradlew.bat packageMsi
```
The installer appears in `build/compose/binaries/main/msi/`.
You can also use `packageExe`, or `packageDistributionForCurrentOS` for a runnable folder.

## Changing the activation code
Compute the SHA-256 of your new code and replace `VALID_CODE_SHA256` in
`src/main/kotlin/com/jhautomobile/taxinvoice/core/Activation.kt`:
```
echo -n "NEW_CODE" | shasum -a 256      # macOS/Linux
```
# taxinvoice-desktop
