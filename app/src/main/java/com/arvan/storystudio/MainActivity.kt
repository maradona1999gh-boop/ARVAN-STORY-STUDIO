package com.arvan.storystudio

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArvanTheme { StoryStudioApp() } }
    }
}

private val navy = Color(0xFF080B1B)
private val panel = Color(0xFF171B36)
private val purple = Color(0xFFB7A0FF)
private val cyan = Color(0xFF55D8F2)

@Composable
private fun ArvanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = purple, secondary = cyan, background = navy, surface = panel,
            onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun StoryStudioApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("arvan_story_project", 0) }
    var text by rememberSaveable { mutableStateOf(prefs.getString("text", "ایده‌ات را به یک استوری جذاب تبدیل کن") ?: "") }
    var startColor by rememberSaveable { mutableIntStateOf(prefs.getInt("start", 0xFF30246B.toInt())) }
    var endColor by rememberSaveable { mutableIntStateOf(prefs.getInt("end", 0xFF102E50.toInt())) }
    var textColor by rememberSaveable { mutableIntStateOf(prefs.getInt("textColor", -1)) }
    var textSize by rememberSaveable { mutableFloatStateOf(prefs.getFloat("textSize", 68f)) }
    var fontStyle by rememberSaveable { mutableStateOf(prefs.getString("font", "Bold") ?: "Bold") }
    var alignment by rememberSaveable { mutableStateOf(prefs.getString("alignment", "وسط") ?: "وسط") }
    var shadow by rememberSaveable { mutableStateOf(prefs.getBoolean("shadow", true)) }
    var outline by rememberSaveable { mutableStateOf(prefs.getBoolean("outline", false)) }
    var selectedPreset by rememberSaveable { mutableIntStateOf(0) }
    var importedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var status by remember { mutableStateOf("همه ابزارها روی دستگاه اجرا می‌شوند؛ بدون اینترنت.") }
    var activeTab by rememberSaveable { mutableStateOf("طراحی") }
    var exportFormat by remember { mutableStateOf("image/png") }
    val preset = StoryPreset.presets[selectedPreset]

    LaunchedEffect(text, startColor, endColor, textColor, textSize, fontStyle, alignment, shadow, outline, selectedPreset) {
        prefs.edit().putString("text", text).putInt("start", startColor).putInt("end", endColor)
            .putInt("textColor", textColor).putFloat("textSize", textSize).putString("font", fontStyle)
            .putString("alignment", alignment).putBoolean("shadow", shadow).putBoolean("outline", outline).apply()
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch {
            importedBitmap = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it) }
            }
            status = if (importedBitmap != null) "تصویر پس‌زمینه اضافه شد." else "خواندن تصویر ناموفق بود."
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) scope.launch {
            status = "در حال آماده‌سازی خروجی..."
            val bitmap = withContext(Dispatchers.Default) {
                StoryRenderer.render(
                    preset.width, preset.height, text, startColor, endColor, textColor,
                    textSize * preset.width / 420f, fontStyle, alignment, shadow, outline, importedBitmap
                )
            }
            val success = withContext(Dispatchers.IO) {
                try {
                    val stream = context.contentResolver.openOutputStream(uri)
                    if (stream == null) false else stream.use {
                        val format = if (exportFormat == "image/jpeg") Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
                        bitmap.compress(format, 95, it)
                    }
                } catch (_: Exception) { false }
                finally { bitmap.recycle() }
            }
            status = if (success) "خروجی با موفقیت ذخیره شد." else "ذخیره خروجی انجام نشد."
        }
    }

    Scaffold(
        containerColor = navy,
        topBar = {
            Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF21184E), Color(0xFF101D3A)))).padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text("ARVAN", color = purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                Text("STORY STUDIO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("استودیو طراحی استوری آفلاین", color = Color(0xFFCAC6E4), fontSize = 12.sp)
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF11152B)) {
                listOf("طراحی", "راهنما").forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab, onClick = { activeTab = tab },
                        icon = { Text(if (tab == "طراحی") "✦" else "؟", fontSize = 18.sp) },
                        label = { Text(tab) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = purple, selectedTextColor = purple, indicatorColor = Color(0xFF30265C))
                    )
                }
            }
        }
    ) { padding ->
        if (activeTab == "راهنما") {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("راهنمای نسخه اول", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                InfoCard("۱. متن", "متن فارسی یا انگلیسی را وارد کن؛ چینش راست‌به‌چپ و چندخطی پشتیبانی می‌شود.")
                InfoCard("۲. ظاهر", "فونت پایه، اندازه، رنگ متن، سایه، دورخط و پس‌زمینه گرادیانی را تنظیم کن.")
                InfoCard("۳. تصویر", "از گالری یک تصویر برای پس‌زمینه انتخاب کن.")
                InfoCard("۴. خروجی", "ابعاد استوری، پست عمودی یا مربع را انتخاب و فایل PNG یا JPEG ذخیره کن.")
                InfoCard("حریم خصوصی", "این نسخه درخواست مجوز اینترنت نمی‌کند و تنظیمات را به‌صورت محلی روی دستگاه نگه می‌دارد.")
                InfoCard("محدودیت نسخه", "قالب‌های لایه‌باز، استیکرها، چندلایه‌سازی آزاد، فونت‌های قابل نصب و انیمیشن هنوز در این نسخه پیاده‌سازی نشده‌اند.")
            }
        } else {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                StoryPreview(text, startColor, endColor, textColor, textSize, fontStyle, alignment, importedBitmap, preset.width.toFloat() / preset.height)
                Text("اندازه بوم", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoryPreset.presets.forEachIndexed { index, item ->
                        FilterChip(selected = selectedPreset == index, onClick = { selectedPreset = index }, label = { Text(item.title) })
                    }
                }
                SectionCard("متن طراحی") {
                    OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, label = { Text("متن استوری") }, placeholder = { Text("متن خودت را بنویس...") }, shape = RoundedCornerShape(16.dp))
                    Text("اندازه متن: ${textSize.toInt()}", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 28f..100f)
                    Text("سبک فونت", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Bold", "Serif", "Monospace").forEach { style ->
                            FilterChip(selected = fontStyle == style, onClick = { fontStyle = style }, label = { Text(when(style) { "Bold" -> "ضخیم"; "Serif" -> "سریف"; else -> "تک‌فاصله" }) })
                        }
                    }
                    Text("تراز متن", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("راست", "وسط", "چپ").forEach { value -> FilterChip(selected = alignment == value, onClick = { alignment = value }, label = { Text(value) }) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = shadow, onCheckedChange = { shadow = it }); Text("سایه", color = Color.White)
                        Spacer(Modifier.width(18.dp))
                        Checkbox(checked = outline, onCheckedChange = { outline = it }); Text("دورخط", color = Color.White)
                    }
                }
                SectionCard("رنگ‌ها و پس‌زمینه") {
                    Text("رنگ متن", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(textColor) { textColor = it }
                    Text("رنگ اول گرادیانت", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(startColor) { startColor = it }
                    Text("رنگ دوم گرادیانت", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(endColor) { endColor = it }
                    OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (importedBitmap == null) "انتخاب تصویر پس‌زمینه از گالری" else "تغییر تصویر پس‌زمینه")
                    }
                    if (importedBitmap != null) TextButton(onClick = { importedBitmap = null }) { Text("حذف تصویر پس‌زمینه") }
                }
                SectionCard("ذخیره خروجی") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { exportFormat = "image/png"; exportLauncher.launch("arvan-story.png") }, modifier = Modifier.weight(1f)) { Text("ذخیره PNG") }
                        OutlinedButton(onClick = { exportFormat = "image/jpeg"; exportLauncher.launch("arvan-story.jpg") }, modifier = Modifier.weight(1f)) { Text("ذخیره JPEG") }
                    }
                    Text("ابعاد خروجی: ${preset.width} × ${preset.height}", color = Color(0xFFB9B4D3), fontSize = 12.sp)
                }
                Text(status, color = cyan, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StoryPreview(text: String, startColor: Int, endColor: Int, textColor: Int, textSize: Float, fontStyle: String, alignment: String, bitmap: Bitmap?, aspect: Float) {
    Box(Modifier.fillMaxWidth().aspectRatio(aspect).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(startColor), Color(endColor)))).border(1.dp, Color(0xFF6D5EAA), RoundedCornerShape(22.dp)).padding(18.dp), contentAlignment = Alignment.Center) {
        if (bitmap != null) Image(bitmap.asImageBitmap(), "پس‌زمینه انتخاب‌شده", Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Text(
            text = text.ifBlank { "متن استوری شما" }, color = Color(textColor), fontSize = (textSize / 3.2f).sp,
            fontWeight = if (fontStyle == "Bold") FontWeight.Bold else FontWeight.Normal,
            fontFamily = when(fontStyle) { "Serif" -> androidx.compose.ui.text.font.FontFamily.Serif; "Monospace" -> androidx.compose.ui.text.font.FontFamily.Monospace; else -> androidx.compose.ui.text.font.FontFamily.SansSerif },
            textAlign = when(alignment) { "چپ" -> TextAlign.Start; "راست" -> TextAlign.End; else -> TextAlign.Center },
            modifier = Modifier.fillMaxWidth(), lineHeight = (textSize / 2.5f).sp
        )
    }
}

@Composable
private fun ColorPalette(selected: Int, onSelect: (Int) -> Unit) {
    val colors = listOf(0xFFFFFFFF.toInt(), 0xFF111111.toInt(), 0xFFFFD166.toInt(), 0xFFFF6B8A.toInt(), 0xFFB7A0FF.toInt(), 0xFF55D8F2.toInt(), 0xFF80ED99.toInt(), 0xFFFF9F1C.toInt(), 0xFFEA526F.toInt())
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { color ->
            Box(Modifier.size(28.dp).clip(CircleShape).background(Color(color)).border(if (selected == color) 3.dp else 1.dp, if (selected == color) purple else Color(0xFF77738E), CircleShape).clickable { onSelect(color) })
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(panel).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        content()
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    SectionCard(title) { Text(description, color = Color(0xFFD0CDE3), fontSize = 13.sp, lineHeight = 20.sp) }
}
