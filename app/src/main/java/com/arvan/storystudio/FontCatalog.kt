package com.arvan.storystudio

import androidx.annotation.FontRes
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

data class FontOption(
    val id: String,
    val nameFa: String,
    val name: String,
    val category: String,
    @FontRes val resourceId: Int
) {
    val fontFamily: FontFamily get() = FontFamily(Font(resourceId))
}

data class FrameOption(val id: String, val title: String)

object FontCatalog {
    val options = listOf(
        FontOption("vazirmatn", "وزیرمتن", "Vazirmatn", "مدرن", R.font.vazirmatn),
        FontOption("sahel", "ساحل", "Sahel", "مدرن", R.font.sahel),
        FontOption("samim", "صمیم", "Samim", "دوستانه", R.font.samim),
        FontOption("shabnam", "شبنم", "Shabnam", "گرد", R.font.shabnam),
        FontOption("gandom", "گندم", "Gandom", "سریف", R.font.gandom),
        FontOption("tanha", "تنها", "Tanha", "مدرن", R.font.tanha),
        FontOption("estedad", "استعداد", "Estedad", "مدرن", R.font.estedad),
        FontOption("parastoo", "پرستو", "Parastoo", "سریف", R.font.parastoo),
        FontOption("lalezar", "لاله‌زار", "Lalezar", "نمایشی", R.font.lalezar),
        FontOption("jomhuria", "جمهوریه", "Jomhuria", "نمایشی", R.font.jomhuria),
        FontOption("amiri", "امیری", "Amiri", "سریف", R.font.amiri),
        FontOption("harmattan", "هارماتان", "Harmattan", "مدرن", R.font.harmattan),
        FontOption("lateef", "لطیف", "Lateef", "سریف", R.font.lateef),
        FontOption("aref_ruqaa", "عارف رقعه", "Aref Ruqaa", "دست‌نویس", R.font.aref_ruqaa),
        FontOption("markazi_text", "مرکزی تکست", "Markazi Text", "سریف", R.font.markazi_text),
        FontOption("mirza", "میرزا", "Mirza", "سریف", R.font.mirza),
        FontOption("reem_kufi", "ریم کوفی", "Reem Kufi", "هندسی", R.font.reem_kufi),
        FontOption("rakkas", "رقاص", "Rakkas", "نمایشی", R.font.rakkas),
        FontOption("scheherazade_new", "شهرزاد نیو", "Scheherazade New", "سریف", R.font.scheherazade_new),
        FontOption("cairo", "قاهره", "Cairo", "مدرن", R.font.cairo),
        FontOption("el_messiri", "المسیری", "El Messiri", "نمایشی", R.font.el_messiri),
        FontOption("changa", "چانگا", "Changa", "نمایشی", R.font.changa),
        FontOption("baloo_bhaijaan2", "بالو بهاجان ۲", "Baloo Bhaijaan 2", "گرد", R.font.baloo_bhaijaan2),
        FontOption("readex_pro", "ریدکس پرو", "Readex Pro", "مدرن", R.font.readex_pro),
        FontOption("alexandria", "اسکندریه", "Alexandria", "مدرن", R.font.alexandria),
        FontOption("noto_sans_arabic", "نوتو سنس عربیک", "Noto Sans Arabic", "مدرن", R.font.noto_sans_arabic),
        FontOption("noto_naskh_arabic", "نوتو نسخ عربیک", "Noto Naskh Arabic", "سریف", R.font.noto_naskh_arabic),
        FontOption("noto_kufi_arabic", "نوتو کوفی عربیک", "Noto Kufi Arabic", "هندسی", R.font.noto_kufi_arabic),
        FontOption("ibm_plex_sans_arabic", "آی‌بی‌ام پلکس عربیک", "IBM Plex Sans Arabic", "مدرن", R.font.ibm_plex_sans_arabic),
        FontOption("tajawal", "تجوال", "Tajawal", "مدرن", R.font.tajawal)
    )

    val frameStyles = listOf(
        FrameOption("none", "بدون کادر"),
        FrameOption("soft", "کادر نرم"),
        FrameOption("round", "گوشه‌گرد"),
        FrameOption("pill", "کپسولی"),
        FrameOption("double", "دوخط"),
        FrameOption("underline", "زیرخط"),
        FrameOption("dashed", "خط‌چین"),
        FrameOption("bracket", "گوشه‌ای"),
        FrameOption("cut", "برشی"),
        FrameOption("ribbon", "ریبونی"),
        FrameOption("tag", "برچسبی"),
        FrameOption("neon", "نئونی")
    )
}
