package com.example.catalog

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette
import com.example.domain.model.LayoutSlot
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.SlotShapeType
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.domain.model.StickerGraphicType
import com.example.domain.model.StudioResourcePack

object ResourcePackCatalog {

    val expansionPacks: List<StudioResourcePack> by lazy {
        listOf(
            buildGalaY2kPack(),
            buildTetKyYeuPack(),
            buildEditorialMinimalPack()
        )
    }

    private fun buildGalaY2kPack(): StudioResourcePack = StudioResourcePack(
        packId = "pack_3_1_gala_y2k",
        packVersion = "3.1",
        title = "Gala & Y2K Deluxe Pack",
        releaseNotes = "Thêm 8 khung Gala/Y2K, 3 bố cục (Cinema, Diamond, 8 ô), 12 sticker và 4 filter cao cấp.",
        frames = listOf(
            BoothFrameTemplate(
                id = "pack31_gala_champagne",
                name = "Gala Champagne Gold",
                category = FrameCategory.WEDDING,
                titleText = "GALA NIGHT",
                subtitleText = "Luxury Champagne Edition",
                badgeText = "VIP GALA",
                pattern = FrameBackgroundPattern.SOLID_LUXE,
                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(FrameOrnament.GOLD_FLAKES, FrameOrnament.WEDDING_RINGS),
                palette = FramePalette(0xFF14111AL, 0xFF2B2233L, 0xFFF5B749L, 0xFFF5B749L, 0xFFFFFFFFL, 0xFFFFE599L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "cinema_duo_h"
            ),
            BoothFrameTemplate(
                id = "pack31_y2k_silver",
                name = "Y2K Liquid Chrome",
                category = FrameCategory.ARTISTIC,
                titleText = "Y2K STUDIO 2000",
                subtitleText = "Metallic Chrome Wave",
                badgeText = "CYBER Y2K",
                pattern = FrameBackgroundPattern.Y2K_CHROME_WAVE,
                borderStyle = FrameBorderStyle.Y2K_BEVEL_CHROME,
                ornaments = listOf(FrameOrnament.STARS, FrameOrnament.BARCODE),
                palette = FramePalette(0xFF1B1F3BL, 0xFF3E4E88L, 0xFF00F5D4L, 0xFFE5E5E5L, 0xFFFFFFFFL, 0xFF00F5D4L),
                fontStyle = FrameFontStyle.MONO_TECH,
                defaultLayoutId = "diamond_trio"
            ),
            BoothFrameTemplate(
                id = "pack31_neon_rave_bday",
                name = "Neon Rave Birthday",
                category = FrameCategory.BIRTHDAY,
                titleText = "BIRTHDAY RAVE",
                subtitleText = "Glow All Night Long",
                badgeText = "PARTY 3.1",
                pattern = FrameBackgroundPattern.NEON_GRID,
                borderStyle = FrameBorderStyle.PARTY_STREAMER,
                ornaments = listOf(FrameOrnament.BALLOONS, FrameOrnament.CONFETTI),
                palette = FramePalette(0xFF0E071CL, 0xFF240046L, 0xFFF72585L, 0xFF00F5D4L, 0xFFFFFFFFL, 0xFFFEE440L),
                fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
                defaultLayoutId = "grid_4x2"
            ),
            BoothFrameTemplate(
                id = "pack31_cyber_hero",
                name = "Cyber Hero Volt",
                category = FrameCategory.SUPERHERO,
                titleText = "CYBER GUARDIAN",
                subtitleText = "Electric Power Strike",
                badgeText = "HERO 3.1",
                pattern = FrameBackgroundPattern.SPEED_LINES,
                borderStyle = FrameBorderStyle.LIGHTNING_FRAME,
                ornaments = listOf(FrameOrnament.LIGHTNING, FrameOrnament.HERO_SHIELD),
                palette = FramePalette(0xFF091540L, 0xFF1B2CC1L, 0xFFFFBE0BL, 0xFF00F5D4L, 0xFFFFFFFFL, 0xFFFFBE0BL),
                fontStyle = FrameFontStyle.COMIC_IMPACT,
                defaultLayoutId = "grid_2x2"
            ),
            BoothFrameTemplate(
                id = "pack31_pastel_cloud",
                name = "Pastel Dream Cloud",
                category = FrameCategory.CARTOON,
                titleText = "DREAMY CLOUD",
                subtitleText = "Sweet Kawaii Vibes",
                badgeText = "KAWAII 3.1",
                pattern = FrameBackgroundPattern.CHIBI_CLOUDS,
                borderStyle = FrameBorderStyle.KAWAII_BUBBLE,
                ornaments = listOf(FrameOrnament.CHIBI_CLOUD, FrameOrnament.KAWAII_SPARKLE),
                palette = FramePalette(0xFFFFE5ECL, 0xFFFFF0F3L, 0xFFFF5C77L, 0xFFFF8FA3L, 0xFF590D22L, 0xFFFFD166L),
                fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
                defaultLayoutId = "strip_4_v"
            ),
            BoothFrameTemplate(
                id = "pack31_rose_velvet_wed",
                name = "Rose Velvet Wedding",
                category = FrameCategory.WEDDING,
                titleText = "ETERNAL VOWS",
                subtitleText = "Velvet Rose Collection",
                badgeText = "LUXURY",
                pattern = FrameBackgroundPattern.SILK_GRADIENT,
                borderStyle = FrameBorderStyle.PEARL_BEADED,
                ornaments = listOf(FrameOrnament.ROSES, FrameOrnament.PEARLS),
                palette = FramePalette(0xFF4A0A1BL, 0xFF9E1946L, 0xFFF5B749L, 0xFFFFE5ECL, 0xFFFFFFFFL, 0xFFFFCCD5L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "arch_triptych"
            ),
            BoothFrameTemplate(
                id = "pack31_hologram_pop",
                name = "Hologram Disco Pop",
                category = FrameCategory.FESTIVAL,
                titleText = "DISCO FEVER",
                subtitleText = "Mirrorball Studio",
                badgeText = "FESTIVAL",
                pattern = FrameBackgroundPattern.MAGAZINE_GLOSS,
                borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
                ornaments = listOf(FrameOrnament.VINYL_DISC, FrameOrnament.STARS),
                palette = FramePalette(0xFF1A1033L, 0xFF5A189AL, 0xFF4CC9F0L, 0xFFF72585L, 0xFFFFFFFFL, 0xFFFEE440L),
                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = "magazine_cover"
            ),
            BoothFrameTemplate(
                id = "pack31_starlight_zodiac",
                name = "Celestial Zodiac Halo",
                category = FrameCategory.ZODIAC_12,
                titleText = "CELESTIAL LUCK",
                subtitleText = "Golden Starlight Edition",
                badgeText = "ZODIAC VIP",
                pattern = FrameBackgroundPattern.ZODIAC_MEDALLION,
                borderStyle = FrameBorderStyle.ZODIAC_SEAL,
                ornaments = listOf(FrameOrnament.ZODIAC_CREST, FrameOrnament.STARS),
                palette = FramePalette(0xFF1C1330L, 0xFF3C096CL, 0xFFF5B749L, 0xFFFFD166L, 0xFFFFFFFFL, 0xFFF5B749L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "festival_poster"
            )
        ),
        layouts = listOf(
            CollageLayoutTemplate(
                id = "cinema_duo_h",
                name = "Cinema Wide Duo",
                nameVi = "Cinema Đôi 16:9",
                aspectRatioW = 16f,
                aspectRatioH = 9f,
                slots = listOf(
                    LayoutSlot(0, 0.05f, 0.17f, 0.43f, 0.65f),
                    LayoutSlot(1, 0.52f, 0.17f, 0.43f, 0.65f)
                )
            ),
            CollageLayoutTemplate(
                id = "diamond_trio",
                name = "Diamond Trio Fan",
                nameVi = "Tam Giác Nghệ Thuật",
                aspectRatioW = 3f,
                aspectRatioH = 4f,
                slots = listOf(
                    LayoutSlot(0, 0.16f, 0.13f, 0.68f, 0.36f, shapeType = SlotShapeType.ARCH),
                    LayoutSlot(1, 0.08f, 0.52f, 0.39f, 0.32f, rotationDeg = -3f),
                    LayoutSlot(2, 0.53f, 0.52f, 0.39f, 0.32f, rotationDeg = 3f)
                )
            ),
            CollageLayoutTemplate(
                id = "grid_4x2",
                name = "4×2 Grand Family Grid",
                nameVi = "Lưới 8 Ô Đại Gia Đình",
                aspectRatioW = 4f,
                aspectRatioH = 3f,
                slots = (0 until 8).map { idx ->
                    val row = idx / 4
                    val col = idx % 4
                    LayoutSlot(
                        index = idx,
                        leftFrac = 0.05f + col * 0.23f,
                        topFrac = 0.16f + row * 0.35f,
                        widthFrac = 0.21f,
                        heightFrac = 0.31f
                    )
                }
            )
        ),
        stickers = listOf(
            StickerAsset("p31_st_1", "VIP Gala 2026", StickerCategory.TEXT_EN, StickerGraphicType.CALLOUT_BADGE_EN, 0xFFF5B749, 0xFF141414, 0xFFFFFFFF, "GALA 26"),
            StickerAsset("p31_st_2", "Chất Lừ!", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFFF72585, 0xFFFFFFFF, 0xFF00F5D4, "CHẤT LỪ!"),
            StickerAsset("p31_st_3", "Xịn Xò", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFF3FE0A8, 0xFF0E0D14, 0xFFFFFFFF, "XỊN XÒ"),
            StickerAsset("p31_st_4", "Hào Quang", StickerCategory.STARS, StickerGraphicType.STAR_SPARKLE, 0xFFFFE066, 0xFF00F5D4, 0xFFFFFFFF),
            StickerAsset("p31_st_5", "Chrome Heart", StickerCategory.HEARTS, StickerGraphicType.HEART_WINGED, 0xFF4CC9F0, 0xFFE5E5E5, 0xFFF72585),
            StickerAsset("p31_st_6", "Kính Y2K Neon", StickerCategory.GLASSES, StickerGraphicType.GLASSES_CYBER, 0xFFF72585, 0xFF00F5D4, 0xFFFFFFFF, isFaceAccessory = true),
            StickerAsset("p31_st_7", "Vương Miện Gala", StickerCategory.CROWNS, StickerGraphicType.CROWN_ROYAL, 0xFFF5B749, 0xFF9E1946, 0xFFFFFFFF, isFaceAccessory = true),
            StickerAsset("p31_st_8", "Nơ Champagne", StickerCategory.RIBBONS, StickerGraphicType.RIBBON_BOW, 0xFFF3C6A5, 0xFFFFF8E7, 0xFFF5B749),
            StickerAsset("p31_st_9", "Pháo Bông Gala", StickerCategory.BALLOONS, StickerGraphicType.CONFETTI_BURST, 0xFFF5B749, 0xFFF72585, 0xFF00F5D4),
            StickerAsset("p31_st_10", "Bánh Kem Gala", StickerCategory.CAKES, StickerGraphicType.CAKE_TIER, 0xFFFFE5EC, 0xFFF5B749, 0xFFFF5C77),
            StickerAsset("p31_st_11", "Main Vibe", StickerCategory.TEXT_EN, StickerGraphicType.CALLOUT_BADGE_EN, 0xFF7209B7, 0xFFFFFFFF, 0xFFFEE440, "MAIN VIBE"),
            StickerAsset("p31_st_12", "Tỏa Sáng", StickerCategory.MEME, StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFFFF3B0, 0xFF141414, 0xFFF72585, "SHINE!")
        ),
        filters = listOf(
            PhotoFilterPreset("velvet_rose", "Velvet Rose", "Pack 3.1", saturation = 1.06f, contrast = 1.04f, warmth = 0.12f, tintHex = 0xFFFF8FA3L, tintAlpha = 0.13f),
            PhotoFilterPreset("cyber_mint", "Cyber Mint", "Pack 3.1", saturation = 1.24f, contrast = 1.15f, warmth = -0.14f, tintHex = 0xFF00F5D4L, tintAlpha = 0.12f),
            PhotoFilterPreset("champagne_gold", "Champagne Gold", "Pack 3.1", saturation = 1.10f, contrast = 1.06f, brightness = 0.04f, warmth = 0.22f, tintHex = 0xFFF5B749L, tintAlpha = 0.11f),
            PhotoFilterPreset("tokyo_night", "Tokyo Night", "Pack 3.1", saturation = 1.22f, contrast = 1.18f, brightness = -0.03f, tintHex = 0xFF3A0CA3L, tintAlpha = 0.16f)
        )
    )

    private fun buildTetKyYeuPack(): StudioResourcePack = StudioResourcePack(
        packId = "pack_3_2_tet_kyyeu",
        packVersion = "3.2",
        title = "Tết & Kỷ Yếu Expansion Pack",
        releaseNotes = "Thêm 8 khung Tết & Kỷ Yếu, 2 bố cục (4 Vòm Hoàng Gia, 3 Polaroid Xòe Quạt), 12 sticker & 4 bộ lọc.",
        frames = listOf(
            BoothFrameTemplate(
                id = "pack32_tet_lixi",
                name = "Lì Xì Tài Lộc 2026",
                category = FrameCategory.FESTIVAL,
                titleText = "CHÚC MỪNG NĂM MỚI",
                subtitleText = "An Khang • Thịnh Vượng",
                badgeText = "TẾT 2026",
                pattern = FrameBackgroundPattern.RED_ENVELOPE_GOLD,
                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(FrameOrnament.PEACH_BLOSSOM, FrameOrnament.LANTERN),
                palette = FramePalette(0xFFB3001BL, 0xFFD90429L, 0xFFFFCA3AL, 0xFFF5B749L, 0xFFFFF8E7L, 0xFFFFD166L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "arch_quad_royal"
            ),
            BoothFrameTemplate(
                id = "pack32_xuan_maidao",
                name = "Xuân Mai Đào Rực Rỡ",
                category = FrameCategory.FESTIVAL,
                titleText = "XUÂN SUM VẦY",
                subtitleText = "Hoa Mai & Hoa Đào",
                badgeText = "SPRING FEST",
                pattern = FrameBackgroundPattern.IMPERIAL_LATTICE,
                borderStyle = FrameBorderStyle.FESTIVAL_BANNER,
                ornaments = listOf(FrameOrnament.PEACH_BLOSSOM, FrameOrnament.GOLD_FLAKES),
                palette = FramePalette(0xFF9E1946L, 0xFFD90429L, 0xFFFFE169L, 0xFFF5B749L, 0xFFFFFFFFL, 0xFFFFB7C5L),
                fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
                defaultLayoutId = "grid_2x2"
            ),
            BoothFrameTemplate(
                id = "pack32_kyyeu_thanhxuan",
                name = "Kỷ Yếu Thanh Xuân",
                category = FrameCategory.EDUCATION,
                titleText = "THANH XUÂN RỰC RỠ",
                subtitleText = "Class Yearbook Memories",
                badgeText = "KỶ YẾU 3.2",
                pattern = FrameBackgroundPattern.NOTEBOOK_LINED,
                borderStyle = FrameBorderStyle.DIPLOMA_CREST,
                ornaments = listOf(FrameOrnament.PHOENIX_FLOWER, FrameOrnament.GRAD_CAP),
                palette = FramePalette(0xFF1D3557L, 0xFF457B9DL, 0xFFE63946L, 0xFFF5B749L, 0xFFFFFFFFL, 0xFFFFB703L),
                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = "polaroid_trio_fan"
            ),
            BoothFrameTemplate(
                id = "pack32_phuong_do_ha",
                name = "Mùa Hè Hoa Phượng",
                category = FrameCategory.EDUCATION,
                titleText = "SUMMER REUNION",
                subtitleText = "Lưu Bút Ngày Ra Trường",
                badgeText = "ALUMNI",
                pattern = FrameBackgroundPattern.CHALKBOARD_SLATE,
                borderStyle = FrameBorderStyle.CHALK_DOUBLE,
                ornaments = listOf(FrameOrnament.PHOENIX_FLOWER, FrameOrnament.BOOKS),
                palette = FramePalette(0xFF1B4332L, 0xFF2D6A4FL, 0xFFFF595EL, 0xFFFFD166L, 0xFFFFFFFFL, 0xFFFF595EL),
                fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
                defaultLayoutId = "yearbook_4"
            ),
            BoothFrameTemplate(
                id = "pack32_trung_thu_hoi_an",
                name = "Đèn Lồng Hội An",
                category = FrameCategory.FESTIVAL,
                titleText = "ĐÊM HỘI TRĂNG RẰM",
                subtitleText = "Mid-Autumn Lantern Glow",
                badgeText = "TRUNG THU",
                pattern = FrameBackgroundPattern.LANTERN_GLOW,
                borderStyle = FrameBorderStyle.FESTIVAL_BANNER,
                ornaments = listOf(FrameOrnament.LANTERN, FrameOrnament.LOTUS_MOON),
                palette = FramePalette(0xFF1A1423L, 0xFF3D314AL, 0xFFFF9F1CL, 0xFFF5B749L, 0xFFFFF8E7L, 0xFFFFCA3AL),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "festival_poster"
            ),
            BoothFrameTemplate(
                id = "pack32_sen_viet",
                name = "Hương Sen Truyền Thống",
                category = FrameCategory.ARTISTIC,
                titleText = "LOTUS HERITAGE",
                subtitleText = "Nét Đẹp Á Đông",
                badgeText = "HERITAGE",
                pattern = FrameBackgroundPattern.BOTANICAL_VINE,
                borderStyle = FrameBorderStyle.SCALLOPED_LACE,
                ornaments = listOf(FrameOrnament.LOTUS_MOON, FrameOrnament.LEAVES),
                palette = FramePalette(0xFFFFF8F0L, 0xFFFFE5ECL, 0xFF9E1946L, 0xFFD90429L, 0xFF4A0A1BL, 0xFFFF70A6L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "arch_quad_royal"
            ),
            BoothFrameTemplate(
                id = "pack32_tet_zodiac_vip",
                name = "Thập Nhị Địa Chi Kim",
                category = FrameCategory.ZODIAC_12,
                titleText = "PHÚC LỘC THỌ",
                subtitleText = "12 Con Giáp Hoàng Kim",
                badgeText = "ROYAL ZODIAC",
                pattern = FrameBackgroundPattern.ZODIAC_MEDALLION,
                borderStyle = FrameBorderStyle.ZODIAC_SEAL,
                ornaments = listOf(FrameOrnament.ZODIAC_CREST, FrameOrnament.LANTERN),
                palette = FramePalette(0xFF7F0000L, 0xFFB3001BL, 0xFFF5B749L, 0xFFFFE169L, 0xFFFFFFFFL, 0xFFF5B749L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "grid_2x2"
            ),
            BoothFrameTemplate(
                id = "pack32_cuoi_truyen_thong",
                name = "Vu Quy Song Hỷ",
                category = FrameCategory.WEDDING,
                titleText = "TRĂM NĂM HẠNH PHÚC",
                subtitleText = "Lễ Vu Quy & Thành Hôn",
                badgeText = "SONG HỶ",
                pattern = FrameBackgroundPattern.RED_ENVELOPE_GOLD,
                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(FrameOrnament.WEDDING_RINGS, FrameOrnament.LOTUS_MOON),
                palette = FramePalette(0xFF9E1946L, 0xFFD90429L, 0xFFF5B749L, 0xFFFFD166L, 0xFFFFF8E7L, 0xFFF5B749L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "arch_quad_royal"
            )
        ),
        layouts = listOf(
            CollageLayoutTemplate(
                id = "arch_quad_royal",
                name = "Royal 4-Arch Frame",
                nameVi = "4 Vòm Hoàng Gia",
                aspectRatioW = 2f,
                aspectRatioH = 3f,
                slots = listOf(
                    LayoutSlot(0, 0.08f, 0.14f, 0.40f, 0.33f, shapeType = SlotShapeType.ARCH),
                    LayoutSlot(1, 0.52f, 0.14f, 0.40f, 0.33f, shapeType = SlotShapeType.ARCH),
                    LayoutSlot(2, 0.08f, 0.50f, 0.40f, 0.33f, shapeType = SlotShapeType.ARCH),
                    LayoutSlot(3, 0.52f, 0.50f, 0.40f, 0.33f, shapeType = SlotShapeType.ARCH)
                )
            ),
            CollageLayoutTemplate(
                id = "polaroid_trio_fan",
                name = "Polaroid Trio Fan",
                nameVi = "3 Polaroid Xòe Quạt",
                aspectRatioW = 3f,
                aspectRatioH = 4f,
                slots = listOf(
                    LayoutSlot(0, 0.08f, 0.14f, 0.56f, 0.25f, rotationDeg = -4.5f),
                    LayoutSlot(1, 0.34f, 0.38f, 0.56f, 0.25f, rotationDeg = 4.0f),
                    LayoutSlot(2, 0.12f, 0.62f, 0.56f, 0.25f, rotationDeg = -2.5f)
                )
            )
        ),
        stickers = listOf(
            StickerAsset("p32_st_1", "Chúc Mừng Năm Mới", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFFD90429, 0xFFFFD166, 0xFFFFFFFF, "NĂM MỚI"),
            StickerAsset("p32_st_2", "Phát Tài Phát Lộc", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFFF5B749, 0xFF9E1946, 0xFFFFFFFF, "PHÁT TÀI"),
            StickerAsset("p32_st_3", "Vạn Sự Như Ý", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFFB3001B, 0xFFFFFFFF, 0xFFF5B749, "NHƯ Ý"),
            StickerAsset("p32_st_4", "Song Hỷ", StickerCategory.EVENT, StickerGraphicType.EVENT_RINGS, 0xFFD90429, 0xFFF5B749, 0xFFFFFFFF),
            StickerAsset("p32_st_5", "Hoa Đào Tết", StickerCategory.FLOWERS, StickerGraphicType.FLOWER_SAKURA, 0xFFFF6B8B, 0xFFD90429, 0xFFFFE169),
            StickerAsset("p32_st_6", "Hoa Mai Vàng", StickerCategory.FLOWERS, StickerGraphicType.FLOWER_SUNFLOWER, 0xFFFFCA3A, 0xFFFF9F1C, 0xFF2D6A4F),
            StickerAsset("p32_st_7", "Mãi Thanh Xuân", StickerCategory.SCHOOL, StickerGraphicType.CALLOUT_BADGE_VI, 0xFF1D3557, 0xFFFFFFFF, 0xFFFFD166, "THANH XUÂN"),
            StickerAsset("p32_st_8", "Bạn Thân Ơi", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFF2A9D8F, 0xFFFFFFFF, 0xFFFFE599, "BẠN THÂN"),
            StickerAsset("p32_st_9", "Lồng Đèn Đỏ", StickerCategory.EVENT, StickerGraphicType.EVENT_LANTERN, 0xFFD90429, 0xFFFFCA3A, 0xFFFFFFFF),
            StickerAsset("p32_st_10", "Bằng Cử Nhân", StickerCategory.SCHOOL, StickerGraphicType.SCHOOL_DIPLOMA, 0xFFFFF8E7, 0xFF9E1946, 0xFFF5B749),
            StickerAsset("p32_st_11", "Mũ Tốt Nghiệp Vàng", StickerCategory.PARTY_HATS, StickerGraphicType.HAT_GRAD, 0xFF1D3557, 0xFFF5B749, 0xFFFFFFFF, isFaceAccessory = true),
            StickerAsset("p32_st_12", "Sen Hồng Việt", StickerCategory.FLOWERS, StickerGraphicType.FLOWER_LOTUS, 0xFFFF70A6, 0xFF52B788, 0xFFFFD166)
        ),
        filters = listOf(
            PhotoFilterPreset("tet_crimson", "Tết Crimson Glow", "Pack 3.2", saturation = 1.15f, contrast = 1.08f, warmth = 0.20f, tintHex = 0xFFD90429L, tintAlpha = 0.10f),
            PhotoFilterPreset("spring_peach", "Xuân Đào Pastel", "Pack 3.2", saturation = 1.04f, contrast = 0.96f, brightness = 0.06f, tintHex = 0xFFFFB7C5L, tintAlpha = 0.14f),
            PhotoFilterPreset("campus_film", "Kỷ Yếu Film 90s", "Pack 3.2", saturation = 0.92f, contrast = 1.06f, warmth = 0.16f, fadeShadow = 0.09f, tintHex = 0xFF457B9DL, tintAlpha = 0.08f),
            PhotoFilterPreset("sunset_velvet", "Hoàng Hôn Phượng Vĩ", "Pack 3.2", saturation = 1.18f, contrast = 1.10f, warmth = 0.28f, tintHex = 0xFFFF7B00L, tintAlpha = 0.13f)
        )
    )

    private fun buildEditorialMinimalPack(): StudioResourcePack = StudioResourcePack(
        packId = "pack_3_3_pro_editorial",
        packVersion = "3.3",
        title = "Editorial & Minimalist Studio Pack",
        releaseNotes = "Thêm 6 khung Tạp chí & Tối giản, 2 bố cục mới (Editorial 4 Ô, Cặp Tròn), 8 sticker & 4 filter Film/B&W.",
        frames = listOf(
            BoothFrameTemplate(
                id = "pack33_vogue_noir",
                name = "Vogue Noir Issue",
                category = FrameCategory.ARTISTIC,
                titleText = "STUDIO ISSUE NO. 9",
                subtitleText = "Monochrome Portrait Series",
                badgeText = "EDITORIAL",
                pattern = FrameBackgroundPattern.MAGAZINE_GLOSS,
                borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
                ornaments = listOf(FrameOrnament.BARCODE, FrameOrnament.CAMERA_ICON),
                palette = FramePalette(0xFF0E0D14L, 0xFF1F1E28L, 0xFFFFFFFFL, 0xFFE5E5E5L, 0xFFFFFFFFL, 0xFFF5B749L),
                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = "editorial_quad_asym"
            ),
            BoothFrameTemplate(
                id = "pack33_nordic_linen",
                name = "Nordic Warm Linen",
                category = FrameCategory.WEDDING,
                titleText = "SIMPLICITY & LOVE",
                subtitleText = "Minimalist Cream Edition",
                badgeText = "NORDIC",
                pattern = FrameBackgroundPattern.POLAROID_CREAM,
                borderStyle = FrameBorderStyle.POLAROID_CLASSIC,
                ornaments = listOf(FrameOrnament.LEAVES, FrameOrnament.HEARTS),
                palette = FramePalette(0xFFFAF6F0L, 0xFFEDE4D8L, 0xFF6B705CL, 0xFFDDBEA9L, 0xFF2B2D42L, 0xFF6B705CL),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "circle_duo_badge"
            ),
            BoothFrameTemplate(
                id = "pack33_bauhaus_pop",
                name = "Bauhaus Primary Pop",
                category = FrameCategory.ARTISTIC,
                titleText = "BAUHAUS EXHIBITION",
                subtitleText = "Modern Graphic Grid",
                badgeText = "ART 3.3",
                pattern = FrameBackgroundPattern.NEWSPRINT_PAPER,
                borderStyle = FrameBorderStyle.STITCHED_SCRAPBOOK,
                ornaments = listOf(FrameOrnament.STARS, FrameOrnament.WASHI_TAPE),
                palette = FramePalette(0xFFF4F1DEL, 0xFFE07A5FL, 0xFF3D405BL, 0xFFE07A5FL, 0xFF1D1E2CL, 0xFFF2CC8FL),
                fontStyle = FrameFontStyle.MONO_TECH,
                defaultLayoutId = "editorial_quad_asym"
            ),
            BoothFrameTemplate(
                id = "pack33_sweet_minimal_bday",
                name = "Minimalist Cake Club",
                category = FrameCategory.BIRTHDAY,
                titleText = "HAPPY BIRTHDAY",
                subtitleText = "Korean Aesthetic Studio",
                badgeText = "K-BOOTH",
                pattern = FrameBackgroundPattern.KAWAII_POLKA,
                borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
                ornaments = listOf(FrameOrnament.RIBBON_BOW, FrameOrnament.CANDLES),
                palette = FramePalette(0xFFFFF5F7L, 0xFFFFE3E8L, 0xFFE63946L, 0xFFFF8FA3L, 0xFF3D2B1FL, 0xFFE63946L),
                fontStyle = FrameFontStyle.ROMANTIC_SERIF,
                defaultLayoutId = "strip_4_v"
            ),
            BoothFrameTemplate(
                id = "pack33_film_contact",
                name = "35mm Contact Sheet",
                category = FrameCategory.ARTISTIC,
                titleText = "KODAK CONTACT SHEET",
                subtitleText = "ISO 400 • Frame Series",
                badgeText = "35MM PRO",
                pattern = FrameBackgroundPattern.FILM_SPROCKETS,
                borderStyle = FrameBorderStyle.FILM_PERFORATED,
                ornaments = listOf(FrameOrnament.CAMERA_ICON, FrameOrnament.BARCODE),
                palette = FramePalette(0xFF161616L, 0xFF262626L, 0xFFFFB703L, 0xFFFFB703L, 0xFFFFFFFFL, 0xFFFFB703L),
                fontStyle = FrameFontStyle.MONO_TECH,
                defaultLayoutId = "film_strip_4"
            ),
            BoothFrameTemplate(
                id = "pack33_comics_mono",
                name = "Manga Ink Splash",
                category = FrameCategory.CARTOON,
                titleText = "CHAPTER 2026",
                subtitleText = "Tokyo Ink Edition",
                badgeText = "MANGA 3.3",
                pattern = FrameBackgroundPattern.COMIC_HALFTONE,
                borderStyle = FrameBorderStyle.MANGA_PANEL,
                ornaments = listOf(FrameOrnament.SPEECH_BUBBLE, FrameOrnament.STARS),
                palette = FramePalette(0xFFFFFFFFL, 0xFFE5E5E5L, 0xFFE63946L, 0xFF141414L, 0xFF141414L, 0xFFE63946L),
                fontStyle = FrameFontStyle.COMIC_IMPACT,
                defaultLayoutId = "editorial_quad_asym"
            )
        ),
        layouts = listOf(
            CollageLayoutTemplate(
                id = "editorial_quad_asym",
                name = "Editorial 4-Asymmetric",
                nameVi = "Editorial 4 Ô Tạp Chí",
                aspectRatioW = 3f,
                aspectRatioH = 4f,
                slots = listOf(
                    LayoutSlot(0, 0.07f, 0.14f, 0.52f, 0.42f),
                    LayoutSlot(1, 0.62f, 0.14f, 0.31f, 0.25f),
                    LayoutSlot(2, 0.62f, 0.42f, 0.31f, 0.42f),
                    LayoutSlot(3, 0.07f, 0.59f, 0.52f, 0.25f)
                )
            ),
            CollageLayoutTemplate(
                id = "circle_duo_badge",
                name = "Circle Duo Emblem",
                nameVi = "Cặp Tròn Huy Hiệu",
                aspectRatioW = 3f,
                aspectRatioH = 4f,
                slots = listOf(
                    LayoutSlot(0, 0.18f, 0.14f, 0.64f, 0.34f, shapeType = SlotShapeType.CIRCLE),
                    LayoutSlot(1, 0.18f, 0.51f, 0.64f, 0.34f, shapeType = SlotShapeType.CIRCLE)
                )
            )
        ),
        stickers = listOf(
            StickerAsset("p33_st_1", "COVER STAR", StickerCategory.TEXT_EN, StickerGraphicType.CALLOUT_BADGE_EN, 0xFF141414, 0xFFFFFFFF, 0xFFF5B749, "COVER STAR"),
            StickerAsset("p33_st_2", "LIMITED EDIT", StickerCategory.TEXT_EN, StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFFFFFF, 0xFF141414, 0xFFE63946, "LIMITED"),
            StickerAsset("p33_st_3", "Clapper Editorial", StickerCategory.EVENT, StickerGraphicType.EVENT_CLAPPERBOARD, 0xFF141414, 0xFFFFFFFF, 0xFFE63946),
            StickerAsset("p33_st_4", "Nơ Đen Tối Giản", StickerCategory.RIBBONS, StickerGraphicType.RIBBON_BOW, 0xFF1F1E28, 0xFF3A3A48, 0xFFFFFFFF),
            StickerAsset("p33_st_5", "Sao Bạc", StickerCategory.STARS, StickerGraphicType.STAR_GOLD, 0xFFE5E5E5, 0xFFFFFFFF, 0xFF4CC9F0),
            StickerAsset("p33_st_6", "Kính Editorial", StickerCategory.GLASSES, StickerGraphicType.GLASSES_SUN, 0xFF141414, 0xFFF5B749, 0xFFFFFFFF, isFaceAccessory = true),
            StickerAsset("p33_st_7", "Vibe Nghệ Thuật", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFF2B2D42, 0xFFFFFFFF, 0xFFF5B749, "NGHỆ QUÁ!"),
            StickerAsset("p33_st_8", "Khoảnh Khắc", StickerCategory.TEXT_VI, StickerGraphicType.CALLOUT_BADGE_VI, 0xFF6B705C, 0xFFFFF8F0, 0xFFDDBEA9, "KHOẢNH KHẮC")
        ),
        filters = listOf(
            PhotoFilterPreset("vogue_bw", "Vogue Editorial B&W", "Pack 3.3", saturation = 0f, contrast = 1.32f, brightness = 0.03f, isMonochrome = true),
            PhotoFilterPreset("nordic_clean", "Nordic Cream Clean", "Pack 3.3", saturation = 0.88f, contrast = 0.94f, brightness = 0.07f, warmth = 0.06f, tintHex = 0xFFFAF6F0L, tintAlpha = 0.12f),
            PhotoFilterPreset("studio_warmth", "Studio Soft Warm", "Pack 3.3", saturation = 1.05f, contrast = 1.02f, brightness = 0.03f, warmth = 0.18f),
            PhotoFilterPreset("silver_halide", "Silver Halide Grain", "Pack 3.3", saturation = 0.15f, contrast = 1.18f, fadeShadow = 0.08f)
        )
    )
}
