package dev.sideport.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.sideport.resources.Res
import dev.sideport.resources.google_sans_code
import dev.sideport.resources.google_sans_flex
import org.jetbrains.compose.resources.Font

@Composable
fun sansFamily() = FontFamily(
    Font(Res.font.google_sans_flex, FontWeight.Normal),
    Font(Res.font.google_sans_flex, FontWeight.Medium),
    Font(Res.font.google_sans_flex, FontWeight.SemiBold),
    Font(Res.font.google_sans_flex, FontWeight.Bold),
)

@Composable
fun codeFamily() = FontFamily(
    Font(Res.font.google_sans_code, FontWeight.Normal),
    Font(Res.font.google_sans_code, FontWeight.Medium),
)

@Composable
fun appTypography(): Typography {
    val sans = sansFamily()
    fun TextStyle.withSans() = copy(fontFamily = sans)

    return with(Typography()) {
        copy(
            displayLarge = displayLarge.withSans(),
            displayMedium = displayMedium.withSans(),
            displaySmall = displaySmall.withSans(),
            headlineLarge = headlineLarge.withSans(),
            headlineMedium = headlineMedium.withSans(),
            headlineSmall = headlineSmall.withSans(),
            titleLarge = titleLarge.withSans(),
            titleMedium = titleMedium.withSans().copy(fontWeight = FontWeight.SemiBold),
            titleSmall = titleSmall.withSans().copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = bodyLarge.withSans(),
            bodyMedium = bodyMedium.withSans(),
            bodySmall = bodySmall.withSans(),
            labelLarge = labelLarge.withSans().copy(fontWeight = FontWeight.SemiBold),
            labelMedium = labelMedium.withSans().copy(fontWeight = FontWeight.SemiBold),
            labelSmall = labelSmall.withSans(),
        )
    }
}
