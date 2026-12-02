package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    // Doğrudan yayın akışları, yayıncı izni doğrulanmadığı için kullanılmıyor.
    val streamUrl: String,
    // Yayıncının kendi sayfası; sayfanın oynatma/erişim koşulları yayıncıya aittir.
    val webUrl: String = ""
)

// Kanal adları yalnızca ilgili yayıncıyı tanımlamak amacıyla gösterilir.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "", "https://www.tabii.com/tr/watch/live/trt1?trackId=150002"),
    Channel("trthaber", "TRT Haber", "Haber", "", "https://www.tabii.com/tr"),
    Channel("trtspor", "TRT Spor", "Spor", "", "https://www.tabii.com/tr"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "", "https://www.tabii.com/tr")
)

// Yalnızca yayıncıların resmî sayfaları kullanılır; doğrulanamayanlar boş bırakılır.
val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", "", "https://www.tabii.com/tr"),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", "", "https://www.tabii.com/tr"),
    Channel("trtturk", "TRT Türk", "Ulusal", "", "https://www.trt.net.tr/"),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", "", "https://www.trt.net.tr/"),
    Channel("24tv", "24 TV", "Haber", "", ""),
    Channel("360", "360", "Ulusal", "", "https://www.tv360.com.tr/canli-yayin"),
    Channel("ahaber", "A Haber", "Haber", "", "https://www.ahaber.com.tr/video/canli-yayin"),
    Channel("ntv", "NTV", "Haber", "", ""),
    Channel("haberturk", "Habertürk", "Haber", "", "https://www.haberturk.com/canliyayin/"),
    Channel("halktv", "Halk TV", "Haber", "", "https://halktv.com.tr/canli-yayin"),
    Channel("sozcu", "Sözcü TV", "Haber", "", "https://www.szctv.com.tr/canli-yayin-izle"),
    Channel("tgrthaber", "TGRT Haber", "Haber", "", "https://www.tgrthaber.com/canli"),
    Channel("bloomberght", "Bloomberg HT", "Haber", "", "https://www.bloomberght.com/tv")
)
