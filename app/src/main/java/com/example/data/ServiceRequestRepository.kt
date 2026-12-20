package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ServiceRequestRepository(
    private val firestore: FirebaseFirestore
) {
    private val requestsCollection = firestore.collection(COLLECTION_REQUESTS)
    private val adminsCollection = firestore.collection(COLLECTION_ADMINS)

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun requireUserEmail(): String =
        Firebase.auth.currentUser?.email?.trim().orEmpty()

    suspend fun checkHasAdminDocument(uid: String): Boolean {
        return try {
            adminsCollection.document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeClientRequests(uid: String): Flow<List<CloudServiceRequest>> = callbackFlow {
        val registration: ListenerRegistration = requestsCollection
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(handleFirestoreError(error, OperationType.LIST, COLLECTION_REQUESTS))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toCloudServiceRequest() }
                    ?.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeAllRequests(): Flow<List<CloudServiceRequest>> = callbackFlow {
        val registration: ListenerRegistration = requestsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(handleFirestoreError(error, OperationType.LIST, COLLECTION_REQUESTS))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toCloudServiceRequest() }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createRequest(request: CloudServiceRequest): Result<CloudServiceRequest> {
        return try {
            val uid = requireUserId()
            val email = requireUserEmail()
            if (email.isBlank()) {
                return Result.failure(IllegalStateException("Your Google account must provide an email address."))
            }
            val docRef = requestsCollection.document()
            val payload = request.copy(
                id = docRef.id,
                userId = uid,
                clientEmail = email
            )
            docRef.set(payload.toCreateMap()).await()
            Result.success(payload)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, COLLECTION_REQUESTS))
        }
    }

    suspend fun sendClientFollowUp(requestId: String, message: String): Result<Unit> {
        val trimmed = message.trim().take(1000)
        val path = "$COLLECTION_REQUESTS/$requestId"
        return try {
            requireUserId()
            requestsCollection.document(requestId).update(
                mapOf(
                    "clientFollowUp" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun cancelRequest(requestId: String): Result<Unit> {
        val path = "$COLLECTION_REQUESTS/$requestId"
        return try {
            requireUserId()
            requestsCollection.document(requestId).update(
                mapOf(
                    "status" to RequestStatus.CANCELLED,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun sendAdminResponse(
        requestId: String,
        status: String,
        adminResponse: String,
        technicianName: String,
        scheduledWindow: String,
        confirmedTotalKes: Long
    ): Result<Unit> {
        val path = "$COLLECTION_REQUESTS/$requestId"
        return try {
            requireUserId()
            val safeStatus = if (status in RequestStatus.all) status else RequestStatus.QUOTED
            requestsCollection.document(requestId).update(
                mapOf(
                    "status" to safeStatus,
                    "adminResponse" to adminResponse.trim().take(1500),
                    "technicianName" to technicianName.trim().take(120),
                    "scheduledWindow" to scheduledWindow.trim().take(120),
                    "confirmedTotalKes" to confirmedTotalKes.coerceIn(0L, 150_000_000L),
                    "respondedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun deleteRequest(requestId: String): Result<Unit> {
        val path = "$COLLECTION_REQUESTS/$requestId"
        return try {
            requireUserId()
            requestsCollection.document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
        }
    }

    private fun DocumentSnapshot.toCloudServiceRequest(): CloudServiceRequest? {
        if (!exists()) return null
        val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        return runCatching {
            CloudServiceRequest(
                id = id,
                userId = getString("userId").orEmpty(),
                clientEmail = getString("clientEmail").orEmpty(),
                orderRef = getString("orderRef").orEmpty(),
                clientName = getString("clientName").orEmpty(),
                clientPhone = getString("clientPhone").orEmpty(),
                siteLocation = getString("siteLocation").orEmpty(),
                regionTierId = getString("regionTierId").orEmpty(),
                regionLabel = getString("regionLabel").orEmpty(),
                distanceKm = getLong("distanceKm") ?: 0L,
                serviceId = getString("serviceId"),
                serviceTitle = getString("serviceTitle"),
                callOutFeeKes = getLong("callOutFeeKes") ?: 0L,
                mileageFeeKes = getLong("mileageFeeKes") ?: 0L,
                labourFeeKes = getLong("labourFeeKes") ?: 0L,
                partsSubtotalKes = getLong("partsSubtotalKes") ?: 0L,
                grandTotalKes = getLong("grandTotalKes") ?: 0L,
                itemCount = getLong("itemCount") ?: 0L,
                itemsSummary = getString("itemsSummary").orEmpty(),
                faultNotes = getString("faultNotes").orEmpty(),
                status = getString("status") ?: RequestStatus.SCHEDULED,
                clientFollowUp = getString("clientFollowUp").orEmpty(),
                adminResponse = getString("adminResponse").orEmpty(),
                technicianName = getString("technicianName").orEmpty(),
                scheduledWindow = getString("scheduledWindow").orEmpty(),
                confirmedTotalKes = getLong("confirmedTotalKes") ?: 0L,
                createdAt = getTimestamp("createdAt", estimate),
                updatedAt = getTimestamp("updatedAt", estimate),
                respondedAt = getTimestamp("respondedAt", estimate)
            )
        }.getOrNull()
    }

    companion object {
        const val COLLECTION_REQUESTS = "service_requests"
        const val COLLECTION_ADMINS = "admins"
        const val OWNER_ADMIN_EMAIL = "dantuitoek@gmail.com"
    }
}
