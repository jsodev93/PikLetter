import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutinesSwing)
}

compose.desktop {
    application {
        mainClass = "pe.codelab.pikletter.MainKt"

        nativeDistributions {
            targetFormats(
                TargetFormat.Exe,
                TargetFormat.Msi,
                TargetFormat.Dmg,
                TargetFormat.Deb
            )

            packageName = "PikLetter"
            packageVersion = "1.0.0"
            description = "PIK LETTER - Multiplayer Word Challenge"
            copyright = "© 2026 Codelab Tech E.I.R.L."
            vendor = "Codelab Tech E.I.R.L."

            windows {
                packageVersion = "1.0.0"
                msiPackageVersion = "1.0.0"
                exePackageVersion = "1.0.0"
                menuGroup = "PIK LETTER"
                upgradeUuid = "123e4567-e89b-12d3-a456-426614174000"
                shortcut = true
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
        }
    }
}
