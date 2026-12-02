package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    // Doğrudan HLS/DASH akışları yayıncı izni doğrulanmadığı için kullanılmıyor.
    val streamUrl: String,
    // Kullanıcıyı yayıncının kendi resmî web sayfasına yönlendirir.
    val webUrl: String = ""
)

// Kanal adları yalnızca yayıncıları tanımlamak için kullanılır.
// Uygulama yayınları kendi sunucularından yeniden yayımlamaz.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trthaber", "TRT Haber", "Haber", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trtspor", "TRT Spor", "Spor", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "", "https://www.trt.net.tr/yayin-akisi")
)

// Doğrudan yayın akışları kaldırıldı. Erişilebilen resmî yayıncı sayfaları açılır.
// Resmî canlı sayfası doğrulanamayan kanallar için yayın bağlantısı eklenmedi.
val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trtturk", "TRT Türk", "Ulusal", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", "", "https://www.trt.net.tr/yayin-akisi"),
    Channel("24tv", "24 TV", "Haber", "", ""),
    Channel("360", "360", "Ulusal", "", "https://www.tv360.com.tr/"),
    Channel("ahaber", "A Haber", "Haber", "", "https://www.ahaber.com.tr/video/canli-yayin"),
    Channel("ntv", "NTV", "Haber", "", "https://www.ntv.com.tr/"),
    Channel("haberturk", "Habertürk", "Haber", "", "https://www.haberturk.com/canliyayin/"),
    Channel("halktv", "Halk TV", "Haber", "", "https://halktv.com.tr/canli-yayin"),
    Channel("sozcu", "Sözcü TV", "Haber", "", "https://www.szctv.com.tr/canli-yayin-izle"),
    Channel("tgrthaber", "TGRT Haber", "Haber", "", "https://www.tgrthaber.com/canli"),
    Channel("bloomberght", "Bloomberg HT", "Haber", "", "https://www.bloomberght.com/tv")
)
