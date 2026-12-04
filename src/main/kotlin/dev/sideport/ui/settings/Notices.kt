package dev.sideport.ui.settings

private const val APACHE = "Apache License 2.0"
private const val APACHE_FILE = "files/licenses/apache_2_0.txt"

class Notice(
    val name: String,
    val owner: String,
    val license: String,
    val url: String,
    val file: String?,
)

val notices = listOf(
    Notice(
        name = "Google Sans Flex",
        owner = "The Google Sans Flex Authors",
        license = "SIL Open Font License 1.1",
        url = "https://github.com/googlefonts/googlesans-flex",
        file = "files/licenses/ofl_google_sans_flex.txt",
    ),
    Notice(
        name = "Google Sans Code",
        owner = "The Google Sans Code Project Authors",
        license = "SIL Open Font License 1.1",
        url = "https://github.com/googlefonts/googlesans-code",
        file = "files/licenses/ofl_google_sans_code.txt",
    ),
    Notice("Material Symbols", "Google LLC", APACHE, "https://github.com/google/material-design-icons", APACHE_FILE),
    Notice("Compose Multiplatform", "JetBrains s.r.o.", APACHE, "https://github.com/JetBrains/compose-multiplatform", APACHE_FILE),
    Notice(
        name = "Jetpack Compose and AndroidX",
        owner = "The Android Open Source Project",
        license = APACHE,
        url = "https://developer.android.com/jetpack/androidx",
        file = APACHE_FILE,
    ),
    Notice("Kotlin", "JetBrains s.r.o. and Kotlin contributors", APACHE, "https://github.com/JetBrains/kotlin", APACHE_FILE),
    Notice(
        name = "kotlinx.coroutines, kotlinx.datetime, kotlinx.serialization, atomicfu",
        owner = "JetBrains s.r.o. and Kotlin contributors",
        license = APACHE,
        url = "https://github.com/Kotlin",
        file = APACHE_FILE,
    ),
    Notice("Skiko", "JetBrains s.r.o.", APACHE, "https://github.com/JetBrains/skiko", APACHE_FILE),
    Notice("Skia", "Google Inc.", "BSD 3-Clause License", "https://skia.org", "files/licenses/bsd_3_clause_skia.txt"),
    Notice("JetBrains Runtime API", "JetBrains s.r.o.", APACHE, "https://github.com/JetBrains/JetBrainsRuntimeApi", APACHE_FILE),
    Notice("JetBrains Java Annotations", "JetBrains s.r.o.", APACHE, "https://github.com/JetBrains/java-annotations", APACHE_FILE),
    Notice("JSpecify", "The JSpecify Authors", APACHE, "https://jspecify.dev", APACHE_FILE),
    Notice(
        name = "OpenJDK",
        owner = "Oracle and/or its affiliates, and the Eclipse Temurin project",
        license = "GPL 2.0 with the Classpath Exception",
        url = "https://adoptium.net",
        file = null,
    ),
)
