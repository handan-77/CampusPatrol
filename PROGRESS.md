# CampusPatrol 开发进度表

> **最后更新**：2026-12-17 21:18 (GMT+8)
> **维护约定**：每次会话结束前更新本文件——刷新状态与时间戳，并在文末「更新日志」追加一行。
> **仓库**：https://github.com/handan-77/CampusPatrol （**Public 公开** / 默认分支 main，2026-12-17 由私有改为公开）
> **当前提交**：`2a33369`（远端 main，本轮优化批量提交）；仓库 README `41d3ac5`；功能合并 `530ab452`；`feature/ui-shen` = `6f1e5a95`
> **本地状态**：本机 git 因网络受限未能 fetch，仍停在 `c3120e4`；远端仓库是完整最新状态，不影响队友与答辩
> **图例**：✅ 完成 ｜ ⚠️ 有缺口/受限制 ｜ 🔄 进行中 ｜ ⬜ 未开始

---

## 总览

| 负责人 | 负责范围 | 完成度 | 当前状态 |
|---|---|---|---|
| 刘名利（组长） | 数据与技术底层 | **22/22 项 ✅** | 22 项全部完成；第 19 项 Android 编译已在申倩机器 BUILD SUCCESSFUL 验证 |
| 申倩（PPT 主讲） | 界面与展示 | **14/14 项 ✅** | 十个 UI 模块 + 师大红改版 + 实验报告 + 13 页 PPT + 28 张证据截图全部完成 |
| 公共事项 | 仓库 / 联调 / 报告 | **6/8 项** | 仓库已公开、两次合并完成；答辩演练清单已就绪（🔄），报告口径待确认（⚠️） |

**里程碑路线**：底层代码就绪 ✅ → UI 开发 ✅ → 两处协作点联调 ✅ → 合入 main ✅ → 师大红改版与交付材料补齐 ✅ → 仓库公开 ✅ → 代码与文档优化 ✅ → 答辩演练 🔄 → 报告定稿 ⚠️

---

## 一、刘名利（组长）— 数据与技术底层

### 1. 工程骨架与配置
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 1 | Gradle 配置（AGP 8.6.1 / Kotlin 2.0.21 / KSP / Compose Compiler / Hilt） | ✅ | `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts` |
| 2 | Manifest + 明文 HTTP 白名单 + FileProvider | ✅ | `AndroidManifest.xml`, `network_security_config.xml`, `file_paths.xml` |
| 3 | gradlew wrapper（app + backend 各一套） | ✅ | `gradlew`, `gradlew.bat`, `gradle/wrapper/` |
| 4 | 应用入口与 launcher 图标 | ✅ | `CampusPatrolApp.kt`, `MainActivity.kt`, `res/mipmap-*` |
| 5 | 静态自检（Kotlin 括号/包名/SQL 列名一致性） | ✅ | 全部通过 |

### 2. 数据层
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 6 | 数据模型（Device / 巡检实体 / UiState 四态） | ✅ | `model/Device.kt`, `model/Entities.kt`, `model/UiState.kt` |
| 7 | 网络 API（Retrofit + kotlinx-serialization converter） | ✅ | `data/remote/DeviceApi.kt` |
| 8 | Room 数据库与 DAO | ✅ | `data/local/PatrolDatabase.kt` |
| 9 | DataStore（巡检员姓名持久化） | ✅ | `data/local/UserPrefs.kt` |
| 10 | Repository ×3（设备四态 / 巡检 / 轨迹） | ✅ | `data/repository/*.kt` |
| 11 | Hilt 依赖注入模块 | ✅ | `di/AppModule.kt` |
| **22** | **已保存轨迹列表查询（协作点一）** | **✅** | `model/TrackSummary.kt`, `TrackDao.tracks()/tracksOnce()`, `TrackRepository.savedTracks()`, `docs/轨迹回看接口说明.md` |

### 3. 工具层与 ViewModel
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 12 | 坐标转换 WGS-84 → GCJ-02（拿分点） | ✅ | `util/CoordTransform.kt`（算法与 5 个单测保留，高德定位链路不再调用） |
| 13 | CSV 导出（纯函数 `buildCsv` 可测） | ✅ | `util/CsvExporter.kt` |
| 14 | 定位管理器 | ✅ | `location/LocationTracker.kt`（已随 UI 合并切换为高德纯 GPS 版） |
| 15 | ViewModel ×3（Query / Form / Track） | ✅ | `ui/*/*ViewModel.kt` |

### 4. 后端与验证
| # | 交付物 | 状态 | 证据 |
|---|---|---|---|
| 16 | Ktor 后端服务 | ✅ | `backend/.../Application.kt`：`/devices`、`/devices/{id}`，21:16 优化新增 `/health` 探针与 `room=slow` 6 秒延迟分支（共 6 个路由/分支） |
| 17 | 单元测试（坐标 5 / 四态 4 / CSV 2 / UiState 1 / Ktor **6**） | ✅ | `docs/联调验证报告.md`：App `testDebugUnitTest` **12 例全过**、后端原 **4 例全过**；本轮后端新增 `/health` 与 `slow` 两例，**本机实跑 6/6 全过（6.549s，slow 例 6.087s）**；App 本批新增 2 例中文失败态用例见下方备注 |
| 18 | 后端真实编译验证 | ✅ | `cd backend && ./gradlew test` → BUILD SUCCESSFUL（纯 ASCII 副本，见风险清单） |
| 19 | Android app 模块编译验证 | ✅ | 申倩机器 `./gradlew testDebugUnitTest` + Android Studio **BUILD SUCCESSFUL**（她已完成表确认）；本机工具沙箱仍无法复现 |
| 20 | 提交并推送 GitHub | ✅ | `87addd1` → `88fba26` → `278a054` → `ea2bfb5` → `000a9f7` → `2f5fbb9` → `c3120e4` → `0e09e7b` → `166abfc` → `530ab452` → **`2a33369`** |
| 21 | README（编译步骤、测试证据、UI 接口契约） | ✅ | `README_刘名利.md` |

> 第 19 项说明：本机工具沙箱的网络/SDK 限制仍在，但**验证目标已由队友的机器达成**（编译 + 12 例单测全过），
> 不再是"未验证"缺口。中文路径 `D:\01_工作` 所需 `android.overridePathCheck=true` 已在 `gradle.properties` 中并提交。
> 第 17 项补充：`DeviceRepositoryTest.kt` 本批新增 `connection refused shows backend hint` / `timeout shows backend hint`
> 两例，并把原失败态断言改为中文提示；组长本机未复跑，答辩前建议由申倩机器再跑一次 `testDebugUnitTest` 确认 14 例全过。

---

## 二、申倩（PPT 主讲）— 界面与展示

| # | 任务 | 状态 | 说明 |
|---|---|---|---|
| 1 | 接受邀请、clone、建 `feature/ui-shen` 分支 | ✅ | 账号 `RenQing3212`，共 40 个提交（相对 main 累计） |
| 2 | Material 3 主题与八页导航 | ✅ | `Theme.kt` / `Color.kt` / `PatrolScaffold.kt` / `CampusPatrolNavHost.kt` / `Routes.kt` |
| 3 | 查询页 UI（加载/成功/空/失败 四态） | ✅ | `QueryScreen.kt`（259 行） |
| 4 | 拍照选图 UI（≤3 张）+ FileProvider | ✅ | `FormScreen.kt`（482 行）：TakePicture + PickVisualMedia + 相机权限 + 3 张上限 |
| 5 | 巡检表单页 UI | ✅ | `FormScreen.kt` + `FormViewModel` 增补 |
| 6 | 历史列表 + 详情页 UI | ✅ | `HistoryScreen.kt`（113 行）/ `DetailScreen.kt`（225 行）+ 各自 ViewModel |
| 7 | 地图绘制与点位标记 | ✅ | `TrackScreen.kt`（573 行）：高德 3D 地图 Polyline / 起终点 Marker / 相机跟随；默认视野湖南师大桃花坪校区 |
| 8 | 筛选统计 / 设置页 / 导出 / 交互反馈 | ✅ | `StatsScreen.kt`（167 行）/ `SettingsScreen.kt`（145 行）+ ViewModel；主题三档与姓名持久化；CSV 导出、Snackbar |
| 9 | 定位方案替换（谷歌 → 高德） | ✅ | `cfa9633` / `9bd2e6e1`：`AMapLocationClient` 纯 GPS + 隐私合规 + `APSService` 声明 |
| 10 | 已保存轨迹回看页 | ✅ | `c9b7e73e` / `8e97b7c3`：按 `docs/轨迹回看接口说明.md` 接入 `savedTracks` / `replayPoints` / `loadSavedTrack` / `clearReplay` / `deleteSavedTrack` |
| 11 | PPT 制作 + Demo 主讲 | ✅ | `docs/PPT主讲讲稿.md`（185 行）十页逐页讲词；另交付 `docs/答辩演示PPT/`（师大红主题 **13 页** PPT + `DESIGN.md` + `讲解速记-框架知识.md` + 14 张配图 + `slides/*.slide` 源稿 + `build.mjs`） |
| 12 | 提交 UI 代码并合入 main | ✅ | 首次 `0e09e7b`（12-15）；第二次 `530ab452`（12-17）；她全程未动 main，由组长在远端合并 |
| 13 | 师大红主题与校徽视觉改版、入口逻辑修正 | ✅ | `0cd200b` 师大红 + 校徽；`57ff9ce` 表单入口改走 `QUERY_PICK` 选设备；`3af82f2` 首页详情入口打开最近一条；`11249a0` 入口与时间说明修正；`Color.kt` 全量换色、`Theme.kt` / `SchoolBadge.kt` / `strings.xml` 校名校训 |
| 14 | 实验报告 + 答辩 PPT + 四态/表单校验留证 | ✅ | `docs/大作业实验报告-校园设备巡检App.docx`（3.2MB）；13 页 PPT；`demo-evidence/` 扩到 **28 张**截图（含 24 加载 / 25 空 / 26 失败 / 27 表单校验）；`83aed6c` 中文失败提示、`d6aa638` 表单校验与防重复提交、`043a519` 东八区时间口径 |

> 本批 17 个提交已由组长逐文件审核（见「更新日志」12-17 行）：无破坏数据层接口契约、无硬编码密钥，零冲突合入 main。

---

## 三、公共事项

| # | 事项 | 状态 | 说明 |
|---|---|---|---|
| 1 | GitHub 仓库创建并设为公开 | ✅ | https://github.com/handan-77/CampusPatrol ，原私有，2026-12-17 改为 **Public**；协作者 `RenQing3212` 保留 push 权限 |
| 2 | 申倩加为协作者（push 权限） | ✅ | 已接受并有实际提交 |
| 3 | 高德定位替换决策 | ✅ | 用户同意后由申倩完成，国内真机无需谷歌服务 |
| 4 | 两处协作点联调（历史详情 / 定位轨迹） | ✅ | `docs/联调验证报告.md`：接口契约静态核对 + 单测实跑 + 真机端到端演示，三重验证通过 |
| 5 | 首次把 `feature/ui-shen` 合入 main | ✅ | `0e09e7b`（2026-12-15 21:30）；合并时 behind_by=0，零冲突 |
| 6 | 审核队友第二批 17 个提交并二次合入 main | ✅ | `530ab452`（2026-12-17 20:26）；`main...feature/ui-shen` 由 ahead 17 / behind 2 变为 ahead 0，零冲突；公开仓库默认分支已是最终版 |
| 7 | 答辩对练（8 分钟计时：申倩演示 + 刘名利技术答疑） | 🔄 | **材料已就绪**：`docs/答辩演练清单.md`（时间轴、三个必讲点、接球规则、10 分钟检查清单、3 轮记录表）+ 13 页 PPT + 讲稿；待双方按计时实操 3 轮 |
| 8 | **实验报告定稿** | ⚠️ | 申倩已写 `docs/大作业实验报告-校园设备巡检App.docx` 并合入 main（含班级学号、师大红 UI 图文）；但用户原定"最后填微信临时目录那份 `大作业实验报告.docx` 模板"仍未做，两者是否统一待用户确认 |

---

## 演示与答辩证据（合并后 main 已含）

| 证据 | 位置 | 内容 |
|---|---|---|
| 28 张真机/模拟器截屏 | `demo-evidence/*.png` + `README.md` | 切主题三档 / 存记录闭环（设置→查询→表单→历史→详情→统计）/ 设位置轨迹（高德定位→绘制→保存→回看）/ 网络四态 / 表单校验 |
| 实验报告 | `docs/大作业实验报告-校园设备巡检App.docx` | 申倩完成，含班级学号与师大红 UI 图文 |
| 答辩 PPT（13 页） | `docs/答辩演示PPT/` | 「新版13页」`.pptx` 成品（旧版已删除）+ `slides/*.slide` 源稿 + `DESIGN.md` + `讲解速记-框架知识.md` + 配图 |
| 联调验证报告 | `docs/联调验证报告.md` | 两处协作点接口表、运行时结论、单测实跑结果 |
| PPT 主讲讲稿 | `docs/PPT主讲讲稿.md` | 十页逐页讲词与演示要点 |
| 单元测试 | `app/src/test/...` + `backend/src/test/...` | App 12 例（+本批 2 例）+ 后端 **6 例**（本轮新增 health/slow 两例，本机实跑全过） |
| 功能自测指南 | `docs/功能自测指南.md` + 会话内 HTML 手册 | 三步启动、接口速测（含 `/health` 与 `slow`）、逐功能勾选清单（30 项）、常见坑与四态复现 |
| 答辩技术问答提纲 | `docs/答辩技术问答提纲.md` + 会话内答辩手册 HTML | 30 秒自我介绍、22 项工作归纳、26 道高频题答案要点、必记数字与兜底话术；HTML 版含 36 道预测题可搜索 |
| 答辩演练清单 | `docs/答辩演练清单.md` | 8 分钟时间轴、刘名利技术串讲五模块、三个易被问倒必讲点、接球规则、10 分钟检查清单、3 轮记录表 |
| 优化验收报告 | 会话内 `CampusPatrol_优化验收报告.html` | 5 项优化清单、7 个接口实测数据、中文路径 Gradle 测试坑排障记录、剩余事项 |
| 仓库总入口 | `README.md` | 项目总览、技术栈版本表、分工、三步启动、目录结构、验收对照、证据索引、FAQ |
| 提交历史 | `git log` | 双方署名、一个功能一个提交 |

---

## 风险与遗留清单

| 风险 | 影响 | 处理 |
|---|---|---|
| **公开仓库含个人身份信息** | 实验报告 / PPT 封面含姓名、班级、学号，公开后所有人可见 | 用户已明确要求设为公开；如需脱敏，改完再提交或从历史中清理，需用户决定 |
| 本机工具沙箱无法编译 Android 模块 | 本机无法复现编译 | 已由申倩机器 BUILD SUCCESSFUL 覆盖；答辩演示用她的包/机器，风险已降级 |
| 两边都改过 `settings.gradle.kts` / `app/build.gradle.kts` | 曾担心合并冲突 | 已解决：两次远端合并均零冲突，采用含高德 SDK 仓库的版本 |
| `CoordTransform` 不再被调用 | 「坐标转换」拿分点缺少运行链路 | 算法与 5 个单测保留作技术储备；答辩说明高德 SDK 内部已完成 GCJ-02 转换，重复转换会偏移 |
| 真机 `10.0.2.2` 无效 | 真机联网查询失败 | 联调报告明确列为答辩准备项：改局域网 IP，后端监听 `0.0.0.0`；见 `README_刘名利.md` 第六节 |
| ~~两个 PPT 文件并存~~ | ~~可能拿错版本~~ | **已解决**：`2a33369` 删除旧 `校园设备巡检App-答辩演示.pptx`，仅保留「新版13页」 |
| `demo-evidence/22-form-pick-guide.miora` 仍在库 | 冗余小文件（297B） | `.gitignore` 已加 `*.miora`，但已跟踪文件不受忽略规则影响；可留可删，不影响功能 |
| 本批新增 2 例单测未在组长机器复跑 | 计数口径从 12 变 14 | 答辩前由申倩机器 `./gradlew testDebugUnitTest` 复跑一次即可确认 |
| ~~加载态 `slow` 分支缺失~~ | ~~四态证据复现口径与代码不一致~~ | **已解决**：`2a33369` 补 `delay(SLOW_DELAY_MS=6000)` 与 `/health`；HTTP 实测 6.028s、单测 6.087s；自测指南口径同步，无需再调慢模拟器网络 |
| **中文路径下 Gradle test worker classpath 编码错乱** | 本机 `backend/gradlew test` 报 `ClassNotFoundException`（`工作` 被解成 `¹¤×÷`） | Gradle 8.7 固有坑，与代码无关；`clean`/UTF-8 参数/PowerShell 均无效。**解法**：复制源码到纯 ASCII 临时路径 `D:\_campus_backend_verify` 跑 `--no-daemon`，6 例全过；原工程未改 |
| 本地 git 未同步远端合并 | 本机 `git log` 仍停在 `c3120e4` | 网络恢复后 `git fetch origin` 即可；远端 main 是完整最新状态，不影响队友 clone 与答辩 |

---

## 更新日志

| 时间 | 会话内容 | 进度变化 |
|---|---|---|
| 2026-12-14 19:14 | 建立进度表；核对 git 提交、文件树、测试报告 | 建档：刘名利 20/21，申倩 0/10，报告待写 |
| 2026-12-14 20:18 | 澄清编译认知：手机不能编译；实测本机有 Android Studio+JDK17、阿里云镜像可用；`settings.gradle.kts` 加镜像、README 补本机步骤 | 第 19 项从"需换机器"改为"本机 Android Studio 三步可解" |
| 2026-12-14 20:22 | 改动已在本地提交；push 几经代理 502 / 直连超时后重试成功 | 远端 main 更新至 `ea2bfb5`，`origin/main` 跟踪重建 |
| 2026-12-15 14:34 | 收到申倩两条同步消息：核对远端 3 分支 / 13 个提交，确认高德定位已替换、默认视野已修正；补数据层「列出已保存轨迹」查询 + 回看接口契约，推送 `2f5fbb9` | 刘名利 21/22，申倩 7/12，公共 3/6；协作接口文档落地 |
| 2026-12-15 21:32 | 收到「已经完成 ✅」汇总：核对远端 `feature/ui-shen=824248cb`（领先 23、落后 0）、17 张真机证据、PPT 讲稿、联调报告；确认她按接口文档完成回看页；用 GitHub 合并接口把分支合入 main（`0e09e7b`）；同步更新进度表 | **刘名利 22/22、申倩 12/12、公共 5/7；代码全部完成并合入 main**，仅剩答辩演练与报告 |
| 2026-12-17 20:28 | 应用户要求把仓库由私有改为 **Public**；核对发现"队友新提交的几个 PR"实为直接推到 `feature/ui-shen` 的 17 个提交（无真实 PR）；逐文件审核 88 个改动文件与 69 个文本文件的敏感信息（无硬编码密钥），确认数据层契约未破坏；用合并接口零冲突合入 main（`530ab452`），公开仓库默认分支同步为最终版 | **申倩 14/14、公共 6/8**；新增「师大红改版」「实验报告+13页PPT」两项交付；报告事项标 ⚠️（申倩版已入库，微信模板填报待确认） |
| 2026-12-17 20:47 | 用户提出想自己测试功能：核对运行环境（本机已有 API 35 / emulator / adb / build-tools 34）、从远端下载 12 张关键界面截图、绘制运行全景与四态路径图、生成可勾选自测手册 HTML 与 `docs/功能自测指南.md` 并推送远端（`7736546`）；尝试本机启动后端（Gradle 8.7 发行包下载中） | 公共事项不变 6/8；新增自测指南交付物；发现并登记「加载态 slow 分支缺失」风险 |
| 2026-12-17 21:00 | 用户问「能优化吗 + 我的部分做了哪些 + 老师会问什么」：确认后端服务已启动并实测 4 接口；拉全 14 个底层源码/文档；补根目录 `README.md`（`41d3ac5`）、`docs/答辩技术问答提纲.md`（`3318f10`）、工作区 `CampusPatrol_刘名利答辩手册.html`（36 题）；给出按优先级排序的优化清单（已做/建议做/可选/别动） | 公共事项仍 6/8；新增 3 份答辩与门面文档；登记 3 个「易被问倒」必讲点 |
| 2026-12-17 21:18 | 用户确认「按你说的来优化」：一次批量提交 `2a33369` 落地 5 项——后端补 `room=slow` 6 秒延迟分支与 `/health` 探针、后端单测 4→6 例、删旧版 PPT、同步 `docs/功能自测指南.md`、新增 `docs/答辩演练清单.md`；重启后端实测 7 个接口全过（slow 6.028s）、单测 6/6 全过；排障定位中文路径下 Gradle test worker classpath 编码坑并以纯 ASCII 副本验证；生成 `CampusPatrol_优化验收报告.html` | 公共事项 7 从 ⬜→🔄（演练材料就绪）；风险清单两项转为已解决、新增一条环境经验；里程碑加「代码与文档优化 ✅」 |
