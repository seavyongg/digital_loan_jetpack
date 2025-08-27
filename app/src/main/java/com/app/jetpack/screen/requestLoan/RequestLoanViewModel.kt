package com.app.jetpack.screen.requestLoan

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.jetpack.model.RequestLoanModel
import com.app.jetpack.model.RequestLoanResponse
import com.app.jetpack.remote.repository.RequestLoanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RequestLoanViewModel @Inject constructor(
    private val requestLoanRepository: RequestLoanRepository
): ViewModel(){

    var employeType by mutableStateOf("")
    var position by mutableStateOf("")
    var income by mutableStateOf("")
    var loanAmount by mutableStateOf("")
    var loanDuration by mutableStateOf("")
    var loanType by mutableStateOf("")
    var bankStatementUri by mutableStateOf<android.net.Uri?>(null)
    var occupation by mutableStateOf("")
    var companyName by mutableStateOf("")
    private val _requestLoanState = MutableStateFlow<RequestLoanState>( RequestLoanState.Idle)
    val requestLoanState: StateFlow<RequestLoanState> = _requestLoanState
    private val _loanList = MutableStateFlow<List<RequestLoanResponse.Data.DataDetails>>(emptyList())
    val loanList : StateFlow<List<RequestLoanResponse.Data.DataDetails>> = _loanList

    private val _pendingLoanList =  MutableStateFlow<List<RequestLoanResponse.Data.DataDetails>>(emptyList())
    val pendingLoanList : StateFlow<List<RequestLoanResponse.Data.DataDetails>> = _pendingLoanList

    private val _historyLoanList =  MutableStateFlow<List<RequestLoanResponse.Data.DataDetails>>(emptyList())
    val historyLoanList : StateFlow<List<RequestLoanResponse.Data.DataDetails>> = _historyLoanList


    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun getRequestLoanList() {
        _isLoading.value = true
        Log.d("RequestLoanViewModel", "Fetching loan list...")
        viewModelScope.launch {
            try {
                val response = requestLoanRepository.getAllRequestLoan()
                val allLoanList = response.data.data
                _loanList.value = allLoanList
                _pendingLoanList.value =
                    allLoanList.filter { it.status == "pending" || it.status == "eligible" || it.status == "not_eligible" }
                _historyLoanList.value = allLoanList.filter { it.status == "rejected" }
                _errorMessage.value = null
            } catch (e: Exception) {
                _loanList.value = emptyList()
                _pendingLoanList.value = emptyList()
                _historyLoanList.value = emptyList()
                _errorMessage.value = e.message
                Log.d("RequestLoanViewModel", "Error fetching loan list: ${e.message}")

            } finally {
                _isLoading.value = false
            }
        }
    }
    fun onEmployeeTypeChanged(newType: String) {
        employeType = newType
        validateIncomeInput()
    }
    fun onPositionChanged(newPosition: String) {
        position = newPosition
        validateIncomeInput()
    }
    fun onIncomeChanged(newIncome: String) {
        income = newIncome
        validateIncomeInput()
    }
    fun onBankStatementChanged(newUri: android.net.Uri?) {
        bankStatementUri = newUri
        validateIncomeInput()
    }
    fun onOccupationChanged(newOccupation: String) {
        occupation = newOccupation
        validateIncomeInput()
    }
    fun onCompanyNameChanged(newCompanyName: String) {
        companyName = newCompanyName
        validateIncomeInput()
    }
    fun validateIncomeInput(){
        val employeeTypeError = if (employeType.isEmpty()) "Employee type is required" else null
        val positionError = if (position.isEmpty()) "Position is required"
        else if (position.any() { !it.isLetter()}) "Position must contain only letters" else null
        val incomeError = if (income.isEmpty()) "Income is required"
        else if (income.toDoubleOrNull() == null) "Income must be a valid number" else null
        var bankStatementError : String ? = null
        var occupationError : String ? = null
        var companyNameError : String ? = null
        if(employeType == "Employed") {
            bankStatementError = if (bankStatementUri == null) "Bank statement is required" else null
            occupationError = if(occupation.isEmpty()) "Occupation is required"
            else if(occupation.any() { !it.isLetter() }) "Occupation must contain only letters"
            else null
            companyNameError = if(companyName.isEmpty()) "Company name is required"
            else if(companyName.any() { !it.isLetter() }) "Company name must contain only letters"
            else null
        }
        if (employeeTypeError != null || positionError != null || incomeError != null ||
            bankStatementError != null || occupationError != null || companyNameError != null) {
            _requestLoanState.value = RequestLoanState.ValidateIncome(
                employeeTypeError = employeeTypeError ?: "",
                positionError = positionError ?: "",
                incomeError = incomeError ?: "",
                bankStatementUriError = bankStatementError ?: "",
                occupationError = occupationError ?: "",
                companyNameError = companyNameError ?: ""
            )
            Log.e("RequestLoanViewModel", "validateIncomeInput: ${_requestLoanState.value}")
        } else {
            _requestLoanState.value = RequestLoanState.Idle
        }
    }

        fun requestLoan(request: RequestLoanModel) {
            Log.d("RequestLoanViewModel", "Requesting loan with data: $request")
            _isLoading.value = true
            viewModelScope.launch {
                try{
                    _requestLoanState.value = RequestLoanState.Loading
                    val response = requestLoanRepository.requestLoan(request)
                    response
                    _requestLoanState.value = RequestLoanState.Success
                    Log.d("RequestLoanViewModel", "Loan request response: $response")
                }catch (e: Exception){
                    _requestLoanState.value = RequestLoanState.Error(e.message ?: "An error occurred")
                }finally {
                    _isLoading.value = false
                }
            }
        }

}