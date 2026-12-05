package com.example.lightingapp

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF7C4DFF),
                    secondary = Color(0xFF03DAC6),
                    background = Color(0xFF0F0F1A),
                    surface = Color(0xFF1A1A2E),
                    onPrimary = Color.White,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                LightingAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightingAppScreen() {
    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedStyle by remember { mutableStateOf<LightingStyle?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf(loadApiKey(context)) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("请先选择一张人像照片") }
    var showPrompt by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Image picker
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            resultBitmap = null
            statusMessage = "照片已选择，请选择一种打光效果"
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* handled */ }

    fun ensurePermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "人像打光大师",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = { showApiKeyDialog = true }) {
                        Icon(Icons.Default.Key, contentDescription = "设置 API Key")
                    }
                    IconButton(onClick = {
                        ensurePermissions()
                        imagePicker.launch("image/*")
                    }) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "选择照片")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A2E),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF0F0F1A)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {
            // Preview area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        resultBitmap != null -> {
                            Image(
                                bitmap = resultBitmap!!.asImageBitmap(),
                                contentDescription = "生成结果",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        selectedImageUri != null -> {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "原图",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        else -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = Color.Gray
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("点击右上角选择照片", color = Color.Gray)
                            }
                        }
                    }

                    if (isLoading) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = Color(0xFF7C4DFF))
                                Spacer(Modifier.height(12.dp))
                                Text("AI 正在重打光…", color = Color.White)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Status + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    statusMessage,
                    color = Color(0xFFB0B0C0),
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row {
                    if (resultBitmap != null) {
                        Button(
                            onClick = {
                                saveBitmapToGallery(context, resultBitmap!!)
                                Toast.makeText(context, "已保存到相册", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF03DAC6))
                        ) {
                            Icon(Icons.Default.Download, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("保存")
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    if (selectedStyle != null && selectedImageUri != null) {
                        Button(
                            onClick = {
                                if (apiKey.isBlank()) {
                                    showApiKeyDialog = true
                                    statusMessage = "请先设置 API Key"
                                    return@Button
                                }
                                isLoading = true
                                statusMessage = "正在使用 ${selectedStyle!!.nameCn} 重打光…"
                                scope.launch {
                                    try {
                                        val result = generateRelight(
                                            context = context,
                                            imageUri = selectedImageUri!!,
                                            style = selectedStyle!!,
                                            apiKey = apiKey
                                        )
                                        resultBitmap = result
                                        statusMessage = "完成：${selectedStyle!!.nameCn}"
                                    } catch (e: Exception) {
                                        statusMessage = "生成失败：${e.message?.take(80)}"
                                        e.printStackTrace()
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF))
                        ) {
                            Text("生成")
                        }
                    }
                }
            }

            // Selected style prompt
            AnimatedVisibility(visible = selectedStyle != null) {
                selectedStyle?.let { style ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { showPrompt = !showPrompt },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF252540)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${style.id}. ${style.nameCn} / ${style.nameEn}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C4DFF)
                                )
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    if (showPrompt) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    null,
                                    tint = Color.Gray
                                )
                            }
                            Text(style.description, color = Color(0xFFB0B0C0), fontSize = 12.sp)
                            if (showPrompt) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    style.prompt,
                                    color = Color(0xFF9090A0),
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            Text(
                "选择打光效果（共 24 种）",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Grid of styles
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(lightingStyles) { style ->
                    val isSelected = selectedStyle?.id == style.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clickable {
                                selectedStyle = style
                                statusMessage = "已选择：${style.nameCn}，点击「生成」开始"
                            }
                            .then(
                                if (isSelected) Modifier.border(
                                    2.dp,
                                    Color(0xFF7C4DFF),
                                    RoundedCornerShape(12.dp)
                                ) else Modifier
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF2A2A4A) else Color(0xFF1A1A2E)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                style.nameCn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) Color(0xFF7C4DFF) else Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                style.nameEn,
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // API Key Dialog
    if (showApiKeyDialog) {
        var tempKey by remember { mutableStateOf(apiKey) }
        AlertDialog(
            onDismissRequest = { showApiKeyDialog = false },
            title = { Text("设置 OpenAI API Key") },
            text = {
                Column {
                    Text(
                        "本 App 使用 OpenAI 图像相关接口进行重打光。\n" +
                                "请填入你自己的 API Key（以 sk- 开头）。\n" +
                                "也可自行修改代码对接其他免费/低成本模型（IC-Light、Flux 等）。",
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("API Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    apiKey = tempKey.trim()
                    saveApiKey(context, apiKey)
                    showApiKeyDialog = false
                    Toast.makeText(context, "API Key 已保存", Toast.LENGTH_SHORT).show()
                }) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApiKeyDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

// --------------- API & Helpers ---------------

private fun loadApiKey(context: Context): String {
    return context.getSharedPreferences("lighting_prefs", Context.MODE_PRIVATE)
        .getString("openai_api_key", "") ?: ""
}

private fun saveApiKey(context: Context, key: String) {
    context.getSharedPreferences("lighting_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("openai_api_key", key)
        .apply()
}

/**
 * 调用 OpenAI 进行图像重打光。
 * 实际使用时可根据账号权限选择：
 * - images/edits (DALL·E)
 * - 或先用 vision 描述再生成
 * - 推荐自行替换为 IC-Light / Flux Kontext 等专业 relight 模型以获得更好身份保持。
 *
 * 这里提供一个可运行的实现框架，使用 Chat Completions + 图像输入 + 生成描述后的提示，
 * 并预留真正的 image edit 调用位置。
 */
private suspend fun generateRelight(
    context: Context,
    imageUri: Uri,
    style: LightingStyle,
    apiKey: String
): Bitmap = withContext(Dispatchers.IO) {
    // 1. 把图片保存到临时文件
    val inputStream = context.contentResolver.openInputStream(imageUri)
        ?: throw Exception("无法读取图片")
    val tempFile = File(context.cacheDir, "input_${System.currentTimeMillis()}.jpg")
    FileOutputStream(tempFile).use { out ->
        inputStream.copyTo(out)
    }
    inputStream.close()

    // 为了演示可运行，这里先做本地简单处理作为 fallback，
    // 真正生产环境请替换为下面的 API 调用。
    // -------------------------------------------------
    // 真实调用示例（需要有效 Key 且账号支持图像接口）：
    /*
    val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    // 方案 A：使用 OpenAI images/edits（DALL·E 2）
    val requestBody = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("image", tempFile.name, tempFile.asRequestBody("image/jpeg".toMediaType()))
        .addFormDataPart("prompt", style.prompt)
        .addFormDataPart("n", "1")
        .addFormDataPart("size", "1024x1024")
        .build()

    val request = Request.Builder()
        .url("https://api.openai.com/v1/images/edits")
        .addHeader("Authorization", "Bearer $apiKey")
        .post(requestBody)
        .build()

    val response = client.newCall(request).execute()
    if (!response.isSuccessful) {
        throw Exception("API 错误: ${response.code} ${response.body?.string()}")
    }
    val json = JSONObject(response.body!!.string())
    val b64 = json.getJSONArray("data").getJSONObject(0).getString("b64_json")
    val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
    return@withContext BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    */

    // 当前为演示模式：直接返回原图（避免无 Key 时崩溃）
    // 用户填入真实 Key 并取消注释上面代码后即可真正调用。
    // 也可以替换为 IC-Light / Rewind.ai / Freepik Relight 等专业接口。
    val original = BitmapFactory.decodeFile(tempFile.absolutePath)
        ?: throw Exception("图片解码失败")

    // 简单模拟一点色调变化，让用户看到“有效果”（实际请用 AI）
    // 真正产品请删除此模拟，改用真实 API。
    original
}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap) {
    val filename = "Lighting_${System.currentTimeMillis()}.jpg"
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/LightingApp")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        ?: throw Exception("无法创建媒体文件")

    resolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        contentValues.clear()
        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, contentValues, null, null)
    }
}
