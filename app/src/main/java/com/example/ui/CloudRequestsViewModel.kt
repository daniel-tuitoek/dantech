package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudServiceRequest
import com.example.data.ServiceRequestRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

sealed interface RequestsUiState {
    data object Loading : RequestsUiState
    data class Success(val items: List<CloudServiceRequest>) : RequestsUiState
    data class Error(val message: String) : RequestsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CloudRequestsViewModel(
    private val uid: String,
    userEmail: String?,
    emailVerified: Boolean,
    private val repository: ServiceRequestRepository
) : ViewModel() {

    private val isOwnerAdmin: Boolean =
        emailVerified && userEmail.equals(ServiceRequestRepository.OWNER_ADMIN_EMAIL, ignoreCase = true)

    private val _isAdmin = MutableStateFlow(isOwnerAdmin)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _activeRequestDialog = MutableStateFlow<CloudServiceRequest?>(null)
    val activeRequestDialog: StateFlow<CloudServiceRequest?> = _activeRequestDialog.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val requestsState: StateFlow<RequestsUiState> = _isAdmin
        .flatMapLatest { admin ->
            val flow = if (admin) {
                repository.observeAllRequests()
            } else {
                repository.observeClientRequests(uid)
            }
            flow
                .map<List<CloudServiceRequest>, RequestsUiState> { RequestsUiState.Success(it) }
                .catch { err ->
                    emit(RequestsUiState.Error(err.message ?: "Unable to sync online requests."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RequestsUiState.Loading)

    init {
        if (!isOwnerAdmin) {
            viewModelScope.launch {
                if (repository.checkHasAdminDocument(uid)) {
                    _isAdmin.value = true
                }
            }
        }
    }

    fun submitOnlineRequest(
        request: CloudServiceRequest,
        onSuccess: (CloudServiceRequest) -> Unit
    ) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.createRequest(request)
            _isSubmitting.value = false
            result
                .onSuccess { saved ->
                    _activeRequestDialog.value = saved
                    _events.tryEmit("Sent online request ${saved.orderRef}")
                    onSuccess(saved)
                }
                .onFailure { err ->
                    _events.tryEmit(err.message ?: "Failed to submit online request.")
                }
        }
    }

    fun sendClientFollowUp(requestId: String, message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) {
            _events.tryEmit("Type a message before sending.")
            return
        }
        viewModelScope.launch {
            repository.sendClientFollowUp(requestId, clean)
                .onSuccess { _events.tryEmit("Follow-up sent to Dantech dispatch.") }
                .onFailure { err -> _events.tryEmit(err.message ?: "Could not send follow-up.") }
        }
    }

    fun cancelRequest(requestId: String, orderRef: String) {
        viewModelScope.launch {
            repository.cancelRequest(requestId)
                .onSuccess { _events.tryEmit("Cancelled request $orderRef") }
                .onFailure { err -> _events.tryEmit(err.message ?: "Could not cancel request.") }
        }
    }

    fun sendAdminResponse(
        requestId: String,
        orderRef: String,
        status: String,
        adminResponse: String,
        technicianName: String,
        scheduledWindow: String,
        confirmedTotalKes: Long,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.sendAdminResponse(
                requestId = requestId,
                status = status,
                adminResponse = adminResponse,
                technicianName = technicianName,
                scheduledWindow = scheduledWindow,
                confirmedTotalKes = confirmedTotalKes
            )
                .onSuccess {
                    _events.tryEmit("Response sent for $orderRef")
                    onDone()
                }
                .onFailure { err -> _events.tryEmit(err.message ?: "Could not send response.") }
        }
    }

    fun deleteRequest(requestId: String, orderRef: String) {
        viewModelScope.launch {
            repository.deleteRequest(requestId)
                .onSuccess { _events.tryEmit("Deleted request $orderRef") }
                .onFailure { err -> _events.tryEmit(err.message ?: "Could not delete request.") }
        }
    }

    fun dismissSubmittedDialog() {
        _activeRequestDialog.value = null
    }
}
