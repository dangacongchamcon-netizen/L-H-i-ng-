package com.example.catalog

import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.LayoutSlot
import com.example.domain.model.SlotShapeType

object LayoutCatalog {
    val allLayouts: List<CollageLayoutTemplate> = listOf(
        // 1. Dải dọc 2 ô (5x15 cm)
        CollageLayoutTemplate(
            id = "strip_2_v",
            name = "2-Pose Vertical Strip",
            nameVi = "Dải dọc 2 ô (5×15)",
            aspectRatioW = 1f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.14f, 0.80f, 0.34f),
                LayoutSlot(1, 0.10f, 0.51f, 0.80f, 0.34f)
            )
        ),
        // 2. Dải dọc 3 ô
        CollageLayoutTemplate(
            id = "strip_3_v",
            name = "3-Pose Vertical Strip",
            nameVi = "Dải dọc 3 ô",
            aspectRatioW = 1f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.12f, 0.80f, 0.235f),
                LayoutSlot(1, 0.10f, 0.375f, 0.80f, 0.235f),
                LayoutSlot(2, 0.10f, 0.63f, 0.80f, 0.235f)
            )
        ),
        // 3. Dải dọc 4 ô (Classic Booth)
        CollageLayoutTemplate(
            id = "strip_4_v",
            name = "4-Pose Classic Strip",
            nameVi = "Dải dọc 4 ô",
            aspectRatioW = 1f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.11f, 0.80f, 0.175f),
                LayoutSlot(1, 0.10f, 0.30f, 0.80f, 0.175f),
                LayoutSlot(2, 0.10f, 0.49f, 0.80f, 0.175f),
                LayoutSlot(3, 0.10f, 0.68f, 0.80f, 0.175f)
            )
        ),
        // 4. Dải dọc 6 ô (Double 2x3 Strip)
        CollageLayoutTemplate(
            id = "strip_6_v",
            name = "6-Pose Tall Strip",
            nameVi = "Dải dọc 6 ô",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.13f, 0.40f, 0.22f),
                LayoutSlot(1, 0.52f, 0.13f, 0.40f, 0.22f),
                LayoutSlot(2, 0.08f, 0.37f, 0.40f, 0.22f),
                LayoutSlot(3, 0.52f, 0.37f, 0.40f, 0.22f),
                LayoutSlot(4, 0.08f, 0.61f, 0.40f, 0.22f),
                LayoutSlot(5, 0.52f, 0.61f, 0.40f, 0.22f)
            )
        ),
        // 5. Lưới 2x2
        CollageLayoutTemplate(
            id = "grid_2x2",
            name = "2×2 Studio Grid",
            nameVi = "Lưới 2×2 (10×15)",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.15f, 0.40f, 0.32f),
                LayoutSlot(1, 0.52f, 0.15f, 0.40f, 0.32f),
                LayoutSlot(2, 0.08f, 0.50f, 0.40f, 0.32f),
                LayoutSlot(3, 0.52f, 0.50f, 0.40f, 0.32f)
            )
        ),
        // 6. Lưới 2x3
        CollageLayoutTemplate(
            id = "grid_2x3",
            name = "2×3 Event Grid",
            nameVi = "Lưới 2×3",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.14f, 0.41f, 0.22f),
                LayoutSlot(1, 0.52f, 0.14f, 0.41f, 0.22f),
                LayoutSlot(2, 0.07f, 0.38f, 0.41f, 0.22f),
                LayoutSlot(3, 0.52f, 0.38f, 0.41f, 0.22f),
                LayoutSlot(4, 0.07f, 0.62f, 0.41f, 0.22f),
                LayoutSlot(5, 0.52f, 0.62f, 0.41f, 0.22f)
            )
        ),
        // 7. Lưới 3x3
        CollageLayoutTemplate(
            id = "grid_3x3",
            name = "3×3 Party Grid",
            nameVi = "Lưới 3×3",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = (0 until 9).map { idx ->
                val row = idx / 3
                val col = idx % 3
                LayoutSlot(
                    index = idx,
                    leftFrac = 0.07f + col * 0.295f,
                    topFrac = 0.15f + row * 0.23f,
                    widthFrac = 0.27f,
                    heightFrac = 0.21f
                )
            }
        ),
        // 8. Dải ngang 3 ô
        CollageLayoutTemplate(
            id = "strip_3_h",
            name = "3-Pose Horizontal",
            nameVi = "Dải ngang 3 ô",
            aspectRatioW = 3f,
            aspectRatioH = 2f,
            slots = listOf(
                LayoutSlot(0, 0.06f, 0.22f, 0.275f, 0.56f),
                LayoutSlot(1, 0.362f, 0.22f, 0.275f, 0.56f),
                LayoutSlot(2, 0.665f, 0.22f, 0.275f, 0.56f)
            )
        ),
        // 9. Dải ngang 4 ô
        CollageLayoutTemplate(
            id = "strip_4_h",
            name = "4-Pose Cinema Strip",
            nameVi = "Dải ngang 4 ô",
            aspectRatioW = 16f,
            aspectRatioH = 9f,
            slots = listOf(
                LayoutSlot(0, 0.05f, 0.20f, 0.21f, 0.56f),
                LayoutSlot(1, 0.28f, 0.20f, 0.21f, 0.56f),
                LayoutSlot(2, 0.51f, 0.20f, 0.21f, 0.56f),
                LayoutSlot(3, 0.74f, 0.20f, 0.21f, 0.56f)
            )
        ),
        // 10. Polaroid đơn
        CollageLayoutTemplate(
            id = "polaroid_single",
            name = "Classic Polaroid",
            nameVi = "Polaroid Cổ điển",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.12f, 0.80f, 0.65f)
            )
        ),
        // 11. Polaroid đôi nghiêng
        CollageLayoutTemplate(
            id = "polaroid_duo",
            name = "Polaroid Duo",
            nameVi = "Polaroid Đôi Nghiêng",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.14f, 0.72f, 0.33f, rotationDeg = -3.5f),
                LayoutSlot(1, 0.18f, 0.49f, 0.72f, 0.33f, rotationDeg = 3.2f)
            )
        ),
        // 12. Magazine Cover
        CollageLayoutTemplate(
            id = "magazine_cover",
            name = "Magazine Cover",
            nameVi = "Bìa Tạp Chí",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.16f, 0.84f, 0.48f),
                LayoutSlot(1, 0.08f, 0.66f, 0.40f, 0.20f),
                LayoutSlot(2, 0.52f, 0.66f, 0.40f, 0.20f)
            )
        ),
        // 13. Collage Hero Top
        CollageLayoutTemplate(
            id = "collage_hero_top",
            name = "Collage Hero + Trio",
            nameVi = "Collage 1 Lớn + 3 Nhỏ",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.14f, 0.84f, 0.44f),
                LayoutSlot(1, 0.08f, 0.60f, 0.26f, 0.24f),
                LayoutSlot(2, 0.37f, 0.60f, 0.26f, 0.24f),
                LayoutSlot(3, 0.66f, 0.60f, 0.26f, 0.24f)
            )
        ),
        // 14. Collage Hero Left
        CollageLayoutTemplate(
            id = "collage_hero_left",
            name = "Collage Split Trio",
            nameVi = "Collage 1 Trái + 2 Phải",
            aspectRatioW = 4f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.06f, 0.16f, 0.52f, 0.68f),
                LayoutSlot(1, 0.61f, 0.16f, 0.33f, 0.32f),
                LayoutSlot(2, 0.61f, 0.52f, 0.33f, 0.32f)
            )
        ),
        // 15. Scrapbook 4
        CollageLayoutTemplate(
            id = "scrapbook_4",
            name = "Artisan Scrapbook",
            nameVi = "Scrapbook Nghệ thuật",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.14f, 0.41f, 0.32f, rotationDeg = -4f),
                LayoutSlot(1, 0.51f, 0.16f, 0.41f, 0.32f, rotationDeg = 3.5f),
                LayoutSlot(2, 0.09f, 0.49f, 0.41f, 0.32f, rotationDeg = 2.5f),
                LayoutSlot(3, 0.50f, 0.51f, 0.41f, 0.32f, rotationDeg = -3f)
            )
        ),
        // 16. Film Strip 35mm
        CollageLayoutTemplate(
            id = "film_strip_4",
            name = "35mm Film Reel",
            nameVi = "Cuộn Phim 35mm",
            aspectRatioW = 1f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.15f, 0.10f, 0.70f, 0.18f),
                LayoutSlot(1, 0.15f, 0.30f, 0.70f, 0.18f),
                LayoutSlot(2, 0.15f, 0.50f, 0.70f, 0.18f),
                LayoutSlot(3, 0.15f, 0.70f, 0.70f, 0.18f)
            )
        ),
        // 17. Editorial Split
        CollageLayoutTemplate(
            id = "editorial_split",
            name = "Editorial Duo",
            nameVi = "Editorial Bất đối xứng",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.14f, 0.56f, 0.52f),
                LayoutSlot(1, 0.66f, 0.24f, 0.27f, 0.32f),
                LayoutSlot(2, 0.40f, 0.68f, 0.53f, 0.19f)
            )
        ),
        // 18. Asymmetric Grid 5
        CollageLayoutTemplate(
            id = "asymmetric_5",
            name = "Asymmetric 5-Grid",
            nameVi = "Lưới Bất đối xứng 5 ô",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.14f, 0.53f, 0.34f),
                LayoutSlot(1, 0.63f, 0.14f, 0.30f, 0.16f),
                LayoutSlot(2, 0.63f, 0.32f, 0.30f, 0.16f),
                LayoutSlot(3, 0.07f, 0.51f, 0.41f, 0.33f),
                LayoutSlot(4, 0.51f, 0.51f, 0.42f, 0.33f)
            )
        ),
        // 19. Arch Wedding Triptych
        CollageLayoutTemplate(
            id = "arch_triptych",
            name = "Royal Arch Trio",
            nameVi = "Tam Khung Vòm Cưới",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.15f, 0.14f, 0.70f, 0.36f, shapeType = SlotShapeType.ARCH),
                LayoutSlot(1, 0.08f, 0.53f, 0.40f, 0.31f, shapeType = SlotShapeType.ARCH),
                LayoutSlot(2, 0.52f, 0.53f, 0.40f, 0.31f, shapeType = SlotShapeType.ARCH)
            )
        ),
        // 20. Yearbook Spotlight
        CollageLayoutTemplate(
            id = "yearbook_4",
            name = "Yearbook Spotlight",
            nameVi = "Kỷ yếu 4 Chân dung",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.15f, 0.40f, 0.33f),
                LayoutSlot(1, 0.52f, 0.15f, 0.40f, 0.33f),
                LayoutSlot(2, 0.08f, 0.51f, 0.40f, 0.33f),
                LayoutSlot(3, 0.52f, 0.51f, 0.40f, 0.33f)
            )
        ),
        // 21. Festival Poster
        CollageLayoutTemplate(
            id = "festival_poster",
            name = "Festival Medallion",
            nameVi = "Poster Lễ hội 5 ô",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.24f, 0.28f, 0.52f, 0.38f, shapeType = SlotShapeType.CIRCLE),
                LayoutSlot(1, 0.06f, 0.13f, 0.25f, 0.18f),
                LayoutSlot(2, 0.69f, 0.13f, 0.25f, 0.18f),
                LayoutSlot(3, 0.06f, 0.68f, 0.25f, 0.18f),
                LayoutSlot(4, 0.69f, 0.68f, 0.25f, 0.18f)
            )
        ),
        // 22. Wide Panorama Duo
        CollageLayoutTemplate(
            id = "duo_wide",
            name = "Panorama Duo",
            nameVi = "Khung đôi Panorama",
            aspectRatioW = 16f,
            aspectRatioH = 9f,
            slots = listOf(
                LayoutSlot(0, 0.06f, 0.16f, 0.42f, 0.66f),
                LayoutSlot(1, 0.52f, 0.16f, 0.42f, 0.66f)
            )
        ),
        // 23. Single 1x1 Full Frame
        CollageLayoutTemplate(
            id = "single_1",
            name = "1-Pose Studio Portrait",
            nameVi = "Khung đơn 1 ảnh",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.10f, 0.84f, 0.80f)
            )
        ),
        // 24. Khung Sân Khấu / Sự Kiện 1 ảnh lớn trung tâm
        CollageLayoutTemplate(
            id = "stage_hero_1",
            name = "Event Stage Hero",
            nameVi = "Sân khấu Sự kiện 1 ảnh lớn",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.14f, 0.22f, 0.72f, 0.58f)
            )
        ),
        // 25. Scrapbook 3 ảnh bất đối xứng
        CollageLayoutTemplate(
            id = "scrapbook_trio_asym",
            name = "Scrapbook Trio",
            nameVi = "Scrapbook 3 ô nghiêng",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.15f, 0.54f, 0.36f, rotationDeg = -2.5f),
                LayoutSlot(1, 0.42f, 0.38f, 0.50f, 0.30f, rotationDeg = 3.0f),
                LayoutSlot(2, 0.10f, 0.62f, 0.48f, 0.26f, rotationDeg = -1.8f)
            )
        ),
        // 26. Album Collage 5 ô không đều
        CollageLayoutTemplate(
            id = "album_collage_5",
            name = "Uneven Album 5",
            nameVi = "Album 5 ô Tự do",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.14f, 0.48f, 0.36f),
                LayoutSlot(1, 0.58f, 0.14f, 0.35f, 0.21f),
                LayoutSlot(2, 0.58f, 0.37f, 0.35f, 0.18f),
                LayoutSlot(3, 0.07f, 0.53f, 0.42f, 0.33f),
                LayoutSlot(4, 0.52f, 0.58f, 0.41f, 0.28f)
            )
        ),
        // 27. Khung 2 ảnh xếp dọc (2:3)
        CollageLayoutTemplate(
            id = "duo_vertical_2x3",
            name = "Stacked Duo 2:3",
            nameVi = "2 ảnh xếp dọc (2:3)",
            aspectRatioW = 2f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.09f, 0.14f, 0.82f, 0.355f),
                LayoutSlot(1, 0.09f, 0.525f, 0.82f, 0.355f)
            )
        ),
        // 28. Khung 2 ảnh ngang (4:3)
        CollageLayoutTemplate(
            id = "duo_horizontal_4x3",
            name = "Side-by-Side Duo 4:3",
            nameVi = "2 ảnh ngang (4:3)",
            aspectRatioW = 4f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.17f, 0.41f, 0.68f),
                LayoutSlot(1, 0.52f, 0.17f, 0.41f, 0.68f)
            )
        ),
        // 29. Khung 3 ảnh Film Strip 35mm
        CollageLayoutTemplate(
            id = "film_strip_3",
            name = "35mm 3-Frame Film Strip",
            nameVi = "Cuộn phim 35mm 3 ô",
            aspectRatioW = 1f,
            aspectRatioH = 3f,
            isStrip = true,
            slots = listOf(
                LayoutSlot(0, 0.15f, 0.12f, 0.70f, 0.24f),
                LayoutSlot(1, 0.15f, 0.38f, 0.70f, 0.24f),
                LayoutSlot(2, 0.15f, 0.64f, 0.70f, 0.24f)
            )
        ),
        // 30. Khung 4 ảnh không đối xứng (Editorial)
        CollageLayoutTemplate(
            id = "asym_4_editorial",
            name = "Asymmetric Editorial 4",
            nameVi = "4 ảnh Bất đối xứng",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.14f, 0.48f, 0.50f),
                LayoutSlot(1, 0.58f, 0.14f, 0.35f, 0.24f),
                LayoutSlot(2, 0.58f, 0.40f, 0.35f, 0.24f),
                LayoutSlot(3, 0.07f, 0.67f, 0.86f, 0.21f)
            )
        ),
        // 31. Khung 4 ảnh dạng Album cổ điển
        CollageLayoutTemplate(
            id = "album_4_classic",
            name = "Classic Album 4",
            nameVi = "Album 4 ô Cổ điển",
            aspectRatioW = 4f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.17f, 0.40f, 0.32f),
                LayoutSlot(1, 0.52f, 0.17f, 0.40f, 0.32f),
                LayoutSlot(2, 0.08f, 0.53f, 0.40f, 0.32f),
                LayoutSlot(3, 0.52f, 0.53f, 0.40f, 0.32f)
            )
        ),
        // 32. Khung Collage tự do 4 ảnh
        CollageLayoutTemplate(
            id = "free_collage_4",
            name = "Freestyle Collage 4",
            nameVi = "Collage Tự do 4 ô",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.14f, 0.52f, 0.35f, rotationDeg = -2.2f),
                LayoutSlot(1, 0.56f, 0.20f, 0.36f, 0.34f, rotationDeg = 3.0f),
                LayoutSlot(2, 0.09f, 0.52f, 0.38f, 0.34f, rotationDeg = 2.4f),
                LayoutSlot(3, 0.49f, 0.57f, 0.43f, 0.30f, rotationDeg = -2.8f)
            )
        ),
        // 33. Khung 1 ảnh lớn kết hợp họa tiết trang trí
        CollageLayoutTemplate(
            id = "botanical_hero_1",
            name = "Illustrated Hero 1",
            nameVi = "1 ảnh Lớn Trang trí",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.13f, 0.16f, 0.74f, 0.66f, shapeType = SlotShapeType.ARCH)
            )
        ),
        // 34. Khung Scrapbook nhiều lớp ảnh (5 ô)
        CollageLayoutTemplate(
            id = "scrapbook_layered_5",
            name = "Layered Scrapbook 5",
            nameVi = "Scrapbook Nhiều lớp 5 ô",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.14f, 0.48f, 0.34f, rotationDeg = -4f),
                LayoutSlot(1, 0.48f, 0.16f, 0.44f, 0.30f, rotationDeg = 3.8f),
                LayoutSlot(2, 0.26f, 0.38f, 0.46f, 0.27f, rotationDeg = -1.5f),
                LayoutSlot(3, 0.08f, 0.58f, 0.42f, 0.28f, rotationDeg = 2.8f),
                LayoutSlot(4, 0.52f, 0.60f, 0.40f, 0.27f, rotationDeg = -3.2f)
            )
        ),
        // 35. Khung Polaroid 3 ảnh xòe nghiêng
        CollageLayoutTemplate(
            id = "polaroid_trio_fan",
            name = "Polaroid Trio Fan",
            nameVi = "Polaroid 3 ảnh Xòe",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.10f, 0.15f, 0.52f, 0.32f, rotationDeg = -4.2f),
                LayoutSlot(1, 0.38f, 0.35f, 0.52f, 0.32f, rotationDeg = 3.8f),
                LayoutSlot(2, 0.14f, 0.57f, 0.54f, 0.30f, rotationDeg = -2.0f)
            )
        ),
        // 36. Khung Contact Sheet 35mm (6 ô)
        CollageLayoutTemplate(
            id = "contact_sheet_6",
            name = "35mm Contact Sheet",
            nameVi = "Contact Sheet 6 ô",
            aspectRatioW = 4f,
            aspectRatioH = 3f,
            slots = (0 until 6).map { idx ->
                val row = idx / 3
                val col = idx % 3
                LayoutSlot(
                    index = idx,
                    leftFrac = 0.07f + col * 0.295f,
                    topFrac = 0.20f + row * 0.34f,
                    widthFrac = 0.27f,
                    heightFrac = 0.29f
                )
            }
        ),
        // 37. Khung Báo Cổ Điển (Vintage Newspaper)
        CollageLayoutTemplate(
            id = "newspaper_front_3",
            name = "Newspaper Front Page",
            nameVi = "Trang Nhất Báo 3 ô",
            aspectRatioW = 3f,
            aspectRatioH = 4f,
            slots = listOf(
                LayoutSlot(0, 0.08f, 0.21f, 0.84f, 0.40f),
                LayoutSlot(1, 0.08f, 0.64f, 0.40f, 0.23f),
                LayoutSlot(2, 0.52f, 0.64f, 0.40f, 0.23f)
            )
        ),
        // 38. Khung Bưu Thiếp Cổ Điển (Vintage Postcard)
        CollageLayoutTemplate(
            id = "vintage_postcard_2",
            name = "Vintage Postcard",
            nameVi = "Bưu Thiếp 2 ô",
            aspectRatioW = 4f,
            aspectRatioH = 3f,
            slots = listOf(
                LayoutSlot(0, 0.07f, 0.17f, 0.58f, 0.67f),
                LayoutSlot(1, 0.69f, 0.17f, 0.24f, 0.30f)
            )
        )
    )

    fun createGridLayout(
        id: String,
        name: String,
        rows: Int,
        cols: Int,
        shape: SlotShapeType = SlotShapeType.RECT
    ): CollageLayoutTemplate {
        val safeRows = rows.coerceIn(1, 4)
        val safeCols = cols.coerceIn(1, 4)
        val total = safeRows * safeCols
        val marginX = 0.07f
        val topArea = 0.14f
        val usableW = 1f - marginX * 2f
        val usableH = 0.72f
        val gapX = 0.025f
        val gapY = 0.022f
        val cellW = (usableW - gapX * (safeCols - 1)) / safeCols
        val cellH = (usableH - gapY * (safeRows - 1)) / safeRows
        val slots = (0 until total).map { idx ->
            val r = idx / safeCols
            val c = idx % safeCols
            LayoutSlot(
                index = idx,
                leftFrac = marginX + c * (cellW + gapX),
                topFrac = topArea + r * (cellH + gapY),
                widthFrac = cellW,
                heightFrac = cellH,
                shapeType = shape
            )
        }
        return CollageLayoutTemplate(
            id = id,
            name = name,
            nameVi = name,
            aspectRatioW = if (safeCols > safeRows) 4f else if (safeCols == 1 && safeRows >= 3) 1f else 2f,
            aspectRatioH = 3f,
            slots = slots,
            isStrip = safeCols == 1 && safeRows >= 3
        )
    }

    fun byId(id: String): CollageLayoutTemplate =
        DynamicCatalogStore.layouts.find { it.id == id }
            ?: allLayouts.find { it.id == id }
            ?: allLayouts.first()
}

