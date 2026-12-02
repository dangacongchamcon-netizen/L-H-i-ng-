package com.example.catalog.frames

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette

object HeroCartoonFrames {

    private val heroSpecs = listOf(
        Triple("Comic Hero Issue #1", "COMIC HERO", "POW! BAM! ACTION!"),
        Triple("Super Power Surge", "SUPER POWER", "Unleash Your Aura"),
        Triple("Action Frame Strike", "ACTION FRAME", "Full Throttle Pose"),
        Triple("Hero Squad Assemble", "HERO SQUAD", "Guardians of Fun"),
        Triple("Lightning Effect Volt", "THUNDER BOLT", "High Voltage Energy"),
        Triple("Comic Explosion Boom", "KABOOM!", "Pop Art Impact"),
        Triple("Crimson Defender", "DEFENDER", "City Protector"),
        Triple("Cobalt Shield Unit", "SHIELD FORCE", "Unbreakable Team"),
        Triple("Solar Flare Titan", "SOLAR TITAN", "Blazing Horizon"),
        Triple("Cyber Sentinel X", "SENTINEL X", "Future Protector"),
        Triple("Emerald Ranger", "EMERALD FORCE", "Speed & Courage"),
        Triple("Midnight Vigilante", "NIGHT WATCH", "Shadow Justice"),
        Triple("Galaxy Nova Force", "NOVA CORPS", "Cosmic Heroes"),
        Triple("Sonic Speedster", "HYPER SPEED", "Faster Than Light"),
        Triple("Mecha Armor Mk.IV", "MECHA MK.IV", "Titanium Power"),
        Triple("Pop Art Halftone Hero", "ISSUE #99", "Collector's Cover"),
        Triple("Neon Laser Guardian", "LASER GUARD", "Cyber Grid Defender"),
        Triple("Golden Vanguard", "VANGUARD", "Champions Rise"),
        Triple("Thunderstrike Duo", "DYNAMIC DUO", "Double Impact"),
        Triple("Phoenix Flame Rise", "PHOENIX RISE", "Reborn in Fire"),
        Triple("Arctic Frost Hero", "FROST GUARD", "Sub-Zero Strike"),
        Triple("Quantum Leap Squad", "QUANTUM TEAM", "Multiverse Ready"),
        Triple("Starlight Captain", "CAPTAIN STAR", "Lead the Squad"),
        Triple("Turbo Smash Comic", "SMASH!", "Mega Comic Edition"),
        Triple("Plasma Blade Hero", "PLASMA EDGE", "Neon Slash"),
        Triple("Ultra Justice League", "JUSTICE!", "Stand Together"),
        Triple("Siêu Anh Hùng Nhí", "SIÊU NHÂN!", "Biệt Đội Tia Chớp")
    )

    private val heroPalettes = listOf(
        FramePalette(0xFF0A2463, 0xFF1E3A8A, 0xFFFFBE0B, 0xFFD90429, 0xFFFFFFFF, 0xFFFFBE0B),
        FramePalette(0xFFD90429, 0xFF9B0018, 0xFFFFD166, 0xFF141414, 0xFFFFFFFF, 0xFF00BBF9),
        FramePalette(0xFF141414, 0xFF2B2D42, 0xFF00F5D4, 0xFFF72585, 0xFFFFFFFF, 0xFFFFBE0B),
        FramePalette(0xFFFFBE0B, 0xFFFB8500, 0xFF141414, 0xFFD90429, 0xFF141414, 0xFF3A86FF),
        FramePalette(0xFF240046, 0xFF5A189A, 0xFFFF006E, 0xFF00F5D4, 0xFFFFFFFF, 0xFFFFBE0B),
        FramePalette(0xFF003049, 0xFF1D3557, 0xFFF77F00, 0xFFFCBF49, 0xFFFFFFFF, 0xFFD62828),
        FramePalette(0xFF0B3D2E, 0xFF1B4332, 0xFF3FE0A8, 0xFFFFBE0B, 0xFFFFFFFF, 0xFF4CC9F0),
        FramePalette(0xFF370617, 0xFF6A040F, 0xFFFFBA08, 0xFFF48C06, 0xFFFFFFFF, 0xFFFFFFFF),
        FramePalette(0xFF111827, 0xFF374151, 0xFF38BDF8, 0xFFF43F5E, 0xFFFFFFFF, 0xFFFACC15)
    )

    private val heroOrnaments = listOf(
        listOf(FrameOrnament.LIGHTNING, FrameOrnament.COMIC_BOOM, FrameOrnament.HERO_SHIELD),
        listOf(FrameOrnament.SPEECH_BUBBLE, FrameOrnament.STARS, FrameOrnament.LIGHTNING),
        listOf(FrameOrnament.COMIC_BOOM, FrameOrnament.CROWN, FrameOrnament.SPEECH_BUBBLE),
        listOf(FrameOrnament.HERO_SHIELD, FrameOrnament.LIGHTNING, FrameOrnament.STARS)
    )

    private val heroLayouts = listOf(
        "magazine_cover",
        "asym_4_editorial",
        "stage_hero_1",
        "free_collage_4",
        "collage_hero_left",
        "strip_4_v",
        "asymmetric_5",
        "duo_horizontal_4x3",
        "strip_6_v",
        "scrapbook_layered_5"
    )

    val superheroFrames: List<BoothFrameTemplate> = heroSpecs.mapIndexed { idx, spec ->
        val pal = heroPalettes[idx % heroPalettes.size]
        val resolvedLayout = when {
            spec.first.contains("Issue", true) -> "magazine_cover"
            spec.first.contains("Duo", true) -> "duo_vertical_2x3"
            else -> heroLayouts[idx % heroLayouts.size]
        }
        BoothFrameTemplate(
            id = "hero_${idx + 1}",
            name = spec.first,
            category = FrameCategory.SUPERHERO,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "COMIC ACTION",
            pattern = if (idx % 2 == 0) FrameBackgroundPattern.COMIC_HALFTONE else FrameBackgroundPattern.SPEED_LINES,
            borderStyle = if (idx % 2 == 0) FrameBorderStyle.COMIC_INK_BURST else FrameBorderStyle.LIGHTNING_FRAME,
            ornaments = heroOrnaments[idx % heroOrnaments.size],
            palette = pal,
            fontStyle = FrameFontStyle.COMIC_IMPACT,
            defaultLayoutId = resolvedLayout,
            suggestedStickerIds = listOf("meme_7", "meme_13", "star_4")
        )
    }

    private val cartoonSpecs = listOf(
        Triple("Future Mecha Cat", "MECHA KITTY", "22nd Century Capsule"),
        Triple("Kawaii Strawberry Milk", "KAWAII MILK", "Super Sweet Pose"),
        Triple("Chibi Starry Friends", "CHIBI CLUB", "Sparkle & Giggle"),
        Triple("Manga Speed Panel", "MANGA PAGE", "Shonen & Shojo Vibe"),
        Triple("Anime Sakura Campus", "SAKURA ANIME", "Springtime Memories"),
        Triple("Cute Friends Picnic", "CUTE FRIENDS", "Besties Forever"),
        Triple("Cartoon Party Parade", "CARTOON PARTY", "Toons in Action"),
        Triple("Pocket Gadget Blue", "POCKET BOT", "4D Magic Pocket"),
        Triple("Pastel Cloud Bunny", "CLOUD BUNNY", "Fluffy Wonderland"),
        Triple("Shiba Cafe Pop", "SHIBA CAFE", "Matcha & Paws"),
        Triple("Magical Girl Prism", "PRISM HEART", "Moonlight Sparkle"),
        Triple("Cyber Neko Arcade", "NEKO ARCADE", "Insert Coin to Smile"),
        Triple("Chibi Dino Roar", "DINO CUTIE", "Rawr Means Smile"),
        Triple("Doodle Sketchbook", "DOODLE TOON", "Hand-Drawn Joy"),
        Triple("Boba Tea Squad", "BOBA CLUB", "Sweet Pearl Vibes"),
        Triple("Dreamy Unicorn Pop", "UNICORN POP", "Rainbow Clouds"),
        Triple("Manga Monotone Ink", "INK MANGA", "Tokyo Comic Strip"),
        Triple("Astro Pup Galaxy", "ASTRO PUP", "Bark to the Moon"),
        Triple("Peach Neko Stamp", "PEACH NEKO", "Purrfect Snap"),
        Triple("Sticker Bomb Kawaii", "STICKER BOMB", "Too Cute to Handle"),
        Triple("Mint Matcha Chibi", "MATCHA CHIBI", "Fresh & Playful"),
        Triple("Sunny Sunflower Toon", "SUNNY TOON", "Happy Camper"),
        Triple("Pixel Quest 8-Bit", "PIXEL QUEST", "Player 1 & 2"),
        Triple("Cotton Cloud Kitty", "FLUFFY CAT", "Meow Studio"),
        Triple("Gấu Bông & Thỏ Ngọc", "BẠN THÂN DỄ THƯƠNG", "Cười Xinh Nào"),
        Triple("Mèo Máy Tương Lai", "MÈO MÁY", "Bảo Bối Thần Kỳ"),
        Triple("Học Viện Phép Thuật", "MAGIC TOON", "Lấp Lánh Rạng Ngời")
    )

    private val cartoonPalettes = listOf(
        FramePalette(0xFF00A8E8, 0xFF90E0EF, 0xFFFFD166, 0xFF007EA7, 0xFFFFFFFF, 0xFFE63946),
        FramePalette(0xFFFFE5EC, 0xFFFFB3C6, 0xFFFF4D6D, 0xFFFF758F, 0xFF590D22, 0xFFFFFFFF),
        FramePalette(0xFFE0F7FA, 0xFFB2EBF2, 0xFFFF70A6, 0xFF4CC9F0, 0xFF0D3B66, 0xFFFFD166),
        FramePalette(0xFFFDF0D5, 0xFFFFD166, 0xFFEF476F, 0xFF073B4C, 0xFF073B4C, 0xFF06D6A0),
        FramePalette(0xFFF3D5FF, 0xFFE0AAFF, 0xFF7209B7, 0xFFFF85A1, 0xFF240046, 0xFFFFE169),
        FramePalette(0xFFFFFFFF, 0xFFEDF2F4, 0xFF2B2D42, 0xFF141414, 0xFF141414, 0xFFFF5C77),
        FramePalette(0xFFD8F3DC, 0xFF95D5B2, 0xFF2D6A4F, 0xFF52B788, 0xFF1B4332, 0xFFFF758F),
        FramePalette(0xFFFFF1E6, 0xFFFFD6BA, 0xFFF77F00, 0xFFE63946, 0xFF3D2B1F, 0xFF4CC9F0),
        FramePalette(0xFF1E1B4B, 0xFF4338CA, 0xFFF472B6, 0xFF38BDF8, 0xFFFFFFFF, 0xFFFDE047)
    )

    private val cartoonOrnaments = listOf(
        listOf(FrameOrnament.MECHA_CAT_EARS, FrameOrnament.KAWAII_SPARKLE, FrameOrnament.HEARTS),
        listOf(FrameOrnament.CHIBI_CLOUD, FrameOrnament.PAW_PRINTS, FrameOrnament.STARS),
        listOf(FrameOrnament.SPEECH_BUBBLE, FrameOrnament.KAWAII_SPARKLE, FrameOrnament.RIBBON_BOW),
        listOf(FrameOrnament.PAW_PRINTS, FrameOrnament.HEARTS, FrameOrnament.MECHA_CAT_EARS)
    )

    private val cartoonLayouts = listOf(
        "strip_4_v",
        "scrapbook_trio_asym",
        "polaroid_trio_fan",
        "free_collage_4",
        "film_strip_3",
        "scrapbook_layered_5",
        "duo_vertical_2x3",
        "strip_6_v",
        "album_collage_5",
        "botanical_hero_1",
        "asym_4_editorial"
    )

    val cartoonFrames: List<BoothFrameTemplate> = cartoonSpecs.mapIndexed { idx, spec ->
        val pal = cartoonPalettes[idx % cartoonPalettes.size]
        val resolvedLayout = when {
            spec.first.contains("Manga", true) -> "asym_4_editorial"
            spec.first.contains("Sticker Bomb", true) -> "scrapbook_layered_5"
            spec.first.contains("Sketchbook", true) -> "scrapbook_trio_asym"
            else -> cartoonLayouts[idx % cartoonLayouts.size]
        }
        BoothFrameTemplate(
            id = "toon_${idx + 1}",
            name = spec.first,
            category = FrameCategory.CARTOON,
            titleText = spec.second,
            subtitleText = spec.third,
            badgeText = "ORIGINAL TOON",
            pattern = when (idx % 3) {
                0 -> FrameBackgroundPattern.KAWAII_POLKA
                1 -> FrameBackgroundPattern.CHIBI_CLOUDS
                else -> FrameBackgroundPattern.SPEED_LINES
            },
            borderStyle = if (idx % 3 == 2) FrameBorderStyle.MANGA_PANEL else FrameBorderStyle.KAWAII_BUBBLE,
            ornaments = cartoonOrnaments[idx % cartoonOrnaments.size],
            palette = pal,
            fontStyle = FrameFontStyle.PLAYFUL_ROUNDED,
            defaultLayoutId = resolvedLayout,
            suggestedStickerIds = listOf("cartoon_1", "cartoon_13", "pet_1")
        )
    }
}
