package com.internetdevstation.composedemo

/**
 * 全部路由（第 16 篇：Navigation）。
 * 这里用经典字符串路由，直观且稳定；类型安全路由（@Serializable）的写法
 * 见第 31 篇文章，两者可以混用。
 */
// object = 单例：路由常量集中管理，避免各页面硬编码字符串
object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"

    const val COUNTER = "counter"            // 第 3、7 篇
    const val HOISTING = "hoisting"          // 第 8 篇
    const val RECOMPOSE = "recompose"        // 第 4 篇
    const val SAVED_STATE = "saved_state"    // 第 14 篇
    const val FORM = "form"                  // 第 9、36 篇

    const val LIST = "list"                  // 第 11、35 篇
    const val GRID = "grid"                  // 第 12 篇
    // {id} 是占位符，匹配任意片段；跳转时用 detail(id) 拼出真实路径
    const val DETAIL = "detail/{id}"         // 第 16 篇：带参数路由
    fun detail(id: String) = "detail/$id"

    const val EFFECTS = "effects"            // 第 13、29 篇
    const val VIEWMODEL = "viewmodel"        // 第 15、30 篇
    const val MVI = "mvi"                    // 第 32 篇
    const val MODIFIER = "modifier"          // 第 5、19 篇
    const val GESTURE = "gesture"            // 第 25、26 篇
    const val CUSTOM_LAYOUT = "custom_layout" // 第 27、28 篇

    const val ANIMATION = "animation"        // 第 21、22 篇
    const val CANVAS = "canvas"              // 第 23、24 篇
    const val PERFORMANCE = "performance"    // 第 33 篇
    const val DATASTORE = "datastore"        // 第 39 篇
    const val PERMISSION = "permission"      // 第 37 篇
}

/** 一个示例 = 系列里的一篇（或几篇）文章 */
// data class 自动生成构造/equals/copy 等；这里只作为目录项的数据载体
data class ChapterDemo(
    val route: String,
    val chapters: String,
    val title: String,
    val desc: String,
)

data class ChapterGroup(val name: String, val demos: List<ChapterDemo>)

/** 首页目录的数据源，分组与系列文章的章节结构一致 */
val ChapterGroups = listOf(
    ChapterGroup(
        "基础与状态",
        listOf(
            ChapterDemo(Routes.COUNTER, "第3、7篇", "计数器与状态", "remember / mutableStateOf / derivedStateOf"),
            ChapterDemo(Routes.HOISTING, "第8篇", "状态提升", "无状态组件 + 状态上提，同一个状态驱动多个视图"),
            ChapterDemo(Routes.RECOMPOSE, "第4篇", "重组观察", "给每个组件装上重组计数器，看谁在重组"),
            ChapterDemo(Routes.SAVED_STATE, "第14篇", "remember vs rememberSaveable", "旋转屏幕对比两者的差异"),
            ChapterDemo(Routes.FORM, "第9、36篇", "表单与校验", "输入框、错误提示、密码可见性切换"),
        ),
    ),
    ChapterGroup(
        "列表与数据",
        listOf(
            ChapterDemo(Routes.LIST, "第11、35篇", "懒加载列表", "LazyColumn + key + 跳转详情"),
            ChapterDemo(Routes.GRID, "第12篇", "网格", "LazyVerticalGrid 多列布局"),
            ChapterDemo(Routes.DATASTORE, "第39篇", "数据持久化", "DataStore 读写偏好设置"),
            ChapterDemo(Routes.PERMISSION, "第37篇", "运行时权限", "rememberLauncherForActivityResult 申请相机权限"),
        ),
    ),
    ChapterGroup(
        "副作用与架构",
        listOf(
            ChapterDemo(Routes.EFFECTS, "第13、29篇", "副作用", "LaunchedEffect / DisposableEffect / rememberCoroutineScope"),
            ChapterDemo(Routes.VIEWMODEL, "第15、30篇", "ViewModel", "StateFlow + collectAsStateWithLifecycle"),
            ChapterDemo(Routes.MVI, "第32篇", "MVI 架构", "事件进、状态出的单向数据流"),
        ),
    ),
    ChapterGroup(
        "UI 与交互",
        listOf(
            ChapterDemo(Routes.MODIFIER, "第5、19篇", "Modifier", "修饰符顺序为什么重要"),
            ChapterDemo(Routes.GESTURE, "第25、26篇", "手势", "拖拽跟手 / 双击点赞"),
            ChapterDemo(Routes.CUSTOM_LAYOUT, "第27、28篇", "自定义布局", "手写一个流式布局"),
        ),
    ),
    ChapterGroup(
        "动画与绘制",
        listOf(
            ChapterDemo(Routes.ANIMATION, "第21、22篇", "动画", "AnimatedVisibility / animate*AsState / Animatable"),
            ChapterDemo(Routes.CANVAS, "第23、24篇", "Canvas 绘制", "进度环与波形曲线"),
        ),
    ),
    ChapterGroup(
        "性能",
        listOf(
            ChapterDemo(Routes.PERFORMANCE, "第33篇", "稳定性与跳过", "unstable 参数为什么导致全量重组"),
        ),
    ),
)
