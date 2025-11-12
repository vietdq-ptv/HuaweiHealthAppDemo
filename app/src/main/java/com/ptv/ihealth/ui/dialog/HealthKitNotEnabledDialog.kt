package com.ptv.ihealth.ui.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun HealthKitNotEnabledDialog(
    onDismiss: () -> Unit,
    onOpenHealthApp: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Health Kit chưa bật") },
        text = { Text("Vui lòng mở app Huawei Health và bật HealthKit để sử dụng tính năng này.") },
        confirmButton = {
            TextButton(onClick = onOpenHealthApp) {
                Text("Mở Huawei Health")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
