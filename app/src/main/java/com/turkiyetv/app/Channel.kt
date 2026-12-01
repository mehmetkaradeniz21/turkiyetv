package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String
)

// Yalnızca TRT'nin kendi medya.trt.com.tr yayın altyapısındaki HLS akışları.
// Yayın adresleri değişirse kanal oynatıcısı hata mesajı gösterir.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "https://tv-trt1.medya.trt.com.tr/master_720.m3u8"),
    Channel("trthaber", "TRT Haber", "Haber", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtspor", "TRT Spor", "Spor", "https://tv-trtspor.medya.trt.com.tr/master.m3u8"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "https://tv-trtbelgesel.medya.trt.com.tr/master_720.m3u8")
)
