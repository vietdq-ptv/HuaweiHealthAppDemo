package com.ptv.ihealth.data.repository

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.huawei.hmf.tasks.Task
import com.huawei.hms.hihealth.data.DataType
import com.huawei.hms.hihealth.data.HealthDataTypes
import com.huawei.hms.hihealth.data.SampleSet
import com.huawei.hms.hihealth.data.Scopes
import com.huawei.hms.hihealth.options.ReadOptions
import com.huawei.hms.support.account.AccountAuthManager
import com.huawei.hms.support.account.request.AccountAuthParams
import com.huawei.hms.support.account.request.AccountAuthParamsHelper
import com.huawei.hms.support.hwid.HuaweiIdAuthManager
import com.huawei.hms.support.hwid.request.HuaweiIdAuthParams
import com.huawei.hms.support.hwid.request.HuaweiIdAuthParamsHelper
import com.huawei.hms.support.hwid.result.AuthHuaweiId
import com.ptv.ihealth.utils.HWHealthManager
import com.ptv.ihealth.utils.TAG
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine


/** Minimal Account object returned by repo after sign-in (you can enrich) */
data class SimpleAccount(val displayName: String?)

class HealthRepository(private val context: Context) {

    /**
     * Create a Sign-In Intent using Huawei Account Kit (or AGC Account).
     * TODO: replace body with actual Huawei SDK call:
     *   e.g. val params = HuaweiIdAuthParamsHelper(HuaweiIdAuthParams.DEFAULT_AUTH_REQUEST_PARAM).setIdToken().createParams()
     *   val service = HuaweiIdAuthManager.getService(activity, params)
     *   return service.signInIntent
     *
     * Reference: Huawei Account Kit docs + sample on GitHub.
     * Docs: https://developer.huawei.com/consumer/en/hms/huawei-accountkit
     * Sample: https://github.com/HMS-Core/huawei-account-demo and HealthKit sample repo. :contentReference[oaicite:2]{index=2}
     */
    fun createSignInIntent(activity: Activity): Intent {
        // Tạo params yêu cầu token/idToken tùy nhu cầu (ở đây lấy idToken + accessToken)
        val authParams = HuaweiIdAuthParamsHelper(
            HuaweiIdAuthParams.DEFAULT_AUTH_REQUEST_PARAM
        )
            .setIdToken()
            .setAccessToken()
            .createParams()

        // Lấy service sign-in và trả Intent
        val service = HuaweiIdAuthManager.getService(activity, authParams)
        return service.signInIntent
    }

    /**
     * Handle sign-in result returned to Activity onActivityResult (or ActivityResult).
     * TODO: use SDK method to parse result (e.g. HuaweiIdAuthManager.parseAuthResultFromIntent)
     */
    suspend fun handleSignInResult(resultCode: Int, data: Intent?): SimpleAccount? {
        // Nếu user hủy hoặc không có intent data -> return null
        if (data == null) return null

        // Huawei provides a Task to parse the sign-in result
        val task: Task<AuthHuaweiId> = HuaweiIdAuthManager.parseAuthResultFromIntent(data)

        return suspendCoroutine { cont ->
            task.addOnSuccessListener { authHuaweiId ->
                // authHuaweiId chứa displayName, accessToken, idToken, etc.
                val name = authHuaweiId.displayName
                cont.resume(SimpleAccount(displayName = name))
            }.addOnFailureListener { error ->
                cont.resumeWithException(error)
            }
        }
    }

    /**
     * Try silent sign-in (optional) using SDK
     */
    suspend fun trySilentSignIn(): SimpleAccount? = suspendCoroutine { cont ->
        try {
            val authParams = AccountAuthParamsHelper(AccountAuthParams.DEFAULT_AUTH_REQUEST_PARAM)
                .setIdToken()       // nếu muốn lấy idToken/accessToken, có thể giữ; nếu ko cần thì bỏ
                .setAccessToken()
                .createParams()

            val authService = AccountAuthManager.getService(context, authParams)

            val task = authService.silentSignIn()
            task.addOnSuccessListener { authAccount ->
                // authAccount: contains displayName, accessToken, idToken, avatarUri, ...
                val name = authAccount.displayName
                // Nếu SimpleAccount mở rộng thêm trường, bạn có thể gán idToken/accessToken ở đây
                cont.resume(SimpleAccount(displayName = name))
            }.addOnFailureListener { e ->
                // Silent sign-in không thành công (chưa đăng nhập hoặc lỗi) -> trả null
                cont.resume(null)
            }
        } catch (t: Throwable) {
            // Bất kỳ exception sync nào cũng trả null (hoặc resumeWithException nếu bạn muốn bật error)
            cont.resume(null)
        }
    }

    /**
     * Create Health Kit authorization intent (or call requestAuthorization)
     *
     * Note: Health Kit typically requires:
     *   - enable Health Kit in AGC and have agconnect-services.json
     *   - user to grant scopes (read/write types)
     *
     * See HealthKit demo for exact calls: https://github.com/huaweicodelabs/HealthKit
     */
    fun createHealthAuthorizationIntent(activity: Activity): Intent {
        // 1) Lấy controller để request authorization
        val settingController = HWHealthManager.settingController

        // 2) Danh sách scopes bạn muốn hỏi quyền (điền đầy đủ loại bạn cần)
        //    Thêm/bớt scopes tuỳ nhu cầu: steps, heart rate, sleep, weight, activity, calories, ...
        val scopes = arrayOf(
//            Scopes.HEALTHKIT_HEIGHTWEIGHT_READ,
//            Scopes.HEALTHKIT_HEIGHTWEIGHT_WRITE,
//            Scopes.HEALTHKIT_ACTIVITY_READ,
//            Scopes.HEALTHKIT_ACTIVITY_WRITE,
//            Scopes.HEALTHKIT_ACTIVITY_RECORD_READ,
//            Scopes.HEALTHKIT_ACTIVITY_RECORD_WRITE,
            Scopes.HEALTHKIT_STEP_READ,
            Scopes.HEALTHKIT_STEP_WRITE,
            Scopes.HEALTHKIT_HEARTRATE_READ,
            Scopes.HEALTHKIT_HEARTRATE_WRITE,
//            Scopes.HEALTHKIT_CALORIES_READ,
//            Scopes.HEALTHKIT_CALORIES_WRITE,
//            Scopes.HEALTHKIT_OXYGEN_SATURATION_READ,
//            Scopes.HEALTHKIT_OXYGEN_SATURATION_WRITE,
//            Scopes.HEALTHKIT_SLEEP_READ,
//            Scopes.HEALTHKIT_SLEEP_WRITE,
//            Scopes.HEALTHKIT_BODYFAT_READ,
//            Scopes.HEALTHKIT_BODYFAT_WRITE
        )

        // 3) Tạo Intent mở màn hình authorize (tham số thứ hai: showSettingPage = true)
        //    (nếu version SDK của bạn khác, method signature giống nhau
        //    theo docs)
        return settingController.requestAuthorizationIntent(scopes, true)
    }

    /**
     * Read health data: call Health Kit APIs to get Steps, HeartRate, Sleep, etc.
     * Return a map or custom data object.
     *
     * Check demo: HMS-Core/hms-health-demo-kotlin (HealthKitDataControllerActivity.kt)
     * :contentReference[oaicite:3]{index=3}
     */
    suspend fun readAllHealthData(): Map<String, Any?> = suspendCancellableCoroutine { cont ->
        val resultMap = mutableMapOf<String, Any?>()

        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(5)

        // 1. Tạo ReadOptions
        val readOptions = ReadOptions.Builder()
            // Chọn dữ liệu muốn đọc, ví dụ:
            .read(DataType.DT_CONTINUOUS_STEPS_TOTAL)
            .read(DataType.DT_INSTANTANEOUS_BODY_WEIGHT)
            .read(DataType.DT_INSTANTANEOUS_HEIGHT)
            .read(DataType.DT_CONTINUOUS_SLEEP)
            .read(DataType.DT_STATISTICS_SLEEP)
            .read(DataType.DT_SLEEP_ON_OFF_BED)
            .read(DataType.DT_CONTINUOUS_CALORIES_CONSUMED)
            .read(DataType.DT_INSTANTANEOUS_CALORIES_BMR)
            .read(DataType.DT_CONTINUOUS_DISTANCE_TOTAL)
            .read(DataType.DT_INSTANTANEOUS_BODY_FAT_RATE)
            .read(DataType.DT_INSTANTANEOUS_HEART_RATE)
            .read(DataType.DT_INSTANTANEOUS_STRESS)
            .read(DataType.DT_VO2MAX)
            .read(HealthDataTypes.DT_INSTANTANEOUS_SPO2)
            .read(HealthDataTypes.DT_INSTANTANEOUS_BLOOD_GLUCOSE)
            .read(HealthDataTypes.DT_INSTANTANEOUS_BLOOD_PRESSURE)
            .setTimeRange(
                startTime,
                endTime,
                TimeUnit.MILLISECONDS
            )
            .build()

        // 2. Lấy instance DataController
        val dataController = HWHealthManager.dataController

        // 2. Gọi read với callback
        dataController.read(readOptions)
            .addOnSuccessListener { readReply ->
                // 3. Parse tất cả dataSet
                readReply.sampleSets.forEach { dataSet ->
                    dataSet.samplePoints.forEach { dataPoint ->
                        val key = dataPoint.dataType.name ?: "unknown"
                        resultMap[key] = dataPoint.id
                    }
                }
                cont.resume(resultMap)
            }
            .addOnFailureListener { error ->
                // parse failed (có thể user cancel hoặc error)
                Log.e(TAG, "Read failed: ${error.message}", error)
                cont.resumeWithException(error)
            }

        // optional: handle cancel
        cont.invokeOnCancellation {
            // có thể hủy request nếu cần
        }
    }

    @SuppressLint("SimpleDateFormat")
    fun readSteps() {
        val dataController = HWHealthManager.dataController

        // Step 1: Tính toán khoảng thời gian 3 ngày gần nhất
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(3)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        val startDate = dateFormat.format(Date(startTime))
        val endDateStr = dateFormat.format(Date(endTime))
        Log.i(TAG, "Query range: $startDate -> $endDateStr")

        // Step 2: Xây dựng điều kiện truy vấn (ReadOptions)
        val readOptions = ReadOptions.Builder()
            .read(DataType.DT_CONTINUOUS_STEPS_TOTAL)
            .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
            .build()

        // Step 3: Gọi API đọc dữ liệu
        val readTask = dataController.read(readOptions)

        // Step 4: Xử lý kết quả (async)
        readTask
            .addOnSuccessListener { reply ->
                Log.i(TAG, "✅ Successfully read data from HMS Core")
                for (sampleSet in reply.sampleSets) {
                    showSampleSet(sampleSet)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Failed to read data: ${e.message}")
            }
    }

    @SuppressLint("SimpleDateFormat")
    fun showSampleSet(sampleSet: SampleSet) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

        for (samplePoint in sampleSet.samplePoints) {
            Log.i(TAG, "-----------------------------------------")
            Log.i(TAG, "Sample point type: ${samplePoint.dataType.name}")
            Log.i(TAG, "Start: ${dateFormat.format(Date(samplePoint.getStartTime(TimeUnit.MILLISECONDS)))}")
            Log.i(TAG, "End: ${dateFormat.format(Date(samplePoint.getEndTime(TimeUnit.MILLISECONDS)))}")

            // Duyệt qua từng field trong SamplePoint
            for (field in samplePoint.dataType.fields) {
                val value = samplePoint.getFieldValue(field)
                Log.i(TAG, "Field: ${field.name}  Value: $value")
            }
        }
    }

    fun signOut() {
        val authManager = AccountAuthManager.getService(context,
            AccountAuthParams.DEFAULT_AUTH_REQUEST_PARAM)
        authManager.signOut()
    }

}