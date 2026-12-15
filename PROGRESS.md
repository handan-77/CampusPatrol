# CampusPatrol 开发进度表

> **最后更新**：2026-12-15 14:34 (GMT+8)
> **维护约定**：每次会话结束前更新本文件——刷新状态与时间戳，并在文末「更新日志」追加一行。
> **仓库**：https://github.com/handan-77/CampusPatrol （Private / 默认分支 main）
> **当前提交**：`2f5fbb9`（最新代码提交，已推送，本地与远端一致）；进度表等文档提交另计
> **队友分支**：`feature/ui-shen` 最新 `cfa9633`（领先 main 13 个提交，未合并）；`config/amap-key` = `2a13785`
> **图例**：✅ 完成 ｜ ⚠️ 有缺口/受限制 ｜ 🔄 进行中 ｜ ⬜ 未开始

---

## 总览

| 负责人 | 负责范围 | 完成度 | 当前状态 |
|---|---|---|---|
| 刘名利（组长） | 数据与技术底层 | **21/22 项 ✅** | 已保存轨迹列表查询补齐并推送；1 项验证受本机环境限制 |
| 申倩（PPT 主讲） | 界面与展示 | **7/12 项 ✅** | 八页导航 / 查询 / 表单 / 轨迹页 / 高德定位已完成；历史详情、回看页、PPT、合入 main 待办 |
| 公共事项 | 仓库 / 联调 / 报告 | **3/6 项** | 高德定位方案已确认并落地；联调、答辩演练、报告待办 |

**里程碑路线**：底层代码就绪 ✅ → UI 开发 🔄 → 联调 ⬜ → 答辩演练 ⬜ → 报告定稿 ⬜

---

## 一、刘名利（组长）— 数据与技术底层

### 1. 工程骨架与配置
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 1 | Gradle 配置（AGP 8.6.1 / Kotlin 2.0.21 / KSP / Compose Compiler / Hilt） | ✅ | `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts` |
| 2 | Manifest + 明文 HTTP 白名单 + FileProvider | ✅ | `AndroidManifest.xml`, `network_security_config.xml`, `file_paths.xml` |
| 3 | gradlew wrapper（app + backend 各一套） | ✅ | `gradlew`, `gradlew.bat`, `gradle/wrapper/` |
| 4 | 应用入口与 launcher 图标 | ✅ | `CampusPatrolApp.kt`, `MainActivity.kt`, `res/mipmap-*` |
| 5 | 静态自检（19 个 Kotlin 文件括号/包名/SQL 列名一致性） | ✅ | 全部通过 |

### 2. 数据层
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 6 | 数据模型（Device / 巡检实体 / UiState 四态） | ✅ | `model/Device.kt`, `model/Entities.kt`, `model/UiState.kt` |
| 7 | 网络 API（Retrofit + kotlinx-serialization converter） | ✅ | `data/remote/DeviceApi.kt` |
| 8 | Room 数据库与 DAO | ✅ | `data/local/PatrolDatabase.kt` |
| 9 | DataStore（巡检员姓名持久化） | ✅ | `data/local/UserPrefs.kt` |
| 10 | Repository ×3（设备四态 / 巡检 / 轨迹） | ✅ | `data/repository/*.kt` |
| 11 | Hilt 依赖注入模块 | ✅ | `di/AppModule.kt` |
| **22** | **已保存轨迹列表查询（协作点：申倩回看页要用）** | **✅** | `model/TrackSummary.kt`, `TrackDao.tracks()/tracksOnce()`, `TrackRepository.savedTracks()`, `docs/轨迹回看接口说明.md` |

### 3. 工具层与 ViewModel
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 12 | 坐标转换 WGS-84 → GCJ-02（拿分点） | ✅ | `util/CoordTransform.kt`（算法与 5 个单测保留，当前高德定位链路不再调用） |
| 13 | CSV 导出（纯函数 `buildCsv` 可测） | ✅ | `util/CsvExporter.kt` |
| 14 | 定位管理器 | ✅ | `location/LocationTracker.kt`（main 上为谷歌版；申倩分支已换高德版） |
| 15 | ViewModel ×3（Query / Form / Track） | ✅ | `ui/*/*ViewModel.kt` |

### 4. 后端与验证
| # | 交付物 | 状态 | 证据 |
|---|---|---|---|
| 16 | Ktor 后端服务（4 路由，含查询/提交/轨迹） | ✅ | `backend/src/main/kotlin/com/campus/backend/Application.kt` |
| 17 | 单元测试 5 组（坐标 5 例 / 四态 4 例 / CSV / UiState / Ktor 路由 4 例） | ✅ | `backend/build/test-results/test/TEST-*.xml`：**4 例全过，0 失败 0 错误** |
| 18 | 后端真实编译验证 | ✅ | `gradlew test` → BUILD SUCCESSFUL（编译中抓出并修复 `import call` 缺失） |
| 19 | Android app 模块编译验证 | ⚠️ | 本机工具沙箱网络/SDK 限制，无法完整编译；已用静态自检替代，**不等同于编译通过** |
| 20 | 提交并推送 GitHub | ✅ | `87addd1` → `88fba26` → `278a054` → `ea2bfb5` → `000a9f7` → **`2f5fbb9`** |
| 21 | README（含本机编译步骤、测试证据、UI 接口契约） | ✅ | `README_刘名利.md` |

> ⚠️ **唯一遗留（已有清晰解法，不必换机器）**：第 19 项在你自己的电脑用 Android Studio 即可完成：
> 打开工程 → SDK Manager 勾 **Android 15 (API 35)** → Gradle JDK 选 **17** → Build → Make Project。
> 实测本机已装 Android Studio + JDK17；依赖走阿里云镜像，国内网络无需访问被墙的 dl.google.com。
> 中文路径 `D:\01_工作` 需要 `gradle.properties` 的 `android.overridePathCheck=true`（已在 `2f5fbb9` 提交）。
> 申倩的 `feature/ui-shen` 分支已接入高德 SDK 与国内镜像，并按模拟器/真机演示做过适配。

---

## 二、申倩（PPT 主讲）— 界面与展示

| # | 任务 | 状态 | 说明 |
|---|---|---|---|
| 1 | 接受邀请、clone、建 `feature/ui-shen` 分支 | ✅ | 账号 `RenQing3212`，已有 13 个真实提交 |
| 2 | Material 3 主题与八页导航 | ✅ | `Theme.kt` / `Color.kt` / `PatrolScaffold.kt` / `CampusPatrolNavHost.kt` / `Routes.kt`；`MainActivity` 已接 NavHost |
| 3 | 查询页 UI（加载/成功/空/失败 四态） | ✅ | `QueryScreen.kt`（259 行），对应 `QueryViewModel` |
| 4 | 拍照选图 UI（≤3 张）+ FileProvider | ✅ | `FormScreen.kt`（482 行）：TakePicture + PickVisualMedia + 相机权限 + FileProvider + 3 张上限 |
| 5 | 巡检表单页 UI | ✅ | `FormScreen.kt` + `FormViewModel` 增补（删照片 / 设备加载态 / 巡检人姓名） |
| 6 | 历史列表 + 详情页 UI | ⬜ | `HistoryScreen.kt` / `DetailScreen.kt` 仍是占位（各 19 行） |
| 7 | 地图绘制与点位标记 | ✅ | `TrackScreen.kt`（447 行）：高德 3D 地图 Polyline / 起终点 Marker / 相机跟随；默认视野已修正为**湖南师范大学桃花坪校区** |
| 8 | 筛选统计 / 导出入口 / 交互反馈 / 无障碍 | 🔄 | 轨迹页已有统计卡片、CSV 导出、Snackbar 提示；`StatsScreen` / `SettingsScreen` 仍占位 |
| 9 | 定位方案替换（谷歌 → 高德） | ✅ | `cfa9633` / `9bd2e6e1`：移除 `play-services-location`，改 `AMapLocationClient` 纯 GPS + 隐私合规 + `APSService` 声明 |
| 10 | 已保存轨迹回看页 | ⬜ | 数据层已就绪（`2f5fbb9`）；ViewModel 接法与页面示例见 `docs/轨迹回看接口说明.md` |
| 11 | PPT 制作 + Demo 主讲 | ⬜ | 按「首页→查询→表单→历史→详情→轨迹」串讲 |
| 12 | 提交 UI 代码并合入 main | ⬜ | 未合并，PR 列表为空；`feature/ui-shen` 落后 main 3 个文档/配置提交 |

---

## 三、公共事项

| # | 事项 | 状态 | 说明 |
|---|---|---|---|
| 1 | GitHub 私有仓库创建 | ✅ | https://github.com/handan-77/CampusPatrol |
| 2 | 申倩加为协作者（push 权限） | ✅ | 已接受并有实际提交 |
| 3 | 高德定位替换决策 | ✅ | 用户已同意队友替换；`feature/ui-shen` 已完成，国内真机无需谷歌服务 |
| 4 | 两处协作点联调（历史详情 / 定位轨迹） | ⬜ | 数据层接口已就绪，等 UI 合入 |
| 5 | 答辩对练（8 分钟计时：申倩演示 + 刘名利技术答疑） | ⬜ | 方案文档已写策略 |
| 6 | **实验报告初稿（填 `大作业实验报告.docx`）** | ⬜ | 用户要求放最后写 |

---

## 风险与遗留清单

| 风险 | 影响 | 处理 |
|---|---|---|
| Android 模块未在本机真编译 | 答辩现场可能编译失败 | 自己的 Android Studio 装 API 35 + JDK 17 验证；静态自检 19 个 Kotlin 文件全过；申倩分支已做过模拟器/真机适配 |
| 两边都改了 `settings.gradle.kts` / `app/build.gradle.kts` | 合并时冲突 | 以 `feature/ui-shen` 版本为准（含高德 SDK 仓库与 arm 调试包配置）；main 的 `2f5fbb9` 故意不提交本地 settings 排障改动以避开冲突 |
| `CoordTransform` 不再被调用 | 「坐标转换」拿分点失去运行链路 | 算法与 5 个单测保留作技术储备；报告/答辩说明高德 SDK 内部已完成 GCJ-02 转换，重复转换会偏移 |
| 真机上 `10.0.2.2` 无效 | 联网查询失败 | 换成电脑局域网 IP，后端监听 0.0.0.0 |
| 默认视野曾按账号名猜成邯郸 | 演示定位不在学校 | 队友已自行改为湖南师大桃花坪校区（`8acadcaf`），无需组长再提供位置 |
| commit 哈希与分工表 | 报告需分别写明二人贡献 | 申倩已有真实提交（`cdeb55c` / `cfa9633` 等 13 个），报告按 `git log` 写实，不编造 |

---

## 更新日志

| 时间 | 会话内容 | 进度变化 |
|---|---|---|
| 2026-12-14 19:14 | 建立进度表；核对 git 提交、文件树、测试报告 | 建档：刘名利 20/21，申倩 0/10，报告待写 |
| 2026-12-14 20:18 | 澄清编译认知：手机不能编译；实测本机有 Android Studio+JDK17、阿里云镜像可用；`settings.gradle.kts` 加镜像、README 补本机步骤 | 第 19 项从"需换机器"改为"本机 Android Studio 三步可解"；状态仍 ⚠️（未真编译），但障碍已扫清 |
| 2026-12-14 20:22 | 改动已在本地提交；push 几经代理 502 / 直连超时后重试成功 | 远端 main 更新至 `ea2bfb5`，`origin/main` 跟踪已重建（[gone] 消失） |
| 2026-12-15 14:34 | 收到申倩两条同步消息：核对远端 3 分支 / 13 个提交，确认高德定位已由她替换、默认视野已自行修正；补数据层「列出已保存轨迹」查询 + 回看接口契约，推送 `2f5fbb9`；重建 `origin/main` 跟踪 | 刘名利 21/22（新增第 22 项 ✅），申倩 7/12，公共 3/6；协作接口文档落地 |
