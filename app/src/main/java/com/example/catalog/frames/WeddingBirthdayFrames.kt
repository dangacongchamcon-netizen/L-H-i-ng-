package com.example.catalog.frames

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette

object WeddingBirthdayFrames {

    private val weddingOrnaments = listOf(
        listOf(FrameOrnament.ROSES, FrameOrnament.WEDDING_RINGS, FrameOrnament.PEARLS),
        listOf(FrameOrnament.ORCHIDS, FrameOrnament.LOVE_DOVES, FrameOrnament.LACE_CORNER),
        listOf(FrameOrnament.LEAVES, FrameOrnament.RIBBON_BOW, FrameOrnament.HEARTS),
        listOf(FrameOrnament.GOLD_FLAKES, FrameOrnament.ROSES, FrameOrnament.PEARLS),
        listOf(FrameOrnament.LACE_CORNER, FrameOrnament.LOVE_DOVES, FrameOrnament.WEDDING_RINGS),
        listOf(FrameOrnament.ORCHIDS, FrameOrnament.HEARTS, FrameOrnament.GOLD_FLAKES)
    )

    private val weddingSpecs = listOf(
        Triple("Happy Wedding Ivory", "HAPPY WEDDING", "Together Forever"),
        Triple("Just Married Arch", "JUST MARRIED", "Mr & Mrs Celebration"),
        Triple("Bride & Groom Pearl", "BRIDE & GROOM", "Hand in Hand"),
        Triple("Forever Love Rose", "FOREVER LOVE", "Two Hearts One Soul"),
        Triple("Our Wedding Day Gold", "OUR WEDDING DAY", "Written in the Stars"),
        Triple("Floral Wedding Garden", "FLORAL WEDDING", "Botanical Elegance"),
        Triple("Luxury Wedding Obsidian", "LUXURY WEDDING", "Black Tie & Gold Foil"),
        Triple("Korean Wedding Pastel", "KOREAN WEDDING", "Pure Minimal Romance"),
        Triple("Romantic Wedding Blush", "ROMANTIC WEDDING", "Soft Silk & Lace"),
        Triple("Champagne Toast Gala", "CHEERS TO LOVE", "A Toast to Forever"),
        Triple("Royal Lace Cathedral", "ROYAL UNION", "Timeless Vows"),
        Triple("Velvet Burgundy Vows", "ETERNAL VOWS", "Crimson Rose Gala"),
        Triple("Sage Eucalyptus Love", "BOTANICAL LOVE", "Garden Ceremony"),
        Triple("Pearl & Silk Ribbon", "SILK & PEARLS", "Graceful Moment"),
        Triple("Midnight Starlit Bride", "STARLIT LOVE", "Under the Night Sky"),
        Triple("Love Doves Harmony", "TWO DOVES", "Peace & Devotion"),
        Triple("Orchid Atelier Suite", "ORCHID ATELIER", "Haute Couture Bridal"),
        Triple("Golden Ring Heritage", "GOLDEN PROMISE", "Sealed with a Kiss"),
        Triple("Spring Blossom Bride", "SPRING BRIDE", "Cherry Petal Vows"),
        Triple("French Riviera Vows", "AMOUR TOUJOURS", "Sunlit Romance"),
        Triple("Antique Cameo Bridal", "CAMEO LOVE", "Heirloom Keepsake"),
        Triple("Lavender Meadow Union", "MEADOW VOWS", "Sweet Serenity"),
        Triple("Diamond Halo Wedding", "DIAMOND BRIDE", "Radiant Forever"),
        Triple("Tuxedo & Gown Noir", "THE NEWLYWEDS", "Classic Monochrome"),
        Triple("Sunset Terrace Wedding", "GOLDEN VOWS", "Warm Horizon"),
        Triple("Porcelain Tea Ceremony", "SONG HỶ", "Trăm Năm Hạnh Phúc"),
        Triple("Áo Dài Heritage Wedding", "VU QUY & THÀNH HÔN", "Tơ Hồng Kết Duyên")
    )

    private val weddingPalettes = listOf(
        FramePalette(0xFFFFFAF4, 0xFFF5E6D3, 0xFFD4AF37, 0xFFC89B3C, 0xFF3E2723, 0xFFE5989B),
        FramePalette(0xFFFFF0F3, 0xFFFFCCD5, 0xFFFF5C77, 0xFFD4AF37, 0xFF590D22, 0xFFFF8FA3),
        FramePalette(0xFF14131A, 0xFF23202E, 0xFFF5B749, 0xFFF5B749, 0xFFFFF8E7, 0xFFE5989B),
        FramePalette(0xFFF4F7F2, 0xFFE3ECE0, 0xFF52796F, 0xFF84A98C, 0xFF1B4332, 0xFFD4A373),
        FramePalette(0xFF590D22, 0xFF800F2F, 0xFFF5B749, 0xFFFFCCD5, 0xFFFFF0F3, 0xFFF5B749),
        FramePalette(0xFFFDFBF7, 0xFFF1ECE4, 0xFF8D6E63, 0xFFD4AF37, 0xFF3E2723, 0xFF52796F),
        FramePalette(0xFF1B263B, 0xFF2B3A55, 0xFFE0B15C, 0xFFF5B749, 0xFFF8F9FA, 0xFFFFCCD5),
        FramePalette(0xFFF8F5FA, 0xFFEAE2F0, 0xFF9D4EDD, 0xFFC77DFF, 0xFF3C096C, 0xFFE5989B),
        FramePalette(0xFF9B2226, 0xFFAE2012, 0xFFF5B749, 0xFFFFD166, 0xFFFFF8E7, 0xFFFFD166)
    )

    private val weddingPatterns = listOf(
        FrameBackgroundPattern.LACE_ARCH,
        FrameBackgroundPattern.BOTANICAL_VINE,
        FrameBackgroundPattern.SILK_GRADIENT,
        FrameBackgroundPattern.SOLID_LUXE
    )

    private val weddingBorders = listOf(
        FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
        FrameBorderStyle.SCALLOPED_LACE,
        FrameBorderStyle.PEARL_BEADED
    )

    private val weddingLayouts = listOf(
        "arch_triptych",
        "botanical_hero_1",
        "polaroid_duo",
        "duo_vertical_2x3",
        "asym_4_editorial",
        "scrapbook_trio_asym",
        "album_4_classic",
        "strip_4_v",
        "collage_hero_top",
        "duo_horizontal_4x3",
        "polaroid_trio_fan",
        "free_collage_4"
    )

    val weddingFrames: List<BoothFrameTemplate> = weddingSpecs.mapIndexed { idx, spec ->
        val pal = weddingPalettes[idx % weddingPalettes.size]
        val resolvedLayout = when {
            spec.first.contains("Arch", true) || spec.first.contains("Cathedral", true) -> "arch_triptych"
            spec.first.contains("Garden", true) || spec.first.contains("Áo Dài", true) || spec.first.contains("Meadow", true) -> "botanical_hero_1"
            spec.first.contains("Korean", true) || spec.first.contains("Silk", true) -> "polaroid_duo"
            spec.first.contains("Antique", true) || spec.first.contains("Porcelain", true) -> "vintage_postcard_2"
            else -> weddingLayouts[idx % weddingLayouts.size]
        }
        BoothFrameTemplate(
            id = "wed_${idx + 1}",
            name = spec.first,
            category = FrameCategory.WEDDING,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "WEDDING EDITION",
            pattern = weddingPatterns[idx % weddingPatterns.size],
            borderStyle = weddingBorders[idx % weddingBorders.size],
            ornaments = weddingOrnaments[idx % weddingOrnaments.size],
            palette = pal,
            fontStyle = if (idx % 3 == 0) FrameFontStyle.EDITORIAL_BOLD else FrameFontStyle.ROMANTIC_SERIF,
            defaultLayoutId = resolvedLayout,
            suggestedStickerIds = listOf("event_1", "flower_1", "heart_13")
        )
    }

    private val birthdaySpecs = listOf(
        Triple("Happy Birthday Confetti", "HAPPY BIRTHDAY", "Make a Big Wish!"),
        Triple("Birthday Party Pop", "BIRTHDAY PARTY", "Let's Celebrate Tonight"),
        Triple("Sweet 18 Blush", "SWEET 18", "Eighteen & Sparkling"),
        Triple("Birthday Queen Crown", "BIRTHDAY QUEEN", "Rule the Party"),
        Triple("Birthday King Gold", "BIRTHDAY KING", "Legend of the Night"),
        Triple("Cake Party Macaron", "CAKE PARTY", "Sweetest Slices Only"),
        Triple("Pastel Birthday Cloud", "PASTEL PARTY", "Dreamy Celebration"),
        Triple("Neon Birthday Rave", "NEON BIRTHDAY", "Glow All Night Long"),
        Triple("Golden 21 Milestone", "CHEERS TO 21", "Sparkle & Shine"),
        Triple("Cupcake Sprinkle Bash", "SPRINKLE BASH", "Sugar & Balloons"),
        Triple("Disco Ball Birthday", "DISCO BDAY", "Dance Till Midnight"),
        Triple("Balloon Arch Fiesta", "FIESTA TIME", "Up Up & Away"),
        Triple("Candlelight Wishes", "MAKE A WISH", "Blow Out the Candles"),
        Triple("Rose Gold Princess", "PRINCESS DAY", "Tiara & Bubbles"),
        Triple("Surprise Gift Box", "SURPRISE!", "Unwrap the Joy"),
        Triple("Tropical Summer Bday", "SUNNY BDAY", "Poolside Fiesta"),
        Triple("Midnight Champagne Bday", "VIP BIRTHDAY", "Luxury Celebration"),
        Triple("Mint & Coral Party", "YAY IT'S MY BDAY", "Good Vibes Only"),
        Triple("Starlight Eighteen", "STARRY 18", "Shine Bright Today"),
        Triple("Cherry Bomb Birthday", "CHERRY PARTY", "Pop the Confetti"),
        Triple("Retro Arcade Bday", "LEVEL UP!", "New Age Unlocked"),
        Triple("Lavender Dream Party", "DREAMY BDAY", "Lilac & Stars"),
        Triple("Cotton Candy Bash", "SWEET DAY", "Fluffy & Fun"),
        Triple("Silver Jubilee Gala", "HAPPY BDAY", "Sparkling Memories"),
        Triple("Sinh Nhật Rực Rỡ", "CHÚC MỪNG SINH NHẬT", "Tuổi Mới Hạnh Phúc"),
        Triple("Tiệc Tuổi Đôi Mươi", "TUỔI 20 RỰC RỠ", "Thanh Xuân Tuyệt Vời"),
        Triple("Royal Ribbon Bash", "PARTY ROYALTY", "Best Birthday Ever")
    )

    private val birthdayPalettes = listOf(
        FramePalette(0xFFFFF3F6, 0xFFFFD6E0, 0xFFFF5C77, 0xFFFF8FA3, 0xFF4A0A1B, 0xFFFFD166),
        FramePalette(0xFF140F2D, 0xFF2B1055, 0xFF00F5D4, 0xFFF72585, 0xFFFFFFFF, 0xFFFEE440),
        FramePalette(0xFFFFF8E7, 0xFFFFE5B4, 0xFFF5B749, 0xFFFF9F1C, 0xFF3D2B00, 0xFFFF5C77),
        FramePalette(0xFFEBF8FF, 0xFFCAF0F8, 0xFF00BBF9, 0xFF4CC9F0, 0xFF03045E, 0xFFFFBE0B),
        FramePalette(0xFF1A1826, 0xFF2D2A3E, 0xFFF5B749, 0xFFF5B749, 0xFFFFF8E7, 0xFFFF8FA3),
        FramePalette(0xFFF3E8FF, 0xFFE0AAFF, 0xFF7209B7, 0xFFC77DFF, 0xFF240046, 0xFFFFD166),
        FramePalette(0xFFE8FFF6, 0xFFB8F2E6, 0xFF2A9D8F, 0xFF3FE0A8, 0xFF0F3D33, 0xFFFF5C77),
        FramePalette(0xFFFFEEF0, 0xFFFFD166, 0xFFE63946, 0xFFFFBE0B, 0xFF370617, 0xFF4CC9F0),
        FramePalette(0xFF2B2D42, 0xFF4A4E69, 0xFFFF8FA3, 0xFFF5B749, 0xFFFFF8F0, 0xFF00F5D4)
    )

    private val birthdayOrnaments = listOf(
        listOf(FrameOrnament.BALLOONS, FrameOrnament.CONFETTI, FrameOrnament.BIRTHDAY_CAKE),
        listOf(FrameOrnament.CROWN, FrameOrnament.STARS, FrameOrnament.CANDLES),
        listOf(FrameOrnament.GIFT_BOX, FrameOrnament.RIBBON_BOW, FrameOrnament.BALLOONS),
        listOf(FrameOrnament.CONFETTI, FrameOrnament.STARS, FrameOrnament.GOLD_FLAKES),
        listOf(FrameOrnament.BIRTHDAY_CAKE, FrameOrnament.CANDLES, FrameOrnament.HEARTS)
    )

    private val birthdayLayouts = listOf(
        "scrapbook_trio_asym",
        "strip_4_v",
        "asym_4_editorial",
        "stage_hero_1",
        "free_collage_4",
        "strip_6_v",
        "polaroid_trio_fan",
        "duo_vertical_2x3",
        "album_collage_5",
        "strip_3_v",
        "scrapbook_layered_5",
        "duo_horizontal_4x3"
    )

    val birthdayFrames: List<BoothFrameTemplate> = birthdaySpecs.mapIndexed { idx, spec ->
        val pal = birthdayPalettes[idx % birthdayPalettes.size]
        BoothFrameTemplate(
            id = "bday_${idx + 1}",
            name = spec.first,
            category = FrameCategory.BIRTHDAY,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "PARTY STUDIO",
            pattern = if (idx % 3 == 1) FrameBackgroundPattern.NEON_GRID else FrameBackgroundPattern.CONFETTI_PARTY,
            borderStyle = if (idx % 2 == 0) FrameBorderStyle.PARTY_STREAMER else FrameBorderStyle.KAWAII_BUBBLE,
            ornaments = birthdayOrnaments[idx % birthdayOrnaments.size],
            palette = pal,
            fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
            defaultLayoutId = birthdayLayouts[idx % birthdayLayouts.size],
            suggestedStickerIds = listOf("cake_1", "balloon_1", "crown_2")
        )
    }
}
