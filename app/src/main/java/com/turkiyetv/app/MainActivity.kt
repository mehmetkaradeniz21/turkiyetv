package com.turkiyetv.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Background = Color(0xFF090D18)
private val SurfaceDark = Color(0xFF151C2C)
private val Accent = Color(0xFF42D6B4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TurkiyeTvApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurkiyeTvApp() {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    val categories = listOf("Tümü", "Ulusal", "Haber", "Spor", "Çocuk", "Belgesel")
    val visibleChannels = starterChannels.filter {
        (selectedCategory == "Tümü" || it.category == selectedCategory) &&
            it.name.contains(search, ignoreCase = true)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = SurfaceDark, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Background) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Background).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(22.dp))
                Text("TÜRKİYE TV", color = Accent, fontSize = 13.sp, letterSpacing = 3.sp)
                Text("Televizyonun her yerde.", color = Color.White, fontSize = 25.sp)
                Spacer(Modifier.height(16.dp))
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
                Spacer(Modifier.height(16.dp))
                if (selectedChannel != null) {
                    val channel = selectedChannel!!
                    Text(channel.name, color = Color.White, fontSize = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    if (channel.streamUrl.isNotBlank()) {
                        StreamPlayer(channel.streamUrl, Modifier.fillMaxWidth().weight(1f))
                    } else if (channel.officialUrl.isNotBlank()) {
                        OfficialWebPlayer(channel.officialUrl, Modifier.fillMaxWidth().weight(1f))
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Text("Bu kanal için henüz resmî yayın adresi eklenmedi.",
                                Modifier.padding(18.dp), color = Color.LightGray)
                        }
                    }
                    TextButton(onClick = { selectedChannel = null }) { Text("Kanal listesine dön") }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Kanallar", color = Color.White, fontSize = 19.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${visibleChannels.size} kanal", color = Color.Gray, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(visibleChannels) { channel ->
                            Card(
                                Modifier.fillMaxWidth().clickable {
                                    selectedChannel = channel
                                },
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(44.dp).background(Color(0xFF26344A), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center) {
                                        Text(channel.name.take(2), color = Accent)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(channel.name, color = Color.White)
                                        Text(channel.category, color = Color.Gray, fontSize = 12.sp)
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
                }
                if (selectedChannel == null) {
                Spacer(Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2B)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("TÜRKİYE TV", color = Accent, fontSize = 13.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Editör & Geliştirici", color = Color.LightGray, fontSize = 11.sp)
                        Text("Mehmet Reşit Karadeniz", color = Color.White, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Yalnızca yayın izni bulunan resmî akışlar eklenecektir.", color = Color.Gray, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun StreamPlayer(url: String, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(
        factory = { ctx -> PlayerView(ctx).apply { this.player = player } },
        modifier = modifier
    )
}

 
@Suppress("SetJavaScriptEnabled")
@Composable
private fun OfficialWebPlayer(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) webView.loadUrl(url)
        },
        modifier = modifier
    )
}
