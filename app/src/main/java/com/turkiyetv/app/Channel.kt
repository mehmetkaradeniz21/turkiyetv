package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String = "",
    val officialUrl: String = ""
)

val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", officialUrl = "https://www.tabii.com/tr/watch/live/trt1"),
    Channel("trthaber", "TRT Haber", "Haber", officialUrl = "https://www.tabii.com/tr/watch/live/trthaber"),
    Channel("trtspor", "TRT Spor", "Spor", officialUrl = "https://www.tabii.com/tr/watch/live/trtspor"),
    Channel("trtcocuk", "TRT Çocuk", "Çocuk", officialUrl = "https://www.tabii.com/tr/watch/live/trtcocuk"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", officialUrl = "https://www.tabii.com/tr/watch/live/trtbelgesel")
)
