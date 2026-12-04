import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

group = "dev.sideport"
version = "0.1.0"

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.resources)
    implementation(libs.kotlinx.coroutines.swing)

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.test {
    useJUnitPlatform()
}

compose.resources {
    packageOfResClass = "dev.sideport.resources"
    publicResClass = false
}

compose.desktop {
    application {
        mainClass = "dev.sideport.MainKt"
        jvmArgs += "-Dsideport.version=$version"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "Sideport"
            packageVersion = version.toString()
            description = "Manage Android devices over ADB"
            vendor = "Sideport"
            copyright = "© 2026 Sideport contributors"
            modules("java.desktop")

            macOS {
                bundleID = "dev.sideport.app"
                packageVersion = "1.0.0"
                iconFile.set(project.file("packaging/icon.icns"))
            }
            windows {
                iconFile.set(project.file("packaging/icon.ico"))
                menuGroup = "Sideport"
                shortcut = true
                perUserInstall = true
                upgradeUuid = "2d9bebc4-4a47-4122-8e0a-87cf6b6d3e9e"
            }
            linux {
                iconFile.set(project.file("packaging/icon.png"))
                packageName = "sideport"
                shortcut = true
                appCategory = "Development"
            }
        }
    }
}
