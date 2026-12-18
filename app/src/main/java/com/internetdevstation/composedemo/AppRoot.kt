package com.internetdevstation.composedemo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.internetdevstation.composedemo.chapters.AnimationDemo
import com.internetdevstation.composedemo.chapters.CanvasDemo
import com.internetdevstation.composedemo.chapters.CounterDemo
import com.internetdevstation.composedemo.chapters.CustomLayoutDemo
import com.internetdevstation.composedemo.chapters.DataStoreDemo
import com.internetdevstation.composedemo.chapters.DetailDemo
import com.internetdevstation.composedemo.chapters.EffectsDemo
import com.internetdevstation.composedemo.chapters.FormDemo
import com.internetdevstation.composedemo.chapters.GestureDemo
import com.internetdevstation.composedemo.chapters.GridDemo
import com.internetdevstation.composedemo.chapters.HoistingDemo
import com.internetdevstation.composedemo.chapters.ListDemo
import com.internetdevstation.composedemo.chapters.ModifierDemo
import com.internetdevstation.composedemo.chapters.MviDemo
import com.internetdevstation.composedemo.chapters.PermissionDemo
import com.internetdevstation.composedemo.chapters.PerformanceDemo
import com.internetdevstation.composedemo.chapters.RecomposeDemo
import com.internetdevstation.composedemo.chapters.SavedStateDemo
import com.internetdevstation.composedemo.chapters.ViewModelDemo
import com.internetdevstation.composedemo.ui.theme.ComposeDemoTheme

@Composable
fun AppRoot() {
    // 深色开关放在 AppRoot（第 20 篇：主题状态属于"共享状态"）
    // 深色开关放顶层，整棵树都能拿到；rememberSaveable 旋转屏幕也不丢
    // by 是属性委托：读写 darkMode 自动转成 state.value
    var darkMode by rememberSaveable { mutableStateOf(false) }
    // NavController 是导航的方向盘：navigate 跳转、popBackStack 返回
    val navController = rememberNavController()
    // 把导航栈状态转成 Compose 状态，当前路由变化时能触发重组（底部栏高亮靠它）
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    ComposeDemoTheme(darkTheme = darkMode) {
        Scaffold(
            bottomBar = {
                // 底部导航只在一级页面显示（第 17 篇）
                if (currentRoute == Routes.HOME || currentRoute == Routes.SETTINGS) {
                    CompactBottomBar(
                        selectedRoute = currentRoute,
                        onHomeClick = {
                            navController.navigate(Routes.HOME) {
                                // 导航三件套：回退到 HOME 并保存状态、不重复入栈、恢复上次状态
                                // 不加这三句，反复点同一个 Tab 会不断叠加页面
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onSettingsClick = {
                            navController.navigate(Routes.SETTINGS) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            },
        ) { padding ->
            // NavHost = 导航的舞台：根据当前路由显示对应的 composable 页面
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.HOME) { HomeScreen(navController) }
                composable(Routes.SETTINGS) {
                    SettingsScreen(darkMode = darkMode, onDarkModeChange = { darkMode = it })
                }

                // 基础与状态
                // navController::popBackStack 是函数引用，等价于 { navController.popBackStack() }
                composable(Routes.COUNTER) { CounterDemo(onBack = navController::popBackStack) }
                composable(Routes.HOISTING) { HoistingDemo(onBack = navController::popBackStack) }
                composable(Routes.RECOMPOSE) { RecomposeDemo(onBack = navController::popBackStack) }
                composable(Routes.SAVED_STATE) { SavedStateDemo(onBack = navController::popBackStack) }
                composable(Routes.FORM) { FormDemo(onBack = navController::popBackStack) }

                // 列表与数据
                composable(Routes.LIST) {
                    ListDemo(
                        onBack = navController::popBackStack,
                        onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                    )
                }
                composable(Routes.GRID) { GridDemo(onBack = navController::popBackStack) }
                composable(Routes.DETAIL) { entry ->
                    // 从路由参数里取 id：对应 "detail/{id}" 里的占位符
                    val id = entry.arguments?.getString("id").orEmpty()
                    DetailDemo(id = id, onBack = navController::popBackStack)
                }
                composable(Routes.DATASTORE) { DataStoreDemo(onBack = navController::popBackStack) }
                composable(Routes.PERMISSION) { PermissionDemo(onBack = navController::popBackStack) }

                // 副作用与架构
                composable(Routes.EFFECTS) { EffectsDemo(onBack = navController::popBackStack) }
                composable(Routes.VIEWMODEL) { ViewModelDemo(onBack = navController::popBackStack) }
                composable(Routes.MVI) { MviDemo(onBack = navController::popBackStack) }

                // UI 与交互
                composable(Routes.MODIFIER) { ModifierDemo(onBack = navController::popBackStack) }
                composable(Routes.GESTURE) { GestureDemo(onBack = navController::popBackStack) }
                composable(Routes.CUSTOM_LAYOUT) { CustomLayoutDemo(onBack = navController::popBackStack) }

                // 动画与绘制
                composable(Routes.ANIMATION) { AnimationDemo(onBack = navController::popBackStack) }
                composable(Routes.CANVAS) { CanvasDemo(onBack = navController::popBackStack) }

                // 性能
                composable(Routes.PERFORMANCE) { PerformanceDemo(onBack = navController::popBackStack) }
            }
        }
    }
}

//@OptIn(ExperimentalMaterial3Api::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("《Jetpack Compose 从零到精通》配套示例") })
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            ChapterGroups.forEach { group ->
                // key 让列表复用时能识别这是同一行，滚动性能更好、状态不串位
                item(key = "header_${group.name}") {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(group.demos, key = { it.route }) { demo ->
                    DemoCard(demo) { navController.navigate(demo.route) }
                }
            }
        }
    }
}

@Composable
private fun DemoCard(demo: ChapterDemo, onClick: () -> Unit) {
    Card(onClick = onClick) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
        ) {
            Text(demo.title, style = MaterialTheme.typography.titleMedium)
            Text(
                demo.chapters,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                demo.desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 紧凑版底部导航（第 17 篇：NavigationBar）。
 * - Material3 自带的 NavigationBar 固定 80.dp，视觉上偏高；这里自己用 Row 搭一个更矮的底栏。
 * - 图标和文字共用同一个 tint：选中=primary（高亮），未选中=onSurfaceVariant（灰），
 *   所以选中时文字会跟着图标一起变色，不会再出现"图标亮、文字没跟上"。
 */
@Composable
private fun CompactBottomBar(
    selectedRoute: String?,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // navigationBarsPadding 顶开系统手势条，避免底栏内容被系统 UI 遮挡
            .navigationBarsPadding()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomTab(
            icon = Icons.Filled.Home,
            label = "目录",
            selected = selectedRoute == Routes.HOME,
            onClick = onHomeClick,
            modifier = Modifier.weight(1f),
        )
        BottomTab(
            icon = Icons.Filled.Settings,
            label = "设置",
            selected = selectedRoute == Routes.SETTINGS,
            onClick = onSettingsClick,
            modifier = Modifier.weight(1f),
        )
    }
}

/** 单个底栏 Tab：图标 + 文字，选中时一起高亮 */
@Composable
private fun RowScope.BottomTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 图标和文字用同一个 tint：选中跟随主题色，未选中用灰色
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Text(
            text = label,
            color = tint,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun SettingsScreen(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
    ) {
        Text("设置", style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // weight(1f) 让文字占满剩余宽度，把 Switch 挤到最右
            Text("深色模式", modifier = Modifier.weight(1f))
            Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
        }
        Text(
            "对应第 20、34 篇：主题与多主题。Android 12+ 上默认启用动态取色（Material You），" +
                "关闭后使用固定的品牌配色。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
