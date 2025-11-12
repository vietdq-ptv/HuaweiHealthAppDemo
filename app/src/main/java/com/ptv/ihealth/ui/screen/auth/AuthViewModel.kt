package com.ptv.ihealth.ui.screen.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.huawei.hms.hihealth.HuaweiHiHealth
import com.ptv.ihealth.data.repository.HealthRepository
import com.ptv.ihealth.utils.HWHealthManager
import com.ptv.ihealth.utils.TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object SigningIn : AuthUiState
    data class SignedIn(val displayName: String?) : AuthUiState
    object NeedAuthorization : AuthUiState
    object Authorized : AuthUiState
    object SignedOut : AuthUiState
    data class Error(val message: String) : AuthUiState
    object HealthKitNotEnabled : AuthUiState
}

class AuthViewModel(
    private val healthRepository: HealthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun startSignIn(activity: Activity, onLaunchIntent: (Intent) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.SigningIn
            try {
                // ask repository to create sign-in intent using Huawei Account Kit
                val signInIntent = healthRepository.createSignInIntent(activity)
                onLaunchIntent(signInIntent)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Sign-in failed: ${e.message}")
            }
        }
    }

    fun onSignInError(message: String) {
        _uiState.value = AuthUiState.Error(message)
    }

    fun onSignInActivityResult(resultCode: Int, data: Intent?) {
        viewModelScope.launch {
            try {
                val account = healthRepository.handleSignInResult(resultCode, data)
                // account can be null if sign-in failed or user canceled
                if (account != null) {
                    _uiState.value = AuthUiState.SignedIn(account.displayName)
                    // after sign-in, request Health Kit authorization
                    _uiState.value = AuthUiState.NeedAuthorization
                } else {
                    _uiState.value = AuthUiState.Error("Sign-in canceled")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Sign-in result error: ${e.message}")
            }
        }
    }

    fun trySilentSignIn() {
        viewModelScope.launch {
            val account = healthRepository.trySilentSignIn()
            if (account != null) {
                _uiState.value = AuthUiState.SignedIn(account.displayName)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            healthRepository.signOut()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun onHealthAuthorized() {
        _uiState.value = AuthUiState.Authorized
    }

    fun onHealthNotEnabled() {
        _uiState.value = AuthUiState.HealthKitNotEnabled
    }

    fun returnToSignedIn() {
        _uiState.value = AuthUiState.SignedIn("returnToSignedIn") // giữ tên user cũ
    }

    fun markHealthKitDialogOpened(name: String) {
        // Lúc này user đã mở Huawei Health,
        // khi quay lại app ta sẽ kiểm tra lại ở MainActivity.onResume()
        _uiState.value = AuthUiState.SignedIn(name)
    }

    fun cancelHealthAuthorization(context: Context) {
//        val consentsController = HWHealthManager.consentsController
        val consentsController = HuaweiHiHealth.getConsentsController(context)
        consentsController.cancelAuthorization(true)
            .addOnSuccessListener {
                Log.i(TAG, "cancelAuthorization success")
            }
            .addOnFailureListener { Log.e(TAG, "cancelAuthorization failed")
            }
    }

}

class AuthViewModelFactory(private val repo: HealthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repo) as T
    }
}
