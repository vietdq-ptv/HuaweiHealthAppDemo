package com.ptv.ihealth.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.ptv.ihealth.data.repository.HealthRepository
import com.ptv.ihealth.ui.screen.auth.AuthViewModel
import com.ptv.ihealth.ui.screen.auth.AuthViewModelFactory
import com.ptv.ihealth.ui.screen.healthdata.HealthDataViewModel
import com.ptv.ihealth.ui.screen.healthdata.HealthDataViewModelFactory
import com.ptv.ihealth.utils.HWHealthManager
import com.ptv.ihealth.utils.TAG
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels{
        AuthViewModelFactory(HealthRepository(this.applicationContext))
    }

    private val healthDataViewModel: HealthDataViewModel by viewModels {
        HealthDataViewModelFactory(HealthRepository(this.applicationContext))
    }

    private val repository by lazy { HealthRepository(this.applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        HWHealthManager.init(this)

        setContent {
            AppNavHost(
                authViewModel = authViewModel,
                healthDataViewModel = healthDataViewModel,
                onStartSignIn = {
                    startSignIn()
                },
                onStartHealthAuth = {
                    try {
                        getHealthAppAuthorization()
                    } catch (e: Exception) {
                        authViewModel.onSignInError("Cannot start Health auth: ${e.message}")
                    }
                },
            )
        }

        lifecycleScope.launch {
            authViewModel.trySilentSignIn()
        }
    }

    private val healthAuthLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        // parse result and check
        handleHealthAuthResult(data)
    }

    private fun startSignIn() {
        // build sign-in intent using repository (which uses Activity context if required)
        try {
            val signInIntent = repository.createSignInIntent(this)
            signInLauncher.launch(signInIntent)
        } catch (e: Exception) {
            // update VM error state or show toast
            lifecycleScope.launch {
                authViewModel.onSignInError("Failed to create sign-in intent: ${e.message}")
            }
        }
    }

    // ActivityResult launcher để bắt sign-in result
    private val signInLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            authViewModel.onSignInActivityResult(result.resultCode, result.data)
        }

    private fun getHealthAppAuthorization() {
        HWHealthManager.settingController.healthAppAuthorization
            .addOnFailureListener {
                Log.i(TAG, "getHealthAppAuthorization failed")
                val intent = repository.createHealthAuthorizationIntent(this)
                healthAuthLauncher.launch(intent)
            }
            .addOnSuccessListener { granted ->
                Log.i(TAG, "HW Health authorized: $granted")
                val intent = repository.createHealthAuthorizationIntent(this)
                healthAuthLauncher.launch(intent)
            }
    }

    private fun handleHealthAuthResult(data: Intent?) {
        if (data == null) {
            Log.w(TAG, "Auth result data is null (user cancelled?)")
            return
        }

        try {
            val settingController = HWHealthManager.settingController
            val authResult = settingController.parseHealthKitAuthResultFromIntent(data)

            try {
                val isSuccess = authResult?.isSuccess
                val errorCode = authResult?.errorCode
                Log.i(TAG, "HW Health Auth Result: isSuccess=$isSuccess, errorCode=$errorCode")
            } catch (t: Throwable) {
                Log.w(TAG, "Could not read isSuccess/errorCode: ${t.message}")
            }

            if (authResult != null && authResult.isSuccess) {
                Log.i(TAG, "Authorization succeeded.")
                authViewModel.onHealthAuthorized()
            } else {
                val errorCode = authResult?.errorCode ?: -1
                Log.e(TAG, "Authorization failed. code=$errorCode")
                handleAuthErrorCode(errorCode)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Exception parsing auth result", t)
        }
    }

    private fun handleAuthErrorCode(code: Int) {
        when (code) {
            50005 -> {
                // Common: permission/authorization denied or not configured
                authViewModel.onHealthNotEnabled()
            }
            else -> {
                showDialog("Health authorization failed (code=$code).")
            }
        }
    }

    private fun checkHealthAuthorizationWithRetry(maxRetries: Int = 5, delayMs: Long = 700L) {
        lifecycleScope.launch {
            repeat(maxRetries) { attempt ->
                try {
                    val granted = tryCheckHealthAuthorization()
                    Log.i(TAG, "Health auth check attempt ${attempt + 1}/$maxRetries -> $granted")
                    if (granted) {
                        // authorized: notify VM (VM sẽ set state -> Authorized)
                        authViewModel.onHealthAuthorized()
                        return@launch
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "Exception during health auth check", t)
                }
                delay(delayMs)
            }
        }
    }

    private suspend fun tryCheckHealthAuthorization(): Boolean = suspendCancellableCoroutine { cont ->
        try {
            val settingController = HWHealthManager.settingController
            settingController.healthAppAuthorization
                .addOnSuccessListener { granted ->
                    Log.i(TAG, "getHealthAppAuthorization success = $granted")
                    if (cont.isActive) cont.resume(granted) {}
                }
                .addOnFailureListener { ex ->
                    Log.e(TAG, "getHealthAppAuthorization failed", ex)
                    // resume false to allow retry; don't throw to keep retry loop
                    if (cont.isActive) cont.resume(false) {}
                }
        } catch (t: Throwable) {
            Log.e(TAG, "Exception when calling getSettingController()", t)
            if (cont.isActive) cont.resume(false) {}
        }
    }

    private fun showDialog(msg: String) {
        AlertDialog.Builder(this)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    /*
    override fun onResume() {
        super.onResume()
        // mỗi lần resume (user quay lại app) kiểm tra health authorization lại
        lifecycleScope.launch {
            val granted = tryCheckHealthAuthorization()

            if (granted) {
                // Authorized: thay đổi state để sang HealthDataScreen
                vm.onHealthAuthorized()
            } else {
                // Chưa bật Health Kit → retry trước khi launch intent
                checkHealthAuthorizationWithRetry()
            }
        }
    }
    */
}
