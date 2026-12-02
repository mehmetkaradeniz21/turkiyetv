package com.turkiyetv.app

data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String,
    val webUrl: String = ""
)

// Ana ekranda görünen TRT kanalları.
val starterChannels = listOf(
    Channel("trt1", "TRT 1", "Ulusal", "https://tv-trt1.medya.trt.com.tr/master_720.m3u8"),
    Channel("trthaber", "TRT Haber", "Haber", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtspor", "TRT Spor", "Spor", "https://tv-trtspor.medya.trt.com.tr/master.m3u8"),
    Channel("trtbelgesel", "TRT Belgesel", "Belgesel", "https://tv-trtbelgesel.medya.trt.com.tr/master_720.m3u8")
)

// Sayfanın altındaki açılır-kapanır ek kanal bölümü.
// Yayınlar HLS (.m3u8) adresleridir; sağlayıcı tarafındaki değişikliklerde erişim kesilebilir.
val otherChannels = listOf(
    Channel("trt2", "TRT 2", "Belgesel", "https://tv-trt2.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtcocuk", "TRT Çocuk", "Ulusal", "https://tv-trtcocuk.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtturk", "TRT Türk", "Ulusal", "https://tv-trtturk.medya.trt.com.tr/master_720.m3u8"),
    Channel("trtmuzik", "TRT Müzik", "Belgesel", "https://tv-trtmuzik.medya.trt.com.tr/master_720.m3u8"),
    Channel("24tv", "24 TV", "Haber", "https://turkmedya-live.ercdn.net/tv24/tv24_1080p.m3u8"),
    Channel("360", "360", "Ulusal", "https://turkmedya-live.ercdn.net/tv360/tv360_1080p.m3u8"),
    Channel("ahaber", "A Haber", "Haber", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/ahaber/ahaber_720p.m3u8"),
    Channel("ntv", "NTV", "Haber", "https://dogus.daioncdn.net/ntv/ntv_720p.m3u8"),
    Channel("haberturk", "Habertürk", "Haber", "https://ciner.daioncdn.net/haberturktv/haberturktv_720p.m3u8"),
    Channel("halktv", "Halk TV", "Haber", "", "https://halktv.com.tr/canli-yayin"),
    Channel("sozcu", "Sözcü TV", "Haber", "", "https://www.szctv.com.tr/canli-yayin-izle"),
    Channel("tgrthaber", "TGRT Haber", "Haber", "https://canli.tgrthaber.com/tgrt.m3u8"),
    Channel("bloomberght", "Bloomberg HT", "Haber", "https://ciner.daioncdn.net/bloomberght/bloomberght_720p.m3u8")
)
