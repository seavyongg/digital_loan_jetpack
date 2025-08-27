package com.app.jetpack.utils

import android.provider.CalendarContract
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Topbar(
    title : String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = {},
    actions: @Composable (() -> Unit)? = null,
){
        TopAppBar(
            title = { Text(title, color = Color.Black, fontSize = 24.sp) },
            windowInsets = WindowInsets(),
            modifier = modifier,
            navigationIcon = navigationIcon!!,

        )
}