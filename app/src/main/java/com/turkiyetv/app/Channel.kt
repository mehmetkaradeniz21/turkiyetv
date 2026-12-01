package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String = ""
)

val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal"),
    Channel("trthaber", "TRT Haber", "Haber"),
    Channel("trtspor", "TRT Spor", "Spor"),
    Channel("trtcocuk", "TRT Çocuk", "Çocuk"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel")
)
