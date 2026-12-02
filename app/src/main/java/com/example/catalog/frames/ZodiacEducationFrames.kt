package com.example.catalog.frames

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette

object ZodiacEducationFrames {

    private data class ZodiacSeed(
        val animalVi: String,
        val animalCode: String,
        val titleA: String,
        val subA: String,
        val palA: FramePalette,
        val titleB: String,
        val subB: String,
        val palB: FramePalette
    )

    private val zodiacSeeds = listOf(
        ZodiacSeed("Tý (Chuột)", "TÝ", "GIÁP TÝ HOÀNG KIM", "Thông Minh & Nhanh Nhẹn",
            FramePalette(0xFF1D3557, 0xFF457B9D, 0xFFF5B749, 0xFFF5B749, 0xFFF1FAEE, 0xFFFFD166),
            "TÝ BÍNH AN LẠC", "Tài Lộc Viên Mãn",
            FramePalette(0xFF9E1946, 0xFFD90429, 0xFFFFD166, 0xFFF5B749, 0xFFFFF8E7, 0xFFFFFFFF)),
        ZodiacSeed("Sửu (Trâu)", "SỬU", "SỬU ĐỒNG XANH", "Bền Bỉ & Vững Vàng",
            FramePalette(0xFF1B4332, 0xFF2D6A4F, 0xFFF5B749, 0xFF95D5B2, 0xFFF8F9FA, 0xFFFFD166),
            "NGỌC SỬU PHÚ QUÝ", "Mùa Vàng Bội Thu",
            FramePalette(0xFF5C3D2E, 0xFF8D5524, 0xFFF5B749, 0xFFE09F3E, 0xFFFFF8E7, 0xFFFFD166)),
        ZodiacSeed("Dần (Hổ)", "DẦN", "MÃNH HỔ XUÂN SƠN", "Uy Quyền & Dũng Khí",
            FramePalette(0xFF370617, 0xFF9D0208, 0xFFFFBA08, 0xFFF48C06, 0xFFFFF8E7, 0xFFFFBA08),
            "BẠCH HỔ TINH ANH", "Bản Lĩnh Tiên Phong",
            FramePalette(0xFF141414, 0xFF2B2D42, 0xFFF5B749, 0xFFE5E5E5, 0xFFFFFFFF, 0xFFFF5C77)),
        ZodiacSeed("Mão (Mèo)", "MÃO", "NGỌC MÃO HOA ĐÀO", "Dịu Dàng & May Mắn",
            FramePalette(0xFFFFE5EC, 0xFFFFCCD5, 0xFFD90429, 0xFFF5B749, 0xFF590D22, 0xFFFF758F),
            "MÃO CÁT TƯỜNG", "Bình An Sum Vầy",
            FramePalette(0xFF2A9D8F, 0xFF52B788, 0xFFFFE599, 0xFFF5B749, 0xFFFFFFFF, 0xFFFFCCD5)),
        ZodiacSeed("Thìn (Rồng)", "THÌN", "HOÀNG LONG PHI THIÊN", "Thịnh Vượng & Đỉnh Cao",
            FramePalette(0xFF7F0000, 0xFFB71C1C, 0xFFFFD700, 0xFFFFC107, 0xFFFFFDE7, 0xFFFFE082),
            "THANH LONG VÂN VŨ", "Rồng Bay Giữa Mây",
            FramePalette(0xFF0A2463, 0xFF1E3A8A, 0xFF00F5D4, 0xFFF5B749, 0xFFFFFFFF, 0xFFFFD166)),
        ZodiacSeed("Tỵ (Rắn)", "TỴ", "LINH TỴ BÍCH NGỌC", "Trí Tuệ & Tinh Tế",
            FramePalette(0xFF0F3D3E, 0xFF1F6E6A, 0xFFF5B749, 0xFF80ED99, 0xFFF8F9FA, 0xFFFFE599),
            "KIM TỴ HUYỀN BÍ", "Tỏa Sáng Rực Rỡ",
            FramePalette(0xFF240046, 0xFF5A189A, 0xFFF5B749, 0xFFE0AAFF, 0xFFFFFFFF, 0xFFFFD166)),
        ZodiacSeed("Ngọ (Ngựa)", "NGỌ", "MÃ ĐÁO THÀNH CÔNG", "Tự Do & Bứt Phá",
            FramePalette(0xFF7F4F24, 0xFF9C6644, 0xFFFFCA3A, 0xFFF5B749, 0xFFFFF8E7, 0xFFD90429),
            "TUẤN MÃ ÁNH DƯƠNG", "Chinh Phục Đỉnh Cao",
            FramePalette(0xFF9B2226, 0xFFCA6702, 0xFFEE9B00, 0xFFFFD166, 0xFFFFF8E7, 0xFFFFFFFF)),
        ZodiacSeed("Mùi (Dê)", "MÙI", "TAM DƯƠNG KHAI THÁI", "Ôn Hòa & Đầm Ấm",
            FramePalette(0xFFFDF8E1, 0xFFF5E6C4, 0xFFB5651D, 0xFFD4AF37, 0xFF3E2723, 0xFF52B788),
            "MÙI XUÂN AN HÒA", "Hạnh Phúc Ngập Tràn",
            FramePalette(0xFF4A4E69, 0xFF9A8C98, 0xFFF2E9E4, 0xFFF5B749, 0xFFFFFFFF, 0xFFFFCCD5)),
        ZodiacSeed("Thân (Khỉ)", "THÂN", "LINH HẦU ĐẠI CÁT", "Hoạt Bát & Tài Hoa",
            FramePalette(0xFFFB5607, 0xFFFFBE0B, 0xFF3A0CA3, 0xFFFFD166, 0xFF141414, 0xFFFFFFFF),
            "THÂN KIM PHÚC LỘC", "Vui Tươi Cả Năm",
            FramePalette(0xFF1D3557, 0xFF264653, 0xFFE9C46A, 0xFFF4A261, 0xFFFFFFFF, 0xFF2A9D8F)),
        ZodiacSeed("Dậu (Gà)", "DẬU", "KIM KÊ BÁO HỶ", "Bình Minh Rạng Rỡ",
            FramePalette(0xFFD90429, 0xFFEF233C, 0xFFFFD166, 0xFFF5B749, 0xFFFFF8E7, 0xFFFFFFFF),
            "PHƯỢNG DẬU HOÀNG HÔN", "Rực Rỡ Ánh Vàng",
            FramePalette(0xFF3D2B1F, 0xFF6F4518, 0xFFFFBE0B, 0xFFF5B749, 0xFFFFF3B0, 0xFFFF5C77)),
        ZodiacSeed("Tuất (Chó)", "TUẤT", "TRUNG KHUYỂN HỘ GIA", "Chân Thành & Tin Cậy",
            FramePalette(0xFF264653, 0xFF2A9D8F, 0xFFE9C46A, 0xFFF4A261, 0xFFFFFFFF, 0xFFFFE599),
            "TUẤT BÌNH AN TẾT", "Gia Đình Sum Họp",
            FramePalette(0xFF8D0801, 0xFFBF0603, 0xFFF4D58D, 0xFFF5B749, 0xFFFFF8E7, 0xFFFFFFFF)),
        ZodiacSeed("Hợi (Heo)", "HỢI", "KIM HỢI VIÊN MÃN", "Sung Túc & Tròn Đầy",
            FramePalette(0xFFFF8FA3, 0xFFFFB3C1, 0xFFD90429, 0xFFF5B749, 0xFF590D22, 0xFFFFD166),
            "PHÚC HỢI ĐẦY NHÀ", "An Khang Thịnh Vượng",
            FramePalette(0xFF9E1946, 0xFFB5179E, 0xFFFFD166, 0xFFF5B749, 0xFFFFF8E7, 0xFFFFFFFF))
    )

    val zodiacFrames: List<BoothFrameTemplate> = zodiacSeeds.flatMapIndexed { idx, z ->
        val zodiacLayoutA = when (idx % 4) {
            0 -> "festival_poster"
            1 -> "botanical_hero_1"
            2 -> "asym_4_editorial"
            else -> "scrapbook_trio_asym"
        }
        val zodiacLayoutB = when (idx % 4) {
            0 -> "strip_4_v"
            1 -> "polaroid_duo"
            2 -> "collage_hero_top"
            else -> "duo_vertical_2x3"
        }
        listOf(
            BoothFrameTemplate(
                id = "zodiac_${idx * 2 + 1}",
                name = "${z.animalVi} – Cổ Điển",
                category = FrameCategory.ZODIAC_12,
                titleText = z.titleA,
                subtitleText = z.subA,
                badgeText = "12 CON GIÁP • ${z.animalCode}",
                pattern = FrameBackgroundPattern.ZODIAC_MEDALLION,
                borderStyle = FrameBorderStyle.ZODIAC_SEAL,
                ornaments = listOf(FrameOrnament.ZODIAC_CREST, FrameOrnament.LANTERN, FrameOrnament.PEACH_BLOSSOM),
                palette = z.palA,
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = zodiacLayoutA,
                zodiacAnimal = z.animalCode,
                suggestedStickerIds = listOf("event_4", "textvi_9", "flower_6")
            ),
            BoothFrameTemplate(
                id = "zodiac_${idx * 2 + 2}",
                name = "${z.animalVi} – Hiện Đại",
                category = FrameCategory.ZODIAC_12,
                titleText = z.titleB,
                subtitleText = z.subB,
                badgeText = "ZODIAC ART • ${z.animalCode}",
                pattern = FrameBackgroundPattern.IMPERIAL_LATTICE,
                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(FrameOrnament.ZODIAC_CREST, FrameOrnament.GOLD_FLAKES, FrameOrnament.LOTUS_MOON),
                palette = z.palB,
                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = zodiacLayoutB,
                zodiacAnimal = z.animalCode,
                suggestedStickerIds = listOf("textvi_10", "flower_10", "star_15")
            )
        )
    }

    private val eduSpecs = listOf(
        Triple("Graduation Gold Honor", "GRADUATION DAY", "Class of 2026 • Honors"),
        Triple("Class Reunion Heritage", "CLASS REUNION", "10 Years Strong Together"),
        Triple("University Memories", "UNIVERSITY DAYS", "Forever Alma Mater"),
        Triple("Freshman Welcome Fest", "HELLO FRESHMAN!", "New Chapter Begins"),
        Triple("School Festival Stage", "SCHOOL FESTIVAL", "Youth & Creativity"),
        Triple("Yearbook Classic Frame", "YEARBOOK 2026", "Unforgettable Moments"),
        Triple("Campus Life Notebook", "CAMPUS LIFE", "Library, Coffee & Friends"),
        Triple("Chalkboard Math & Art", "BACK TO SCHOOL", "Classroom Memories"),
        Triple("Kỷ Yếu Áo Dài Trắng", "KỶ YẾU 2026", "Mùa Hoa Phượng Đỏ"),
        Triple("Phượng Vỹ Sân Trường", "MÙA PHƯỢNG NỞ", "Lưu Bút Ngày Xanh"),
        Triple("Valedictorian Crest", "SUMMA CUM LAUDE", "Excellence Achieved"),
        Triple("Engineering Lab Crew", "STEM CREW", "Build the Future"),
        Triple("Medical Coat Ceremony", "WHITE COAT", "Proud Future Healers"),
        Triple("Varsity Jacket Spirit", "VARSITY PRIDE", "Team Spirit Forever"),
        Triple("High School Prom Night", "PROM NIGHT", "A Night Under Stars"),
        Triple("Music Club Jam Fest", "CAMPUS BAND", "Encore Memories"),
        Triple("Art & Design Studio", "DESIGN SCHOOL", "Sketchbook & Dreams"),
        Triple("Library Archive Edition", "SCHOLAR'S LOG", "Chapters of Wisdom"),
        Triple("Kindergarten Star Grad", "LITTLE GRADUATE", "Big Dreams Ahead"),
        Triple("Science Fair Champion", "INNOVATORS", "Curious Minds"),
        Triple("Sports Day Trophy", "SPORTS DAY", "Run, Cheer, Win!"),
        Triple("Họp Lớp Thanh Xuân", "HỌP LỚP", "Gặp Lại Thanh Xuân"),
        Triple("Lễ Tốt Nghiệp Đại Học", "TỐT NGHIỆP", "Vững Bước Tương Lai"),
        Triple("Đoàn Trường Rực Rỡ", "TUỔI TRẺ", "Nhiệt Huyết & Đam Mê"),
        Triple("Exchange Student Global", "GLOBAL CAMPUS", "Friends Worldwide"),
        Triple("Debate & Honors Club", "HONORS SOCIETY", "Voices of Tomorrow"),
        Triple("Photography Club 35mm", "PHOTO CLUB", "Capturing Youth"),
        Triple("Senior Sunset Farewell", "SENIOR SUNSET", "Until We Meet Again")
    )

    private val eduPalettes = listOf(
        FramePalette(0xFF14213D, 0xFF1D3557, 0xFFFCA311, 0xFFF5B749, 0xFFFFFFFF, 0xFFE5E5E5),
        FramePalette(0xFF1B4332, 0xFF2D6A4F, 0xFFFFD166, 0xFFFFFFFF, 0xFFF8F9FA, 0xFFFF8FA3),
        FramePalette(0xFF590D22, 0xFF800F2F, 0xFFF5B749, 0xFFFFCCD5, 0xFFFFF8F0, 0xFFFFFFFF),
        FramePalette(0xFFFFFBF2, 0xFFF3EAD8, 0xFF1D3557, 0xFFBC6C25, 0xFF1D3557, 0xFFD90429),
        FramePalette(0xFF2B2D42, 0xFF3A3D5B, 0xFF3FE0A8, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFD166),
        FramePalette(0xFFE8F1F5, 0xFFD0E4EE, 0xFF005F73, 0xFF0A9396, 0xFF001219, 0xFFEE9B00),
        FramePalette(0xFFFFF0F3, 0xFFFFE5EC, 0xFFE63946, 0xFF2D6A4F, 0xFF370617, 0xFFFFB703)
    )

    private val eduOrnaments = listOf(
        listOf(FrameOrnament.GRAD_CAP, FrameOrnament.DIPLOMA_SCROLL, FrameOrnament.BOOKS),
        listOf(FrameOrnament.PHOENIX_FLOWER, FrameOrnament.BOOKS, FrameOrnament.STARS),
        listOf(FrameOrnament.GRAD_CAP, FrameOrnament.RIBBON_BOW, FrameOrnament.GOLD_FLAKES),
        listOf(FrameOrnament.DIPLOMA_SCROLL, FrameOrnament.LEAVES, FrameOrnament.STARS)
    )

    private val eduLayouts = listOf(
        "stage_hero_1",
        "album_4_classic",
        "scrapbook_layered_5",
        "asym_4_editorial",
        "strip_4_v",
        "polaroid_trio_fan",
        "duo_vertical_2x3",
        "album_collage_5",
        "botanical_hero_1",
        "strip_6_v",
        "free_collage_4"
    )

    val educationFrames: List<BoothFrameTemplate> = eduSpecs.mapIndexed { idx, spec ->
        val pal = eduPalettes[idx % eduPalettes.size]
        val resolvedLayout = when {
            spec.first.contains("35mm", true) -> "contact_sheet_6"
            spec.first.contains("Archive", true) -> "newspaper_front_3"
            spec.first.contains("Áo Dài", true) -> "botanical_hero_1"
            spec.first.contains("Notebook", true) || spec.first.contains("Sketchbook", true) -> "scrapbook_layered_5"
            spec.first.contains("Reunion", true) || spec.first.contains("Họp Lớp", true) -> "album_4_classic"
            else -> eduLayouts[idx % eduLayouts.size]
        }
        BoothFrameTemplate(
            id = "edu_${idx + 1}",
            name = spec.first,
            category = FrameCategory.EDUCATION,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "CAMPUS STUDIO",
            pattern = if (idx % 2 == 0) FrameBackgroundPattern.CHALKBOARD_SLATE else FrameBackgroundPattern.NOTEBOOK_LINED,
            borderStyle = if (idx % 2 == 0) FrameBorderStyle.CHALK_DOUBLE else FrameBorderStyle.DIPLOMA_CREST,
            ornaments = eduOrnaments[idx % eduOrnaments.size],
            palette = pal,
            fontStyle = if (idx % 3 == 0) FrameFontStyle.EDITORIAL_BOLD else FrameFontStyle.ROMANTIC_SERIF,
            defaultLayoutId = resolvedLayout,
            suggestedStickerIds = listOf("school_1", "school_4", "school_11")
        )
    }
}
