package com.turkiyetv.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.content.pm.ActivityInfo
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.w3c.dom.Element
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

private data class AppPalette(
    val background: Color, val surface: Color, val accent: Color,
    val panel: Color, val panelAlt: Color, val tile: Color,
    val text: Color, val muted: Color, val muted2: Color
)

private val MidnightPalette = AppPalette(
    Color(0xFF090D18), Color(0xFF151C2C), Color(0xFF42D6B4),
    Color(0xFF101A2B), Color(0xFF17243A), Color(0xFF26344A),
    Color.White, Color.LightGray, Color.Gray
)
private val AmoledPalette = AppPalette(
    Color.Black, Color(0xFF090909), Color(0xFF00D1FF),
    Color(0xFF101010), Color(0xFF171717), Color(0xFF202020),
    Color.White, Color(0xFFCCCCCC), Color(0xFF888888)
)
private val LightPalette = AppPalette(
    Color(0xFFF3F5F8), Color.White, Color(0xFFB3261E),
    Color(0xFFE8EDF3), Color(0xFFDCE4ED), Color(0xFFD3DCE8),
    Color(0xFF17202B), Color(0xFF4F5B68), Color(0xFF65717E)
)
private val TurkeyPalette = AppPalette(
    Color(0xFF18090C), Color(0xFF2A1015), Color(0xFFFF334B),
    Color(0xFF35151C), Color(0xFF481923), Color(0xFF60212C),
    Color.White, Color(0xFFE8C7CC), Color(0xFFBFA1A6)
)
private val LocalAppPalette = androidx.compose.runtime.staticCompositionLocalOf { MidnightPalette }
private val Background: Color @Composable get() = LocalAppPalette.current.background
private val SurfaceDark: Color @Composable get() = LocalAppPalette.current.surface
private val Accent: Color @Composable get() = LocalAppPalette.current.accent
private val Panel: Color @Composable get() = LocalAppPalette.current.panel
private val PanelAlt: Color @Composable get() = LocalAppPalette.current.panelAlt
private val Tile: Color @Composable get() = LocalAppPalette.current.tile
private val AppText: Color @Composable get() = LocalAppPalette.current.text
private val AppMuted: Color @Composable get() = LocalAppPalette.current.muted
private val AppMuted2: Color @Composable get() = LocalAppPalette.current.muted2

private fun paletteFor(theme: String): AppPalette = when (theme) {
    "amoled" -> AmoledPalette
    "light" -> LightPalette
    "turkey" -> TurkeyPalette
    else -> MidnightPalette
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TurkiyeTvApp() }
    }
}

private data class WeatherInfo(
    val temperature: String,
    val feelsLike: String,
    val description: String,
    val wind: String,
    val humidity: String
)

private data class FxRate(val code: String, val buying: String, val selling: String)
private data class NewsItem(val title: String, val link: String, val published: String)
private data class VideoChannel(val name: String, val description: String, val url: String)

private val officialVideoChannels = listOf(
    VideoChannel("TRT Haber", "Resmî haber kanalı", "https://www.youtube.com/@trthaber/videos"),
    VideoChannel("CNN TÜRK", "Resmî haber kanalı", "https://www.youtube.com/@cnnturk/videos"),
    VideoChannel("Anadolu Ajansı", "Resmî haber ajansı kanalı", "https://www.youtube.com/@anadoluajansi/videos")
)

private suspend fun loadTurkeyNews(): List<NewsItem> = withContext(Dispatchers.IO) {
    val xml = httpGet("https://www.trthaber.com/turkiye_articles.rss")
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
    val nodes = document.getElementsByTagName("item")
    (0 until minOf(nodes.length, 20)).mapNotNull { index ->
        val item = nodes.item(index) as? Element ?: return@mapNotNull null
        fun tag(name: String) = item.getElementsByTagName(name).item(0)?.textContent?.trim().orEmpty()
        val title = tag("title")
        val link = tag("link")
        if (title.isBlank() || !link.startsWith("https://")) null else NewsItem(title, link, tag("pubDate"))
    }
}
private data class IpLocation(val latitude: Double, val longitude: Double, val city: String)

private suspend fun loadIpLocation(): IpLocation = withContext(Dispatchers.IO) {
    val json = JSONObject(httpGet("https://ipwho.is/?fields=success,city,latitude,longitude"))
    if (!json.optBoolean("success", false)) error("IP konumu alınamadı")
    IpLocation(json.getDouble("latitude"), json.getDouble("longitude"), json.optString("city").ifBlank { "Yaklaşık konum" })
}

private fun httpGet(url: String): String {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000
        readTimeout = 12000
        requestMethod = "GET"
        setRequestProperty("User-Agent", "TurkiyeTV/1.0")
    }
    return try {
        connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
        connection.disconnect()
    }
}

private suspend fun loadWeather(latitude: Double, longitude: Double): WeatherInfo =
    withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&timezone=auto"
        val current = JSONObject(httpGet(url)).getJSONObject("current")
        val code = current.optInt("weather_code", -1)
        val description = when (code) {
            0 -> "Açık"
            1 -> "Çoğunlukla açık"
            2 -> "Parçalı bulutlu"
            3 -> "Kapalı"
            45, 48 -> "Sisli"
            51, 53, 55, 56, 57 -> "Çisenti"
            61, 63, 65, 66, 67 -> "Yağmurlu"
            71, 73, 75, 77 -> "Karlı"
            80, 81, 82 -> "Sağanak yağış"
            85, 86 -> "Kar sağanağı"
            95, 96, 99 -> "Gök gürültülü fırtına"
            else -> "Hava durumu"
        }
        WeatherInfo(
            current.optDouble("temperature_2m").toInt().toString() + "°C",
            current.optDouble("apparent_temperature").toInt().toString() + "°C",
            description,
            current.optDouble("wind_speed_10m").toInt().toString() + " km/sa",
            current.optInt("relative_humidity_2m").toString() + "%"
        )
    }

private suspend fun loadRates(): Pair<List<FxRate>, String> = withContext(Dispatchers.IO) {
    val xml = httpGet("https://www.tcmb.gov.tr/kurlar/today.xml")
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(xml.byteInputStream())
    val nodes = document.getElementsByTagName("Currency")
    val wanted = listOf("USD", "EUR", "GBP")
    val rates = wanted.mapNotNull { code ->
        (0 until nodes.length).map { nodes.item(it) as Element }
            .firstOrNull { it.getAttribute("CurrencyCode") == code }
            ?.let { element ->
                fun value(tag: String): String {
                    val raw = element.getElementsByTagName(tag).item(0)?.textContent?.trim().orEmpty()
                    return raw.takeIf { it.isNotBlank() }?.replace(".", ",") ?: "—"
                }
                FxRate(code, value("ForexBuying"), value("ForexSelling"))
            }
    }
    val date = document.documentElement.getAttribute("Tarih")
    Pair(rates, date)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurkiyeTvApp() {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    var isPlayerFullscreen by remember { mutableStateOf(true) }
    val favoritesPrefs = remember { context.getSharedPreferences("turkiye_tv_favorites", Context.MODE_PRIVATE) }
    var favorites by remember {
        mutableStateOf(favoritesPrefs.getStringSet("channel_ids", emptySet())?.toSet() ?: emptySet())
    }
    LaunchedEffect(favorites) {
        favoritesPrefs.edit().putStringSet("channel_ids", favorites.toSet()).apply()
    }
    var permissionVersion by remember { mutableIntStateOf(0) }
    var location by remember { mutableStateOf<Location?>(null) }
    var cityName by remember { mutableStateOf("Konum bekleniyor") }
    var weather by remember { mutableStateOf<WeatherInfo?>(null) }
    var rates by remember { mutableStateOf<List<FxRate>>(emptyList()) }
    var rateDate by remember { mutableStateOf("") }
    var infoError by remember { mutableStateOf<String?>(null) }
    var loadingInfo by remember { mutableStateOf(false) }
    var infoExpanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("channels") }
    var lastUpdated by remember { mutableStateOf("") }
    var newsItems by remember { mutableStateOf<List<NewsItem>>(emptyList()) }
    var newsLoading by remember { mutableStateOf(false) }
    var newsError by remember { mutableStateOf<String?>(null) }
    var newsExpanded by remember { mutableStateOf(true) }
    var videosExpanded by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var selectedTheme by remember {
        mutableStateOf(context.getSharedPreferences("turkiye_tv_settings", Context.MODE_PRIVATE)
            .getString("theme", "midnight") ?: "midnight")
    }
    val appPalette = paletteFor(selectedTheme)

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionVersion++ }

    val hasLocationPermission =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(permissionVersion, hasLocationPermission) {
        if (hasLocationPermission) {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = manager.getProviders(true)
            val last = providers.mapNotNull { provider ->
                try { manager.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
            }.maxByOrNull { it.time }
            if (last != null) location = last
            val listener = object : LocationListener {
                override fun onLocationChanged(newLocation: Location) {
                    location = newLocation
                    manager.removeUpdates(this)
                }
                @Deprecated("Deprecated in Android")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }
            try {
                providers.forEach { provider ->
                    try { manager.requestLocationUpdates(provider, 1000L, 0f, listener, Looper.getMainLooper()) }
                    catch (_: SecurityException) {}
                }
            } catch (_: Exception) {}
            kotlinx.coroutines.delay(12000)
            try { manager.removeUpdates(listener) } catch (_: Exception) {}
        }
    }

    LaunchedEffect(location) {
        val loc = location ?: return@LaunchedEffect
        loadingInfo = true
        infoError = null
        try {
            weather = loadWeather(loc.latitude, loc.longitude)
            lastUpdated = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date())
            cityName = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    android.location.Geocoder(context, Locale("tr", "TR"))
                        .getFromLocation(loc.latitude, loc.longitude, 1)
                        ?.firstOrNull()?.locality
                        ?: cityName
                } catch (_: Exception) { cityName }
            }
        } catch (_: Exception) {
            infoError = "Hava durumu alınamadı. İnternet bağlantınızı kontrol edin."
        } finally { loadingInfo = false }
    }

    LaunchedEffect(Unit) {
        newsLoading = true
        try { newsItems = loadTurkeyNews(); newsError = null }
        catch (_: Exception) { newsError = "Haberler şu anda alınamadı." }
        finally { newsLoading = false }
        try {
            val result = loadRates()
            rates = result.first
            rateDate = result.second
            lastUpdated = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date())
        } catch (_: Exception) {
            infoError = "Kur bilgileri şu anda alınamadı."
        }
        if (!hasLocationPermission && location == null) {
            try {
                val ip = loadIpLocation()
                cityName = "${ip.city} (yaklaşık)"
                location = Location("ip").apply { latitude = ip.latitude; longitude = ip.longitude }
            } catch (_: Exception) {
                if (cityName == "Konum bekleniyor") cityName = "Konum bulunamadı"
            }
        }
    }

    val categories = listOf("Tümü", "Ulusal", "Haber", "Spor", "Belgesel")
    val channelFilter: (Channel) -> Boolean = {
        (selectedCategory == "Tümü" || it.category == selectedCategory) &&
            it.name.contains(search, ignoreCase = true)
    }
    val allChannels = (starterChannels + otherChannels).distinctBy { it.id }
    val visibleChannels = allChannels.filter(channelFilter).let { filtered ->
        if (activeTab == "favorites") filtered.filter { it.id in favorites } else filtered
    }

    LaunchedEffect(selectedChannel, isPlayerFullscreen) {
        val window = activity?.window ?: return@LaunchedEffect
        if (selectedChannel != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            WindowCompat.setDecorFitsSystemWindows(window, !isPlayerFullscreen)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            if (isPlayerFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        } else {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            WindowCompat.setDecorFitsSystemWindows(window, true)
            WindowInsetsControllerCompat(window, window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
            isPlayerFullscreen = true
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppPalette provides appPalette) {
    val appColors = if (selectedTheme == "light") lightColorScheme(
        background = Background, surface = SurfaceDark, primary = Accent,
        onBackground = AppText, onSurface = AppText
    ) else darkColorScheme(
        background = Background, surface = SurfaceDark, primary = Accent,
        onBackground = AppText, onSurface = AppText
    )
    MaterialTheme(colorScheme = appColors) {
        Scaffold(containerColor = Background) { padding ->
            if (selectedChannel != null) {
                BackHandler(enabled = true) { selectedChannel = null }
            }
            Column(
                Modifier.fillMaxSize()
                    .then(if (selectedChannel == null) Modifier.padding(padding).padding(horizontal = 18.dp) else Modifier)
                    .background(if (selectedChannel != null) Color.Black else Background)
            ) {
                if (selectedChannel == null) {
                    Spacer(Modifier.height(12.dp))
                    Text("TÜRKİYE TV", color = Accent, fontSize = 17.sp, letterSpacing = 3.sp)
                    Text("Televizyonun her yerde.", color = AppText, fontSize = 27.sp)
                    Spacer(Modifier.height(10.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp)) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(listOf(
                                    "channels" to "Kanallar",
                                    "favorites" to "Favoriler",
                                    "info" to "Güncel Bilgiler",
                                    "news" to "Son Dakika",
                                    "videos" to "Haber Videoları",
                                    "film" to "Film & Dizi",
                                    "about" to "Hakkında",
                                    "themes" to "Temalar"
                                )) { item ->
                                    TextButton(
                                        onClick = {
                                            activeTab = item.first
                                        },
                                        contentPadding = PaddingValues(horizontal = 7.dp)
                                    ) {
                                        Text(item.second, color = if (activeTab == item.first) Accent else AppText, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                            when (activeTab) {
                                "info" -> Text("Hava durumu ve döviz bilgileri aşağıdaki panelde gösterilir.", color = AppMuted, fontSize = 11.sp)
                                "news" -> Text("Türkiye gündemindeki son haberler aşağıdaki Son Dakika kartında.", color = AppMuted, fontSize = 11.sp)
                                "videos" -> Text("Resmî haber kanallarının video sayfalarına aşağıdaki karttan ulaşabilirsiniz.", color = AppMuted, fontSize = 11.sp)
                                "film" -> Text("Ücretsiz film ve dizileri keşfet; Netflix ve Prime Video gibi abonelikli platformları da buradan aç.", color = AppMuted, fontSize = 11.sp)
                                "about" -> Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text("Türkiye TV", color = AppText, fontSize = 15.sp)
                                    Text("Kanal rehberi, hava durumu ve döviz bilgileri tek uygulamada.", color = AppMuted, fontSize = 11.sp)
                                    Text("Türkiye TV bağımsız bir kanal rehberidir; hiçbir televizyon kuruluşu tarafından yayımlanmamış, onaylanmamış veya desteklenmemiştir. Kanal adları yalnızca ilgili yayıncıları tanımlamak ve resmî sayfalarına yönlendirmek için kullanılır. Uygulama yayıncıların yayınlarını barındırmaz, yeniden iletmez veya sahiplenmez. Yayınların erişilebilirliği ve kullanım koşulları ilgili yayıncıların sorumluluğundadır. Marka ve içerik hakları ilgili sahiplerine aittir.", color = AppMuted2, fontSize = 10.sp)
                                    Text("Android 8.0 ve üzeri hedeflenir.", color = AppMuted2, fontSize = 10.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Divider(color = AppMuted2.copy(alpha = 0.25f))
                                    Text("Editör & Geliştirici", color = Accent, fontSize = 11.sp)
                                    Text("Mehmet Reşit Karadeniz", color = AppText, fontSize = 14.sp)
                                }
                                "themes" -> androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    items(listOf("midnight" to "Gece Mavisi", "amoled" to "AMOLED Siyah", "light" to "Açık", "turkey" to "Türkiye")) { item ->
                                        FilterChip(selected = selectedTheme == item.first, onClick = {
                                            selectedTheme = item.first
                                            context.getSharedPreferences("turkiye_tv_settings", Context.MODE_PRIVATE).edit().putString("theme", item.first).apply()
                                        }, label = { Text(item.second, fontSize = 11.sp) })
                                    }
                                }
                                "settings" -> Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text("Son güncelleme: ${lastUpdated.ifBlank { "Henüz alınmadı" }}", color = AppMuted, fontSize = 10.sp)
                                    Text("Konum izni yoksa hava durumu IP üzerinden yaklaşık belirlenir.", color = AppMuted2, fontSize = 10.sp)
                                    TextButton(onClick = {
                                        scope.launch {
                                            loadingInfo = true
                                            infoError = null
                                            try {
                                                val result = loadRates()
                                                rates = result.first
                                                rateDate = result.second
                                                var loc = location
                                                if (loc == null) {
                                                    val ip = loadIpLocation()
                                                    cityName = "${ip.city} (yaklaşık)"
                                                    loc = Location("ip").apply { latitude = ip.latitude; longitude = ip.longitude }
                                                    location = loc
                                                }
                                                if (loc != null) weather = loadWeather(loc.latitude, loc.longitude)
                                                lastUpdated = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date())
                                            } catch (_: Exception) { infoError = "Güncel bilgiler alınamadı. İnternet bağlantısını kontrol edin." }
                                            finally { loadingInfo = false }
                                        }
                                    }) { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Bilgileri yenile", fontSize = 11.sp) }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (selectedChannel == null && activeTab == "info") {
                    InfoDashboard(
                        cityName = cityName, weather = weather, rates = rates,
                        rateDate = rateDate, loading = loadingInfo, error = infoError,
                        expanded = infoExpanded, onToggle = { infoExpanded = !infoExpanded },
                        onEnableLocation = {
                            locationPermission.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
                        },
                        onRefreshRates = {
                            scope.launch {
                                loadingInfo = true
                                infoError = null
                                try {
                                    val result = loadRates()
                                    rates = result.first
                                    rateDate = result.second
                                    var loc = location
                                    if (loc == null) {
                                        val ip = loadIpLocation()
                                        cityName = "${ip.city} (yaklaşık)"
                                        loc = Location("ip").apply { latitude = ip.latitude; longitude = ip.longitude }
                                        location = loc
                                    }
                                    if (loc != null) weather = loadWeather(loc.latitude, loc.longitude)
                                    lastUpdated = SimpleDateFormat("HH:mm", Locale("tr", "TR")).format(Date())
                                } catch (_: Exception) {
                                    infoError = "Güncel bilgiler alınamadı. İnternet bağlantısını kontrol edin."
                                } finally { loadingInfo = false }
                            }
                        },
                        hasLocationPermission = hasLocationPermission
                    )
                }
                if (selectedChannel == null && activeTab == "channels") {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = search, onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Kanal ara") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara") },
                        singleLine = true, shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { category ->
                            FilterChip(selected = selectedCategory == category,
                                onClick = { selectedCategory = category }, label = { Text(category) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (selectedChannel != null) {
                    PlayerScreen(
                        channel = selectedChannel!!,
                        channels = (starterChannels + otherChannels).distinctBy { it.id },
                        onSelectChannel = { nextChannel ->
                            selectedChannel = nextChannel
                            isPlayerFullscreen = true
                        }
                    )
                } else {
                    if (activeTab == "channels" || activeTab == "favorites") Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (activeTab == "favorites") "Favori Kanallar" else "Tüm Kanallar", color = AppText, fontSize = 19.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${visibleChannels.size} kanal", color = AppMuted2, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                        if (activeTab == "news") item {
                            NewsSection(
                                news = newsItems, expanded = newsExpanded, loading = newsLoading, error = newsError,
                                onToggle = { newsExpanded = !newsExpanded },
                                onRefresh = {
                                    scope.launch {
                                        newsLoading = true; newsError = null
                                        try { newsItems = loadTurkeyNews() } catch (_: Exception) { newsError = "Haberler yenilenemedi." }
                                        finally { newsLoading = false }
                                    }
                                },
                                onOpen = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            )
                        }
                        if (activeTab == "videos") item {
                            VideoSection(
                                expanded = videosExpanded, onToggle = { videosExpanded = !videosExpanded },
                                onOpen = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            )
                        }
                        if (activeTab == "film") item {
                            FilmDiziSection(
                                onOpen = { packageName, url ->
                                    val appIntent = packageName?.let { context.packageManager.getLaunchIntentForPackage(it) }
                                    if (appIntent != null) {
                                        context.startActivity(appIntent)
                                    } else {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                            )
                        }
                        if (activeTab == "channels" || activeTab == "favorites") {
                            if (activeTab == "favorites" && visibleChannels.isEmpty()) {
                                item {
                                    Text("Henüz favori kanal eklemediniz. Kanallar sekmesindeki kalp simgesine dokunarak favori ekleyebilirsiniz.",
                                        color = AppMuted, modifier = Modifier.padding(16.dp), fontSize = 13.sp)
                                }
                            }
                            items(visibleChannels) { channel ->
                            ChannelCard(
                                channel = channel,
                                favorite = channel.id in favorites,
                                onSelect = { selectedChannel = channel; isPlayerFullscreen = true },
                                onFavorite = {
                                    favorites = if (channel.id in favorites) favorites - channel.id else favorites + channel.id
                                }
                            )
                            }
                        }

                    }
                }
            }
        }
    }
    }
}


@Composable
private fun ChannelLogo(channel: Channel, size: androidx.compose.ui.unit.Dp) {
    // Bilinen kanal logoları APK içine derleme sırasında eklenir; böylece çevrimdışı da görünür.
    val logoRes = when (channel.id) {
        "trt1" -> R.drawable.channel_trt1
        "trthaber" -> R.drawable.channel_trthaber
        "trtspor" -> R.drawable.channel_trtspor
        "trtbelgesel" -> R.drawable.channel_trtbelgesel
        "trt2" -> R.drawable.channel_trt2
        "trtcocuk" -> R.drawable.channel_trtcocuk
        "trtturk" -> R.drawable.channel_trtturk
        "trtmuzik" -> R.drawable.channel_trtmuzik
        "24tv" -> R.drawable.channel_24tv
        "360" -> R.drawable.channel_360
        "ahaber" -> R.drawable.channel_ahaber
        "ntv" -> R.drawable.channel_ntv
        "haberturk" -> R.drawable.channel_haberturk
        "halktv" -> R.drawable.channel_halktv
        "sozcu" -> R.drawable.channel_sozcu
        "tgrthaber" -> R.drawable.channel_tgrthaber
        "bloomberght" -> R.drawable.channel_bloomberght
        else -> 0
    }
    val mark = when (channel.id) {
        "trt1" -> "T1"
        "trthaber" -> "TH"
        "trtspor" -> "TS"
        "trtbelgesel" -> "TB"
        "trt2" -> "T2"
        "trtcocuk" -> "TC"
        "trtturk" -> "TT"
        "trtmuzik" -> "TM"
        "24tv" -> "24"
        "360" -> "360"
        "ahaber" -> "A"
        "ntv" -> "NTV"
        "haberturk" -> "HT"
        "halktv" -> "H"
        "sozcu" -> "SZC"
        "tgrthaber" -> "TG"
        "bloomberght" -> "BHT"
        else -> channel.name.take(2).uppercase(Locale("tr", "TR"))
    }
    Box(
        Modifier.size(size).background(Color(0xFF202B3C), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (logoRes != 0) {
            Image(
                painter = painterResource(id = logoRes),
                contentDescription = channel.name,
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                mark,
                color = Color.White,
                fontSize = if (size < 40.dp) 9.sp else 12.sp,
                maxLines = 1
            )
        }
    }
}
@Composable
private fun PlayerScreen(channel: Channel, channels: List<Channel>, onSelectChannel: (Channel) -> Unit) {
    var stripVisible by remember { mutableStateOf(true) }
    LaunchedEffect(channel.id, stripVisible) {
        if (stripVisible) {
            kotlinx.coroutines.delay(5000)
            stripVisible = false
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // Önce doğrudan video akışını dene; yoksa yayıncının resmî sayfasına geç.
        if (channel.streamUrl.isNotBlank()) {
            StreamPlayer(channel.streamUrl, Modifier.fillMaxSize())
        } else if (channel.webUrl.isNotBlank()) {
            // Doğrudan akış yoksa yalnızca Channel.kt içinde tanımlanan resmî yayıncı sayfasını aç.
            OfficialWebPlayer(channel.webUrl, Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(channel.name, color = Color.White, fontSize = 18.sp)
                    Text(
                        "Bu kanal için henüz resmî yayın sayfası tanımlanmamış.",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (stripVisible) {
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0x99080D18))
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChannelLogo(channel, 30.dp)
                    Spacer(Modifier.width(9.dp))
                    Text(channel.name, color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    Text("KANALLAR", color = Color.LightGray.copy(alpha = 0.8f), fontSize = 10.sp)
                }
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(channels, key = { it.id }) { item ->
                        val selected = item.id == channel.id
                        Column(
                            Modifier.width(66.dp)
                                .background(
                                    if (selected) Color(0xCC254D5B) else Color(0x44333333),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectChannel(item); stripVisible = true }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ChannelLogo(item, 38.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                item.name,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Ekrana dokununca gizlenen kanal şeridini yeniden göster.
        if (!stripVisible) {
            Box(
                Modifier.fillMaxSize().clickable { stripVisible = true }
            )
        }
    }
}

@Composable
private fun FilmDiziSection(onOpen: (String?, String) -> Unit) {
    data class FilmPlatform(
        val name: String,
        val description: String,
        val access: String,
        val url: String,
        val free: Boolean,
        val packageName: String? = null
    )
    var selectedFilter by remember { mutableStateOf("Tümü") }
    val platforms = listOf(
        FilmPlatform("puhutv", "Yerli dizi, film ve program arşivi.", "Ücretsiz içerikler · Reklam/üyelik koşulları değişebilir", "https://puhutv.com/", true),
        FilmPlatform("tabii", "TRT yapımları, diziler, filmler ve belgeseller.", "Ücretsiz içerikler + Premium seçenek", "https://www.tabii.com/", true),
        FilmPlatform("YouTube", "Yapımcıların ve televizyon kanallarının resmî film ve dizi yayınları.", "Ücretsiz içerikler · Reklamlı olabilir", "https://www.youtube.com/", true),
        FilmPlatform("TRT İzle", "TRT arşivi, programlar ve seçili film/dizi içerikleri.", "Ücretsiz içerikler", "https://www.trtizle.com/", true),
        FilmPlatform("Prime Video", "Film, dizi ve platform kataloğu.", "Abonelik veya içerik bazlı ücret gerekebilir", "https://www.primevideo.com/", false, "com.amazon.avod.thirdpartyclient"),
        FilmPlatform("Netflix", "Dizi, film ve belgesel kataloğu.", "Ücretli abonelik gerekir", "https://www.netflix.com/tr/", false, "com.netflix.mediaclient"),
        FilmPlatform("Kanal D", "Kanal D dizilerinin resmî bölüm ve arşiv sayfaları.", "Ücretsiz yayınlanan içerikler", "https://www.kanald.com.tr/", true),
        FilmPlatform("atv", "atv dizilerinin resmî bölüm ve arşiv sayfaları.", "Ücretsiz yayınlanan içerikler", "https://www.atv.com.tr/", true)
    )
    val visiblePlatforms = platforms.filter {
        when (selectedFilter) {
            "Ücretsiz" -> it.free
            "Abonelikli" -> !it.free
            else -> true
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("FİLM & DİZİ KEŞFET", color = Accent, fontSize = 11.sp, letterSpacing = 1.sp)
        Text("Ücretsiz içerikleri keşfet veya üye olduğun platformu aç.", color = AppMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Tümü", "Ücretsiz", "Abonelikli").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 11.sp) }
                )
            }
        }
        visiblePlatforms.forEach { platform ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(platform.packageName, platform.url) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(platform.name, color = AppText, fontSize = 17.sp)
                        Text(platform.description, color = AppMuted, fontSize = 11.sp)
                        Text(platform.access, color = if (platform.free) Accent else AppMuted2, fontSize = 10.sp)
                    }
                    Text("AÇ  ↗", color = Accent, fontSize = 11.sp)
                }
            }
        }
        Text(
            "Bilgi: Ücretsiz etiketi platformun ücretsiz içerik sunabildiğini belirtir; her film veya dizi ücretsiz olmayabilir. Netflix ve Prime Video, yüklüyse resmî uygulamalarında açılır; değilse resmî sitelerine yönlendirilir. İçerikler uygulamamızda barındırılmaz.",
            color = AppMuted2,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun NewsSection(
    news: List<NewsItem>, expanded: Boolean, loading: Boolean, error: String?,
    onToggle: () -> Unit, onRefresh: () -> Unit, onOpen: (String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onToggle)) {
                    Text("TÜRKİYE'DEN SON DAKİKA", color = AppText, fontSize = 15.sp)
                    Text("TRT Haber · Türkiye gündemi · ${news.size} haber", color = AppMuted2, fontSize = 10.sp)
                }
                if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Haberleri yenile", tint = Accent, modifier = Modifier.size(17.dp))
                }
                TextButton(onClick = onToggle, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(if (expanded) "Gizle ▲" else "Göster ▼", color = Accent, fontSize = 11.sp)
                }
            }
            if (expanded) {
                if (error != null) Text(error, color = Color(0xFFFFB86B), fontSize = 11.sp)
                if (!loading && news.isEmpty() && error == null) Text("Henüz haber bulunamadı.", color = AppMuted, fontSize = 11.sp)
                news.take(8).forEach { item ->
                    Divider(color = AppMuted2.copy(alpha = 0.2f))
                    Column(Modifier.fillMaxWidth().clickable { onOpen(item.link) }.padding(vertical = 8.dp)) {
                        Text(item.title, color = AppText, fontSize = 13.sp, maxLines = 2)
                        Text(item.published, color = AppMuted2, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoSection(expanded: Boolean, onToggle: () -> Unit, onOpen: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onToggle)) {
                    Text("RESMÎ HABER KANALLARININ VİDEOLARI", color = AppText, fontSize = 14.sp)
                    Text("YouTube · Doğrulanmış yayıncı kanalları", color = AppMuted2, fontSize = 10.sp)
                }
                TextButton(onClick = onToggle, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(if (expanded) "Gizle ▲" else "Göster ▼", color = Accent, fontSize = 11.sp)
                }
            }
            if (expanded) {
                officialVideoChannels.forEach { channel ->
                    Divider(color = AppMuted2.copy(alpha = 0.2f))
                    Row(Modifier.fillMaxWidth().clickable { onOpen(channel.url) }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Accent, modifier = Modifier.size(25.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(channel.name, color = AppText, fontSize = 13.sp)
                            Text(channel.description, color = AppMuted2, fontSize = 10.sp)
                        }
                        Text("Videoları aç ↗", color = Accent, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelCard(
    channel: Channel,
    favorite: Boolean,
    onSelect: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 78.dp).padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(channel, 58.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(channel.name, color = AppText, fontSize = 18.sp)
                Text(channel.category, color = AppMuted2, fontSize = 13.sp)
            }
            IconButton(onClick = onFavorite) {
                Icon(Icons.Default.Favorite, contentDescription = "Favori",
                    tint = if (favorite) Accent else AppMuted2)
            }
        }
    }
}

@Composable
private fun InfoDashboard(
    cityName: String, weather: WeatherInfo?, rates: List<FxRate>, rateDate: String,
    loading: Boolean, error: String?, expanded: Boolean, onToggle: () -> Unit,
    onEnableLocation: () -> Unit, onRefreshRates: () -> Unit, hasLocationPermission: Boolean
) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("GÜNCEL BİLGİLER", color = Accent, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(
                        text = "🌤  ${weather?.temperature ?: "—"}  ·  💱 USD ${rates.firstOrNull { it.code == "USD" }?.selling ?: "—"}",
                        color = AppText, fontSize = 13.sp
                    )
                }
                if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                IconButton(onClick = onRefreshRates, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Bilgileri yenile", tint = Accent, modifier = Modifier.size(17.dp))
                }
                TextButton(onClick = onToggle, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(if (expanded) "Gizle ▲" else "Detay ▼", color = Accent, fontSize = 12.sp)
                }
            }
            if (expanded) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                        Column(Modifier.padding(9.dp)) {
                            Text("HAVA DURUMU", color = AppMuted, fontSize = 10.sp)
                            Text(cityName, color = AppText, fontSize = 12.sp, maxLines = 1)
                            Text(weather?.temperature ?: "—", color = AppText, fontSize = 23.sp)
                            Text(weather?.description ?: "Konum bilgisi gerekli", color = Accent, fontSize = 10.sp)
                            Text("Hissedilen: ${weather?.feelsLike ?: "—"}", color = AppMuted, fontSize = 10.sp)
                            Text("Nem: ${weather?.humidity ?: "—"} · Rüzgâr: ${weather?.wind ?: "—"}", color = AppMuted, fontSize = 9.sp)
                            if (!hasLocationPermission) {
                                TextButton(onClick = onEnableLocation, contentPadding = PaddingValues(0.dp)) {
                                    Text("Konum izni ver", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                        Column(Modifier.padding(9.dp)) {
                            Text("DÖVİZ KURLARI", color = AppMuted, fontSize = 10.sp)
                            Text("TCMB · ${rateDate.ifBlank { "Son yayımlanan" }}", color = AppMuted2, fontSize = 9.sp)
                            if (rates.isEmpty()) {
                                Text("Kur bilgisi yükleniyor", color = AppText, fontSize = 11.sp)
                            } else {
                                rates.forEach { rate ->
                                    Text(rate.code, color = Accent, fontSize = 10.sp)
                                    Text("Alış ${rate.buying}", color = AppText, fontSize = 10.sp)
                                    Text("Satış ${rate.selling}", color = AppMuted, fontSize = 9.sp)
                                }
                            }
                            Text("Gösterge kurudur.", color = AppMuted2, fontSize = 9.sp)
                        }
                    }
                }
                if (error != null) Text(error, color = Color(0xFFFFB86B), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun OfficialWebPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val webView = remember(url) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            setBackgroundColor(android.graphics.Color.BLACK)
            loadUrl(url)
        }
    }
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
        }
    }
    AndroidView(
        factory = { webView },
        modifier = modifier.fillMaxSize()
    )
}

@Composable
private fun StreamPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var playbackError by remember(url) { mutableStateOf<String?>(null) }
    var isBuffering by remember(url) { mutableStateOf(true) }
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    playbackError = when (error.errorCode) {
                        androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ->
                            "Yayın sunucusuna bağlanılamadı. Biraz sonra tekrar deneyin."
                        androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
                        androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED ->
                            "Yayın biçimi desteklenmiyor veya yayın adresi değiştirilmiş."
                        else -> "Bu kanal şu anda oynatılamıyor. Yayıncı erişimi kısıtlamış olabilir."
                    }
                    isBuffering = false
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    isBuffering = playbackState == androidx.media3.common.Player.STATE_BUFFERING ||
                        playbackState == androidx.media3.common.Player.STATE_IDLE
                    if (playbackState == androidx.media3.common.Player.STATE_READY) playbackError = null
                }
            })
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    Box(modifier = modifier.background(Color.Black), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx -> PlayerView(ctx).apply {
                this.player = player
                // Yayın görüntüsünü ekranı dolduracak şekilde ölçekle; kenarlardaki siyah boşlukları kaldır.
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                useController = false
                keepScreenOn = true
            } },
            update = { it.player = player },
            modifier = Modifier.fillMaxSize()
        )
        if (isBuffering && playbackError == null) {
            CircularProgressIndicator(color = Accent)
        }
        playbackError?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(0.88f),
                colors = CardDefaults.cardColors(containerColor = Color(0xEE151C2C)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Yayın açılamadı", color = AppText, fontSize = 18.sp)
                    Text(message, color = AppMuted, fontSize = 14.sp)
                    Button(onClick = {
                        playbackError = null
                        isBuffering = true
                        player.seekTo(0)
                        player.prepare()
                        player.play()
                    }) { Text("Tekrar dene") }
                }
            }
        }
    }
}
