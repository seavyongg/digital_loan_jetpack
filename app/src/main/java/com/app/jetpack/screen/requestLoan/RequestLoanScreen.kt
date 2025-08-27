package com.app.jetpack.screen.requestLoan

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.app.jetpack.MainActivity
import com.app.jetpack.utils.Topbar
import com.app.jetpack.utils.dateFormat

//import androidx.hilt.navigation.compose.hiltViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
//@Preview(showBackground = true)
@Composable
fun RequestLoanScreen(navController: NavHostController) {
    val viewModel : RequestLoanViewModel = hiltViewModel()
    LaunchedEffect(key1 = Unit) {
        viewModel.getRequestLoanList()
    }
   // val loanList by viewModel.loanList.collectAsState(initial = emptyList())
    val pendingLoans by viewModel.pendingLoanList.collectAsState(initial = emptyList())
    val historyLoans by viewModel.historyLoanList.collectAsState(initial = emptyList())

    //tab state
     var selectedTabIndex by remember { mutableStateOf(0) }
     val tabs = listOf( "Pending", "History")

    Scaffold(
        topBar = {
            Topbar(
                title = "Request Loan",
            )
        },

        ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            val displayedLoans = when (selectedTabIndex) {
                0 -> pendingLoans
                1 -> historyLoans
                else -> emptyList()
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),

            ) {
                items(displayedLoans) { loan ->
                    RequestLoanItem(
                        modifier = Modifier.fillMaxWidth()
                            .padding(8.dp),
                        id = loan.requestLoanId.toString(),
                        amount = loan.loanAmount,
                        date = dateFormat(loan.createdAt.toString()),
                        status = loan.status,
                        onClick = {
                            navController.navigate(
                                MainActivity.Destination.REQUESTLOAN.route
                                        + "/${loan.requestLoanId}"
                                        + "/${loan.loanAmount}"
                                        + "/${loan.loanDuration}"
                                        + "/${dateFormat(loan.createdAt.toString())}"
                                        + "/${loan.loanType}"
                                        + "/${loan.status}"
                            )
                        }
                    )
                }
            }
        }
    }
}
