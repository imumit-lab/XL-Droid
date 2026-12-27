package com.xldroid.app

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import android.content.Context
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import android.content.Intent
import android.os.Environment
import android.provider.Settings
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.ByteBuffer
import android.graphics.Bitmap
import android.graphics.Canvas
import java.io.ByteArrayOutputStream
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.media.MediaScannerConnection
import com.awxkee.jxlcoder.JxlAnimatedImage
import com.awxkee.jxlcoder.JxlChannelsConfiguration
import com.awxkee.jxlcoder.JxlCoder
import com.awxkee.jxlcoder.JxlCompressionOption
import com.awxkee.jxlcoder.JxlEffort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Look.load(this)
        // Fotoğraflardaki konum bilgisini sıfırlanmadan okuyabilmek için
        if (Build.VERSION.SDK_INT >= 29 &&
            checkSelfPermission("android.permission.ACCESS_MEDIA_LOCATION") != 0
        ) {
            val read = if (Build.VERSION.SDK_INT >= 33) "android.permission.READ_MEDIA_IMAGES"
            else "android.permission.READ_EXTERNAL_STORAGE"
            requestPermissions(arrayOf(read, "android.permission.ACCESS_MEDIA_LOCATION"), 1)
        }
        setContent {
            val light = Look.theme.value == "Açık"
            // Durum çubuğu simgeleri telefonun değil uygulamanın temasına uysun
            LaunchedEffect(light) {
                val clear = android.graphics.Color.TRANSPARENT
                val bar = if (light) SystemBarStyle.light(clear, clear) else SystemBarStyle.dark(clear)
                enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
            }
            MaterialTheme(colorScheme = Look.scheme()) {
                Surface(Modifier.fillMaxSize()) { XLDroidApp() }
            }
        }
    }
}

data class Palette(val name: String, val main: Color, val dim: Color, val pale: Color)

// Arayüz dili: seçilen metni verir
private fun tr(turkish: String, english: String) = if (Look.isTurkish()) turkish else english

// Tema, renk ve dil seçimi; uygulama kapansa da hatırlanır
object Look {
    val themes = listOf("Siyah", "Gri", "Açık")
    val palettes = listOf(
        Palette("İndigo", Color(0xFF6366F1), Color(0xFF2E2F66), Color(0xFFE0E1FF)),
        Palette("Yeşil", Color(0xFF15803D), Color(0xFF14462A), Color(0xFFD5F5DF)),
        Palette("Turkuaz", Color(0xFF0F766E), Color(0xFF12433F), Color(0xFFCFF3EE)),
        Palette("Turuncu", Color(0xFFC2410C), Color(0xFF5A2A12), Color(0xFFFFE2D1)),
        Palette("Pembe", Color(0xFFBE185D), Color(0xFF5A1735), Color(0xFFFFDAE8))
    )
    val theme = mutableStateOf("Siyah")
    val palette = mutableIntStateOf(1)
    val language = mutableStateOf("auto")

    fun isTurkish() = language.value == "tr" ||
            (language.value == "auto" && java.util.Locale.getDefault().language == "tr")

    private fun prefs(context: Context) = context.getSharedPreferences("look", Context.MODE_PRIVATE)

    fun load(context: Context) {
        theme.value = prefs(context).getString("theme", "Siyah") ?: "Siyah"
        palette.intValue = prefs(context).getInt("palette", 1).coerceIn(0, palettes.lastIndex)
        language.value = prefs(context).getString("language", "auto") ?: "auto"
    }

    fun save(context: Context) {
        prefs(context).edit().putString("theme", theme.value).putInt("palette", palette.intValue)
            .putString("language", language.value).apply()
    }

    fun scheme(): ColorScheme {
        val p = palettes[palette.intValue]
        if (theme.value == "Açık") return lightColorScheme(
            primary = p.main, onPrimary = Color.White,
            primaryContainer = p.pale, onPrimaryContainer = Color(0xFF18181B),
            secondaryContainer = p.pale, onSecondaryContainer = Color(0xFF18181B),
            background = Color.White, surface = Color.White,
            surfaceContainer = Color(0xFFF1F1F4), surfaceContainerHigh = Color(0xFFEBEBEF),
            surfaceContainerHighest = Color(0xFFE4E4E9),
            onBackground = Color(0xFF18181B), onSurface = Color(0xFF18181B)
        )
        val gray = theme.value == "Gri"
        val base = if (gray) Color(0xFF141418) else Color.Black
        return darkColorScheme(
            primary = p.main, onPrimary = Color.White,
            primaryContainer = p.dim, onPrimaryContainer = Color.White,
            secondaryContainer = p.dim, onSecondaryContainer = Color.White,
            background = base, surface = base,
            surfaceContainer = if (gray) Color(0xFF222229) else Color(0xFF17171C),
            surfaceContainerHigh = Color(0xFF26262E), surfaceContainerHighest = Color(0xFF32323B),
            onBackground = Color(0xFFF4F4F5), onSurface = Color(0xFFF4F4F5)
        )
    }
}

// Ekran dönse ya da uygulama arka plana geçse de durum korunur
object Runner {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val files = mutableStateListOf<Picked>()
    val log = mutableStateListOf<String>()
    val message = mutableStateOf("")
    val folder = mutableStateOf<Uri?>(null)
    val nextToSource = mutableStateOf(false)
    val running = mutableStateOf(false)
    val progress = mutableFloatStateOf(0f)
    @Volatile var cancel = false
}

class ConvertService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "xldroid:convert")
            .apply { acquire(6 * 60 * 60 * 1000L) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("convert", tr("Dönüştürme", "Conversion"), NotificationManager.IMPORTANCE_LOW)
        )
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1, notification)
        }
        if (!Runner.running.value) stopSelf()
        return START_NOT_STICKY
    }

    private fun buildNotification(): Notification {
        val percent = (Runner.progress.floatValue * 100).toInt()
        return Notification.Builder(this, "convert")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("XL Droid • " + tr("%$percent", "$percent%"))
            .setContentText(Runner.message.value)
            .setProgress(100, percent, false)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .build()
    }

    // Aynı numarayla yeniden göndermek var olan bildirimi günceller
    fun refresh() {
        getSystemService(NotificationManager::class.java).notify(1, buildNotification())
    }

    override fun onDestroy() {
        wakeLock?.takeIf { it.isHeld }?.release()
        instance = null
        super.onDestroy()
    }

    companion object {
        var instance: ConvertService? = null
    }
}

data class Picked(val uri: Uri, val name: String, val size: Long)

private fun tabNames() = listOf(
    tr("Girdi", "Input"), tr("Çıktı", "Output"), tr("Ölçek", "Scale"), tr("Dönüştür", "Convert")
)
private val icons = listOf(
    "M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1M16 8l-4-4L8 8M12 4v12",
    "M4 7h16M4 17h16M9 4v6M15 14v6",
    "M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5",
    "M13 10V3L4 14h7v7l9-11z"
).map { path ->
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(addPathNodes(path), stroke = SolidColor(Color.White), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round)
        .build()
}

@Composable
fun XLDroidApp() {
    var tab by remember { mutableIntStateOf(0) }
    val files = Runner.files
    var format by remember { mutableStateOf("JXL") }
    var quality by remember { mutableFloatStateOf(85f) }
    var effort by remember { mutableFloatStateOf(7f) }
    var lossless by remember { mutableStateOf(false) }
    var keepExif by remember { mutableStateOf(true) }
    var delete by remember { mutableStateOf(false) }
    var resize by remember { mutableStateOf(false) }
    var scaleMode by remember { mutableStateOf("Yüzde") }
    var percent by remember { mutableFloatStateOf(75f) }
    var side by remember { mutableStateOf("1920") }
    var message by Runner.message
    var folder by Runner.folder
    var nextToSource by Runner.nextToSource
    var running by Runner.running
    var progress by Runner.progress
    val log = Runner.log
    val context = LocalContext.current

    // Android 13+: dönüştürme bildirimi için izin iste
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch("android.permission.POST_NOTIFICATIONS")
    }
    var compact by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    val scrollWatcher = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -4f) compact = true else if (available.y > 4f) compact = false
                return Offset.Zero
            }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.filter { u -> files.none { it.uri == u } }.forEach { uri ->
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) files.add(
                    Picked(
                        uri,
                        c.getString(c.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)),
                        c.getLong(c.getColumnIndexOrThrow(OpenableColumns.SIZE))
                    )
                )
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) folder = uri
    }

    fun start() {
        val target = folder
        if (files.isEmpty()) { message = tr("Önce görsel ekle", "Add images first"); return }
        if (target == null && !nextToSource) { message = tr("Önce kayıt klasörü seç", "Choose a save folder first"); return }
        val list = files.toList()
        val mode = format
        val q = quality.toInt()
        val e = effort.toInt()
        val exact = lossless && mode != "AVIF"
        val limit = side.toIntOrNull() ?: 0
        val scale = if (!resize) Scale("", 0) else
            Scale(scaleMode, if (scaleMode == "Yüzde") percent.toInt() else limit)
        if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) {
            message = tr("Dosya tarihlerini korumak için izni açıp tekrar başlat", "Allow the permission to keep file dates, then start again")
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + context.packageName))
            )
            return
        }
        val exif = keepExif
        val beside = nextToSource
        val remove = delete
        running = true
        progress = 0f
        log.clear()
        Runner.cancel = false
        val app = context.applicationContext
        app.startForegroundService(Intent(app, ConvertService::class.java))
        Runner.scope.launch {
            var ok = 0
            val done = mutableListOf<Pair<Picked, Result>>()
            list.forEachIndexed { i, f ->
                if (Runner.cancel) return@forEachIndexed
                message = "${i + 1}/${list.size}: ${f.name}"
                ConvertService.instance?.refresh()
                val line = withContext(Dispatchers.IO) {
                    try {
                        val result = convert(app, f, target, beside, mode, q, e, exact, scale, exif)
                        done.add(f to result)
                        ok++
                        "✓ ${f.name}: %.2f → %.2f MB".format(f.size / 1048576.0, result.size / 1048576.0) + result.note
                    } catch (t: Throwable) {
                        "✕ ${f.name}: ${t.message ?: t.javaClass.simpleName}"
                    }
                }
                log.add(line)
                progress = (i + 1f) / list.size
                ConvertService.instance?.refresh()
            }
            val cancelled = Runner.cancel
            if (cancelled) {
                // İptal: bu turda üretilen çıktılar silinir, orijinallere dokunulmaz
                val removed = withContext(Dispatchers.IO) {
                    done.count { (_, r) ->
                        deleteOutput(app, r.target)
                    }
                }
                log.clear()
                message = tr("İptal edildi: $removed/${done.size} çıktı silindi, orijinaller duruyor", "Cancelled: $removed/${done.size} outputs deleted, originals kept")
            } else {
                var summary = tr("Bitti: $ok/${list.size} başarılı", "Done: $ok/${list.size} succeeded")
                if (remove) {
                    // Orijinaller ancak tüm işlem bittikten sonra silinir
                    val deleted = withContext(Dispatchers.IO) {
                        done.filter { (f, r) ->
                            r.safeToDelete && runCatching {
                                DocumentsContract.deleteDocument(app.contentResolver, f.uri)
                            }.getOrDefault(false)
                        }.map { it.first }
                    }
                    files.removeAll(deleted)
                    summary += tr(" • ${deleted.size} orijinal silindi, ${done.size - deleted.size} korundu", " • ${deleted.size} originals deleted, ${done.size - deleted.size} kept")
                }
                message = summary
            }
            running = false
            ConvertService.instance?.stopSelf()
        }
    }

    // Alt bar içeriğin üstünde yüzen ayrı bir hap; arkasında şerit yok
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("XL Droid", Modifier.weight(1f), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = { settings = true }) { Text("⚙", fontSize = 26.sp) }
            }
            Text(tr("${files.size} görsel • %.1f MB", "${files.size} images • %.1f MB").format(files.sumOf { it.size } / 1048576.0), fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            AnimatedContent(tab, Modifier.weight(1f).nestedScroll(scrollWatcher), label = "page") { page ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (page) {
                        0 -> {
                            BigButton(tr("+  Görsel Ekle", "+  Add Images")) { picker.launch(arrayOf("image/*", "application/octet-stream")) }
                            if (files.isNotEmpty()) TextButton(onClick = { files.clear() }) { Text(tr("Temizle", "Clear")) }
                            Column(Modifier.clip(RoundedCornerShape(26.dp)), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                files.forEach { f ->
                                    Row(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainer).padding(start = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(f.name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        TextButton(onClick = { files.remove(f) }) { Text("✕") }
                                    }
                                }
                            }
                        }
                        1 -> {
                            Chips(listOf("JXL", "AVIF", "WebP", "JPEG", "PNG"), format) { format = it }
                            Text(tr("Kayıpsız JPEG çevirme", "Lossless JPEG transcoding"), fontSize = 12.sp)
                            Chips(listOf("JPEG → JXL", "JXL → JPEG"), format) { format = it }
                            val canLossless = format in listOf("JXL", "WebP")
                            if (format == "JPEG" || format == "AVIF" || (canLossless && !lossless)) {
                                Text(tr("Kalite", "Quality") + ": ${quality.toInt()}")
                                Slider(quality, { quality = it }, valueRange = 10f..100f)
                            }
                            if (format in listOf("JXL", "AVIF", "JPEG → JXL")) {
                                Text(tr("Efor", "Effort") + ": ${effort.toInt()} / 9")
                                Slider(effort, { effort = it }, valueRange = 1f..9f, steps = 7)
                            }
                            if (canLossless) Toggle(tr("Kayıpsız (Lossless)", "Lossless"), lossless) { lossless = it }
                            Toggle(tr("Metadata (EXIF) koru", "Keep metadata (EXIF)"), keepExif) { keepExif = it }
                            Toggle(tr("Orijinali sil", "Delete original"), delete) { delete = it }
                        }
                        2 -> if ('→' in format) {
                            Text(tr("Kayıpsız JPEG çevirmede ölçekleme yapılamaz.", "Scaling is not available for lossless JPEG transcoding."))
                        } else {
                            Toggle(tr("Yeniden boyutlandır", "Resize"), resize) { resize = it }
                            if (resize) {
                                Chips(listOf("Yüzde", "Uzun kenar", "Kısa kenar"), scaleMode, label = {
                                    when (it) {
                                        "Yüzde" -> tr(it, "Percent")
                                        "Uzun kenar" -> tr(it, "Long side")
                                        else -> tr(it, "Short side")
                                    }
                                }) { scaleMode = it }
                                if (scaleMode == "Yüzde") {
                                    Text(tr("Oran: %${percent.toInt()}", "Scale: ${percent.toInt()}%"))
                                    Slider(percent, { percent = it }, valueRange = 10f..100f)
                                } else OutlinedTextField(
                                    side, { side = it.filter(Char::isDigit) },
                                    label = { Text(tr("Kenar (px)", "Side (px)")) }, modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        else -> {
                            if (Build.VERSION.SDK_INT >= 30) {
                                Toggle(tr("Kaynağın yanına kaydet", "Save next to source"), nextToSource) { if (!running) nextToSource = it }
                                if (nextToSource) Text(tr("Klasör seçersen, yeri bulunamayan dosyalar oraya kaydedilir.", "If you pick a folder, files whose location is unknown are saved there."), fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { folderPicker.launch(null) }, enabled = !running,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (folder == null) tr("Kayıt klasörü seç", "Choose save folder") else tr("Klasör: ", "Folder: ") + folder?.lastPathSegment) }
                            BigButton(if (running) tr("Dönüştürülüyor…", "Converting…") else tr("▶  Dönüştürmeyi Başlat", "▶  Start Conversion")) { if (!running) start() }
                            if (running) OutlinedButton(
                                onClick = { Runner.cancel = true; message = tr("Eldeki dosya bitince duracak…", "Stopping after the current file…"); ConvertService.instance?.refresh() },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(tr("İptal", "Cancel")) }
                            Text(message.ifEmpty { tr("Hazır", "Ready") })
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp))
                            log.forEach { Text(it, fontSize = 12.sp) }
                        }
                    }
                    Spacer(Modifier.navigationBarsPadding().height(88.dp))
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp)) {
            Dock(tab, compact) { tab = it; compact = false }
        }
        AnimatedVisibility(
            visible = settings,
            enter = slideInHorizontally { it } + fadeIn(),
            exit = slideOutHorizontally { it } + fadeOut()
        ) { SettingsPage { settings = false } }
    }
}

@Composable
private fun BigButton(text: String, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().height(72.dp)) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun Chips(
    options: List<String>, selected: String, label: (String) -> String = { it }, onSelect: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(if (on) 22.dp else 8.dp))
                    .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onSelect(o) },
                contentAlignment = Alignment.Center
            ) { Text(label(o), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface) }
        }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}

// Alt dock ve ayar kartları OpenStream'den (MIT, Ivor) uyarlandı
@Composable
private fun Dock(selected: Int, compact: Boolean, onSelect: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val current by rememberUpdatedState(selected)
    val select by rememberUpdatedState(onSelect)
    // Parmak gezdirirken sekme önizlenir, bırakınca açılır
    var scrub by remember { mutableStateOf<Int?>(null) }
    val names = tabNames()
    val index = scrub ?: selected

    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
    val longest = with(LocalDensity.current) {
        names.maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }.toDp()
    }
    val closed = if (compact) 54.dp else 58.dp
    val open = if (compact) 54.dp else (longest + 66.dp).coerceIn(100.dp, 200.dp)
    val openWeight = open / closed
    val total = names.size - 1 + openWeight

    // Vurgunun iki ucu: öndeki hızlı, arkadaki yavaş; böylece esneyerek kayar
    var previous by remember { mutableIntStateOf(index) }
    var forward by remember { mutableStateOf(true) }
    if (index != previous) {
        forward = index > previous
        previous = index
    }
    val quick = spring<Float>(dampingRatio = 0.75f, stiffness = 700f)
    val slow = spring<Float>(dampingRatio = 0.75f, stiffness = 260f)
    val left by animateFloatAsState(index / total, if (forward) slow else quick, label = "start")
    val right by animateFloatAsState((index + openWeight) / total, if (forward) quick else slow, label = "end")
    val across by animateDpAsState(closed * (names.size - 1) + open, spring(0.8f, 400f), label = "width")
    val height by animateDpAsState(if (compact) 44.dp else 52.dp, spring(0.8f, 400f), label = "height")
    val highlight = MaterialTheme.colorScheme.primary

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 8.dp
    ) {
        Row(
            Modifier.padding(6.dp).width(across.coerceAtLeast(0.dp)).height(height.coerceAtLeast(40.dp))
                .drawBehind {
                    val from = minOf(left, right) * size.width
                    val to = maxOf(left, right) * size.width
                    drawRoundRect(highlight, Offset(from, 0f), Size(to - from, size.height), CornerRadius(size.height / 2f))
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { scrub = current },
                        onDragEnd = {
                            val target = scrub
                            scrub = null
                            if (target != null) select(target)
                        },
                        onDragCancel = { scrub = null }
                    ) { change, _ ->
                        change.consume()
                        val next = (change.position.x / size.width * 4).toInt().coerceIn(0, 3)
                        if (next != scrub) {
                            scrub = next
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            names.forEachIndexed { i, name ->
                val on = i == index
                val weight by animateFloatAsState(if (on) openWeight else 1f, quick, label = "tab")
                val tint by animateColorAsState(
                    if (on) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    label = "tint"
                )
                Row(
                    Modifier.weight(weight.coerceAtLeast(0.1f)).fillMaxHeight().clip(CircleShape)
                        .selectable(
                            selected = on,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (i != current) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            select(i)
                        },
                    Arrangement.Center, Alignment.CenterVertically
                ) {
                    Icon(icons[i], name, Modifier.size(24.dp), tint = tint)
                    AnimatedVisibility(
                        visible = on && !compact,
                        enter = expandHorizontally() + fadeIn(),
                        exit = shrinkHorizontally() + fadeOut()
                    ) {
                        Text(name, Modifier.padding(start = 8.dp), color = tint, style = style,
                            maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

private fun lineIcon(path: String) =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(addPathNodes(path), stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round)
        .build()

private val themeIcon = lineIcon("M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M12 3v18M12 7l6 3M12 12l8 3")
private val colorIcon = lineIcon("M12 3C12 3 5 10.5 5 14.5a7 7 0 0 0 14 0C19 10.5 12 3 12 3z")
private val languageIcon = lineIcon("M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18")

@Composable
private fun SettingsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.statusBarsPadding().verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(16.dp)
        ) {
            IconButton(onClick = onBack) { Text("←", fontSize = 26.sp) }
            Text(tr("Ayarlar", "Settings"), Modifier.padding(vertical = 12.dp),
                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)

            GroupLabel(tr("Görünüm", "Appearance"))
            Column(Modifier.clip(RoundedCornerShape(24.dp)), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SettingCard(themeIcon, tr("Tema", "Theme")) {
                    Chips(Look.themes, Look.theme.value, label = {
                        when (it) {
                            "Siyah" -> tr(it, "Black")
                            "Gri" -> tr(it, "Gray")
                            else -> tr(it, "Light")
                        }
                    }) { Look.theme.value = it; Look.save(context) }
                }
                SettingCard(colorIcon, tr("Renk", "Color")) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Look.palettes.forEachIndexed { i, p ->
                            Box(
                                Modifier.size(44.dp).clip(CircleShape).background(p.main)
                                    .clickable(onClickLabel = p.name) { Look.palette.intValue = i; Look.save(context) },
                                contentAlignment = Alignment.Center
                            ) { if (i == Look.palette.intValue) Text("✓", color = Color.White) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            GroupLabel(tr("Dil", "Language"))
            Column(Modifier.clip(RoundedCornerShape(24.dp))) {
                SettingCard(languageIcon, tr("Uygulama dili", "App language")) {
                    Chips(listOf("auto", "tr", "en"), Look.language.value, label = {
                        when (it) {
                            "tr" -> "Türkçe"
                            "en" -> "English"
                            else -> tr("Sistem", "System")
                        }
                    }) { Look.language.value = it; Look.save(context) }
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(title: String) {
    Text(title, Modifier.padding(start = 16.dp, bottom = 8.dp), color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun SettingCard(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer) }
            Text(title, Modifier.padding(start = 14.dp), fontSize = 16.sp)
        }
        content()
    }
}

data class Result(val size: Int, val note: String, val target: Uri, val safeToDelete: Boolean)

private val exifTags = listOf(
    ExifInterface.TAG_DATETIME, ExifInterface.TAG_DATETIME_ORIGINAL, ExifInterface.TAG_DATETIME_DIGITIZED,
    ExifInterface.TAG_OFFSET_TIME_ORIGINAL, ExifInterface.TAG_SUBSEC_TIME_ORIGINAL,
    ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_F_NUMBER, ExifInterface.TAG_EXPOSURE_TIME,
    ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY, ExifInterface.TAG_FOCAL_LENGTH, ExifInterface.TAG_FLASH,
    ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF,
    ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_GPS_LONGITUDE_REF,
    ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF,
    ExifInterface.TAG_ARTIST, ExifInterface.TAG_COPYRIGHT, ExifInterface.TAG_IMAGE_DESCRIPTION
)

// Etiketleri 1x1 boyutlu geçici bir JPEG'e yazıp ham EXIF (TIFF) verisini alır
private fun buildExif(context: Context, values: List<Pair<String, String>>): ByteArray {
    val temp = File.createTempFile("exif", ".jpg", context.cacheDir)
    try {
        temp.outputStream().use {
            Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        ExifInterface(temp.path).apply {
            values.forEach { (tag, value) -> setAttribute(tag, value) }
            saveAttributes()
        }
        val b = temp.readBytes()
        var i = 2
        while (i + 4 <= b.size && b[i] == 0xFF.toByte()) {
            val length = ((b[i + 2].toInt() and 255) shl 8) or (b[i + 3].toInt() and 255)
            if (b[i + 1] == 0xE1.toByte() && String(b, i + 4, 4) == "Exif") {
                return cleanTiff(b.copyOfRange(i + 10, i + 2 + length))
            }
            i += 2 + length
        }
        error(tr("EXIF oluşturulamadı", "Could not build EXIF"))
    } finally {
        temp.delete()
    }
}

// Geçici 1x1 JPEG'den gelen boyut ve yön etiketlerini ham EXIF'ten çıkarır
private fun cleanTiff(tiff: ByteArray): ByteArray {
    val out = tiff.copyOf()
    val b = ByteBuffer.wrap(out)
    if (out[0] == 'I'.code.toByte()) b.order(java.nio.ByteOrder.LITTLE_ENDIAN)
    val ifd = b.getInt(4)
    val count = b.getShort(ifd).toInt() and 0xFFFF
    var to = ifd + 2
    var kept = 0
    for (i in 0 until count) {
        val from = ifd + 2 + i * 12
        val tag = b.getShort(from).toInt() and 0xFFFF
        if (tag == 0x100 || tag == 0x101 || tag == 0x112) continue
        out.copyInto(out, to, from, from + 12)
        to += 12
        kept++
    }
    // "Sonraki dizin" bilgisini de yeni yerine taşı
    val next = ifd + 2 + count * 12
    out.copyInto(out, to, next, next + 4)
    b.putShort(ifd, kept.toShort())
    return out
}

// EXIF'teki çekim tarihi (yoksa null)
private fun takenTime(input: ByteArray, values: Map<String, String>): Long? = runCatching {
    val exif = runCatching { ExifInterface(ByteArrayInputStream(input)) }.getOrNull()
    fun tag(name: String) = values[name] ?: exif?.getAttribute(name)
    val taken = tag(ExifInterface.TAG_DATETIME_ORIGINAL) ?: return@runCatching null
    val offset = tag(ExifInterface.TAG_OFFSET_TIME_ORIGINAL)?.takeIf { it.isNotBlank() }
    val format = java.text.SimpleDateFormat(
        if (offset == null) "yyyy:MM:dd HH:mm:ss" else "yyyy:MM:dd HH:mm:ssXXX",
        java.util.Locale.US
    ).apply { isLenient = false }
    format.parse(taken + (offset ?: ""))?.time
}.getOrNull()

private fun box(type: String, content: ByteArray): ByteArray =
    ByteBuffer.allocate(8 + content.size).putInt(8 + content.size)
        .put(type.toByteArray()).put(content).array()

// AVIF'e EXIF ekler: "meta" kutusuna bir Exif öğesi yazar, veriyi dosyanın sonuna koyar
private fun avifWithExif(avif: ByteArray, tiff: ByteArray): ByteArray {
    class Atom(val type: String, val start: Int, val body: Int, val end: Int)
    fun num(at: Int, size: Int): Long {
        var v = 0L
        for (k in 0 until size) v = (v shl 8) or (avif[at + k].toLong() and 0xFF)
        return v
    }
    fun bytes(v: Long, size: Int) = ByteArray(size) { (v shr (8 * (size - 1 - it))).toByte() }
    fun atoms(from: Int, to: Int): List<Atom> {
        val list = mutableListOf<Atom>()
        var p = from
        while (p + 8 <= to) {
            var size = num(p, 4)
            var head = 8
            if (size == 1L) { size = num(p + 8, 8); head = 16 }
            if (size == 0L) size = (to - p).toLong()
            require(size >= head && p + size <= to) { "Bozuk AVIF" }
            list += Atom(String(avif, p + 4, 4, Charsets.US_ASCII), p, p + head, p + size.toInt())
            p += size.toInt()
        }
        return list
    }

    val top = atoms(0, avif.size)
    require(top.none { it.type == "moov" }) { "Hareketli AVIF desteklenmiyor" }
    val meta = top.first { it.type == "meta" }
    val children = atoms(meta.body + 4, meta.end)
    val pitm = children.first { it.type == "pitm" }
    val primary = num(pitm.body + 4, if (avif[pitm.body].toInt() == 0) 2 else 4)

    // iloc: her öğenin dosyadaki yeri
    class Item(val id: Long, val method: Int, val dref: Long, val extents: List<Pair<Long, Long>>)
    val iloc = children.first { it.type == "iloc" }
    val version = avif[iloc.body].toInt()
    var p = iloc.body + 4
    val offsetSize = num(p, 1).toInt() shr 4
    val lengthSize = num(p, 1).toInt() and 15
    val baseSize = num(p + 1, 1).toInt() shr 4
    val indexSize = if (version == 0) 0 else num(p + 1, 1).toInt() and 15
    require(indexSize == 0) { "Desteklenmeyen AVIF" }
    p += 2
    val idSize = if (version < 2) 2 else 4
    val count = num(p, idSize).toInt()
    p += idSize
    val items = List(count) {
        val id = num(p, idSize); p += idSize
        var method = 0
        if (version > 0) { method = num(p, 2).toInt() and 15; p += 2 }
        val dref = num(p, 2); p += 2
        val base = num(p, baseSize); p += baseSize
        val extentCount = num(p, 2).toInt(); p += 2
        val extents = List(extentCount) {
            val offset = num(p, offsetSize); p += offsetSize
            val length = num(p, lengthSize); p += lengthSize
            (base + offset) to length
        }
        Item(id, method, dref, extents)
    }

    val iinf = children.first { it.type == "iinf" }
    val countSize = if (avif[iinf.body].toInt() == 0) 2 else 4
    val newId = maxOf(items.maxOf { it.id }, primary) + 1
    require(newId <= 0xFFFF) { "Desteklenmeyen AVIF" }
    val data = ByteArray(4) + tiff

    // Exif öğesinin tanımı (gizli öğe)
    val infe = box("infe", byteArrayOf(2, 0, 0, 1) + bytes(newId, 2) + bytes(0, 2) +
            "Exif".toByteArray() + byteArrayOf(0))
    val newIinf = box("iinf", avif.copyOfRange(iinf.body, iinf.body + 4) +
            bytes(num(iinf.body + 4, countSize) + 1, countSize) +
            avif.copyOfRange(iinf.body + 4 + countSize, iinf.end) + infe)

    // "Bu Exif, ana görseli anlatıyor" bağlantısı
    val iref = children.firstOrNull { it.type == "iref" }
    val refSize = if (iref == null || avif[iref.body].toInt() == 0) 2 else 4
    val cdsc = box("cdsc", bytes(newId, refSize) + bytes(1, 2) + bytes(primary, refSize))
    val newIref = box("iref", (if (iref == null) ByteArray(4) else avif.copyOfRange(iref.body, iref.end)) + cdsc)

    fun newIloc(shift: Long, dataAt: Long): ByteArray {
        var out = byteArrayOf(version.toByte(), 0, 0, 0, 0x44, 0) + bytes(count + 1L, idSize)
        val exifItem = Item(newId, 0, 0, listOf(dataAt to data.size.toLong()))
        for (item in items + exifItem) {
            out += bytes(item.id, idSize)
            if (version > 0) out += bytes(item.method.toLong(), 2)
            out += bytes(item.dref, 2) + bytes(item.extents.size.toLong(), 2)
            for ((offset, length) in item.extents) {
                // meta büyüyünce arkasındaki veriler de kayar
                val moved = item !== exifItem && item.method == 0 && offset >= meta.end
                out += bytes(if (moved) offset + shift else offset, 4) + bytes(length, 4)
            }
        }
        return box("iloc", out)
    }

    fun newMeta(shift: Long, dataAt: Long): ByteArray {
        var out = avif.copyOfRange(meta.body, meta.body + 4)
        for (child in children) out += when (child.type) {
            "iloc" -> newIloc(shift, dataAt)
            "iinf" -> newIinf
            "iref" -> newIref
            else -> avif.copyOfRange(child.start, child.end)
        }
        if (iref == null) out += newIref
        return box("meta", out)
    }

    val shift = (newMeta(0, 0).size - (meta.end - meta.start)).toLong()
    val dataAt = avif.size + shift + 8
    return avif.copyOfRange(0, meta.start) + newMeta(shift, dataAt) +
            avif.copyOfRange(meta.end, avif.size) + box("mdat", data)
}

// HEIC/AVIF içindeki "Exif" öğesini kendimiz okur (bulunamazsa null)
private fun heifTiff(file: ByteArray): ByteArray? = runCatching {
    fun num(at: Int, size: Int): Long {
        var v = 0L
        for (k in 0 until size) v = (v shl 8) or (file[at + k].toLong() and 0xFF)
        return v
    }
    // Kutuları gezer: tür -> (içeriğin başı, sonu)
    fun atoms(from: Int, to: Int): List<Triple<String, Int, Int>> {
        val list = mutableListOf<Triple<String, Int, Int>>()
        var p = from
        while (p + 8 <= to) {
            var size = num(p, 4)
            var head = 8
            if (size == 1L) { size = num(p + 8, 8); head = 16 }
            if (size == 0L) size = (to - p).toLong()
            if (size < head || p + size > to) break
            list += Triple(String(file, p + 4, 4, Charsets.US_ASCII), p + head, p + size.toInt())
            p += size.toInt()
        }
        return list
    }

    val meta = atoms(0, file.size).first { it.first == "meta" }
    val children = atoms(meta.second + 4, meta.third)

    val iinf = children.first { it.first == "iinf" }
    val first = iinf.second + 4 + if (file[iinf.second].toInt() == 0) 2 else 4
    var exifId = -1L
    for ((type, body, _) in atoms(first, iinf.third)) {
        val version = file[body].toInt()
        if (type != "infe" || version < 2) continue
        val idSize = if (version == 2) 2 else 4
        if (String(file, body + 4 + idSize + 2, 4, Charsets.US_ASCII) == "Exif") exifId = num(body + 4, idSize)
    }
    require(exifId >= 0)

    val iloc = children.first { it.first == "iloc" }
    val idat = children.firstOrNull { it.first == "idat" }
    val version = file[iloc.second].toInt()
    var p = iloc.second + 4
    val offsetSize = num(p, 1).toInt() shr 4
    val lengthSize = num(p, 1).toInt() and 15
    val baseSize = num(p + 1, 1).toInt() shr 4
    val indexSize = if (version == 0) 0 else num(p + 1, 1).toInt() and 15
    p += 2
    val idSize = if (version < 2) 2 else 4
    val count = num(p, idSize).toInt()
    p += idSize
    repeat(count) {
        val id = num(p, idSize); p += idSize
        var method = 0
        if (version > 0) { method = num(p, 2).toInt() and 15; p += 2 }
        p += 2
        val base = num(p, baseSize); p += baseSize
        val extentCount = num(p, 2).toInt(); p += 2
        var data = ByteArray(0)
        repeat(extentCount) {
            p += indexSize
            val offset = num(p, offsetSize); p += offsetSize
            val length = num(p, lengthSize); p += lengthSize
            if (id == exifId) {
                val at = (base + offset + if (method == 1) idat!!.second.toLong() else 0L).toInt()
                data += file.copyOfRange(at, at + length.toInt())
            }
        }
        if (id == exifId) {
            // İlk 4 bayt, TIFF başlığına kadar atlanacak miktar
            var start = 0L
            for (k in 0 until 4) start = (start shl 8) or (data[k].toLong() and 0xFF)
            return@runCatching data.copyOfRange(4 + start.toInt(), data.size)
        }
    }
    null
}.getOrNull()

// Ham EXIF'i küçük bir JPEG kabuğuna koyar; ExifInterface bunu her cihazda okuyabilir
private fun tiffAsJpeg(tiff: ByteArray): ByteArray {
    val length = tiff.size + 8
    require(length <= 0xFFFF) { tr("EXIF çok büyük", "EXIF too large") }
    return byteArrayOf(-1, -40, -1, -31, (length shr 8).toByte(), length.toByte()) +
            "Exif".toByteArray() + byteArrayOf(0, 0) + tiff + byteArrayOf(-1, -39)
}

private fun jxlWithExif(jxl: ByteArray, tiff: ByteArray): ByteArray {
    val exifBox = box("Exif", ByteArray(4) + tiff)
    // Kodlayıcı zaten kutulu (container) dosya verdiyse sona eklemek yeterli
    if (jxl[0] == 0.toByte()) return jxl + exifBox
    check(jxl[0] == 0xFF.toByte() && jxl[1] == 0x0A.toByte()) { tr("Geçersiz JXL", "Invalid JXL") }
    val signature = box("JXL ", byteArrayOf(0x0D, 0x0A, 0x87.toByte(), 0x0A))
    val ftyp = box("ftyp", "jxl ".toByteArray() + ByteArray(4) + "jxl ".toByteArray())
    return signature + ftyp + exifBox + box("jxlc", jxl)
}

private fun pathOf(uri: Uri): String? {
    if (uri.scheme == "file") return uri.path
    if (uri.authority != "com.android.externalstorage.documents") return null
    val (volume, relative) = DocumentsContract.getDocumentId(uri).split(":", limit = 2)
    val root = if (volume == "primary") Environment.getExternalStorageDirectory().path else "/storage/$volume"
    return "$root/$relative"
}

// Seçilen kaynağın gerçek dosya yolunu bulur (bulunamazsa null)
private fun sourcePath(context: Context, uri: Uri): String? = runCatching {
    pathOf(uri) ?: run {
        val id = DocumentsContract.getDocumentId(uri)
        if (id.startsWith("raw:")) return@run id.removePrefix("raw:")
        // Medya ve İndirilenler seçicileri yol yerine kayıt numarası verir
        val number = id.substringAfter(':').toLongOrNull() ?: return@run null
        val known = uri.authority == "com.android.providers.media.documents" ||
                (uri.authority == "com.android.providers.downloads.documents" && id.startsWith("msf:"))
        if (!known) return@run null
        context.contentResolver.query(
            MediaStore.Files.getContentUri("external"), arrayOf(MediaStore.MediaColumns.DATA),
            "_id=?", arrayOf(number.toString()), null
        )?.use { if (it.moveToFirst()) it.getString(0) else null }
    }
}.getOrNull()

// Var olan dosyanın üzerine yazmamak için boş bir ad bulur
private fun freeFile(dir: File, base: String, ext: String): File {
    var file = File(dir, "$base.$ext")
    var i = 1
    while (file.exists()) file = File(dir, "$base (${i++}).$ext")
    return file
}

private fun deleteOutput(context: Context, uri: Uri): Boolean = runCatching {
    if (uri.scheme == "file") {
        val path = uri.path!!
        File(path).delete().also { MediaScannerConnection.scanFile(context, arrayOf(path), null, null) }
    } else DocumentsContract.deleteDocument(context.contentResolver, uri)
}.getOrDefault(false)

data class Scale(val mode: String, val value: Int)

private fun resize(bitmap: Bitmap, scale: Scale): Bitmap {
    if (scale.mode.isEmpty() || scale.value <= 0) return bitmap
    val w = bitmap.width
    val h = bitmap.height
    val ratio = when (scale.mode) {
        "Yüzde" -> scale.value / 100f
        "Uzun kenar" -> scale.value.toFloat() / maxOf(w, h)
        else -> scale.value.toFloat() / minOf(w, h)
    }
    if (ratio >= 1f) return bitmap // büyütme yapılmaz
    return Bitmap.createScaledBitmap(
        bitmap, (w * ratio).roundToInt().coerceAtLeast(1), (h * ratio).roundToInt().coerceAtLeast(1), true
    )
}

@Suppress("DEPRECATION")
private fun encodePixels(bitmap: Bitmap, mode: String, quality: Int, effort: Int, lossless: Boolean): ByteArray {
    fun compress(source: Bitmap, format: Bitmap.CompressFormat, q: Int): ByteArray {
        val out = ByteArrayOutputStream()
        check(source.compress(format, q, out)) { tr("Kodlanamadı", "Encoding failed") }
        return out.toByteArray()
    }
    return when (mode) {
        "PNG" -> compress(bitmap, Bitmap.CompressFormat.PNG, 100)
        "JPEG" -> {
            // JPEG saydamlık tutmaz: beyaz zemine çiz
            val flat = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
            Canvas(flat).apply { drawColor(android.graphics.Color.WHITE); drawBitmap(bitmap, 0f, 0f, null) }
            compress(flat, Bitmap.CompressFormat.JPEG, quality)
        }
        "WebP" -> if (Build.VERSION.SDK_INT >= 30) compress(
            bitmap,
            if (lossless) Bitmap.CompressFormat.WEBP_LOSSLESS else Bitmap.CompressFormat.WEBP_LOSSY,
            if (lossless) 100 else quality
        ) else compress(bitmap, Bitmap.CompressFormat.WEBP, if (lossless) 100 else quality)
        "AVIF" -> AvifEncoder.encode(bitmap, quality, (13 - effort).coerceIn(4, 10))
        else -> JxlCoder.encode(
            bitmap,
            channelsConfiguration = if (bitmap.hasAlpha()) JxlChannelsConfiguration.RGBA else JxlChannelsConfiguration.RGB,
            compressionOption = if (lossless) JxlCompressionOption.LOSSLESS else JxlCompressionOption.LOSSY,
            effort = JxlEffort.entries[effort - 1],
            quality = if (lossless) 100 else quality
        )
    }
}

private fun convert(
    context: Context, file: Picked, folder: Uri?, nextToSource: Boolean, mode: String,
    quality: Int, effort: Int, lossless: Boolean, scale: Scale, keepExif: Boolean
): Result {
    val resolver = context.contentResolver
    // Gerçek dosyayı okumayı dene: seçiciden gelen kopyada konum silinmiş olabiliyor
    val input = sourcePath(context, file.uri)?.let { runCatching { File(it).readBytes() }.getOrNull() }
        ?: resolver.openInputStream(file.uri)?.use { it.readBytes() } ?: error(tr("Dosya okunamadı", "Could not read file"))
    val isJpeg = input.size > 2 && input[0] == 0xFF.toByte() && input[1] == 0xD8.toByte()

    val output = when (mode) {
        "JPEG → JXL" -> {
            require(isJpeg) { tr("JPEG değil, atlandı", "Not a JPEG, skipped") }
            JxlCoder.Convenience.construct(input)
        }
        "JXL → JPEG" -> JxlCoder.Convenience.reconstructJPEG(input)
        else -> {
            // Hareketli görseller atlanır: yalnız ilk kare kaydedilirdi
            val isJxl = file.name.endsWith(".jxl", ignoreCase = true)
            val head = String(input, 0, minOf(input.size, 65536), Charsets.ISO_8859_1)
            var animated = "avis" in head.take(32) ||
                    (head.startsWith("\u0089PNG") && "acTL" in head) ||
                    (Build.VERSION.SDK_INT < 28 && (head.startsWith("GIF8") || "ANIM" in head.take(64)))
            if (isJxl) animated = JxlAnimatedImage(input).use { it.numberOfFrames > 1 }
            require(!animated) { tr("Animasyon aktarılamadı, ileriki sürümde eklenecek", "Animation not converted, coming in a later version") }
            val bitmap = if (isJxl) {
                JxlCoder.decode(input)
            } else if (Build.VERSION.SDK_INT >= 28) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, file.uri)) { decoder, info, _ ->
                    animated = info.isAnimated
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                BitmapFactory.decodeByteArray(input, 0, input.size) ?: error(tr("Görsel açılamadı", "Could not open image"))
            }
            // GIF ve WebP'nin hareketli olduğunu çözücü söylüyor
            require(!animated) { tr("Animasyon aktarılamadı, ileriki sürümde eklenecek", "Animation not converted, coming in a later version") }
            encodePixels(resize(bitmap, scale), mode, quality, effort, lossless)
        }
    }

    val (ext, mime) = when (mode) {
        "JXL → JPEG", "JPEG" -> "jpg" to "image/jpeg"
        "PNG" -> "png" to "image/png"
        "WebP" -> "webp" to "image/webp"
        "AVIF" -> "avif" to "image/avif"
        else -> "jxl" to "application/octet-stream"
    }
    val base = file.name.substringBeforeLast('.')
    val sourceDir = if (nextToSource) sourcePath(context, file.uri)?.let { File(it).parentFile } else null
    val target = if (sourceDir != null) {
        Uri.fromFile(freeFile(sourceDir, base, ext))
    } else {
        val tree = folder ?: error(tr("Kaynak klasör bulunamadı, bir kayıt klasörü seç", "Source folder not found, choose a save folder"))
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        DocumentsContract.createDocument(resolver, parent, mime, "$base.$ext") ?: error(tr("Dosya oluşturulamadı", "Could not create file"))
    }
    val date = resolver.query(file.uri, arrayOf(DocumentsContract.Document.COLUMN_LAST_MODIFIED), null, null, null)
        ?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L
    val pixels = mode != "JPEG → JXL" && mode != "JXL → JPEG"
    var note = if (nextToSource && sourceDir == null) tr(" • seçili klasöre kaydedildi", " • saved to the selected folder") else ""
    var exifSafe = true
    var exifError = ""
    var values = emptyList<Pair<String, String>>()
    var data = output
    if (pixels && keepExif) {
        val source = runCatching { ExifInterface(ByteArrayInputStream(input)) }.getOrNull()
        values = exifTags.mapNotNull { tag -> source?.getAttribute(tag)?.let { tag to it } }
        // Android bazı HEIC dosyalarını okuyamıyor: Exif öğesini kendimiz çıkarıyoruz
        if (values.isEmpty()) {
            val own = runCatching { ExifInterface(ByteArrayInputStream(tiffAsJpeg(heifTiff(input)!!))) }.getOrNull()
            values = exifTags.mapNotNull { tag -> own?.getAttribute(tag)?.let { tag to it } }
        }
        // Enlem var ama yönü boşsa Android konumu sıfırlamış demektir: sahte 0,0 yazma
        if (values.any { it.first == ExifInterface.TAG_GPS_LATITUDE } &&
            values.none { it.first == ExifInterface.TAG_GPS_LATITUDE_REF && it.second.isNotBlank() }
        ) {
            values = values.filterNot { it.first.startsWith("GPS") }
            exifSafe = false
            exifError = tr("konum Android tarafından gizlendi", "location hidden by Android")
        }
        // JXL: EXIF kutusunu dosyaya kendimiz ekliyoruz
        if (mode == "JXL" && values.isNotEmpty()) {
            runCatching { jxlWithExif(output, buildExif(context, values)) }
                .onSuccess { data = it }
                .onFailure { exifSafe = false; exifError = "$mode: ${it.javaClass.simpleName} ${it.message}" }
        }
        // AVIF: aynı şekilde kendimiz ekliyoruz; olmazsa dosya EXIF'siz kalır
        if (mode == "AVIF" && values.isNotEmpty()) {
            runCatching { avifWithExif(output, buildExif(context, values)) }
                .onSuccess { data = it }
                .onFailure { exifSafe = false; exifError = "$mode: ${it.javaClass.simpleName} ${it.message}" }
        }
    }
    resolver.openOutputStream(target)?.use { it.write(data) } ?: error(tr("Yazılamadı", "Could not write"))

    if (pixels && keepExif) {
        val unreadable = file.name.endsWith(".jxl", true) || file.name.endsWith(".avif", true)
        val heic = file.name.endsWith(".heic", true) || file.name.endsWith(".heif", true)
        // Hiçbir bilgi okunamadıysa sessiz geçme, orijinali de koru
        if (values.isEmpty() && (unreadable || heic)) {
            exifSafe = false
            exifError = "$mode: " + tr("kaynakta EXIF okunamadı", "no EXIF readable in source")
        }
        if (mode in listOf("JPEG", "PNG", "WebP") && values.isNotEmpty()) {
            exifSafe = exifSafe && runCatching {
                resolver.openFileDescriptor(target, "rw")!!.use { fd ->
                    val out = ExifInterface(fd.fileDescriptor)
                    values.forEach { (tag, value) -> out.setAttribute(tag, value) }
                    out.saveAttributes()
                }
            }.onFailure { exifError = "$mode: ${it.javaClass.simpleName} ${it.message}" }.isSuccess
        }
        if (!exifSafe) note += tr(" • EXIF aktarılamadı", " • EXIF not transferred") +
                " [${exifError.ifEmpty { "$mode: " + tr("kaynak okunamıyor", "source unreadable") }}]"
    }

    val path = pathOf(target)
    // Galeriler AVIF/JXL içindeki EXIF'i okumayıp dosya tarihini gösteriyor:
    // bu ikisinde dosya tarihini çekim tarihi yapıyoruz
    val taken = if (keepExif && (ext == "avif" || ext == "jxl")) takenTime(input, values.toMap()) else null
    val fileDate = taken ?: date
    if (fileDate <= 0L || path == null || !File(path).setLastModified(fileDate)) note += tr(" • tarih korunamadı", " • date not preserved")

    // Yeni dosya galeride hemen görünsün
    if (sourceDir != null && path != null) MediaScannerConnection.scanFile(context, arrayOf(path), null, null)

    // HDR (gain map) piksel dönüştürmede kayboluyor: orijinali koru
    val hdr = pixels && String(input, Charsets.ISO_8859_1).let { "hdrgm" in it || "21496" in it }
    if (hdr) note += tr(" • HDR aktarılmadı", " • HDR not transferred")

    return Result(data.size, note, target, !hdr && exifSafe)
}
