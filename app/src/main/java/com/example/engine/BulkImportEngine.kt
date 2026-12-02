package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOriginType
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.domain.model.StickerGraphicType
import com.example.domain.model.StudioResourcePack
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream
import kotlin.math.max

data class BulkImportResult(
    val pack: StudioResourcePack,
    val totalFound: Int,
    val importedCount: Int,
    val skippedDuplicates: Int,
    val failedCount: Int,
    val newHashes: Set<String>,
    val summaryLines: List<String>
)

object BulkImportEngine {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val packAdapter = moshi.adapter(StudioResourcePack::class.java)

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun importFromZipUri(
        context: Context,
        uri: Uri,
        importAsStickers: Boolean,
        existingHashes: Set<String>,
        allowDuplicates: Boolean
    ): Result<BulkImportResult> = withContext(Dispatchers.IO) {
        try {
            val frames = mutableListOf<BoothFrameTemplate>()
            val stickers = mutableListOf<StickerAsset>()
            val layouts = mutableListOf<com.example.domain.model.CollageLayoutTemplate>()
            val filters = mutableListOf<PhotoFilterPreset>()
            val newHashes = mutableSetOf<String>()
            val summary = mutableListOf<String>()
            var totalFound = 0
            var skipped = 0
            var failed = 0

            val stream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalStateException("Không thể mở tệp ZIP."))

            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val safeName = entry.name.substringAfterLast('/').take(64)
                        val lower = safeName.lowercase()
                        // Reject executable/script files cleanly
                        if (lower.endsWith(".exe") || lower.endsWith(".apk") || lower.endsWith(".js") ||
                            lower.endsWith(".sh") || lower.endsWith(".svg") || lower.endsWith(".dex")
                        ) {
                            failed++
                            summary.add("Chặn tệp không an toàn: $safeName")
                            zis.closeEntry()
                            entry = zis.nextEntry
                            continue
                        }

                        val bytes = readBoundedBytes(zis, maxBytes = 2_000_000)
                        if (bytes == null) {
                            failed++
                            summary.add("Vượt giới hạn 2MB: $safeName")
                        } else if (lower.endsWith(".json")) {
                            totalFound++
                            val hash = sha256Hex(bytes)
                            if (!allowDuplicates && hash in existingHashes) {
                                skipped++
                                summary.add("Bỏ qua JSON trùng lặp: $safeName")
                            } else {
                                val parsed = runCatching {
                                    packAdapter.fromJson(bytes.decodeToString())
                                }.getOrNull()
                                if (parsed != null) {
                                    frames.addAll(parsed.frames)
                                    layouts.addAll(parsed.layouts)
                                    stickers.addAll(parsed.stickers)
                                    filters.addAll(parsed.filters)
                                    newHashes.add(hash)
                                    summary.add("JSON ${parsed.title}: +${parsed.frames.size} khung, +${parsed.stickers.size} sticker")
                                } else {
                                    failed++
                                    summary.add("JSON không đúng định dạng: $safeName")
                                }
                            }
                        } else if (lower.endsWith(".csv")) {
                            totalFound++
                            val csvRes = parseCsvInternal(
                                bytes.decodeToString(),
                                existingHashes = existingHashes,
                                allowDuplicates = allowDuplicates
                            )
                            frames.addAll(csvRes.pack.frames)
                            stickers.addAll(csvRes.pack.stickers)
                            filters.addAll(csvRes.pack.filters)
                            newHashes.addAll(csvRes.newHashes)
                            skipped += csvRes.skippedDuplicates
                            failed += csvRes.failedCount
                            summary.addAll(csvRes.summaryLines)
                        } else if (lower.endsWith(".png") || lower.endsWith(".jpg") ||
                            lower.endsWith(".jpeg") || lower.endsWith(".webp")
                        ) {
                            totalFound++
                            val hash = sha256Hex(bytes)
                            if (!allowDuplicates && hash in existingHashes) {
                                skipped++
                                summary.add("Bỏ qua ảnh trùng lặp: $safeName")
                            } else {
                                val b64 = encodeSafeAssetBytes(bytes)
                                if (b64 == null) {
                                    failed++
                                    summary.add("Ảnh lỗi hoặc quá lớn: $safeName")
                                } else {
                                    val cleanTitle = safeName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Mẫu ZIP" }
                                    if (importAsStickers) {
                                        stickers.add(
                                            StickerAsset(
                                                id = "zip_st_${hash.take(10)}",
                                                name = cleanTitle,
                                                category = StickerCategory.EVENT,
                                                graphicType = StickerGraphicType.STAR_SPARKLE,
                                                primaryHex = 0xFFF5B749L,
                                                secondaryHex = 0xFFFFFFFFL,
                                                accentHex = 0xFFFF5C77L,
                                                customImageBase64 = b64
                                            )
                                        )
                                    } else {
                                        val frameId = "zip_frm_${hash.take(10)}"
                                        val isPngAlpha = hasBitmapAlpha(bytes)
                                        val dims = decodeBounds(bytes)
                                        val fmt = detectFormat(bytes, lower)
                                        val savedOriginalPath = saveUntouchedFrameBytes(context, frameId, bytes, fmt)
                                        val rawOrPreviewB64 = if (bytes.size <= 175_000) {
                                            Base64.encodeToString(bytes, Base64.NO_WRAP)
                                        } else b64
                                        frames.add(
                                            BoothFrameTemplate(
                                                id = frameId,
                                                name = cleanTitle,
                                                category = FrameCategory.ARTISTIC,
                                                titleText = "",
                                                subtitleText = "",
                                                badgeText = "",
                                                pattern = FrameBackgroundPattern.SOLID_LUXE,
                                                borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
                                                ornaments = emptyList(),
                                                palette = FramePalette(
                                                    primaryBgHex = 0xFF1A1826L,
                                                    secondaryBgHex = 0xFF1A1826L,
                                                    accentHex = 0xFFF5B749L,
                                                    borderHex = 0xFFF5B749L,
                                                    textHex = 0xFFFFFFFFL,
                                                    ornamentHex = 0xFFF5B749L
                                                ),
                                                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                                                defaultLayoutId = "single_1",
                                                isCustom = true,
                                                customImageBase64 = rawOrPreviewB64,
                                                isOverlayFrame = isPngAlpha,
                                                originType = FrameOriginType.CUSTOM_FRAME,
                                                originalImagePath = savedOriginalPath,
                                                originalFormat = fmt,
                                                originalWidthPx = dims?.first ?: 0,
                                                originalHeightPx = dims?.second ?: 0,
                                                customFrameMode = CustomFrameMode.OVERLAY_ONLY,
                                                customSlots = emptyList()
                                            )
                                        )
                                    }
                                    newHashes.add(hash)
                                    summary.add("Đã nhập ảnh: $safeName")
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val pack = StudioResourcePack(
                packId = "bulk_zip_${UUID.randomUUID().toString().take(6)}",
                packVersion = "3.x-Bulk",
                title = "Gói Nhập Hàng Loạt ZIP",
                releaseNotes = "Nhập ${frames.size} khung, ${layouts.size} bố cục, ${stickers.size} sticker, ${filters.size} filter.",
                frames = frames,
                layouts = layouts,
                stickers = stickers,
                filters = filters
            )
            Result.success(
                BulkImportResult(
                    pack = pack,
                    totalFound = totalFound,
                    importedCount = frames.size + layouts.size + stickers.size + filters.size,
                    skippedDuplicates = skipped,
                    failedCount = failed,
                    newHashes = newHashes,
                    summaryLines = summary
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun parseCsv(
        csvText: String,
        existingHashes: Set<String>,
        allowDuplicates: Boolean
    ): BulkImportResult = parseCsvInternal(csvText, existingHashes, allowDuplicates)

    private fun parseCsvInternal(
        csvText: String,
        existingHashes: Set<String>,
        allowDuplicates: Boolean
    ): BulkImportResult {
        val frames = mutableListOf<BoothFrameTemplate>()
        val stickers = mutableListOf<StickerAsset>()
        val filters = mutableListOf<PhotoFilterPreset>()
        val newHashes = mutableSetOf<String>()
        val summary = mutableListOf<String>()
        var total = 0
        var skipped = 0
        var failed = 0

        csvText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .forEachIndexed { idx, line ->
                if (idx == 0 && line.lowercase().startsWith("type,")) return@forEachIndexed
                total++
                val cols = line.split(',').map { it.trim() }
                if (cols.size < 2) {
                    failed++
                    return@forEachIndexed
                }
                val hash = sha256Hex(line.toByteArray())
                if (!allowDuplicates && hash in existingHashes) {
                    skipped++
                    return@forEachIndexed
                }
                val type = cols[0].uppercase()
                val name = cols[1].take(60)
                val catStr = cols.getOrNull(2).orEmpty()
                val titleText = cols.getOrNull(3).orEmpty().ifBlank { name.uppercase() }
                val subtitleText = cols.getOrNull(4).orEmpty().ifBlank { "CSV Studio" }
                val primaryHex = cols.getOrNull(5)?.removePrefix("#")?.toLongOrNull(16)?.let {
                    if (it <= 0xFFFFFFL) it or 0xFF000000L else it
                } ?: 0xFF1A1826L
                val accentHex = cols.getOrNull(6)?.removePrefix("#")?.toLongOrNull(16)?.let {
                    if (it <= 0xFFFFFFL) it or 0xFF000000L else it
                } ?: 0xFFF5B749L

                when (type) {
                    "FRAME" -> {
                        val cat = runCatching { FrameCategory.valueOf(catStr.uppercase()) }
                            .getOrDefault(FrameCategory.ARTISTIC)
                        frames.add(
                            BoothFrameTemplate(
                                id = "csv_frm_${hash.take(10)}",
                                name = name,
                                category = cat,
                                titleText = titleText,
                                subtitleText = subtitleText,
                                badgeText = "CSV PACK",
                                pattern = FrameBackgroundPattern.SILK_GRADIENT,
                                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                                ornaments = listOf(FrameOrnament.STARS),
                                palette = FramePalette(
                                    primaryBgHex = primaryHex,
                                    secondaryBgHex = primaryHex,
                                    accentHex = accentHex,
                                    borderHex = accentHex,
                                    textHex = 0xFFFFFFFFL,
                                    ornamentHex = accentHex
                                ),
                                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                                defaultLayoutId = "grid_2x2"
                            )
                        )
                        newHashes.add(hash)
                    }
                    "STICKER" -> {
                        val cat = runCatching { StickerCategory.valueOf(catStr.uppercase()) }
                            .getOrDefault(StickerCategory.TEXT_VI)
                        stickers.add(
                            StickerAsset(
                                id = "csv_st_${hash.take(10)}",
                                name = name,
                                category = cat,
                                graphicType = StickerGraphicType.CALLOUT_BADGE_VI,
                                primaryHex = primaryHex,
                                secondaryHex = 0xFFFFFFFFL,
                                accentHex = accentHex,
                                labelText = titleText
                            )
                        )
                        newHashes.add(hash)
                    }
                    "FILTER" -> {
                        filters.add(
                            PhotoFilterPreset(
                                id = "csv_flt_${hash.take(10)}",
                                name = name,
                                group = catStr.ifBlank { "CSV Import" },
                                saturation = 1.15f,
                                contrast = 1.08f,
                                warmth = 0.08f,
                                tintHex = accentHex,
                                tintAlpha = 0.12f
                            )
                        )
                        newHashes.add(hash)
                    }
                    else -> failed++
                }
            }

        if (frames.isNotEmpty() || stickers.isNotEmpty() || filters.isNotEmpty()) {
            summary.add("CSV: +${frames.size} khung, +${stickers.size} sticker, +${filters.size} bộ lọc")
        }
        return BulkImportResult(
            pack = StudioResourcePack(
                packId = "bulk_csv_${UUID.randomUUID().toString().take(6)}",
                packVersion = "3.x-CSV",
                title = "Gói Nhập CSV",
                releaseNotes = "Nhập tài nguyên hàng loạt từ CSV",
                frames = frames,
                stickers = stickers,
                filters = filters
            ),
            totalFound = total,
            importedCount = frames.size + stickers.size + filters.size,
            skippedDuplicates = skipped,
            failedCount = failed,
            newHashes = newHashes,
            summaryLines = summary
        )
    }

    suspend fun importFromHttpsImageUrl(
        rawUrl: String,
        title: String,
        asSticker: Boolean,
        existingHashes: Set<String>,
        allowDuplicates: Boolean
    ): Result<BulkImportResult> = withContext(Dispatchers.IO) {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Chỉ hỗ trợ liên kết HTTPS trực tiếp tới ảnh PNG/JPG/WebP."))
        }
        try {
            val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 10000
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Máy chủ phản hồi mã lỗi $code."))
            }
            val contentType = conn.contentType?.lowercase().orEmpty()
            if (!contentType.startsWith("image/") || contentType.contains("svg")) {
                return@withContext Result.failure(IllegalArgumentException("URL không trỏ tới tệp ảnh hợp lệ (PNG/JPG/WebP)."))
            }
            val bytes = conn.inputStream.use { readBoundedBytes(it, maxBytes = 2_000_000) }
                ?: return@withContext Result.failure(IllegalArgumentException("Ảnh vượt quá giới hạn 2MB."))
            val hash = sha256Hex(bytes)
            if (!allowDuplicates && hash in existingHashes) {
                return@withContext Result.success(
                    BulkImportResult(
                        pack = StudioResourcePack("dup", "1.0", "Trùng lặp", ""),
                        totalFound = 1,
                        importedCount = 0,
                        skippedDuplicates = 1,
                        failedCount = 0,
                        newHashes = emptySet(),
                        summaryLines = listOf("Đã bỏ qua ảnh trùng SHA-256")
                    )
                )
            }
            val b64 = encodeSafeAssetBytes(bytes)
                ?: return@withContext Result.failure(IllegalArgumentException("Không thể giải mã tệp ảnh từ URL."))
                val cleanTitle = title.trim().ifBlank { "Mẫu URL" }
                val hasAlpha = hasBitmapAlpha(bytes)
                val dims = decodeBounds(bytes)
                val fmt = detectFormat(bytes, contentType)
                val rawOrPreviewB64 = if (bytes.size <= 175_000) {
                    Base64.encodeToString(bytes, Base64.NO_WRAP)
                } else b64
                val pack = if (asSticker) {
                StudioResourcePack(
                    packId = "bulk_url_${hash.take(6)}",
                    packVersion = "3.x-URL",
                    title = "Sticker từ URL",
                    releaseNotes = trimmed,
                    stickers = listOf(
                        StickerAsset(
                            id = "url_st_${hash.take(10)}",
                            name = cleanTitle,
                            category = StickerCategory.EVENT,
                            graphicType = StickerGraphicType.STAR_SPARKLE,
                            primaryHex = 0xFFF5B749L,
                            secondaryHex = 0xFFFFFFFFL,
                            accentHex = 0xFFFF5C77L,
                            customImageBase64 = rawOrPreviewB64
                        )
                    )
                )
            } else {
                StudioResourcePack(
                    packId = "bulk_url_${hash.take(6)}",
                    packVersion = "3.x-URL",
                    title = "Khung từ URL",
                    releaseNotes = trimmed,
                    frames = listOf(
                        BoothFrameTemplate(
                            id = "url_frm_${hash.take(10)}",
                            name = cleanTitle,
                            category = FrameCategory.ARTISTIC,
                            titleText = "",
                            subtitleText = "",
                            badgeText = "",
                            pattern = FrameBackgroundPattern.SOLID_LUXE,
                            borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
                            ornaments = emptyList(),
                            palette = FramePalette(0xFF1A1826L, 0xFF1A1826L, 0xFFF5B749L, 0xFFF5B749L, 0xFFFFFFFFL, 0xFFF5B749L),
                            fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                            defaultLayoutId = "single_1",
                            isCustom = true,
                            customImageBase64 = rawOrPreviewB64,
                            isOverlayFrame = hasAlpha,
                            originType = FrameOriginType.CUSTOM_FRAME,
                            originalFormat = fmt,
                            originalWidthPx = dims?.first ?: 0,
                            originalHeightPx = dims?.second ?: 0,
                            customFrameMode = CustomFrameMode.OVERLAY_ONLY,
                            customSlots = emptyList()
                        )
                    )
                )
            }
            Result.success(
                BulkImportResult(
                    pack = pack,
                    totalFound = 1,
                    importedCount = 1,
                    skippedDuplicates = 0,
                    failedCount = 0,
                    newHashes = setOf(hash),
                    summaryLines = listOf("Đã nhập từ HTTPS URL: $cleanTitle")
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readBoundedBytes(stream: java.io.InputStream, maxBytes: Int): ByteArray? {
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(chunk)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            buffer.write(chunk, 0, read)
        }
        return buffer.toByteArray()
    }

    private fun hasBitmapAlpha(bytes: ByteArray): Boolean = runCatching {
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        val alpha = bmp != null && FrameCanvasRenderer.hasRealTransparency(bmp)
        bmp?.recycle()
        alpha
    }.getOrDefault(false)

    private fun decodeBounds(bytes: ByteArray): Pair<Int, Int>? = runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
    }.getOrNull()

    private fun detectFormat(bytes: ByteArray, hint: String): String {
        if (bytes.size >= 8 && bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()
        ) return "PNG"
        if (bytes.size >= 12 && bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() &&
            bytes[8] == 0x57.toByte() && bytes[9] == 0x45.toByte()
        ) return "WEBP"
        if (bytes.size >= 3 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) return "JPG"
        return when {
            hint.contains("png", ignoreCase = true) -> "PNG"
            hint.contains("webp", ignoreCase = true) -> "WEBP"
            else -> "JPG"
        }
    }

    private fun saveUntouchedFrameBytes(context: Context, frameId: String, bytes: ByteArray, format: String): String? = runCatching {
        val ext = when (format) {
            "PNG" -> "png"
            "WEBP" -> "webp"
            else -> "jpg"
        }
        val dir = File(context.filesDir, "custom_uploaded_frames")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "$frameId.$ext")
        FileOutputStream(file).use { it.write(bytes) }
        file.absolutePath
    }.getOrNull()

    private fun encodeSafeAssetBytes(bytes: ByteArray): String? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val maxDim = 480
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > maxDim * 2) {
            sample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        val longEdge = max(decoded.width, decoded.height).coerceAtLeast(1)
        val scale = if (longEdge > maxDim) maxDim.toFloat() / longEdge else 1f
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            ).also { if (it !== decoded) decoded.recycle() }
        } else decoded

        val preserveAlpha = FrameCanvasRenderer.hasRealTransparency(scaled)
        var quality = 82
        var current = scaled
        var encodedBytes: ByteArray
        while (true) {
            val out = ByteArrayOutputStream()
            if (preserveAlpha) {
                val fmt = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                current.compress(fmt, quality, out)
            } else {
                current.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
            encodedBytes = out.toByteArray()
            if (encodedBytes.size <= 95_000) break
            if (quality > 44) {
                quality -= 14
            } else if (max(current.width, current.height) > 140) {
                val resized = Bitmap.createScaledBitmap(
                    current,
                    (current.width * 0.75f).toInt().coerceAtLeast(1),
                    (current.height * 0.75f).toInt().coerceAtLeast(1),
                    true
                )
                if (current !== resized) current.recycle()
                current = resized
            } else {
                break
            }
        }
        if (current !== scaled) current.recycle() else scaled.recycle()
        Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
    }.getOrNull()
}
