package com.arc.faith

import java.time.LocalDate

data class Verse(val ref: String, val text: String)
data class Prayer(val cat: String, val title: String, val text: String)
data class Mystery(val name: String, val ref: String, val note: String)
data class MassPart(val name: String, val desc: String, val resp: String = "")

object Data {
    val verses = listOf(
        Verse("Mzm 23:1", "TUHAN adalah gembalaku, takkan kekurangan aku."),
        Verse("Yoh 3:16", "Karena begitu besar kasih Allah akan dunia ini, sehingga Ia mengaruniakan Putra-Nya yang tunggal, supaya setiap orang yang percaya kepada-Nya tidak binasa, melainkan beroleh hidup yang kekal."),
        Verse("Flp 4:6", "Janganlah hendaknya kamu khawatir tentang apa pun juga, tetapi nyatakanlah dalam segala hal keinginanmu kepada Allah dalam doa dan permohonan dengan ucapan syukur."),
        Verse("Yos 1:9", "Kuatkan dan teguhkanlah hatimu, jangan takut dan jangan gentar, sebab TUHAN Allahmu menyertai engkau."),
        Verse("Mat 11:28", "Marilah kepada-Ku, semua yang letih lesu dan berbeban berat, Aku akan memberi kelegaan kepadamu."),
        Verse("Mzm 46:2", "Allah itu bagi kita tempat perlindungan dan kekuatan, sebagai penolong dalam kesesakan."),
        Verse("Rm 8:28", "Kita tahu bahwa Allah turut bekerja dalam segala sesuatu untuk mendatangkan kebaikan bagi mereka yang mengasihi Dia."),
        Verse("Yes 41:10", "Janganlah takut, sebab Aku menyertai engkau; janganlah bimbang, sebab Aku ini Allahmu."),
        Verse("Mzm 119:105", "Firman-Mu itu pelita bagi kakiku dan terang bagi jalanku."),
        Verse("1Kor 13:13", "Demikianlah tinggal ketiga hal ini: iman, pengharapan, dan kasih; dan yang paling besar di antaranya ialah kasih."),
        Verse("Mat 5:14", "Kamu adalah terang dunia."),
        Verse("Luk 1:37", "Sebab bagi Allah tidak ada yang mustahil."),
        Verse("Yoh 14:27", "Damai sejahtera Kutinggalkan bagimu, damai sejahtera-Ku Kuberikan kepadamu."),
        Verse("Mzm 27:1", "TUHAN adalah terangku dan keselamatanku, kepada siapakah aku harus takut?"),
        Verse("Mat 6:33", "Carilah dahulu Kerajaan Allah dan kebenarannya, maka semuanya itu akan ditambahkan kepadamu."),
        Verse("Ams 3:5", "Percayalah kepada TUHAN dengan segenap hatimu, dan janganlah bersandar kepada pengertianmu sendiri."),
        Verse("Mzm 34:9", "Kecaplah dan lihatlah, betapa baiknya TUHAN itu."),
        Verse("Yoh 15:5", "Akulah pokok anggur dan kamulah ranting-rantingnya."),
        Verse("2Kor 12:9", "Cukuplah kasih karunia-Ku bagimu, sebab justru dalam kelemahanlah kuasa-Ku menjadi sempurna."),
        Verse("Luk 11:9", "Mintalah, maka akan diberikan kepadamu; carilah, maka kamu akan mendapat."),
        Verse("Yer 29:11", "Sebab Aku ini mengetahui rancangan-rancangan apa yang ada pada-Ku mengenai kamu: rancangan damai sejahtera dan bukan rancangan kecelakaan, untuk memberikan kepadamu hari depan yang penuh harapan."),
        Verse("Mzm 121:2", "Pertolonganku ialah dari TUHAN, yang menjadikan langit dan bumi.")
    )

    fun verseOf(d: LocalDate): Verse = verses[(d.dayOfYear + d.year) % verses.size]

    private val refl: Map<Season, List<Pair<String, String>>> = mapOf(
        Season.ADVENT to listOf(
            "Berjaga dan menanti" to "Adven mengajak kita menanti dengan hati yang terjaga, bukan sekadar menunggu waktu berlalu. Satu hal kecil apa yang bisa kamu bereskan hari ini supaya hatimu siap menyambut Tuhan?",
            "Terang di tengah gelap" to "Satu lilin Adven memang kecil, tetapi cukup untuk menunjukkan arah. Di bagian mana dari hidupmu kamu paling membutuhkan terang Tuhan hari ini?",
            "Meluruskan jalan" to "Yohanes Pembaptis meminta kita meluruskan jalan bagi Tuhan. Hubungan mana yang perlu diluruskan? Mungkin cukup dengan satu kata maaf atau satu pesan singkat."
        ),
        Season.CHRISTMAS to listOf(
            "Allah yang mau kecil" to "Allah datang sebagai bayi, tanpa kemewahan. Di mana kamu diajak untuk rendah hati dan melayani dengan sederhana hari ini?",
            "Damai di bumi" to "Natal adalah janji damai. Siapa yang bisa kamu beri salam damai hari ini?",
            "Tuhan hadir di tengah keluarga" to "Tuhan memilih lahir di tengah sebuah keluarga. Apa yang bisa kamu syukuri dari orang-orang terdekatmu hari ini?"
        ),
        Season.ORDINARY to listOf(
            "Setia dalam hal kecil" to "Masa Biasa mengajarkan bahwa iman dibangun lewat kesetiaan sehari-hari. Hal kecil apa yang akan kamu kerjakan dengan sepenuh hati hari ini?",
            "Mendengarkan lalu melakukan" to "Sabda Tuhan bukan hanya dibaca, tetapi dilakukan. Satu kalimat dari bacaan hari ini yang ingin kamu bawa sepanjang hari?",
            "Bersyukur" to "Sebutkan tiga hal yang kamu syukuri hari ini, sekecil apa pun. Syukur membuat hati lebih ringan.",
            "Tekun dalam doa" to "Doa tidak harus panjang. Lima menit yang tulus lebih berharga daripada satu jam yang terburu-buru. Kapan lima menitmu hari ini?"
        ),
        Season.LENT to listOf(
            "Kembali kepada Tuhan" to "Prapaskah adalah kesempatan untuk kembali dengan sederhana. Kebiasaan mana yang ingin kamu lepaskan untuk memberi ruang bagi Tuhan?",
            "Puasa yang membebaskan" to "Puasa bukan hukuman, melainkan latihan kebebasan. Apa yang paling sering menguasai perhatianmu, dan bagaimana kamu bisa menguranginya hari ini?",
            "Berbagi dengan sesama" to "Sedekah mengubah hati kita lebih dulu. Siapa yang bisa kamu bantu hari ini, sekecil apa pun?"
        ),
        Season.EASTER to listOf(
            "Dia hidup" to "Kebangkitan berarti kasih lebih kuat daripada maut. Di mana kamu membutuhkan harapan baru hari ini?",
            "Saksi sukacita" to "Para murid bersukacita ketika melihat Tuhan yang bangkit. Bagikan sukacita itu kepada satu orang hari ini.",
            "Hidup baru" to "Paskah mengajak kita memulai lagi. Satu langkah baru apa yang ingin kamu ambil hari ini?"
        )
    )

    fun reflectionOf(li: LitDay): Pair<String, String> {
        val key = if (li.season == Season.TRIDUUM) Season.LENT else li.season
        val l = refl[key] ?: refl[Season.ORDINARY]!!
        return l[li.date.dayOfYear % l.size]
    }

    // ---------- Rosario ----------

    data class Book(val name: String, val abbr: String, val ch: Int)
    val booksOT = listOf(
        Book("Kejadian","Kej",50), Book("Keluaran","Kel",40), Book("Imamat","Im",27), Book("Bilangan","Bil",36), Book("Ulangan","Ul",34),
        Book("Yosua","Yos",24), Book("Hakim-hakim","Hak",21), Book("Rut","Rut",4), Book("1 Samuel","1Sam",31), Book("2 Samuel","2Sam",24),
        Book("1 Raja-raja","1Raj",22), Book("2 Raja-raja","2Raj",25), Book("1 Tawarikh","1Taw",29), Book("2 Tawarikh","2Taw",36),
        Book("Ezra","Ezr",10), Book("Nehemia","Neh",13), Book("Tobit","Tob",14), Book("Yudit","Ydt",16), Book("Ester","Est",10),
        Book("1 Makabe","1Mak",16), Book("2 Makabe","2Mak",15), Book("Ayub","Ayb",42), Book("Mazmur","Mzm",150), Book("Amsal","Ams",31),
        Book("Pengkhotbah","Pkh",12), Book("Kidung Agung","Kid",8), Book("Kebijaksanaan","Keb",19), Book("Sirakh","Sir",51),
        Book("Yesaya","Yes",66), Book("Yeremia","Yer",52), Book("Ratapan","Rat",5), Book("Barukh","Bar",6), Book("Yehezkiel","Yeh",48),
        Book("Daniel","Dan",14), Book("Hosea","Hos",14), Book("Yoel","Yl",4), Book("Amos","Am",9), Book("Obaja","Ob",1), Book("Yunus","Yun",4),
        Book("Mikha","Mi",7), Book("Nahum","Nah",3), Book("Habakuk","Hab",3), Book("Zefanya","Zef",3), Book("Hagai","Hag",2),
        Book("Zakharia","Zak",14), Book("Maleakhi","Mal",3)
    )
    val booksNT = listOf(
        Book("Matius","Mat",28), Book("Markus","Mrk",16), Book("Lukas","Luk",24), Book("Yohanes","Yoh",21), Book("Kisah Para Rasul","Kis",28),
        Book("Roma","Rm",16), Book("1 Korintus","1Kor",16), Book("2 Korintus","2Kor",13), Book("Galatia","Gal",6), Book("Efesus","Ef",6),
        Book("Filipi","Flp",4), Book("Kolose","Kol",4), Book("1 Tesalonika","1Tes",5), Book("2 Tesalonika","2Tes",3), Book("1 Timotius","1Tim",6),
        Book("2 Timotius","2Tim",4), Book("Titus","Tit",3), Book("Filemon","Flm",1), Book("Ibrani","Ibr",13), Book("Yakobus","Yak",5),
        Book("1 Petrus","1Ptr",5), Book("2 Petrus","2Ptr",3), Book("1 Yohanes","1Yoh",5), Book("2 Yohanes","2Yoh",1), Book("3 Yohanes","3Yoh",1),
        Book("Yudas","Yud",1), Book("Wahyu","Why",22)
    )

    val setNames = listOf("Peristiwa Gembira", "Peristiwa Terang", "Peristiwa Sedih", "Peristiwa Mulia")
    val setNamesEn = listOf("Joyful Mysteries", "Luminous Mysteries", "Sorrowful Mysteries", "Glorious Mysteries")
    val setDays = listOf("Senin dan Sabtu", "Kamis", "Selasa dan Jumat", "Rabu dan Minggu")
    val setDaysEn = listOf("Monday and Saturday", "Thursday", "Tuesday and Friday", "Wednesday and Sunday")

    val mysteries: List<List<Mystery>> = listOf(
        listOf(
            Mystery("Malaikat Gabriel menyampaikan kabar sukacita kepada Maria", "Luk 1:26-38", "Buah: kerendahan hati. Maria berkata \"ya\" pada rencana Allah."),
            Mystery("Maria mengunjungi Elisabet", "Luk 1:39-56", "Buah: kasih kepada sesama. Maria bergegas untuk melayani."),
            Mystery("Yesus dilahirkan di Betlehem", "Luk 2:1-20", "Buah: kemiskinan hati dan rasa syukur."),
            Mystery("Yesus dipersembahkan di Bait Allah", "Luk 2:22-38", "Buah: ketaatan dan penyerahan diri."),
            Mystery("Yesus ditemukan di Bait Allah", "Luk 2:41-52", "Buah: mencari Yesus dalam segala hal.")
        ),
        listOf(
            Mystery("Yesus dibaptis di Sungai Yordan", "Mat 3:13-17", "Buah: hidup sebagai anak-anak Allah."),
            Mystery("Yesus menyatakan diri di pesta pernikahan di Kana", "Yoh 2:1-12", "Buah: percaya kepada Yesus bersama Maria."),
            Mystery("Yesus mewartakan Kerajaan Allah dan menyerukan pertobatan", "Mrk 1:14-15", "Buah: pertobatan dan kepercayaan kepada Injil."),
            Mystery("Yesus menampakkan kemuliaan-Nya", "Luk 9:28-36", "Buah: kerinduan untuk hidup kudus."),
            Mystery("Yesus menetapkan Ekaristi", "Luk 22:14-20", "Buah: cinta kepada Ekaristi.")
        ),
        listOf(
            Mystery("Yesus berdoa dalam sakratulmaut di Taman Getsemani", "Luk 22:39-46", "Buah: penyesalan dan penyerahan pada kehendak Allah."),
            Mystery("Yesus didera", "Yoh 19:1", "Buah: pengendalian diri."),
            Mystery("Yesus dimahkotai duri", "Mat 27:27-31", "Buah: kerendahan hati dan keberanian."),
            Mystery("Yesus memanggul salib", "Yoh 19:17", "Buah: kesabaran memikul salib sendiri."),
            Mystery("Yesus wafat di salib", "Luk 23:33-46", "Buah: pengampunan dan keselamatan jiwa-jiwa.")
        ),
        listOf(
            Mystery("Yesus bangkit dari antara orang mati", "Yoh 20:1-18", "Buah: iman."),
            Mystery("Yesus naik ke surga", "Kis 1:6-11", "Buah: pengharapan."),
            Mystery("Roh Kudus turun atas para rasul", "Kis 2:1-13", "Buah: kasih kepada Allah."),
            Mystery("Maria diangkat ke surga", "Why 12:1", "Buah: kerinduan akan surga."),
            Mystery("Maria dimahkotai di surga", "Why 12:1", "Buah: bakti kepada Bunda Maria.")
        )
    )

    fun todaysSet(d: LocalDate): Int {
        val li = Liturgy.info(d)
        return when (d.dayOfWeek.value) {
            1, 6 -> 0
            4 -> 1
            2, 5 -> 2
            3 -> 3
            else -> when (li.season) {
                Season.ADVENT, Season.CHRISTMAS -> 0
                Season.LENT -> 2
                else -> 3
            }
        }
    }

    // ---------- Doa ----------
    private const val AMEN = " Amin."
    const val SALIB = "Dalam nama Bapa, dan Putra, dan Roh Kudus. Amin."
    const val BAPA_KAMI = "Bapa kami yang ada di surga, dikuduskanlah nama-Mu. Datanglah kerajaan-Mu. Jadilah kehendak-Mu di atas bumi seperti di dalam surga. Berilah kami rezeki pada hari ini, dan ampunilah kesalahan kami, seperti kami pun mengampuni yang bersalah kepada kami. Dan janganlah masukkan kami ke dalam percobaan, tetapi bebaskanlah kami dari yang jahat. Amin."
    const val SALAM_MARIA = "Salam Maria, penuh rahmat, Tuhan sertamu. Terpujilah engkau di antara wanita, dan terpujilah buah tubuhmu, Yesus. Santa Maria, Bunda Allah, doakanlah kami yang berdosa ini, sekarang dan waktu kami mati. Amin."
    const val KEMULIAAN = "Kemuliaan kepada Bapa dan Putra dan Roh Kudus, seperti pada permulaan, sekarang, selalu, dan sepanjang segala abad. Amin."
    const val FATIMA = "Ya Yesus, ampunilah dosa-dosa kami, selamatkanlah kami dari api neraka, dan bawalah jiwa-jiwa ke surga, terutama jiwa-jiwa yang paling membutuhkan belas kasihan-Mu. Amin."
    const val AKU_PERCAYA = "Aku percaya akan Allah, Bapa yang mahakuasa, pencipta langit dan bumi. Dan akan Yesus Kristus, Putra-Nya yang tunggal, Tuhan kita, yang dikandung dari Roh Kudus, dilahirkan oleh Perawan Maria, yang menderita sengsara dalam pemerintahan Pontius Pilatus, disalibkan, wafat, dan dimakamkan; yang turun ke tempat penantian, pada hari ketiga bangkit dari antara orang mati, naik ke surga, duduk di sebelah kanan Allah Bapa yang mahakuasa; dari situ Ia akan datang mengadili orang yang hidup dan yang mati. Aku percaya akan Roh Kudus, Gereja Katolik yang kudus, persekutuan para kudus, pengampunan dosa, kebangkitan badan, dan kehidupan kekal. Amin."
    const val SALAM_RATU = "Salam, ya Ratu, Bunda yang berbelas kasih, hidup, hiburan, dan harapan kami, salam. Kepadamu kami berseru, kami anak-anak Hawa yang malang. Kepadamu kami mengeluh dan menangis dalam lembah air mata ini. Maka, ya pengantara kami, pandanglah kami dengan mata belas kasihanmu. Dan Yesus, buah tubuhmu yang terpuji, tunjukkanlah kepada kami sesudah pembuangan ini. Ya Maria yang lemah lembut, yang murah hati, yang manis. Amin."
    const val PENUTUP_ROSARIO = "Ya Allah, dengan hidup, wafat, dan kebangkitan Putra-Mu yang tunggal, Engkau telah memperoleh bagi kami pahala hidup yang kekal. Kami mohon, sudilah kiranya kami yang merenungkan rahasia-rahasia ini dalam Rosario suci Santa Perawan Maria, meneladani apa yang terkandung di dalamnya dan memperoleh apa yang dijanjikan. Demi Kristus, Tuhan kami. Amin."

    val prayers = listOf(
        Prayer("Dasar", "Tanda Salib", SALIB),
        Prayer("Dasar", "Bapa Kami", BAPA_KAMI),
        Prayer("Dasar", "Salam Maria", SALAM_MARIA),
        Prayer("Dasar", "Kemuliaan", KEMULIAAN),
        Prayer("Dasar", "Aku Percaya", AKU_PERCAYA),
        Prayer("Dasar", "Doa kepada Roh Kudus", "Datanglah, ya Roh Kudus, penuhilah hati umat-Mu yang setia dan nyalakanlah di dalamnya api cinta-Mu. Utuslah Roh-Mu, maka semuanya akan diciptakan, dan Engkau akan membaharui muka bumi.\n\nMarilah berdoa: Ya Allah, Engkau telah menerangi hati umat-Mu dengan cahaya Roh Kudus. Berilah kami kekuatan untuk menikmati hiburan-Nya dan berkembang dalam kebenaran. Demi Kristus, Tuhan kami. Amin."),
        Prayer("Dasar", "Doa Tobat", "Ya Allah yang maharahim, aku menyesal atas dosa-dosaku. Aku telah berbuat salah dalam pikiran, perkataan, perbuatan, dan kelalaian. Dengan bantuan rahmat-Mu, aku berniat memperbaiki diri dan menjauhi segala yang menuntun pada dosa. Ampunilah aku, ya Tuhan. Amin."),
        Prayer("Rosario", "Salam Ratu", SALAM_RATU),
        Prayer("Rosario", "Doa Fatima", FATIMA),
        Prayer("Rosario", "Doa Penutup Rosario", PENUTUP_ROSARIO),
        Prayer("Devosi", "Jalan Salib (14 perhentian)", "Pada tiap perhentian, ucapkan:\nImam: Kami menyembah Dikau, ya Tuhan Yesus Kristus, dan bersyukur kepada-Mu.\nUmat: Sebab dengan salib suci-Mu Engkau telah menebus dunia.\n\nI. Yesus dijatuhi hukuman mati\nII. Yesus memanggul salib-Nya\nIII. Yesus jatuh untuk pertama kalinya\nIV. Yesus berjumpa dengan Bunda-Nya\nV. Simon dari Kirene membantu Yesus memanggul salib\nVI. Veronika menyeka wajah Yesus\nVII. Yesus jatuh untuk kedua kalinya\nVIII. Yesus menghibur para wanita Yerusalem\nIX. Yesus jatuh untuk ketiga kalinya\nX. Pakaian Yesus ditanggalkan\nXI. Yesus disalibkan\nXII. Yesus wafat di salib\nXIII. Yesus diturunkan dari salib\nXIV. Yesus dimakamkan\n\nDi tiap perhentian, renungkan sejenak lalu doakan satu Bapa Kami, Salam Maria, dan Kemuliaan."),
        Prayer("Devosi", "Koronka Kerahiman Ilahi", "Memakai untaian rosario.\n\n1. Tanda Salib, Bapa Kami, Salam Maria, Aku Percaya.\n\n2. Pada butir besar (Bapa Kami):\nBapa yang kekal, kupersembahkan kepada-Mu Tubuh dan Darah, Jiwa dan Ketuhanan Putra-Mu terkasih, Tuhan kami Yesus Kristus, sebagai silih atas dosa-dosa kami dan dosa seluruh dunia.\n\n3. Pada tiap butir kecil (10 kali):\nDemi sengsara-Nya yang pedih, kasihanilah kami dan seluruh dunia.\n\n4. Ulangi untuk lima dekade.\n\n5. Penutup (3 kali):\nAllah Mahakudus, Mahakuat, Abadi, kasihanilah kami dan seluruh dunia. Amin."),
        Prayer("Devosi", "Doa Persembahan kepada Hati Kudus", "Hati Yesus yang Mahakudus, aku mempersembahkan kepada-Mu doa, pekerjaan, sukacita, dan penderitaanku hari ini, sebagai silih atas dosa-dosa dan demi semua yang Kaukasihi. Ajarlah aku mengasihi dengan hati-Mu yang lemah lembut dan rendah hati. Amin."),
        Prayer("Novena", "Novena Tiga Salam Maria", "Doakan tiga kali Salam Maria setiap hari selama sembilan hari, atau setiap hari tanpa putus sebagai kebiasaan.\n\nSebelumnya, sebutkan intensi (niat doa) dalam hati.\nSesudahnya, tutup dengan:\n\"Ya Maria yang dikandung tanpa noda, doakanlah kami yang berlindung padamu. Amin.\""),
        Prayer("Novena", "Novena Roh Kudus (9 hari)", "Dilakukan sembilan hari berturut-turut, biasanya dari Kamis Kenaikan sampai menjelang Pentakosta.\n\nSetiap hari:\n1. Tanda Salib.\n2. Doa kepada Roh Kudus (ada di kategori Dasar).\n3. Renungkan satu karunia Roh Kudus: hari 1 dan 2 kebijaksanaan dan pengertian, hari 3 dan 4 nasihat dan keperkasaan, hari 5 dan 6 pengetahuan dan kesalehan, hari 7 takut akan Tuhan, hari 8 dan 9 buah-buah Roh.\n4. Sebutkan intensi, lalu doakan Bapa Kami, Salam Maria, dan Kemuliaan.\n5. Tutup dengan Tanda Salib."),
        Prayer("Novena", "Panduan Novena Umum", "Novena berarti berdoa selama sembilan hari berturut-turut dengan satu intensi.\n\n1. Tentukan intensi dan hari mulai.\n2. Setiap hari doakan doa pilihanmu: Rosario, doa kepada santo pelindung, atau Salam Maria.\n3. Baca satu ayat Kitab Suci yang berkaitan.\n4. Akhiri dengan Bapa Kami dan Kemuliaan.\n5. Tidak apa-apa bila satu hari terlewat. Lanjutkan saja dan serahkan hasilnya kepada Tuhan.\n\nNovena adalah bentuk percaya, bukan cara memaksa Tuhan."),
        Prayer("Harian", "Doa Pagi", "Allah Bapa yang baik, terima kasih atas hari baru ini. Berkatilah langkahku, pikiranku, dan pekerjaanku hari ini. Jauhkanlah aku dari yang jahat dan jadikanlah aku saluran damai-Mu bagi orang-orang di sekitarku. Demi Kristus, Tuhan kami. Amin."),
        Prayer("Harian", "Doa Malam", "Tuhan, hari ini telah berlalu. Terima kasih atas segala yang Kauberikan. Ampunilah kesalahan dan kelalaianku. Lindungilah aku dan keluargaku dalam tidur malam ini, dan bangunkanlah aku esok hari dengan hati yang baru. Amin."),
        Prayer("Harian", "Doa Malaikat Tuhan", "Malaikat Tuhan mewartakan kepada Maria.\n— Maka ia mengandung dari Roh Kudus.\n(Salam Maria...)\n\nInilah hamba Tuhan.\n— Semoga terjadilah padaku menurut perkataan-Mu.\n(Salam Maria...)\n\nSabda telah menjadi manusia.\n— Dan tinggal di antara kita.\n(Salam Maria...)\n\nDoakanlah kami, ya Santa Bunda Allah.\n— Supaya kami dapat menikmati janji Kristus.\n\nMarilah berdoa: Ya Tuhan, kami mohon, curahkanlah rahmat-Mu ke dalam hati kami, supaya kami yang telah mengetahui penjelmaan Putra-Mu Yesus Kristus dengan kabar malaikat, dengan sengsara dan salib-Nya diantar kepada kemuliaan kebangkitan. Demi Kristus, Tuhan kami. Amin."),
        Prayer("Harian", "Doa Sebelum Makan", "Ya Tuhan, berkatilah kami dan makanan yang akan kami santap, yang berasal dari kemurahan-Mu. Sertailah kami dalam hidup kami. Demi Kristus, Tuhan dan pengantara kami. Amin."),
        Prayer("Harian", "Doa Sesudah Makan", "Ya Tuhan, kami bersyukur atas makanan yang telah kami santap. Balaslah kebaikan semua orang yang telah berbuat baik kepada kami. Demi Kristus, Tuhan kami. Amin."),
        Prayer("Harian", "Doa Sebelum Belajar", "Roh Kudus, terangilah akal budiku, teguhkanlah ingatanku, dan bimbinglah aku dalam belajar. Berilah aku ketekunan, kerendahan hati, dan kejujuran. Semoga ilmu yang kuperoleh kupakai untuk kebaikan banyak orang dan kemuliaan nama-Mu. Amin."),
        Prayer("Harian", "Doa Damai Santo Fransiskus", "Tuhan, jadikanlah aku pembawa damai. Bila terjadi kebencian, jadikanlah aku pembawa cinta kasih. Bila terjadi penghinaan, jadikanlah aku pembawa pengampunan. Bila terjadi perselisihan, jadikanlah aku pembawa kerukunan. Bila terjadi kebimbangan, jadikanlah aku pembawa kepastian. Bila terjadi kesesatan, jadikanlah aku pembawa kebenaran. Bila terjadi kegelapan, jadikanlah aku pembawa terang. Bila terjadi kesedihan, jadikanlah aku sumber kegembiraan.\n\nTuhan, semoga aku lebih ingin menghibur daripada dihibur, memahami daripada dipahami, mencintai daripada dicintai. Sebab dengan memberi aku menerima, dengan mengampuni aku diampuni, dengan mati suci aku dibangkitkan ke hidup yang kekal. Amin."),
        Prayer("Adorasi", "1. Pembukaan", "Yesus, Engkau sungguh hadir dalam Sakramen Mahakudus. Aku datang bersujud di hadapan-Mu. Kuserahkan waktuku sekarang kepada-Mu. Tenangkanlah hatiku, singkirkan kekhawatiranku, dan biarlah aku hanya memandang-Mu. Amin."),
        Prayer("Adorasi", "2. Syukur", "Tuhan Yesus, terima kasih atas hidupku, keluargaku, kesehatanku, dan kesempatan-kesempatan yang Kauberikan. Terima kasih karena Engkau tinggal bersama kami dalam Ekaristi. Ajarlah aku bersyukur dalam segala hal."),
        Prayer("Adorasi", "3. Pujian", "Terpujilah Engkau, Yesus, Putra Allah yang hidup. Engkau layak menerima hormat, pujian, dan sembah. Kudus, kudus, kuduslah Engkau, Tuhan semesta alam. Aku menyembah-Mu dengan seluruh hatiku."),
        Prayer("Adorasi", "4. Permohonan", "Tuhan, aku membawa kepada-Mu orang-orang yang kukasihi, mereka yang sedang sakit atau bersedih, dan semua yang membutuhkan pertolongan-Mu. Aku juga menyerahkan rencana, studi, dan masa depanku. Bukan kehendakku, melainkan kehendak-Mu yang jadi. Dengarkanlah doaku."),
        Prayer("Adorasi", "5. Hening dan Komuni Batin", "Diamlah beberapa menit di hadapan-Nya. Ucapkan perlahan dalam hati: \"Yesus, aku percaya kepada-Mu.\"\n\nDoa Komuni Batin: Yesus, aku percaya Engkau hadir dalam Sakramen Mahakudus. Aku mengasihi-Mu di atas segala sesuatu dan merindukan-Mu dalam jiwaku. Karena sekarang aku tidak dapat menyambut-Mu secara sakramental, datanglah sekurang-kurangnya secara rohani ke dalam hatiku. Seakan-akan Engkau sudah datang, aku menyembah dan menyatukan diri dengan-Mu. Jangan biarkan aku terpisah dari-Mu. Amin."),
        Prayer("Adorasi", "6. Penutup", "Tuhan Yesus, terima kasih telah menerima waktuku. Biarlah damai-Mu menyertaiku ketika aku kembali pada kegiatanku. Jadikanlah aku saksi kasih-Mu. Terpujilah Sakramen Mahakudus sekarang dan selama-lamanya. Amin."),
        Prayer("Arwah", "Doa untuk Arwah", "Ya Tuhan, berilah mereka istirahat kekal, dan sinarilah mereka dengan cahaya abadi. Semoga mereka beristirahat dalam damai. Amin.\n\nSemoga jiwa mereka, dan jiwa semua orang beriman yang telah meninggal, beristirahat dalam damai berkat belas kasih Allah. Amin.")
    )

    val prayerCats = listOf("Dasar", "Rosario", "Devosi", "Novena", "Harian", "Adorasi", "Arwah")
    val prayerCatsEn = listOf("Basics", "Rosary", "Devotions", "Novenas", "Daily", "Adoration", "Souls")

    // ---------- Misa ----------
    val mass: List<Pair<String, List<MassPart>>> = listOf(
        "Ritus Pembuka" to listOf(
            MassPart("Perarakan dan Tanda Salib", "Imam dan petugas masuk, umat berdiri dan menyanyi. Imam membuka dengan Tanda Salib."),
            MassPart("Salam", "Imam menyapa umat.", "Imam: Tuhan bersamamu.\nUmat: Dan bersama rohmu."),
            MassPart("Tobat", "Umat mengakui kekurangan dan memohon belas kasih Tuhan (Tuhan, kasihanilah kami)."),
            MassPart("Kemuliaan (Gloria)", "Madah pujian. Tidak dinyanyikan pada Masa Adven dan Prapaskah, juga tidak pada peringatan biasa."),
            MassPart("Doa Pembuka", "Imam merangkum doa umat.", "Umat: Amin.")
        ),
        "Liturgi Sabda" to listOf(
            MassPart("Bacaan I", "Biasanya dari Perjanjian Lama (Masa Paskah dari Kisah Para Rasul).", "Lektor: Demikianlah sabda Tuhan.\nUmat: Syukur kepada Allah."),
            MassPart("Mazmur Tanggapan", "Umat menanggapi bacaan pertama dengan refren yang dinyanyikan."),
            MassPart("Bacaan II", "Hanya pada hari Minggu dan Hari Raya. Biasanya dari surat para rasul."),
            MassPart("Bait Pengantar Injil", "Aleluya menyambut Injil. Pada Masa Prapaskah tidak ada Aleluya."),
            MassPart("Injil", "Umat berdiri mendengarkan Injil.", "Imam: Tuhan bersamamu.\nUmat: Dan bersama rohmu.\nImam: Inilah Injil Suci menurut ...\nUmat: Dimuliakanlah Tuhan.\n(sesudahnya) Imam: Demikianlah Injil Tuhan.\nUmat: Terpujilah Kristus."),
            MassPart("Homili", "Imam atau diakon menguraikan sabda Tuhan untuk hidup sehari-hari."),
            MassPart("Syahadat", "Pengakuan iman. Hanya pada hari Minggu dan Hari Raya."),
            MassPart("Doa Umat", "Umat mendoakan Gereja, dunia, orang yang membutuhkan, dan kebutuhan setempat.")
        ),
        "Liturgi Ekaristi" to listOf(
            MassPart("Persiapan Persembahan", "Roti dan anggur dibawa ke altar, kolekte dikumpulkan."),
            MassPart("Doa atas Persembahan", "Imam mengajak umat berdoa.", "Umat: Semoga persembahan ini diterima Tuhan demi kemuliaan nama-Nya dan demi kebaikan kita."),
            MassPart("Prefasi", "Awal doa syukur.", "Imam: Naikkanlah hatimu.\nUmat: Kami arahkan kepada Tuhan.\nImam: Marilah bersyukur kepada Tuhan Allah kita.\nUmat: Sudah layak dan sepantasnya."),
            MassPart("Kudus", "Madah \"Kudus, kudus, kuduslah Tuhan\" dinyanyikan bersama."),
            MassPart("Doa Syukur Agung", "Imam mengucapkan kata-kata konsekrasi. Roti dan anggur menjadi Tubuh dan Darah Kristus. Umat menyambut dengan aklamasi."),
            MassPart("Bapa Kami", "Didoakan bersama oleh seluruh umat."),
            MassPart("Salam Damai", "Umat saling memberikan salam damai."),
            MassPart("Anak Domba Allah", "Dinyanyikan saat imam memecah roti."),
            MassPart("Komuni", "Umat menyambut Tubuh Kristus.", "Sebelum menyambut: Tuhan, aku tidak pantas Engkau datang kepadaku, tetapi bersabdalah saja, maka jiwaku akan sembuh.\nImam: Tubuh Kristus.\nUmat: Amin."),
            MassPart("Doa Sesudah Komuni", "Doa syukur setelah menyambut Komuni.", "Umat: Amin.")
        ),
        "Ritus Penutup" to listOf(
            MassPart("Pengumuman", "Informasi untuk umat paroki."),
            MassPart("Berkat", "Imam memberkati umat.", "Imam: Tuhan bersamamu.\nUmat: Dan bersama rohmu."),
            MassPart("Pengutusan", "Umat diutus untuk membawa Kristus ke dalam hidup sehari-hari.", "Imam: Pergilah, kita diutus.\nUmat: Syukur kepada Allah.")
        )
    )
}
