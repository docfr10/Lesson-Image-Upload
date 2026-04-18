package com.example.lesson_image_upload.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lesson_image_upload.BuildConfig
import com.example.lesson_image_upload.data.ImageUploadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UploadUiState(
    val selectedImageUri: Uri? = null,
    val isUploading: Boolean = false,
    val uploadedUrl: String? = null,
    val errorMessage: String? = null
)

class UploadViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ImageUploadRepository = ImageUploadRepository()

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun onImagePicked(uri: Uri?) {
        _uiState.value = _uiState.value.copy(
            selectedImageUri = uri,
            uploadedUrl = null,
            errorMessage = null
        )
    }

    fun upload() {
        val uri = _uiState.value.selectedImageUri ?: return
        val apiKey = BuildConfig.IMGBB_API_KEY

        if (apiKey.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Не указан IMGBB_API_KEY. Добавьте его в local.properties."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUploading = true,
                errorMessage = null,
                uploadedUrl = null
            )

            val result = repository.uploadImage(
                context = getApplication(),
                uri = uri,
                apiKey = apiKey
            )

            _uiState.value = result.fold(
                onSuccess = { url ->
                    _uiState.value.copy(isUploading = false, uploadedUrl = url)
                },
                onFailure = { e ->
                    _uiState.value.copy(
                        isUploading = false,
                        errorMessage = e.message ?: "Неизвестная ошибка"
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
