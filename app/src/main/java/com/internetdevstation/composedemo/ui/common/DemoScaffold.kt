package com.internetdevstation.composedemo.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 所有示例页的公共外壳：顶部栏 + 返回键（第 18 篇：Scaffold）。
 * 外壳统一消费 Scaffold 的内边距（padding），内容区不会再被顶部栏遮挡——
 * 长标题换成两行时尤其重要，否则按钮/标签会被压在标题栏下方。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScaffold(
    title: String,
    onBack: () -> Unit,
    // 内容不再接收 padding：避让顶部栏由外壳统一处理，页面只管自己的布局
    content: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        // 关键：把顶部栏高度写进内容区的 padding，内容从标题栏下方开始绘制
        Box(Modifier.padding(padding).fillMaxSize()) {
            content()
        }
    }
}

/** 常规示例内容：整页可滚动 + 统一间距 */
@Composable
fun DemoColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            // rememberScrollState 记住滚动位置；verticalScroll 让整列可上下滚动
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        // 子项之间统一留 12dp，不必给每个子元素单独写 padding
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** 章节号标签 */
@Composable
fun ChapterTag(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        maxLines = 3,
    )
}

