package com.ptv.ihealth.utils

import android.content.Context
import android.widget.Toast

fun openHuaweiHealthApp(context: Context) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage("com.huawei.health")
        if (intent != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "Huawei Health app not installed", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open Huawei Health", Toast.LENGTH_SHORT).show()
    }
}