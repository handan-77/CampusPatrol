# 校园设备巡检 App · 答辩演示 DESIGN

## 全局视觉约定

### ① 画布与安全区
- 画布 1280×720；左右 padding 48，上下 padding 56；内容区 1184×608（y 88–664）
- 顶条 absolute 出血：y 0–88，主色实底（A1 严肃答辩）
- 页脚：y 670，左单位署名，右页码，14px

### ② 配色（师大红，取自湖南师范大学校徽；与 App 主题一致）
| 槽位 | 色值 |
|---|---|
| 主色 | #C8181C |
| 主色深 | #7A1B16 / #8A221B |
| 中色 | #9E2C25 |
| 浅色 | #FBECE9 / #FCF7F5 |
| 强调/警示 | #D9534F（单页≤3%） |
| 数据黄 | #FFC107（单页≤3%） |
| 文本 | #2B1D1B / #5A4A47 / #9A8C88 |
| 线框 | #E3D3CE |
| 背景 | #FFFFFF / #FDF6F4 |

### ③ 字体
- 中文：Microsoft YaHei；西文：Arial
- 封面主标 60px / 页面主标 34px / 卡内标题 25px / 正文 23px / 注释 15px

### ④ 视觉母题
- 顶条左侧一枚 6×44 主色深竖条 + 白色主标题；内容区卡片统一淡描边圆角 12

### ⑤ 配图清单（全部为真实 App 截屏，material，已核对）
| 文件 | 用途 | 使用页 |
|---|---|---|
| assets/home.png | 首页校徽欢迎卡 + 功能宫格 | P4 |
| assets/query_result.png | 设备查询结果四态 | P5 |
| assets/form.png | 巡检表单联动 | P6 |
| assets/history.png | 历史列表 | P7 |
| assets/detail.png | 记录详情 | P7 |
| assets/stats.png | 筛选统计 | P8 |
| assets/theme_dark.png | 深色主题 | P8 |
| assets/track_line.png | 轨迹绘制 | P9 |
| assets/replay.png | 轨迹回看 | P9 |

配图规则：全篇 L1 统一为真实 App 截屏（evidence），竖屏截图按 1:2.22 比例展示，置于一侧，配文字说明。

---

## 逐页设计（13 页）

### P1 封面
- type cover / role hero / layout 中央论文式标题
- description：项目名、英文副标、刘名利/申倩、一句话定位、2026.12

### P2 背景与目标
- layout 双栏对照（痛点→目标）
- description：三个痛点对应三个目标

### P3 技术架构
- layout 四层堆叠 + 右侧两个外部服务
- description：UI(Compose)→ViewModel(StateFlow)→仓库→数据层(Room/Retrofit/DataStore)；右侧高德定位 SDK、Ktor 后端；底部说明调用方向与 Flow 回流

### P4 技术选型一览（新增）
- layout 四列表格（类别 / 技术 / 职责 / 通俗理解）
- description：Kotlin、Compose、ViewModel+StateFlow、Hilt、Room+DataStore、Retrofit+OkHttp、Ktor、高德 SDK

### P5 核心机制一 · 状态驱动界面（新增）
- layout 上方五步流程图 + 下方两卡（UiState 代码 / 界面订阅方式与好处）
- description：用户操作→ViewModel→仓库→状态更新→界面刷新；UiState 四态；collectAsStateWithLifecycle

### P6 核心机制二 · 数据存取与自动刷新（新增）
- layout 左右双栏
- description：左：两类数据两条通道（后端实时查询 / 本机离线存储）；右：Room→DAO Flow→Repository→ViewModel→界面 的自动刷新链路

### P7 功能总览
- layout 右图左文，L1 home.png
- description：七个入口 + 引导卡；实现说明 LazyVerticalGrid

### P8 流程一 设备查询四态
- layout 左侧 2×2 四态实机截图（query_loading / query_result / query_empty / query_error），右侧四态说明
- description：四态均有运行证据；实现说明 Retrofit → GET /devices → UiState，失败态映射中文提示并保留重试

### P9 流程二 巡检表单与拍照
- layout 左图右文，L1 form.png
- description：设备带入、姓名联动、备注、拍照；实现说明导航参数、Room、ActivityResultContracts

### P10 流程三 历史列表与详情
- layout 双图 + 闭环 + 实现说明，L1 history.png + detail.png
- description：倒序列表、详情、删除；实现说明 DAO 返回 Flow 自动刷新

### P11 流程四 筛选统计与设置
- layout 双图对照，L1 stats.png + theme_dark.png
- description：四项实时统计、姓名与主题；实现说明 combine 与 DataStore

### P12 流程五 轨迹记录与回看（重点）
- layout 大图 + 数据，L1 track_line.png + replay.png
- description：实时绘制、点数/距离/时长、保存导出、回看删除；实现说明定位回调存点、球面距离累加、GCJ-02

### P13 分工总结
- layout 左右两栏 + 答疑分工
- description：申倩（界面/演示/参与答疑）与刘名利（数据/后端/测试）；答疑两人共同负责并写明分工
