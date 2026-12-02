package com.example.catalog

import com.example.domain.model.PhotoFilterPreset

object FilterCatalog {
    val allFilters: List<PhotoFilterPreset> = listOf(
        PhotoFilterPreset("natural", "Natural", "Studio", saturation = 1.0f, contrast = 1.0f),
        PhotoFilterPreset("crisp_studio", "Crisp Studio", "Studio", saturation = 1.08f, contrast = 1.12f, brightness = 0.04f),
        PhotoFilterPreset("wedding_ivory", "Wedding Ivory", "Studio", saturation = 0.90f, contrast = 0.96f, brightness = 0.07f, warmth = 0.08f, tintHex = 0xFFFFF4E6L, tintAlpha = 0.10f),
        PhotoFilterPreset("korean", "Korean Clean", "Beauty", saturation = 0.94f, contrast = 0.95f, brightness = 0.08f, tintHex = 0xFFEAF6FFL, tintAlpha = 0.08f),
        PhotoFilterPreset("soft_pink", "Soft Pink", "Beauty", saturation = 0.98f, contrast = 0.96f, brightness = 0.06f, tintHex = 0xFFFFC8DDL, tintAlpha = 0.16f),
        PhotoFilterPreset("pastel", "Pastel", "Beauty", saturation = 0.85f, contrast = 0.90f, brightness = 0.09f, fadeShadow = 0.08f, tintHex = 0xFFFDE2E4L, tintAlpha = 0.12f),
        PhotoFilterPreset("peach_milk", "Peach Milk", "Beauty", saturation = 1.02f, contrast = 0.94f, brightness = 0.07f, warmth = 0.12f, tintHex = 0xFFFFD6BAL, tintAlpha = 0.12f),
        PhotoFilterPreset("blossom", "Cherry Blossom", "Beauty", saturation = 1.06f, contrast = 0.98f, brightness = 0.05f, tintHex = 0xFFFFB7C5L, tintAlpha = 0.14f),
        PhotoFilterPreset("vintage", "Vintage", "Film", saturation = 0.82f, contrast = 1.05f, warmth = 0.18f, fadeShadow = 0.10f, tintHex = 0xFFD4A373L, tintAlpha = 0.16f),
        PhotoFilterPreset("retro", "Retro 80s", "Film", saturation = 1.18f, contrast = 1.14f, warmth = 0.12f, fadeShadow = 0.06f, tintHex = 0xFFF4A261L, tintAlpha = 0.14f),
        PhotoFilterPreset("film", "35mm Film", "Film", saturation = 0.95f, contrast = 1.08f, fadeShadow = 0.09f, tintHex = 0xFF264653L, tintAlpha = 0.10f),
        PhotoFilterPreset("kodak_gold", "Kodak Gold", "Film", saturation = 1.16f, contrast = 1.10f, warmth = 0.24f, tintHex = 0xFFFFC300L, tintAlpha = 0.14f),
        PhotoFilterPreset("kodak_portra", "Portra 400", "Film", saturation = 0.96f, contrast = 0.98f, brightness = 0.04f, warmth = 0.14f, fadeShadow = 0.06f),
        PhotoFilterPreset("fuji_pro", "Fuji Pro 400H", "Film", saturation = 0.94f, contrast = 1.02f, brightness = 0.03f, tintHex = 0xFF80ED99L, tintAlpha = 0.09f),
        PhotoFilterPreset("polaroid_fade", "Polaroid Fade", "Film", saturation = 0.84f, contrast = 0.92f, brightness = 0.05f, fadeShadow = 0.14f, tintHex = 0xFFEDE0D4L, tintAlpha = 0.14f),
        PhotoFilterPreset("warm", "Warm Glow", "Color", saturation = 1.10f, contrast = 1.04f, warmth = 0.26f),
        PhotoFilterPreset("cool", "Cool Breeze", "Color", saturation = 0.96f, contrast = 1.05f, warmth = -0.24f, tintHex = 0xFF90E0EFL, tintAlpha = 0.12f),
        PhotoFilterPreset("golden_hour", "Golden Hour", "Color", saturation = 1.20f, contrast = 1.08f, brightness = 0.03f, warmth = 0.34f, tintHex = 0xFFFF9F1CL, tintAlpha = 0.16f),
        PhotoFilterPreset("sun_kissed", "Sun-Kissed", "Color", saturation = 1.14f, contrast = 1.06f, brightness = 0.05f, warmth = 0.28f),
        PhotoFilterPreset("autumn", "Autumn Amber", "Color", saturation = 1.12f, contrast = 1.10f, warmth = 0.22f, tintHex = 0xFFBC6C25L, tintAlpha = 0.15f),
        PhotoFilterPreset("emerald", "Emerald Tone", "Color", saturation = 1.04f, contrast = 1.08f, tintHex = 0xFF2A9D8FL, tintAlpha = 0.14f),
        PhotoFilterPreset("mono", "Mono Classic", "B&W", saturation = 0f, contrast = 1.10f, isMonochrome = true),
        PhotoFilterPreset("bw_editorial", "Black & White", "B&W", saturation = 0f, contrast = 1.28f, brightness = 0.02f, isMonochrome = true),
        PhotoFilterPreset("moody_noir", "Moody Noir", "B&W", saturation = 0f, contrast = 1.40f, brightness = -0.05f, fadeShadow = 0.05f, isMonochrome = true),
        PhotoFilterPreset("sepia", "Sepia Heritage", "B&W", saturation = 0.25f, contrast = 1.06f, warmth = 0.25f, isSepia = true),
        PhotoFilterPreset("cinematic", "Cinematic", "Mood", saturation = 1.05f, contrast = 1.18f, tintHex = 0xFF0077B6L, tintAlpha = 0.14f),
        PhotoFilterPreset("night", "Night Club", "Mood", saturation = 1.15f, contrast = 1.20f, brightness = -0.04f, tintHex = 0xFF3A0CA3L, tintAlpha = 0.18f),
        PhotoFilterPreset("neon", "Neon Cyber", "Mood", saturation = 1.38f, contrast = 1.22f, tintHex = 0xFFF72585L, tintAlpha = 0.18f),
        PhotoFilterPreset("cyberpunk", "Cyber Teal", "Mood", saturation = 1.32f, contrast = 1.20f, tintHex = 0xFF00F5D4L, tintAlpha = 0.15f),
        PhotoFilterPreset("dreamy", "Dreamy Haze", "Mood", saturation = 0.92f, contrast = 0.88f, brightness = 0.08f, fadeShadow = 0.12f, tintHex = 0xFFE0AAFFL, tintAlpha = 0.16f),
        PhotoFilterPreset("matte", "Matte Soft", "Mood", saturation = 0.88f, contrast = 0.92f, fadeShadow = 0.16f),
        PhotoFilterPreset("high_contrast", "High Contrast", "Mood", saturation = 1.16f, contrast = 1.36f)
    )

    fun byId(id: String): PhotoFilterPreset =
        DynamicCatalogStore.filters.find { it.id == id }
            ?: allFilters.find { it.id == id }
            ?: allFilters.first()
}

