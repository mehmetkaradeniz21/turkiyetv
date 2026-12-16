package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    // Yalnızca doğrulanmış doğrudan video akışı kullanılır.
    val streamUrl: String,
    // Web sayfası oynatıcıya yönlendirme amacıyla kullanılmaz.
    val webUrl: String = ""
)

// TRT'nin kendi medya.trt.com.tr altyapısındaki doğrudan HLS yayınları.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "https://tv-trt1.medya.trt.com.tr/master_720.m3u8"),
    Channel("trthaber", "TRT Haber", "Haber", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtspor", "TRT Spor", "Spor", "https://tv-trtspor.medya.trt.com.tr/master.m3u8"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "https://tv-trtbelgesel.medya.trt.com.tr/master_720.m3u8")
)

val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", "https://tv-trt2.medya.trt.com.tr/master.m3u8"),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", "https://tv-trtcocuk.live.trt.com.tr/master_720.m3u8"),
    Channel("trtturk", "TRT Türk", "Ulusal", "https://tv-trtturk.medya.trt.com.tr/master.m3u8"),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", "https://tv-trtmuzik.medya.trt.com.tr/master.m3u8"),
    Channel("24tv", "24 TV", "Haber", ""),
    Channel("360", "360", "Ulusal", ""),
    Channel("ahaber", "A Haber", "Haber", ""),
    Channel("ntv", "NTV", "Haber", ""),
    Channel("haberturk", "Habertürk", "Haber", ""),
    Channel("halktv", "Halk TV", "Haber", ""),
    Channel("sozcu", "Sözcü TV", "Haber", ""),
    Channel("tgrthaber", "TGRT Haber", "Haber", ""),
    Channel("bloomberght", "Bloomberg HT", "Haber", "")
)
