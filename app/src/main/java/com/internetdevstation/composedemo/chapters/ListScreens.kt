package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold

private data class Article(val id: Int, val title: String)

/**
 * 第 11、35 篇：懒加载列表。
 * LazyColumn + key：只构建屏幕内的条目；点击跳详情演示带参路由（第 16 篇）。
 */
@Composable
fun ListDemo(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    // 造 100 条假数据；remember 包一层，避免每次重组都重新构造列表
    val items = remember { (1..100).map { Article(it, "示例文章 $it") } }

    DemoScaffold(title = "第11、35篇：懒加载列表", onBack = onBack) {
        // LazyColumn 只构建屏幕可见的条目，10000 条也不卡；Column 会一次性全建
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
        ) {
            item { ChapterTag("第11、35篇") }
            // key 用稳定唯一的 id：滚动复用时能正确对应数据，插入/删除时状态不串位
            items(items, key = { it.id }) { article ->
                Card(onClick = { onOpenDetail(article.id.toString()) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(article.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "id=${article.id} - 点击跳详情（key 保证滚动复用正确）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 第 12 篇：网格。LazyVerticalGrid 固定列数，条目懒加载。
 */
@Composable
fun GridDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第12篇：网格", onBack = onBack) {
        LazyVerticalGrid(
            // 固定 2 列；GridCells.Adaptive(100.dp) 则按宽度自动算列数
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
        ) {
            // span(2) 让这一项横跨两列，用作整行标题
            item(span = { GridItemSpan(2) }) {
                ChapterTag("第12篇")
            }
            items(20) { index ->
                Card(modifier = Modifier.padding(4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("卡片 ${index + 1}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "GridCells.Fixed(2) 两列布局",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 第 16 篇：带参数路由。从列表跳转过来，arguments 里取参数。
 */
@Composable
// id 由 AppRoot 从路由参数解析后传进来，这里只负责显示
fun DetailDemo(id: String, onBack: () -> Unit) {
    DemoScaffold(title = "详情页（第16篇）", onBack = onBack) {
        DemoColumn {
            ChapterTag("第16篇")
            Text("收到的参数：id = $id", style = MaterialTheme.typography.headlineSmall)
            Text(
                "路由定义：detail/{id}，跳转：Routes.detail(\"$id\")。\n" +
                    "参数解析在 composable 的 backStackEntry.arguments 里完成。" +
                    "类型安全路由（@Serializable）的写法见第 31 篇。",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
