package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    // Yalnızca doğrulanmış doğrudan video akışları oynatılır.
    val streamUrl: String,
    // Geriye dönük uyumluluk için tutuluyor; TV oynatıcısı webUrl açmaz.
    val webUrl: String = ""
)

// Doğrudan yayın adresi doğrulanmadığı için streamUrl alanları şimdilik boş.
// Kanal seçildiğinde web sitesi açılmaz; yayın bağlantısı bulunamadığı bildirilir.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", ""),
    Channel("trthaber", "TRT Haber", "Haber", ""),
    Channel("trtspor", "TRT Spor", "Spor", ""),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "")
)

val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", ""),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", ""),
    Channel("trtturk", "TRT Türk", "Ulusal", ""),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", ""),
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
