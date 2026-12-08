package com.example.mutia.Edukasi

// LOKASI: package Edukasi -> EdukasiModel.kt
// FUNGSI: model item edukasi + data statis Tips, Nutrisi, dan Aktivitas.
// Foto asli dari Wikimedia Commons (lisensi bebas CC/CC0), dimuat dari internet lewat Glide.
// kreditFoto wajib ditampilkan karena lisensi CC BY / CC BY-SA meminta nama fotografer & lisensi.
data class EdukasiModel(
    val title: String,
    val subtitle: String,
    val fotoUrl: String,
    val kreditFoto: String
)

object EdukasiData {

    val tips = listOf(
        EdukasiModel(
            "Istirahat Cukup", "Tidur 8 jam sehari untuk kesehatan ibu dan janin",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ac/Cozy_modern_bedroom_with_plush_pillows_and_elegant_drapes_in_bright_daylight.jpg/960px-Cozy_modern_bedroom_with_plush_pillows_and_elegant_drapes_in_bright_daylight.jpg",
            "Foto: Shixart1985 · CC BY 2.0"
        ),
        EdukasiModel(
            "Minum Air Putih", "Minimal 8-10 gelas sehari untuk cegah dehidrasi",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/50/Glass_of_water_on_vintage_sheet.jpg/960px-Glass_of_water_on_vintage_sheet.jpg",
            "Foto: Zmrob25 · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Kelola Stres", "Lakukan relaksasi dan meditasi ringan",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/32/A_woman_with_curly_hair_sitting_on_a_mat_and_meditating.jpg/960px-A_woman_with_curly_hair_sitting_on_a_mat_and_meditating.jpg",
            "Foto: Shixart1985 · CC BY 2.0"
        )
    )

    val nutrisi = listOf(
        EdukasiModel(
            "Bayam", "Kaya folat untuk perkembangan janin",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/92/Liat_Portal_for_Foodie_Disorder_-_Fresh_spinach_leaves.jpg/960px-Liat_Portal_for_Foodie_Disorder_-_Fresh_spinach_leaves.jpg",
            "Foto: HaJunkiyada · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Alpukat", "Lemak sehat dan serat",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c9/Avocado_Hass_-_single_and_halved.jpg/960px-Avocado_Hass_-_single_and_halved.jpg",
            "Foto: Ivar Leidus · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Salmon Matang", "Sumber omega-3, pastikan matang sempurna",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d0/Liat_Portal_for_Foodie_Disorder_-_Grilled_salmon_with_sweet_potatoes.jpg/960px-Liat_Portal_for_Foodie_Disorder_-_Grilled_salmon_with_sweet_potatoes.jpg",
            "Foto: HaJunkiyada · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Telur Rebus", "Protein dan kolin",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a4/Boiled_Egg_-_Crossection.jpg/960px-Boiled_Egg_-_Crossection.jpg",
            "Foto: Ramesh NG · CC BY-SA 2.0"
        ),
        EdukasiModel(
            "Kacang Almond", "Camilan sehat sumber vitamin E",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/3e/Almonds_in_a_bowl.jpg/960px-Almonds_in_a_bowl.jpg",
            "Foto: Tochiprecious · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Pisang", "Kalium untuk membantu menjaga energi",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/31/Cavendish_banana_from_Maracaibo.jpg/960px-Cavendish_banana_from_Maracaibo.jpg",
            "Foto: Wilfredor · CC BY-SA 3.0"
        ),
        EdukasiModel(
            "Ubi Jalar", "Karbohidrat kompleks dan serat",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/74/Sweet_potatoes_2.jpg/960px-Sweet_potatoes_2.jpg",
            "Foto: Melsj · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Susu Ibu Hamil", "Membantu memenuhi kebutuhan kalsium",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/88/A_Glass_of_Milk.jpg/960px-A_Glass_of_Milk.jpg",
            "Foto: Peachyeung316 · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Jeruk", "Vitamin C untuk daya tahan tubuh",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e3/Oranges_-_whole-halved-segment.jpg/960px-Oranges_-_whole-halved-segment.jpg",
            "Foto: Ivar Leidus · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Brokoli", "Zat besi, vitamin, dan serat",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/48/Broccoli_florets_on_ice.jpg/960px-Broccoli_florets_on_ice.jpg",
            "Foto: Jeffery Martin · CC0"
        )
    )

    val aktivitas = listOf(
        EdukasiModel(
            "Yoga Prenatal", "20 menit • Melemaskan otot dan relaksasi",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/dc/Woman_practicing_yoga_at_home_on_a_mat_in_a_living_room.jpg/960px-Woman_practicing_yoga_at_home_on_a_mat_in_a_living_room.jpg",
            "Foto: Shixart1985 · CC BY 2.0"
        ),
        EdukasiModel(
            "Jalan Santai", "30 menit • Olahraga ringan setiap pagi",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/45/Trees_and_walking_path%2C_Colonel_John_R._Byers_Park.jpg/960px-Trees_and_walking_path%2C_Colonel_John_R._Byers_Park.jpg",
            "Foto: Ser Amantio di Nicolao · CC BY-SA 4.0"
        ),
        EdukasiModel(
            "Senam Hamil", "25 menit • Dipandu bidan atau instruktur",
            "https://upload.wikimedia.org/wikipedia/commons/d/d5/Step_Group_Fitness_Class.JPG",
            "Foto: www.localfitness.com.au · CC BY-SA 3.0"
        ),
        EdukasiModel(
            "Latihan Kegel", "10 menit • Melatih otot dasar panggul",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ac/Woman_doing_yoga_exercise_at_home_on_a_mat_while_in_a_focused_position.jpg/960px-Woman_doing_yoga_exercise_at_home_on_a_mat_while_in_a_focused_position.jpg",
            "Foto: Shixart1985 · CC BY 2.0"
        ),
        EdukasiModel(
            "Peregangan Ringan", "10 menit • Mengurangi pegal punggung",
            "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c8/Close-up_of_a_woman_stretching_on_a_yoga_mat.jpg/960px-Close-up_of_a_woman_stretching_on_a_yoga_mat.jpg",
            "Foto: Shixart1985 · CC BY 2.0"
        ),
        EdukasiModel(
            "Berenang", "30 menit • Olahraga rendah benturan",
            "https://upload.wikimedia.org/wikipedia/commons/2/29/Indoor_Swimming_Pool.JPG",
            "Foto: www.localfitness.com.au · CC BY-SA 3.0"
        )
    )
}
