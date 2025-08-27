package com.app.jetpack.screen.requestLoan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun RequestLoanDetail(
    amount: String = "",
    duration: String = "",
    requestDate: String = "",
    loanType: String = "",
    status: String = "",
    onBackClick: () -> Unit = {},
) {
    Surface {
        Scaffold(
            topBar = {
                Topbar(
                    title = "Request Loan Detail",
                    navigationIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.padding(8.dp)
                                .clickable(onClick = onBackClick)
                        )
                    }
                )
            },
            content = {
                Column(
                    modifier = Modifier.padding(it)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Loan Amount",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$ $amount" ,
                                fontSize = 16.sp
                            )
                            Spacer(
                                modifier = Modifier.padding(8.dp)
                            )
                            Text(
                                text = "Duration",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = duration,
                                fontSize = 16.sp,
                            )
                            Spacer(
                                modifier = Modifier.padding(8.dp)
                            )
                            Text(
                                text = "Request Date",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = requestDate,
                                fontSize = 16.sp,
                            )
                        }
                        Column {
                            Text(
                                text = "Loan Type",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = loanType,
                                fontSize = 16.sp,
                            )
                            Spacer(
                                modifier = Modifier.padding(8.dp)
                            )
                            Text(
                                text = "Status",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            when(
                                status.lowercase()
                            ) {
                                "pending" -> Text(
                                    text = status,
                                    fontSize = 16.sp,
                                    color = Color.Blue
                                )
                                "eligible" -> Text(
                                    text = status,
                                    fontSize = 16.sp,
                                    color = Color.Green
                                )
                                else  -> Text(
                                    text = status,
                                    fontSize = 16.sp,
                                    color = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        )
    }

}