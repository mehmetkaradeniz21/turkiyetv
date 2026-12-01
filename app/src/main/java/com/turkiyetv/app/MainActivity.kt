package com.turkiyetv.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ActivityInfo
import android.view.View
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.w3c.dom.Element
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

private val Background = Color(0xFF090D18)
private val SurfaceDark = Color(0xFF151C2C)
private val Accent = Color(0xFF42D6B4)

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
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var permissionVersion by remember { mutableIntStateOf(0) }
    var location by remember { mutableStateOf<Location?>(null) }
    var cityName by remember { mutableStateOf("Konum bekleniyor") }
    var weather by remember { mutableStateOf<WeatherInfo?>(null) }
    var rates by remember { mutableStateOf<List<FxRate>>(emptyList()) }
    var rateDate by remember { mutableStateOf("") }
    var infoError by remember { mutableStateOf<String?>(null) }
    var loadingInfo by remember { mutableStateOf(false) }
    var infoExpanded by remember { mutableStateOf(false) }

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
            cityName = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    android.location.Geocoder(context, Locale("tr", "TR"))
                        .getFromLocation(loc.latitude, loc.longitude, 1)
                        ?.firstOrNull()?.locality
                        ?: "Bulunduğunuz konum"
                } catch (_: Exception) { "Bulunduğunuz konum" }
            }
        } catch (_: Exception) {
            infoError = "Hava durumu alınamadı. İnternet bağlantınızı kontrol edin."
        } finally { loadingInfo = false }
    }

    LaunchedEffect(Unit) {
        try {
            val result = loadRates()
            rates = result.first
            rateDate = result.second
        } catch (_: Exception) {
            infoError = "Kur bilgileri şu anda alınamadı."
        }
    }

    val categories = listOf("Tümü", "Ulusal", "Haber", "Spor", "Çocuk", "Belgesel")
    val visibleChannels = starterChannels.filter {
        (selectedCategory == "Tümü" || it.category == selectedCategory) &&
            it.name.contains(search, ignoreCase = true)
    }

    LaunchedEffect(selectedChannel) {
        val window = activity?.window ?: return@LaunchedEffect
        if (selectedChannel != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        } else {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = SurfaceDark, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Background) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Background).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(12.dp))
                Text("TÜRKİYE TV", color = Accent, fontSize = 17.sp, letterSpacing = 3.sp)
                Text("Televizyonun her yerde.", color = Color.White, fontSize = 27.sp)
                Spacer(Modifier.height(14.dp))

                if (selectedChannel == null) {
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
                            loadingInfo = true
                        },
                        hasLocationPermission = hasLocationPermission
                    )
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
                    val channel = selectedChannel!!
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(channel.name, color = Color.White, fontSize = 22.sp)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { selectedChannel = null }) { Text("Kapat") }
                    }
                    Spacer(Modifier.height(4.dp))
                    if (channel.streamUrl.isNotBlank()) {
                        StreamPlayer(channel.streamUrl, Modifier.fillMaxWidth().weight(1f))
                    } else if (channel.officialUrl.isNotBlank()) {
                        OfficialWebPlayer(channel.officialUrl, Modifier.fillMaxWidth().weight(1f))
                    } else {
                        Card(modifier = Modifier.fillMaxWidth().weight(1f),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Text("Bu kanal için henüz resmî yayın adresi eklenmedi.",
                                Modifier.padding(18.dp), color = Color.LightGray)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Kanallar", color = Color.White, fontSize = 19.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${visibleChannels.size} kanal", color = Color.Gray, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                        items(visibleChannels) { channel ->
                            Card(
                                Modifier.fillMaxWidth().clickable { selectedChannel = channel },
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(Modifier.fillMaxWidth().heightIn(min = 78.dp).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(58.dp).background(Color(0xFF26344A), RoundedCornerShape(15.dp)),
                                        contentAlignment = Alignment.Center) { Text(channel.name.take(2), color = Accent, fontSize = 19.sp) }
                                    Spacer(Modifier.width(16.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(channel.name, color = Color.White, fontSize = 18.sp)
                                        Text(channel.category, color = Color.Gray, fontSize = 13.sp)
                                    }
                                    IconButton(onClick = {
                                        favorites = if (channel.id in favorites) favorites - channel.id else favorites + channel.id
                                    }) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Favori",
                                            tint = if (channel.id in favorites) Accent else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2B)),
                        shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TÜRKİYE TV", color = Accent, fontSize = 12.sp, letterSpacing = 2.sp)
                            Text("Editör & Geliştirici · Mehmet Reşit Karadeniz", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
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
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2B)),
        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("GÜNCEL BİLGİLER", color = Accent, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(
                        text = "🌤  ${weather?.temperature ?: "—"}  ·  💱 USD ${rates.firstOrNull { it.code == "USD" }?.selling ?: "—"}",
                        color = Color.White, fontSize = 13.sp
                    )
                }
                if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                TextButton(onClick = onToggle, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(if (expanded) "Gizle ▲" else "Detay ▼", color = Accent, fontSize = 12.sp)
                }
            }
            if (expanded) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                        Column(Modifier.padding(9.dp)) {
                            Text("HAVA DURUMU", color = Color.LightGray, fontSize = 10.sp)
                            Text(cityName, color = Color.White, fontSize = 12.sp, maxLines = 1)
                            Text(weather?.temperature ?: "—", color = Color.White, fontSize = 23.sp)
                            Text(weather?.description ?: "Konum bilgisi gerekli", color = Accent, fontSize = 10.sp)
                            Text("Hissedilen: ${weather?.feelsLike ?: "—"}", color = Color.LightGray, fontSize = 10.sp)
                            Text("Nem: ${weather?.humidity ?: "—"} · Rüzgâr: ${weather?.wind ?: "—"}", color = Color.LightGray, fontSize = 9.sp)
                            if (!hasLocationPermission) {
                                TextButton(onClick = onEnableLocation, contentPadding = PaddingValues(0.dp)) {
                                    Text("Konum izni ver", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                        Column(Modifier.padding(9.dp)) {
                            Text("DÖVİZ KURLARI", color = Color.LightGray, fontSize = 10.sp)
                            Text("TCMB · ${rateDate.ifBlank { "Son yayımlanan" }}", color = Color.Gray, fontSize = 9.sp)
                            if (rates.isEmpty()) {
                                Text("Kur bilgisi yükleniyor", color = Color.White, fontSize = 11.sp)
                            } else {
                                rates.forEach { rate ->
                                    Text(rate.code, color = Accent, fontSize = 10.sp)
                                    Text("Alış ${rate.buying}", color = Color.White, fontSize = 10.sp)
                                    Text("Satış ${rate.selling}", color = Color.LightGray, fontSize = 9.sp)
                                }
                            }
                            Text("Gösterge kurudur.", color = Color.Gray, fontSize = 9.sp)
                        }
                    }
                }
                if (error != null) Text(error, color = Color(0xFFFFB86B), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun StreamPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(factory = { ctx -> PlayerView(ctx).apply { this.player = player } }, modifier = modifier)
}

@Suppress("SetJavaScriptEnabled")
@Composable
private fun OfficialWebPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findComponentActivity() }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                setBackgroundColor(android.graphics.Color.BLACK)
                isFocusable = true
                isFocusableInTouchMode = true
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)
                settings.loadsImagesAutomatically = true
                settings.allowContentAccess = true
                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                // Let the broadcaster's player control playback after the user taps Play.
                settings.mediaPlaybackRequiresUserGesture = true
                android.webkit.CookieManager.getInstance().setAcceptCookie(true)
                android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView, request: android.webkit.WebResourceRequest
                    ): Boolean {
                        val scheme = request.url.scheme?.lowercase(Locale.ROOT)
                        return scheme != "https" && scheme != "http"
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    private var fullScreenView: View? = null
                    private var fullScreenCallback: WebChromeClient.CustomViewCallback? = null
                    private var previousOrientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

                    override fun onShowCustomView(view: View, callback: WebChromeClient.CustomViewCallback) {
                        val activity = hostActivity
                        val decor = activity?.window?.decorView as? android.view.ViewGroup
                        if (activity == null || decor == null || fullScreenView != null) {
                            callback.onCustomViewHidden()
                            return
                        }
                        previousOrientation = activity.requestedOrientation
                        fullScreenView = view
                        fullScreenCallback = callback
                        view.setBackgroundColor(android.graphics.Color.BLACK)
                        decor.addView(view, android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        ))
                        this@apply.visibility = View.GONE
                        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        activity.window.decorView.systemUiVisibility = (
                            View.SYSTEM_UI_FLAG_FULLSCREEN or
                                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            )
                    }

                    override fun onHideCustomView() {
                        val activity = hostActivity
                        val decor = activity?.window?.decorView as? android.view.ViewGroup
                        fullScreenView?.let { decor?.removeView(it) }
                        fullScreenView = null
                        this@apply.visibility = View.VISIBLE
                        fullScreenCallback?.onCustomViewHidden()
                        fullScreenCallback = null
                        activity?.requestedOrientation = previousOrientation
                        activity?.window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) webView.loadUrl(url)
            webView.onResume()
        },
        modifier = modifier
    )
}

private tailrec fun android.content.Context.findComponentActivity(): ComponentActivity? =
    when (this) {
        is ComponentActivity -> this
        is android.content.ContextWrapper -> baseContext.findComponentActivity()
        else -> null
    }
