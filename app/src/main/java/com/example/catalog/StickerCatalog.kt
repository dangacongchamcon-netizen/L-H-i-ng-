package com.example.catalog

import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.domain.model.StickerGraphicType

object StickerCatalog {

    private data class Seed(
        val name: String,
        val graphic: StickerGraphicType,
        val p: Long,
        val s: Long,
        val a: Long,
        val text: String? = null,
        val faceProp: Boolean = false
    )

    private fun buildGroup(
        prefix: String,
        category: StickerCategory,
        seeds: List<Seed>
    ): List<StickerAsset> = seeds.mapIndexed { idx, seed ->
        StickerAsset(
            id = "${prefix}_${idx + 1}",
            name = seed.name,
            category = category,
            graphicType = seed.graphic,
            primaryHex = seed.p,
            secondaryHex = seed.s,
            accentHex = seed.a,
            labelText = seed.text,
            isFaceAccessory = seed.faceProp
        )
    }

    val allStickers: List<StickerAsset> by lazy {
        buildList {
            // 1. Trái tim (18)
            addAll(buildGroup("heart", StickerCategory.HEARTS, listOf(
                Seed("Crimson Heart", StickerGraphicType.HEART_CLASSIC, 0xFFE63946, 0xFFFFB3C1, 0xFFFFFFFF),
                Seed("Blush Heart", StickerGraphicType.HEART_CLASSIC, 0xFFFF758F, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Gold Foil Heart", StickerGraphicType.HEART_CLASSIC, 0xFFF5B749, 0xFFFFE599, 0xFFFFFFFF),
                Seed("Neon Pink Heart", StickerGraphicType.HEART_CLASSIC, 0xFFFF0A78, 0xFFFF85B3, 0xFFFFFFFF),
                Seed("Mint Pastel Heart", StickerGraphicType.HEART_CLASSIC, 0xFF3FE0A8, 0xFFB8F2E6, 0xFFFFFFFF),
                Seed("Sky Blue Heart", StickerGraphicType.HEART_CLASSIC, 0xFF4CC9F0, 0xFFCAF0F8, 0xFFFFFFFF),
                Seed("Lavender Heart", StickerGraphicType.HEART_CLASSIC, 0xFFB5179E, 0xFFE0AAFF, 0xFFFFFFFF),
                Seed("Dual Twin Hearts", StickerGraphicType.HEART_DUAL, 0xFFFF4D6D, 0xFFFF8FA3, 0xFFFFF0F3),
                Seed("Bride & Groom Hearts", StickerGraphicType.HEART_DUAL, 0xFFF5B749, 0xFFFF5C77, 0xFFFFFFFF),
                Seed("Sunset Twin Hearts", StickerGraphicType.HEART_DUAL, 0xFFFF7B00, 0xFFFFB700, 0xFFFFFFFF),
                Seed("Cyan Pop Hearts", StickerGraphicType.HEART_DUAL, 0xFF00BBF9, 0xFFF15BB5, 0xFFFFFFFF),
                Seed("Ruby Twin Hearts", StickerGraphicType.HEART_DUAL, 0xFFD90429, 0xFFEF233C, 0xFFFFD166),
                Seed("Angel Wing Heart", StickerGraphicType.HEART_WINGED, 0xFFFF5C77, 0xFFFFFFFF, 0xFFF5B749),
                Seed("Golden Wing Heart", StickerGraphicType.HEART_WINGED, 0xFFF5B749, 0xFFFFF3B0, 0xFFFFFFFF),
                Seed("Cupid Wing Heart", StickerGraphicType.HEART_WINGED, 0xFFFF85A1, 0xFFFFF0F5, 0xFFFFD166),
                Seed("Pixel Red Heart", StickerGraphicType.HEART_CLASSIC, 0xFFD00000, 0xFFFFBA08, 0xFFFFFFFF),
                Seed("Velvet Rose Heart", StickerGraphicType.HEART_DUAL, 0xFF9E1946, 0xFFF26A8D, 0xFFFFE5EC),
                Seed("Crystal Ice Heart", StickerGraphicType.HEART_WINGED, 0xFF48CAE4, 0xFFE0FBFC, 0xFFFFFFFF)
            )))

            // 2. Hoa lá (18)
            addAll(buildGroup("flower", StickerCategory.FLOWERS, listOf(
                Seed("Velvet Red Rose", StickerGraphicType.FLOWER_ROSE, 0xFFD90429, 0xFF2D6A4F, 0xFFFFB3C1),
                Seed("Champagne Rose", StickerGraphicType.FLOWER_ROSE, 0xFFF3C6A5, 0xFF52796F, 0xFFFFF1E6),
                Seed("Blush Pink Rose", StickerGraphicType.FLOWER_ROSE, 0xFFFF758F, 0xFF40916C, 0xFFFFE5EC),
                Seed("White Bridal Rose", StickerGraphicType.FLOWER_ROSE, 0xFFF8F9FA, 0xFF52B788, 0xFFF5B749),
                Seed("Sakura Blossom", StickerGraphicType.FLOWER_SAKURA, 0xFFFFB7C5, 0xFFFF4D6D, 0xFFFFF0F3),
                Seed("Đào Tết Blossom", StickerGraphicType.FLOWER_SAKURA, 0xFFFF6B8B, 0xFFD90429, 0xFFFFD166),
                Seed("Mai Vàng Blossom", StickerGraphicType.FLOWER_SAKURA, 0xFFFFCA3A, 0xFFFF9F1C, 0xFF2D6A4F),
                Seed("Pastel Sakura", StickerGraphicType.FLOWER_SAKURA, 0xFFFFD6E0, 0xFFFF85A1, 0xFFFFFFFF),
                Seed("Lotus Pink", StickerGraphicType.FLOWER_LOTUS, 0xFFFF70A6, 0xFF52B788, 0xFFFFD166),
                Seed("Imperial Lotus", StickerGraphicType.FLOWER_LOTUS, 0xFFF5B749, 0xFF9B2226, 0xFFFFFFFF),
                Seed("Jade Lotus", StickerGraphicType.FLOWER_LOTUS, 0xFF70D6FF, 0xFF2A9D8F, 0xFFFFFFFF),
                Seed("Golden Sunflower", StickerGraphicType.FLOWER_SUNFLOWER, 0xFFFFBE0B, 0xFF6F4518, 0xFF40916C),
                Seed("Daisy Sunshine", StickerGraphicType.FLOWER_SUNFLOWER, 0xFFFFFFFF, 0xFFFFB703, 0xFF52B788),
                Seed("Lavender Daisy", StickerGraphicType.FLOWER_SUNFLOWER, 0xFFC77DFF, 0xFFFFD166, 0xFF40916C),
                Seed("CoralHibiscus", StickerGraphicType.FLOWER_SAKURA, 0xFFFF595E, 0xFFFFCA3A, 0xFF1982C4),
                Seed("Phượng Đỏ Bloom", StickerGraphicType.FLOWER_LOTUS, 0xFFE63946, 0xFF2A9D8F, 0xFFFFB703),
                Seed("Violet Orchid", StickerGraphicType.FLOWER_ROSE, 0xFF9D4EDD, 0xFF2D6A4F, 0xFFFFD6FF),
                Seed("Mint Bouquet", StickerGraphicType.FLOWER_LOTUS, 0xFF3FE0A8, 0xFF1B4332, 0xFFFFFFFF)
            )))

            // 3. Ngôi sao & Lấp lánh (18)
            addAll(buildGroup("star", StickerCategory.STARS, listOf(
                Seed("Gold Star", StickerGraphicType.STAR_GOLD, 0xFFF5B749, 0xFFFFE169, 0xFFFFFFFF),
                Seed("Rose Gold Star", StickerGraphicType.STAR_GOLD, 0xFFE5989B, 0xFFFFB4A2, 0xFFFFFFFF),
                Seed("Electric Cyan Star", StickerGraphicType.STAR_GOLD, 0xFF00F5D4, 0xFF00BBF9, 0xFFFFFFFF),
                Seed("Ruby Hero Star", StickerGraphicType.STAR_GOLD, 0xFFFF0054, 0xFFFFBD00, 0xFFFFFFFF),
                Seed("Kawaii Sparkle", StickerGraphicType.STAR_SPARKLE, 0xFFFFE066, 0xFFFFFFFF, 0xFFFF85A1),
                Seed("Diamond Twinkle", StickerGraphicType.STAR_SPARKLE, 0xFF90E0EF, 0xFFFFFFFF, 0xFFCAF0F8),
                Seed("Magic Fairy Dust", StickerGraphicType.STAR_SPARKLE, 0xFFE0AAFF, 0xFFFFF3B0, 0xFFFFFFFF),
                Seed("Neon Sparkle Trio", StickerGraphicType.STAR_SPARKLE, 0xFFFF007F, 0xFF00F5D4, 0xFFFFBE0B),
                Seed("Shooting Star Gold", StickerGraphicType.STAR_SHOOTING, 0xFFFFBE0B, 0xFFFF5C77, 0xFFFFFFFF),
                Seed("Rainbow Comet", StickerGraphicType.STAR_SHOOTING, 0xFF00BBF9, 0xFFF15BB5, 0xFFFEE440),
                Seed("Galaxy Meteor", StickerGraphicType.STAR_SHOOTING, 0xFF9B5DE5, 0xFF00F5D4, 0xFFFFFFFF),
                Seed("Sakura Starburst", StickerGraphicType.STAR_SHOOTING, 0xFFFF758F, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Silver Foil Star", StickerGraphicType.STAR_GOLD, 0xFFE5E5E5, 0xFFA2A2A2, 0xFFFFFFFF),
                Seed("Disco Mirror Star", StickerGraphicType.STAR_SPARKLE, 0xFF4CC9F0, 0xFFF72585, 0xFFFFFFFF),
                Seed("Zodiac North Star", StickerGraphicType.STAR_SPARKLE, 0xFFF5B749, 0xFF9E1946, 0xFFFFFFFF),
                Seed("Pastel Mint Star", StickerGraphicType.STAR_GOLD, 0xFF80ED99, 0xFFC7F9CC, 0xFFFFFFFF),
                Seed("Sunset Star Trail", StickerGraphicType.STAR_SHOOTING, 0xFFFF6D00, 0xFFFF9E00, 0xFFFFE599),
                Seed("Starlight Halo", StickerGraphicType.STAR_SPARKLE, 0xFFFFD166, 0xFFEF476F, 0xFFFFFFFF)
            )))

            // 4. Mặt cười & Biểu cảm (18)
            addAll(buildGroup("smiley", StickerCategory.SMILEYS, listOf(
                Seed("Sunny Smile", StickerGraphicType.SMILEY_HAPPY, 0xFFFFD166, 0xFF2B2D42, 0xFFFF5C77),
                Seed("Blush Happy", StickerGraphicType.SMILEY_HAPPY, 0xFFFFE599, 0xFF3D2B1F, 0xFFFF758F),
                Seed("Mint Joy", StickerGraphicType.SMILEY_HAPPY, 0xFF80ED99, 0xFF1B4332, 0xFFFF85A1),
                Seed("Lilac Smile", StickerGraphicType.SMILEY_HAPPY, 0xFFE0AAFF, 0xFF240046, 0xFFFF5C77),
                Seed("Cheeky Wink", StickerGraphicType.SMILEY_WINK, 0xFFFFCA3A, 0xFF1D1E2C, 0xFFFF4D6D),
                Seed("Peach Wink", StickerGraphicType.SMILEY_WINK, 0xFFFFB5A7, 0xFF3D2B1F, 0xFFE63946),
                Seed("Neon Wink", StickerGraphicType.SMILEY_WINK, 0xFF00F5D4, 0xFF12111A, 0xFFF72585),
                Seed("Sky Wink", StickerGraphicType.SMILEY_WINK, 0xFF90E0EF, 0xFF03045E, 0xFFFF758F),
                Seed("Heart Eyes Love", StickerGraphicType.SMILEY_HEART_EYES, 0xFFFFD166, 0xFFE63946, 0xFF2B2D42),
                Seed("Rose Crush Face", StickerGraphicType.SMILEY_HEART_EYES, 0xFFFFCCD5, 0xFFFF0054, 0xFF4A0A1B),
                Seed("Gold Adore Face", StickerGraphicType.SMILEY_HEART_EYES, 0xFFF5B749, 0xFFD90429, 0xFF1D1E2C),
                Seed("Cool Shades Face", StickerGraphicType.SMILEY_COOL, 0xFFFFD166, 0xFF111016, 0xFF4CC9F0),
                Seed("Cyber Cool Face", StickerGraphicType.SMILEY_COOL, 0xFF00BBF9, 0xFF0F0E17, 0xFFF72585),
                Seed("Boss Gold Face", StickerGraphicType.SMILEY_COOL, 0xFFF5B749, 0xFF141414, 0xFFFFFFFF),
                Seed("Retro Acid Smile", StickerGraphicType.SMILEY_HAPPY, 0xFFCCFF33, 0xFF0F0F0F, 0xFFFF007F),
                Seed("Kawaii Soft Smile", StickerGraphicType.SMILEY_WINK, 0xFFFFE5EC, 0xFF590D22, 0xFFFF4D6D),
                Seed("VIP Star Eyes", StickerGraphicType.SMILEY_HEART_EYES, 0xFFFFBE0B, 0xFF8338EC, 0xFF111016),
                Seed("Midnight Cool", StickerGraphicType.SMILEY_COOL, 0xFF9B5DE5, 0xFF000000, 0xFF00F5D4)
            )))

            // 5. Mũ sinh nhật & Mũ sự kiện (18)
            addAll(buildGroup("hat", StickerCategory.PARTY_HATS, listOf(
                Seed("Polka Party Hat", StickerGraphicType.HAT_PARTY, 0xFFFF5C77, 0xFFFFD166, 0xFFFFFFFF, faceProp = true),
                Seed("Gold Sparkle Cone", StickerGraphicType.HAT_PARTY, 0xFFF5B749, 0xFF2B2D42, 0xFFFFFFFF, faceProp = true),
                Seed("Pastel Pink Cone", StickerGraphicType.HAT_PARTY, 0xFFFF8FA3, 0xFF90E0EF, 0xFFFFFFFF, faceProp = true),
                Seed("Neon Cyber Cone", StickerGraphicType.HAT_PARTY, 0xFF7209B7, 0xFF00F5D4, 0xFFF72585, faceProp = true),
                Seed("Blue Stripe Cone", StickerGraphicType.HAT_PARTY, 0xFF4361EE, 0xFFFFBE0B, 0xFFFFFFFF, faceProp = true),
                Seed("Mint Confetti Hat", StickerGraphicType.HAT_PARTY, 0xFF3FE0A8, 0xFFFF5C77, 0xFFFFFFFF, faceProp = true),
                Seed("Grad Cap Classic", StickerGraphicType.HAT_GRAD, 0xFF1D1E2C, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Grad Cap Navy", StickerGraphicType.HAT_GRAD, 0xFF1D3557, 0xFFFFD166, 0xFFFFFFFF, faceProp = true),
                Seed("Grad Cap Crimson", StickerGraphicType.HAT_GRAD, 0xFF9E1946, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Santa Classic Hat", StickerGraphicType.HAT_SANTA, 0xFFD90429, 0xFFFFFFFF, 0xFFFFD166, faceProp = true),
                Seed("Santa Emerald Hat", StickerGraphicType.HAT_SANTA, 0xFF2D6A4F, 0xFFFFFFFF, 0xFFF5B749, faceProp = true),
                Seed("Santa Pink Elf", StickerGraphicType.HAT_SANTA, 0xFFFF5C77, 0xFFFFF0F3, 0xFFFFD166, faceProp = true),
                Seed("Rainbow Birthday", StickerGraphicType.HAT_PARTY, 0xFFF15BB5, 0xFFFEE440, 0xFF00BBF9, faceProp = true),
                Seed("Tết Velvet Hat", StickerGraphicType.HAT_PARTY, 0xFFD90429, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Royal Party Cone", StickerGraphicType.HAT_PARTY, 0xFF3A0CA3, 0xFFF5B749, 0xFFFFD6FF, faceProp = true),
                Seed("Silver New Year Hat", StickerGraphicType.HAT_PARTY, 0xFF8D99AE, 0xFFEDF2F4, 0xFFF5B749, faceProp = true),
                Seed("Grad Gold Honor", StickerGraphicType.HAT_GRAD, 0xFF2B2D42, 0xFFFFBE0B, 0xFF4CC9F0, faceProp = true),
                Seed("Winter Pom Hat", StickerGraphicType.HAT_SANTA, 0xFF1982C4, 0xFFFFFFFF, 0xFFFFCA3A, faceProp = true)
            )))

            // 6. Bánh sinh nhật & Nến (18)
            addAll(buildGroup("cake", StickerCategory.CAKES, listOf(
                Seed("Strawberry Cake", StickerGraphicType.CAKE_TIER, 0xFFFF8FA3, 0xFFFFFFFF, 0xFFFFD166),
                Seed("Chocolate Tier Cake", StickerGraphicType.CAKE_TIER, 0xFF6F4518, 0xFFFFE5D9, 0xFFFF5C77),
                Seed("Gold Luxury Cake", StickerGraphicType.CAKE_TIER, 0xFFF5B749, 0xFFFFF8E7, 0xFFFF5C77),
                Seed("Mint Cream Cake", StickerGraphicType.CAKE_TIER, 0xFF80ED99, 0xFFFFFFFF, 0xFFFF758F),
                Seed("Wedding 3-Tier", StickerGraphicType.CAKE_TIER, 0xFFFFF8F0, 0xFFF5B749, 0xFFFF8FA3),
                Seed("Galaxy Neon Cake", StickerGraphicType.CAKE_TIER, 0xFF7209B7, 0xFF00F5D4, 0xFFF72585),
                Seed("Pink Cupcake", StickerGraphicType.CUPCAKE, 0xFFFF758F, 0xFFFFF0F3, 0xFFD90429),
                Seed("Matcha Cupcake", StickerGraphicType.CUPCAKE, 0xFF52B788, 0xFFFFF8E7, 0xFFFF5C77),
                Seed("Blueberry Cupcake", StickerGraphicType.CUPCAKE, 0xFF4CC9F0, 0xFFE0FBFC, 0xFFFFBE0B),
                Seed("Choco Cupcake", StickerGraphicType.CUPCAKE, 0xFF7F4F24, 0xFFFFCCD5, 0xFFFFD166),
                Seed("Sweet 18 Candle", StickerGraphicType.CANDLE_NUMBER, 0xFFFF5C77, 0xFFFFD166, 0xFFFFFFFF, text = "18"),
                Seed("Sweet 20 Candle", StickerGraphicType.CANDLE_NUMBER, 0xFFF5B749, 0xFFFF8FA3, 0xFFFFFFFF, text = "20"),
                Seed("Golden 21 Candle", StickerGraphicType.CANDLE_NUMBER, 0xFFFFBE0B, 0xFF3A0CA3, 0xFFFFFFFF, text = "21"),
                Seed("Sparkle 25 Candle", StickerGraphicType.CANDLE_NUMBER, 0xFF4CC9F0, 0xFFFFD166, 0xFFFFFFFF, text = "25"),
                Seed("Milestone 30 Candle", StickerGraphicType.CANDLE_NUMBER, 0xFF9B5DE5, 0xFFFFBE0B, 0xFFFFFFFF, text = "30"),
                Seed("Birthday 1st Candle", StickerGraphicType.CANDLE_NUMBER, 0xFF3FE0A8, 0xFFFF5C77, 0xFFFFFFFF, text = "1"),
                Seed("Lavender Cupcake", StickerGraphicType.CUPCAKE, 0xFFC77DFF, 0xFFFFF0F5, 0xFFFFD166),
                Seed("Cherry Party Cake", StickerGraphicType.CAKE_TIER, 0xFFFFCCD5, 0xFFD90429, 0xFFFFBE0B)
            )))

            // 7. Bóng bay & Pháo giấy (18)
            addAll(buildGroup("balloon", StickerCategory.BALLOONS, listOf(
                Seed("Party Trio Balloons", StickerGraphicType.BALLOON_BUNDLE, 0xFFFF5C77, 0xFFFFD166, 0xFF4CC9F0),
                Seed("Pastel Macaron Trio", StickerGraphicType.BALLOON_BUNDLE, 0xFFFFB5A7, 0xFFB8F2E6, 0xFFE0AAFF),
                Seed("Gold & Black Glam", StickerGraphicType.BALLOON_BUNDLE, 0xFFF5B749, 0xFF2B2D42, 0xFFFFFFFF),
                Seed("Neon Glow Trio", StickerGraphicType.BALLOON_BUNDLE, 0xFFF72585, 0xFF00F5D4, 0xFFFEE440),
                Seed("Wedding Pearl Trio", StickerGraphicType.BALLOON_BUNDLE, 0xFFF8F9FA, 0xFFE5989B, 0xFFF5B749),
                Seed("Ocean Blue Trio", StickerGraphicType.BALLOON_BUNDLE, 0xFF00BBF9, 0xFF90E0EF, 0xFFFFFFFF),
                Seed("Heart Balloon Red", StickerGraphicType.BALLOON_HEART, 0xFFE63946, 0xFFFFB3C1, 0xFFFFFFFF),
                Seed("Heart Balloon Rose", StickerGraphicType.BALLOON_HEART, 0xFFFF758F, 0xFFFFE5EC, 0xFFFFFFFF),
                Seed("Heart Balloon Gold", StickerGraphicType.BALLOON_HEART, 0xFFF5B749, 0xFFFFF3B0, 0xFFFFFFFF),
                Seed("Heart Balloon Lilac", StickerGraphicType.BALLOON_HEART, 0xFFC77DFF, 0xFFE0AAFF, 0xFFFFFFFF),
                Seed("Confetti Party Pop", StickerGraphicType.CONFETTI_BURST, 0xFFFF5C77, 0xFFFFD166, 0xFF4CC9F0),
                Seed("Gold Foil Confetti", StickerGraphicType.CONFETTI_BURST, 0xFFF5B749, 0xFFFFE169, 0xFFFFFFFF),
                Seed("Neon Rave Confetti", StickerGraphicType.CONFETTI_BURST, 0xFFF72585, 0xFF00F5D4, 0xFF9B5DE5),
                Seed("Sakura Petal Burst", StickerGraphicType.CONFETTI_BURST, 0xFFFF8FA3, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Hero Action Burst", StickerGraphicType.CONFETTI_BURST, 0xFFFFBE0B, 0xFF3A86FF, 0xFFFF006E),
                Seed("Christmas Confetti", StickerGraphicType.CONFETTI_BURST, 0xFFD90429, 0xFF2D6A4F, 0xFFF5B749),
                Seed("Tết Lucky Burst", StickerGraphicType.CONFETTI_BURST, 0xFFD90429, 0xFFFFCA3A, 0xFFFFFFFF),
                Seed("Mint & Coral Trio", StickerGraphicType.BALLOON_BUNDLE, 0xFF3FE0A8, 0xFFFF5C77, 0xFFFFE599)
            )))

            // 8. Ruy băng & Nơ (18)
            addAll(buildGroup("ribbon", StickerCategory.RIBBONS, listOf(
                Seed("Coquette Pink Bow", StickerGraphicType.RIBBON_BOW, 0xFFFF8FA3, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Velvet Crimson Bow", StickerGraphicType.RIBBON_BOW, 0xFFD90429, 0xFF9E1946, 0xFFFFD166),
                Seed("Silk Ivory Bow", StickerGraphicType.RIBBON_BOW, 0xFFF8F9FA, 0xFFE9ECEF, 0xFFF5B749),
                Seed("Midnight Satin Bow", StickerGraphicType.RIBBON_BOW, 0xFF2B2D42, 0xFF4A4E69, 0xFFF5B749),
                Seed("Sky Ribbon Bow", StickerGraphicType.RIBBON_BOW, 0xFF4CC9F0, 0xFFCAF0F8, 0xFFFFFFFF),
                Seed("Lavender Bow", StickerGraphicType.RIBBON_BOW, 0xFFC77DFF, 0xFFF3D5FF, 0xFFFFFFFF),
                Seed("Gold Award Ribbon", StickerGraphicType.RIBBON_BANNER, 0xFFF5B749, 0xFF3D2B00, 0xFFFFFFFF, text = "VIP"),
                Seed("Wedding Scroll", StickerGraphicType.RIBBON_BANNER, 0xFFFFF8F0, 0xFF9E1946, 0xFFF5B749, text = "LOVE"),
                Seed("Birthday Banner", StickerGraphicType.RIBBON_BANNER, 0xFFFF5C77, 0xFFFFFFFF, 0xFFFFD166, text = "PARTY"),
                Seed("Hero Banner", StickerGraphicType.RIBBON_BANNER, 0xFF3A86FF, 0xFFFFFFFF, 0xFFFFBE0B, text = "HERO"),
                Seed("Champagne Bow", StickerGraphicType.RIBBON_BOW, 0xFFE6CCB2, 0xFFEDE0D4, 0xFFF5B749),
                Seed("Mint Coquette Bow", StickerGraphicType.RIBBON_BOW, 0xFF3FE0A8, 0xFFB8F2E6, 0xFFFFFFFF),
                Seed("Gold Gala Bow", StickerGraphicType.RIBBON_BOW, 0xFFF5B749, 0xFFFFE599, 0xFFFFFFFF),
                Seed("Class Reunion Sash", StickerGraphicType.RIBBON_BANNER, 0xFF1D3557, 0xFFFFFFFF, 0xFFF5B749, text = "CLASS"),
                Seed("Festival Sash", StickerGraphicType.RIBBON_BANNER, 0xFFD90429, 0xFFFFD166, 0xFFFFFFFF, text = "TẾT"),
                Seed("Kawaii Cute Sash", StickerGraphicType.RIBBON_BANNER, 0xFFFF85A1, 0xFFFFFFFF, 0xFFFFF0F3, text = "CUTE"),
                Seed("Emerald Velvet Bow", StickerGraphicType.RIBBON_BOW, 0xFF2D6A4F, 0xFF52B788, 0xFFF5B749),
                Seed("Neon Cyber Ribbon", StickerGraphicType.RIBBON_BANNER, 0xFF7209B7, 0xFF00F5D4, 0xFFF72585, text = "Y2K")
            )))

            // 9. Vương miện (18)
            addAll(buildGroup("crown", StickerCategory.CROWNS, listOf(
                Seed("Royal Gold Crown", StickerGraphicType.CROWN_ROYAL, 0xFFF5B749, 0xFFD90429, 0xFFFFFFFF, faceProp = true),
                Seed("Birthday Queen Crown", StickerGraphicType.CROWN_ROYAL, 0xFFFF5C77, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Birthday King Crown", StickerGraphicType.CROWN_ROYAL, 0xFFFFBE0B, 0xFF3A86FF, 0xFFFFFFFF, faceProp = true),
                Seed("Emerald Monarch", StickerGraphicType.CROWN_ROYAL, 0xFF2D6A4F, 0xFFF5B749, 0xFF80ED99, faceProp = true),
                Seed("Silver Ice Crown", StickerGraphicType.CROWN_ROYAL, 0xFFDEE2E6, 0xFF4CC9F0, 0xFFFFFFFF, faceProp = true),
                Seed("Neon Prince Crown", StickerGraphicType.CROWN_ROYAL, 0xFFF72585, 0xFF00F5D4, 0xFFFFFFFF, faceProp = true),
                Seed("Bridal Pearl Tiara", StickerGraphicType.TIARA_PEARL, 0xFFFFFFFF, 0xFFF5B749, 0xFFFFCCD5, faceProp = true),
                Seed("Rose Gold Tiara", StickerGraphicType.TIARA_PEARL, 0xFFE5989B, 0xFFFFF0F3, 0xFFF5B749, faceProp = true),
                Seed("Crystal Princess", StickerGraphicType.TIARA_PEARL, 0xFF90E0EF, 0xFFFFFFFF, 0xFFE0AAFF, faceProp = true),
                Seed("Sakura Fairy Tiara", StickerGraphicType.TIARA_PEARL, 0xFFFFB7C5, 0xFFFFFFFF, 0xFFFF4D6D, faceProp = true),
                Seed("Obsidian Dark Crown", StickerGraphicType.CROWN_ROYAL, 0xFF2B2D42, 0xFFF5B749, 0xFFFF5C77, faceProp = true),
                Seed("Prom Queen Tiara", StickerGraphicType.TIARA_PEARL, 0xFFFFD166, 0xFFFFFFFF, 0xFFFF5C77, faceProp = true),
                Seed("Kawaii Mini Crown", StickerGraphicType.CROWN_ROYAL, 0xFFFF85A1, 0xFFFFE5EC, 0xFFFFD166, faceProp = true),
                Seed("Golden Laurel", StickerGraphicType.TIARA_PEARL, 0xFFF5B749, 0xFFFFF3B0, 0xFFFFFFFF, faceProp = true),
                Seed("Ruby Empress", StickerGraphicType.CROWN_ROYAL, 0xFF9E1946, 0xFFF5B749, 0xFFFFCCD5, faceProp = true),
                Seed("Lilac Dream Tiara", StickerGraphicType.TIARA_PEARL, 0xFFC77DFF, 0xFFFFFFFF, 0xFFFEE440, faceProp = true),
                Seed("Champagne Crown", StickerGraphicType.CROWN_ROYAL, 0xFFE6CCB2, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Starlight Diadem", StickerGraphicType.TIARA_PEARL, 0xFF4CC9F0, 0xFFFFBE0B, 0xFFFFFFFF, faceProp = true)
            )))

            // 10. Kính mắt & AR Face Props (18)
            addAll(buildGroup("glasses", StickerCategory.GLASSES, listOf(
                Seed("Retro Wayfarer", StickerGraphicType.GLASSES_SUN, 0xFF141414, 0xFF4CC9F0, 0xFFFFFFFF, faceProp = true),
                Seed("Gold Aviator", StickerGraphicType.GLASSES_SUN, 0xFFF5B749, 0xFF3D2B00, 0xFFFFFFFF, faceProp = true),
                Seed("White Y2K Shades", StickerGraphicType.GLASSES_SUN, 0xFFF8F9FA, 0xFFFF5C77, 0xFFFFFFFF, faceProp = true),
                Seed("Tortoise Studio", StickerGraphicType.GLASSES_SUN, 0xFF7F4F24, 0xFF2B2D42, 0xFFFFD166, faceProp = true),
                Seed("Heart Shades Red", StickerGraphicType.GLASSES_HEART, 0xFFE63946, 0xFFFF8FA3, 0xFFFFFFFF, faceProp = true),
                Seed("Heart Shades Pink", StickerGraphicType.GLASSES_HEART, 0xFFFF758F, 0xFFFFCCD5, 0xFFFFFFFF, faceProp = true),
                Seed("Heart Shades Gold", StickerGraphicType.GLASSES_HEART, 0xFFF5B749, 0xFFFFE599, 0xFFFFFFFF, faceProp = true),
                Seed("Heart Shades Lilac", StickerGraphicType.GLASSES_HEART, 0xFFC77DFF, 0xFFE0AAFF, 0xFFFFFFFF, faceProp = true),
                Seed("Cyber Visor Neon", StickerGraphicType.GLASSES_CYBER, 0xFF00F5D4, 0xFF7209B7, 0xFFF72585, faceProp = true),
                Seed("Mecha Visor Gold", StickerGraphicType.GLASSES_CYBER, 0xFFF5B749, 0xFF1B1B2F, 0xFFFF5C77, faceProp = true),
                Seed("Pixel Deal With It", StickerGraphicType.GLASSES_CYBER, 0xFF0E0D14, 0xFFFFFFFF, 0xFF00BBF9, faceProp = true),
                Seed("Hologram Visor", StickerGraphicType.GLASSES_CYBER, 0xFFF72585, 0xFF4CC9F0, 0xFFFFFFFF, faceProp = true),
                Seed("Kawaii Cat Ears", StickerGraphicType.CAT_EARS_PROP, 0xFFFF8FA3, 0xFFFFCCD5, 0xFFFFFFFF, faceProp = true),
                Seed("Mecha Cat Ears", StickerGraphicType.CAT_EARS_PROP, 0xFF4CC9F0, 0xFFF5B749, 0xFFFFFFFF, faceProp = true),
                Seed("Obsidian Cat Ears", StickerGraphicType.CAT_EARS_PROP, 0xFF2B2D42, 0xFFFF5C77, 0xFFFFFFFF, faceProp = true),
                Seed("Bunny Ear Headband", StickerGraphicType.CAT_EARS_PROP, 0xFFFFFFFF, 0xFFFF8FA3, 0xFFFFD166, faceProp = true),
                Seed("Flame Party Shades", StickerGraphicType.GLASSES_SUN, 0xFFFF595E, 0xFFFFCA3A, 0xFFFFFFFF, faceProp = true),
                Seed("Mint Pop Shades", StickerGraphicType.GLASSES_SUN, 0xFF3FE0A8, 0xFF1B4332, 0xFFFFFFFF, faceProp = true)
            )))

            // 11. Mèo, chó & thú dễ thương (18)
            addAll(buildGroup("pet", StickerCategory.CUTE_PETS, listOf(
                Seed("Calico Kitty", StickerGraphicType.PET_CAT, 0xFFFFB703, 0xFFFFFFFF, 0xFFFF758F),
                Seed("Tuxedo Cat", StickerGraphicType.PET_CAT, 0xFF2B2D42, 0xFFFFFFFF, 0xFFFF5C77),
                Seed("Sakura Kitty", StickerGraphicType.PET_CAT, 0xFFFFCCD5, 0xFFFFFFFF, 0xFFFF4D6D),
                Seed("Cream Ragdoll", StickerGraphicType.PET_CAT, 0xFFF3E5AB, 0xFF8D6E63, 0xFFFF8FA3),
                Seed("Mint Neko", StickerGraphicType.PET_CAT, 0xFFB8F2E6, 0xFFFFFFFF, 0xFF3FE0A8),
                Seed("Golden Shiba", StickerGraphicType.PET_DOG, 0xFFF4A261, 0xFFFFF3E0, 0xFF2B2D42),
                Seed("Corgi Smile", StickerGraphicType.PET_DOG, 0xFFE76F51, 0xFFFFFFFF, 0xFFFF758F),
                Seed("Poodle Cloud", StickerGraphicType.PET_DOG, 0xFFF8F9FA, 0xFFFFCCD5, 0xFF4A4E69),
                Seed("Husky Pup", StickerGraphicType.PET_DOG, 0xFF6C757D, 0xFFFFFFFF, 0xFF4CC9F0),
                Seed("Choco Dachshund", StickerGraphicType.PET_DOG, 0xFF7F4F24, 0xFFDDB892, 0xFFFF5C77),
                Seed("Snow Bunny", StickerGraphicType.PET_BUNNY, 0xFFFFFFFF, 0xFFFFB3C1, 0xFF2B2D42),
                Seed("Strawberry Bunny", StickerGraphicType.PET_BUNNY, 0xFFFFD6E0, 0xFFFF5C77, 0xFF4A0A1B),
                Seed("Mocha Lop Bunny", StickerGraphicType.PET_BUNNY, 0xFFDDB892, 0xFFFFB5A7, 0xFF3D2B1F),
                Seed("Sky Lop Bunny", StickerGraphicType.PET_BUNNY, 0xFFCAF0F8, 0xFF4CC9F0, 0xFFFFFFFF),
                Seed("Lavender Bunny", StickerGraphicType.PET_BUNNY, 0xFFE0AAFF, 0xFFFF85A1, 0xFF240046),
                Seed("Ginger Tabby", StickerGraphicType.PET_CAT, 0xFFFF7B00, 0xFFFFE599, 0xFF3D2B1F),
                Seed("Dalmatian Spot", StickerGraphicType.PET_DOG, 0xFFFFFFFF, 0xFF1D1E2C, 0xFFE63946),
                Seed("Royal Cat", StickerGraphicType.PET_CAT, 0xFF9B5DE5, 0xFFF5B749, 0xFFFFFFFF)
            )))

            // 12. Nhân vật hoạt hình nguyên bản (18)
            addAll(buildGroup("cartoon", StickerCategory.CARTOON_CHARS, listOf(
                Seed("Mecha Bot Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFF4CC9F0, 0xFFFFFFFF, 0xFFE63946),
                Seed("Gold Mecha Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFFF5B749, 0xFFFFFFFF, 0xFF3A86FF),
                Seed("Sakura Mecha Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFFFF8FA3, 0xFFFFFFFF, 0xFFFFD166),
                Seed("Cyber Mecha Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFF7209B7, 0xFF00F5D4, 0xFFF72585),
                Seed("Mint Robo Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFF3FE0A8, 0xFFFFFFFF, 0xFFFF5C77),
                Seed("Retro Bot Cat", StickerGraphicType.CARTOON_MECHA_CAT, 0xFFE76F51, 0xFFFFF3B0, 0xFF264653),
                Seed("Astro Pup Blue", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFF3A86FF, 0xFFFFFFFF, 0xFFFFBE0B),
                Seed("Astro Pup Pink", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFFFF5C77, 0xFFFFF0F3, 0xFF4CC9F0),
                Seed("Astro Pup Gold", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFFF5B749, 0xFF2B2D42, 0xFF3FE0A8),
                Seed("Astro Pup Galaxy", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFF9B5DE5, 0xFF00F5D4, 0xFFFEE440),
                Seed("Astro Pup Mint", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFF52B788, 0xFFFFFFFF, 0xFFFFD166),
                Seed("Astro Pup Sunset", StickerGraphicType.CARTOON_ASTRO_PUP, 0xFFFF7B00, 0xFFFFF8E7, 0xFFE63946),
                Seed("Chibi Star Buddy", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFFFFD166, 0xFFFF5C77, 0xFF2B2D42),
                Seed("Chibi Cloud Star", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFF90E0EF, 0xFFFFFFFF, 0xFFFF85A1),
                Seed("Chibi Berry Star", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFFFF8FA3, 0xFFFFE5EC, 0xFF4A0A1B),
                Seed("Chibi Mint Star", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFF80ED99, 0xFFFFFFFF, 0xFF1B4332),
                Seed("Chibi Magic Star", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFFE0AAFF, 0xFFFFE169, 0xFF240046),
                Seed("Chibi Hero Star", StickerGraphicType.CARTOON_CHIBI_STAR, 0xFFFF0054, 0xFFFFBD00, 0xFFFFFFFF)
            )))

            // 13. Biểu tượng bóng đá & thể thao (18)
            addAll(buildGroup("sport", StickerCategory.FOOTBALL, listOf(
                Seed("Classic Football", StickerGraphicType.SPORTS_FOOTBALL, 0xFFFFFFFF, 0xFF141414, 0xFF3FE0A8),
                Seed("Golden Ball", StickerGraphicType.SPORTS_FOOTBALL, 0xFFF5B749, 0xFF2B2D42, 0xFFFFFFFF),
                Seed("Neon Night Ball", StickerGraphicType.SPORTS_FOOTBALL, 0xFF00F5D4, 0xFF0E0D14, 0xFFF72585),
                Seed("Flame Striker Ball", StickerGraphicType.SPORTS_FOOTBALL, 0xFFFF595E, 0xFF2B2D42, 0xFFFFCA3A),
                Seed("VN Red Star Ball", StickerGraphicType.SPORTS_FOOTBALL, 0xFFDA251D, 0xFFFFFF00, 0xFFFFFFFF),
                Seed("Champion Trophy", StickerGraphicType.SPORTS_TROPHY, 0xFFF5B749, 0xFFFFE599, 0xFF3D2B00),
                Seed("Silver Cup", StickerGraphicType.SPORTS_TROPHY, 0xFFE5E5E5, 0xFFFFFFFF, 0xFF3A86FF),
                Seed("MVP Gold Cup", StickerGraphicType.SPORTS_TROPHY, 0xFFFFBE0B, 0xFF9E1946, 0xFFFFFFFF),
                Seed("Emerald League Cup", StickerGraphicType.SPORTS_TROPHY, 0xFF3FE0A8, 0xFFF5B749, 0xFF1B4332),
                Seed("Referee Whistle", StickerGraphicType.SPORTS_WHISTLE, 0xFFADB5BD, 0xFFF5B749, 0xFF2B2D42),
                Seed("Gold Coach Whistle", StickerGraphicType.SPORTS_WHISTLE, 0xFFF5B749, 0xFFD90429, 0xFFFFFFFF),
                Seed("Goal Callout", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF2D6A4F, 0xFFFFFFFF, 0xFFFFD166, text = "GOAL!"),
                Seed("Vô Địch Badge", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFDA251D, 0xFFFFFF00, 0xFFFFFFFF, text = "VÔ ĐỊCH"),
                Seed("MVP Badge", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFF5B749, 0xFF141414, 0xFFFFFFFF, text = "MVP"),
                Seed("Team #1 Badge", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF1D3557, 0xFFFFFFFF, 0xFFFFBE0B, text = "TEAM #1"),
                Seed("Fair Play Badge", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF3A86FF, 0xFFFFFFFF, 0xFF3FE0A8, text = "FAIR PLAY"),
                Seed("Cúp Vàng Cup", StickerGraphicType.SPORTS_TROPHY, 0xFFFFCA3A, 0xFFDA251D, 0xFFFFFFFF),
                Seed("Victory Ball", StickerGraphicType.SPORTS_FOOTBALL, 0xFF3A86FF, 0xFFFFFFFF, 0xFFFFBE0B)
            )))

            // 14. Biểu tượng trường học (18)
            addAll(buildGroup("school", StickerCategory.SCHOOL, listOf(
                Seed("Stack of Books", StickerGraphicType.SCHOOL_BOOK, 0xFF3A86FF, 0xFFFF5C77, 0xFFFFD166),
                Seed("Vintage Textbooks", StickerGraphicType.SCHOOL_BOOK, 0xFF2D6A4F, 0xFFBC6C25, 0xFFFFF8E7),
                Seed("Pastel Study Books", StickerGraphicType.SCHOOL_BOOK, 0xFFFF8FA3, 0xFF90E0EF, 0xFFFFFFFF),
                Seed("Gold Diploma Scroll", StickerGraphicType.SCHOOL_DIPLOMA, 0xFFFFF8E7, 0xFFD90429, 0xFFF5B749),
                Seed("Navy Honor Scroll", StickerGraphicType.SCHOOL_DIPLOMA, 0xFFEDF2F4, 0xFF1D3557, 0xFFF5B749),
                Seed("Emerald Grad Scroll", StickerGraphicType.SCHOOL_DIPLOMA, 0xFFFFF8F0, 0xFF2D6A4F, 0xFFFFBE0B),
                Seed("Chalkboard A+", StickerGraphicType.SCHOOL_CHALKBOARD, 0xFF1B4332, 0xFFFFFFFF, 0xFFFFD166, text = "A+"),
                Seed("Chalkboard Class", StickerGraphicType.SCHOOL_CHALKBOARD, 0xFF2B2D42, 0xFFFFFFFF, 0xFFFF8FA3, text = "CLASS"),
                Seed("Chalkboard 2026", StickerGraphicType.SCHOOL_CHALKBOARD, 0xFF1D3557, 0xFFFFFFFF, 0xFF3FE0A8, text = "2026"),
                Seed("Grad Cap Tassel", StickerGraphicType.HAT_GRAD, 0xFF1B1B2F, 0xFFF5B749, 0xFFFFFFFF),
                Seed("Kỷ Yếu Badge", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF9E1946, 0xFFFFFFFF, 0xFFF5B749, text = "KỶ YẾU"),
                Seed("Thanh Xuân Badge", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF2A9D8F, 0xFFFFFFFF, 0xFFFFE599, text = "THANH XUÂN"),
                Seed("Tốt Nghiệp Badge", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF1D3557, 0xFFFFD166, 0xFFFFFFFF, text = "TỐT NGHIỆP"),
                Seed("Alumni Badge", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF7209B7, 0xFFFFFFFF, 0xFFFFD166, text = "ALUMNI"),
                Seed("Class of 2026", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF2B2D42, 0xFFF5B749, 0xFFFFFFFF, text = "CLASS 26"),
                Seed("University Crest", StickerGraphicType.SCHOOL_DIPLOMA, 0xFFF8F9FA, 0xFF8D0801, 0xFFF5B749),
                Seed("Campus Notebooks", StickerGraphicType.SCHOOL_BOOK, 0xFFF5B749, 0xFF3A0CA3, 0xFFFFFFFF),
                Seed("Yearbook Star", StickerGraphicType.STAR_GOLD, 0xFFF5B749, 0xFF1D3557, 0xFFFFFFFF)
            )))

            // 15. Sticker sự kiện & lễ hội (18)
            addAll(buildGroup("event", StickerCategory.EVENT, listOf(
                Seed("Gold Wedding Rings", StickerGraphicType.EVENT_RINGS, 0xFFF5B749, 0xFFFFE599, 0xFFFFFFFF),
                Seed("Platinum Rings", StickerGraphicType.EVENT_RINGS, 0xFFE5E5E5, 0xFF90E0EF, 0xFFFFFFFF),
                Seed("Rose Gold Rings", StickerGraphicType.EVENT_RINGS, 0xFFE5989B, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Tết Red Lantern", StickerGraphicType.EVENT_LANTERN, 0xFFD90429, 0xFFF5B749, 0xFFFFF8E7),
                Seed("Mid-Autumn Lantern", StickerGraphicType.EVENT_LANTERN, 0xFFFF7B00, 0xFFFFEA00, 0xFF9E1946),
                Seed("Hội An Silk Lantern", StickerGraphicType.EVENT_LANTERN, 0xFFF72585, 0xFFFFBE0B, 0xFFFFFFFF),
                Seed("Emerald Lantern", StickerGraphicType.EVENT_LANTERN, 0xFF2D6A4F, 0xFFF5B749, 0xFFFFFFFF),
                Seed("Studio Clapperboard", StickerGraphicType.EVENT_CLAPPERBOARD, 0xFF141414, 0xFFFFFFFF, 0xFFF5B749),
                Seed("Cinema Gold Slate", StickerGraphicType.EVENT_CLAPPERBOARD, 0xFF2B2D42, 0xFFF5B749, 0xFFFF5C77),
                Seed("Gala VIP Pass", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF141414, 0xFFF5B749, 0xFFFFFFFF, text = "GALA VIP"),
                Seed("Save The Date", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFFF8F0, 0xFF9E1946, 0xFFF5B749, text = "SAVE DATE"),
                Seed("Just Married Seal", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFF5B749, 0xFFFFFFFF, 0xFFFF5C77, text = "MARRIED"),
                Seed("Noel Bell Ribbon", StickerGraphicType.RIBBON_BOW, 0xFFD90429, 0xFF2D6A4F, 0xFFF5B749),
                Seed("Halloween Spark", StickerGraphicType.MEME_LIGHTNING, 0xFFFF7B00, 0xFF3A0CA3, 0xFFFFFFFF),
                Seed("Valentine Seal", StickerGraphicType.HEART_WINGED, 0xFFE63946, 0xFFFFCCD5, 0xFFFFFFFF),
                Seed("Summer Fest Sun", StickerGraphicType.FLOWER_SUNFLOWER, 0xFFFFBE0B, 0xFFFF595E, 0xFF00BBF9),
                Seed("8/3 Women Day", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF5C77, 0xFFFFFFFF, 0xFFFFD166, text = "HAPPY 8/3"),
                Seed("2/9 Celebration", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFDA251D, 0xFFFFFF00, 0xFFFFFFFF, text = "2/9 VN")
            )))

            // 16. Sticker chữ Tiếng Việt (18)
            addAll(buildGroup("textvi", StickerCategory.TEXT_VI, listOf(
                Seed("Xinh xỉu", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF5C77, 0xFFFFFFFF, 0xFFFFD166, text = "Xinh xỉu!"),
                Seed("Cháy quá!", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF6D00, 0xFFFFFFFF, 0xFFFFEA00, text = "Cháy quá!"),
                Seed("Mãi bên nhau", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF9E1946, 0xFFFFF8F0, 0xFFF5B749, text = "Mãi bên nhau"),
                Seed("Chúc mừng SN", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF7209B7, 0xFFFFFFFF, 0xFF00F5D4, text = "CMSN!"),
                Seed("Hết nước chấm", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF3FE0A8, 0xFF0E0D14, 0xFFFFFFFF, text = "Hết nước chấm"),
                Seed("Cô dâu xinh", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF8FA3, 0xFFFFFFFF, 0xFFF5B749, text = "Cô dâu xinh"),
                Seed("Chú rể bảnh", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF1D3557, 0xFFFFFFFF, 0xFFF5B749, text = "Chú rể bảnh"),
                Seed("Hội bạn thân", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF3A86FF, 0xFFFFFFFF, 0xFFFFBE0B, text = "Hội bạn thân"),
                Seed("Tết Sum Vầy", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFD90429, 0xFFFFD166, 0xFFFFFFFF, text = "Tết Sum Vầy"),
                Seed("An Khang", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFB5179E, 0xFFFFF3B0, 0xFFF5B749, text = "An Khang"),
                Seed("Đỉnh nóc!", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFF5B749, 0xFF141414, 0xFFFF5C77, text = "Đỉnh nóc!"),
                Seed("10 Điểm!", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF00BBF9, 0xFFFFFFFF, 0xFFFFEA00, text = "10 Điểm!"),
                Seed("Cưới thôi!", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFE63946, 0xFFFFFFFF, 0xFFFFCCD5, text = "Cưới thôi!"),
                Seed("Yêu thương", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF758F, 0xFFFFFFFF, 0xFFFFF0F3, text = "Yêu thương"),
                Seed("Rực rỡ", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFF9F1C, 0xFFFFFFFF, 0xFF2B2D42, text = "Rực rỡ!"),
                Seed("Kỷ niệm đẹp", StickerGraphicType.CALLOUT_BADGE_VI, 0xFF2A9D8F, 0xFFFFFFFF, 0xFFFFE599, text = "Kỷ niệm đẹp"),
                Seed("Quẩy hết mình", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFF72585, 0xFFFFFFFF, 0xFF00F5D4, text = "Quẩy hết mình"),
                Seed("Chốt đơn!", StickerGraphicType.CALLOUT_BADGE_VI, 0xFFFB5607, 0xFFFFFFFF, 0xFFFFBE0B, text = "Chốt đơn!")
            )))

            // 17. Sticker chữ Tiếng Anh (18)
            addAll(buildGroup("texten", StickerCategory.TEXT_EN, listOf(
                Seed("Best Day Ever", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFF5B749, 0xFF141414, 0xFFFFFFFF, text = "BEST DAY"),
                Seed("XOXO", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFF5C77, 0xFFFFFFFF, 0xFFFFCCD5, text = "XOXO"),
                Seed("Squad Goals", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF3A86FF, 0xFFFFFFFF, 0xFF00F5D4, text = "SQUAD"),
                Seed("Happy Birthday", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFF72585, 0xFFFFFFFF, 0xFFFEE440, text = "HAPPY BDAY"),
                Seed("Just Married", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFFF8F0, 0xFF590D22, 0xFFF5B749, text = "MARRIED"),
                Seed("Good Vibes", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF3FE0A8, 0xFF0E0D14, 0xFFFFFFFF, text = "GOOD VIBES"),
                Seed("Iconic", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF141414, 0xFFF5B749, 0xFFFF5C77, text = "ICONIC"),
                Seed("Forever Love", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF9E1946, 0xFFFFFFFF, 0xFFFFCCD5, text = "FOREVER"),
                Seed("OMG!", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFFBE0B, 0xFF141414, 0xFFFF006E, text = "OMG!"),
                Seed("Party Time", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF7209B7, 0xFF00F5D4, 0xFFFFFFFF, text = "PARTY TIME"),
                Seed("Main Character", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFF8FA3, 0xFFFFFFFF, 0xFF4A0A1B, text = "STAR"),
                Seed("Cheers!", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFE76F51, 0xFFFFFFFF, 0xFFFFE599, text = "CHEERS!"),
                Seed("Y2K Babe", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFE0AAFF, 0xFF240046, 0xFF00F5D4, text = "Y2K"),
                Seed("Super Hero", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFD90429, 0xFFFFBE0B, 0xFFFFFFFF, text = "HERO"),
                Seed("Sweet 18", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFF758F, 0xFFFFFFFF, 0xFFFFD166, text = "SWEET 18"),
                Seed("Photobooth", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF2B2D42, 0xFFFFFFFF, 0xFFF5B749, text = "BOOTH"),
                Seed("Memories", StickerGraphicType.CALLOUT_BADGE_EN, 0xFF264653, 0xFFFFF8E7, 0xFFE9C46A, text = "MEMORIES"),
                Seed("Slay!", StickerGraphicType.CALLOUT_BADGE_EN, 0xFFFF0054, 0xFFFFFFFF, 0xFFFFBD00, text = "SLAY!")
            )))

            // 18. Meme & Bong bóng thoại (18)
            addAll(buildGroup("meme", StickerCategory.MEME, listOf(
                Seed("Speech Love", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFFFFFFF, 0xFF141414, 0xFFFF5C77, text = "LOVE U!"),
                Seed("Speech Haha", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFFFF3B0, 0xFF141414, 0xFFFF595E, text = "HAHAHA"),
                Seed("Speech Say Cheese", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFCAF0F8, 0xFF03045E, 0xFF00BBF9, text = "CHEESE!"),
                Seed("Speech Keo Lì", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFFFCCD5, 0xFF590D22, 0xFFFF4D6D, text = "KEO LÌ"),
                Seed("Speech Wow", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFE0AAFF, 0xFF240046, 0xFFF72585, text = "WOW!"),
                Seed("Speech Cute", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFB8F2E6, 0xFF1B4332, 0xFF3FE0A8, text = "SO CUTE"),
                Seed("Comic POW!", StickerGraphicType.MEME_COMIC_POW, 0xFFFFBE0B, 0xFFD90429, 0xFF141414, text = "POW!"),
                Seed("Comic BOOM!", StickerGraphicType.MEME_COMIC_POW, 0xFFFF0054, 0xFFFFD166, 0xFF141414, text = "BOOM!"),
                Seed("Comic ZAP!", StickerGraphicType.MEME_COMIC_POW, 0xFF00F5D4, 0xFF7209B7, 0xFF141414, text = "ZAP!"),
                Seed("Comic SNAP!", StickerGraphicType.MEME_COMIC_POW, 0xFF3A86FF, 0xFFFFFFFF, 0xFF141414, text = "SNAP!"),
                Seed("Comic BANG!", StickerGraphicType.MEME_COMIC_POW, 0xFFFF595E, 0xFFFFCA3A, 0xFF141414, text = "BANG!"),
                Seed("Comic HERO!", StickerGraphicType.MEME_COMIC_POW, 0xFFF5B749, 0xFF1D3557, 0xFFFFFFFF, text = "HERO!"),
                Seed("Electric Bolt Gold", StickerGraphicType.MEME_LIGHTNING, 0xFFFFBE0B, 0xFFFF595E, 0xFFFFFFFF),
                Seed("Cyber Bolt Cyan", StickerGraphicType.MEME_LIGHTNING, 0xFF00F5D4, 0xFF3A86FF, 0xFFFFFFFF),
                Seed("Hero Bolt Crimson", StickerGraphicType.MEME_LIGHTNING, 0xFFFF0054, 0xFFFFBD00, 0xFFFFFFFF),
                Seed("Neon Pink Bolt", StickerGraphicType.MEME_LIGHTNING, 0xFFF72585, 0xFF7209B7, 0xFFFFFFFF),
                Seed("Speech Gét Gô", StickerGraphicType.MEME_SPEECH_BUBBLE, 0xFFFFE599, 0xFF141414, 0xFFFF6D00, text = "GÉT GÔ"),
                Seed("Comic FLASH!", StickerGraphicType.MEME_COMIC_POW, 0xFFFFEA00, 0xFF3A0CA3, 0xFF141414, text = "FLASH!")
            )))
        }
    }

    fun byId(id: String): StickerAsset? =
        DynamicCatalogStore.stickers.find { it.id == id }
            ?: allStickers.find { it.id == id }

    fun byCategory(category: StickerCategory): List<StickerAsset> =
        (DynamicCatalogStore.stickers + allStickers)
            .distinctBy { it.id }
            .filter { it.category == category }
}

