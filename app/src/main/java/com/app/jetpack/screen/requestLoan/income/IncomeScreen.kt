package com.app.jetpack.screen.requestLoan.income


import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.app.jetpack.AuthorizedRoute
import com.app.jetpack.screen.requestLoan.RequestLoanState
import com.app.jetpack.screen.requestLoan.RequestLoanViewModel
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar

@OptIn(ExperimentalMaterial3Api::class)
//@Preview
@Composable
fun IncomeScreen(
    navController: NavHostController,
    viewModel : RequestLoanViewModel = hiltViewModel()
) {
    val uiState by viewModel.requestLoanState.collectAsStateWithLifecycle()
    val employeeTypeError = (uiState as? RequestLoanState.ValidateIncome)?.employeeTypeError
    val positionError = (uiState as? RequestLoanState.ValidateIncome)?.positionError
    val incomeError = (uiState as? RequestLoanState.ValidateIncome)?.incomeError
    val occupationError = (uiState as? RequestLoanState.ValidateIncome)?.occupationError
    val companyNameError = (uiState as? RequestLoanState.ValidateIncome)?.companyNameError
    val bankStatementUriError = (uiState as? RequestLoanState.ValidateIncome)?.bankStatementUriError
    val isError = listOf(
        employeeTypeError , positionError , incomeError ,
        occupationError , companyNameError , bankStatementUriError
    ).any { it != null }
    val radioOptions = listOf("Employed", "Self-employed")
    val (selectedOption, onOptionSelected) = remember { mutableStateOf(radioOptions[0]) }
    LaunchedEffect(
        selectedOption
    ) {
        Log.d("IncomeScreen", "Selected option changed: $selectedOption")
        viewModel.employeType = selectedOption
        viewModel.onEmployeeTypeChanged(selectedOption)
    }

    Surface {
        Scaffold(
            topBar = {
                Topbar(
                    title = "Income Information",
                    navigationIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                .padding(8.dp)
                                .clickable(onClick = {
                                    navigateBack(navController)
                                })
                        )
                    }
                )
            },
            content = { it ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    Text(
                        "Request Loan Screen Income Information",
                        modifier = Modifier.padding(8.dp),
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.padding(8.dp))
                    Row(modifier = Modifier.selectableGroup()) {
                        radioOptions.forEach { text ->
                            Row(
                                Modifier
                                    .weight(1f)
                                    .selectable(
                                        selected = (text == selectedOption),
                                        onClick = {
                                            onOptionSelected(text)
                                            viewModel.employeType = text},
                                        role = Role.RadioButton
                                    )
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (text == selectedOption),
                                    onClick = null // null recommended for accessibility with screen readers
                                )
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = viewModel.position,
                            onValueChange = { newValue ->
                                viewModel.position = newValue
                                viewModel.onPositionChanged(newValue)
                            },
                            label = { Text("Position") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp),
                            shape = RoundedCornerShape(8.dp),
                            isError = positionError != null,
                            supportingText = {
                                positionError?.let { it -> Text(it , color = Color.Red) }
                            }
                        )
                        OutlinedTextField(
                            value = viewModel.income ,
                            onValueChange = {
                                newValue ->
                                if (newValue.all { it.isDigit() }) {
                                    viewModel.income = newValue
                                    viewModel.onIncomeChanged(newValue)
                                }
                            } ,
                            isError = incomeError != null,
                            supportingText = {
                                incomeError?.let { Text(it, color = Color.Red) }
                            },
                            label = { Text("Monthly Incone", fontSize = 14.sp) } ,
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp) ,
                            shape = RoundedCornerShape(8.dp) ,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            )
                        )
                    }
                    if (selectedOption == "Employed") {
                        Row(
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = viewModel.occupation,
                                onValueChange = { newValue ->
                                    viewModel.occupation = newValue
                                    viewModel.onOccupationChanged(newValue)
                                },
                                isError = occupationError != null,
                                supportingText = {
                                    occupationError?.let { Text(it, color = Color.Red) }
                                }
                                ,
                                label = { Text("Occupation") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(8.dp),
                                shape = RoundedCornerShape(8.dp),
                            )
                            OutlinedTextField(
                                value = viewModel.companyName,
                                onValueChange = { newValue ->
                                        viewModel.companyName = newValue
                                        viewModel.onCompanyNameChanged(newValue)
                                },
                                label = { Text("Company Name", fontSize = 14.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(8.dp),
                                shape = RoundedCornerShape(8.dp),
                                isError = companyNameError != null,
                                supportingText = {
                                    companyNameError?.let { Text(it, color = Color.Red)}
                                }
                            )
                        }
                        GetBankStatement(modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) { uri ->
                            viewModel.bankStatementUri = uri
                            viewModel.onBankStatementChanged(uri)
                            ActivityResultContracts.OpenDocument()
                            Log.d("IncomeScreen", "Bank statement URI")
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Btn(
                            text = "Back",
                            onClick = {
                                navigateBack(navController)
                            },
                            modifier = Modifier.weight(1f).padding(8.dp),
                            buttonType = false
                        )
                        Btn(
                            text = "Continue",
                            onClick = {
                                if (isError) {
                                    Toast.makeText(
                                        navController.context,
                                        "Please fill all fields correctly",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Btn
                                }
                                Log.d("IncomeScreen", "Continue clicked with state: $uiState")
                                viewModel.validateIncomeInput()
                                val currentState = viewModel.requestLoanState.value
                                if (currentState is RequestLoanState.ValidateIncome) {
                                    Toast.makeText(
                                        navController.context,
                                        "Please fill all fields correctly",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Btn
                                }
                                navigateToLoanInfo(navController)
                            },
                            modifier = Modifier.weight(1f).padding(8.dp),
                            buttonType = true
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun GetBankStatement(
    modifier: Modifier = Modifier,
    onFileSelected: (Uri) -> Unit
) {
   // val context = LocalContext.current
    //var fileSelected by remember { mutableStateOf(false) }
    val pickFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fileUri ->
        if (fileUri != null) {
            onFileSelected(fileUri)
            ActivityResultContracts.OpenDocument()
        }
    }
        Card(
            modifier = modifier.fillMaxWidth().height(200.dp).padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                    Text("Upload Bank Statement", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { pickFileLauncher.launch("application/pdf")
                        },
                    ) {
                        Text("Select File")
                    }
            }
        }
    }

fun navigateBack(navController: NavController){
    navController.navigate(AuthorizedRoute.Home.route)
}
fun navigateToLoanInfo(
    navController: NavHostController,
    isValidateLoanInfo : Boolean = true
) {
    if( isValidateLoanInfo) {
        navController.navigate(AuthorizedRoute.LoanInfo.route)
    }
}
