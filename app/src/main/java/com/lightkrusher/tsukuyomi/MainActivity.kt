package com.lightkrusher.tsukuyomi

import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku
import kotlin.math.cos
import kotlin.math.sin

// Palet Warna 2.5D Hitam-Emas & Mugen Tsukuyomi
val ObsidianBlack = Color(0xFF09090B)
val CardDark = Color(0xFF141418)
val CardElevated = Color(0xFF1C1C22)
val GoldPrimary = Color(0xFFD4AF37)
val GoldBright = Color(0xFFF5D061)
val GoldDim = Color(0xFF6E5A1E)
val TsukuyomiRed = Color(0xFFDC2626)
val TsukuyomiGlow = Color(0xFF991B1B)
val TextPrimary = Color(0xFFF4F4F6)
val TextSecondary = Color(0xFF9CA3AF)

class MainActivity : ComponentActivity() {
    private val binderListener = Shizuku.OnBinderReceivedListener {}
    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addBinderReceivedListener(binderListener)
        Shizuku.addRequestPermissionResultListener(permissionListener)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = ObsidianBlack,
                    surface = CardDark,
                    primary = GoldPrimary,
                    onPrimary = ObsidianBlack,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                LightTsukuyomiApp()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeRequestPermissionResultListener(permissionListener)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightTsukuyomiApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentLang by remember { mutableStateOf(AppLanguage.ID) }
    val strings = remember(currentLang) { LocalizationManager.getStrings(currentLang) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var shizukuReady by remember { mutableStateOf(ShizukuExecutor.isPermissionGranted()) }
    val deviceInfo = remember { ShizukuExecutor.getDeviceInfo(context) }

    val activeStates = remember { mutableStateMapOf<String, Boolean>() }
    val favoriteIds = remember { mutableStateListOf("perf_mode", "dns_adguard") }
    var selectedLearnMoreItem by remember { mutableStateOf<TweakItem?>(null) }

    // Daftar Tab Bawah (Bisa Digeser Kiri-Kanan)
    val navItems = listOf(
        Pair(strings.tabHome, Icons.Rounded.Home),
        Pair(strings.tabGame, Icons.Rounded.SportsEsports),
        Pair(strings.tabSystem, Icons.Rounded.Tune),
        Pair(strings.tabNetwork, Icons.Rounded.Wifi),
        Pair(strings.tabDebloater, Icons.Rounded.DeleteSweep),
        Pair(strings.tabInspector, Icons.Rounded.Terminal),
        Pair(strings.tabAbout, Icons.Rounded.Person)
    )

    // Auto-refresh status izin Shizuku
    LaunchedEffect(Unit) {
        while (true) {
            shizukuReady = ShizukuExecutor.isPermissionGranted()
            delay(2000)
        }
    }

    fun executeTweak(item: TweakItem, enable: Boolean) {
        scope.launch {
            val cmd = if (enable) item.enableCmd else item.disableCmd
            val (success, msg) = ShizukuExecutor.runCommand(cmd)
            if (success) {
                activeStates[item.id] = enable
                Toast.makeText(context, "✓ ${item.title}: ${if (enable) "ON" else "OFF"}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.96f), ObsidianBlack)
                        )
                    )
            ) {
                // Banner Status Shizuku Melayang
                if (!shizukuReady) {
                    Surface(
                        onClick = {
                            if (ShizukuExecutor.isShizukuAvailable()) {
                                ShizukuExecutor.requestPermission()
                            } else {
                                Toast.makeText(context, "Buka aplikasi Shizuku dan aktifkan layanan terlebih dahulu!", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF221A08),
                        border = BorderStroke(1.dp, GoldPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = GoldBright)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.shizukuDisconnected, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(strings.shizukuTapToGrant, color = TextSecondary, fontSize = 11.sp)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = GoldPrimary)
                        }
                    }
                }

                // Bottom Navigation Bar 2.5D Bisa Digeser Kiri-Kanan
                ScrollableGoldBottomBar(
                    items = navItems,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            // Header Utama + Bulan Mugen Tsukuyomi 2.5D Berputar
            TsukuyomiHeader(title = strings.appTitle, subtitle = strings.appSubtitle)

            // Search Bar Global
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = { Text(strings.searchHint, color = TextSecondary, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = GoldDim.copy(alpha = 0.5f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Jika user sedang mengetik di Search Bar, tampilkan hasil dari semua kategori
            if (searchQuery.isNotBlank()) {
                val filtered = TweaksRepository.allTweaks.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                            it.subtitle.contains(searchQuery, ignoreCase = true) ||
                            it.subCategory.contains(searchQuery, ignoreCase = true)
                }
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
items(filtered) { item ->
TweakFeatureCard(
item = item,
isActive = activeStates[item.id] == true,
strings = strings,
onToggle = { executeTweak(item, it) },
onLearnMore = { selectedLearnMoreItem = item }
)
}
}
} else {
// Konten Per Tab (Semua memakai LazyColumn dengan bottom padding besar agar anti-mentok)
when (selectedTab) {
0 -> HomeDashboardTab(
deviceInfo = deviceInfo,
shizukuReady = shizukuReady,
strings = strings,
activeStates = activeStates,
favoriteIds = favoriteIds,
onApplyProfile = { cmds, label ->
scope.launch {
val (ok, msg) = ShizukuExecutor.runCommand(cmds)
Toast.makeText(context, if (ok) "✓ $label Diterapkan!" else msg, Toast.LENGTH_SHORT).show()
}
},
onToggleTweak = { item, enable -> executeTweak(item, enable) },
onLearnMore = { selectedLearnMoreItem = it }
)
1 -> GameEngineTab(
strings = strings,
activeStates = activeStates,
onToggleTweak = { item, enable -> executeTweak(item, enable) },
onLearnMore = { selectedLearnMoreItem = it }
)
2 -> TweakListTab(
tab = TweakTab.SYSTEM,
strings = strings,
activeStates = activeStates,
onToggleTweak = { item, enable -> executeTweak(item, enable) },
onLearnMore = { selectedLearnMoreItem = it }
)
3 -> TweakListTab(
tab = TweakTab.NETWORK,
strings = strings,
activeStates = activeStates,
onToggleTweak = { item, enable -> executeTweak(item, enable) },
onLearnMore = { selectedLearnMoreItem = it }
)
4 -> DebloaterTab(strings = strings)
5 -> SystemInspectorTab()
6 -> AboutDevTab(
currentLang = currentLang,
strings = strings,
onLanguageChange = { currentLang = it }
)
}
}
}
// Modal Bottom Sheet untuk tombol "Learn more >"
selectedLearnMoreItem?.let { item ->
val isFav = favoriteIds.contains(item.id)
ModalBottomSheet(
onDismissRequest = { selectedLearnMoreItem = null },
containerColor = CardDark,
contentColor = TextPrimary
) {
Column(
modifier = Modifier
.fillMaxWidth()
.verticalScroll(rememberScrollState())
.padding(horizontal = 20.dp, vertical = 12.dp)
) {
Row(verticalAlignment = Alignment.CenterVertically) {
Icon(item.icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
Spacer(modifier = Modifier.width(12.dp))
Column {
Text(item.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GoldBright)
Text(
text = if (activeStates[item.id] == true) "ON • ${strings.activeStatus}" else "OFF • ${strings.inactiveStatus}",
fontSize = 12.sp,
color = if (activeStates[item.id] == true) Color(0xFF4ADE80) else TextSecondary
)
}
}
Spacer(modifier = Modifier.height(16.dp))
DetailSection(strings.whatChanged, item.whatChanged)
DetailSection(strings.whatYouFeel, item.whatYouFeel)
DetailSection(strings.whenItWorks, item.whenItWorks)
DetailSection(strings.caution, item.caution, titleColor = GoldBright)
DetailSection(strings.howToRevert, item.howToRevert)
// Badge Efek
Surface(
shape = RoundedCornerShape(8.dp),
color = Color(0xFF142E1D),
border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.5f))
) {
Text(
text = "▲ ${item.effectBadge}",
color = Color(0xFF4ADE80),
fontSize = 12.sp,
fontWeight = FontWeight.SemiBold,
modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
)
}
Spacer(modifier = Modifier.height(16.dp))
// Tombol Tambah/Hapus Favorit
OutlinedButton(
onClick = {
if (isFav) favoriteIds.remove(item.id) else favoriteIds.add(item.id)
},
modifier = Modifier.fillMaxWidth(),
border = BorderStroke(1.dp, GoldPrimary),
shape = RoundedCornerShape(14.dp)
) {
Icon(
if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
contentDescription = null,
tint = GoldBright
)
Spacer(modifier = Modifier.width(8.dp))
Text(
if (isFav) strings.removeFromFavorite else strings.addToFavorite,
color = GoldBright
)
}
Spacer(modifier = Modifier.height(10.dp))
Button(
onClick = { selectedLearnMoreItem = null },
modifier = Modifier.fillMaxWidth(),
colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
shape = RoundedCornerShape(14.dp)
) {
Text(strings.closeBtn, color = ObsidianBlack, fontWeight = FontWeight.Bold)
}
Spacer(modifier = Modifier.height(24.dp))
}
}
}
}
}
// ==================== KOMPONEN BULAN MUGEN TSUKUYOMI 2.5D ====================
@Composable
fun TsukuyomiHeader(title: String, subtitle: String) {
val infiniteTransition = rememberInfiniteTransition(label = "tsukuyomi")
val rotation by infiniteTransition.animateFloat(
initialValue = 0f,
targetValue = 360f,
animationSpec = infiniteRepeatable(
animation = tween(durationMillis = 22000, easing = LinearEasing),
repeatMode = RepeatMode.Restart
),
label = "moon_spin"
)
val pulse by infiniteTransition.animateFloat(
initialValue = 0.85f,
targetValue = 1.12f,
animationSpec = infiniteRepeatable(
animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
repeatMode = RepeatMode.Reverse
),
label = "moon_pulse"
)
Row(
modifier = Modifier
.fillMaxWidth()
.padding(horizontal = 18.dp, vertical = 12.dp),
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.SpaceBetween
) {
Column(modifier = Modifier.weight(1f)) {
Text(
text = title,
fontSize = 22.sp,
fontWeight = FontWeight.ExtraBold,
letterSpacing = 1.5.sp,
color = GoldBright
)
Text(
text = subtitle,
fontSize = 12.sp,
color = TextSecondary
)
}
// Canvas Bulan Mugen Tsukuyomi 2.5D Berputar
Box(
modifier = Modifier
.size(64.dp)
.graphicsLayer {
scaleX = pulse
scaleY = pulse
},
contentAlignment = Alignment.Center
) {
Canvas(modifier = Modifier.fillMaxSize()) {
val center = Offset(size.width / 2f, size.height / 2f)
val radius = size.minDimension / 2.3f
// Aura merah berpendar
drawCircle(
brush = Brush.radialGradient(
colors = listOf(TsukuyomiRed.copy(alpha = 0.85f), TsukuyomiGlow.copy(alpha = 0.35f), Color.Transparent),
center = center,
radius = radius * 1.35f
),
radius = radius * 1.35f,
center = center
)
// Lingkaran inti Bulan Merah
drawCircle(
color = TsukuyomiRed,
radius = radius,
center = center
)
// Cincin Rinnegan & 9 Tomoe Berputar
rotate(degrees = rotation, pivot = center) {
drawCircle(
color = ObsidianBlack,
radius = radius * 0.72f,
center = center,
style = Stroke(width = 2.dp.toPx())
)
drawCircle(
color = ObsidianBlack,
radius = radius * 0.42f,
center = center,
style = Stroke(width = 2.dp.toPx())
)
// Pupil tengah
drawCircle(
color = ObsidianBlack,
radius = radius * 0.14f,
center = center
)
// 6 Tomoe luar
for (i in 0 until 6) {
val angleRad = Math.toRadians((i * 60).toDouble())
val tx = center.x + (radius * 0.72f * cos(angleRad)).toFloat()
val ty = center.y + (radius * 0.72f * sin(angleRad)).toFloat()
drawCircle(color = ObsidianBlack, radius = 3.2.dp.toPx(), center = Offset(tx, ty))
}
// 3 Tomoe dalam
for (i in 0 until 3) {
val angleRad = Math.toRadians((i * 120 + 30).toDouble())
val tx = center.x + (radius * 0.42f * cos(angleRad)).toFloat()
val ty = center.y + (radius * 0.42f * sin(angleRad)).toFloat()
drawCircle(color = ObsidianBlack, radius = 2.8.dp.toPx(), center = Offset(tx, ty))
}
}
}
}
}
}
// ==================== BOTTOM BAR GESER KIRI-KANAN ====================
@Composable
fun ScrollableGoldBottomBar(
items: List<Pair<String, ImageVector>>,
selectedIndex: Int,
onSelect: (Int) -> Unit
) {
val listState = rememberLazyListState()
LaunchedEffect(selectedIndex) {
listState.animateScrollToItem(selectedIndex)
}
Surface(
modifier = Modifier
.fillMaxWidth()
.padding(horizontal = 12.dp, vertical = 8.dp)
.shadow(12.dp, RoundedCornerShape(24.dp)),
shape = RoundedCornerShape(24.dp),
color = CardElevated,
border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(GoldDim, GoldBright, GoldDim)))
) {
LazyRow(
state = listState,
modifier = Modifier.fillMaxWidth(),
contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
itemsIndexed(items) { index, (label, icon) ->
val selected = index == selectedIndex
Surface(
onClick = { onSelect(index) },
shape = RoundedCornerShape(16.dp),
color = if (selected) GoldPrimary else Color.Transparent
) {
Row(
modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
verticalAlignment = Alignment.CenterVertically
) {
Icon(
imageVector = icon,
contentDescription = label,
tint = if (selected) ObsidianBlack else GoldPrimary,
modifier = Modifier.size(20.dp)
)
Spacer(modifier = Modifier.width(6.dp))
Text(
text = label,
color = if (selected) ObsidianBlack else TextPrimary,
fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
fontSize = 12.sp
)
}
}
}
}
}
}
// ==================== TAB 1: DASHBOARD HOME ====================
@Composable
fun HomeDashboardTab(
deviceInfo: DeviceInfo,
shizukuReady: Boolean,
strings: AppStrings,
activeStates: Map<String, Boolean>,
favoriteIds: List<String>,
onApplyProfile: (String, String) -> Unit,
onToggleTweak: (TweakItem, Boolean) -> Unit,
onLearnMore: (TweakItem) -> Unit
) {
val activeCount = activeStates.count { it.value }
val progressPercent = ((activeCount.toFloat() / TweaksRepository.allTweaks.size) * 100).toInt().coerceIn(15, 100)
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(14.dp)
) {
// Kartu Info Perangkat + Lingkaran Progres 2.5D
item {
Gold25DCard {
Row(
modifier = Modifier.fillMaxWidth(),
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.SpaceBetween
) {
Column(modifier = Modifier.weight(1f)) {
Text(deviceInfo.model, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GoldBright)
Text("${deviceInfo.deviceCode} • Android ${deviceInfo.androidVersion}", fontSize = 12.sp, color = TextSecondary)
Spacer(modifier = Modifier.height(8.dp))
Text("SoC: ${deviceInfo.socHardware}", fontSize = 12.sp, color = TextPrimary)
Text("RAM: ${deviceInfo.totalRamGb} • Layar: ${deviceInfo.refreshRateHz} Hz", fontSize = 12.sp, color = TextPrimary)
Text(
"Suhu Baterai: ${deviceInfo.batteryTemp}°C (${deviceInfo.batteryLevel}%)",
fontSize = 12.sp,
color = if (deviceInfo.batteryTemp > 40f) TsukuyomiRed else Color(0xFF4ADE80)
)
}
// Cincin Progres Optimasi (Persis gaya gambar referensi)
Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
CircularProgressIndicator(
progress = { progressPercent / 100f },
modifier = Modifier.fillMaxSize(),
color = GoldBright,
trackColor = GoldDim.copy(alpha = 0.25f),
strokeWidth = 7.dp
)
Column(horizontalAlignment = Alignment.CenterHorizontally) {
Text("$progressPercent%", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GoldBright)
Text("ACTIVE", fontSize = 9.sp, color = TextSecondary)
}
}
}
}
}
// Ready Profiles (Battery, Balance, Maximum, Safe Mode)
item {
Text(strings.readyProfiles, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldBright)
Spacer(modifier = Modifier.height(8.dp))
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
ProfileButton(
modifier = Modifier.weight(1f),
title = strings.profileBattery,
icon = Icons.Rounded.BatterySaver,
onClick = {
onApplyProfile(
"settings put global low_power 1 && settings put system peak_refresh_rate 60.0",
strings.profileBattery
)
}
)
ProfileButton(
modifier = Modifier.weight(1f),
title = strings.profileBalance,
icon = Icons.Rounded.Balance,
onClick = {
onApplyProfile(
"settings put global low_power 0 && settings put system peak_refresh_rate 90.0",
strings.profileBalance
)
}
)
}
Spacer(modifier = Modifier.height(8.dp))
Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
ProfileButton(
modifier = Modifier.weight(1f),
title = strings.profileMax,
icon = Icons.Rounded.Whatshot,
onClick = {
onApplyProfile(
"cmd power set-fixed-performance-mode-enabled true && settings put system peak_refresh_rate 120.0 && settings put global window_animation_scale 0.0",
strings.profileMax
)
}
)
ProfileButton(
modifier = Modifier.weight(1f),
title = strings.profileSafe,
icon = Icons.Rounded.Shield,
onClick = {
onApplyProfile(
"cmd power set-fixed-performance-mode-enabled false && settings put global low_power 0 && settings put global window_animation_scale 1.0 && settings put global transition_animation_scale 1.0 && settings put global animator_duration_scale 1.0 && wm density reset",
strings.profileSafe
)
}
)
}
}
// Bagian Favorit
item {
Text(strings.favorites, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldBright)
}
val favItems = TweaksRepository.allTweaks.filter { favoriteIds.contains(it.id) }
if (favItems.isEmpty()) {
item {
Gold25DCard {
Text(strings.favoritesEmpty, fontSize = 12.sp, color = TextSecondary)
}
}
} else {
items(favItems) { item ->
TweakFeatureCard(
item = item,
isActive = activeStates[item.id] == true,
strings = strings,
onToggle = { onToggleTweak(item, it) },
onLearnMore = { onLearnMore(item) }
)
}
}
}
}
// ==================== TAB 2: GAME ENGINE + DPI AUTO-REVERT 15 DETIK ====================
@Composable
fun GameEngineTab(
strings: AppStrings,
activeStates: Map<String, Boolean>,
onToggleTweak: (TweakItem, Boolean) -> Unit,
onLearnMore: (TweakItem) -> Unit
) {
val context = LocalContext.current
val scope = rememberCoroutineScope()
var dpiInput by remember { mutableStateOf("411") }
var revertCountdown by remember { mutableIntStateOf(0) }
// Timer Auto-Revert 15 Detik (Persis fitur keamanan VOID ADB!)
LaunchedEffect(revertCountdown) {
if (revertCountdown > 0) {
delay(1000L)
revertCountdown -= 1
if (revertCountdown == 0) {
ShizukuExecutor.runCommand("wm density reset")
Toast.makeText(context, "DPI dikembalikan otomatis demi keamanan!", Toast.LENGTH_SHORT).show()
}
}
}
val gameTweaks = TweaksRepository.allTweaks.filter { it.tab == TweakTab.GAME }
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
// Kartu DPI Kustom dengan Timer 15 Detik
item {
Gold25DCard {
Text(strings.customDpiTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldBright)
Text(
"Nilai aman: 320 - 520. Otomatis kembali dalam 15 detik jika tidak dikonfirmasi.",
fontSize = 11.sp,
color = TextSecondary
)
Spacer(modifier = Modifier.height(10.dp))
OutlinedTextField(
value = dpiInput,
onValueChange = { dpiInput = it.filter { ch -> ch.isDigit() } },
modifier = Modifier.fillMaxWidth(),
singleLine = true,
label = { Text("DPI (Contoh: 411 / 450)") }
)
Spacer(modifier = Modifier.height(10.dp))
if (revertCountdown > 0) {
Button(
onClick = {
revertCountdown = 0
Toast.makeText(context, "✓ DPI Permanen Disimpan!", Toast.LENGTH_SHORT).show()
},
modifier = Modifier.fillMaxWidth(),
colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
) {
Text("Simpan Permanen (${revertCountdown}d tersisa)", color = ObsidianBlack, fontWeight = FontWeight.Bold)
}
} else {
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
Button(
onClick = {
val dpiVal = dpiInput.toIntOrNull()
if (dpiVal != null && dpiVal in 200..650) {
scope.launch {
val (ok, _) = ShizukuExecutor.runCommand("wm density $dpiVal")
if (ok) revertCountdown = 15
}
} else {
Toast.makeText(context, "Masukkan angka DPI antara 200 - 650", Toast.LENGTH_SHORT).show()
}
},
modifier = Modifier.weight(1f),
colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
) {
Text(strings.applyDpi, color = ObsidianBlack, fontWeight = FontWeight.Bold)
}
OutlinedButton(
onClick = {
scope.launch {
ShizukuExecutor.runCommand("wm density reset")
Toast.makeText(context, "✓ DPI Dikembalikan ke Asli", Toast.LENGTH_SHORT).show()
}
},
modifier = Modifier.weight(1f),
border = BorderStroke(1.dp, GoldPrimary)
) {
Text(strings.resetDpi, color = GoldBright)
}
}
}
}
}
items(gameTweaks) { item ->
TweakFeatureCard(
item = item,
isActive = activeStates[item.id] == true,
strings = strings,
onToggle = { onToggleTweak(item, it) },
onLearnMore = { onLearnMore(item) }
)
}
}
}
// ==================== TAB 3 & 4: LIST FITUR SYSTEM & NETWORK ====================
@Composable
fun TweakListTab(
tab: TweakTab,
strings: AppStrings,
activeStates: Map<String, Boolean>,
onToggleTweak: (TweakItem, Boolean) -> Unit,
onLearnMore: (TweakItem) -> Unit
) {
val list = TweaksRepository.allTweaks.filter { it.tab == tab }
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
items(list) { item ->
TweakFeatureCard(
item = item,
isActive = activeStates[item.id] == true,
strings = strings,
onToggle = { onToggleTweak(item, it) },
onLearnMore = { onLearnMore(item) }
)
}
}
}
// ==================== TAB 5: SMART DEBLOATER NON-ROOT ====================
@Composable
fun DebloaterTab(strings: AppStrings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf(listOf<AppItem>()) }
    var filterText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = ShizukuExecutor.getInstalledApps(context)
    }

    val shownApps: List<AppItem> = apps.filter { item ->
        item.name.contains(filterText, ignoreCase = true) ||
                item.packageName.contains(filterText, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Filter nama aplikasi / package...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        items(items = shownApps, key = { it.packageName }) { appItem: AppItem ->
            var enabledState by remember { mutableStateOf(appItem.isEnabled) }
            Gold25DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appItem.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = appItem.packageName,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = enabledState,
                        onCheckedChange = { newState ->
                            scope.launch {
                                val cmd = if (newState) "pm enable ${appItem.packageName}" else "pm disable-user --user 0 ${appItem.packageName}"
                                val (ok, msg) = ShizukuExecutor.runCommand(cmd)
                                if (ok) {
                                    enabledState = newState
                                    Toast.makeText(context, "${appItem.name}: ${if (newState) "Aktif" else "Dibekukan"}", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = GoldBright)
                    )
                }
            }
        }
    }
}

// ==================== TAB 6: SYSTEM SETTINGS INSPECTOR ====================
@Composable
fun SystemInspectorTab() {
val scope = rememberCoroutineScope()
var namespace by remember { mutableStateOf("global") }
var dumpOutput by remember { mutableStateOf("Pilih kategori (system / global / secure) untuk memuat semua pengaturan rahasia HP...") }
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
item {
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
listOf("system", "global", "secure").forEach { ns ->
Button(
onClick = {
namespace = ns
scope.launch {
val (_, out) = ShizukuExecutor.runCommand("settings list $ns")
dumpOutput = out.ifBlank { "Tidak ada data atau Shizuku belum terhubung." }
}
},
modifier = Modifier.weight(1f),
colors = ButtonDefaults.buttonColors(
containerColor = if (namespace == ns) GoldPrimary else CardElevated
)
) {
Text(ns.uppercase(), color = if (namespace == ns) ObsidianBlack else GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
}
}
}
}
item {
Gold25DCard {
Text(dumpOutput, fontSize = 11.sp, color = TextPrimary, lineHeight = 16.sp)
}
}
}
}
// ==================== TAB 7: ABOUT, 8 BAHASA & PROFIL DEV (Dev.png) ====================
@Composable
fun AboutDevTab(
currentLang: AppLanguage,
strings: AppStrings,
onLanguageChange: (AppLanguage) -> Unit
) {
val context = LocalContext.current
val devDrawableId = remember {
context.resources.getIdentifier("dev", "drawable", context.packageName)
}
val infiniteTransition = rememberInfiniteTransition(label = "dev_ring")
val ringAngle by infiniteTransition.animateFloat(
initialValue = 0f,
targetValue = 360f,
animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
label = "ring_spin"
)
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
verticalArrangement = Arrangement.spacedBy(16.dp),
horizontalAlignment = Alignment.CenterHorizontally
) {
// Foto Profil Dev di Tengah Atas dengan Cincin Emas 2.5D Berputar
item {
Gold25DCard {
Column(
modifier = Modifier.fillMaxWidth(),
horizontalAlignment = Alignment.CenterHorizontally
) {
Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
Canvas(modifier = Modifier.fillMaxSize()) {
rotate(ringAngle) {
drawCircle(
brush = Brush.sweepGradient(
listOf(GoldBright, TsukuyomiRed, GoldDim, GoldBright)
),
style = Stroke(width = 4.dp.toPx())
)
}
}
if (devDrawableId != 0) {
Image(
painter = painterResource(id = devDrawableId),
contentDescription = "Developer Avatar",
contentScale = ContentScale.Crop,
modifier = Modifier
.size(108.dp)
.clip(CircleShape)
)
} else {
// Fallback otomatis memakai Avatar GitHub LIGHTKRUSHER jika Dev.png belum di-upload
AsyncImage(
model = "github.com",
contentDescription = "LIGHTKRUSHER Avatar",
contentScale = ContentScale.Crop,
modifier = Modifier
.size(108.dp)
.clip(CircleShape)
)
}
}
Spacer(modifier = Modifier.height(12.dp))
Text("LIGHTKRUSHER", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = 2.sp, color = GoldBright)
Text("LEAD ANDROID SYSTEM ARCHITECT", fontSize = 11.sp, color = TextSecondary)
Spacer(modifier = Modifier.height(8.dp))
Surface(
shape = RoundedCornerShape(10.dp),
color = Color(0xFF261E0A),
border = BorderStroke(1.dp, GoldPrimary)
) {
Text(
text = "LIGHT TSUKUYOMI • v5.1.0",
color = GoldBright,
fontWeight = FontWeight.Bold,
fontSize = 12.sp,
modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
)
}
}
}
}
// Kotak Catatan Developer
item {
Gold25DCard {
Text(strings.devNotesTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldBright)
Spacer(modifier = Modifier.height(8.dp))
Text(strings.devNotesContent, fontSize = 13.sp, color = TextPrimary, lineHeight = 19.sp)
}
}
// Pengaturan 8 Bahasa
item {
Gold25DCard {
Text(strings.languageTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldBright)
Spacer(modifier = Modifier.height(10.dp))
AppLanguage.values().forEach { lang ->
val isSelected = lang == currentLang
Surface(
onClick = { onLanguageChange(lang) },
modifier = Modifier
.fillMaxWidth()
.padding(vertical = 4.dp),
shape = RoundedCornerShape(12.dp),
color = if (isSelected) GoldPrimary.copy(alpha = 0.2f) else CardElevated,
border = BorderStroke(1.dp, if (isSelected) GoldBright else Color.Transparent)
) {
Row(
modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
verticalAlignment = Alignment.CenterVertically
) {
Text(lang.flag, fontSize = 18.sp)
Spacer(modifier = Modifier.width(12.dp))
Text(
text = lang.displayName,
color = if (isSelected) GoldBright else TextPrimary,
fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
modifier = Modifier.weight(1f)
)
if (isSelected) {
Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GoldBright)
}
}
}
}
}
}
}
}
// ==================== KOMPONEN KARTU 2.5D & HELPER ====================
@Composable
fun Gold25DCard(content: @Composable ColumnScope.() -> Unit) {
Surface(
modifier = Modifier
.fillMaxWidth()
.graphicsLayer {
shadowElevation = 14.dp.toPx()
shape = RoundedCornerShape(20.dp)
clip = true
},
shape = RoundedCornerShape(20.dp),
color = CardDark,
border = BorderStroke(1.dp, Brush.linearGradient(listOf(GoldPrimary.copy(alpha = 0.7f), GoldDim.copy(alpha = 0.2f))))
) {
Column(modifier = Modifier.padding(16.dp), content = content)
}
}
@Composable
fun TweakFeatureCard(
item: TweakItem,
isActive: Boolean,
strings: AppStrings,
onToggle: (Boolean) -> Unit,
onLearnMore: () -> Unit
) {
Gold25DCard {
Row(verticalAlignment = Alignment.CenterVertically) {
Surface(
shape = RoundedCornerShape(14.dp),
color = if (isActive) GoldPrimary.copy(alpha = 0.2f) else CardElevated,
modifier = Modifier.size(44.dp)
) {
Box(contentAlignment = Alignment.Center) {
Icon(item.icon, contentDescription = null, tint = GoldBright)
}
}
Spacer(modifier = Modifier.width(12.dp))
Column(modifier = Modifier.weight(1f)) {
Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
Spacer(modifier = Modifier.height(2.dp))
Surface(
shape = RoundedCornerShape(6.dp),
color = if (isActive) Color(0xFF142E1D) else CardElevated
) {
Text(
text = if (isActive) strings.activeStatus else strings.inactiveStatus,
color = if (isActive) Color(0xFF4ADE80) else TextSecondary,
fontSize = 10.sp,
fontWeight = FontWeight.Bold,
modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
)
}
Spacer(modifier = Modifier.height(4.dp))
Text(item.subtitle, fontSize = 12.sp, color = TextSecondary)
Spacer(modifier = Modifier.height(6.dp))
Text(
text = strings.learnMore,
color = GoldBright,
fontSize = 12.sp,
fontWeight = FontWeight.SemiBold,
modifier = Modifier.clickable { onLearnMore() }
)
}
Spacer(modifier = Modifier.width(8.dp))
Switch(
checked = isActive,
onCheckedChange = onToggle,
colors = SwitchDefaults.colors(
checkedThumbColor = ObsidianBlack,
checkedTrackColor = GoldBright,
uncheckedThumbColor = TextSecondary,
uncheckedTrackColor = CardElevated
)
)
}
}
}
@Composable
fun ProfileButton(modifier: Modifier = Modifier, title: String, icon: ImageVector, onClick: () -> Unit) {
Surface(
onClick = onClick,
modifier = modifier,
shape = RoundedCornerShape(16.dp),
color = CardDark,
border = BorderStroke(1.dp, GoldDim)
) {
Row(
modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.Center
) {
Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
Spacer(modifier = Modifier.width(8.dp))
Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
}
}
}
@Composable
fun DetailSection(title: String, body: String, titleColor: Color = TextPrimary) {
Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = titleColor)
Spacer(modifier = Modifier.height(2.dp))
Text(body, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
Spacer(modifier = Modifier.height(12.dp))
}
