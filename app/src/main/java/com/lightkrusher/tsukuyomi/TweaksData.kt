package com.lightkrusher.tsukuyomi

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class TweakTab {
    GAME, SYSTEM, NETWORK
}

data class TweakItem(
    val id: String,
    val tab: TweakTab,
    val subCategory: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val enableCmd: String,
    val disableCmd: String,
    // Detail untuk Modal "Learn more >"
    val whatChanged: String,
    val whatYouFeel: String,
    val whenItWorks: String,
    val caution: String,
    val howToRevert: String,
    val effectBadge: String
)

object TweaksRepository {

    val allTweaks = listOf(
        // ==================== TAB GAME & ENGINE ====================
        TweakItem(
            id = "perf_mode",
            tab = TweakTab.GAME,
            subCategory = "Games & Engine",
            title = "Mode Performa Tetap (Fixed Performance)",
            subtitle = "Kunci frekuensi CPU & GPU di batas optimal saat bermain",
            icon = Icons.Rounded.Speed,
            enableCmd = "cmd power set-fixed-performance-mode-enabled true",
            disableCmd = "cmd power set-fixed-performance-mode-enabled false",
            whatChanged = "Mengaktifkan flag set-fixed-performance-mode-enabled pada PowerManager Android.",
            whatYouFeel = "Frame rate jauh lebih stabil dan mengurangi stutter mendadak saat war berat.",
            whenItWorks = "Segera aktif begitu saklar dinyalakan hingga dimatikan kembali.",
            caution = "Konsumsi baterai dan suhu ponsel akan sedikit meningkat saat digunakan dalam waktu lama.",
            howToRevert = "Matikan saklar ini atau ketuk 'Mode Aman' di Beranda.",
            effectBadge = "FPS Stabil"
        ),
        TweakItem(
            id = "angle_driver",
            tab = TweakTab.GAME,
            subCategory = "Games & Engine",
            title = "Jalur Grafis ANGLE / Game Driver",
            subtitle = "Optimalkan terjemahan grafis Vulkan & OpenGL ES",
            icon = Icons.Rounded.Memory,
            enableCmd = "settings put global updatable_driver_all_apps 1",
            disableCmd = "settings put global updatable_driver_all_apps 0",
            whatChanged = "Mengatur global updatable_driver_all_apps ke nilai 1 untuk memprioritaskan driver grafis pembaruan.",
            whatYouFeel = "Rendering shader dan tekstur game terasa lebih ringan pada GPU Adreno maupun Mali.",
            whenItWorks = "Berlaku saat game dibuka ulang setelah fitur diaktifkan.",
            caution = "Beberapa game lawas mungkin tetap menggunakan driver bawaan pabrik.",
            howToRevert = "Matikan saklar untuk kembali ke driver bawaan sistem.",
            effectBadge = "Grafis Optimal"
        ),
        TweakItem(
            id = "lock_120hz",
            tab = TweakTab.GAME,
            subCategory = "Screen & Image",
            title = "Kunci Refresh Rate Maksimal (High Hz)",
            subtitle = "Paksa layar berjalan di refresh rate tertinggi (90Hz / 120Hz)",
            icon = Icons.Rounded.Refresh,
            enableCmd = "settings put system min_refresh_rate 120.0 && settings put system peak_refresh_rate 120.0",
            disableCmd = "settings put system min_refresh_rate 60.0 && settings put system peak_refresh_rate 120.0",
            whatChanged = "Menyamakan nilai min_refresh_rate dan peak_refresh_rate pada database sistem.",
            whatYouFeel = "Transisi layar dan pergerakan kamera di game terasa sangat mulus tanpa turun ke 60Hz.",
            whenItWorks = "Langsung aktif di seluruh antarmuka dan game yang mendukung.",
            caution = "Tidak berpengaruh jika layar perangkat secara fisik hanya mendukung 60Hz.",
            howToRevert = "Matikan saklar untuk mengembalikan refresh rate ke mode adaptif.",
            effectBadge = "Layar Mulus"
        ),
        TweakItem(
            id = "zero_anim",
            tab = TweakTab.GAME,
            subCategory = "Touch & Aim",
            title = "Nol Animasi Sistem (Instant UI)",
            subtitle = "Hilangkan jeda animasi transisi jendela & menu",
            icon = Icons.Rounded.Bolt,
            enableCmd = "settings put global window_animation_scale 0.0 && settings put global transition_animation_scale 0.0 && settings put global animator_duration_scale 0.0",
            disableCmd = "settings put global window_animation_scale 1.0 && settings put global transition_animation_scale 1.0 && settings put global animator_duration_scale 1.0",
            whatChanged = "Mengubah window_animation_scale, transition_animation_scale, dan animator_duration_scale menjadi 0.0.",
            whatYouFeel = "Perpindahan aplikasi dan respon buka-tutup menu terasa instan tanpa jeda.",
            whenItWorks = "Langsung aktif setelah saklar dinyalakan.",
            caution = "Efek transisi halus bawaan sistem akan hilang sementara.",
            howToRevert = "Matikan saklar untuk mengembalikan skala animasi ke 1.0x.",
            effectBadge = "Respon Instan"
        ),
        TweakItem(
            id = "lock_rotation",
            tab = TweakTab.GAME,
            subCategory = "Touch & Aim",
            title = "Layar Tidak Berputar (Lock Orientation)",
            subtitle = "Kunci sensor rotasi otomatis agar layar tidak terbalik saat bermain",
            icon = Icons.Rounded.ScreenLockRotation,
            enableCmd = "settings put system accelerometer_rotation 0",
            disableCmd = "settings put system accelerometer_rotation 1",
            whatChanged = "Mematikan putar otomatis layar berdasarkan sensor (accelerometer_rotation = 0).",
            whatYouFeel = "Layar tidak akan berputar mendadak saat kamu memiringkan atau merebahkan ponsel di tengah pertarungan.",
            whenItWorks = "Langsung aktif begitu dinyalakan.",
            caution = "Game yang memaksa orientasi lanskap sendiri tetap berjalan normal.",
            howToRevert = "Matikan saklar untuk mengaktifkan kembali rotasi otomatis.",
            effectBadge = "Tanpa Gangguan"
        ),
        TweakItem(
            id = "pointer_speed",
            tab = TweakTab.GAME,
            subCategory = "Touch & Aim",
            title = "Kecepatan Pointer & Sentuhan Maksimal (+5)",
            subtitle = "Tingkatkan sensitivitas geseran layar untuk aim lebih gesit",
            icon = Icons.Rounded.TouchApp,
            enableCmd = "settings put system pointer_speed 5",
            disableCmd = "settings put system pointer_speed 0",
            whatChanged = "Mengatur pointer_speed pada Settings.System dari 0 (bawaan) menjadi +5.",
            whatYouFeel = "Respon geseran jari dan pergerakan crosshair terasa lebih ringan dan presisi.",
            whenItWorks = "Langsung terasa di seluruh layar sentuh.",
            caution = "Jika dirasa terlalu licin saat mengetik, matikan kembali ke 0.",
            howToRevert = "Matikan saklar untuk mengembalikan sensitivitas pointer ke standar (0).",
            effectBadge = "Aim Presisi"
        ),
        TweakItem(
            id = "no_vibrate",
            tab = TweakTab.GAME,
            subCategory = "Sound",
            title = "Tanpa Getar Sistem (Silent Haptic)",
            subtitle = "Matikan getaran sentuhan & dering agar tidak mengganggu fokus",
            icon = Icons.Rounded.Vibration,
            enableCmd = "settings put system haptic_feedback_enabled 0 && settings put system vibrate_when_ringing 0",
            disableCmd = "settings put system haptic_feedback_enabled 1 && settings put system vibrate_when_ringing 1",
            whatChanged = "Mematikan haptic_feedback_enabled dan vibrate_when_ringing pada sistem.",
            whatYouFeel = "Tidak ada getaran tiba-tiba saat notifikasi masuk atau tombol tersentuh, sekaligus menghemat daya motor getar.",
            whenItWorks = "Langsung aktif saat dinyalakan.",
            caution = "Ponsel tidak akan bergetar saat ada panggilan masuk.",
            howToRevert = "Matikan saklar untuk menghidupkan kembali getaran.",
            effectBadge = "Fokus Penuh"
        ),

        // ==================== TAB SYSTEM & COMPILATION ====================
        TweakItem(
            id = "temp_guard",
            tab = TweakTab.SYSTEM,
            subCategory = "Heat & Power",
            title = "Penjaga Suhu (Cooler 60Hz Mode)",
            subtitle = "Turunkan layar ke 60Hz & aktifkan hemat daya untuk mendinginkan HP",
            icon = Icons.Rounded.AcUnit,
            enableCmd = "settings put system peak_refresh_rate 60.0 && settings put global low_power 1",
            disableCmd = "settings put system peak_refresh_rate 120.0 && settings put global low_power 0",
            whatChanged = "Menahan layar di 60Hz dan mengaktifkan mode hemat daya sistem (low_power = 1).",
            whatYouFeel = "Suhu baterai turun lebih cepat saat ponsel mulai terasa hangat setelah bermain.",
            whenItWorks = "Langsung bekerja menurunkan beban GPU dan layar.",
            caution = "Animasi gulir layar akan terasa standar 60Hz selama fitur ini aktif.",
            howToRevert = "Matikan saklar saat suhu ponsel sudah kembali dingin.",
            effectBadge = "Lebih Dingin"
        ),
        TweakItem(
            id = "clean_ram",
            tab = TweakTab.SYSTEM,
            subCategory = "Processor & Cleaning",
            title = "Bersihkan Memori & Cache Latar",
            subtitle = "Minta aplikasi latar belakang melepaskan beban RAM",
            icon = Icons.Rounded.CleaningServices,
            enableCmd = "am kill-all && pm trim-caches 500M",
            disableCmd = "echo standby",
            whatChanged = "Menjalankan perintah am kill-all dan memangkas cache sementara hingga 500MB.",
            whatYouFeel = "Kapasitas RAM kosong bertambah drastis sebelum memulai pertandingan.",
whenItWorks = "Bekerja satu kali setiap kali saklar diaktifkan.",
caution = "Aplikasi latar belakang yang ditutup akan memuat ulang saat dibuka kembali.",
howToRevert = "Tidak perlu dibatalkan karena bekerja sebagai pembersihan satu kali.",
effectBadge = "RAM Lega"
),
TweakItem(
id = "compile_speed",
tab = TweakTab.SYSTEM,
subCategory = "Processor & Cleaning",
title = "Kompilasi ART Speed-Profile",
subtitle = "Kompilasi ulang kode aplikasi agar terbuka lebih cepat dan mulus",
icon = Icons.Rounded.Memory,
enableCmd = "cmd package compile -m speed-profile -a",
disableCmd = "echo compile_done",
whatChanged = "Menjalankan Android Runtime (ART) compiler dengan mode speed-profile untuk aplikasi terinstal.",
whatYouFeel = "Waktu buka aplikasi dan pemuatan aset game menjadi jauh lebih singkat dan minim lag.",
whenItWorks = "Memproses di latar belakang beberapa saat setelah diaktifkan (disarankan saat mengisi daya).",
caution = "Proses kompilasi memakan sedikit daya CPU selama 1-2 menit pertama.",
howToRevert = "Hasil kompilasi aman dan merupakan prosedur standar optimasi Android.",
effectBadge = "Buka Cepat"
),
TweakItem(
id = "fast_doze",
tab = TweakTab.SYSTEM,
subCategory = "Heat & Power",
title = "Doze Cepat (Deep Sleep Instan)",
subtitle = "Tidurkan sistem lebih cepat saat layar dimatikan agar baterai awet",
icon = Icons.Rounded.BatteryChargingFull,
enableCmd = "dumpsys deviceidle force-idle",
disableCmd = "dumpsys deviceidle unforce",
whatChanged = "Memaksa perangkat langsung masuk ke status Deep Idle saat layar mati.",
whatYouFeel = "Pengurasan baterai saat ponsel tidak dipakai (standby) berkurang drastis.",
whenItWorks = "Aktif saat layar dikunci.",
caution = "Notifikasi dari beberapa aplikasi mungkin masuk sedikit lebih lambat saat layar mati.",
howToRevert = "Matikan saklar untuk mengembalikan jadwal tidur standar Android.",
effectBadge = "Baterai Awet"
),
TweakItem(
id = "silent_telemetry",
tab = TweakTab.SYSTEM,
subCategory = "Tools",
title = "Sistem Senyap (Blokir Laporan Error)",
subtitle = "Hentikan pengiriman log diagnostik & laporan error di latar belakang",
icon = Icons.Rounded.PrivacyTip,
enableCmd = "settings put global send_action_app_error 0 && settings put secure upload_log_pref 0",
disableCmd = "settings put global send_action_app_error 1 && settings put secure upload_log_pref 1",
whatChanged = "Mematikan send_action_app_error dan upload_log_pref pada database global/secure.",
whatYouFeel = "Mengurangi aktivitas CPU dan kuota latar belakang yang terbuang untuk mengirim log sistem.",
whenItWorks = "Selalu aktif di latar belakang.",
caution = "Tidak mengganggu fungsi aplikasi harian sama sekali.",
howToRevert = "Matikan saklar untuk mengaktifkan kembali diagnostik standar.",
effectBadge = "Ringan & Privat"
),
// ==================== TAB NETWORK & PRIVACY ====================
TweakItem(
id = "dns_adguard",
tab = TweakTab.NETWORK,
subCategory = "Private DNS",
title = "Private DNS: AdGuard (Blokir Iklan)",
subtitle = "Blokir iklan dan pelacak di seluruh sistem & game secara otomatis",
icon = Icons.Rounded.Security,
enableCmd = "settings put global private_dns_mode hostname && settings put global private_dns_specifier adguard-dns.com",
disableCmd = "settings put global private_dns_mode opportunistic",
whatChanged = "Mengatur private_dns_mode ke hostname dengan server adguard-dns.com.",
whatYouFeel = "Iklan pop-up di aplikasi dan pelacak latar belakang terblokir tanpa aplikasi tambahan.",
whenItWorks = "Langsung aktif untuk seluruh koneksi Wi-Fi maupun Data Seluler.",
caution = "Jika menggunakan Wi-Fi kampus/kantor dengan halaman login, matikan sementara.",
howToRevert = "Matikan saklar untuk kembali ke DNS Otomatis.",
effectBadge = "Bebas Iklan"
),
TweakItem(
id = "dns_cloudflare",
tab = TweakTab.NETWORK,
subCategory = "Private DNS",
title = "Private DNS: Cloudflare Gaming (1.1.1.1)",
subtitle = "Percepat resolusi domain untuk ping game yang lebih responsif",
icon = Icons.Rounded.NetworkCheck,
enableCmd = "settings put global private_dns_mode hostname && settings put global private_dns_specifier one.one.one.one",
disableCmd = "settings put global private_dns_mode opportunistic",
whatChanged = "Mengarahkan jalur DNS perangkat ke server cepat Cloudflare (one.one.one.one).",
whatYouFeel = "Koneksi ke server game terasa lebih cepat dan minim gangguan rute jaringan.",
whenItWorks = "Langsung aktif pada semua jaringan internet.",
caution = "Menonaktifkan AdGuard DNS jika sebelumnya aktif.",
howToRevert = "Matikan saklar untuk kembali ke DNS bawaan operator.",
effectBadge = "Ping Stabil"
),
TweakItem(
id = "wifi_scan_off",
tab = TweakTab.NETWORK,
subCategory = "Connectivity",
title = "Hentikan Pemindaian Wi-Fi Latar",
subtitle = "Cegah sistem memindai jaringan Wi-Fi terus-menerus saat bermain",
icon = Icons.Rounded.WifiOff,
enableCmd = "settings put global wifi_scan_always_enabled 0 && settings put global ble_scan_always_enabled 0",
disableCmd = "settings put global wifi_scan_always_enabled 1 && settings put global ble_scan_always_enabled 1",
whatChanged = "Mematikan wifi_scan_always_enabled dan ble_scan_always_enabled di latar belakang.",
whatYouFeel = "Mengurangi lonjakan ping (ping spike) saat Wi-Fi terhubung serta menghemat baterai.",
whenItWorks = "Selalu aktif di latar belakang.",
caution = "Akurasi lokasi berbasis Wi-Fi saat Wi-Fi mati akan berkurang sedikit.",
howToRevert = "Matikan saklar untuk mengembalikan pemindaian latar belakang.",
effectBadge = "Anti Ping Spike"
)
)
}
