package com.app.jetpack.screen.loan

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.jetpack.model.LoanDetailModel
import com.app.jetpack.model.LoanModel
import com.app.jetpack.remote.repository.LoanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoanViewModel @Inject constructor(
    private val loanRepository: LoanRepository
): ViewModel() {

    private val _loanList = MutableStateFlow<List<LoanModel.Data.LoanData>>(emptyList())
    val loanList : StateFlow<List<LoanModel.Data.LoanData>> = _loanList

    private val _currentLoan = MutableStateFlow<List<LoanModel.Data.LoanData>>(emptyList())
    val currentLoan: StateFlow<List<LoanModel.Data.LoanData>> = _currentLoan

    private val _historyLoan = MutableStateFlow<List<LoanModel.Data.LoanData>>(emptyList())
    val historyLoan: StateFlow<List<LoanModel.Data.LoanData>> = _historyLoan

    private val _loanDetail = MutableStateFlow<LoanDetailModel?>(null)
    val loanDetail: StateFlow<LoanDetailModel?> = _loanDetail


    private val _scheduleList = MutableStateFlow<List<LoanDetailModel.item.ScheduleRepayment>>(emptyList())
    val scheduleList: StateFlow<List<LoanDetailModel.item.ScheduleRepayment>> = _scheduleList


    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun getLoanList(){
        _isLoading.value = true
        viewModelScope.launch {
            try{
                val response = loanRepository.getAllLoan()
//                if (response.data.loanData.isEmpty()) {
//                    _errorMessage.value = "No loan data available"
//                    return@launch
//                }
                _currentLoan.value = response.data.loanData.filter { it.status == "0" }
                _historyLoan.value = response.data.loanData.filter { it.status == "1" }
                _loanList.value = response.data.loanData
                _errorMessage.value = null
                Log.d("LoanViewModel", "Loan data fetched successfully: ${_loanList.value.size} items")
            }catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.message ?: "An error occurred"
                _loanList.value = emptyList()
                _currentLoan.value = emptyList()
                _historyLoan.value = emptyList()
                e.printStackTrace()
                Log.e("LoanViewModel", "Error fetching loan data: ${e.message}")
            }
            finally {
                _isLoading.value = false
            }
        }
    }

    fun getLoanById(loanId: String) {
        Log.d("LoanViewModel", "Loan detail fetched successfully: ${loanId}")
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = loanRepository.getLoanById(loanId.toInt())
                response
                _loanDetail.value = response
                _scheduleList.value = response.data.scheduleRepayment
                _errorMessage.value = null
                Log.d("LoanViewModel", "Loan detail fetched successfully: ${response}")
            } catch (e: Exception) {
                _loanDetail.value = null
                _errorMessage.value = e.message ?: "An error occurred"
                Log.d("LoanViewModel", "Loan detail fetched successfully: ${_loanDetail.value}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}