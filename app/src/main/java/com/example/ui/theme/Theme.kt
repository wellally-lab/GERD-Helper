package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
  lightColorScheme(
    primary = GerdPrimary,
    secondary = GerdSecondary,
    tertiary = GerdTertiary,
    background = GerdBackground,
    surface = GerdSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = GerdTextDark,
    onSurface = GerdTextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // 强制浅色主题
  dynamicColor: Boolean = false, // 禁用系统动态提取，统一医疗绿色视觉标识
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
