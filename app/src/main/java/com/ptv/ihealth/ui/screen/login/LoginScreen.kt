package com.ptv.ihealth.ui.screen.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ptv.ihealth.ui.MainActivity

@Composable
fun LoginScreen(onSignIn: (android.app.Activity) -> Unit) {
    // In Compose you can obtain Activity using LocalContext.current as Activity
    val ctx = LocalContext.current as MainActivity

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "PTV iHealth", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text("Sign in with HUAWEI ID to continue")
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onSignIn(ctx) }) {
            Text("Sign in with HUAWEI ID")
        }
    }
}
