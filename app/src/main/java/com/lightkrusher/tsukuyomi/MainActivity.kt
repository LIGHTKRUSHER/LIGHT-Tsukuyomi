package com.lightkrusher.tsukuyomi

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
import androidx.compose.ui.draw.rotate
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

val ObsidianBlack = Color(0xFF08080A)
val CardDark = Color(0xFF131317)
val CardElevated = Color(0xFF1B1B21)
val GoldPrimary = Color(0xFFD4AF37)
val GoldBright = Color(0xFFF5D061)
val GoldDim = Color(0xFF6E5A1E)
val TsukuyomiRed = Color(0xFFEF4444)
val TsukuyomiCrimson = Color(0xFF991B1B)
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
    val selectedManualMap = remember { mutableStateMapOf<String, String>() }
    val favoriteIds = remember { mutableStateListOf("hz_controller", "private_dns_matrix") }
    var selectedInspectItem by remember { mutableStateOf<TweakItem?>(null) }

    val navItems = listOf(
        Pair(strings.tabHome, Icons.Rounded.Home),
        Pair(strings.tabGame, Icons.Rounded.SportsEsports),
        Pair(strings.tabSystem, Icons.Rounded.Tune),
        Pair(strings.tabNetwork, Icons.Rounded.Wifi),
        Pair(strings.tabDebloater, Icons.Rounded.DeleteSweep),
        Pair(strings.tabInspector, Icons.Rounded.Terminal),
        Pair(strings.tabAbout, Icons.Rounded.Person)
    )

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

    fun executeManualOption(item: TweakItem, option: ManualOption) {
        scope.launch {
            val (success, msg) = ShizukuExecutor.runCommand(option.command)
            if (success) {
                selectedManualMap[item.id] = option.label
                activeStates[item.id] = !option.label.contains("Auto", true) &&
                        !option.label.contains("Normal", true) &&
                        !option.label.contains("Default", true) &&
                        !option.label.contains("Reset", true) &&
                        !option.label.contains("Otomatis", true)
                Toast.makeText(context, "✓ ${item.title} -> ${option.label}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        TsukuyomiAmbientLightCanvas()

        Scaffold(
            containerColor = Color.Transparent,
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
                TsukuyomiHeader(title = strings.appTitle, subtitle = strings.appSubtitle)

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
                        focusedContainerColor = CardDark.copy(alpha = 0.9f),
                        unfocusedContainerColor = CardDark.copy(alpha = 0.9f),
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = GoldDim.copy(alpha = 0.5f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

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
                                selectedManual = selectedManualMap[item.id],
                                strings = strings,
                                onToggle = { executeTweak(item, it) },
                                onSelectManual = { executeManualOption(item, it) },
                                onInspect = { selectedInspectItem = item }
                            )
                        }
                    }
                } else {
                    when (selectedTab) {
                        0 -> HomeDashboardTab(
                            deviceInfo = deviceInfo,
                            strings = strings,
                            activeStates = activeStates,
                            selectedManualMap = selectedManualMap,
                            favoriteIds = favoriteIds,
                            onApplyProfile = { cmds, label ->
                                scope.launch {
                                    val (ok, msg) = ShizukuExecutor.runCommand(cmds)
                                    Toast.makeText(context, if (ok) "✓ $label Aktif!" else msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onToggleTweak = { item, enable -> executeTweak(item, enable) },
                            onSelectManual = { item, opt -> executeManualOption(item, opt) },
                            onInspect = { selectedInspectItem = it }
                        )
                        1 -> GameEngineTab(
                            strings = strings,
                            activeStates = activeStates,
                            selectedManualMap = selectedManualMap,
                            onToggleTweak = { item, enable -> executeTweak(item, enable) },
                            onSelectManual = { item, opt -> executeManualOption(item, opt) },
                            onInspect = { selectedInspectItem = it }
                        )
                        2 -> TweakListTab(
                            tab = TweakTab.SYSTEM,
                            strings = strings,
                            activeStates = activeStates,
                            selectedManualMap = selectedManualMap,
                            onToggleTweak = { item, enable -> executeTweak(item, enable) },
                            onSelectManual = { item, opt -> executeManualOption(item, opt) },
                            onInspect = { selectedInspectItem = it }
                        )
                        3 -> TweakListTab(
                            tab = TweakTab.NETWORK,
                            strings = strings,
                            activeStates = activeStates,
                            selectedManualMap = selectedManualMap,
                            onToggleTweak = { item, enable -> executeTweak(item, enable) },
                            onSelectManual = { item, opt -> executeManualOption(item, opt) },
                            onInspect = { selectedInspectItem = it }
                        )
                        4 -> DebloaterTab()
                        5 -> SystemInspectorTab()
                        6 -> AboutDevTab(
                            currentLang = currentLang,
                            strings = strings,
                            onLanguageChange = { currentLang = it }
                        )
                    }
                }
            }
        }

        selectedInspectItem?.let { item ->
            val isFav = favoriteIds.contains(item.id)
            ModalBottomSheet(
                onDismissRequest = { selectedInspectItem = null },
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
                            Text(item.subCategory, fontSize = 12.sp, color = TextSecondary)
                        }
                    }

                    if (item.manualOptions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Pilihan Parameter Manual:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GoldBright)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(item.manualOptions) { opt ->
                                val isChosen = selectedManualMap[item.id] == opt.label
                                FilterChip(
                                    selected = isChosen,
                                    onClick = { executeManualOption(item, opt) },
                                    label = {
                                        Text(
                                            opt.label,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isChosen) ObsidianBlack else GoldBright
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldBright,
                                        containerColor = CardElevated
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("Parameter Sistem (AOSP)", item.systemParameter)
                    DetailSection("Dampak Perangkat", item.hardwareImpact)
                    DetailSection("Cakupan Aktivasi", item.activationScope)
                    DetailSection("Protokol Pemulihan", item.safetyProtocol, titleColor = GoldBright)

                                        Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            if (isFav) favoriteIds.remove(item.id) else favoriteIds.add(item.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, GoldPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = GoldBright
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isFav) "Hapus dari Favorit" else "Tambah ke Favorit",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
fun TsukuyomiAmbientLightCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "tsukuyomi")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(45000, easing = LinearEasing)),
        label = "rot"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.86f, size.height * 0.13f)
        val radius = size.minDimension * 0.25f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TsukuyomiRed.copy(alpha = 0.28f * pulse),
                    TsukuyomiCrimson.copy(alpha = 0.12f),
                    GoldPrimary.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 2.4f
            ),
            radius = radius * 2.4f,
            center = center
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFDC2626), Color(0xFF7F1D1D), Color(0xFF280505)),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        rotate(degrees = rotation, pivot = center) {
            drawCircle(
                color = Color.Black.copy(alpha = 0.55f),
                radius = radius * 0.68f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = radius * 0.38f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            for (i in 0 until 6) {
                val angle = Math.toRadians((i * 60).toDouble())
                val rRing = if (i % 2 == 0) radius * 0.68f else radius * 0.38f
                val tx = center.x + (rRing * cos(angle)).toFloat()
                val ty = center.y + (rRing * sin(angle)).toFloat()
                drawCircle(color = Color.Black.copy(alpha = 0.85f), radius = 4.dp.toPx(), center = Offset(tx, ty))
            }
        }
    }
}

@Composable
fun TsukuyomiHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(12.dp, CircleShape, spotColor = TsukuyomiRed)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(TsukuyomiCrimson, ObsidianBlack)))
                .border(1.5.dp, GoldBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = GoldBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ScrollableGoldBottomBar(
    items: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(index = maxOf(0, selectedIndex - 1))
    }

    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(items) { index, item ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) GoldPrimary else CardDark.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, if (selected) GoldBright else GoldDim.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.first,
                        tint = if (selected) ObsidianBlack else GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.first,
                        color = if (selected) ObsidianBlack else TextPrimary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DetailSection(title: String, body: String, titleColor: Color = TextPrimary) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = titleColor)
    Spacer(modifier = Modifier.height(4.dp))
    Text(body, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun TweakFeatureCard(
    item: TweakItem,
    isActive: Boolean,
    selectedManual: String?,
    strings: AppStrings,
    onToggle: (Boolean) -> Unit,
    onSelectManual: (ManualOption) -> Unit,
    onInspect: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardDark.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) GoldBright else GoldDim.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isActive) GoldPrimary.copy(alpha = 0.2f) else CardElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, contentDescription = null, tint = if (isActive) GoldBright else GoldPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f, fill = false))
                        if (item.isHot) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(color = TsukuyomiCrimson, shape = RoundedCornerShape(6.dp)) {
                                Text("HOT", color = GoldBright, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text(item.subtitle, color = TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (item.manualOptions.isEmpty()) {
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

            if (item.manualOptions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(item.manualOptions) { opt ->
                        val chosen = selectedManual == opt.label
                        FilterChip(
                            selected = chosen,
                            onClick = { onSelectManual(opt) },
                            label = {
                                Text(
                                    opt.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chosen) ObsidianBlack else TextPrimary
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldBright,
                                containerColor = CardElevated
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isActive) "● ${strings.statusActive}" else "○ ${strings.statusOff}",
                    color = if (isActive) GoldBright else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onInspect, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(strings.learnMore, color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun GameEngineTab(
    strings: AppStrings,
    activeStates: Map<String, Boolean>,
    selectedManualMap: Map<String, String>,
    onToggleTweak: (TweakItem, Boolean) -> Unit,
    onSelectManual: (TweakItem, ManualOption) -> Unit,
    onInspect: (TweakItem) -> Unit
) {
    val subCategories = listOf("All", "Engine & FPS", "Screen & Display", "Touch & Aim", "Audio & Pro")
    var selectedSub by remember { mutableStateOf("All") }
    val gameTweaks = remember(selectedSub) {
        TweaksRepository.allTweaks.filter {
            it.tab == TweakTab.GAME && (selectedSub == "All" || it.subCategory == selectedSub)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subCategories) { sub ->
                    val isSel = selectedSub == sub
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedSub = sub },
                        label = { Text(sub, fontWeight = FontWeight.Bold, color = if (isSel) ObsidianBlack else TextPrimary) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, containerColor = CardDark)
                    )
                }
            }
        }
        items(gameTweaks) { item ->
            TweakFeatureCard(
                item = item,
                isActive = activeStates[item.id] == true,
                selectedManual = selectedManualMap[item.id],
                strings = strings,
                onToggle = { onToggleTweak(item, it) },
                onSelectManual = { onSelectManual(item, it) },
                onInspect = { onInspect(item) }
            )
        }
    }
}

@Composable
fun TweakListTab(
    tab: TweakTab,
    strings: AppStrings,
    activeStates: Map<String, Boolean>,
    selectedManualMap: Map<String, String>,
    onToggleTweak: (TweakItem, Boolean) -> Unit,
    onSelectManual: (TweakItem, ManualOption) -> Unit,
    onInspect: (TweakItem) -> Unit
) {
    val list = remember(tab) { TweaksRepository.allTweaks.filter { it.tab == tab } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(list) { item ->
            TweakFeatureCard(
                item = item,
                isActive = activeStates[item.id] == true,
                selectedManual = selectedManualMap[item.id],
                strings = strings,
                onToggle = { onToggleTweak(item, it) },
                onSelectManual = { onSelectManual(item, it) },
                onInspect = { onInspect(item) }
            )
        }
    }
}

@Composable
fun AboutDevTab(
    currentLang: AppLanguage,
    strings: AppStrings,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardDark,
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Column {
                                        Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.dev_banner),
                            contentDescription = "LIGHT Krusher Dev",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, CardDark),
                                        startY = 260f
                                    )
                                )
                        )
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("LIGHT KRUSHER", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Official Developer • LIGHT Tsukuyomi Engine", color = TextSecondary, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Arsitek modul performa Android berbasis Shizuku & ADB Shell tanpa root. Fokus pada stabilitas frame-rate, manajemen termal, latensi sentuhan rendah, dan kontrol sistem transparan.",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://t.me/lightkrushercommunity")
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, tint = ObsidianBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Join Telegram: @lightkrushercommunity", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://www.magiskmodule.com/author/lightkrusher")
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, GoldPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldBright)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Official Website: MagiskModule.com", color = GoldBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardDark,
                border = BorderStroke(1.dp, GoldDim.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.languageTitle, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppLanguage.entries) { lang ->
                            val isSel = currentLang == lang
                            FilterChip(
                                selected = isSel,
                                onClick = { onLanguageChange(lang) },
                                label = {
                                    Text(
                                        lang.displayName,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) ObsidianBlack else TextPrimary
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldBright,
                                    containerColor = CardElevated
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
