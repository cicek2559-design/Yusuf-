package com.example.data

object WordByWordData {
    val bundledAyahsBySurah: Map<Int, List<AyahData>> = mapOf(
        // 1. Fâtiha (7 ayet — toplam 29 kelime, Uthmani/Quran.com kelime sırasıyla birebir uyumlu)
        1 to listOf(
            AyahData(
                number = 1,
                translation = "Rahmân ve Rahîm olan Allah'ın adıyla.",
                words = listOf(
                    QuranWord("بِسْمِ", "adıyla", "س م و", WordCategory.EDAT, "bi- + ism"),
                    QuranWord("اللَّهِ", "Allah'ın", "أ ل ه", WordCategory.ISIM, "özel isim"),
                    QuranWord("الرَّحْمٰنِ", "Rahmân", "ر ح م", WordCategory.SIFAT, "geniş merhamet"),
                    QuranWord("الرَّحِيمِ", "Rahîm", "ر ح م", WordCategory.SIFAT, "sürekli ikram"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "Hamd, âlemlerin Rabbi Allah'a mahsustur.",
                words = listOf(
                    QuranWord("الْحَمْدُ", "hamd / övgü", "ح م د", WordCategory.ISIM, "şükür ve övgü"),
                    QuranWord("لِلَّهِ", "Allah'adır", "أ ل ه", WordCategory.ISIM, "li- + Allah"),
                    QuranWord("رَبِّ", "Rabbi", "ر ب ب", WordCategory.ISIM, "sahip, terbiye eden"),
                    QuranWord("الْعَالَمِينَ", "âlemlerin", "ع ل م", WordCategory.ISIM, "tüm varlıklar"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "O, Rahmân'dır ve Rahîm'dir.",
                words = listOf(
                    QuranWord("الرَّحْمٰنِ", "Rahmân", "ر ح م", WordCategory.SIFAT, "engin merhamet"),
                    QuranWord("الرَّحِيمِ", "Rahîm", "ر ح م", WordCategory.SIFAT, "sürekli bağışlayan"),
                ),
            ),
            AyahData(
                number = 4,
                translation = "Din (hesap) gününün sahibidir.",
                words = listOf(
                    QuranWord("مَالِكِ", "sahibi / meliki", "م ل ك", WordCategory.ISIM, "mutlak hüküm sahibi"),
                    QuranWord("يَوْمِ", "gününün", "ي و م", WordCategory.ISIM, "zaman / gün"),
                    QuranWord("الدِّينِ", "din / hesap", "د ي ن", WordCategory.ISIM, "karşılık ve adalet"),
                ),
            ),
            AyahData(
                number = 5,
                translation = "Yalnız sana ibadet eder ve yalnız senden yardım dileriz.",
                words = listOf(
                    QuranWord("إِيَّاكَ", "yalnız sana", "ا ي ي", WordCategory.EDAT, "vurgu zamiri"),
                    QuranWord("نَعْبُدُ", "kulluk ederiz", "ع ب د", WordCategory.FIIL, "muzari çoğul"),
                    QuranWord("وَإِيَّاكَ", "ve yalnız senden", "ا ي ي", WordCategory.EDAT, "ve + zamir"),
                    QuranWord("نَسْتَعِينُ", "yardım dileriz", "ع و ن", WordCategory.FIIL, "istif'âl babı"),
                ),
            ),
            AyahData(
                number = 6,
                translation = "Bizi dosdoğru yola ilet.",
                words = listOf(
                    QuranWord("اهْدِنَا", "bizi ilet", "ه د ي", WordCategory.FIIL, "emir + biz"),
                    QuranWord("الصِّرَاطَ", "yola", "ص ر ط", WordCategory.ISIM, "açık ve geniş yol"),
                    QuranWord("الْمُسْتَقِيمَ", "dosdoğru", "ق و م", WordCategory.SIFAT, "eğriliği olmayan"),
                ),
            ),
            AyahData(
                number = 7,
                translation = "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapıtanlarınkine değil.",
                words = listOf(
                    QuranWord("صِرَاطَ", "yoluna", "ص ر ط", WordCategory.ISIM, "bedel isim"),
                    QuranWord("الَّذِينَ", "o kimselerin", "ل ذ ي", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("أَنْعَمْتَ", "nimet verdin", "ن ع م", WordCategory.FIIL, "mazi fiil"),
                    QuranWord("عَلَيْهِمْ", "onlara", "ع ل و", WordCategory.EDAT, "alâ + onlar"),
                    QuranWord("غَيْرِ", "değil / hariç", "غ ي ر", WordCategory.EDAT, "istisna"),
                    QuranWord("الْمَغْضُوبِ", "gazaba uğrayanların", "غ ض ب", WordCategory.SIFAT, "ism-i mef'ûl"),
                    QuranWord("عَلَيْهِمْ", "kendilerine", "ع ل و", WordCategory.EDAT, "alâ + onlar"),
                    QuranWord("وَلَا", "ve değil", "ل ا", WordCategory.EDAT, "olumsuzluk"),
                    QuranWord("الضَّالِّينَ", "sapıtanların", "ض ل ل", WordCategory.SIFAT, "ism-i fâil çoğul"),
                ),
            ),
        ),

        // 103. Asr (3 ayet)
        103 to listOf(
            AyahData(
                number = 1,
                translation = "Andolsun asra (zamana) ki,",
                words = listOf(
                    QuranWord("وَالْعَصْرِ", "asra andolsun", "ع ص ر", WordCategory.ISIM, "yemin vav'ı + zaman"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "İnsan gerçekten ziyan içindedir.",
                words = listOf(
                    QuranWord("إِنَّ", "şüphesiz", "أ ن ن", WordCategory.EDAT, "pekiştirme edatı"),
                    QuranWord("الْإِنسَانَ", "insan", "أ ن س", WordCategory.ISIM, "tür olarak insan"),
                    QuranWord("لَفِي", "elbette içindedir", "ف ي", WordCategory.EDAT, "tekid + harf-i cer"),
                    QuranWord("خُسْرٍ", "ziyanda / kayıpta", "خ س ر", WordCategory.ISIM, "nekre isim"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Ancak iman edip salih ameller işleyenler, birbirlerine hakkı ve sabrı tavsiye edenler müstesna.",
                words = listOf(
                    QuranWord("إِلَّا", "ancak / hariç", "إ ل ل", WordCategory.EDAT, "istisna edatı"),
                    QuranWord("الَّذِينَ", "o kimseler", "ل ذ ي", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("آمَنُوا", "iman edenler", "أ م ن", WordCategory.FIIL, "mazi çoğul"),
                    QuranWord("وَعَمِلُوا", "ve işleyenler", "ع م ل", WordCategory.FIIL, "mazi çoğul"),
                    QuranWord("الصَّالِحَاتِ", "salih ameller", "ص ل ح", WordCategory.SIFAT, "iyi ve faydalı işler"),
                    QuranWord("وَتَوَاصَوْا", "tavsiyeleşenler", "و ص ي", WordCategory.FIIL, "tefâul babı"),
                    QuranWord("بِالْحَقِّ", "hakkı / doğruyu", "ح ق ق", WordCategory.ISIM, "bi- + gerçek"),
                    QuranWord("وَتَوَاصَوْا", "ve tavsiyeleşenler", "و ص ي", WordCategory.FIIL, "tefâul babı"),
                    QuranWord("بِالصَّبْرِ", "sabrı", "ص ب ر", WordCategory.ISIM, "sebat ve direnç"),
                ),
            ),
        ),

        // 108. Kevser (3 ayet)
        108 to listOf(
            AyahData(
                number = 1,
                translation = "Şüphesiz biz sana Kevser'i verdik.",
                words = listOf(
                    QuranWord("إِنَّا", "şüphesiz biz", "أ ن ن", WordCategory.EDAT, "pekiştirme + biz"),
                    QuranWord("أَعْطَيْنَاكَ", "sana verdik", "ع ط و", WordCategory.FIIL, "if'âl babı"),
                    QuranWord("الْكَوْثَرَ", "Kevser'i", "ك ث ر", WordCategory.ISIM, "bol hayır ve nimet"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "O hâlde Rabbin için namaz kıl ve kurban kes.",
                words = listOf(
                    QuranWord("فَصَلِّ", "o hâlde namaz kıl", "ص ل و", WordCategory.FIIL, "emir fiil"),
                    QuranWord("لِرَبِّكَ", "Rabbin için", "ر ب ب", WordCategory.ISIM, "li- + rabb + sen"),
                    QuranWord("وَانْحَرْ", "ve kurban kes", "ن ح ر", WordCategory.FIIL, "emir fiil"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Asıl soyu kesik olan, sana kin besleyendir.",
                words = listOf(
                    QuranWord("إِنَّ", "şüphesiz", "أ ن ن", WordCategory.EDAT, "pekiştirme edatı"),
                    QuranWord("شَانِئَكَ", "sana kin duyan", "ش ن أ", WordCategory.ISIM, "ism-i fâil"),
                    QuranWord("هُوَ", "işte o", "ه و", WordCategory.EDAT, "fasıl zamiri"),
                    QuranWord("الْأَبْتَرُ", "soyu kesiktir", "ب ت ر", WordCategory.SIFAT, "nesli ve izi olmayan"),
                ),
            ),
        ),

        // 109. Kâfirûn (6 ayet)
        109 to listOf(
            AyahData(
                number = 1,
                translation = "De ki: Ey kâfirler!",
                words = listOf(
                    QuranWord("قُلْ", "de ki", "ق و ل", WordCategory.FIIL, "emir fiil"),
                    QuranWord("يَا أَيُّهَا", "ey", "أ ي ي", WordCategory.EDAT, "nida edatı"),
                    QuranWord("الْكَافِرُونَ", "kâfirler", "ك ف ر", WordCategory.ISIM, "inkâr edenler"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "Ben sizin taptıklarınıza tapmam.",
                words = listOf(
                    QuranWord("لَا", "değil / -mam", "ل ا", WordCategory.EDAT, "olumsuzluk"),
                    QuranWord("أَعْبُدُ", "tapmam", "ع ب د", WordCategory.FIIL, "muzari tekil"),
                    QuranWord("مَا", "şeylere", "م ا", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("تَعْبُدُونَ", "taptığınız", "ع ب د", WordCategory.FIIL, "muzari çoğul"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Siz de benim taptığıma tapacak değilsiniz.",
                words = listOf(
                    QuranWord("وَلَا", "ve değil", "ل ا", WordCategory.EDAT, "bağlaç + olumsuz"),
                    QuranWord("أَنتُمْ", "sizler", "أ ن ت", WordCategory.EDAT, "çoğul zamir"),
                    QuranWord("عَابِدُونَ", "kulluk edenler", "ع ب د", WordCategory.SIFAT, "ism-i fâil çoğul"),
                    QuranWord("مَا", "kimselere / O'na", "م ا", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("أَعْبُدُ", "kulluk ettiğim", "ع ب د", WordCategory.FIIL, "muzari tekil"),
                ),
            ),
            AyahData(
                number = 4,
                translation = "Ben de sizin taptıklarınıza tapacak değilim.",
                words = listOf(
                    QuranWord("وَلَا", "ve değil", "ل ا", WordCategory.EDAT, "olumsuzluk"),
                    QuranWord("أَنَا", "ben", "أ ن ا", WordCategory.EDAT, "tekil zamir"),
                    QuranWord("عَابِدٌ", "tapan", "ع ب د", WordCategory.SIFAT, "ism-i fâil"),
                    QuranWord("مَّا", "şeye", "م ا", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("عَبَدتُّمْ", "taptığınız", "ع ب د", WordCategory.FIIL, "mazi çoğul"),
                ),
            ),
            AyahData(
                number = 5,
                translation = "Siz de benim taptığıma tapacak değilsiniz.",
                words = listOf(
                    QuranWord("وَلَا", "ve değil", "ل ا", WordCategory.EDAT, "olumsuzluk"),
                    QuranWord("أَنتُمْ", "sizler", "أ ن ت", WordCategory.EDAT, "çoğul zamir"),
                    QuranWord("عَابِدُونَ", "tapanlar", "ع ب د", WordCategory.SIFAT, "ism-i fâil çoğul"),
                    QuranWord("مَا", "O'na", "م ا", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("أَعْبُدُ", "ibadet ettiğim", "ع ب د", WordCategory.FIIL, "muzari tekil"),
                ),
            ),
            AyahData(
                number = 6,
                translation = "Sizin dininiz size, benim dinim de banadır.",
                words = listOf(
                    QuranWord("لَكُمْ", "sizin için", "ل", WordCategory.EDAT, "li- + siz"),
                    QuranWord("دِينُكُمْ", "dininiz", "د ي ن", WordCategory.ISIM, "inanç ve yol"),
                    QuranWord("وَلِيَ", "ve bana", "ل", WordCategory.EDAT, "ve + li- + ben"),
                    QuranWord("دِينِ", "benim dinim", "د ي ن", WordCategory.ISIM, "yaşayış yolu"),
                ),
            ),
        ),

        // 110. Nasr (3 ayet)
        110 to listOf(
            AyahData(
                number = 1,
                translation = "Allah'ın yardımı ve fetih geldiği zaman,",
                words = listOf(
                    QuranWord("إِذَا", "zaman / -dığında", "إ ذ ا", WordCategory.EDAT, "zaman zarfı"),
                    QuranWord("جَاءَ", "geldiği", "ج ي أ", WordCategory.FIIL, "mazi fiil"),
                    QuranWord("نَصْرُ", "yardımı", "ن ص ر", WordCategory.ISIM, "destek, zafer"),
                    QuranWord("اللَّهِ", "Allah'ın", "أ ل ه", WordCategory.ISIM, "özel isim"),
                    QuranWord("وَالْفَتْحُ", "ve fetih", "ف ت ح", WordCategory.ISIM, "açılış, zafer"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "Ve insanları dalga dalga Allah'ın dinine girer gördüğünde,",
                words = listOf(
                    QuranWord("وَرَأَيْتَ", "ve gördüğünde", "ر أ ي", WordCategory.FIIL, "mazi fiil"),
                    QuranWord("النَّاسَ", "insanları", "ن و س", WordCategory.ISIM, "topluluk"),
                    QuranWord("يَدْخُلُونَ", "girerlerken", "د خ ل", WordCategory.FIIL, "muzari çoğul"),
                    QuranWord("فِي", "içine", "ف ي", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("دِينِ", "dinine", "د ي ن", WordCategory.ISIM, "islam yolu"),
                    QuranWord("اللَّهِ", "Allah'ın", "أ ل ه", WordCategory.ISIM, "özel isim"),
                    QuranWord("أَفْوَاجًا", "bölük bölük", "ف و ج", WordCategory.ISIM, "kalabalık gruplar"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Hemen Rabbini hamd ile tesbih et ve O'ndan bağışlanma dile. Şüphesiz O, tevbeleri çok kabul edendir.",
                words = listOf(
                    QuranWord("فَسَبِّحْ", "hemen tesbih et", "س ب ح", WordCategory.FIIL, "emir fiil"),
                    QuranWord("بِحَمْدِ", "hamdi ile", "ح م د", WordCategory.ISIM, "övgü ve şükür"),
                    QuranWord("رَبِّكَ", "Rabbini", "ر ب ب", WordCategory.ISIM, "terbiye eden"),
                    QuranWord("وَاسْتَغْفِرْهُ", "ve bağışlanma dile", "غ ف ر", WordCategory.FIIL, "istif'âl emir"),
                    QuranWord("إِنَّهُ", "şüphesiz O", "أ ن ن", WordCategory.EDAT, "pekiştirme + O"),
                    QuranWord("كَانَ", "olmuştur", "ك و ن", WordCategory.FIIL, "nakıs fiil"),
                    QuranWord("تَوَّابًا", "çok tevbe kabul eden", "ت و ب", WordCategory.SIFAT, "mübalağa sıfat"),
                ),
            ),
        ),

        // 112. İhlâs (4 ayet)
        112 to listOf(
            AyahData(
                number = 1,
                translation = "De ki: O, Allah'tır, bir tektir.",
                words = listOf(
                    QuranWord("قُلْ", "de ki", "ق و ل", WordCategory.FIIL, "emir fiil"),
                    QuranWord("هُوَ", "O", "ه و", WordCategory.EDAT, "zamir"),
                    QuranWord("اللَّهُ", "Allah", "أ ل ه", WordCategory.ISIM, "özel isim"),
                    QuranWord("أَحَدٌ", "tek / eşsiz bir", "و ح د", WordCategory.SIFAT, "benzersiz"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "Allah Samed'dir (her şey O'na muhtaç, O hiçbir şeye muhtaç değildir).",
                words = listOf(
                    QuranWord("اللَّهُ", "Allah", "أ ل ه", WordCategory.ISIM, "özel isim"),
                    QuranWord("الصَّمَدُ", "Samed'dir", "ص م د", WordCategory.SIFAT, "tek dayanak"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Doğurmamış ve doğrulmamıştır.",
                words = listOf(
                    QuranWord("لَمْ", "hiç / -madı", "ل م", WordCategory.EDAT, "cezm olumsuzluk"),
                    QuranWord("يَلِدْ", "doğurmadı", "و ل د", WordCategory.FIIL, "meczum muzari"),
                    QuranWord("وَلَمْ", "ve -madı", "ل م", WordCategory.EDAT, "bağlaç + olumsuz"),
                    QuranWord("يُولَدْ", "doğrulmadı", "و ل د", WordCategory.FIIL, "meçhul muzari"),
                ),
            ),
            AyahData(
                number = 4,
                translation = "Hiçbir şey O'nun dengi olmamıştır.",
                words = listOf(
                    QuranWord("وَلَمْ", "ve olmadı", "ل م", WordCategory.EDAT, "bağlaç + olumsuz"),
                    QuranWord("يَكُن", "bulunur", "ك و ن", WordCategory.FIIL, "nakıs fiil"),
                    QuranWord("لَّهُ", "O'na", "ل", WordCategory.EDAT, "li- + O"),
                    QuranWord("كُفُوًا", "bir denk / eş", "ك ف أ", WordCategory.SIFAT, "benzer, eşit"),
                    QuranWord("أَحَدٌ", "hiç kimse", "و ح د", WordCategory.ISIM, "herhangi biri"),
                ),
            ),
        ),

        // 113. Felak (5 ayet)
        113 to listOf(
            AyahData(
                number = 1,
                translation = "De ki: Sabahın Rabbine sığınırım.",
                words = listOf(
                    QuranWord("قُلْ", "de ki", "ق و ل", WordCategory.FIIL, "emir fiil"),
                    QuranWord("أَعُوذُ", "sığınırım", "ع و ذ", WordCategory.FIIL, "muzari tekil"),
                    QuranWord("بِرَبِّ", "Rabbine", "ر ب ب", WordCategory.ISIM, "bi- + rabb"),
                    QuranWord("الْفَلَقِ", "felakın / sabahın", "ف ل ق", WordCategory.ISIM, "yarıp çıkaran"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "Yarattığı şeylerin şerrinden,",
                words = listOf(
                    QuranWord("مِن", "-den", "م ن", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("شَرِّ", "şerrinden", "ش ر ر", WordCategory.ISIM, "kötülük, zarar"),
                    QuranWord("مَا", "şeylerin", "م ا", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("خَلَقَ", "yarattığı", "خ ل ق", WordCategory.FIIL, "mazi fiil"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "Karanlığı çöktüğü zaman gecenin şerrinden,",
                words = listOf(
                    QuranWord("وَمِن", "ve -den", "م ن", WordCategory.EDAT, "bağlaç + cer"),
                    QuranWord("شَرِّ", "şerrinden", "ش ر ر", WordCategory.ISIM, "kötülük"),
                    QuranWord("غَاسِقٍ", "karanlık gecenin", "غ س ق", WordCategory.SIFAT, "bastıran karanlık"),
                    QuranWord("إِذَا", "zaman", "إ ذ ا", WordCategory.EDAT, "zaman zarfı"),
                    QuranWord("وَقَبَ", "çöktüğü", "و ق ب", WordCategory.FIIL, "mazi fiil"),
                ),
            ),
            AyahData(
                number = 4,
                translation = "Düğümlere üfleyen büyücülerin şerrinden,",
                words = listOf(
                    QuranWord("وَمِن", "ve -den", "م ن", WordCategory.EDAT, "bağlaç + cer"),
                    QuranWord("شَرِّ", "şerrinden", "ش ر ر", WordCategory.ISIM, "kötülük"),
                    QuranWord("النَّفَّاثَاتِ", "üfleyenlerin", "ن ف ث", WordCategory.SIFAT, "mübalağa çoğul"),
                    QuranWord("فِي", "içine", "ف ي", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("الْعُقَدِ", "düğümlere", "ع ق د", WordCategory.ISIM, "çoğul isim"),
                ),
            ),
            AyahData(
                number = 5,
                translation = "Ve haset ettiği zaman hasetçinin şerrinden.",
                words = listOf(
                    QuranWord("وَمِن", "ve -den", "م ن", WordCategory.EDAT, "bağlaç + cer"),
                    QuranWord("شَرِّ", "şerrinden", "ش ر ر", WordCategory.ISIM, "kötülük"),
                    QuranWord("حَاسِدٍ", "hasetçinin", "ح س د", WordCategory.SIFAT, "ism-i fâil"),
                    QuranWord("إِذَا", "zaman", "إ ذ ا", WordCategory.EDAT, "zaman zarfı"),
                    QuranWord("حَسَدَ", "haset ettiği", "ح س د", WordCategory.FIIL, "mazi fiil"),
                ),
            ),
        ),

        // 114. Nâs (6 ayet)
        114 to listOf(
            AyahData(
                number = 1,
                translation = "De ki: İnsanların Rabbine sığınırım.",
                words = listOf(
                    QuranWord("قُلْ", "de ki", "ق و ل", WordCategory.FIIL, "emir fiil"),
                    QuranWord("أَعُوذُ", "sığınırım", "ع و ذ", WordCategory.FIIL, "muzari tekil"),
                    QuranWord("بِرَبِّ", "Rabbine", "ر ب ب", WordCategory.ISIM, "bi- + rabb"),
                    QuranWord("النَّاسِ", "insanların", "ن و س", WordCategory.ISIM, "çoğul isim"),
                ),
            ),
            AyahData(
                number = 2,
                translation = "İnsanların Melik'ine (gerçek hükümdarına),",
                words = listOf(
                    QuranWord("مَلِكِ", "hükümdarına", "م ل ك", WordCategory.ISIM, "sahip, melik"),
                    QuranWord("النَّاسِ", "insanların", "ن و س", WordCategory.ISIM, "çoğul isim"),
                ),
            ),
            AyahData(
                number = 3,
                translation = "İnsanların İlâh'ına,",
                words = listOf(
                    QuranWord("إِلَٰهِ", "ilâhına", "أ ل ه", WordCategory.ISIM, "ibadet edilen"),
                    QuranWord("النَّاسِ", "insanların", "ن و س", WordCategory.ISIM, "çoğul isim"),
                ),
            ),
            AyahData(
                number = 4,
                translation = "Sinsi vesvesecinin şerrinden.",
                words = listOf(
                    QuranWord("مِن", "-den", "م ن", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("شَرِّ", "şerrinden", "ش ر ر", WordCategory.ISIM, "kötülük"),
                    QuranWord("الْوَسْوَاسِ", "vesvesecinin", "و س و س", WordCategory.ISIM, "kötü fısıltı veren"),
                    QuranWord("الْخَنَّاسِ", "sinsi / kaçıp saklanan", "خ ن س", WordCategory.SIFAT, "zikirde sinen"),
                ),
            ),
            AyahData(
                number = 5,
                translation = "O ki insanların göğüslerine vesvese verir.",
                words = listOf(
                    QuranWord("الَّذِي", "o ki", "ل ذ ي", WordCategory.EDAT, "ism-i mevsûl"),
                    QuranWord("يُوَسْوِسُ", "vesvese verir", "و س و س", WordCategory.FIIL, "muzari fiil"),
                    QuranWord("فِي", "içine", "ف ي", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("صُدُورِ", "göğüslerine", "ص د ر", WordCategory.ISIM, "kalplerine"),
                    QuranWord("النَّاسِ", "insanların", "ن و س", WordCategory.ISIM, "çoğul isim"),
                ),
            ),
            AyahData(
                number = 6,
                translation = "Gerek cinlerden gerekse insanlardan.",
                words = listOf(
                    QuranWord("مِنَ", "-den", "م ن", WordCategory.EDAT, "harf-i cer"),
                    QuranWord("الْجِنَّةِ", "cinlerden", "ج ن ن", WordCategory.ISIM, "görünmeyen varlık"),
                    QuranWord("وَالنَّاسِ", "ve insanlardan", "ن و س", WordCategory.ISIM, "bağlaç + insan"),
                ),
            ),
        ),
    )
}
