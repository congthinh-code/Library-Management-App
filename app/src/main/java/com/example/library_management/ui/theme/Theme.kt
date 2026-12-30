
package com.example.library_management.ui.theme

import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryGreen,
    onPrimary = OnDarkPrimaryGreen,
    primaryContainer = DarkPrimaryContainerGreen,
    onPrimaryContainer = PrimaryContainerGreen,
    secondary = SecondaryGreen,
    tertiary = TertiaryGreen,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryGreen,
    secondary = SecondaryGreen,
    onSecondary = OnSecondaryGreen,
    tertiary = TertiaryGreen,
    onTertiary = OnTertiaryGreen,
    background = AppBackground,
    surface = AppSurface,
    onSurface = OnAppSurface,
    surfaceVariant = AppSurfaceVariant,
    primaryContainer = PrimaryContainerGreen,
    onPrimaryContainer = OnPrimaryContainerGreen
)

val ColorScheme.isDark: Boolean
    get() = background.luminance() < 0.5f

// Màu cảnh báo: quá hạn, tiền phạt chưa thanh toán
val ColorScheme.danger: Color
    get() = if (isDark) DarkDangerRed else DangerRed

// Màu thông tin trong thống kê và thông báo
val ColorScheme.info: Color
    get() = if (isDark) DarkInfoBlue else InfoBlue

@Composable
fun LibraryManagementTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
