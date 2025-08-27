package com.app.jetpack.screen.requestLoan

import android.net.Uri
import com.app.jetpack.model.RequestLoanResponse

sealed class RequestLoanState {
    object Idle : RequestLoanState()
    object Success : RequestLoanState()

    data class Error(
        val errorMessage: String
    ) : RequestLoanState()
    object Loading : RequestLoanState()

    data class ValidateIncome(
        val employeeTypeError : String ?= null,
        val positionError : String ?= null,
        val incomeError: String ?= null,
        val bankStatementUriError: String ?= null,
        val occupationError: String ?= null,
        val companyNameError: String ?= null,
    ): RequestLoanState()
    data class ValidateLoanInfo(
        val loanAmountError: String ? = null,
        val loanDurationError: String ? = null,
        val loanTypeError: String ? = null,
    ): RequestLoanState()
}