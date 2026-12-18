# 《Jetpack Compose 从零到精通》配套示例 Demo

与公众号「互联网开发站」《Jetpack Compose 从零到精通》系列（40 篇）配套的可运行 Android 工程。每个示例对应文章里的知识点：能跑、能改、能打断点，配合文章食用效果最佳。

## 运行方式

1. 用 Android Studio（Ladybug 或更新）打开 `compose-demo/` 目录
2. 等待 Gradle Sync 完成（首次会下载依赖）
3. 连接设备或启动模拟器，点 Run

要求：JDK 17，compileSdk 35，minSdk 24。

> 工程未带 Gradle Wrapper，首次打开时 Android Studio 会提示使用其内置 Gradle，确认即可；也可以在目录里执行 `gradle wrapper` 自行生成。

## 章节与示例对照

| 系列章节 | 示例 | 看什么 |
|---|---|---|
| 第1、2篇 环境搭建 / 声明式 UI | 本工程本身 | 目录结构、`setContent` 入口 |
| 第3、7篇 组合函数 / 状态基础 | 计数器与状态 | `remember` / `mutableStateOf` / `derivedStateOf` |
| 第4篇 重组 | 重组观察 | 静态子组件 vs 读取状态的子组件，重组计数器 |
| 第5、19篇 Modifier | Modifier | 顺序敏感性：`background` 与 `padding` 互换的效果 |
| 第8篇 状态提升 | 状态提升 | 无状态组件 + 同一状态驱动多个视图 |
| 第9、36篇 TextField / 表单 | 表单与校验 | 状态驱动输入框、源头拦截、错误提示 |
| 第11、35篇 懒加载列表 / 列表进阶 | 懒加载列表 | `LazyColumn` + `key` + 跳转详情 |
| 第12篇 网格与下拉刷新 | 网格 | `LazyVerticalGrid` 两列布局 |
| 第13、29篇 副作用 | 副作用 | `LaunchedEffect` / `DisposableEffect` / `rememberCoroutineScope` |
| 第14篇 rememberSaveable | remember vs rememberSaveable | 旋转屏幕对比 |
| 第15、30篇 ViewModel / 状态管理进阶 | ViewModel | `StateFlow` + `collectAsStateWithLifecycle` |
| 第16篇 Navigation | 懒加载列表 -> 详情 | 带参数路由（AppRoot.kt） |
| 第17篇 底部导航 | App 底部栏 | `NavigationBar` + 状态保存 |
| 第18篇 Scaffold | 所有示例页 | `DemoScaffold.kt` 公共外壳 |
| 第20、34篇 主题 / 多主题 | 设置页 + Theme.kt | 深色模式、动态取色开关 |
| 第21、22篇 动画 | 动画 | `AnimatedVisibility` / `animate*AsState` / `Animatable` |
| 第23、24篇 Canvas | Canvas 绘制 | 进度环 `drawArc`、波形 `Path` |
| 第25、26篇 手势 | 手势 | 拖拽跟手、双击点赞回弹 |
| 第27、28篇 自定义布局 | 自定义布局 | 手写流式布局 `SimpleFlowRow` |
| 第32篇 架构实战 | MVI 架构 | 最小 MVI：事件进、状态出 |
| 第33篇 性能优化 | 重组观察 / 稳定性与跳过 | unstable 参数为什么导致全量重组 |
| 第37篇 权限 | 运行时权限 | `rememberLauncherForActivityResult` |
| 第39篇 数据持久化 | DataStore | 偏好读写、Flow 驱动 UI |
| 第6、10篇 基础布局 / 基础组件 | 融入所有示例 | Column/Row/Button/Card 随处可见 |
| 第31篇 导航进阶 | 见文章 | 示例用经典字符串路由，类型安全路由写法见文章 |
| 第38篇 通知 | 见文章 | 涉及 NotificationChannel 等平台 API，文章里有完整代码 |
| 第40篇 排查与最佳实践 | 全工程 | 结合文章逐条对照工程里的写法 |

## 工程结构

```
app/src/main/java/com/internetdevstation/composedemo/
├── MainActivity.kt          # 入口 setContent
├── AppRoot.kt               # NavHost + 底部导航 + 首页目录 + 设置页
├── Routes.kt                # 路由表 + 章节数据
├── ui/theme/Theme.kt        # Material 3 主题、动态取色（第20、34篇）
├── ui/common/DemoScaffold.kt# 公共示例外壳（第18篇）
└── chapters/                # 每个文件对应一组章节的示例
    ├── BasicsScreens.kt     # 计数器 / 状态提升 / rememberSaveable
    ├── FormScreen.kt        # 表单校验
    ├── ListScreens.kt       # 列表 / 网格 / 详情
    ├── EffectScreens.kt     # 副作用三件套
    ├── StateScreens.kt      # ViewModel / MVI
    ├── UiScreens.kt         # Modifier
    ├── GestureScreens.kt    # 手势
    ├── AnimationScreens.kt  # 动画
    ├── DrawScreens.kt       # Canvas
    ├── CustomLayoutScreens.kt # 自定义布局
    ├── OptimizeScreens.kt   # 重组观察 / 稳定性
    └── DataScreens.kt       # DataStore / 权限
```

## 版本说明

依赖版本取稳定组合：Kotlin 2.1 / Compose BOM 2024.12 / AGP 8.7 / compileSdk 35。
文章里提到的更新版本（如更高的 BOM）需要升级时，只改 `gradle/libs.versions.toml` 对应的版本号即可；Kotlin 与 Compose 编译器插件版本保持一致是硬要求（第 1 篇）。
