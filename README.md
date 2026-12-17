# 校园设备巡检 App（CampusPatrol）

> 课程大作业 · Kotlin + Jetpack Compose · MVVM + Repository 分层
> 湖南师范大学「师大红」主题 · 刘名利 & 申倩

| | |
|---|---|
| 仓库 | https://github.com/handan-77/CampusPatrol （Public，默认分支 `main`） |
| 分工 | **刘名利（组长）**：数据与技术底层、后端、工程配置、协作接口；**申倩**：UI / 展示 / PPT 主讲 |
| 状态 | 全部功能完成并合入 `main`；进度见 [PROGRESS.md](PROGRESS.md) |

---

## 一、这个 App 做什么

面向校园设备巡检场景：先按教室**联网查询设备**（真实 HTTP 请求，区分加载 / 成功 / 空 / 失败四态），选定设备后**填写巡检表单**（巡检人自动带入、备注、最多 3 张现场照片），保存后可在**巡检历史 / 详情页**查看，在**筛选统计页**按教室或日期实时汇总；另外提供**巡检轨迹**（高德定位 → 地图绘制 → 保存 → 回看 → 导出 CSV）、**主题三档与巡检人姓名持久化**（DataStore）。

后端只负责"联网查询设备"，其余功能**离线可用**（Room 本机存储）。

## 二、技术栈与版本（写死，保证换机器可复现）

| 项 | 版本 / 值 |
|---|---|
| JDK / Gradle | 17（Adoptium 17.0.19）/ 8.7（wrapper） |
| AGP / Kotlin | 8.6.1 / 2.0.21 |
| KSP / Hilt | 2.0.21-1.0.25 / 2.51.1 |
| Compose | BOM 2024.10.00 + Kotlin Compose Compiler 插件 |
| compileSdk / targetSdk / minSdk | 35 / 35 / 26 |
| 网络 | Retrofit 2.11.0 + `converter-kotlinx-serialization` + OkHttp 4.12.0 |
| 本地存储 | Room 2.6.1 + DataStore Preferences 1.1.1 |
| 注入 | Hilt（KSP 生成代码） |
| 地图定位 | 高德 3D 地图 SDK `com.amap.api:3dmap:10.0.600`（含定位能力） |
| 后端 | Ktor 2.3.12 / Netty，Kotlin JVM 17 toolchain |

依赖源用阿里云镜像（google / public / gradle-plugin）+ 高德 SDK 仓库，国内机器无需访问 `dl.google.com`。

## 三、快速开始

### 1. 启动后端（联网查询依赖它）

```bash
cd backend
gradlew.bat run          # Windows；Linux/macOS 用 ./gradlew run
```

监听 `0.0.0.0:8080`。验证：浏览器打开 `http://127.0.0.1:8080/devices?room=101`，应返回投影仪 D101 与空调 D102 两条 JSON。

### 2. 编译安装 App

Android Studio 打开仓库根目录，两处设置：

- **Gradle JDK 选 17**（默认 java 21 会报错，`JAVA_HOME` 未设时尤其注意）；
- SDK Manager 勾选 **Android 15 (API 35)**。

命令行验证：`gradlew.bat --version`、`gradlew.bat :app:assembleDebug`；或直接点 Run 装到模拟器。

### 3. 真机调试（必改两处）

`BASE_URL` 默认 `http://10.0.2.2:8080/` 只对**模拟器**有效。真机需把下列两处同时改成电脑局域网 IP（如 `192.168.1.23`），且手机与电脑同一 Wi-Fi：

- `app/src/main/java/com/campus/patrol/di/AppModule.kt` → `BASE_URL`
- `app/src/main/res/xml/network_security_config.xml` → 明文白名单里的 `192.168.1.23`

另外在项目根目录 `local.properties`（已被 `.gitignore` 排除）填 `AMAP_KEY=你的高德Key`，地图与定位才可用。

> 项目路径含中文时，`gradle.properties` 的 `android.overridePathCheck=true` 已处理，不要删。

完整逐功能操作见 [docs/功能自测指南.md](docs/功能自测指南.md)。

## 四、目录结构

```
app/src/main/java/com/campus/patrol/
├── model/        Device、UiState 四态、Room 实体、TrackSummary 聚合 POJO
├── data/
│   ├── remote/   Retrofit DeviceApi（GET /devices、GET /devices/{id}）
│   ├── local/    Room 数据库与 DAO、DataStore UserPrefs
│   └── repository/  Device / Inspection / Track 三个 Repository
├── di/           Hilt AppModule（Retrofit / Room / DataStore 提供者）
├── util/         CoordTransform（WGS-84→GCJ-02）、CsvExporter
├── location/     LocationTracker（高德 GPS）
└── ui/           导航 + 各页面 Compose Screen / ViewModel / 主题
backend/          Ktor 服务与 4 个路由测试
docs/             接口说明、联调验证报告、自测指南、实验报告、答辩 PPT
demo-evidence/    28 张模拟器原生截图 + 逐张说明
```

## 五、功能与验收对照

| 验收项 | 实现 | 证据 |
|---|---|---|
| 联网查询设备、真实结果、四态 | `UiState` 密封类 + `DeviceRepository.query()` + `QueryScreen when(state)` | `demo-evidence/08/24/25/26-*.png` |
| 巡检表单（拍照、备注、保存） | `FormScreen` + `FormViewModel`，巡检人自动带入、校验、防重复提交 | `09/10/18/27-*.png` |
| 历史 / 详情 / 统计 | Room Flow 自动刷新、`@Relation` 一对多、实时汇总 | `11/11b/12/19/20-*.png` |
| 定位轨迹 / 回看 / 导出（扩展） | 高德 GPS + 3D 地图 Polyline、`GROUP BY trackId` 聚合、CSV + FileProvider | `13`~`17`、`21`、`23-*.png` |
| 主题与个人信息持久化（扩展） | DataStore → `MainActivity` → `CampusPatrolTheme` | `01`~`05-*.png` |
| 单元测试 | App 14 例 + 后端 4 例全过 | `docs/联调验证报告.md` |
| 协作接口落地 | 数据层/DAO/Repository 由刘名利补，ViewModel 与页面由申倩改 | `docs/轨迹回看接口说明.md`、`docs/联调验证报告.md` |

## 六、证据与文档索引

| 文档 | 用途 |
|---|---|
| [PROGRESS.md](PROGRESS.md) | 开发进度表、完成度、风险与更新日志（每次会话更新） |
| [README_刘名利.md](README_刘名利.md) | 组长负责部分的完整文件清单、接口契约、编译与测试证据 |
| [docs/功能自测指南.md](docs/功能自测指南.md) | 三步启动、接口速测、30 项逐功能自测清单、常见坑 |
| [docs/联调验证报告.md](docs/联调验证报告.md) | 两处协作点的静态契约 + 单测实跑 + 端到端演示，三重验证 |
| [docs/轨迹回看接口说明.md](docs/轨迹回看接口说明.md) | 组长 → 申倩 的数据层接口契约与合并提示 |
| [demo-evidence/README.md](demo-evidence/README.md) | 28 张截图的逐张证明内容与四态复现方式 |
| `docs/大作业实验报告-校园设备巡检App.docx` | 实验报告 |
| `docs/答辩演示PPT/校园设备巡检App-答辩演示-新版13页.pptx` | 答辩最终版 PPT（13 页） |
| `docs/PPT主讲讲稿.md` | 逐页讲词与演示要点 |

## 七、常见问题

| 现象 | 处理 |
|---|---|
| 查询一直「连接不上服务」 | 后端没起，或真机用了 `10.0.2.2`；按第三节改 IP 两处 |
| Gradle 报 JDK 版本 | Gradle JDK 显式选 17 |
| 中文路径报错 | 保留 `android.overridePathCheck=true` |
| 地图空白 / 定位不动 | 填 `AMAP_KEY`；模拟器用 `adb emu geo fix 112.924651 28.167165` 注入校园坐标 |
| 模拟器打不出中文 | 系统键盘仅英文，备注可填英文或装中文输入法 |

## 八、说明

- 后端设备数据为内置样本（3 个教室共 5 台设备），但 **HTTP 请求、JSON 序列化、四态判定均为真实链路**，不是写死在 App 里的假数据。
- 换成高德定位后 SDK 返回即 GCJ-02，与高德底图一致，不再调用 `util/CoordTransform.kt`；该自研 WGS-84→GCJ-02 算法与 5 个单测保留作为技术储备。
- 分支策略：UI 全部在 `feature/ui-shen` 开发，由组长在远端合并入 `main`；`config/amap-key` 为 Key 配置实验分支，未合入。
