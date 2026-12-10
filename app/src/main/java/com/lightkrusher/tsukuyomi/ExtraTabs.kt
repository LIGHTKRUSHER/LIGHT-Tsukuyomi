package com.lightkrusher.tsukuyomi

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun DebloaterTab() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var packageQuery by remember { mutableStateOf("") }
    var installedPackages by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val commonBloat = listOf(
        Pair("Facebook App Manager", "com.facebook.appmanager"),
        Pair("Facebook Services", "com.facebook.services"),
        Pair("Facebook System", "com.facebook.system"),
        Pair("Google Digital Wellbeing", "com.google.android.apps.wellbeing"),
        Pair("Google Partner Setup", "com.google.android.partnersetup"),
        Pair("Print Spooler", "com.android.printspooler"),
        Pair("Analytics / Telemetry (MIUI)", "com.miui.analytics"),
        Pair("MSA Ad Service (MIUI)", "com.miui.msa.global")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardDark,
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SHIZUKU SAFE DEBLOATER", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = packageQuery,
                        onValueChange = { packageQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("com.example.bloatware", fontSize = 12.sp, color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (packageQuery.isNotBlank()) {
                                    scope.launch {
                                        val (ok, msg) = ShizukuExecutor.runCommand("pm uninstall -k --user 0 ${packageQuery.trim()}")
                                        Toast.makeText(context, if (ok) "✓ Debloated: $packageQuery" else msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = TsukuyomiCrimson)
                        ) {
                            Text("Disable", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                if (packageQuery.isNotBlank()) {
                                    scope.launch {
                                        val (ok, msg) = ShizukuExecutor.runCommand("cmd package install-existing ${packageQuery.trim()}")
                                        Toast.makeText(context, if (ok) "✓ Restored: $packageQuery" else msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, GoldPrimary)
                        ) {
                            Text("Restore", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Preset Bloatware Umum", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                TextButton(onClick = {
                    scope.launch {
                        isLoading = true
                        val (ok, out) = ShizukuExecutor.runCommand("pm list packages -3")
                        if (ok) {
                            installedPackages = out.lines().filter { it.startsWith("package:") }.map { it.removePrefix("package:").trim() }.sorted()
                        }
                        isLoading = false
                    }
                }) {
                    Text(if (isLoading) "Scanning..." else "Scan User Apps", color = GoldPrimary, fontSize = 12.sp)
                }
            }
        }

        items(commonBloat) { (name, pkg) ->
            BloatPackageCard(name = name, pkgName = pkg)
        }

        items(installedPackages) { pkg ->
            BloatPackageCard(name = pkg.substringAfterLast('.'), pkgName = pkg)
        }
    }
}

@Composable
fun BloatPackageCard(name: String, pkgName: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardDark.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, GoldDim.copy(alpha = 0.4f))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(pkgName, color = TextSecondary, fontSize = 11.sp)
            }
            TextButton(onClick = {
                scope.launch {
                    val (ok, msg) = ShizukuExecutor.runCommand("pm uninstall -k --user 0 $pkgName")
                    Toast.makeText(context, if (ok) "✓ Disabled: $name" else msg, Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("Disable", color = TsukuyomiRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            TextButton(onClick = {
                scope.launch {
                    val (ok, msg) = ShizukuExecutor.runCommand("cmd package install-existing $pkgName")
                    Toast.makeText(context, if (ok) "✓ Restored: $name" else msg, Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("Restore", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SystemInspectorTab() {
    val scope = rememberCoroutineScope()
    var customCmd by remember { mutableStateOf("") }
    var terminalOutput by remember { mutableStateOf("Ready. Jalankan perintah shell AOSP / Shizuku di bawah...") }

    val quickInspectCmds = listOf(
        Pair("Display Mode", "dumpsys display | grep -E 'mBaseDisplayInfo|renderFrameRate' | head -n 6"),
        Pair("Thermal Status", "dumpsys thermalservice | head -n 18"),
        Pair("Battery Health", "dumpsys battery | head -n 15"),
        Pair("Memory Info", "cat /proc/meminfo | head -n 8")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardDark,
                border = BorderStroke(1.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ADB / SHIZUKU SHELL INSPECTOR", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickInspectCmds) { (label, cmd) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    customCmd = cmd
                                    scope.launch {
                                        val (_, out) = ShizukuExecutor.runCommand(cmd)
                                        terminalOutput = out.ifBlank { "(No output)" }
                                    }
                                },
                                label = { Text(label, color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = CardElevated)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
value = customCmd,
onValueChange = { customCmd = it },
modifier = Modifier.fillMaxWidth(),
placeholder = { Text("Masukkan perintah shell...", fontSize = 12.sp, color = TextSecondary) },
singleLine = true,
shape = RoundedCornerShape(12.dp)
)
Spacer(modifier = Modifier.height(10.dp))
Button(
onClick = {
if (customCmd.isNotBlank()) {
scope.launch {
val (_, out) = ShizukuExecutor.runCommand(customCmd)
terminalOutput = out.ifBlank { "(No output)" }
}
}
},
modifier = Modifier.fillMaxWidth(),
colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
shape = RoundedCornerShape(12.dp)
) {
Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ObsidianBlack)
Spacer(modifier = Modifier.width(6.dp))
Text("Execute Shell Command", color = ObsidianBlack, fontWeight = FontWeight.Bold)
}
}
}
}
item {
Surface(
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp),
color = Color(0xFF050507),
border = BorderStroke(1.dp, GoldDim)
) {
Text(
text = terminalOutput,
color = GoldBright,
fontFamily = FontFamily.Monospace,
fontSize = 11.sp,
lineHeight = 16.sp,
modifier = Modifier.padding(14.dp)
)
}
}
}
}
