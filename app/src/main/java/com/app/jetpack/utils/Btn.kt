package com.app.jetpack.utils

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Btn(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = {},
    text: String,
    buttonType: Boolean
){
    if(buttonType) {
        Button(
            onClick = {
                onClick?.invoke()
            },
            modifier = modifier.height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(text, fontSize = 20.sp)
        }
    } else {
        OutlinedButton(
            onClick = {
                onClick?.invoke()
            },
            modifier = modifier.height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(text, fontSize = 20.sp)
        }
    }
}
