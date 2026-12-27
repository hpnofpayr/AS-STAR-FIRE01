package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Keep
@IgnoreExtraProperties
data class FaceVerificationRecord(
    @DocumentId val id: String = "",
    val faceHash: String = "",
    val ownerUid: String = "",
    val ownerDisplayId: String = "",
    val ownerName: String = "",
    val faceSignature: List<Double> = emptyList(),
    @ServerTimestamp val verifiedAt: Timestamp? = null,
)

sealed interface FaceVerifyOutcome {
    data class Verified(val faceHash: String, val message: String, val alreadyBoundToMe: Boolean) : FaceVerifyOutcome
    data class BlockedDuplicate(val existingDisplayId: String, val existingName: String, val message: String) : FaceVerifyOutcome
    data class Mismatch(val message: String) : FaceVerifyOutcome
    data class Error(val message: String) : FaceVerifyOutcome
}

class FaceVerificationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private val collection = db.collection("face_verifications")

    suspend fun verifyAndBindFace(
        profile: UserProfile,
        signature: List<Double>,
        faceHash: String,
    ): FaceVerifyOutcome {
        val uid = auth.currentUser?.uid
            ?: return FaceVerifyOutcome.Error("Please sign in first.")
        if (signature.size < 6 || faceHash.isBlank()) {
            return FaceVerifyOutcome.Error("Face landmarks unclear. Please try again in good light.")
        }

        return try {
            val snapshot = collection.limit(200).get().await()
            val records = snapshot.documents.mapNotNull { it.toObject(FaceVerificationRecord::class.java) }

            // 1. Check if this face is already locked to a DIFFERENT user ID
            val duplicateOwner = records.firstOrNull { rec ->
                rec.ownerUid.isNotBlank() &&
                    rec.ownerUid != uid &&
                    (rec.faceHash == faceHash ||
                        (rec.faceSignature.size == signature.size &&
                            l1Distance(rec.faceSignature, signature) <= DUPLICATE_THRESHOLD))
            }
            if (duplicateOwner != null) {
                val otherId = duplicateOwner.ownerDisplayId.ifBlank { duplicateOwner.ownerUid.take(6) }
                return FaceVerifyOutcome.BlockedDuplicate(
                    existingDisplayId = otherId,
                    existingName = duplicateOwner.ownerName.ifBlank { "Another Host" },
                    message = "यह चेहरा पहले से ID $otherId से लिंक है। एक फेस से सिर्फ एक ही ID लॉगिन हो सकती है।"
                )
            }

            // 2. If THIS user already registered a face, verify the current face matches it
            val myRecord = records.firstOrNull { it.ownerUid == uid }
            if (myRecord != null) {
                val matchesHash = myRecord.faceHash == faceHash
                val matchesGeo = myRecord.faceSignature.size == signature.size &&
                    l1Distance(myRecord.faceSignature, signature) <= SELF_MATCH_THRESHOLD
                if (!matchesHash && !matchesGeo) {
                    return FaceVerifyOutcome.Mismatch(
                        message = "यह चेहरा इस ID (${profile.displayId}) के रजिस्टर्ड फेस से मेल नहीं खाता। कृपया अपनी रजिस्टर्ड फेस से वेरीफाई करें।"
                    )
                }
                if (!profile.faceVerified || profile.faceHash.isBlank()) {
                    db.collection("users").document(uid).update(
                        mapOf(
                            "faceVerified" to true,
                            "faceHash" to myRecord.faceHash,
                            "faceVerifiedAtMs" to System.currentTimeMillis(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
                return FaceVerifyOutcome.Verified(
                    faceHash = myRecord.faceHash,
                    message = "Face Verified ✓ · यह चेहरा आपकी ID ${profile.displayId} से वेरीफाइड है।",
                    alreadyBoundToMe = true
                )
            }

            // 3. New face binding: check exact doc ID collision first
            val docRef = collection.document(faceHash)
            val existingDoc = docRef.get().await()
            if (existingDoc.exists()) {
                val existing = existingDoc.toObject(FaceVerificationRecord::class.java)
                if (existing != null && existing.ownerUid != uid) {
                    val otherId = existing.ownerDisplayId.ifBlank { existing.ownerUid.take(6) }
                    return FaceVerifyOutcome.BlockedDuplicate(
                        existingDisplayId = otherId,
                        existingName = existing.ownerName.ifBlank { "Another Host" },
                        message = "यह चेहरा पहले से ID $otherId से लिंक है। एक फेस से सिर्फ एक ही ID लॉगिन हो सकती है।"
                    )
                }
            } else {
                docRef.set(
                    mapOf(
                        "faceHash" to faceHash,
                        "ownerUid" to uid,
                        "ownerDisplayId" to profile.displayId.take(32),
                        "ownerName" to profile.displayName.take(64),
                        "faceSignature" to signature,
                        "verifiedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "faceVerified" to true,
                    "faceHash" to faceHash,
                    "faceVerifiedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            FaceVerifyOutcome.Verified(
                faceHash = faceHash,
                message = "Face Verified ✓ · अब यह चेहरा सिर्फ ID ${profile.displayId} से लॉक है।",
                alreadyBoundToMe = false
            )
        } catch (e: Exception) {
            FaceVerifyOutcome.Error(friendlyFirestoreMessage(e, "Face verification failed. Please try again."))
        }
    }

    companion object {
        private const val DUPLICATE_THRESHOLD = 0.14
        private const val SELF_MATCH_THRESHOLD = 0.18

        fun l1Distance(a: List<Double>, b: List<Double>): Double {
            if (a.size != b.size || a.isEmpty()) return Double.MAX_VALUE
            var sum = 0.0
            for (i in a.indices) {
                sum += abs(a[i] - b[i])
            }
            return sum / a.size
        }

        /**
         * Computes a scale-invariant 10D facial geometry vector (normalized by inter-ocular distance)
         * and a deterministic SHA-256 hash over quantized buckets so only mathematical ratios are stored.
         */
        fun computeFaceSignatureAndHash(face: Face): Pair<List<Double>, String>? {
            val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position ?: return null
            val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position ?: return null
            val nose = face.getLandmark(FaceLandmark.NOSE_BASE)?.position ?: return null
            val mouthLeft = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position ?: return null
            val mouthRight = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position ?: return null
            val mouthBottom = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position ?: return null
            val leftCheek = face.getLandmark(FaceLandmark.LEFT_CHEEK)?.position ?: return null
            val rightCheek = face.getLandmark(FaceLandmark.RIGHT_CHEEK)?.position ?: return null

            val eyeDist = hypot(
                (rightEye.x - leftEye.x).toDouble(),
                (rightEye.y - leftEye.y).toDouble()
            )
            if (eyeDist < 12.0) return null

            fun norm(ax: Float, ay: Float, bx: Float, by: Float): Double {
                val raw = hypot((ax - bx).toDouble(), (ay - by).toDouble()) / eyeDist
                return (raw * 1000.0).roundToInt() / 1000.0
            }

            val signature = listOf(
                norm(leftEye.x, leftEye.y, nose.x, nose.y),
                norm(rightEye.x, rightEye.y, nose.x, nose.y),
                norm(leftEye.x, leftEye.y, mouthLeft.x, mouthLeft.y),
                norm(rightEye.x, rightEye.y, mouthRight.x, mouthRight.y),
                norm(nose.x, nose.y, mouthBottom.x, mouthBottom.y),
                norm(mouthLeft.x, mouthLeft.y, mouthRight.x, mouthRight.y),
                norm(leftCheek.x, leftCheek.y, rightCheek.x, rightCheek.y),
                norm(leftEye.x, leftEye.y, leftCheek.x, leftCheek.y),
                norm(rightEye.x, rightEye.y, rightCheek.x, rightCheek.y),
                norm(nose.x, nose.y, (mouthLeft.x + mouthRight.x) / 2f, (mouthLeft.y + mouthRight.y) / 2f),
            )

            // Quantize to coarse 0.05 buckets for a stable deterministic lookup hash
            val bucketKey = signature.joinToString("|") { v -> ((v / 0.05).roundToInt() * 5).toString() }
            val digest = MessageDigest.getInstance("SHA-256").digest(bucketKey.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }.take(40)
            return signature to "fv_$hex"
        }
    }
}
