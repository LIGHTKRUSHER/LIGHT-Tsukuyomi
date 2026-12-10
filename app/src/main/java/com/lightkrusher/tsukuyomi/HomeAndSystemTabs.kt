package com.lightkrusher.tsukuyomi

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeDashboardTab(
    deviceInfo: DeviceSpecInfo,
    strings: AppStrings,
    activeStates: Map<String, Boolean>,
    selectedManualMap: Map<String, String>,
    favoriteIds: List<String>,
    onApplyProfile: (String, String) -> Unit,
    onToggleTweak: (TweakItem, Boolean) -> Unit,
    onSelectManual: (TweakItem, ManualOption) -> Unit,
    onInspect: (TweakItem) -> Unit
) {
    val activeCount = activeStates.count { it.value }
    val favItems = remember(favoriteIds.size) {
        TweaksRepository.allTweaks.filter { favoriteIds.contains(it.id) }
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
                            Text("${deviceInfo.manufacturer} ${deviceInfo.model}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                        SpecChip(Modifier.weight(1f), "SOC / CHIPSET", deviceInfo.soc)
                        SpecChip(Modifier.weight(1f), "ANDROID", "Android ${deviceInfo.androidVersion} (SDK ${deviceInfo.sdkInt})")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpecChip(Modifier.weight(1f), "RAM", deviceInfo.totalRam)
                        SpecChip(Modifier.weight(1f), "DISPLAY", deviceInfo.refreshRate)
                    }
                }
            }
        }

        item {
            Text(strings.quickProfilesTitle, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(TweaksRepository.quickProfiles) { profile ->
                    Surface(
                        onClick = { onApplyProfile(profile.commands, profile.title) },
                        shape = RoundedCornerShape(16.dp),
                        color = CardDark,
                        border = BorderStroke(1.dp, GoldDim)
                    ) {
                        Column(modifier = Modifier.width(160.dp).padding(14.dp)) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(profile.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Preset One-Tap Optimization", color = TextSecondary, fontSize = 11.sp, maxLines = 2)
                        }
                    }
                }
            }
        }

        if (favItems.isNotEmpty()) {
            item {
                Text("★ Tweak Favorit", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
