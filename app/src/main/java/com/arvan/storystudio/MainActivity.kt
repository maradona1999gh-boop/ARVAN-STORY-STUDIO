package com.arvan.storystudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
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
    var frameColor by rememberSaveable { mutableIntStateOf(prefs.getInt("frameColor", 0xFFB7A0FF.toInt())) }
    var textSize by rememberSaveable { mutableFloatStateOf(prefs.getFloat("textSize", 68f)) }
    var framePadding by rememberSaveable { mutableFloatStateOf(prefs.getFloat("framePadding", 18f)) }
    var fontId by rememberSaveable { mutableStateOf(prefs.getString("fontId", "vazirmatn") ?: "vazirmatn") }
    var alignment by rememberSaveable { mutableStateOf(prefs.getString("alignment", "راست") ?: "راست") }
    var frameStyle by rememberSaveable { mutableStateOf(prefs.getString("frameStyle", "soft") ?: "soft") }
    var shadow by rememberSaveable { mutableStateOf(prefs.getBoolean("shadow", true)) }
    var outline by rememberSaveable { mutableStateOf(prefs.getBoolean("outline", false)) }
    var selectedPreset by rememberSaveable { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("طراحی متن به‌صورت کاملاً آفلاین انجام می‌شود.") }
    var activeTab by rememberSaveable { mutableStateOf("طراحی") }
    var exportFormat by remember { mutableStateOf("image/png") }
    var fontSearch by rememberSaveable { mutableStateOf("") }
    var showFavoritesOnly by rememberSaveable { mutableStateOf(false) }
    val favorites = remember { mutableStateListOf<String>().apply {
        prefs.getStringSet("favoriteFonts", emptySet())?.let { addAll(it) }
    } }
    val preset = StoryPreset.presets[selectedPreset]
    val selectedFont = FontCatalog.options.firstOrNull { it.id == fontId } ?: FontCatalog.options.first()
    val visibleFonts = FontCatalog.options.filter {
        (!showFavoritesOnly || favorites.contains(it.id)) &&
            (fontSearch.isBlank() || it.name.contains(fontSearch, true) || it.nameFa.contains(fontSearch))
    }

    LaunchedEffect(text, startColor, endColor, textColor, frameColor, textSize, framePadding, fontId, alignment, frameStyle, shadow, outline, selectedPreset, favorites.toList()) {
        prefs.edit()
            .putString("text", text).putInt("start", startColor).putInt("end", endColor)
            .putInt("textColor", textColor).putInt("frameColor", frameColor)
            .putFloat("textSize", textSize).putFloat("framePadding", framePadding)
            .putString("fontId", fontId).putString("alignment", alignment)
            .putString("frameStyle", frameStyle).putBoolean("shadow", shadow)
            .putBoolean("outline", outline).putStringSet("favoriteFonts", favorites.toSet()).apply()
    }

    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument(exportFormat)
    ) { uri ->
        if (uri != null) scope.launch {
            status = "در حال آماده‌سازی خروجی..."
            val typeface = ResourcesCompat.getFont(context, selectedFont.resourceId)
            val bitmap = withContext(Dispatchers.Default) {
                StoryRenderer.render(
                    preset.width, preset.height, text, startColor, endColor, textColor,
                    textSize * preset.width / 1344f, typeface, alignment, shadow, outline,
                    frameStyle, frameColor, framePadding * preset.width / 420f
                )
            }
            val success = withContext(Dispatchers.IO) {
                try {
                    val stream = context.contentResolver.openOutputStream(uri)
                    if (stream == null) false else stream.use {
                        val format = if (exportFormat == "image/jpeg") android.graphics.Bitmap.CompressFormat.JPEG else android.graphics.Bitmap.CompressFormat.PNG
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
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF21184E), Color(0xFF101D3A))))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text("ARVAN", color = purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                Text("STORY STUDIO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("استودیوی تخصصی تایپوگرافی فارسی", color = Color(0xFFCAC6E4), fontSize = 12.sp)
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
                Text("راهنمای استودیو", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                InfoCard("۱. متن", "متن فارسی، عربی یا انگلیسی را وارد کن. موتور خروجی از چیدمان راست‌به‌چپ و چندخطی پشتیبانی می‌کند.")
                InfoCard("۲. فونت‌ها", "کتابخانه نسخه جدید شامل ۲۵ خانواده فونت فارسی و عربیِ متن‌باز است که داخل بسته برنامه قرار می‌گیرند و پس از نصب بدون اینترنت کار می‌کنند.")
                InfoCard("۳. کادرهای متن", "از میان کادرهای ساده، گرد، کپسولی، خطی، دوخط، برچسبی، برشی و نئونی انتخاب کن.")
                InfoCard("۴. خروجی", "استوری، پست عمودی یا مربع را با فرمت PNG یا JPEG ذخیره کن.")
                InfoCard("حریم خصوصی", "برنامه برای طراحی و خروجی به اینترنت، حساب کاربری یا فضای ابری نیاز ندارد.")
                InfoCard("تمرکز محصول", "افزودن و ویرایش عکس از گالری عمداً از این نسخه حذف شده است. این برنامه روی طراحی متن و تایپوگرافی تمرکز دارد.")
            }
        } else {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                StoryPreview(
                    text, startColor, endColor, textColor, textSize, selectedFont.fontFamily,
                    alignment, frameStyle, frameColor, framePadding, preset.width.toFloat() / preset.height
                )
                Text("اندازه بوم", color = Color.White, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoryPreset.presets.forEachIndexed { index, item ->
                        FilterChip(selected = selectedPreset == index, onClick = { selectedPreset = index }, label = { Text(item.title) })
                    }
                }
                SectionCard("متن طراحی") {
                    OutlinedTextField(
                        value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth(),
                        minLines = 2, label = { Text("متن استوری") },
                        placeholder = { Text("متن خودت را بنویس...") }, shape = RoundedCornerShape(16.dp)
                    )
                    Text("اندازه متن: ${textSize.toInt()}", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 28f..112f)
                    Text("تراز متن", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("راست", "وسط", "چپ").forEach { value ->
                            FilterChip(selected = alignment == value, onClick = { alignment = value }, label = { Text(value) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = shadow, onCheckedChange = { shadow = it }); Text("سایه", color = Color.White)
                        Spacer(Modifier.width(18.dp))
                        Checkbox(checked = outline, onCheckedChange = { outline = it }); Text("دورخط حروف", color = Color.White)
                    }
                }
                SectionCard("کتابخانه فونت‌ها · ${FontCatalog.options.size} خانواده") {
                    OutlinedTextField(
                        value = fontSearch, onValueChange = { fontSearch = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("جست‌وجوی نام فونت") }, shape = RoundedCornerShape(14.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = !showFavoritesOnly, onClick = { showFavoritesOnly = false }, label = { Text("همه فونت‌ها") })
                        Spacer(Modifier.width(8.dp))
                        FilterChip(selected = showFavoritesOnly, onClick = { showFavoritesOnly = true }, label = { Text("★ علاقه‌مندی‌ها") })
                    }
                    Text("فونت انتخاب‌شده: ${selectedFont.nameFa}", color = cyan, fontWeight = FontWeight.Bold)
                    visibleFonts.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (fontId == option.id) Color(0xFF30265C) else Color(0xFF10152B))
                                .border(if (fontId == option.id) 1.dp else 0.5.dp, if (fontId == option.id) purple else Color(0xFF343956), RoundedCornerShape(14.dp))
                                .clickable { fontId = option.id }.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(option.nameFa, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                Text(option.name, color = Color(0xFFAAA6C5), fontSize = 10.sp)
                            }
                            Text("نمونه فارسی", fontFamily = option.fontFamily, color = Color.White, fontSize = 18.sp)
                            TextButton(onClick = {
                                if (favorites.contains(option.id)) favorites.remove(option.id) else favorites.add(option.id)
                            }) { Text(if (favorites.contains(option.id)) "★" else "☆", color = purple, fontSize = 20.sp) }
                        }
                    }
                    if (visibleFonts.isEmpty()) Text("فونتی با این جست‌وجو پیدا نشد.", color = Color(0xFFD4D0E8))
                }
                SectionCard("کادرهای فانتزی متن") {
                    Text("سبک کادر را انتخاب کن", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    FontCatalog.frameStyles.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { item ->
                                FilterChip(
                                    selected = frameStyle == item.id,
                                    onClick = { frameStyle = item.id },
                                    label = { Text(item.title) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    Text("رنگ کادر", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(frameColor) { frameColor = it }
                    Text("فاصله متن از کادر: ${framePadding.toInt()}", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    Slider(value = framePadding, onValueChange = { framePadding = it }, valueRange = 4f..42f)
                }
                SectionCard("رنگ و پس‌زمینه") {
                    Text("رنگ متن", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(textColor) { textColor = it }
                    Text("رنگ اول پس‌زمینه", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(startColor) { startColor = it }
                    Text("رنگ دوم پس‌زمینه", color = Color(0xFFD4D0E8), fontSize = 13.sp)
                    ColorPalette(endColor) { endColor = it }
                }
                SectionCard("خروجی نهایی") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { exportFormat = "image/png"; exportLauncher.launch("arvan-typography.png") }, modifier = Modifier.weight(1f)) { Text("ذخیره PNG") }
                        OutlinedButton(onClick = { exportFormat = "image/jpeg"; exportLauncher.launch("arvan-typography.jpg") }, modifier = Modifier.weight(1f)) { Text("ذخیره JPEG") }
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
private fun StoryPreview(
    text: String, startColor: Int, endColor: Int, textColor: Int, textSize: Float,
    fontFamily: FontFamily, alignment: String, frameStyle: String, frameColor: Int,
    framePadding: Float, aspect: Float
) {
    val shape = when (frameStyle) {
        "pill" -> CircleShape
        "cut" -> CutCornerShape(14.dp)
        "tag" -> CutCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomEnd = 0.dp, bottomStart = 16.dp)
        else -> RoundedCornerShape(if (frameStyle == "round") 24.dp else 14.dp)
    }
    Box(
        Modifier.fillMaxWidth().aspectRatio(aspect).clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(startColor), Color(endColor))))
            .border(1.dp, Color(0xFF6D5EAA), RoundedCornerShape(22.dp)).padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        val frameModifier = when (frameStyle) {
            "none" -> Modifier
            "soft" -> Modifier.shadow(10.dp, shape).background(Color(frameColor).copy(alpha = 0.14f), shape).border(1.dp, Color(frameColor).copy(alpha = 0.75f), shape).padding(framePadding.dp)
            "neon" -> Modifier.shadow(18.dp, shape).border(2.dp, Color(frameColor), shape).padding(framePadding.dp)
            "double" -> Modifier.border(2.dp, Color(frameColor), shape).padding(5.dp).border(1.dp, Color(frameColor).copy(alpha = 0.75f), shape).padding(framePadding.dp)
            "underline" -> Modifier.padding(bottom = 8.dp)
            "ribbon" -> Modifier.background(Color(frameColor).copy(alpha = 0.18f), shape).border(1.dp, Color(frameColor), shape).padding(framePadding.dp)
            "bracket" -> Modifier.border(2.dp, Color(frameColor), RoundedCornerShape(4.dp)).padding(framePadding.dp)
            else -> Modifier.border(2.dp, Color(frameColor), shape).padding(framePadding.dp)
        }
        Column(
            Modifier.then(frameModifier).fillMaxWidth(),
            horizontalAlignment = when (alignment) { "چپ" -> Alignment.End; "راست" -> Alignment.Start; else -> Alignment.CenterHorizontally }
        ) {
            Text(
                text = text.ifBlank { "متن استوری شما" },
                color = Color(textColor), fontSize = (textSize / 3.2f).sp,
                fontWeight = FontWeight.Normal, fontFamily = fontFamily,
                textAlign = when(alignment) { "چپ" -> TextAlign.End; "راست" -> TextAlign.Start; else -> TextAlign.Center },
                style = TextStyle(textDirection = TextDirection.ContentOrRtl),
                lineHeight = (textSize / 2.5f).sp
            )
            if (frameStyle == "underline") Spacer(Modifier.fillMaxWidth(0.42f).height(2.dp).background(Color(frameColor)))
        }
    }
}

@Composable
private fun ColorPalette(selected: Int, onSelect: (Int) -> Unit) {
    val colors = listOf(0xFFFFFFFF.toInt(), 0xFF111111.toInt(), 0xFFFFD166.toInt(), 0xFFFF6B8A.toInt(), 0xFFB7A0FF.toInt(), 0xFF55D8F2.toInt(), 0xFF80ED99.toInt(), 0xFFFF9F1C.toInt(), 0xFFEA526F.toInt(), 0xFF4CC9A6.toInt(), 0xFFFFF3B0.toInt())
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { color ->
            Box(Modifier.size(30.dp).clip(CircleShape).background(Color(color)).border(if (selected == color) 3.dp else 1.dp, if (selected == color) purple else Color(0xFF77738E), CircleShape).clickable { onSelect(color) })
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
