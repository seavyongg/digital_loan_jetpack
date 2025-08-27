package com.app.jetpack.screen.loan

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.jetpack.model.LoanDetailModel
import com.app.jetpack.utils.Topbar
import com.app.jetpack.utils.dateFormat

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun LoanDetailScreen(
    id : String = "",
    onClicked: () -> Unit = {},
){
    val viewModel : LoanViewModel = hiltViewModel()

    LaunchedEffect( key1 =Unit) {
        viewModel.getLoanById(id)
    }
    val loanDetail by viewModel.loanDetail.collectAsState(initial = null)
    val scheduleRepayment by viewModel.scheduleList.collectAsState(initial = emptyList())
    Scaffold(
        topBar = {
            Topbar(
                title = "Loan Detail",
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable {
                                onClicked()
                            }
                    )
                }
            )
        },
        content = {
            Column(
                modifier = Modifier.padding(it)
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column() {
                        Text(
                            text = "Loan Amount",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$ ${loanDetail?.data?.loanAmount}",
                            fontSize = 16.sp,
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
                            text = loanDetail?.data?.loanDuration.toString() ,
                            fontSize = 16.sp,
                        )

                    }
                    Column() {
                        Text(
                            text = "Interest Rate",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${loanDetail?.data?.interestRate}  %",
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
                        if(loanDetail?.data?.status == "0"){
                            Text(
                                text = "Unpaid",
                                fontSize = 16.sp,
                                color = Color.Red,
                            )
                        }else{
                            Text(
                                text = "Paid",
                                fontSize = 16.sp,
                                color = Color.Green,
                            )
                        }
                    }
                }
                ScheduleList(
                    scheduleList = scheduleRepayment,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "User Information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
                Text(
                    text = "Email: ${loanDetail?.data?.userData?.email ?: "N/A"}",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(8.dp)
                )
                Text(
                    text = "Phone: ${loanDetail?.data?.userData?.phoneNumber}",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    )

}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ScheduleList(
    scheduleList: List<LoanDetailModel.item.ScheduleRepayment>,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier.fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(
            text = "Schedule Payment",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(8.dp)
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.Gray
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ID",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Repayment Date",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "EMI Amount",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Status",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.Gray
        )
        scheduleList.forEach { schedule ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = schedule.id.toString(),
                    fontSize = 16.sp,
                    modifier = Modifier.width(50.dp)
                )
                Text(
                    text = dateFormat(schedule.repaymentDate),
                    fontSize = 16.sp,
                    modifier = Modifier.width(150.dp)
                )
                Text(
                    text = schedule.emiAmount,
                    fontSize = 16.sp,
                    modifier = Modifier.width(100.dp),
                    textAlign = TextAlign.Start
                )
                when(
                    schedule.status.lowercase()
                ){
                    "2" -> {
                        Text(
                            text = "Late",
                            fontSize = 16.sp,
                            color = Color.Red,
                            modifier = Modifier.width(150.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    "1" -> {
                        Text(
                            text = "Paid",
                            fontSize = 16.sp,
                            color = Color.Green,
                            modifier = Modifier.width(150.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {
                        Text(
                            text = "-",
                            fontSize = 16.sp,
                            color = Color.Blue,
                            modifier = Modifier.width(150.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}