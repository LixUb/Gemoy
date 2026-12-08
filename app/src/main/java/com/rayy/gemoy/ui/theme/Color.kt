package com.rayy.gemoy.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * Komposisi warna 60 - 30 - 10
 *  60%  PRIMER    : Putih            -> latar layar, bottom bar, kartu utama
 *  30%  SEKUNDER  : Soft Blue        -> kartu hero, chip, indikator, ilustrasi
 *  10%  AKSEN     : Hijau Jagung/Tani -> tombol utama, status "sesuai", marker aktif
 * Warna status (amber / merah) hanya dipakai secara semantik untuk peringatan.
 */

// 60% - Primer
val White = Color(0xFFFFFFFF)

// 30% - Sekunder (Soft Blue)
val SoftBlue50 = Color(0xFFF4F8FD)
val SoftBlue100 = Color(0xFFE6F0FB)
val SoftBlue200 = Color(0xFFD0E3F7)
val SoftBlue400 = Color(0xFF8DB8E8)
val SoftBlue700 = Color(0xFF3A6EA5)

// 10% - Aksen
val Accent = Color(0xFF2E9E6B)
val AccentDark = Color(0xFF1F7A52)
val AccentContainer = Color(0xFFDDF3E8)

// Teks & garis
val Ink900 = Color(0xFF16263A)
val Ink600 = Color(0xFF5B6B7F)
val Outline = Color(0xFFDDE7F3)

// Semantik (peringatan)
val Warning = Color(0xFFE59A1A)
val WarningText = Color(0xFF9A5B00)
val WarningContainer = Color(0xFFFFF3DC)
val Danger = Color(0xFFD9534F)
val DangerText = Color(0xFFB3342F)
val DangerContainer = Color(0xFFFDECEB)
