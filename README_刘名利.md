# 校园设备巡检 App — 刘名利（组长）负责部分

本目录包含**数据与技术底层**的完整实现。UI 页面由申倩负责（分支 `feature/ui-shen`），见文末"接口契约"。

## 一、本机环境与构建（重要）

工程规范版本（写死，保证换机器可复现）：
- **JDK 17**（本机路径 `C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot`）
- **Gradle 8.7**（wrapper 已配置），AGP 8.6.1 / Kotlin 2.0.21 / KSP 2.0.21-1.0.25 / Hilt 2.51.1
- **compileSdk / targetSdk 35**（Android 15）

构建前必须：
1. Android Studio → Gradle JDK 选 **17**。
2. SDK Manager → 勾选 **Android 15 (API 35)** → Apply（本机当前只有预览版 android-37.0，需补装）。
3. 验证：`./gradlew --version`（JVM 17 / Gradle 8.7）、`./gradlew :app:assembleDebug`。

> **依赖源**：`settings.gradle.kts` 已加入阿里云镜像（google / public / gradle-plugin），
> 实测 HTTP 200 可用，国内机器无需访问 dl.google.com 也能拉到 AGP/Compose/Room/Hilt 依赖。
> 申倩的 `feature/ui-shen` 分支另加了高德 SDK 仓库，合并后以她的配置为准。
>
> 本机工具环境无法完整编译 Android 模块（缺 Platform 35 + 沙箱限制），已用逐字符状态机校验
> 18 个 Kotlin 文件括号配对、package 与路径一致、Manifest 引用的类与资源全部存在。
> 在你自己的 Android Studio 里按上述三步即可编译，不需要换机器。
>
> 常见坑：
> - `JAVA_HOME` 未设、默认 java 是 21 → 必须在 Android Studio → Gradle JDK 显式选 17，或用
>   `set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot`。
> - 项目路径含中文（`D:\01_工作`）→ `gradle.properties` 已加 `android.overridePathCheck=true`。
> - 真机调试时 `10.0.2.2` 无效 → 改成电脑局域网 IP（如 `192.168.x.x`），后端监听 `0.0.0.0`。

## 二、后端启动（联网查询依赖它）

```bash
cd backend
./gradlew run          # Windows: gradlew.bat run
# 监听 0.0.0.0:8080
```
- 模拟器访问：`http://10.0.2.2:8080`（已写死在 AppModule.BASE_URL）
- 真机访问：把 BASE_URL 与 `network_security_config.xml` 白名单都改成电脑局域网 IP

接口：`GET /devices?room=教一-101` 返回设备 JSON；`GET /devices/{id}` 按 ID 取单个设备。
测试数据见 `Application.kt` 的 DEVICES（含不存在的教室可演示 Empty 态）。

**后端已实际编译通过、4 个路由测试全部通过（tests=4 failures=0 errors=0）。**

## 三、我完成的文件清单（报告第三章按此贴代码）

| 功能 | 文件 | 关键函数/类 |
|---|---|---|
| 应用入口（Hilt） | `MainActivity.kt` / `CampusPatrolApp.kt` | `@AndroidEntryPoint` / `@HiltAndroidApp` |
| 设备数据模型 | `model/Device.kt` | `Device`（@Serializable） |
| 网络四态 | `model/UiState.kt` | `UiState` 密封类 |
| Room 实体 | `model/Entities.kt` | `InspectionRecord` / `Photo` / `TrackPoint` / `RecordWithPhotos` |
| 轨迹摘要 POJO | `model/TrackSummary.kt` | `TrackSummary`（聚合查询映射，非建表） |
| 网络接口 | `data/remote/DeviceApi.kt` | `query()` / `getById()` |
| Room 库与 DAO | `data/local/PatrolDatabase.kt` | `RecordDao` / `TrackDao`（含 `tracks()` 聚合查询） |
| 本机保存 | `data/local/UserPrefs.kt` | `inspector` / `save()` |
| 仓库层 | `data/repository/*.kt` | `DeviceRepository` / `InspectionRepository` / `TrackRepository` |
| 依赖注入 | `di/AppModule.kt` | Retrofit + converter / Room / DataStore 提供者 |
| 坐标转换（拿分点） | `util/CoordTransform.kt` | `wgs84ToGcj02()` |
| 轨迹导出 | `util/CsvExporter.kt` | `buildCsv()`（纯函数）/ `export()` |
| 连续定位 | `location/LocationTracker.kt` | `start()` / `stop()` / `snapshot()` |
| 三个 ViewModel | `ui/{query,form,track}/*ViewModel.kt` | 查询四态 / 表单选图 / 轨迹 |
| 后端 | `backend/.../Application.kt` | `module()` |
| 网络安全 | `res/xml/network_security_config.xml` | 明文白名单 |
| 单元测试 | `app/src/test/...` + `backend/src/test/...` | 坐标转换/四态/CSV/UiState/Ktor 路由 |
| 协作接口文档 | `docs/轨迹回看接口说明.md` | 已保存轨迹列表/回看的数据层契约 |

## 四、给申倩的 UI 接口契约（她按这个写 Screen）

- `MainActivity.kt` 在 `main` 上仍是最小可运行壳；`feature/ui-shen` 分支已接入
  `CampusPatrolNavHost()`，合并后以她的导航为准。
- `QueryScreen`：拿 `hiltViewModel<QueryViewModel>()`，收集 `state`，调 `query(room)`；
  列表项点击 `navController.navigate("form/${device.id}")`。
- `FormScreen`：`FormViewModel(deviceId from SavedStateHandle)`；收集 `device` / `photos` / `saved`；
  拍照选图后调 `addPhoto(path)`（返回 false 表示超过 3 张）；备注输入后调 `save(note)`。
- `HistoryScreen` / `DetailScreen`：`InspectionRepository.allRecords()` / `detail(id)`。
- `TrackScreen`：`TrackViewModel`；授权成功后调 `start()` / `stop()` / `save()`；
  地图画 `points`（已是 GCJ-02，可直接画高德）；导出调 `CsvExporter.export(context, points)`。
- **已保存轨迹回看（新增）**：`TrackRepository.savedTracks(): Flow<List<TrackSummary>>`、
  `savedTracksOnce()`、`deleteTrack(trackId)`、`points(trackId)` 已就绪，
  ViewModel 接法与页面示例见 `docs/轨迹回看接口说明.md`。
- 主题：`MaterialTheme` 用 `primary=#2563EB`、`secondary=#0F9B78`。

## 五、单元测试证据（答辩可展示）

后端：`cd backend && ./gradlew test` → 4 个用例（按教室过滤 / 空教室 / 按 ID / 404）全过。
Android：`./gradlew :app:testDebugUnitTest` → 坐标转换 5 例（北京/长沙/上海/境外不变/偏移量）、
网络四态 4 例、CSV 2 例、UiState 1 例。

## 六、待补（需你的真实信息）
- `local.properties` 放高德 Key（申倩分支已改为从该文件读取，不要提交）。
- `network_security_config.xml` 的 `192.168.1.23` 换成真机调试时电脑 IP。
- 报告里的 commit 短哈希（以仓库 `git log --oneline` 为准）。
