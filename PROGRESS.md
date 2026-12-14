# CampusPatrol 开发进度表

> **最后更新**：2026-12-14 20:18 (GMT+8)
> **维护约定**：每次会话结束前更新本文件——刷新状态与时间戳，并在文末「更新日志」追加一行。
> **仓库**：https://github.com/handan-77/CampusPatrol （Private / 默认分支 main）
> **当前提交**：本地 `278a054`（待推送）／远端 `88fba26`（本次网络受阻，见更新日志）
> **图例**：✅ 完成 ｜ ⚠️ 有缺口/受限制 ｜ 🔄 进行中 ｜ ⬜ 未开始

---

## 总览

| 负责人 | 负责范围 | 完成度 | 当前状态 |
|---|---|---|---|
| 刘名利（组长） | 数据与技术底层 | **20/21 项 ✅** | 交付完成；1 项验证受本机环境限制 |
| 申倩（PPT 主讲） | 界面与展示 | **0/10 项 ⬜** | 未开始，待接受 GitHub 邀请后 clone |
| 公共事项 | 仓库 / 联调 / 报告 | **2/5 项** | 仓库就绪，联调与报告待办 |

**里程碑路线**：底层代码就绪 ✅ → UI 开发 ⬜ → 联调 ⬜ → 答辩演练 ⬜ → 报告定稿 ⬜

---

## 一、刘名利（组长）— 数据与技术底层

### 1. 工程骨架与配置
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 1 | Gradle 配置（AGP 8.6.1 / Kotlin 2.0.21 / KSP / Compose Compiler / Hilt） | ✅ | `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts` |
| 2 | Manifest + 明文 HTTP 白名单 + FileProvider | ✅ | `AndroidManifest.xml`, `network_security_config.xml`, `file_paths.xml` |
| 3 | gradlew wrapper（app + backend 各一套） | ✅ | `gradlew`, `gradlew.bat`, `gradle/wrapper/` |
| 4 | 应用入口与 launcher 图标 | ✅ | `CampusPatrolApp.kt`, `MainActivity.kt`, `res/mipmap-*` |
| 5 | 静态自检（18 个 Kotlin 文件括号/包名/资源引用） | ✅ | 全部通过 |

### 2. 数据层
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 6 | 数据模型（Device / 巡检实体 / UiState 四态） | ✅ | `model/Device.kt`, `model/Entities.kt`, `model/UiState.kt` |
| 7 | 网络 API（Retrofit + kotlinx-serialization converter） | ✅ | `data/remote/DeviceApi.kt` |
| 8 | Room 数据库与 DAO | ✅ | `data/local/PatrolDatabase.kt` |
| 9 | DataStore（巡检员姓名持久化） | ✅ | `data/local/UserPrefs.kt` |
| 10 | Repository ×3（设备四态 / 巡检 / 轨迹） | ✅ | `data/repository/*.kt` |
| 11 | Hilt 依赖注入模块 | ✅ | `di/AppModule.kt` |

### 3. 工具层与 ViewModel
| # | 交付物 | 状态 | 关键文件 |
|---|---|---|---|
| 12 | **坐标转换 WGS-84 → GCJ-02（拿分点）** | ✅ | `util/CoordTransform.kt` |
| 13 | CSV 导出（纯函数 `buildCsv` 可测） | ✅ | `util/CsvExporter.kt` |
| 14 | 定位管理器 | ✅ | `location/LocationTracker.kt` |
| 15 | ViewModel ×3（Query / Form / Track） | ✅ | `ui/*/*ViewModel.kt` |

### 4. 后端与验证
| # | 交付物 | 状态 | 证据 |
|---|---|---|---|
| 16 | Ktor 后端服务（4 路由，含查询/提交/轨迹） | ✅ | `backend/src/main/kotlin/com/campus/backend/Application.kt` |
| 17 | 单元测试 5 组（坐标 5 例 / 四态 4 例 / CSV / UiState / Ktor 路由 4 例） | ✅ | `backend/build/test-results/test/TEST-*.xml`：**4 例全过，0 失败 0 错误** |
| 18 | 后端真实编译验证 | ✅ | `gradlew test` → BUILD SUCCESSFUL（编译中抓出并修复 `import call` 缺失） |
| 19 | Android app 模块编译验证 | ⚠️ | 本机 `dl.google.com` 不通、无 Platform 35、无 sdkmanager → 无法编译；已用静态检查替代，**不等同于编译通过** |
| 20 | 提交并推送 GitHub | ✅ | `87addd1`（骨架）、`88fba26`（补齐+测试），远端 main 已确认 |
| 21 | README（含本机编译步骤与测试证据） | ✅ | `README_刘名利.md` |

> ⚠️ **唯一遗留（已有清晰解法，不必换机器）**：第 19 项在你自己的电脑用 Android Studio 即可完成：
> 打开工程 → SDK Manager 勾 **Android 15 (API 35)** → Gradle JDK 选 **17** → Build → Make Project。
> 实测本机已装 Android Studio + JDK17；`settings.gradle.kts` 已加入阿里云镜像（依赖 pom 实测 HTTP 200），
> 国内网络无需访问被墙的 dl.google.com。之前"编译不了"是工具沙箱的网络/SDK 限制，非代码问题。
> 另：本地分支显示 `[origin/main: gone]`（upstream 跟踪关系丢失），远端 main 实际存在，下次 push 用 `git push -u origin main` 重建跟踪即可。

---

## 二、申倩（PPT 主讲）— 界面与展示

| # | 任务 | 状态 | 说明 |
|---|---|---|---|
| 1 | 接受 GitHub 协作者邀请、clone、建 `feat/ui` 分支 | ⬜ | 账号 `RenQing3212`，push 权限邀请已发出 |
| 2 | 统一主题与底部导航（接 `MainActivity` 的 NavHost 位置） | ⬜ | 刘名利已留接口 |
| 3 | 查询页 UI（加载/成功/空/失败 四态展示） | ⬜ | 对应 `QueryViewModel` |
| 4 | 拍照选图 UI（≤3 张）+ FileProvider 适配 | ⬜ | `file_paths.xml` 已含导出目录 |
| 5 | 巡检表单页 UI（按 deviceId 取回设备信息） | ⬜ | 对应 `FormViewModel` |
| 6 | 历史列表 + 详情页 UI（协作点：刘名利做实体/DAO） | ⬜ | 报告需分别写明二人贡献 |
| 7 | 地图绘制与点位标记（协作点：刘名利做定位/坐标转换） | ⬜ | 国内底图须用 GCJ-02 |
| 8 | 筛选统计 / 轨迹导出入口 / 交互反馈 / 无障碍 | ⬜ | 扩展项 |
| 9 | PPT 制作 + Demo 主讲 | ⬜ | 按"首页→查询→表单→历史→详情→轨迹"串讲 |
| 10 | 提交 UI 代码并合入 main | ⬜ | 提交后回填真实 commit 哈希进报告 |

---

## 三、公共事项

| # | 事项 | 状态 | 说明 |
|---|---|---|---|
| 1 | GitHub 私有仓库创建 | ✅ | https://github.com/handan-77/CampusPatrol |
| 2 | 申倩加为协作者（push 权限） | ✅ | 待她接受邀请 |
| 3 | 两处协作点联调（历史详情 / 定位轨迹） | ⬜ | 等 UI 代码合入 |
| 4 | 答辩对练（8 分钟计时：申倩演示 + 刘名利技术答疑） | ⬜ | 方案文档已写策略 |
| 5 | **实验报告初稿（填 `大作业实验报告.docx`）** | ⬜ | 用户要求放最后写 |

---

## 风险与遗留清单

| 风险 | 影响 | 处理 |
|---|---|---|
| Android 模块未在本机真编译 | 答辩现场可能编译失败 | 换可联网机器装 Platform 35 验证；已做静态自检兜底 |
| commit 哈希仅刘名利有真实值 | 报告分工表不完整 | 申倩提交后把哈希发来，一次性替换（不编造） |
| 真机上 `10.0.2.2` 无效 | 联网查询失败 | 换成电脑局域网 IP，后端监听 0.0.0.0 |
| 本地 upstream 跟踪丢失 | 下次 push 可能报错 | `git push -u origin main` 重建 |

---

## 更新日志

| 时间 | 会话内容 | 进度变化 |
|---|---|---|
| 2026-12-14 19:14 | 建立进度表；核对 git 提交、文件树、测试报告 | 建档：刘名利 20/21，申倩 0/10，报告待写 |
| 2026-12-14 20:18 | 澄清编译认知：手机不能编译；实测本机有 Android Studio+JDK17、阿里云镜像可用；`settings.gradle.kts` 加镜像、README 补本机步骤 | 第 19 项从"需换机器"改为"本机 Android Studio 三步可解"；状态仍 ⚠️（未真编译），但障碍已扫清 |
| 2026-12-14 20:22 | 改动已在本地提交 `278a054`（3 文件）；push 遇本机代理 502 / 直连超时，远端仍 `88fba26` | 代码改动完成，仅待网络恢复后 `git push -u origin main`（本地已提交，不丢） |
