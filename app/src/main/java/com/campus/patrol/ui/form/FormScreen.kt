package com.campus.patrol.ui.form

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.campus.patrol.model.Device
import com.campus.patrol.model.Photo
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.StatusChip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** 拍照 + 相册合计最多 3 张 */
private const val MAX_PHOTOS = 3
private const val NOTE_MAX_LENGTH = 200

/**
 * 巡检表单页：显示设备信息 → 填写备注 → 拍照或从相册选图（最多 3 张）→ 保存到本地数据库。
 * 由设备查询页携带设备 ID 跳转进入。
 */
@Composable
fun FormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit = {},
    viewModel: FormViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val device by viewModel.device.collectAsStateWithLifecycle()
    val deviceLoading by viewModel.deviceLoading.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val inspector by viewModel.inspector.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()

    var note by rememberSaveable { mutableStateOf("") }
    var importing by remember { mutableStateOf(false) }
    var pendingCapturePath by rememberSaveable { mutableStateOf<String?>(null) }

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun addPhoto(path: String) {
        if (!viewModel.addPhoto(path)) {
            File(path).delete()
            showMessage("最多只能添加 $MAX_PHOTOS 张照片")
        }
    }

    // 拍照：相机把照片写入缓存目录的临时文件，成功后再转入 App 内部存储
    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val temp = pendingCapturePath?.let(::File)
        pendingCapturePath = null
        if (ok && temp != null && temp.exists()) {
            scope.launch {
                val stored = withContext(Dispatchers.IO) { moveToPhotoStore(context, temp) }
                if (stored != null) addPhoto(stored) else showMessage("照片保存失败，请重试")
            }
        } else {
            temp?.delete()
        }
    }

    fun startCapture() {
        val target = runCatching { newCaptureTarget(context) }.getOrNull()
        if (target == null) {
            showMessage("无法创建照片文件")
            return
        }
        pendingCapturePath = target.second.absolutePath
        try {
            takePictureLauncher.launch(target.first)
        } catch (e: ActivityNotFoundException) {
            pendingCapturePath = null
            target.second.delete()
            showMessage("没有找到可用的相机应用")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCapture() else showMessage("未获得相机权限，无法拍照")
    }

    // 相册：系统相册选择器返回的是内容地址，复制一份到 App 内部存储后再保存路径
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            importing = true
            val path = withContext(Dispatchers.IO) { importImage(context, uri) }
            importing = false
            if (path != null) addPhoto(path) else showMessage("图片导入失败，请换一张试试")
        }
    }

    fun onTakePhoto() {
        // 打开相机 / 相册前收起键盘，避免返回后输入法再次弹出挡住按钮
        focusManager.clearFocus()
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun onPickImage() {
        focusManager.clearFocus()
        pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun onRemovePhoto(photo: Photo) {
        viewModel.removePhoto(photo)
        File(photo.path).delete()
    }

    // 保存成功后返回上一页（设备查询页）
    LaunchedEffect(saved) {
        if (saved) onSaved()
    }

    val ready = device != null && !deviceLoading

    PatrolScaffold(title = "巡检表单", onBack = onBack, snackbarHostState = snackbarHostState) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            DeviceSection(device = device, loading = deviceLoading)

            Spacer(modifier = Modifier.height(20.dp))
            InspectorRow(inspector = inspector)

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "巡检备注",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= NOTE_MAX_LENGTH) note = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("记录设备运行情况、异常现象或处理结果") },
                minLines = 3,
                maxLines = 6,
                supportingText = { Text("${note.length}/$NOTE_MAX_LENGTH") },
            )

            Spacer(modifier = Modifier.height(20.dp))
            PhotoSection(
                photos = photos,
                importing = importing,
                enabled = ready,
                onTakePhoto = ::onTakePhoto,
                onPickImage = ::onPickImage,
                onRemove = ::onRemovePhoto,
            )

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    when {
                        inspector.isBlank() -> showMessage("请先到「设置」页填写巡检人姓名")
                        note.isBlank() -> showMessage("请填写巡检备注，说明设备运行情况")
                        else -> viewModel.save(note.trim())
                    }
                },
                enabled = ready && !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(
                    text = if (saving) "保存中…" else "保存巡检记录",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** 设备信息卡片：加载中 / 加载成功 / 加载失败三种展示 */
@Composable
private fun DeviceSection(device: Device?, loading: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        when {
            loading -> Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "正在获取设备信息…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            device != null -> Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Devices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = device.name, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${device.room} · ${device.location} · ${device.type}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(text = device.status, ok = device.status == "正常")
            }

            else -> Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = "未能获取设备信息", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "请确认后端服务已启动，然后返回查询页重新进入。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectorRow(inspector: String) {
    val notSet = inspector.isBlank()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = "巡检人", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            text = if (notSet) "未设置" else inspector,
            style = MaterialTheme.typography.bodyLarge,
            color = if (notSet) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
    if (notSet) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "可在「设置」页填写姓名后，保存的记录会自动带上巡检人",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PhotoSection(
    photos: List<Photo>,
    importing: Boolean,
    enabled: Boolean,
    onTakePhoto: () -> Unit,
    onPickImage: () -> Unit,
    onRemove: (Photo) -> Unit,
) {
    val full = photos.size >= MAX_PHOTOS
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "现场照片",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${photos.size}/$MAX_PHOTOS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onTakePhoto,
            enabled = enabled && !full && !importing,
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(imageVector = Icons.Outlined.PhotoCamera, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "拍照")
        }
        OutlinedButton(
            onClick = onPickImage,
            enabled = enabled && !full && !importing,
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(imageVector = Icons.Outlined.PhotoLibrary, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "相册")
        }
        if (importing) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp))
        }
    }

    if (photos.isEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "支持拍照或从相册选择，最多 $MAX_PHOTOS 张",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            photos.forEach { photo ->
                PhotoThumbnail(photo = photo, onRemove = { onRemove(photo) })
            }
        }
    }
}

@Composable
private fun PhotoThumbnail(photo: Photo, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(96.dp)) {
        AsyncImage(
            model = File(photo.path),
            contentDescription = "现场照片",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp)),
        )
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp),
        ) {
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "删除这张照片",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/** 拍照目标文件放在缓存目录的 photos/ 下（FileProvider 已登记该目录） */
private fun newCaptureTarget(context: Context): Pair<Uri, File> {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(dir, "img_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    return uri to file
}

/** 把拍照得到的临时文件转入 App 内部照片目录，返回绝对路径；失败返回 null */
private fun moveToPhotoStore(context: Context, temp: File): String? = runCatching {
    val target = File(photoDir(context), temp.name)
    if (temp.renameTo(target) || temp.copyTo(target, overwrite = true).let { temp.delete(); true }) {
        target.absolutePath
    } else {
        null
    }
}.getOrNull()

/** 把相册返回的图片复制到 App 内部照片目录，返回绝对路径；失败返回 null */
private fun importImage(context: Context, uri: Uri): String? = runCatching {
    val ext = when (context.contentResolver.getType(uri)) {
        "image/png" -> "png"
        "image/gif" -> "gif"
        "image/webp" -> "webp"
        else -> "jpg"
    }
    val target = File(photoDir(context), "img_${System.currentTimeMillis()}.$ext")
    context.contentResolver.openInputStream(uri).use { input ->
        FileOutputStream(target).use { output -> input?.copyTo(output) }
    }
    if (target.length() > 0) target.absolutePath else { target.delete(); null }
}.getOrNull()

private fun photoDir(context: Context): File = File(context.filesDir, "photos").apply { mkdirs() }
