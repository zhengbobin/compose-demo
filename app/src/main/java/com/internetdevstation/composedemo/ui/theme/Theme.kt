package com.internetdevstation.composedemo.ui.theme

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

// 品牌主色，深浅两套角色（第 20 篇：主题）
private val LightColors = lightColorScheme(primary = Color(0xFF2563EB))
private val DarkColors = darkColorScheme(primary = Color(0xFF93C5FD))

@Composable
fun ComposeDemoTheme(
    // 默认跟随系统深色模式；isSystemInDarkTheme() 读取系统当前配置
    darkTheme: Boolean = isSystemInDarkTheme(),
    // 是否启用 Android 12+ 的 Material You 动态取色（从壁纸提取配色）
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        // Android 12+ 动态取色（Material You），对应第 20、34 篇
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // LocalContext 是 Compose 提供的环境值，不用层层传 Context 参数
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    // MaterialTheme 把配色/字体/形状向下传给整棵组件树，子节点用 MaterialTheme.colorScheme.xxx 读取
    MaterialTheme(colorScheme = colorScheme, content = content)
}
