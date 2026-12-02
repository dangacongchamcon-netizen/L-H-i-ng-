package com.example.catalog.frames

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette

object FestivalArtisticFrames {

    private val festivalSpecs = listOf(
        Triple("Tết Nguyên Đán Lì Xì", "CHÚC MỪNG NĂM MỚI", "An Khang Thịnh Vượng"),
        Triple("Tết Hoa Đào Phố Cổ", "TẾT SUM VẦY", "Vạn Sự Như Ý"),
        Triple("Tết Mai Vàng Phương Nam", "XUÂN PHƯƠNG NAM", "Phát Tài Phát Lộc"),
        Triple("Tết Bánh Chưng Xanh", "TẾT ĐOÀN VIÊN", "Hương Vị Cổ Truyền"),
        Triple("Trung Thu Đèn Lồng", "TRUNG THU", "Đêm Hội Trăng Rằm"),
        Triple("Trung Thu Hội An", "TRĂNG RẰM HỘI AN", "Ánh Đèn Lung Linh"),
        Triple("Trung Thu Chị Hằng", "PHÁ CỖ TRÔNG TRĂNG", "Tuổi Thơ Rực Rỡ"),
        Triple("Giáng Sinh Tuyết Đỏ", "MERRY CHRISTMAS", "Warm Holiday Wishes"),
        Triple("Giáng Sinh Thông Xanh", "NOEL AN LÀNH", "Peace, Joy & Noel"),
        Triple("Giáng Sinh Gold Gala", "HOLIDAY GALA", "Sparkling Winter Eve"),
        Triple("Halloween Đêm Bí Ngô", "HAPPY HALLOWEEN", "Trick or Treat!"),
        Triple("Halloween Neon Spooky", "SPOOKY NIGHT", "Haunted Booth Party"),
        Triple("Halloween Gothic Rose", "MIDNIGHT SPELL", "Velvet & Cobwebs"),
        Triple("Valentine Hoa Hồng Đỏ", "HAPPY VALENTINE", "All You Need Is Love"),
        Triple("Valentine Sweet Macaron", "BE MY VALENTINE", "Sweethearts 14/02"),
        Triple("Quốc Tế Phụ Nữ 8/3", "HAPPY WOMEN'S DAY", "Tỏa Sáng Rạng Ngời 8/3"),
        Triple("Phụ Nữ Việt Nam 20/10", "CHÚC MỪNG 20/10", "Yêu Thương & Trân Trọng"),
        Triple("Quốc Khánh 2/9 Cờ Đỏ", "QUỐC KHÁNH 2/9", "Tự Hào Việt Nam"),
        Triple("Quốc Khánh Sao Vàng", "VIỆT NAM RẠNG NGỜI", "Độc Lập • Tự Do • Hạnh Phúc"),
        Triple("Summer Beach Festival", "SUMMER FESTIVAL", "Sun, Waves & Music"),
        Triple("Music Fest Neon Stage", "FESTIVAL STAGE", "Live Loud Tonight"),
        Triple("Countdown New Year", "HAPPY NEW YEAR", "3... 2... 1... Cheers!"),
        Triple("Lễ Hội Hoa Anh Đào", "SAKURA FESTIVAL", "Spring Blossom Magic"),
        Triple("Lễ Hội Đèn Hoa Đăng", "LANTERN NIGHT", "Make a Wish Tonight"),
        Triple("Autumn Harvest Moon", "AUTUMN FEST", "Golden Leaves & Tea"),
        Triple("Pride Rainbow Fest", "LOVE & PRIDE", "Celebrate Every Color"),
        Triple("Oktoberfest Gold", "CHEERS FEST", "Good Times & Friends"),
        Triple("Nhà Giáo Việt Nam 20/11", "TRI ÂN THẦY CÔ", "Ngày Nhà Giáo 20/11")
    )

    private val festivalPalettes = listOf(
        FramePalette(0xFF9B0018, 0xFFD90429, 0xFFFFD166, 0xFFF5B749, 0xFFFFF8E7, 0xFFFFCA3A),
        FramePalette(0xFF1D3557, 0xFF2B1055, 0xFFFF9F1C, 0xFFFFE066, 0xFFFFFFFF, 0xFFFF5C77),
        FramePalette(0xFF1B4332, 0xFF2D6A4F, 0xFFD90429, 0xFFF5B749, 0xFFFFFFFF, 0xFFFFF8E7),
        FramePalette(0xFF240046, 0xFF3C096C, 0xFFFF6D00, 0xFF00F5D4, 0xFFFFFFFF, 0xFFFFBE0B),
        FramePalette(0xFFFFE5EC, 0xFFFFB3C6, 0xFFE63946, 0xFFFF4D6D, 0xFF590D22, 0xFFFFFFFF),
        FramePalette(0xFFDA251D, 0xFFB51712, 0xFFFFFF00, 0xFFF5B749, 0xFFFFFFFF, 0xFFFFFF00),
        FramePalette(0xFF0077B6, 0xFF00B4D8, 0xFFFFBE0B, 0xFF90E0EF, 0xFFFFFFFF, 0xFFFF595E)
    )

    val festivalFrames: List<BoothFrameTemplate> = festivalSpecs.mapIndexed { idx, spec ->
        val pattern = when {
            idx in 0..3 -> FrameBackgroundPattern.RED_ENVELOPE_GOLD
            idx in 4..6 || idx == 23 -> FrameBackgroundPattern.LANTERN_GLOW
            idx in 7..9 -> FrameBackgroundPattern.SNOW_CRYSTAL
            idx in 10..12 -> FrameBackgroundPattern.HALLOWEEN_WEB
            idx in 13..16 -> FrameBackgroundPattern.BOTANICAL_VINE
            idx in 17..18 -> FrameBackgroundPattern.RED_ENVELOPE_GOLD
            else -> FrameBackgroundPattern.CONFETTI_PARTY
        }
        val ornaments = when {
            idx in 0..3 -> listOf(FrameOrnament.PEACH_BLOSSOM, FrameOrnament.LANTERN, FrameOrnament.GOLD_FLAKES)
            idx in 4..6 || idx == 23 -> listOf(FrameOrnament.LANTERN, FrameOrnament.LOTUS_MOON, FrameOrnament.STARS)
            idx in 7..9 -> listOf(FrameOrnament.SNOWFLAKE, FrameOrnament.HOLLY_BELL, FrameOrnament.GIFT_BOX)
            idx in 10..12 -> listOf(FrameOrnament.PUMPKIN, FrameOrnament.LIGHTNING, FrameOrnament.STARS)
            idx in 13..16 -> listOf(FrameOrnament.ROSES, FrameOrnament.HEARTS, FrameOrnament.RIBBON_BOW)
            else -> listOf(FrameOrnament.STARS, FrameOrnament.CONFETTI, FrameOrnament.BALLOONS)
        }
        val festivalLayout = when {
            idx == 27 || idx == 19 || idx == 20 -> "stage_hero_1"
            idx in 13..16 -> "botanical_hero_1"
            idx % 7 == 0 -> "festival_poster"
            idx % 7 == 1 -> "scrapbook_trio_asym"
            idx % 7 == 2 -> "strip_4_v"
            idx % 7 == 3 -> "asym_4_editorial"
            idx % 7 == 4 -> "duo_vertical_2x3"
            idx % 7 == 5 -> "strip_6_v"
            else -> "polaroid_duo"
        }
        val pal = festivalPalettes[idx % festivalPalettes.size]
        BoothFrameTemplate(
            id = "fest_${idx + 1}",
            name = spec.first,
            category = FrameCategory.FESTIVAL,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "FESTIVAL SPECIAL",
            pattern = pattern,
            borderStyle = FrameBorderStyle.FESTIVAL_BANNER,
            ornaments = ornaments,
            palette = pal,
            fontStyle = if (idx % 2 == 0) FrameFontStyle.EDITORIAL_BOLD else FrameFontStyle.PLAYFUL_ROUNDED,
            defaultLayoutId = festivalLayout,
            suggestedStickerIds = listOf("event_4", "textvi_9", "balloon_11")
        )
    }

    private val artisticSpecs = listOf(
        Triple("Vintage 1974 Postcard", "VINTAGE ARCHIVE", "Warm Analog Memories"),
        Triple("Retro Cassette Club", "RETRO 1988", "Side A • Studio Mix"),
        Triple("Film Camera 35mm Kodak", "KODAK 400", "Shot on 35mm Film"),
        Triple("Polaroid Instant Cream", "INSTANT SNAP", "Keep This Moment"),
        Triple("Daily Newspaper Front", "THE DAILY BOOTH", "Breaking Good News!"),
        Triple("Magazine Cover Vogue", "STUDIO VOGUE", "Cover Star Edition"),
        Triple("Minimal Gallery White", "GALLERY NO.04", "Pure Spatial Form"),
        Triple("Luxury Obsidian & Brass", "ATELIER NOIR", "Private Collection"),
        Triple("Korean Aesthetic Cafe", "SEOUL DIARY", "Soft Morning Light"),
        Triple("Y2K Chrome Butterfly", "Y2K CYBER", "2000s Millennium Pop"),
        Triple("Editorial High Fashion", "MONOCHROME", "Paris • Milan • Saigon"),
        Triple("Street Style Skateboard", "STREET KINGS", "Concrete & Neon"),
        Triple("Leica Monochrome Reel", "TRI-X 400", "Silver Halide Grain"),
        Triple("Scrapbook Washi Kraft", "CRAFT DIARY", "Tape & Paper"),
        Triple("Vogue Cover Crimson", "ICON ISSUE", "Special Collectors Print"),
        Triple("Bauhaus Geometric Art", "BAUHAUS 26", "Form Follows Joy"),
        Triple("Cinema Scope 2.39:1", "CINEMA REEL", "Director's Cut"),
        Triple("Lo-Fi Vinyl Sleeve", "VINYL GROOVE", "33⅓ RPM Stereo"),
        Triple("Tokyo Street Neon", "SHIBUYA NIGHT", "Rain & Neon Reflections"),
        Triple("Pastel Polaroid Duo", "PASTEL FILM", "Instant Twin Strip"),
        Triple("Antique Botanical Press", "HERBARIUM", "Pressed Flowers & Ink"),
        Triple("Brutalist Mono Poster", "GRID SYSTEM", "Helvetica & Ink"),
        Triple("Cyber Y2K Hologram", "HOLOGRAM 2K", "Iridescent Dream"),
        Triple("Art Deco Gatsby Gold", "ART DECO", "Roaring Twenties"),
        Triple("Watercolor Studio Wash", "AQUARELLE", "Hand-Painted Texture"),
        Triple("Indochine Heritage Print", "INDOCHINE", "Saigon Retro Tile"),
        Triple("Indie Zine Issue", "ZINE VOL.09", "Underground Press"),
        Triple("Darkroom Contact Sheet", "CONTACT SHEET", "Frame 01 — Frame 04")
    )

    private val artisticPalettes = listOf(
        FramePalette(0xFFF3E9DC, 0xFFE6D5B8, 0xFFBC6C25, 0xFF6F4518, 0xFF3D2B1F, 0xFF2D6A4F),
        FramePalette(0xFF141414, 0xFF222222, 0xFFF5B749, 0xFFE5E5E5, 0xFFFFFFFF, 0xFFF5B749),
        FramePalette(0xFFF5F3EF, 0xFFEAE6DF, 0xFF1A1A1A, 0xFF1A1A1A, 0xFF1A1A1A, 0xFFD90429),
        FramePalette(0xFFFFFBFE, 0xFFF2ECE4, 0xFF2B2D42, 0xFFD4CFC7, 0xFF191724, 0xFFE5989B),
        FramePalette(0xFF0E0D14, 0xFF1F1D2B, 0xFF00F5D4, 0xFFF72585, 0xFFFFFFFF, 0xFF4CC9F0),
        FramePalette(0xFFEAE4DC, 0xFFD9D0C5, 0xFF9E1946, 0xFF2B2D42, 0xFF1D1E2C, 0xFF52796F),
        FramePalette(0xFF1B1B1B, 0xFF2D2D2D, 0xFFFF595E, 0xFFFFCA3A, 0xFFFFFFFF, 0xFF1982C4)
    )

    val artisticFrames: List<BoothFrameTemplate> = artisticSpecs.mapIndexed { idx, spec ->
        val pattern = when (idx % 6) {
            0 -> FrameBackgroundPattern.NEWSPRINT_PAPER
            1 -> FrameBackgroundPattern.MAGAZINE_GLOSS
            2 -> FrameBackgroundPattern.FILM_SPROCKETS
            3 -> FrameBackgroundPattern.POLAROID_CREAM
            4 -> FrameBackgroundPattern.Y2K_CHROME_WAVE
            else -> FrameBackgroundPattern.STREET_GRAFFITI
        }
        val border = when (idx % 5) {
            0 -> FrameBorderStyle.POLAROID_CLASSIC
            1 -> FrameBorderStyle.FILM_PERFORATED
            2 -> FrameBorderStyle.EDITORIAL_HAIRLINE
            3 -> FrameBorderStyle.Y2K_BEVEL_CHROME
            else -> FrameBorderStyle.STITCHED_SCRAPBOOK
        }
        val ornaments = when (idx % 4) {
            0 -> listOf(FrameOrnament.CAMERA_ICON, FrameOrnament.BARCODE, FrameOrnament.WASHI_TAPE)
            1 -> listOf(FrameOrnament.VINYL_DISC, FrameOrnament.STARS, FrameOrnament.BARCODE)
            2 -> listOf(FrameOrnament.WASHI_TAPE, FrameOrnament.KAWAII_SPARKLE, FrameOrnament.HEARTS)
            else -> listOf(FrameOrnament.GOLD_FLAKES, FrameOrnament.CAMERA_ICON, FrameOrnament.RIBBON_BOW)
        }
        val layout = when {
            spec.first.contains("Newspaper", true) || spec.first.contains("Zine", true) -> "newspaper_front_3"
            spec.first.contains("Contact Sheet", true) -> "contact_sheet_6"
            spec.first.contains("Postcard", true) || spec.first.contains("Indochine", true) -> "vintage_postcard_2"
            spec.first.contains("Kodak", true) -> "film_strip_4"
            spec.first.contains("Leica", true) -> "film_strip_3"
            spec.first.contains("Polaroid Instant", true) -> "polaroid_single"
            spec.first.contains("Pastel Polaroid", true) -> "polaroid_duo"
            spec.first.contains("Korean Aesthetic", true) -> "polaroid_trio_fan"
            spec.first.contains("Vogue", true) -> "magazine_cover"
            spec.first.contains("Minimal Gallery", true) || spec.first.contains("Obsidian", true) -> "single_1"
            spec.first.contains("Cinema", true) -> "strip_4_h"
            spec.first.contains("Scrapbook", true) -> "scrapbook_layered_5"
            spec.first.contains("Botanical", true) || spec.first.contains("Aquarelle", true) -> "botanical_hero_1"
            spec.first.contains("Bauhaus", true) || spec.first.contains("Brutalist", true) -> "asym_4_editorial"
            idx % 5 == 0 -> "free_collage_4"
            idx % 5 == 1 -> "scrapbook_trio_asym"
            idx % 5 == 2 -> "editorial_split"
            idx % 5 == 3 -> "duo_horizontal_4x3"
            else -> "album_collage_5"
        }
        val pal = artisticPalettes[idx % artisticPalettes.size]
        BoothFrameTemplate(
            id = "art_${idx + 1}",
            name = spec.first,
            category = FrameCategory.ARTISTIC,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "ARTISTIC SERIES",
            pattern = pattern,
            borderStyle = border,
            ornaments = ornaments,
            palette = pal,
            fontStyle = if (idx % 3 == 0) FrameFontStyle.MONO_TECH else FrameFontStyle.EDITORIAL_BOLD,
            defaultLayoutId = layout,
            suggestedStickerIds = listOf("texten_7", "event_8", "star_5")
        )
    }
}
