package com.app.jetpack.screen.loan

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.app.jetpack.MainActivity
import com.app.jetpack.utils.Topbar
import com.app.jetpack.utils.dateFormat

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanScreen(navController: NavHostController) {
    val viewModel : LoanViewModel = hiltViewModel()
    LaunchedEffect(key1 = Unit) {
        viewModel.getLoanList()
    }

    val loanList by viewModel.loanList.collectAsState(initial = emptyList())
    val currentLoan by viewModel.currentLoan.collectAsState(initial = emptyList())
    val historyLoan by viewModel.historyLoan.collectAsState(initial = emptyList())

    var selectTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("All", "Current", "History")

    Scaffold(
        topBar = {
            Topbar(
                "Loan"
            )
        }
    ){
        innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
        ) {
            TabRow(
               selectedTabIndex = selectTabIndex
            ) {
                tabs.forEachIndexed { index, title ->
                    androidx.compose.material3.Tab(
                        selected = selectTabIndex == index,
                        onClick = { selectTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            val displayedLoans = when(selectTabIndex){
                0 -> loanList // All loans
                1 -> currentLoan // Paid loans
                2 -> historyLoan
                else -> emptyList()
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
               items(displayedLoans){
                   loan ->
                     LoanItem(
                          modifier = Modifier.fillMaxSize(),
                          id = loan.loanId.toString(),
                          loanDate = dateFormat(loan.date),
                          amount = loan.requestLoan.loanAmount,
                          status = loan.status,
                          onClick = {
                            navController.navigate(MainActivity.Destination.LOAN.route + "/${loan.loanId}")
                          }
                     )
               }
            }
        }
    }
}


@Composable
fun LoanItem(
    modifier: Modifier = Modifier,
   id: String,
   loanDate : String,
    amount: String,
    status: String,
 onClick : @Composable () -> Unit = { }
){
    var isClicked by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .height(100.dp)
            .padding(8.dp)
            .clickable(
                onClick = {
                    isClicked = !isClicked
                }
            ),
        shape = RoundedCornerShape(8.dp),

    ) {
        Row(
            modifier = modifier
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = id,
                fontSize = 16.sp,
                modifier = Modifier.width(50.dp)
            )
            Text(
                text = loanDate,
                fontSize = 16.sp,
                modifier = Modifier.width(100.dp)
            )
            Text(
                text = amount,
                fontSize = 16.sp,
                modifier = Modifier.width(100.dp)
            )
            when(status){
                "0" -> Text(
                    text = "Unpaid",
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                    color = Color.Red
                )
                "1" -> Text(
                    text = "Paid",
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                    color = Color.Green
                )
            }
        }
        if( isClicked ) {
            onClick()
        }
    }
}
