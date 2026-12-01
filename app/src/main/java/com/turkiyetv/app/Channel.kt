package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String = "",
    val officialUrl: String = ""
)

val starterChannels = listOf(
    // Ulusal kanallar
    Channel("trt1", "TRT 1", "Ulusal", officialUrl = "https://www.tabii.com/tr/watch/live/trt1"),
    Channel("atv", "ATV", "Ulusal", officialUrl = "https://www.atv.com.tr/canli-yayin"),
    Channel("kanald", "Kanal D", "Ulusal", officialUrl = "https://www.kanald.com.tr/canli-yayin/"),
    Channel("showtv", "Show TV", "Ulusal", officialUrl = "https://www.showtv.com.tr/canli-yayin/"),
    Channel("startv", "Star TV", "Ulusal", officialUrl = "https://www.startv.com.tr/canli-yayin"),
    Channel("now", "NOW", "Ulusal", officialUrl = "https://www.nowtv.com.tr/canli-yayin"),
    Channel("tv8", "TV8", "Ulusal", officialUrl = "https://www.tv8.com.tr/canli-yayin"),
    Channel("kanal7", "Kanal 7", "Ulusal", officialUrl = "https://www.kanal7.com/canli-izle"),

    // Haber kanalları
    Channel("trthaber", "TRT Haber", "Haber", officialUrl = "https://www.tabii.com/tr/watch/live/trthaber"),
    Channel("cnnturk", "CNN Türk", "Haber", officialUrl = "https://www.cnnturk.com/canli-yayin"),
    Channel("ntv", "NTV", "Haber", officialUrl = "https://www.ntv.com.tr/canli-yayin"),
    Channel("haberturk", "Habertürk", "Haber", officialUrl = "https://www.haberturk.com/canliyayin"),
    Channel("ahaber", "A Haber", "Haber", officialUrl = "https://www.ahaber.com.tr/video/canli-yayin"),
    Channel("24tv", "24 TV", "Haber", officialUrl = "https://www.yirmidort.tv/canli-yayin"),

    // Spor kanalları
    Channel("trtspor", "TRT Spor", "Spor", officialUrl = "https://www.tabii.com/tr/watch/live/trtspor"),
    Channel("aspor", "A Spor", "Spor", officialUrl = "https://www.aspor.com.tr/video/canli-yayin"),

    // Diğer TRT kanalları
    Channel("trtcocuk", "TRT Çocuk", "Çocuk", officialUrl = "https://www.tabii.com/tr/watch/live/trtcocuk"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", officialUrl = "https://www.tabii.com/tr/watch/live/trtbelgesel")
)
