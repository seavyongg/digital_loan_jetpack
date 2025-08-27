package com.app.jetpack.screen.requestLoan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@OptIn(ExperimentalMaterial3Api::class)
//@Preview(showBackground = true)
@Composable
fun RequestLoanItem(
    modifier: Modifier = Modifier,
    id: String,
    amount: String,
    date: String,
    status: String,
    onClick : @Composable () -> Unit = {}

){
    var isCLicked by remember { mutableStateOf(false) }
    Card(
        modifier = modifier
            .height(100.dp)
            .padding(8.dp)
            .clickable(
                onClick = {
                    isCLicked = !isCLicked
                }
            ),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row (
            modifier = modifier
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(id, fontSize = 16.sp, modifier = Modifier.width(50.dp))
            Text(date, fontSize = 16.sp, modifier = Modifier.width(100.dp))
            Text("$ $amount", fontSize = 16.sp, modifier = Modifier.width(100.dp))
            when(status.lowercase()){
                "pending" -> Text(status, fontSize = 16.sp, modifier = Modifier.weight(1f), color = Color.Blue)
                "eligible" -> Text(status, fontSize = 16.sp, modifier = Modifier.weight(1f), color = Color.Green)
                else -> Text(status, fontSize = 16.sp, modifier = Modifier.weight(1f), color = Color.Red)
            }
        }
    }
    if (isCLicked) {
        onClick()

    }
}

