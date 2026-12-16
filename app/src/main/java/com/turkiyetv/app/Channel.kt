package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    // Varsa doğrulanmış doğrudan video akışı önceliklidir.
    val streamUrl: String,
    // Doğrudan akış yoksa yayıncının resmî sayfası uygulama içi WebView'da açılır.
    val webUrl: String = ""
)

val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "", "https://www.trt1.com.tr/canli-izle"),
    Channel("trthaber", "TRT Haber", "Haber", "", "https://www.trthaber.com/canli-yayin-izle.html"),
    Channel("trtspor", "TRT Spor", "Spor", "", "https://www.trtspor.com.tr/canli-yayin-izle"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "", "https://www.trtbelgesel.com.tr/")
)

val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", "", "https://www.trt2.com.tr/"),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", "", "https://www.trtcocuk.net.tr/"),
    Channel("trtturk", "TRT Türk", "Ulusal", "", "https://www.trtturk.com.tr/"),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", "", "https://www.trtmuzik.net.tr/"),
    Channel("24tv", "24 TV", "Haber", "", "https://www.yirmidort.tv/canli-yayin"),
    Channel("360", "360", "Ulusal", "", "https://www.tv360.com.tr/canli-yayin"),
    Channel("ahaber", "A Haber", "Haber", "", "https://www.ahaber.com.tr/canli-yayin"),
    Channel("ntv", "NTV", "Haber", "", "https://www.ntv.com.tr/canli-yayin"),
    Channel("haberturk", "Habertürk", "Haber", "", "https://www.haberturk.com/canliyayin"),
    Channel("halktv", "Halk TV", "Haber", "", "https://halktv.com.tr/canli-yayin"),
    Channel("sozcu", "Sözcü TV", "Haber", "", "https://www.szctv.com.tr/canli-yayin"),
    Channel("tgrthaber", "TGRT Haber", "Haber", "", "https://www.tgrthaber.com/canli-yayin"),
    Channel("bloomberght", "Bloomberg HT", "Haber", "", "https://www.bloomberght.com/canli-yayin")
)
