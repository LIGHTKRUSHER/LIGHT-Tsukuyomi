package com.lightkrusher.tsukuyomi

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeDashboardTab(
    deviceInfo: Any?,
    strings: AppStrings,
    activeStates: Map<String, Boolean>,
    selectedManualMap: Map<String, String>,
    favoriteIds: List<String>,
    onApplyProfile: (String, String) -> Unit,
    onToggleTweak: (TweakItem, Boolean) -> Unit,
    onSelectManual: (TweakItem, ManualOption) -> Unit,
    onInspect: (TweakItem) -> Unit
) {
    val context = LocalContext.current
    val activeCount = activeStates.count { it.value }
    val favItems = remember(favoriteIds.size) {
        TweaksRepository.allTweaks.filter { favoriteIds.contains(it.id) }
    }
    val totalRamGb = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        "${String.format("%.1f", memInfo.totalMem / (1024.0 * 1024.0 * 1024.0))} GB"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardDark.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SYSTEM TELEMETRY", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("${Build.MANUFACTURER.uppercase()} ${Build.MODEL}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Surface(
                            color = GoldPrimary.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GoldPrimary)
                        ) {
                            Text(
                                text = "$activeCount AKTIF",
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecChip(Modifier.weight(1f), "HARDWARE / BOARD", Build.HARDWARE.uppercase())
                        SpecChip(Modifier.weight(1f), "ANDROID", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecChip(Modifier.weight(1f), "TOTAL RAM", totalRamGb)
                        SpecChip(Modifier.weight(1f), "ARCHITECTURE", Build.SUPPORTED_ABIS.firstOrNull() ?: "ARM64")
                    }
                }
            }
        }

        item {
            Text("⚡ QUICK PROFILES", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            val presets = listOf(
                Triple("Esports Pro", "Max FPS & Thermal Off", "cmd power set-fixed-performance-mode-enabled true; settings put global window_animation_scale 0.5; settings put global transition_animation_scale 0.5"),
                Triple("Ultra Touch", "Zero Delay & Swipe Boost", "settings put system pointer_speed 7; settings put secure long_press_timeout 250"),
                Triple("Battery Chill", "Hemat Daya & Suhu Adem", "cmd power set-fixed-performance-mode-enabled false; settings put global low_power 1"),
                Triple("Reset Default", "Pulihkan Setelan Pabrik", "cmd power set-fixed-performance-mode-enabled false; settings put global low_power 0; settings put global window_animation_scale 1.0")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(presets) { (pTitle, pDesc, pCmds) ->
                    Surface(
                        onClick = { onApplyProfile(pCmds, pTitle) },
                        shape = RoundedCornerShape(16.dp),
                        color = CardDark,
                        border = BorderStroke(1.dp, GoldDim)
                    ) {
                        Column(modifier = Modifier.width(160.dp).padding(14.dp)) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(pTitle, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(pDesc, color = TextSecondary, fontSize = 11.sp, maxLines = 2)
                        }
                    }
                }
            }
        }

        if (favItems.isNotEmpty()) {
            item {
                Text("★ TWEAK FAVORIT", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            items(favItems) { item ->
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
}

@Composable
fun SpecChip(modifier: Modifier = Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardElevated)
            .padding(10.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
