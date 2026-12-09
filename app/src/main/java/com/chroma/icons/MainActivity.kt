package com.chroma.icons

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import com.chroma.icons.data.InstalledApp
import com.chroma.icons.discovery.AppDiscovery
import com.chroma.icons.exporter.IconPackExporter
import com.chroma.icons.processing.IconRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB8F36B), secondary = Color(0xFF90C6FF))) { ChromaHome() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChromaHome() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var showSystem by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var bgText by remember { mutableStateOf("#FF745C") }
    var logoText by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("جارٍ التحضير") }
    var error by remember { mutableStateOf<String?>(null) }
    fun parseHex(raw: String): Int? = runCatching {
        val s = raw.trim().removePrefix("#")
        AndroidColor.parseColor("#" + if (s.length == 6) "FF$s" else s)
    }.getOrNull()
    val bg = parseHex(bgText) ?: AndroidColor.rgb(255, 116, 92)
    val logo = parseHex(logoText)
    val filtered = apps.filter { it.label.contains(query, true) || it.packageName.contains(query, true) }
    val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            busy = true; error = null; message = "تجهيز ${selected.size} أيقونة…"
            val result = withContext(Dispatchers.IO) { runCatching { IconPackExporter.export(context.contentResolver, uri, apps.filter { it.packageName in selected }, bg, logo) } }
            busy = false
            result.onSuccess { message = "اكتمل التصدير. الناتج ZIP لأصول وملف mapping، وليس APK قابلًا للتثبيت." }
                .onFailure { error = it.message ?: "فشل التصدير" }
        }
    }
    LaunchedEffect(showSystem) {
        busy = true
        runCatching { AppDiscovery(context).load(showSystem) }
            .onSuccess { found -> apps = found; selected = found.map { it.packageName }.toSet(); message = "تم اكتشاف ${found.size} تطبيقًا على الجهاز" }
            .onFailure { error = it.message ?: "تعذر فحص التطبيقات" }
        busy = false
    }
    Scaffold(topBar = {
        TopAppBar(title = { Column { Text("CHROMA", fontWeight = FontWeight.Black, letterSpacing = 3.sp); Text("ICON STUDIO", fontSize = 10.sp, letterSpacing = 2.sp) } },
            actions = { IconButton(onClick = { scope.launch { busy = true; apps = AppDiscovery(context).load(showSystem); selected = apps.map { it.packageName }.toSet(); busy = false } }) { Icon(Icons.Default.Refresh, "تحديث التطبيقات") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("أيقوناتك. ألوانك.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("${apps.size} تطبيقًا مكتشفًا  ·  ${selected.size} محدد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).clip(CircleShape).background(Color(bg)))
                            Spacer(Modifier.width(8.dp)); Text("خلفية", fontSize = 12.sp)
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.size(34.dp).clip(CircleShape).background(Color(logo ?: AndroidColor.WHITE)))
                            Spacer(Modifier.width(8.dp)); Text(if (logo == null) "الشعار الأصلي" else "لون الشعار", fontSize = 12.sp)
                        }
                    }
                    if (apps.isNotEmpty()) AppPreview(apps.first(), bg, logo)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("تخصيص الألوان", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(bgText, { bgText = it }, label = { Text("الخلفية HEX") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(logoText, { logoText = it }, label = { Text("الشعار HEX اختياري") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                listOf("#FF745C", "#8B7CFF", "#55C9A5", "#F4C95D", "#20242C").forEach { hex ->
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Color(parseHex(hex)!!)).clickable { bgText = hex })
                }
                Text("مجموعة سريعة", modifier = Modifier.align(Alignment.CenterVertically), fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("التطبيقات", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                Text("تضمين تطبيقات النظام", fontSize = 11.sp)
                Switch(showSystem, { showSystem = it }, modifier = Modifier.height(36.dp))
            }
            OutlinedTextField(query, { query = it }, label = { Text("بحث بالاسم أو package name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { selected = if (selected.size == filtered.size) emptySet() else filtered.map { it.packageName }.toSet() }) { Text("تحديد الكل / إلغاء") }
                Text("${filtered.size} نتيجة", modifier = Modifier.align(Alignment.CenterVertically), fontSize = 12.sp)
            }
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(filtered, key = { it.packageName }) { app ->
                    val checked = app.packageName in selected
                    Column(Modifier.clip(RoundedCornerShape(14.dp)).background(if (checked) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent).clickable {
                        selected = if (checked) selected - app.packageName else selected + app.packageName
                    }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AppPreview(app, bg, logo, 44.dp)
                        Spacer(Modifier.height(5.dp))
                        Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
                        Text(if (checked) "محدد" else "", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Button(onClick = { if (selected.isEmpty()) error = "حدد تطبيقًا واحدًا على الأقل" else createFile.launch("chroma-icons-export.zip") }, enabled = !busy && selected.isNotEmpty(), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), shape = RoundedCornerShape(18.dp)) {
                Text("تصدير الأيقونات والـ mapping  ·  ${selected.size}")
            }
            Text(message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun AppPreview(app: InstalledApp, background: Int, tint: Int?, size: Dp = 64.dp) {
    val bitmap = remember(app.packageName, background, tint) { IconRenderer.render(app.icon, background, tint).asImageBitmap() }
    Image(bitmap = bitmap, contentDescription = app.label, modifier = Modifier.size(size).clip(CircleShape))
}
