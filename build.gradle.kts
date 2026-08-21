import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
}

group = "com.jhautomobile.taxinvoice"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    // Pure-Java PDF generation (iText fork) — no native deps
    implementation("com.github.librepdf:openpdf:1.3.30")
}

kotlin {
    jvmToolchain(17)
}

compose.desktop {
    application {
        mainClass = "com.jhautomobile.taxinvoice.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Dmg)
            packageName = "TaxInvoice"
            packageVersion = "1.0.0"
            vendor = "JH Automobile"
            description = "Tax Invoice generator"
            windows {
                menuGroup = "Tax Invoice"
                // Stable UUID so upgrades replace the previous install (generate your own once).
                upgradeUuid = "8E9C1A2B-4D5E-4F60-9A12-7C3D5E6F8A90"
                shortcut = true
            }
        }
    }
}
