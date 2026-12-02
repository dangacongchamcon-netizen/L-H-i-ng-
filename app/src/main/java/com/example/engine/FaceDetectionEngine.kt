package com.example.engine

import android.graphics.Bitmap
import com.example.domain.model.DetectedFaceInfo
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object FaceDetectionEngine {

    private val detector: FaceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .enableTracking()
            .build()
        FaceDetection.getClient(options)
    }

    suspend fun detectFacesInBitmap(bitmap: Bitmap): List<DetectedFaceInfo> =
        suspendCancellableCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, 0)
            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (cont.isActive) {
                        cont.resume(faces.map { mapFace(it, bitmap.width.toFloat(), bitmap.height.toFloat()) })
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(emptyList())
                }
        }

    fun processInputImage(
        image: InputImage,
        imgW: Float,
        imgH: Float,
        onResult: (List<DetectedFaceInfo>) -> Unit,
        onDone: () -> Unit
    ) {
        detector.process(image)
            .addOnSuccessListener { faces ->
                onResult(faces.map { mapFace(it, imgW, imgH) })
            }
            .addOnFailureListener {
                onResult(emptyList())
            }
            .addOnCompleteListener {
                onDone()
            }
    }

    private fun mapFace(face: Face, w: Float, h: Float): DetectedFaceInfo {
        val box = face.boundingBox
        val safeW = w.coerceAtLeast(1f)
        val safeH = h.coerceAtLeast(1f)
        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        return DetectedFaceInfo(
            leftNorm = (box.left / safeW).coerceIn(0f, 1f),
            topNorm = (box.top / safeH).coerceIn(0f, 1f),
            rightNorm = (box.right / safeW).coerceIn(0f, 1f),
            bottomNorm = (box.bottom / safeH).coerceIn(0f, 1f),
            leftEyeXNorm = leftEye?.x?.div(safeW),
            leftEyeYNorm = leftEye?.y?.div(safeH),
            rightEyeXNorm = rightEye?.x?.div(safeW),
            rightEyeYNorm = rightEye?.y?.div(safeH),
            headEulerZ = face.headEulerAngleZ,
            smilingProbability = face.smilingProbability ?: 0f
        )
    }
}
