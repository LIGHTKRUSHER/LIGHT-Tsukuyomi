package com.lightkrusher.tsukuyomi

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class TweakTab {
    GAME, SYSTEM, NETWORK
}

data class ManualOption(
    val label: String,
    val command: String
)

data class TweakItem(
    val id: String,
    val tab: TweakTab,
    val subCategory: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val enableCmd: String,
    val disableCmd: String,
    val manualOptions: List<ManualOption> = emptyList(),
    // Blueprint Teknis Orisinal LIGHT-Tsukuyomi
    val systemParameter: String,
    val hardwareImpact: String,
    val activationScope: String,
    val safetyProtocol: String,
    val impactTag: String
)

object TweaksRepository {

    val allTweaks = listOf(
        // ==================== TAB GAME & ENGINE ====================
        TweakItem(
            id = "hz_controller",
            tab = TweakTab.GAME,
            subCategory = "Display Matrix",
            title = "Pengontrol Refresh Rate Layar (Hz)",
            subtitle = "Atur atau kunci frekuensi layar secara manual sesuai kebutuhan",
            icon = Icons.Rounded.Refresh,
            enableCmd = "settings put system min_refresh_rate 120.0 && settings put system peak_refresh_rate 120.0",
            disableCmd = "settings put system min_refresh_rate 60.0 && settings put system peak_refresh_rate 120.0",
            manualOptions = listOf(
                ManualOption("Auto", "settings delete system min_refresh_rate && settings put system peak_refresh_rate 120.0"),
                ManualOption("60 Hz", "settings put system min_refresh_rate 60.0 && settings put system peak_refresh_rate 60.0"),
                ManualOption("90 Hz", "settings put system min_refresh_rate 90.0 && settings put system peak_refresh_rate 90.0"),
                ManualOption("120 Hz", "settings put system min_refresh_rate 120.0 && settings put system peak_refresh_rate 120.0")
            ),
            systemParameter = "Settings.System: min_refresh_rate & peak_refresh_rate",
            hardwareImpact = "Menjaga konsistensi frame layar agar tidak turun mendadak saat berpindah adegan game.",
            activationScope = "Berlaku langsung pada seluruh layar (terbatas pada kapabilitas panel fisik HP).",
            safetyProtocol = "Pilih opsi 'Auto' atau matikan saklar untuk mengembalikan manajemen Hz adaptif pabrik.",
            impactTag = "Display Sync"
        ),
        TweakItem(
            id = "anim_scale",
            tab = TweakTab.GAME,
            subCategory = "Response & Touch",
            title = "Skala Kecepatan Animasi Sistem",
            subtitle = "Pilih kecepatan transisi jendela dari 0x (instan) hingga 1.0x",
            icon = Icons.Rounded.Bolt,
            enableCmd = "settings put global window_animation_scale 0.0 && settings put global transition_animation_scale 0.0 && settings put global animator_duration_scale 0.0",
            disableCmd = "settings put global window_animation_scale 1.0 && settings put global transition_animation_scale 1.0 && settings put global animator_duration_scale 1.0",
            manualOptions = listOf(
                ManualOption("0x (Instan)", "settings put global window_animation_scale 0.0 && settings put global transition_animation_scale 0.0 && settings put global animator_duration_scale 0.0"),
                ManualOption("0.5x (Cepat)", "settings put global window_animation_scale 0.5 && settings put global transition_animation_scale 0.5 && settings put global animator_duration_scale 0.5"),
                ManualOption("1.0x (Normal)", "settings put global window_animation_scale 1.0 && settings put global transition_animation_scale 1.0 && settings put global animator_duration_scale 1.0")
            ),
            systemParameter = "Settings.Global: window_animation_scale, transition_animation_scale, animator_duration_scale",
            hardwareImpact = "Memangkas waktu tunggu rendering animasi UI sehingga perpindahan aplikasi terasa instan.",
            activationScope = "Aktif seketika di seluruh antarmuka Android.",
            safetyProtocol = "Pilih '1.0x (Normal)' untuk mengembalikan efek transisi standar Android.",
            impactTag = "Zero Latency UI"
        ),
        TweakItem(
            id = "res_scaler",
            tab = TweakTab.GAME,
            subCategory = "Display Matrix",
            title = "Skala Resolusi Layar (Downscale GPU)",
            subtitle = "Turunkan resolusi render untuk meringankan beban GPU saat bermain",
            icon = Icons.Rounded.AspectRatio,
            enableCmd = "wm size 720x1600",
            disableCmd = "wm size reset",
            manualOptions = listOf(
                ManualOption("720p (HD+)", "wm size 720x1600"),
                ManualOption("900p (Mid)", "wm size 900x2000"),
                ManualOption("1080p (FHD+)", "wm size 1080x2400"),
                ManualOption("Reset Asli", "wm size reset")
            ),
            systemParameter = "WindowManager Service: wm size <width>x<height>",
            hardwareImpact = "Mengurangi jumlah piksel yang harus di-render GPU setiap detik sehingga FPS naik dan suhu lebih terjaga.",
            activationScope = "Aktif di seluruh layar hingga di-reset.",
            safetyProtocol = "Ketuk 'Reset Asli' atau gunakan profil 'Sanctuary Shield' di Beranda untuk mengembalikan resolusi pabrik.",
            impactTag = "GPU Relief"
        ),
        TweakItem(
            id = "gpu_driver",
            tab = TweakTab.GAME,
            subCategory = "Graphics Pipeline",
            title = "Jalur Driver Grafis & ANGLE",
            subtitle = "Pilih pipeline driver grafis sistem atau driver pembaruan",
            icon = Icons.Rounded.Memory,
            enableCmd = "settings put global updatable_driver_all_apps 1",
            disableCmd = "settings put global updatable_driver_all_apps 0",
            manualOptions = listOf(
                ManualOption("Default", "settings put global updatable_driver_all_apps 0"),
                ManualOption("Game Driver", "settings put global updatable_driver_all_apps 1"),
                ManualOption("System Driver", "settings put global updatable_driver_all_apps 2")
            ),
            systemParameter = "Settings.Global: updatable_driver_all_apps",
            hardwareImpact = "Mengarahkan aplikasi ke driver grafis pembaruan untuk kompilasi shader OpenGL/Vulkan yang lebih efisien.",
            activationScope = "Berlaku pada aplikasi yang dibuka setelah pengaturan diubah.",
            safetyProtocol = "Pilih 'Default' jika ada aplikasi lawas yang mengalami gangguan tampilan.",
            impactTag = "Shader Boost"
        ),
        TweakItem(
            id = "fixed_perf",
            tab = TweakTab.GAME,
            subCategory = "SoC & Clock",
            title = "Kunci Performa CPU/GPU (Fixed Performance)",
            subtitle = "Tahan governor prosesor di batas atas selama sesi gaming",
            icon = Icons.Rounded.Speed,
            enableCmd = "cmd power set-fixed-performance-mode-enabled true",
            disableCmd = "cmd power set-fixed-performance-mode-enabled false",
            systemParameter = "PowerManagerService: set-fixed-performance-mode-enabled",
            hardwareImpact = "Mencegah penurunan clock CPU mendadak (frequency dip) saat adegan ramai.",
            activationScope = "Aktif terus-menerus selama saklar menyala.",
            safetyProtocol = "Matikan setelah selesai bermain untuk menghemat daya baterai.",
            impactTag = "Stable Frame"
        ),
        TweakItem(
            id = "pointer_touch",
            tab = TweakTab.GAME,
            subCategory = "Response & Touch",
            title = "Sensitivitas Sentuhan & Pointer",
            subtitle = "Kalibrasi kecepatan respon geseran layar (+1 hingga +7)",
            icon = Icons.Rounded.TouchApp,
            enableCmd = "settings put system pointer_speed 5",
            disableCmd = "settings put system pointer_speed 0",
            manualOptions = listOf(
                ManualOption("Normal (0)", "settings put system pointer_speed 0"),
                ManualOption("Cepat (+3)", "settings put system pointer_speed 3"),
                ManualOption("Agresif (+5)", "settings put system pointer_speed 5"),
                ManualOption("Maksimal (+7)", "settings put system pointer_speed 7")
            ),
            systemParameter = "Settings.System: pointer_speed (-7 s/d +7)",
            hardwareImpact = "Meningkatkan akselerasi pelacakan input sentuhan untuk kontrol kamera lebih responsif.",
            activationScope = "Langsung terasa di seluruh area layar.",
            safetyProtocol = "Kembalikan ke 'Normal (0)' jika terasa terlalu sensitif saat mengetik.",
            impactTag = "Precision Touch"
        ),
        TweakItem(
            id = "lock_orient",
            tab = TweakTab.GAME,
            subCategory = "Response & Touch",
            title = "Kunci Orientasi Layar (Anti-Putar)",
            subtitle = "Nonaktifkan sensor rotasi otomatis saat bermain sambil rebahan",
            icon = Icons.Rounded.ScreenLockRotation,
            enableCmd = "settings put system accelerometer_rotation 0",
            disableCmd = "settings put system accelerometer_rotation 1",
            systemParameter = "Settings.System: accelerometer_rotation",
            hardwareImpact = "Mencegah layar berputar tiba-tiba akibat pergerakan akselerometer.",
            activationScope = "Aktif di seluruh sistem sampai dinyalakan kembali.",
            safetyProtocol = "Matikan saklar untuk mengaktifkan rotasi otomatis seperti semula.",
            impactTag = "Lock View"
        ),
        TweakItem(
            id = "screen_awake",
            tab = TweakTab.GAME,
            subCategory = "Display Matrix",
            title = "Layar Tetap Menyala Saat Mengisi Daya",
subtitle = "Cegah layar meredup otomatis saat perangkat terhubung ke charger",
icon = Icons.Rounded.BrightnessHigh,
enableCmd = "settings put global stay_on_while_plugged_in 3",
disableCmd = "settings put global stay_on_while_plugged_in 0",
systemParameter = "Settings.Global: stay_on_while_plugged_in",
hardwareImpact = "Menjaga layar tetap aktif saat memantau unduhan aset game atau kompilasi sistem.",
activationScope = "Hanya bekerja saat kabel pengisi daya terpasang.",
safetyProtocol = "Matikan saklar agar layar tetap bisa terkunci otomatis saat dicas.",
impactTag = "Always Awake"
),
// ==================== TAB SYSTEM & ART ====================
TweakItem(
id = "art_compiler",
tab = TweakTab.SYSTEM,
subCategory = "ART Runtime",
title = "Kompilasi Bytecode Aplikasi (ART)",
subtitle = "Optimalkan kode mesin seluruh aplikasi agar terbuka secepat kilat",
icon = Icons.Rounded.Memory,
enableCmd = "cmd package compile -m speed-profile -a",
disableCmd = "echo standby",
manualOptions = listOf(
ManualOption("Speed-Profile", "cmd package compile -m speed-profile -a"),
ManualOption("Speed (Full)", "cmd package compile -m speed -a"),
ManualOption("Quicken", "cmd package compile -m quicken -a")
),
systemParameter = "PackageManager dex2oat: cmd package compile -m  -a",
hardwareImpact = "Mengompilasi metode aplikasi menjadi kode native sehingga mengurangi beban CPU saat aplikasi dijalankan.",
activationScope = "Berjalan satu kali di latar belakang setelah dipilih.",
safetyProtocol = "Prosedur resmi bawaan Android Runtime; aman digunakan kapan saja.",
impactTag = "Fast Launch"
),
TweakItem(
id = "thermal_cooler",
tab = TweakTab.SYSTEM,
subCategory = "Thermal & Power",
title = "Protokol Pendingin Sistem (Eclipse Cooler)",
subtitle = "Batasi refresh rate ke 60Hz dan aktifkan hemat daya untuk menurunkan suhu",
icon = Icons.Rounded.AcUnit,
enableCmd = "settings put system peak_refresh_rate 60.0 && settings put global low_power 1",
disableCmd = "settings put system peak_refresh_rate 120.0 && settings put global low_power 0",
systemParameter = "Settings.Global: low_power & peak_refresh_rate",
hardwareImpact = "Menurunkan disipasi panas dari layar dan prosesor latar belakang secara signifikan.",
activationScope = "Langsung aktif begitu saklar dinyalakan.",
safetyProtocol = "Matikan saklar setelah suhu baterai kembali normal.",
impactTag = "Thermal Drop"
),
TweakItem(
id = "ram_purifier",
tab = TweakTab.SYSTEM,
subCategory = "Memory & Storage",
title = "Pembersih Memori & Cache Sistem",
subtitle = "Hentikan proses latar belakang tidak aktif & pangkas file sampah cache",
icon = Icons.Rounded.CleaningServices,
enableCmd = "am kill-all && pm trim-caches 512M",
disableCmd = "echo clean_ok",
systemParameter = "ActivityManager: am kill-all & pm trim-caches",
hardwareImpact = "Membebaskan ratusan MB memori RAM sebelum menjalankan aplikasi berat.",
activationScope = "Eksekusi satu kali setiap kali diaktifkan.",
safetyProtocol = "Aman; aplikasi yang ditutup akan dimuat ulang secara normal saat dibuka.",
impactTag = "Free RAM"
),
TweakItem(
id = "deep_doze",
tab = TweakTab.SYSTEM,
subCategory = "Thermal & Power",
title = "Paksa Tidur Mendalam (Deep Doze)",
subtitle = "Hentikan kebocoran baterai saat layar dalam keadaan mati",
icon = Icons.Rounded.BatteryChargingFull,
enableCmd = "dumpsys deviceidle force-idle",
disableCmd = "dumpsys deviceidle unforce",
systemParameter = "DeviceIdleController: dumpsys deviceidle force-idle",
hardwareImpact = "Membatasi aktivitas wakelock dan sinkronisasi jaringan saat layar dikunci.",
activationScope = "Aktif saat perangkat dalam mode siaga.",
safetyProtocol = "Matikan saklar jika membutuhkan notifikasi real-time tanpa jeda.",
impactTag = "Standby Saver"
),
TweakItem(
id = "telemetry_block",
tab = TweakTab.SYSTEM,
subCategory = "Privacy & Logs",
title = "Blokir Telemetri & Laporan Error Latar",
subtitle = "Hentikan pengiriman log diagnostik sistem yang membebani CPU",
icon = Icons.Rounded.PrivacyTip,
enableCmd = "settings put global send_action_app_error 0 && settings put secure upload_log_pref 0",
disableCmd = "settings put global send_action_app_error 1 && settings put secure upload_log_pref 1",
systemParameter = "Settings.Global/Secure: send_action_app_error & upload_log_pref",
hardwareImpact = "Mengurangi proses I/O penyimpanan dan penggunaan kuota latar belakang.",
activationScope = "Selalu aktif di latar belakang.",
safetyProtocol = "Tidak memengaruhi kinerja aplikasi harian.",
impactTag = "Zero Bloat Log"
),
// ==================== TAB NETWORK & DNS ====================
TweakItem(
id = "private_dns_matrix",
tab = TweakTab.NETWORK,
subCategory = "DNS Resolver",
title = "Private DNS Matrix (AdBlock & Gaming)",
subtitle = "Pilih server DNS terenkripsi (AdGuard, Cloudflare 1.1.1.1, Google)",
icon = Icons.Rounded.Security,
enableCmd = "settings put global private_dns_mode hostname && settings put global private_dns_specifier adguard-dns.com",
disableCmd = "settings put global private_dns_mode opportunistic",
manualOptions = listOf(
ManualOption("Otomatis", "settings put global private_dns_mode opportunistic"),
ManualOption("AdGuard (NoAds)", "settings put global private_dns_mode hostname && settings put global private_dns_specifier adguard-dns.com"),
ManualOption("Cloudflare 1.1.1.1", "settings put global private_dns_mode hostname && settings put global private_dns_specifier one.one.one.one"),
ManualOption("Google DNS", "settings put global private_dns_mode hostname && settings put global private_dns_specifier dns.google")
),
    systemParameter = "Settings.Global: private_dns_mode & private_dns_specifier",
hardwareImpact = "Memblokir domain iklan/pelacak atau mempercepat resolusi alamat server game.",
activationScope = "Berlaku pada Wi-Fi dan Data Seluler secara bersamaan.",
safetyProtocol = "Pilih 'Otomatis' jika menggunakan jaringan Wi-Fi publik yang memakai portal login.",
impactTag = "Encrypted DNS"
),
TweakItem(
id = "wifi_scan_throttle",
tab = TweakTab.NETWORK,
subCategory = "Latency Guard",
title = "Matikan Pemindaian Wi-Fi & Bluetooth Latar",
subtitle = "Cegah lonjakan ping (ping spike) akibat pencarian sinyal otomatis",
icon = Icons.Rounded.WifiOff,
enableCmd = "settings put global wifi_scan_always_enabled 0 && settings put global ble_scan_always_enabled 0",
disableCmd = "settings put global wifi_scan_always_enabled 1 && settings put global ble_scan_always_enabled 1",
systemParameter = "Settings.Global: wifi_scan_always_enabled & ble_scan_always_enabled",
hardwareImpact = "Menstabilkan jalur transmisi paket Wi-Fi saat pertandingan kompetitif.",
activationScope = "Aktif di latar belakang sepanjang waktu.",
safetyProtocol = "Matikan saklar untuk mengembalikan pemindaian lokasi berbasis Wi-Fi.",
impactTag = "Ping Stability"
)
)
}
