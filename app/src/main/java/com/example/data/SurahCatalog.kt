package com.example.data

object SurahCatalog {
    private data class SurahMeta(
        val no: Int,
        val name: String,
        val arabic: String,
        val juz: Int,
        val ayahs: Int,
        val place: String,
    )

    private val rawCatalog = listOf(
        SurahMeta(1, "Fâtiha", "الفاتحة", 1, 7, "Mekke"),
        SurahMeta(2, "Bakara", "البقرة", 1, 286, "Medine"),
        SurahMeta(3, "Âl-i İmrân", "آل عمران", 3, 200, "Medine"),
        SurahMeta(4, "Nisâ", "النساء", 4, 176, "Medine"),
        SurahMeta(5, "Mâide", "المائدة", 6, 120, "Medine"),
        SurahMeta(6, "En'âm", "الأنعام", 7, 165, "Mekke"),
        SurahMeta(7, "A'râf", "الأعراف", 8, 206, "Mekke"),
        SurahMeta(8, "Enfâl", "الأنفال", 9, 75, "Medine"),
        SurahMeta(9, "Tevbe", "التوبة", 10, 129, "Medine"),
        SurahMeta(10, "Yûnus", "يونس", 11, 109, "Mekke"),
        SurahMeta(11, "Hûd", "هود", 11, 123, "Mekke"),
        SurahMeta(12, "Yûsuf", "يوسف", 12, 111, "Mekke"),
        SurahMeta(13, "Ra'd", "الرعد", 13, 43, "Medine"),
        SurahMeta(14, "İbrâhîm", "إبراهيم", 13, 52, "Mekke"),
        SurahMeta(15, "Hicr", "الحجر", 14, 99, "Mekke"),
        SurahMeta(16, "Nahl", "النحل", 14, 128, "Mekke"),
        SurahMeta(17, "İsrâ", "الإسراء", 15, 111, "Mekke"),
        SurahMeta(18, "Kehf", "الكهف", 15, 110, "Mekke"),
        SurahMeta(19, "Meryem", "مريم", 16, 98, "Mekke"),
        SurahMeta(20, "Tâhâ", "طه", 16, 135, "Mekke"),
        SurahMeta(21, "Enbiyâ", "الأنبياء", 17, 112, "Mekke"),
        SurahMeta(22, "Hac", "الحج", 17, 78, "Medine"),
        SurahMeta(23, "Mü'minûn", "المؤمنون", 18, 118, "Mekke"),
        SurahMeta(24, "Nûr", "النور", 18, 64, "Medine"),
        SurahMeta(25, "Furkân", "الفرقان", 18, 77, "Mekke"),
        SurahMeta(26, "Şuarâ", "الشعراء", 19, 227, "Mekke"),
        SurahMeta(27, "Neml", "النمل", 19, 93, "Mekke"),
        SurahMeta(28, "Kasas", "القصص", 20, 88, "Mekke"),
        SurahMeta(29, "Ankebût", "العنكبوت", 20, 69, "Mekke"),
        SurahMeta(30, "Rûm", "الروم", 21, 60, "Mekke"),
        SurahMeta(31, "Lokmân", "لقمان", 21, 34, "Mekke"),
        SurahMeta(32, "Secde", "السجدة", 21, 30, "Mekke"),
        SurahMeta(33, "Ahzâb", "الأحزاب", 21, 73, "Medine"),
        SurahMeta(34, "Sebe'", "سبأ", 22, 54, "Mekke"),
        SurahMeta(35, "Fâtır", "فاطر", 22, 45, "Mekke"),
        SurahMeta(36, "Yâsîn", "يس", 22, 83, "Mekke"),
        SurahMeta(37, "Sâffât", "الصافات", 23, 182, "Mekke"),
        SurahMeta(38, "Sâd", "ص", 23, 88, "Mekke"),
        SurahMeta(39, "Zümer", "الزمر", 23, 75, "Mekke"),
        SurahMeta(40, "Mü'min", "غافر", 24, 85, "Mekke"),
        SurahMeta(41, "Fussilet", "فصلت", 24, 54, "Mekke"),
        SurahMeta(42, "Şûrâ", "الشورى", 25, 53, "Mekke"),
        SurahMeta(43, "Zuhruf", "الزخرف", 25, 89, "Mekke"),
        SurahMeta(44, "Duhân", "الدخان", 25, 59, "Mekke"),
        SurahMeta(45, "Câsiye", "الجاثية", 25, 37, "Mekke"),
        SurahMeta(46, "Ahkâf", "الأحقاف", 26, 35, "Mekke"),
        SurahMeta(47, "Muhammed", "محمد", 26, 38, "Medine"),
        SurahMeta(48, "Fetih", "الفتح", 26, 29, "Medine"),
        SurahMeta(49, "Hucurât", "الحجرات", 26, 18, "Medine"),
        SurahMeta(50, "Kâf", "ق", 26, 45, "Mekke"),
        SurahMeta(51, "Zâriyât", "الذاريات", 26, 60, "Mekke"),
        SurahMeta(52, "Tûr", "الطور", 27, 49, "Mekke"),
        SurahMeta(53, "Necm", "النجم", 27, 62, "Mekke"),
        SurahMeta(54, "Kamer", "القمر", 27, 55, "Mekke"),
        SurahMeta(55, "Rahmân", "الرحمن", 27, 78, "Medine"),
        SurahMeta(56, "Vâkıa", "الواقعة", 27, 96, "Mekke"),
        SurahMeta(57, "Hadîd", "الحديد", 27, 29, "Medine"),
        SurahMeta(58, "Mücâdele", "المجادلة", 28, 22, "Medine"),
        SurahMeta(59, "Haşr", "الحشر", 28, 24, "Medine"),
        SurahMeta(60, "Mümtehine", "الممتحنة", 28, 13, "Medine"),
        SurahMeta(61, "Saf", "الصف", 28, 14, "Medine"),
        SurahMeta(62, "Cum'a", "الجمعة", 28, 11, "Medine"),
        SurahMeta(63, "Münâfikûn", "المنافقون", 28, 11, "Medine"),
        SurahMeta(64, "Tegâbun", "التغابن", 28, 18, "Medine"),
        SurahMeta(65, "Talâk", "الطلاق", 28, 12, "Medine"),
        SurahMeta(66, "Tahrîm", "التحريم", 28, 12, "Medine"),
        SurahMeta(67, "Mülk", "الملك", 29, 30, "Mekke"),
        SurahMeta(68, "Kalem", "القلم", 29, 52, "Mekke"),
        SurahMeta(69, "Hâkka", "الحاقة", 29, 52, "Mekke"),
        SurahMeta(70, "Meâric", "المعارج", 29, 44, "Mekke"),
        SurahMeta(71, "Nûh", "نوح", 29, 28, "Mekke"),
        SurahMeta(72, "Cin", "الجن", 29, 28, "Mekke"),
        SurahMeta(73, "Müzzemmil", "المزمل", 29, 20, "Mekke"),
        SurahMeta(74, "Müddessir", "المدثر", 29, 56, "Mekke"),
        SurahMeta(75, "Kıyâmet", "القيامة", 29, 40, "Mekke"),
        SurahMeta(76, "İnsân", "الإنسان", 29, 31, "Medine"),
        SurahMeta(77, "Mürselât", "المرسلات", 29, 50, "Mekke"),
        SurahMeta(78, "Nebe'", "النبأ", 30, 40, "Mekke"),
        SurahMeta(79, "Nâziât", "النازعات", 30, 46, "Mekke"),
        SurahMeta(80, "Abese", "عبس", 30, 42, "Mekke"),
        SurahMeta(81, "Tekvîr", "التكوير", 30, 29, "Mekke"),
        SurahMeta(82, "İnfitâr", "الانفطار", 30, 19, "Mekke"),
        SurahMeta(83, "Mutaffifîn", "المطففين", 30, 36, "Mekke"),
        SurahMeta(84, "İnşikâk", "الانشقاق", 30, 25, "Mekke"),
        SurahMeta(85, "Bürûc", "البروج", 30, 22, "Mekke"),
        SurahMeta(86, "Târık", "الطارق", 30, 17, "Mekke"),
        SurahMeta(87, "A'lâ", "الأعلى", 30, 19, "Mekke"),
        SurahMeta(88, "Gâşiye", "الغاشية", 30, 26, "Mekke"),
        SurahMeta(89, "Fecr", "الفجر", 30, 30, "Mekke"),
        SurahMeta(90, "Beled", "البلد", 30, 20, "Mekke"),
        SurahMeta(91, "Şems", "الشمس", 30, 15, "Mekke"),
        SurahMeta(92, "Leyl", "الليل", 30, 21, "Mekke"),
        SurahMeta(93, "Duhâ", "الضحى", 30, 11, "Mekke"),
        SurahMeta(94, "İnşirâh", "الشرح", 30, 8, "Mekke"),
        SurahMeta(95, "Tîn", "التين", 30, 8, "Mekke"),
        SurahMeta(96, "Alak", "العلق", 30, 19, "Mekke"),
        SurahMeta(97, "Kadir", "القدر", 30, 5, "Mekke"),
        SurahMeta(98, "Beyyine", "البينة", 30, 8, "Medine"),
        SurahMeta(99, "Zilzâl", "الزلزلة", 30, 8, "Medine"),
        SurahMeta(100, "Âdiyât", "العاديات", 30, 11, "Mekke"),
        SurahMeta(101, "Kâria", "القارعة", 30, 11, "Mekke"),
        SurahMeta(102, "Tekâsür", "التكاثر", 30, 8, "Mekke"),
        SurahMeta(103, "Asr", "العصر", 30, 3, "Mekke"),
        SurahMeta(104, "Hümeze", "الهمزة", 30, 9, "Mekke"),
        SurahMeta(105, "Fîl", "الفيل", 30, 5, "Mekke"),
        SurahMeta(106, "Kureyş", "قريش", 30, 4, "Mekke"),
        SurahMeta(107, "Mâûn", "الماعون", 30, 7, "Mekke"),
        SurahMeta(108, "Kevser", "الكوثر", 30, 3, "Mekke"),
        SurahMeta(109, "Kâfirûn", "الكافرون", 30, 6, "Mekke"),
        SurahMeta(110, "Nasr", "النصر", 30, 3, "Medine"),
        SurahMeta(111, "Tebbet", "المسد", 30, 5, "Mekke"),
        SurahMeta(112, "İhlâs", "الإخلاص", 30, 4, "Mekke"),
        SurahMeta(113, "Felak", "الفلق", 30, 5, "Mekke"),
        SurahMeta(114, "Nâs", "الناس", 30, 6, "Mekke"),
    )

    val allSurahs: List<SurahInfo> by lazy {
        rawCatalog.map { meta ->
            SurahInfo(
                number = meta.no,
                name = meta.name,
                arabicName = meta.arabic,
                juz = meta.juz,
                totalAyahs = meta.ayahs,
                revelationPlace = meta.place,
                ayahs = WordByWordData.bundledAyahsBySurah[meta.no].orEmpty(),
            )
        }
    }

    fun getSurah(number: Int): SurahInfo =
        allSurahs.firstOrNull { it.number == number } ?: allSurahs.first()

    val rootIndex: List<RootEntry> by lazy {
        val grouped = linkedMapOf<String, MutableList<RootOccurrence>>()
        allSurahs.forEach { surah ->
            surah.ayahs.forEach { ayah ->
                ayah.words.forEachIndexed { idx, word ->
                    val key = word.root.trim()
                    if (key.isNotEmpty()) {
                        grouped.getOrPut(key) { mutableListOf() }.add(
                            RootOccurrence(
                                surahNumber = surah.number,
                                surahName = surah.name,
                                ayahNumber = ayah.number,
                                wordIndex = idx,
                                word = word,
                            )
                        )
                    }
                }
            }
        }
        grouped.entries
            .map { (root, occurrences) ->
                val dominantCat = occurrences
                    .groupingBy { it.word.category }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key ?: WordCategory.ISIM
                RootEntry(root = root, primaryCategory = dominantCat, occurrences = occurrences)
            }
            .sortedWith(compareByDescending<RootEntry> { it.occurrences.size }.thenBy { it.root })
    }
}
