package com.app.jetpack.screen.requestLoan.loanInformation

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.app.jetpack.AuthorizedRoute
import com.app.jetpack.MainActivity
import com.app.jetpack.model.RequestLoanModel
import com.app.jetpack.screen.requestLoan.RequestLoanState
import com.app.jetpack.screen.requestLoan.RequestLoanViewModel
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar

@OptIn(ExperimentalMaterial3Api::class)
//@Preview
@Composable
fun LoanInformationScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
   viewModel: RequestLoanViewModel = hiltViewModel( navController.getBackStackEntry(AuthorizedRoute.Income.route)),
) {

    val state by viewModel.requestLoanState.collectAsState()
    val context = LocalContext.current
    val radioOption = listOf("Personal Loan", "Business Loan")
    val ( selectedOption, onOptionSelected) = remember{ mutableStateOf(radioOption[0]) }
    val isValidate = remember { mutableStateOf(false) }

    //validate
    val isLoanAmountError = remember { mutableStateOf(false) }
    val isLoanDurationError = remember { mutableStateOf(false) }
    LaunchedEffect( key1 = state ) {
            when(state ) {
                is RequestLoanState.Loading -> {
                    Toast.makeText(context, "Loading...", Toast.LENGTH_SHORT).show()
                }
                is RequestLoanState.Success -> {
                    Toast.makeText(context, "Request Loan Success.", Toast.LENGTH_SHORT).show()
                   navController.navigate(MainActivity.Destination.REQUESTLOAN.route)
                   {
                        navController.popBackStack(AuthorizedRoute.LoanInfo.route, inclusive = false)
                    }
                }
                is RequestLoanState.Error -> {
                    Toast.makeText(context, "Request Loan Failed.", Toast.LENGTH_SHORT).show()
                    Log.e("LoanInformationScreen", "Error: ${(state as RequestLoanState.Error).errorMessage}")
                }
                else-> Unit
            }
    }
    Surface{
        Scaffold(
            topBar = {
                Topbar(
                    title = "Loan Information",
                    navigationIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                .padding(8.dp)
                                .clickable(onClick = {
                                    navController.popBackStack()
                                })
                        )
                    }
                )
            },
            content = {
                Column(
                    modifier = Modifier.fillMaxSize().padding(it)
                ) {
                    Row(modifier.selectableGroup()){
                        radioOption.forEach {text ->
                            Row(
                                Modifier.weight(1f)
                                    .height(60.dp)
                                    .selectable(
                                        selected = (text == selectedOption),
                                        onClick = { onOptionSelected(text) },
                                        role = Role.RadioButton
                                    )
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ){
                                RadioButton(
                                    selected = ( text == selectedOption ),
                                    onClick = null
                                )
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyLarge ,
                                    modifier= Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ){
                        OutlinedTextField(
                            onValueChange = {
                                    newValue ->
                                if (newValue.all { it.isDigit()}) {
                                    viewModel.loanAmount = newValue
                                }
                                            },
                            value = viewModel.loanAmount,
                            label = { Text("Loan Amount") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp),
                        )
                        OutlinedTextField(
                            value = viewModel.loanDuration,
                            onValueChange = {
                                    newValue ->
                                if (newValue.all { it.isDigit() }) {
                                    viewModel.loanDuration = newValue
                                }
                            },
                            label = { Text("Duration") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth() ,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Btn(
                            text= "Back",
                            buttonType = false,
                            onClick = {
                                navigateToIncome(navController)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp)
                        )
                        Btn(
                            text= "Submit",
                            buttonType = true,
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp),
                            onClick = {
                                Log.d("LoanInformationScreen", "Request Loan: ${viewModel.loanAmount}, ${viewModel.loanDuration}, ${selectedOption}")
                                val requestLoanItem = RequestLoanModel(
                                    employeeType = viewModel.employeType,
                                    position = viewModel.position,
                                    income = viewModel.income.toDoubleOrNull() ?: 0.0,
                                    loanAmount = viewModel.loanAmount.toDoubleOrNull() ?: 0.0,
                                    loanDuration = viewModel.loanDuration.toIntOrNull() ?: 0,
                                    loanType = selectedOption,
                                    bankStatement = viewModel.bankStatementUri ?: Uri.EMPTY
                                )
                                isValidate.value = validateLoanInformation(
                                    loanAmount = viewModel.loanAmount,
                                    loanDuration = viewModel.loanDuration,
                                    context = context
                                )
                                navigateToSubmit(requestLoanItem, viewModel, isValidate.value)
                            }
                        )
                    }
                }
            }
        )
    }
}
fun navigateToIncome(
    navController: NavHostController
){
    navController.navigate(AuthorizedRoute.Income.route)
}
fun navigateToSubmit(
    requestLoanModel: RequestLoanModel,
    viewModel: RequestLoanViewModel,
    isValidate : Boolean
){
   if(isValidate){
       viewModel.requestLoan(requestLoanModel)
   }
}
//validate
fun validateLoanInformation(
    loanAmount: String,
    loanDuration: String,
    context : Context
): Boolean{
    if( loanAmount.isEmpty() || loanDuration.isEmpty() ) {
        return false
    }
    if( loanDuration.toInt() > 12 ){
        Toast.makeText(context, "Loan duration must be less than or equal to 12 months", Toast.LENGTH_SHORT).show()
        return false
    }
    return true
}