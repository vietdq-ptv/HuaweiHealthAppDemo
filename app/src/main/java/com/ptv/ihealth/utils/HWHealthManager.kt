package com.ptv.ihealth.utils

import android.content.Context
import com.huawei.hms.hihealth.ConsentsController
import com.huawei.hms.hihealth.DataController
import com.huawei.hms.hihealth.HuaweiHiHealth
import com.huawei.hms.hihealth.SettingController

object HWHealthManager {
    private var _dataController: DataController? = null
    private var _settingController: SettingController? = null
    private var _consentsController: ConsentsController? = null

    val dataController: DataController
        get() = _dataController
            ?: throw IllegalStateException("HealthKitManager not initialized. Call init(activity) first.")

    val settingController: SettingController
        get() = _settingController
            ?: throw IllegalStateException("HealthKitManager not initialized. Call init(activity) first.")

    val consentsController: ConsentsController
        get() = _consentsController
            ?: throw IllegalStateException("HealthKitManager not initialized. Call init(activity) first.")

    fun init(context: Context) {
        if (_dataController == null) {
            _dataController = HuaweiHiHealth.getDataController(context)
            _settingController = HuaweiHiHealth.getSettingController(context)
            _consentsController = HuaweiHiHealth.getConsentsController(context)
        }
    }
}