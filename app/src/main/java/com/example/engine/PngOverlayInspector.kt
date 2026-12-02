package com.example.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.example.domain.model.PngAlphaType
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.zip.CRC32
import kotlin.math.max

data class PngInspectionResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val fileSizeBytes: Long = 0L,
    val sha256: String = "",
    val hasAlphaChannel: Boolean = false,
    val alphaType: PngAlphaType = PngAlphaType.NO_ALPHA,
    val transparentPixelPercent: Float = 0f,
    val semiTransparentPixelPercent: Float = 0f,
    val mimeType: String? = null,
    val bitDepth: Int = 0,
    val colorType: Int = -1,
    val format: String = "PNG"
)

object PngOverlayInspector {

    private val PNG_SIGNATURE = byteArrayOf(
        0x89.toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte(),
        0x0D.toByte(), 0x0A.toByte(), 0x1A.toByte(), 0x0A.toByte()
    )

    fun computeSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun hasPngSignature(bytes: ByteArray): Boolean {
        if (bytes.size < PNG_SIGNATURE.size) return false
        for (i in PNG_SIGNATURE.indices) {
            if (bytes[i] != PNG_SIGNATURE[i]) return false
        }
        return true
    }

    fun hasJpegSignature(bytes: ByteArray): Boolean {
        return bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()
    }

    fun hasWebpSignature(bytes: ByteArray): Boolean {
        return bytes.size >= 12 &&
            bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() &&
            bytes[2] == 0x46.toByte() && bytes[3] == 0x46.toByte() &&
            bytes[8] == 0x57.toByte() && bytes[9] == 0x45.toByte() &&
            bytes[10] == 0x42.toByte() && bytes[11] == 0x50.toByte()
    }

    /**
     * Multi-format custom frame inspection supporting PNG, JPG/JPEG, and WebP.
     * Verifies real file signature + BitmapFactory decode integrity + alpha channel telemetry.
     */
    fun inspectCustomFrameBytes(bytes: ByteArray, mimeType: String? = null): PngInspectionResult {
        val fileSize = bytes.size.toLong()
        val sha = if (bytes.isNotEmpty()) computeSha256(bytes) else ""
        if (bytes.isEmpty()) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Tệp trống, không có dữ liệu ảnh.",
                fileSizeBytes = 0L,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        if (hasPngSignature(bytes)) {
            return inspectPngBytes(bytes, mimeType ?: "image/png").copy(format = "PNG")
        }

        val detectedFormat = when {
            hasJpegSignature(bytes) -> "JPG"
            hasWebpSignature(bytes) -> "WEBP"
            else -> null
        } ?: return PngInspectionResult(
            isValid = false,
            errorMessage = "Định dạng ảnh không được hỗ trợ. Chỉ chấp nhận PNG, JPG hoặc WebP hợp lệ.",
            fileSizeBytes = fileSize,
            sha256 = sha,
            mimeType = mimeType
        )

        if (!mimeType.isNullOrBlank()) {
            val m = mimeType.lowercase().trim()
            val mimeOk = m == "application/octet-stream" ||
                (detectedFormat == "JPG" && (m == "image/jpeg" || m == "image/jpg")) ||
                (detectedFormat == "WEBP" && m == "image/webp")
            if (!mimeOk) {
                return PngInspectionResult(
                    isValid = false,
                    errorMessage = "MIME ($mimeType) không khớp với định dạng thực tế ($detectedFormat).",
                    fileSizeBytes = fileSize,
                    sha256 = sha,
                    mimeType = mimeType,
                    format = detectedFormat
                )
            }
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Không thể đọc kích thước ảnh $detectedFormat.",
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType,
                format = detectedFormat
            )
        }

        val longEdge = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longEdge / (sample * 2) >= 1200) {
            sample *= 2
        }
        val decoded: Bitmap? = try {
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
            )
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }

        if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Dữ liệu ảnh $detectedFormat bị hỏng, không thể giải mã.",
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType,
                format = detectedFormat
            )
        }

        val alphaStats = if (detectedFormat == "JPG") {
            AlphaStats(0, 0, 0f, 0f)
        } else {
            analyzeBitmapAlpha(decoded)
        }
        decoded.recycle()

        val alphaType = when {
            detectedFormat == "JPG" -> PngAlphaType.NO_ALPHA
            alphaStats.transparentCount > 0 -> PngAlphaType.FULL_TRANSPARENCY
            alphaStats.semiTransparentCount > 0 -> PngAlphaType.PARTIAL_ALPHA
            else -> PngAlphaType.NO_ALPHA
        }

        return PngInspectionResult(
            isValid = true,
            errorMessage = null,
            width = bounds.outWidth,
            height = bounds.outHeight,
            fileSizeBytes = fileSize,
            sha256 = sha,
            hasAlphaChannel = alphaType != PngAlphaType.NO_ALPHA,
            alphaType = alphaType,
            transparentPixelPercent = alphaStats.transparentPercent,
            semiTransparentPixelPercent = alphaStats.semiTransparentPercent,
            mimeType = mimeType ?: if (detectedFormat == "JPG") "image/jpeg" else "image/webp",
            bitDepth = 8,
            colorType = -1,
            format = detectedFormat
        )
    }

    fun inspectPngBytes(bytes: ByteArray, mimeType: String? = "image/png"): PngInspectionResult {
        val fileSize = bytes.size.toLong()
        val sha = if (bytes.isNotEmpty()) computeSha256(bytes) else ""

        if (bytes.isEmpty()) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Tệp trống, không có dữ liệu ảnh PNG.",
                fileSizeBytes = 0L,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        if (!mimeType.isNullOrBlank()) {
            val normalizedMime = mimeType.lowercase().trim()
            val isAllowedMime = normalizedMime == "image/png" ||
                normalizedMime == "image/x-png" ||
                normalizedMime == "application/octet-stream"
            if (!isAllowedMime) {
                return PngInspectionResult(
                    isValid = false,
                    errorMessage = "Chỉ hỗ trợ định dạng PNG (MIME nhận được: $mimeType).",
                    fileSizeBytes = fileSize,
                    sha256 = sha,
                    mimeType = mimeType
                )
            }
        }

        if (!hasPngSignature(bytes)) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Chữ ký tệp không phải PNG hợp lệ (thiếu header 89 50 4E 47 0D 0A 1A 0A).",
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        // Structural chunk traversal: IHDR, CRC, IDAT, tRNS, IEND
        val parsed = parsePngChunks(bytes)
        if (!parsed.valid) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = parsed.error ?: "Cấu trúc PNG bị hỏng hoặc tệp chưa hoàn chỉnh.",
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        // Verify actual image decode via BitmapFactory
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Không thể đọc kích thước ảnh PNG từ dữ liệu tệp.",
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        val longEdge = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longEdge / (sample * 2) >= 1200) {
            sample *= 2
        }

        val decoded: Bitmap? = try {
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
            )
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }

        if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
            return PngInspectionResult(
                isValid = false,
                errorMessage = "Dữ liệu ảnh PNG bị hỏng, không thể giải mã.",
                width = parsed.width,
                height = parsed.height,
                fileSizeBytes = fileSize,
                sha256 = sha,
                mimeType = mimeType
            )
        }

        val headerHasAlpha = parsed.colorType == 4 || parsed.colorType == 6 || parsed.hasTrnsChunk
        val alphaStats = analyzeBitmapAlpha(decoded)
        decoded.recycle()

        val effectiveAlphaType = when {
            alphaStats.transparentCount > 0 -> PngAlphaType.FULL_TRANSPARENCY
            alphaStats.semiTransparentCount > 0 -> PngAlphaType.PARTIAL_ALPHA
            else -> PngAlphaType.NO_ALPHA
        }

        val effectiveHasAlpha = headerHasAlpha ||
            effectiveAlphaType == PngAlphaType.FULL_TRANSPARENCY ||
            effectiveAlphaType == PngAlphaType.PARTIAL_ALPHA

        return PngInspectionResult(
            isValid = true,
            errorMessage = null,
            width = bounds.outWidth,
            height = bounds.outHeight,
            fileSizeBytes = fileSize,
            sha256 = sha,
            hasAlphaChannel = effectiveHasAlpha,
            alphaType = effectiveAlphaType,
            transparentPixelPercent = alphaStats.transparentPercent,
            semiTransparentPixelPercent = alphaStats.semiTransparentPercent,
            mimeType = mimeType ?: "image/png",
            bitDepth = parsed.bitDepth,
            colorType = parsed.colorType,
            format = "PNG"
        )
    }

    private data class ChunkScanResult(
        val valid: Boolean,
        val error: String? = null,
        val width: Int = 0,
        val height: Int = 0,
        val bitDepth: Int = 0,
        val colorType: Int = -1,
        val hasTrnsChunk: Boolean = false
    )

    private fun parsePngChunks(bytes: ByteArray): ChunkScanResult {
        var offset = PNG_SIGNATURE.size
        var sawIhdr = false
        var sawIdat = false
        var sawIend = false
        var hasTrns = false
        var width = 0
        var height = 0
        var bitDepth = 0
        var colorType = -1

        while (offset + 12 <= bytes.size) {
            val length = ByteBuffer.wrap(bytes, offset, 4).int
            if (length < 0 || offset + 12L + length > bytes.size) {
                return ChunkScanResult(false, "Chunk PNG bị cắt cụt hoặc sai độ dài.")
            }
            val type = String(bytes, offset + 4, 4, Charsets.US_ASCII)
            val dataStart = offset + 8
            val crcStart = dataStart + length
            val expectedCrc = ByteBuffer.wrap(bytes, crcStart, 4).int.toLong() and 0xFFFFFFFFL

            val crc = CRC32().apply {
                update(bytes, offset + 4, 4 + length)
            }.value
            if (crc != expectedCrc) {
                return ChunkScanResult(false, "Mã kiểm tra CRC của chunk '$type' không khớp (tệp PNG bị hỏng).")
            }

            if (!sawIhdr) {
                if (type != "IHDR" || length != 13) {
                    return ChunkScanResult(false, "Thiếu header IHDR hợp lệ ở đầu tệp PNG.")
                }
                width = ByteBuffer.wrap(bytes, dataStart, 4).int
                height = ByteBuffer.wrap(bytes, dataStart + 4, 4).int
                bitDepth = bytes[dataStart + 8].toInt() and 0xFF
                colorType = bytes[dataStart + 9].toInt() and 0xFF
                if (width <= 0 || height <= 0) {
                    return ChunkScanResult(false, "Kích thước PNG trong IHDR không hợp lệ.")
                }
                sawIhdr = true
            } else {
                when (type) {
                    "IDAT" -> if (length > 0) sawIdat = true
                    "tRNS" -> hasTrns = true
                    "IEND" -> {
                        sawIend = true
                        break
                    }
                }
            }
            offset = crcStart + 4
        }

        if (!sawIhdr || !sawIdat || !sawIend) {
            return ChunkScanResult(false, "Tệp PNG thiếu dữ liệu ảnh (IDAT) hoặc thiếu điểm kết thúc (IEND).")
        }
        return ChunkScanResult(
            valid = true,
            width = width,
            height = height,
            bitDepth = bitDepth,
            colorType = colorType,
            hasTrnsChunk = hasTrns
        )
    }

    private data class AlphaStats(
        val transparentCount: Int,
        val semiTransparentCount: Int,
        val transparentPercent: Float,
        val semiTransparentPercent: Float
    )

    private fun analyzeBitmapAlpha(bmp: Bitmap): AlphaStats {
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        var transparent = 0
        var semi = 0
        for (px in pixels) {
            val a = Color.alpha(px)
            when {
                a == 0 -> transparent++
                a < 255 -> semi++
            }
        }
        val total = pixels.size.coerceAtLeast(1).toFloat()
        return AlphaStats(
            transparentCount = transparent,
            semiTransparentCount = semi,
            transparentPercent = (transparent / total) * 100f,
            semiTransparentPercent = (semi / total) * 100f
        )
    }
}
