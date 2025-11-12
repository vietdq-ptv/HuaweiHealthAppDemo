package com.ptv.ihealth.ui.menu

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext as LocalContext1

@Composable
fun LeftMenuDrawer(
    displayName: String,
    onSignOutClick: () -> Unit,
    onCancelHealthAuthClick: (Context) -> Unit
) {
    val context = LocalContext1.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(250.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Hello, $displayName",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onSignOutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Out")
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { onCancelHealthAuthClick(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel Health Authorization")
        }
    }
}
