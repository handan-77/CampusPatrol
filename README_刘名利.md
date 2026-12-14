# 校园设备巡检 App — 刘名利（组长）负责部分

本目录包含**数据与技术底层**的完整实现。UI 页面由申倩负责，见文末"接口契约"。

## 一、本机环境与构建（重要）

实测本机：默认 java 是 JDK 21，JDK 17 已装；Android SDK 只有 platform `android-37.0`（预览），**没有 Platform 35**。
构建前必须：

1. Android Studio → Settings → Build/Gradle → **Gradle JDK 选 17**（Adoptium 17.0.19）。
2. SDK Manager → SDK Platforms → 勾选 **Android 15 (API 35)** → Apply。
3. Gradle Wrapper 已配 8.7；AGP 8.6.1 与之匹配。
4. 验证：`./gradlew --version`（JVM 17 / Gradle 8.7）、`./gradlew :app:assembleDebug`。

## 二、后端启动（联网查询依赖它）

```bash
cd backend
gradle run          # 或 gradlew run
# 监听 0.0.0.0:8080
```
- 模拟器访问：`http://10.0.2.2:8080`（已写死在 AppModule.BASE_URL）
- 真机访问：把 BASE_URL 与 `network_security_config.xml` 白名单都改成电脑局域网 IP

接口：`GET /devices?room=教一-101` 返回设备 JSON；`GET /devices/{id}` 按 ID 取单个设备。
测试数据见 `Application.kt` 的 DEVICES（含一个空教室用于演示 Empty 态）。

## 三、我完成的文件清单（报告第三章按此贴代码）

| 功能 | 文件 | 关键函数/类 |
|---|---|---|
| 统一主题注解 | `CampusPatrolApp.kt` | `CampusPatrolApp`（@HiltAndroidApp） |
| 设备数据模型 | `model/Device.kt` | `Device`（@Serializable） |
| 网络四态 | `model/UiState.kt` | `UiState` 密封类 |
| Room 实体 | `model/Entities.kt` | `InspectionRecord` / `Photo` / `TrackPoint` / `RecordWithPhotos` |
| 网络接口 | `data/remote/DeviceApi.kt` | `query()` / `getById()` |
| Room 库与 DAO | `data/local/PatrolDatabase.kt` | `RecordDao` / `TrackDao` |
| 本机保存 | `data/local/UserPrefs.kt` | `inspector` / `save()` |
| 仓库层 | `data/repository/*.kt` | `DeviceRepository` / `InspectionRepository` / `TrackRepository` |
| 依赖注入 | `di/AppModule.kt` | Retrofit + converter / Room / DataStore 提供者 |
| 坐标转换（拿分点） | `util/CoordTransform.kt` | `wgs84ToGcj02()` |
| 轨迹导出 | `util/CsvExporter.kt` | `export()` |
| 连续定位 | `location/LocationTracker.kt` | `start()` / `stop()` / `snapshot()` |
| 查询 VM | `ui/query/QueryViewModel.kt` | `query()` |
| 表单 VM | `ui/form/FormViewModel.kt` | `addPhoto()` / `save()` |
| 轨迹 VM | `ui/track/TrackViewModel.kt` | `start()` / `stop()` / `save()` |
| 后端 | `backend/.../Application.kt` | `module()` |
| 网络安全 | `res/xml/network_security_config.xml` | 明文白名单 |

## 四、给申倩的 UI 接口契约（她按这个写 Screen）

- `QueryScreen`：拿 `hiltViewModel<QueryViewModel>()`，收集 `state`，调 `query(room)`；
  列表项点击 `navController.navigate("form/${device.id}")`。
- `FormScreen`：`FormViewModel(deviceId from SavedStateHandle)`；收集 `device` / `photos` / `saved`；
  拍照选图后调 `addPhoto(path)`（返回 false 表示超过 3 张）；备注输入后调 `save(note)`。
- `HistoryScreen` / `DetailScreen`：`InspectionRepository.allRecords()` / `detail(id)`。
- `TrackScreen`：`TrackViewModel`；授权成功后调 `start()` / `stop()` / `save()`；
  地图画 `points`（已是 GCJ-02，可直接画高德）；导出调 `CsvExporter.export(context, points)`。
- 主题：`MaterialTheme` 用 `primary=#2563EB`、`secondary=#0F9B78`（见方案文档），字体 Material 3 默认。

## 五、待补（需你的真实信息）
- `local.properties` 放高德 Key（不要提交）。
- `network_security_config.xml` 的 `192.168.1.23` 换成真机调试时电脑 IP。
- 报告里的 commit 短哈希（a1f3/b7c2/c9e4 是占位）。
