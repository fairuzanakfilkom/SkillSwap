package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.model.SkillCategory
import com.filkom.skillswap.data.model.SkillOffer

val dummyCategories = listOf(
    SkillCategory("1", "Desain", "Figma, Photoshop, Canva"),
    SkillCategory("2", "Pemrograman", "Kotlin, Python, Web"),
    SkillCategory("3", "Bahasa", "Inggris, Jepang, Korea"),
    SkillCategory("4", "Fotografi", "Kamera, editing, komposisi")
)

val dummyOffers = listOf(
    SkillOffer("a", "Belajar Figma dasar", "Membuat UI dari nol sampai prototype.", "1", "Budi"),
    SkillOffer("b", "Kotlin untuk pemula", "Variabel sampai OOP dengan contoh.", "2", "Sari"),
    SkillOffer("c", "Conversation bahasa Inggris", "Latihan speaking tiap minggu.", "3", "Dina"),
    SkillOffer("d", "Dasar Fotografi Portrait", "Pencahayaan dan komposisi.", "4", "Raka"),
    SkillOffer("e", "Web dengan HTML dan CSS", "Membuat landing page sederhana.", "2", "Tia")
)